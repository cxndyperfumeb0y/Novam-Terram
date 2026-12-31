package net.candyperfumeboy.novamterram.entities.custom.projectile;

import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** A coconut thrown by a player (sneak and use): it knocks the target back, hurts a little and cracks open on whatever it hits and drops coconut flesh. */
public class ThrownCoconut extends ThrowableItemProjectile {
    public ThrownCoconut(EntityType<? extends ThrownCoconut> type, Level level) {
        super(type, level);
    }

    public ThrownCoconut(Level level, LivingEntity shooter) {
        super(NTEntities.THROWN_COCONUT.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return NTItems.COCONUT.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        result.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), 3.0F);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WOOD_BREAK, SoundSource.NEUTRAL, 0.8F, 1.3F);
            // the shell cracks open: one or two pieces of coconut flesh drop where it landed
            this.spawnAtLocation(new net.minecraft.world.item.ItemStack(NTItems.COCONUT_FLESH.get(), 1 + this.random.nextInt(2)));
            this.discard();
        }
    }
}
