package net.candyperfumeboy.novamterram.block.custom;

import net.candyperfumeboy.novamterram.util.Ground;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A cactus turned to stone. It behaves exactly like a cactus: it grows up to three tall, hurts anything that
 * touches it, breaks if a solid block is beside it, and stands on sand (and on itself) but not on anything else.
 * It is a separate class so that it grows more of itself and can be stacked on itself.
 */
public class PetrifiedCactusBlock extends CactusBlock {
    public PetrifiedCactusBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos side = pos.relative(direction);
            if (Ground.solid(level, side) || level.getFluidState(side).is(FluidTags.LAVA)) {
                return false;
            }
        }
        BlockState below = level.getBlockState(pos.below());
        boolean ground = below.is(this) || below.is(Blocks.CACTUS) || below.is(BlockTags.SAND);
        return ground && level.getFluidState(pos.above()).isEmpty();
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos above = pos.above();
        if (!level.isEmptyBlock(above)) {
            return;
        }
        int height = 1;
        while (level.getBlockState(pos.below(height)).is(this)) {
            height++;
        }
        if (height >= 3) {
            return;
        }
        int age = state.getValue(AGE);
        if (age == 15) {
            level.setBlockAndUpdate(above, this.defaultBlockState());
            BlockState reset = state.setValue(AGE, 0);
            level.setBlock(pos, reset, 4);
            level.neighborChanged(reset, above, this, pos, false);
        } else {
            level.setBlock(pos, state.setValue(AGE, age + 1), 4);
        }
    }
}
