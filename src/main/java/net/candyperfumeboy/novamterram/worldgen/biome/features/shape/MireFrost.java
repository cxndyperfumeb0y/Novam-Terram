package net.candyperfumeboy.novamterram.worldgen.biome.features.shape;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A frozen patch in the Mirror Mire: a ragged-edged sheet of ice over the pools with a few open leads of dark water,
 * a hush of single-layer snow on the mud humps, and sometimes a small spire of blue ice standing in the middle.
 * The rest of the mire stays thawed, so the biome is a patchwork of black water and pale ice.
 */
public class MireFrost extends Feature<NoneFeatureConfiguration> {
    public MireFrost(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int radius = 5 + random.nextInt(4);
        double phase = random.nextDouble() * Math.PI * 2;
        boolean any = false;
        BlockPos spire = null;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                double angle = Math.atan2(dz, dx);
                double edge = radius * (0.78 + 0.22 * Math.sin(angle * 3 + phase)) - random.nextDouble() * 0.8;
                if (d > edge) {
                    continue;
                }
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                BlockPos top = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1, z);
                BlockState state = level.getBlockState(top);
                if (state.is(Blocks.WATER)) {
                    if (d > 2 && random.nextFloat() < 0.07F) {
                        continue;   // an open lead of black water
                    }
                    level.setBlock(top, random.nextFloat() < 0.1F ? Blocks.PACKED_ICE.defaultBlockState() : Blocks.ICE.defaultBlockState(), 2);
                    if (spire == null && d < 2.5 && random.nextFloat() < 0.5F) {
                        spire = top;
                    }
                    any = true;
                } else if ((state.is(Blocks.MUD) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT)) && level.isEmptyBlock(top.above())
                        && random.nextFloat() < 0.7F) {
                    level.setBlock(top.above(), Blocks.SNOW.defaultBlockState(), 2);   // one layer only
                    any = true;
                }
            }
        }
        if (spire != null && random.nextFloat() < 0.6F) {
            int height = 2 + random.nextInt(3);
            for (int i = 1; i <= height; i++) {
                BlockPos p = spire.above(i);
                if (!level.isEmptyBlock(p) && !level.getBlockState(p).is(Blocks.SNOW)) {
                    break;
                }
                level.setBlock(p, i == height ? Blocks.PACKED_ICE.defaultBlockState() : Blocks.BLUE_ICE.defaultBlockState(), 2);
            }
        }
        return any;
    }
}
