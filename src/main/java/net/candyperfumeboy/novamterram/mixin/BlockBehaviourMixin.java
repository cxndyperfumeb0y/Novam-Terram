package net.candyperfumeboy.novamterram.mixin;

import net.candyperfumeboy.novamterram.entities.custom.bears.SpectacledBearEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A spectacled bear with a rider pushes straight through leaves: they have no collision for it, on the client and on
 * the server alike (the server checks the rider's movement against the same shapes, so it must agree).
 */
@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourMixin {
    @Inject(method = "getCollisionShape", at = @At("HEAD"), cancellable = true)
    private void novamterram$leavesLetBearsThrough(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context,
                                                   CallbackInfoReturnable<VoxelShape> cir) {
        // this runs for every collision shape of every block: the cheap type checks go first, the tag lookup last
        if (context instanceof EntityCollisionContext entityContext
                && entityContext.getEntity() instanceof SpectacledBearEntity bear && bear.canPassLeaves()
                && state.is(BlockTags.LEAVES)) {
            cir.setReturnValue(Shapes.empty());
        }
    }
}
