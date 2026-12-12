package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Ground shapes of the Silverbirch Taiga: fallen logs lying in the snow. (The silver birches themselves are
 * SilverbirchTree.) The Larch Muskeg uses the same log with larch wood.
 */
public final class SilverbirchTaiga {
    private SilverbirchTaiga() {}

    /**
     * A fallen trunk lying along the ground (3 to 7 blocks), in whatever log the config names, with a skin of old
     * snow on top of some of it. Used for the white birch logs of the Silverbirch Taiga and the larch logs of the Muskeg.
     */
    public static class FallenLog extends Feature<BlockStateConfiguration> {
        public FallenLog(Codec<BlockStateConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<BlockStateConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();
            Direction dir = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
            BlockState log = context.config().state.setValue(RotatedPillarBlock.AXIS, dir.getAxis());
            int length = 3 + random.nextInt(5);

            BlockPos[] spots = new BlockPos[length];
            int count = 0;
            int lastY = Integer.MIN_VALUE;
            for (int i = 0; i < length; i++) {
                int x = origin.getX() + dir.getStepX() * i;
                int z = origin.getZ() + dir.getStepZ() * i;
                int gy = FeatureUtil.groundY(level, x, z);
                BlockPos ground = new BlockPos(x, gy - 1, z);
                if (!FeatureUtil.isTerrain(level.getBlockState(ground)) && !level.getBlockState(ground).is(NTBlocks.PEAT.get())) break;
                if (!level.getFluidState(ground.above()).isEmpty()) break;
                if (lastY != Integer.MIN_VALUE && Math.abs(gy - lastY) > 1) break;
                BlockPos spot = new BlockPos(x, gy, z);
                if (!FeatureUtil.canReplace(level.getBlockState(spot))) break;
                spots[count++] = spot;
                lastY = gy;
            }
            if (count < 3) {
                return false;
            }
            for (int i = 0; i < count; i++) {
                level.setBlock(spots[i], log, 2);
                BlockPos top = spots[i].above();
                if (random.nextFloat() < 0.4F && level.isEmptyBlock(top)) {
                    level.setBlock(top, Blocks.SNOW.defaultBlockState(), 2);
                }
            }
            return true;
        }
    }
}
