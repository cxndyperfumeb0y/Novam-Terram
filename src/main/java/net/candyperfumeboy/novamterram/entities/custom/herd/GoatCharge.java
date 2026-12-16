package net.candyperfumeboy.novamterram.entities.custom.herd;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.animal.goat.Goat;

/**
 * Goats run on the brain system and have no goal list, so a plain setTarget does nothing to them. This sends an adult
 * goat running at a target through its walk-target memory and butts it when close, at most once a second.
 */
public final class GoatCharge {
    private static final String LAST_HIT = "NTGoatHitAt";

    private GoatCharge() {
    }

    /** Call every few ticks while the goat should be charging. */
    public static void charge(Goat goat, LivingEntity target) {
        charge(goat, target, true);
    }

    /** With harmful false the goat only butts and shoves (a duel between goats). */
    public static void charge(Goat goat, LivingEntity target, boolean harmful) {
        if (goat.isBaby() || !goat.isAlive() || !target.isAlive() || goat.level().isClientSide) {
            return;
        }
        goat.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, 1.6F, 1));
        goat.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(target, true));
        long now = goat.level().getGameTime();
        long last = goat.getPersistentData().contains(LAST_HIT) ? goat.getPersistentData().getLong(LAST_HIT) : -100L;
        if (goat.distanceToSqr(target) < 4.5D && now - last >= 20L) {
            goat.getPersistentData().putLong(LAST_HIT, now);
            if (harmful) {
                goat.doHurtTarget(target);
            } else {
                goat.playSound(net.minecraft.sounds.SoundEvents.GOAT_RAM_IMPACT, 1.0F, 1.0F);
            }
            double dx = target.getX() - goat.getX();
            double dz = target.getZ() - goat.getZ();
            target.knockback(0.8D, -dx, -dz);
        }
    }
}
