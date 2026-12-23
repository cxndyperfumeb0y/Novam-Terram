package net.candyperfumeboy.novamterram.entities.custom.herd;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.item.NTItemTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import net.candyperfumeboy.novamterram.entities.custom.bears.SpectacledBearEntity;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.List;

/**
 * Llama and goat revamp (the coat markings are in {@link HerdMarkingLayer}):
 *  - wild llamas get a coat that suits their biome;
 *  - shears take wool from a llama and hair from a goat, which grows back after about ten minutes;
 *  - the plants of the tags novamterram:llama_forage and goat_forage can be fed to them: a kid or cria grows faster, an adult heals;
 *  - goat kids leap about, and a herd of llamas turns on a monster or wolf that hurts one of them.
 */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class NTHerdEvents {
    private static final String SHEARED_AT = "NTShearedAt";
    private static final long REGROW_TICKS = 12000L;

    // ---- coats that suit the biome ----
    // Vanilla picks the llama's colour while it finishes the spawn, which is AFTER this event, so a coat set here was always
    // overwritten. The wish is noted on the llama now and carried out when it joins the world (the same way the horses do it).
    private static final String COAT_PENDING = "NTLlamaCoatPending";

    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (!(net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_LLAMA_BEHAVIOURS))) return;
        if (!(event.getEntity() instanceof Llama llama)) return;
        MobSpawnType type = event.getSpawnType();
        if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION) return;
        llama.getPersistentData().putBoolean(COAT_PENDING, true);
    }

    @SubscribeEvent
    public static void onLlamaJoin(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof Llama llama)) return;
        if (!llama.getPersistentData().getBoolean(COAT_PENDING)) return;
        llama.getPersistentData().remove(COAT_PENDING);
        BlockPos pos = llama.blockPosition();
        Holder<Biome> biome = event.getLevel().getBiome(pos);
        RandomSource random = llama.getRandom();
        Llama.Variant[] choices;
        if (biome.value().coldEnoughToSnow(pos)) {
            choices = new Llama.Variant[]{Llama.Variant.WHITE, Llama.Variant.WHITE, Llama.Variant.GRAY};
        } else if (pos.getY() > 110) {
            choices = new Llama.Variant[]{Llama.Variant.BROWN, Llama.Variant.GRAY, Llama.Variant.BROWN, Llama.Variant.WHITE};
        } else if (biome.value().getBaseTemperature() >= 1.0F) {
            choices = new Llama.Variant[]{Llama.Variant.CREAMY, Llama.Variant.CREAMY, Llama.Variant.BROWN};
        } else {
            return;   // everywhere else the vanilla random coat stays
        }
        llama.setVariant(choices[random.nextInt(choices.length)]);
    }

    // ---- shears and forage ----
    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_GOAT_BEHAVIOURS) || net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_LLAMA_BEHAVIOURS))) return;
        if (!(event.getTarget() instanceof Animal animal) || !(animal instanceof Llama || animal instanceof Goat)) return;
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        boolean isLlama = animal instanceof Llama;
        if (stack.is(Items.SHEARS) && !animal.isBaby()) {
            long now = animal.level().getGameTime();
            long last = animal.getPersistentData().contains(SHEARED_AT) ? animal.getPersistentData().getLong(SHEARED_AT) : -REGROW_TICKS;
            if (now - last < REGROW_TICKS) return;   // nothing to shear yet: the normal interaction goes ahead
            if (!animal.level().isClientSide) {
                animal.getPersistentData().putLong(SHEARED_AT, now);
                animal.level().playSound(null, animal, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 1.0F);
                ItemStack drop = isLlama ? new ItemStack(woolFor((Llama) animal), 1 + animal.getRandom().nextInt(3))
                        : new ItemStack(Items.STRING, 1 + animal.getRandom().nextInt(3));
                ItemEntity item = animal.spawnAtLocation(drop, 1.0F);
                if (item != null) {
                    item.setDeltaMovement(item.getDeltaMovement().add((animal.getRandom().nextFloat() - animal.getRandom().nextFloat()) * 0.1F,
                            animal.getRandom().nextFloat() * 0.05F, (animal.getRandom().nextFloat() - animal.getRandom().nextFloat()) * 0.1F));
                }
                EquipmentSlot slot = event.getHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                stack.hurtAndBreak(1, player, slot);
            }
            event.setCancellationResult(InteractionResult.sidedSuccess(animal.level().isClientSide));
            event.setCanceled(true);
            return;
        }
        if (stack.is(isLlama ? NTItemTags.LLAMA_FORAGE : NTItemTags.GOAT_FORAGE)) {
            boolean kid = animal.isBaby();
            if (!kid && animal.getHealth() >= animal.getMaxHealth()) return;   // nothing to gain
            if (!animal.level().isClientSide) {
                if (kid) {
                    animal.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-animal.getAge()), true);
                } else {
                    animal.heal(4.0F);
                }
                if (!player.getAbilities().instabuild) stack.shrink(1);
                animal.playSound(SoundEvents.GENERIC_EAT, 1.0F, 1.0F);
                if (animal.level() instanceof ServerLevel server) {
                    server.sendParticles(ParticleTypes.HAPPY_VILLAGER, animal.getRandomX(1.0D), animal.getRandomY() + 0.5D,
                            animal.getRandomZ(1.0D), 5, 0.3D, 0.3D, 0.3D, 0.0D);
                }
            }
            event.setCancellationResult(InteractionResult.sidedSuccess(animal.level().isClientSide));
            event.setCanceled(true);
        }
    }

    private static net.minecraft.world.item.Item woolFor(Llama llama) {
        return switch (llama.getVariant()) {
            case BROWN -> Items.BROWN_WOOL;
            case GRAY -> Items.GRAY_WOOL;
            default -> Items.WHITE_WOOL;
        };
    }

    // ---- behaviour ----
    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        if (!(net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_GOAT_BEHAVIOURS))) return;
        if (event.getEntity() instanceof Goat goat && goat.isBaby() && !goat.level().isClientSide
                && goat.onGround() && goat.tickCount % 20 == 0 && goat.getRandom().nextInt(4) == 0) {
            Vec3 motion = goat.getDeltaMovement();
            goat.setDeltaMovement(motion.x, 0.45D, motion.z);   // a kid leaps for no reason
            goat.hasImpulse = true;
        }
    }

    /** Goats hate spectacled bears: an adult goat that sees one charges it. */
    @SubscribeEvent
    public static void onGoatFeud(EntityTickEvent.Post event) {
        if (!(net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_GOAT_BEHAVIOURS))) return;
        if (!(event.getEntity() instanceof Goat goat) || goat.level().isClientSide || goat.isBaby()) return;
        if ((goat.tickCount + goat.getId()) % 5 != 0) return;
        List<SpectacledBearEntity> bears = goat.level().getEntitiesOfClass(SpectacledBearEntity.class, goat.getBoundingBox().inflate(12.0D, 4.0D, 12.0D),
                bear -> bear.isAlive() && !bear.isBaby());
        if (bears.isEmpty()) return;
        SpectacledBearEntity nearest = bears.get(0);
        for (SpectacledBearEntity bear : bears) {
            if (bear.distanceToSqr(goat) < nearest.distanceToSqr(goat)) nearest = bear;
        }
        GoatCharge.charge(goat, nearest);
        // the rest of the herd joins in
        for (Goat other : goat.level().getEntitiesOfClass(Goat.class, goat.getBoundingBox().inflate(10.0D))) {
            if (other != goat) GoatCharge.charge(other, nearest);
        }
    }

    /** A bear never turns on a goat: it runs from them (its avoid goal), it does not fight back. */
    @SubscribeEvent
    public static void onBearTarget(LivingChangeTargetEvent event) {
        if (!(net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_GOAT_BEHAVIOURS))) return;
        if (event.getEntity() instanceof SpectacledBearEntity && event.getNewAboutToBeSetTarget() instanceof Goat) {
            event.setCanceled(true);
        }
    }

    /** A hurt goat's herd charges whatever hurt it. */
    @SubscribeEvent
    public static void onGoatHurt(LivingIncomingDamageEvent event) {
        if (!(net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_GOAT_BEHAVIOURS))) return;
        if (!(event.getEntity() instanceof Goat victim) || victim.level().isClientSide) return;
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker) || attacker instanceof Goat || attacker instanceof Player) return;
        for (Goat member : victim.level().getEntitiesOfClass(Goat.class, victim.getBoundingBox().inflate(10.0D))) {
            GoatCharge.charge(member, attacker);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingIncomingDamageEvent event) {
        if (!(net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_LLAMA_BEHAVIOURS))) return;
        if (!(event.getEntity() instanceof Llama victim) || victim.level().isClientSide) return;
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) return;
        if (!(attacker instanceof Monster) && !(attacker instanceof net.minecraft.world.entity.animal.Wolf)) return;
        List<Llama> herd = victim.level().getEntitiesOfClass(Llama.class, victim.getBoundingBox().inflate(10.0D));
        for (Llama member : herd) {
            if (member != victim && !member.isBaby()) member.setTarget(attacker);
        }
    }
}
