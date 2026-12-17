package net.candyperfumeboy.novamterram.block.custom;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Banana leaves. Placed by the banana tree as persistent leaves. They also grow a new blossom now and then under
 * themselves, but only right beside a banana stem, so bunches always hang next to the stem.
 */
public class BananaLeavesBlock extends LeavesBlock {
    public BananaLeavesBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        if (random.nextFloat() < 0.04F && level.isEmptyBlock(pos.below())) {
            BlockPos under = pos.below();
            for (Direction side : Direction.Plane.HORIZONTAL) {
                if (level.getBlockState(under.relative(side)).is(NTBlocks.BANANA_STEM.get())) {
                    level.setBlock(under, NTBlocks.BANANA_HANGING.get().defaultBlockState(), 3);
                    return;
                }
            }
        }
    }
}
