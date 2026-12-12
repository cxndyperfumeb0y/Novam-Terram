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
 * Ground shapes of the Thaw Meadows: the melting patchwork of snow and turf.
 */
public final class ThawMeadows {
    private ThawMeadows() {}

    /**
     * Drifts of old snow lying in the hollows of the Thaw Meadows while the rest of the ground has melted out.
     * It is made from smooth waves over the world coordinates, so the patches line up across chunk borders,
     * deep in the middle of a drift and thin at its edge. Flowers and shrubs are never covered.
     */
    public static class Snow extends Feature<NoneFeatureConfiguration> {
        public Snow(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            ChunkPos chunk = new ChunkPos(context.origin());
            boolean any = false;

            for (int dx = 0; dx < 16; dx++) {
                for (int dz = 0; dz < 16; dz++) {
                    int x = chunk.getMinBlockX() + dx;
                    int z = chunk.getMinBlockZ() + dz;
                    double wave = Math.sin(x * 0.105 + 1.3) + Math.sin(z * 0.087 + 0.4) + Math.sin((x + z) * 0.063)
                            + 0.7 * Math.sin((x - 2 * z) * 0.121);
                    if (wave > 0.95) {
                        continue;   // melted out
                    }
                    int layers;
                    if (wave < -0.9) {
                        layers = 3 + random.nextInt(2);
                    } else if (wave < 0.0) {
                        layers = 2 + random.nextInt(2);
                    } else if (random.nextFloat() < 0.65F) {
                        layers = 1;
                    } else {
                        continue;
                    }
                    BlockPos ground = new BlockPos(x, FeatureUtil.groundY(level, x, z) - 1, z);
                    BlockPos at = ground.above();
                    if (!level.getBiome(at).is(NTBiomes.THAW_MEADOWS)) {
                        continue;
                    }
                    BlockState below = level.getBlockState(ground);
                    if (!below.is(Blocks.GRASS_BLOCK) && !below.is(Blocks.DIRT) && !below.is(Blocks.COARSE_DIRT)) {
                        continue;
                    }
                    if (!level.isEmptyBlock(at)) {
                        continue;   // a flower or shrub stands here: leave it uncovered
                    }
                    level.setBlock(at, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, layers), 2);
                    if (below.hasProperty(BlockStateProperties.SNOWY)) {
                        level.setBlock(ground, below.setValue(BlockStateProperties.SNOWY, true), 2);
                    }
                    any = true;
                }
            }
            return any;
        }
    }
}
