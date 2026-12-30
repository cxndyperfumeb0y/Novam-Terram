package net.candyperfumeboy.novamterram.worldgen.biome.features.shape;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * A tidal well in the rock of a stony shore: a narrow shaft from the surface down to the sea, flooded to sea level, with a
 * ragged collar of mossy stone. Only on solid rock a few blocks above the water.
 */
public class ShoreBlowhole extends Feature<NoneFeatureConfiguration> {
    private static final int SEA = 62;

    public ShoreBlowhole(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, origin.getX(), origin.getZ()) - 1;
        if (top < SEA + 3 || top > SEA + 14) {
            return false;
        }
        BlockPos surface = new BlockPos(origin.getX(), top, origin.getZ());
        BlockState ground = level.getBlockState(surface);
        if (!ground.is(Blocks.STONE) && !ground.is(Blocks.ANDESITE) && !ground.is(Blocks.GRAVEL) && !ground.is(Blocks.COBBLESTONE)) {
            return false;
        }
        List<BlockPos> shaft = new ArrayList<>();
        int[][] cells = {{0, 0}, {1, 0}, {0, 1}, {1, 1}};
        int count = 2 + random.nextInt(3);
        for (int c = 0; c < count; c++) {
            shaft.add(surface.offset(cells[c][0], 0, cells[c][1]));
        }
        List<BlockPos> water = new ArrayList<>();
        for (BlockPos column : shaft) {
            int colTop = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, column.getX(), column.getZ()) - 1;
            for (int y = colTop; y >= SEA - 3; y--) {
                BlockPos p = new BlockPos(column.getX(), y, column.getZ());
                if (y <= SEA) {
                    level.setBlock(p, Blocks.WATER.defaultBlockState(), 2);
                    water.add(p);
                } else {
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        FeatureUtil.sealWater(level, water, Blocks.ANDESITE.defaultBlockState());
        // the collar
        for (BlockPos column : shaft) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos p = column.offset(dx, 0, dz);
                    if (shaft.contains(p)) {
                        continue;
                    }
                    int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, p.getX(), p.getZ()) - 1;
                    BlockPos rim = new BlockPos(p.getX(), y, p.getZ());
                    if (level.getBlockState(rim).getFluidState().isEmpty() && random.nextFloat() < 0.6F) {
                        level.setBlock(rim, random.nextBoolean() ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState(), 2);
                    }
                }
            }
        }
        return true;
    }
}
