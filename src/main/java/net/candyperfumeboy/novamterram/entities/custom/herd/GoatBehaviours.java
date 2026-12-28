package net.candyperfumeboy.novamterram.entities.custom.herd;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.entities.custom.bears.SpectacledBearEntity;
import net.candyperfumeboy.novamterram.entities.NTAttachments;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Goat behaviour beyond the feud with bears (that is in {@link NTHerdEvents}). Goats run on the brain system, so all of
 * this works by setting walk targets and by timed checks, staggered per goat so they never all run on the same tick.
 * <ul>
 *   <li>Climbing: at dawn and dusk goats head for the highest ground they can reach, and bed down up there at night.</li>
 *   <li>Herd: each goat has a rank; the highest rank in a group leads and the rest follow. Horned goats duel over rank,
 *       far more often in the rut (the last quarter of every 24 days), when they also shove leaves and snow aside.</li>
 *   <li>Alarm: a goat that sees a monster or a wolf bleats; horned goats charge monsters, the rest of the herd runs.</li>
 *   <li>Trust: goats fed wheat three times by the same player follow that player while they hold wheat.</li>
 *   <li>Weather: goats leave open ground when it rains or snows, shrug off freezing and take less fall damage.</li>
 *   <li>Bell: a goat belled by a player follows them, rings as it walks and never despawns.</li>
 * </ul>
 */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class GoatBehaviours {
    private static final String RANK = "NTRank";
    private static final String DUEL_WITH = "NTDuelWith";
    private static final String DUEL_END = "NTDuelEnd";
    private static final String DUEL_COOL = "NTDuelCool";
    private static final String BUTTS = "NTButts";
    private static final String ALARM_AT = "NTAlarmAt";
    private static final String FRIEND = "NTFriend";
    private static final String TRUST = "NTTrust";

    // ---------------------------------------------------------------- tick
    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        if (!(net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_GOAT_BEHAVIOURS))) return;
        if (!(event.getEntity() instanceof Goat goat) || goat.level().isClientSide || !goat.isAlive()) return;
        long t = goat.tickCount + goat.getId();
        if (goat.isLeashed()) return;

        if (t % 5 == 0) {
            duelTick(goat);
        }
        if (t % 20 == 0) {
            threats(goat);
            friendFollow(goat);
        }
        if (t % 40 == 0 && !busy(goat)) {
            weatherAndTerrain(goat);
        }
        if (t % 60 == 0 && !busy(goat)) {
            herdFollow(goat);
            bellFollow(goat);
        }
        if (t % 100 == 0 && !goat.isBaby()) {
            startDuel(goat);
        }
        if (t % 50 == 0 && goat.hasData(NTAttachments.GOAT_BELL.get())
                && goat.getDeltaMovement().horizontalDistanceSqr() > 0.0004D) {
            goat.level().playSound(null, goat.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.NEUTRAL,
                    0.6F, 1.2F + goat.getRandom().nextFloat() * 0.4F);
        }
    }

    private static boolean busy(Goat goat) {
        var brain = goat.getBrain();
        return brain.hasMemoryValue(MemoryModuleType.IS_PANICKING) || brain.hasMemoryValue(MemoryModuleType.RAM_TARGET)
                || brain.hasMemoryValue(MemoryModuleType.RAM_COOLDOWN_TICKS) && goat.getTarget() != null
                || goat.hurtTime > 0 || goat.getPersistentData().getLong(DUEL_END) > goat.level().getGameTime();
    }

    private static void walkTo(Goat goat, Vec3 pos, float speed) {
        goat.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(pos, speed, 1));
    }

    // ---------------------------------------------------------------- climbing, shelter, bedding down
    private static void weatherAndTerrain(Goat goat) {
        if (goat.hasData(NTAttachments.GOAT_BELL.get())) return;   // a belled goat stays with its keeper
        Level level = goat.level();
        BlockPos here = goat.blockPosition();
        long day = level.getDayTime() % 24000L;
        boolean dawnDusk = day < 1200L || day > 22800L || (day > 11800L && day < 13500L);
        boolean night = day >= 13500L && day <= 22800L;
        boolean wet = (level.isRaining() || level.isThundering()) && level.canSeeSky(here);

        if (wet && goat.getRandom().nextInt(2) == 0) {
            for (int i = 0; i < 10; i++) {
                BlockPos p = here.offset(goat.getRandom().nextInt(25) - 12, goat.getRandom().nextInt(5) - 2, goat.getRandom().nextInt(25) - 12);
                if (level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir() && !level.canSeeSky(p)
                        && level.getBlockState(p.below()).blocksMotion() && goat.getNavigation().createPath(p, 1) != null) {
                    walkTo(goat, Vec3.atBottomCenterOf(p), 1.1F);
                    return;
                }
            }
            return;
        }
        if (!dawnDusk && !night) return;
        BlockPos high = findHigh(goat, 14);
        if (high != null && high.getY() >= here.getY() + 2 && goat.getRandom().nextInt(2) == 0) {
            walkTo(goat, Vec3.atBottomCenterOf(high), 1.0F);
        } else if (night && high == null && goat.getRandom().nextInt(3) == 0) {
            // already on a high spot: bed down and stay put
            goat.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            goat.getNavigation().stop();
        }
    }

    private static BlockPos findHigh(Goat goat, int radius) {
        Level level = goat.level();
        BlockPos best = null;
        for (int i = 0; i < 8; i++) {
            int x = goat.getBlockX() + goat.getRandom().nextInt(radius * 2 + 1) - radius;
            int z = goat.getBlockZ() + goat.getRandom().nextInt(radius * 2 + 1) - radius;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos p = new BlockPos(x, y, z);
            if (y > goat.getBlockY() + 1 && level.getBlockState(p.below()).blocksMotion() && level.getBlockState(p).isAir()
                    && (best == null || y > best.getY()) && goat.getNavigation().createPath(p, 1) != null) {
                best = p;
            }
        }
        return best;
    }

    // ---------------------------------------------------------------- herd, rank and duels
    private static int rank(Goat goat) {
        var data = goat.getPersistentData();
        if (!data.contains(RANK)) {
            data.putInt(RANK, goat.getRandom().nextInt(300) + (goat.hasLeftHorn() ? 100 : 0) + (goat.hasRightHorn() ? 100 : 0));
        }
        return data.getInt(RANK) + (goat.hasData(NTAttachments.GOAT_BELL.get()) ? 1000 : 0);
    }

    private static List<Goat> adultsNear(Goat goat, double range) {
        return goat.level().getEntitiesOfClass(Goat.class, goat.getBoundingBox().inflate(range), g -> g.isAlive() && !g.isBaby());
    }

    private static Goat leaderOf(Goat goat) {
        Goat lead = null;
        for (Goat g : adultsNear(goat, 20.0D)) {
            if (lead == null || rank(g) > rank(lead)) lead = g;
        }
        return lead;
    }

    private static void herdFollow(Goat goat) {
        Goat lead = leaderOf(goat);
        if (lead == null || lead == goat) return;
        double far = goat.isBaby() ? 36.0D : 144.0D;
        if (goat.distanceToSqr(lead) > far && goat.distanceToSqr(lead) < 900.0D) {
            walkTo(goat, lead.position(), 1.0F);
        }
    }

    private static boolean horned(Goat goat) {
        return goat.hasLeftHorn() || goat.hasRightHorn();
    }

    private static boolean inRut(Level level) {
        return (level.getDayTime() / 24000L) % 24L >= 18L;
    }

    private static void startDuel(Goat goat) {
        var data = goat.getPersistentData();
        Level level = goat.level();
        long now = level.getGameTime();
        if (!horned(goat) || data.getLong(DUEL_END) > now || data.getLong(DUEL_COOL) > now || goat.getTarget() != null) return;
        if (goat.getRandom().nextInt(inRut(level) ? 3 : 25) != 0) return;
        for (Goat other : adultsNear(goat, 12.0D)) {
            if (other == goat || !horned(other) || other.getPersistentData().getLong(DUEL_END) > now
                    || other.getPersistentData().getLong(DUEL_COOL) > now) continue;
            if (Math.abs(rank(other) - rank(goat)) > 250) continue;   // a young ram does not challenge the lead
            data.putString(DUEL_WITH, other.getUUID().toString());
            data.putLong(DUEL_END, now + 140L);
            data.putInt(BUTTS, 0);
            other.getPersistentData().putLong(DUEL_END, now + 140L);
            goat.playSound(SoundEvents.GOAT_LONG_JUMP, 1.0F, 0.8F);
            return;
        }
    }

    private static void duelTick(Goat goat) {
        var data = goat.getPersistentData();
        if (!data.contains(DUEL_WITH) || data.getString(DUEL_WITH).isEmpty()) return;
        Level level = goat.level();
        long now = level.getGameTime();
        Goat other = null;
        try {
            if (level instanceof net.minecraft.server.level.ServerLevel server
                    && server.getEntity(UUID.fromString(data.getString(DUEL_WITH))) instanceof Goat g) other = g;
        } catch (IllegalArgumentException ignored) {
            // a bad saved id just ends the duel
        }
        if (other == null || !other.isAlive() || now >= data.getLong(DUEL_END) || data.getInt(BUTTS) >= 4) {
            endDuel(goat, other);
            return;
        }
        int before = (int) (goat.getPersistentData().getLong("NTGoatHitAt") + other.getPersistentData().getLong("NTGoatHitAt"));
        GoatCharge.charge(goat, other, false);
        GoatCharge.charge(other, goat, false);
        int after = (int) (goat.getPersistentData().getLong("NTGoatHitAt") + other.getPersistentData().getLong("NTGoatHitAt"));
        if (after != before) {
            data.putInt(BUTTS, data.getInt(BUTTS) + 1);
            if (inRut(level) && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && goat.getRandom().nextInt(4) == 0) {
                BlockPos front = goat.blockPosition().relative(goat.getDirection());
                for (BlockPos p : new BlockPos[] {front, front.above()}) {
                    BlockState state = level.getBlockState(p);
                    if (state.is(BlockTags.LEAVES) || state.is(Blocks.POWDER_SNOW) || state.is(Blocks.SNOW) || state.is(BlockTags.REPLACEABLE_BY_TREES)) {
                        level.destroyBlock(p, true, goat);
                    }
                }
            }
        }
    }

    private static void endDuel(Goat goat, Goat other) {
        var data = goat.getPersistentData();
        long now = goat.level().getGameTime();
        data.putString(DUEL_WITH, "");
        data.putLong(DUEL_END, 0L);
        data.putLong(DUEL_COOL, now + 4000L);
        if (other == null || !other.isAlive()) return;
        other.getPersistentData().putLong(DUEL_END, 0L);
        other.getPersistentData().putLong(DUEL_COOL, now + 4000L);
        double a = goat.getHealth() / goat.getMaxHealth() * 100.0D + rank(goat) + goat.getRandom().nextInt(60);
        double b = other.getHealth() / other.getMaxHealth() * 100.0D + rank(other) + goat.getRandom().nextInt(60);
        Goat winner = a >= b ? goat : other;
        Goat loser = winner == goat ? other : goat;
        winner.getPersistentData().putInt(RANK, rank(winner) - (winner.hasData(NTAttachments.GOAT_BELL.get()) ? 1000 : 0) + 60);
        loser.getPersistentData().putInt(RANK, Math.max(0, rank(loser) - (loser.hasData(NTAttachments.GOAT_BELL.get()) ? 1000 : 0) - 250));
        // the loser backs off, away from the winner
        Vec3 away = DefaultRandomPos.getPosAway(loser, 14, 6, winner.position());
        if (away != null) walkTo(loser, away, 1.2F);
        winner.playSound(SoundEvents.GOAT_AMBIENT, 1.2F, 0.7F);
    }

    // ---------------------------------------------------------------- alarm
    private static void threats(Goat goat) {
        if (goat.isBaby() && goat.getRandom().nextInt(3) != 0) return;
        Level level = goat.level();
        LivingEntity threat = null;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, goat.getBoundingBox().inflate(10.0D, 4.0D, 10.0D),
                x -> x.isAlive() && (x instanceof Monster || x instanceof Wolf w && !w.isTame()) && !(x instanceof SpectacledBearEntity))) {
            if (threat == null || e.distanceToSqr(goat) < threat.distanceToSqr(goat)) threat = e;
        }
        if (threat == null) return;
        long now = level.getGameTime();
        var data = goat.getPersistentData();
        boolean first = now - data.getLong(ALARM_AT) > 200L;
        if (first) {
            data.putLong(ALARM_AT, now);
            goat.playSound(SoundEvents.GOAT_SCREAMING_AMBIENT, 1.4F, 0.9F + goat.getRandom().nextFloat() * 0.3F);
            for (Goat member : level.getEntitiesOfClass(Goat.class, goat.getBoundingBox().inflate(16.0D))) {
                react(member, threat);
            }
        } else {
            react(goat, threat);
        }
    }

    /** Horned adults charge monsters (not creepers); everyone else, and every goat facing a wolf, runs. */
    private static void react(Goat goat, LivingEntity threat) {
        if (goat.hasData(NTAttachments.GOAT_BELL.get()) && goat.isBaby()) return;
        if (!goat.isBaby() && horned(goat) && threat instanceof Monster && !(threat instanceof Creeper)) {
            GoatCharge.charge(goat, threat);
            return;
        }
        Vec3 away = DefaultRandomPos.getPosAway(goat, 16, 7, threat.position());
        if (away != null) walkTo(goat, away, 1.5F);
    }

    // ---------------------------------------------------------------- trust (wheat) and the bell
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onFeed(PlayerInteractEvent.EntityInteract event) {
        if (!net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_GOAT_BEHAVIOURS)) return;
        if (!(event.getTarget() instanceof Goat goat) || goat.level().isClientSide || goat.isBaby()) return;
        Player player = event.getEntity();
        if (!event.getItemStack().is(Items.WHEAT)) return;
        var data = goat.getPersistentData();
        String id = player.getUUID().toString();
        if (!id.equals(data.getString(FRIEND))) {
            data.putString(FRIEND, id);
            data.putInt(TRUST, 0);
        }
        data.putInt(TRUST, data.getInt(TRUST) + 1);
    }

    private static void friendFollow(Goat goat) {
        var data = goat.getPersistentData();
        if (data.getInt(TRUST) < 3 || busy(goat) || goat.hasData(NTAttachments.GOAT_BELL.get())) return;
        try {
            Player friend = goat.level().getPlayerByUUID(UUID.fromString(data.getString(FRIEND)));
            if (friend != null && friend.distanceToSqr(goat) < 144.0D && friend.distanceToSqr(goat) > 6.0D
                    && (friend.getMainHandItem().is(Items.WHEAT) || friend.getOffhandItem().is(Items.WHEAT))) {
                walkTo(goat, friend.position(), 1.1F);
                goat.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(friend, true));
            }
        } catch (IllegalArgumentException ignored) {
            // no friend saved
        }
    }

    @SubscribeEvent
    public static void onBell(PlayerInteractEvent.EntityInteract event) {
        if (!(net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_GOAT_BEHAVIOURS))) return;
        if (!(event.getTarget() instanceof Goat goat) || goat.level().isClientSide) return;
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        boolean belled = goat.hasData(NTAttachments.GOAT_BELL.get());
        if (!belled && stack.is(NTItems.GOAT_BELL.get()) && !goat.isBaby()) {
            goat.setData(NTAttachments.GOAT_BELL.get(), player.getUUID().toString());
            goat.setPersistenceRequired();
            if (!player.getAbilities().instabuild) stack.shrink(1);
            goat.level().playSound(null, goat.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.NEUTRAL, 1.0F, 1.5F);
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        } else if (belled && stack.isEmpty() && player.isSecondaryUseActive()) {
            goat.removeData(NTAttachments.GOAT_BELL.get());
            if (!player.getInventory().add(new ItemStack(NTItems.GOAT_BELL.get()))) player.drop(new ItemStack(NTItems.GOAT_BELL.get()), false);
            goat.level().playSound(null, goat.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.NEUTRAL, 0.8F, 1.0F);
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private static void bellFollow(Goat goat) {
        // getData would create (and then fail to save) a null value on a goat with no bell, so ask first
        if (!goat.hasData(NTAttachments.GOAT_BELL.get())) return;
        String owner = goat.getData(NTAttachments.GOAT_BELL.get());
        if (owner == null) return;
        try {
            Player player = goat.level().getPlayerByUUID(UUID.fromString(owner));
            if (player != null) {
                double d = player.distanceToSqr(goat);
                if (d > 100.0D && d < 1600.0D) walkTo(goat, player.position(), 1.0F);
            }
        } catch (IllegalArgumentException ignored) {
            // damaged owner id: the goat just stays where it is
        }
    }

    // ---------------------------------------------------------------- toughness
    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (!(net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_GOAT_BEHAVIOURS))) return;
        if (event.getEntity() instanceof Goat) {
            event.setDamageMultiplier(event.getDamageMultiplier() * 0.5F);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingIncomingDamageEvent event) {
        if (!(net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_GOAT_BEHAVIOURS))) return;
        if (!(event.getEntity() instanceof Goat goat)) return;
        if (event.getSource().is(DamageTypes.FREEZE)) {
            event.setCanceled(true);
        } else if (goat.level().getBiome(goat.blockPosition()).value().coldEnoughToSnow(goat.blockPosition())) {
            event.setAmount(event.getAmount() * 0.85F);
        }
    }
}
