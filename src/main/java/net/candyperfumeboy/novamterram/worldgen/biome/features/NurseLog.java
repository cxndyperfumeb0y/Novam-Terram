package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;

/**
 * The Misty Rainforest's nurse log: a big fallen trunk, wrapped in moss carpet, with sword ferns, wood sorrel, small
 * mushrooms and sometimes a skunk cabbage growing out of the top, and a ragged end with a few roots (the rotting log
 * that feeds the next generation of trees). Only touches natural ground.
 */
public class NurseLog extends Feature<BlockStateConfiguration> {
    public NurseLog(Codec<BlockStateConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<BlockStateConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        Direction dir = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
        BlockState log = context.config().state.setValue(RotatedPillarBlock.AXIS, dir.getAxis());
        int length = 6 + random.nextInt(6);

        BlockPos[] spots = new BlockPos[length];
        int count = 0;
        int lastY = Integer.MIN_VALUE;
        for (int i = 0; i < length; i++) {
            int x = origin.getX() + dir.getStepX() * i;
            int z = origin.getZ() + dir.getStepZ() * i;
            int gy = FeatureUtil.groundY(level, x, z);
            BlockPos ground = new BlockPos(x, gy - 1, z);
            if (!FeatureUtil.isTerrain(level.getBlockState(ground))) break;
            if (!level.getFluidState(ground.above()).isEmpty()) break;
            if (lastY != Integer.MIN_VALUE && Math.abs(gy - lastY) > 1) break;
            BlockPos spot = new BlockPos(x, gy, z);
            if (!FeatureUtil.canReplace(level.getBlockState(spot))) break;
            spots[count++] = spot;
            lastY = gy;
        }
        if (count < 5) {
            return false;
        }
        for (int i = 0; i < count; i++) {
            level.setBlock(spots[i], log, 2);
            // the log is thick: a second row of log beside it on some stretches
            if (random.nextFloat() < 0.25F) {
                BlockPos side = spots[i].relative(dir.getClockWise());
                if (FeatureUtil.canReplace(level.getBlockState(side)) && FeatureUtil.isTerrain(level.getBlockState(side.below()))) {
                    level.setBlock(side, log, 2);
                }
            }
        }
        for (int i = 0; i < count; i++) {
            BlockPos top = spots[i].above();
            if (!level.isEmptyBlock(top)) continue;
            float r = random.nextFloat();
            if (r < 0.40F) {
                level.setBlock(top, Blocks.MOSS_CARPET.defaultBlockState(), 2);
            } else if (r < 0.58F) {
                level.setBlock(top, NTBlocks.SWORD_FERN.get().defaultBlockState(), 2);
            } else if (r < 0.70F) {
                level.setBlock(top, NTBlocks.WOOD_SORREL.get().defaultBlockState(), 2);
            } else if (r < 0.80F) {
                level.setBlock(top, (random.nextBoolean() ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM).defaultBlockState(), 2);
            } else if (r < 0.84F) {
                level.setBlock(top, NTBlocks.SKUNK_CABBAGE.get().defaultBlockState(), 2);
            }
        }
        return true;
    }
}
