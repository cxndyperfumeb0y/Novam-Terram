package net.candyperfumeboy.novamterram.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

/**
 * A panda cub riding its mother is placed at the very top of her bounding box, which is a quarter of a block above her back, so
 * it floated. The cub's own attachment point is moved down so it sits on her back. (This adds an override; nothing is injected.)
 */
@Mixin(Panda.class)
public abstract class PandaMixin extends Animal {
    protected PandaMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    public Vec3 getVehicleAttachmentPoint(Entity vehicle) {
        Vec3 base = super.getVehicleAttachmentPoint(vehicle);
        return this.isBaby() && vehicle instanceof Panda ? base.add(0.0D, 0.25D, 0.0D) : base;
    }
}
