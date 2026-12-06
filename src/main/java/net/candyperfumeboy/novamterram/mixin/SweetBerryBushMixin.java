package net.candyperfumeboy.novamterram.mixin;

import net.candyperfumeboy.novamterram.entities.custom.foxes.AbstractNTFox;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla only lets the vanilla fox (and bees) walk through sweet berry bushes unharmed. This gives the
 * Novam Terram foxes the same treatment: no slowdown and no damage.
 */
@Mixin(SweetBerryBushBlock.class)
public abstract class SweetBerryBushMixin {

    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void nt$foxesIgnoreBerries(BlockState state, Level level, BlockPos pos, Entity entity, CallbackInfo ci) {
        if (entity instanceof AbstractNTFox) {
            ci.cancel();
        }
    }
}
