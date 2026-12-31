package net.candyperfumeboy.novamterram.entities.custom.dolphin;

import net.candyperfumeboy.novamterram.Config;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/**
 * Update 71: the dolphin overhaul (all vanilla dolphins and the river dolphin).
 * <ul>
 *   <li>Pods: the dolphin with the lowest id nearby leads; the others keep within a few blocks of it, and calves stay close to an adult.</li>
 *   <li>Leaping together: when a pod-mate jumps out of the water, the dolphins near it follow with a leap of their own.</li>
 *   <li>Rescue: a dolphin that sees a swimmer running out of air swims to them and pushes them up toward the surface.</li>
 *   <li>Hunting: adult dolphins now and then hunt wild fish and squid (never fish from buckets).</li>
 *   <li>Gifts: a dolphin fed a fish may, a moment later, toss something it found on the sea floor back to the player (once in a while).</li>
 *   <li>Breeding (update 84): feed an adult a fish and it is in love for 30 seconds; two dolphins in love swim together and a calf ({@link DolphinCalfEntity}) is born.
 *       Fish speed a calf's growing up. Dolphins near a hurt calf turn on whoever hurt it. Pods hunt together. A playful dolphin now and then blows a ring of bubbles.</li>
 * </ul>
 * Switch: mobs.enable_dolphin_behaviours. The skins and the river dolphin are in {@link NTDolphinRenderer} / the pink variant.
 */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class DolphinBehaviours {
    private static final String GIFT_AT = "NTGiftAt";
    private static final String GIFT_COOL = "NTGiftCool";
    private static final String GIFT_TO = "NTGiftTo";
    private static final String LOVE_UNTIL = "NTLoveUntil";
    private static final String BREED_COOL = "NTBreedCool";
    /** Dolphins within this many blocks of each other (48) above this many stop breeding, so pods stay a sensible size. */
    private static final int POD_LIMIT = 14;

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Dolphin dolphin) || event.getLevel().isClientSide) return;
        if (!Config.improved(Config.ENABLE_DOLPHIN_BEHAVIOURS)) return;
        dolphin.goalSelector.addGoal(1, new RescueSwimmerGoal(dolphin));
        dolphin.goalSelector.addGoal(3, new PodFollowGoal(dolphin));
        dolphin.goalSelector.addGoal(4, new PodLeapGoal(dolphin));
        dolphin.goalSelector.addGoal(2, new MateGoal(dolphin));
        dolphin.goalSelector.addGoal(6, new BubbleRingGoal(dolphin));
        dolphin.targetSelector.addGoal(2, new JoinHuntGoal(dolphin));
        dolphin.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(dolphin, AbstractFish.class, 200, true, false,
                e -> !dolphin.isBaby() && e instanceof AbstractFish fish && !fish.fromBucket()));
        dolphin.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(dolphin, Squid.class, 400, true, false,
                e -> !dolphin.isBaby()));
    }

    // ---------------------------------------------------------------- gifts
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onFeed(PlayerInteractEvent.EntityInteract event) {
        if (!Config.improved(Config.ENABLE_DOLPHIN_BEHAVIOURS)) return;
        if (!(event.getTarget() instanceof Dolphin dolphin) || event.getLevel().isClientSide) return;
        if (event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND || !event.getItemStack().is(ItemTags.FISHES)) return;
        var data = dolphin.getPersistentData();
        long now = dolphin.level().getGameTime();
        if (dolphin instanceof DolphinCalfEntity calf) {
            calf.feedGrowth(1200); // a fish is worth a minute of growing up
            hearts(dolphin, 3);
            return;
        }
        if (now >= data.getLong(BREED_COOL) && now >= data.getLong(LOVE_UNTIL)) {
            data.putLong(LOVE_UNTIL, now + 600);
            hearts(dolphin, 5);
        }
        if (now < data.getLong(GIFT_COOL)) return;
        if (dolphin.getRandom().nextFloat() < 0.3F) {
            data.putLong(GIFT_AT, now + 30);
            data.putLong(GIFT_COOL, now + 3600);
            data.putUUID(GIFT_TO, event.getEntity().getUUID());
        }
    }

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Dolphin dolphin) || dolphin.level().isClientSide || !dolphin.isAlive()) return;
        var data = dolphin.getPersistentData();
        if (dolphin.tickCount % 20 == 0 && inLove(dolphin)) hearts(dolphin, 1);
        if (!data.contains(GIFT_AT)) return;
        long due = data.getLong(GIFT_AT);
        if (dolphin.level().getGameTime() < due) return;
        data.remove(GIFT_AT);
        Player to = data.hasUUID(GIFT_TO) ? dolphin.level().getPlayerByUUID(data.getUUID(GIFT_TO)) : null;
        if (to == null || to.distanceToSqr(dolphin) > 400.0D) return;
        ItemStack gift = pickGift(dolphin);
        ItemEntity drop = new ItemEntity(dolphin.level(), dolphin.getX(), dolphin.getEyeY(), dolphin.getZ(), gift);
        Vec3 toward = to.position().add(0.0D, 1.0D, 0.0D).subtract(dolphin.position()).normalize().scale(0.35D);
        drop.setDeltaMovement(toward.x, 0.25D, toward.z);
        drop.setPickUpDelay(10);
        dolphin.level().addFreshEntity(drop);
        dolphin.level().playSound(null, dolphin.blockPosition(), SoundEvents.DOLPHIN_PLAY, SoundSource.NEUTRAL, 1.0F, 1.0F);
        if (dolphin.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, dolphin.getX(), dolphin.getEyeY() + 0.3D, dolphin.getZ(), 5, 0.3D, 0.2D, 0.3D, 0.0D);
        }
    }

    private static ItemStack pickGift(Dolphin dolphin) {
        int roll = dolphin.getRandom().nextInt(20);
        if (roll < 5) return new ItemStack(Items.KELP, 2 + dolphin.getRandom().nextInt(3));
        if (roll < 9) return new ItemStack(Items.PRISMARINE_SHARD, 1 + dolphin.getRandom().nextInt(2));
        if (roll < 12) return new ItemStack(Items.SEA_PICKLE);
        if (roll < 15) return new ItemStack(Items.INK_SAC);
        if (roll < 17) return new ItemStack(Items.PRISMARINE_CRYSTALS);
        if (roll < 19) return new ItemStack(Items.SPONGE);
        return new ItemStack(Items.NAUTILUS_SHELL);
    }

    // ---------------------------------------------------------------- breeding
    private static boolean inLove(Dolphin dolphin) {
        return !dolphin.isBaby() && dolphin.level().getGameTime() < dolphin.getPersistentData().getLong(LOVE_UNTIL);
    }

    private static boolean canBreed(Dolphin dolphin) {
        return !dolphin.isBaby() && dolphin.isAlive() && dolphin.isInWater() && inLove(dolphin)
                && dolphin.level().getGameTime() >= dolphin.getPersistentData().getLong(BREED_COOL);
    }

    private static void hearts(Dolphin dolphin, int count) {
        if (dolphin.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.HEART, dolphin.getX(), dolphin.getEyeY() + 0.4D, dolphin.getZ(), count, 0.3D, 0.2D, 0.3D, 0.02D);
        }
    }

    /** When a dolphin is hurt: the pod's adults near a hurt calf turn on whatever hurt it (except other dolphins and creative players). */
    @SubscribeEvent
    public static void onCalfHurt(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof DolphinCalfEntity calf) || calf.level().isClientSide) return;
        if (!Config.improved(Config.ENABLE_DOLPHIN_BEHAVIOURS)) return;
        if (!(event.getSource().getEntity() instanceof net.minecraft.world.entity.LivingEntity attacker) || attacker instanceof Dolphin) return;
        if (attacker instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        for (Dolphin adult : calf.level().getEntitiesOfClass(Dolphin.class, calf.getBoundingBox().inflate(16.0D), d -> !d.isBaby() && d.isAlive())) {
            adult.setTarget(attacker);
        }
    }

    /** A dolphin in love swims to another dolphin in love; when they meet, a calf is born. */
    static class MateGoal extends Goal {
        private final Dolphin dolphin;
        private Dolphin mate;

        MateGoal(Dolphin dolphin) {
            this.dolphin = dolphin;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.dolphin.tickCount % 10 != this.dolphin.getId() % 10 || !canBreed(this.dolphin) || this.dolphin.getTarget() != null) return false;
            List<Dolphin> near = this.dolphin.level().getEntitiesOfClass(Dolphin.class, this.dolphin.getBoundingBox().inflate(16.0D),
                    d -> d != this.dolphin && canBreed(d));
            if (near.isEmpty()) return false;
            int crowd = this.dolphin.level().getEntitiesOfClass(Dolphin.class, this.dolphin.getBoundingBox().inflate(48.0D)).size();
            if (crowd >= POD_LIMIT) return false;
            this.mate = near.stream().min(Comparator.comparingDouble(this.dolphin::distanceToSqr)).orElse(null);
            return this.mate != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.mate != null && this.mate.isAlive() && canBreed(this.mate) && canBreed(this.dolphin)
                    && this.dolphin.getTarget() == null && this.dolphin.distanceToSqr(this.mate) < 400.0D;
        }

        @Override
        public void tick() {
            this.dolphin.getLookControl().setLookAt(this.mate, 30.0F, 30.0F);
            if (this.dolphin.distanceToSqr(this.mate) > 4.0D) {
                if (this.dolphin.tickCount % 5 == 0) this.dolphin.getNavigation().moveTo(this.mate, 1.3D);
            } else if (this.dolphin.getId() < this.mate.getId()) {
                birth();
            }
        }

        private void birth() {
            if (!(this.dolphin.level() instanceof ServerLevel server)) return;
            DolphinCalfEntity calf = net.candyperfumeboy.novamterram.entities.NTEntities.DOLPHIN_CALF.get().create(server);
            if (calf != null) {
                boolean a = this.dolphin.getData(net.candyperfumeboy.novamterram.entities.NTAttachments.RIVER_DOLPHIN);
                boolean b = this.mate.getData(net.candyperfumeboy.novamterram.entities.NTAttachments.RIVER_DOLPHIN);
                calf.setRiver(a && b || (a != b && this.dolphin.getRandom().nextBoolean()));
                calf.moveTo(this.dolphin.getX(), this.dolphin.getY(), this.dolphin.getZ(), this.dolphin.getYRot(), 0.0F);
                calf.setAirSupply(calf.getMaxAirSupply());
                server.addFreshEntity(calf);
                net.minecraft.world.entity.ExperienceOrb.award(server, this.dolphin.position(), 1 + this.dolphin.getRandom().nextInt(6));
            }
            long cool = server.getGameTime() + 6000;
            for (Dolphin d : new Dolphin[]{this.dolphin, this.mate}) {
                d.getPersistentData().putLong(LOVE_UNTIL, 0L);
                d.getPersistentData().putLong(BREED_COOL, cool);
                hearts(d, 7);
                d.setDeltaMovement(d.getDeltaMovement().add(0.0D, 0.35D, 0.0D)); // a happy leap
            }
            server.playSound(null, this.dolphin.blockPosition(), SoundEvents.DOLPHIN_PLAY, SoundSource.NEUTRAL, 1.2F, 1.2F);
        }

        @Override
        public void stop() {
            this.mate = null;
            this.dolphin.getNavigation().stop();
        }
    }

    /** Pods hunt together: an adult with no prey takes the wild fish or squid a pod-mate is already chasing. */
    static class JoinHuntGoal extends Goal {
        private final Dolphin dolphin;
        private net.minecraft.world.entity.LivingEntity prey;

        JoinHuntGoal(Dolphin dolphin) {
            this.dolphin = dolphin;
        }

        @Override
        public boolean canUse() {
            if (this.dolphin.tickCount % 20 != this.dolphin.getId() % 20 || this.dolphin.isBaby() || this.dolphin.getTarget() != null
                    || !this.dolphin.isInWater()) return false;
            for (Dolphin other : this.dolphin.level().getEntitiesOfClass(Dolphin.class, this.dolphin.getBoundingBox().inflate(20.0D),
                    d -> d != this.dolphin && !d.isBaby())) {
                var target = other.getTarget();
                if (target != null && target.isAlive() && (target instanceof AbstractFish || target instanceof Squid)) {
                    this.prey = target;
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            this.dolphin.setTarget(this.prey);
            this.prey = null;
        }
    }

    /** Now and then a calm, playful dolphin blows three rings of bubbles in front of it. */
    static class BubbleRingGoal extends Goal {
        private final Dolphin dolphin;
        private int ticks;

        BubbleRingGoal(Dolphin dolphin) {
            this.dolphin = dolphin;
        }

        @Override
        public boolean canUse() {
            return this.dolphin.tickCount % 20 == this.dolphin.getId() % 20 && this.dolphin.isInWater() && !this.dolphin.isBaby()
                    && this.dolphin.getTarget() == null && this.dolphin.getRandom().nextInt(90) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return this.ticks < 12;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.dolphin.level().playSound(null, this.dolphin.blockPosition(), SoundEvents.DOLPHIN_PLAY, SoundSource.NEUTRAL, 0.8F, 1.1F);
        }

        @Override
        public void tick() {
            if (this.ticks % 4 == 0 && this.dolphin.level() instanceof ServerLevel server) {
                int ring = this.ticks / 4;
                Vec3 f = this.dolphin.getLookAngle();
                if (f.lengthSqr() < 1.0E-4D) return;
                Vec3 u = f.cross(new Vec3(0.0D, 1.0D, 0.0D));
                if (u.lengthSqr() < 1.0E-4D) u = new Vec3(1.0D, 0.0D, 0.0D);
                u = u.normalize();
                Vec3 v = f.cross(u).normalize();
                Vec3 c = this.dolphin.getEyePosition().add(f.scale(1.3D + ring * 0.9D));
                double r = 0.55D + ring * 0.12D;
                for (int i = 0; i < 14; i++) {
                    double a = i * (Math.PI * 2.0D / 14.0D);
                    Vec3 p = c.add(u.scale(Math.cos(a) * r)).add(v.scale(Math.sin(a) * r));
                    server.sendParticles(ParticleTypes.BUBBLE, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
            }
            this.ticks++;
        }
    }

    // ---------------------------------------------------------------- goals
    private static Dolphin podLeader(Dolphin self) {
        List<Dolphin> pod = self.level().getEntitiesOfClass(Dolphin.class, self.getBoundingBox().inflate(32.0D), d -> d.isAlive());
        if (self.isBaby()) {
            // a calf stays with the nearest adult
            return pod.stream().filter(d -> !d.isBaby()).min(Comparator.comparingDouble(self::distanceToSqr)).orElse(null);
        }
        return pod.stream().filter(d -> !d.isBaby()).min(Comparator.comparingInt(Entity::getId)).orElse(null);
    }

    /** Keeps a dolphin within a few blocks of its pod's leader. */
    static class PodFollowGoal extends Goal {
        private final Dolphin dolphin;
        private Dolphin leader;

        PodFollowGoal(Dolphin dolphin) {
            this.dolphin = dolphin;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.dolphin.tickCount % 20 != this.dolphin.getId() % 20 || this.dolphin.getTarget() != null || !this.dolphin.isInWater()) return false;
            Dolphin lead = podLeader(this.dolphin);
            if (lead == null || lead == this.dolphin) return false;
            double min = this.dolphin.isBaby() ? 9.0D : 100.0D;
            if (this.dolphin.distanceToSqr(lead) < min) return false;
            this.leader = lead;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.leader != null && this.leader.isAlive() && this.dolphin.getTarget() == null && this.dolphin.isInWater()
                    && this.dolphin.distanceToSqr(this.leader) > (this.dolphin.isBaby() ? 4.0D : 25.0D);
        }

        @Override
        public void tick() {
            if (this.dolphin.tickCount % 10 == 0) {
                this.dolphin.getNavigation().moveTo(this.leader, 1.3D);
            }
        }

        @Override
        public void stop() {
            this.leader = null;
            this.dolphin.getNavigation().stop();
        }
    }

    /** When a nearby dolphin is in mid-leap, jump after it. */
    static class PodLeapGoal extends Goal {
        private final Dolphin dolphin;
        private Dolphin mate;

        PodLeapGoal(Dolphin dolphin) {
            this.dolphin = dolphin;
            this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.dolphin.tickCount % 10 != this.dolphin.getId() % 10) return false;
            if (!this.dolphin.isInWater() || this.dolphin.getTarget() != null) return false;
            if (!this.dolphin.level().isEmptyBlock(this.dolphin.blockPosition().above(2))) return false;
            for (Dolphin other : this.dolphin.level().getEntitiesOfClass(Dolphin.class, this.dolphin.getBoundingBox().inflate(10.0D))) {
                if (other != this.dolphin && !other.isInWater() && !other.onGround() && other.getDeltaMovement().horizontalDistanceSqr() > 0.005D) {
                    if (this.dolphin.getRandom().nextFloat() < 0.6F) {
                        this.mate = other;
                        return true;
                    }
                }
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            Vec3 m = this.mate.getDeltaMovement();
            double hx = m.x * 0.9D + (this.dolphin.getRandom().nextDouble() - 0.5D) * 0.1D;
            double hz = m.z * 0.9D + (this.dolphin.getRandom().nextDouble() - 0.5D) * 0.1D;
            this.dolphin.setDeltaMovement(hx, 0.55D + this.dolphin.getRandom().nextDouble() * 0.25D, hz);
            this.dolphin.level().playSound(null, this.dolphin.blockPosition(), SoundEvents.DOLPHIN_JUMP, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
    }

    /** Swims to a player who is running out of air and shoves them up toward the surface. */
    static class RescueSwimmerGoal extends Goal {
        private final Dolphin dolphin;
        private Player swimmer;
        private int cooldown;

        RescueSwimmerGoal(Dolphin dolphin) {
            this.dolphin = dolphin;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            if (this.dolphin.tickCount % 10 != this.dolphin.getId() % 10 || !this.dolphin.isInWater()) return false;
            Player p = this.dolphin.level().getNearestPlayer(this.dolphin, 14.0D);
            if (p == null || p.isCreative() || p.isSpectator() || !p.isUnderWater() || !p.canDrownInFluidType(net.neoforged.neoforge.common.NeoForgeMod.WATER_TYPE.value()) || p.getAirSupply() > 60) return false;
            this.swimmer = p;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.swimmer != null && this.swimmer.isAlive() && this.swimmer.isUnderWater() && this.swimmer.getAirSupply() < 150
                    && this.dolphin.distanceToSqr(this.swimmer) < 400.0D;
        }

        @Override
        public void tick() {
            this.dolphin.getLookControl().setLookAt(this.swimmer, 30.0F, 30.0F);
            if (this.dolphin.distanceToSqr(this.swimmer) > 4.0D) {
                this.dolphin.getNavigation().moveTo(this.swimmer, 1.6D);
            } else if (this.dolphin.tickCount % 4 == 0) {
                Vec3 m = this.swimmer.getDeltaMovement();
                this.swimmer.setDeltaMovement(m.x, Math.max(m.y, 0.3D), m.z);
                this.swimmer.hurtMarked = true;
                this.dolphin.setDeltaMovement(this.dolphin.getDeltaMovement().add(0.0D, 0.08D, 0.0D));
            }
        }

        @Override
        public void stop() {
            this.swimmer = null;
            this.cooldown = 200;
            this.dolphin.getNavigation().stop();
        }
    }
}
