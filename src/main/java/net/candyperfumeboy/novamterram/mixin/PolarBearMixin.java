package net.candyperfumeboy.novamterram.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

/**
 * A polar bear cub riding its mother is placed at the very top of her bounding box, which is about a third of a block above her back, so
 * it floated. The cub's own attachment point is moved down so it sits on her back. (This adds an override; nothing is injected.)
 */
@Mixin(PolarBear.class)
public abstract class PolarBearMixin extends Animal {
    protected PolarBearMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    public Vec3 getVehicleAttachmentPoint(Entity vehicle) {
        Vec3 base = super.getVehicleAttachmentPoint(vehicle);
        return this.isBaby() && vehicle instanceof PolarBear ? base.add(0.0D, 0.32D, 0.0D) : base;
    }
}
