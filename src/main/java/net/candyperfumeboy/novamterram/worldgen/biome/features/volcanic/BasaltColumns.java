package net.candyperfumeboy.novamterram.worldgen.biome.features.volcanic;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A cluster of basalt columns, like the ones that form when a lava flow cools: tall in the middle, stepping down to single stubs at
 * the edge, each a different height, capped with smooth basalt. Dry ground only; placed before the trees.
 */
public class BasaltColumns extends Feature<NoneFeatureConfiguration> {
    public BasaltColumns(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int radius = 3 + random.nextInt(3);
        int tallest = 5 + random.nextInt(5);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int baseY = FeatureUtil.groundY(level, origin.getX(), origin.getZ());
        pos.set(origin.getX(), baseY - 1, origin.getZ());
        if (!FeatureUtil.isTerrain(level.getBlockState(pos)) || !level.getFluidState(pos.above()).isEmpty()) {
            return false;
        }
        boolean placed = false;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > radius || random.nextFloat() < 0.25F) continue;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int g = FeatureUtil.groundY(level, x, z);
                if (Math.abs(g - baseY) > 2 || !level.getFluidState(pos.set(x, g, z)).isEmpty()) continue;
                int height = 1 + (int) Math.round(tallest * Math.pow(1.0D - d / (radius + 1), 0.8D)) + random.nextInt(2);
                for (int h = 0; h < height; h++) {
                    boolean top = h == height - 1;
                    level.setBlock(pos.set(x, g + h, z), top && random.nextInt(3) > 0 ? Blocks.SMOOTH_BASALT.defaultBlockState() : column(random), 2);
                }
                // whatever grew beside the column, so nothing leans on it
                pos.set(x, g + height, z);
                if (!level.getBlockState(pos).isAir() && FeatureUtil.canReplace(level.getBlockState(pos))) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                }
                placed = true;
            }
        }
        return placed;
    }

    private static BlockState column(RandomSource random) {
        return random.nextInt(8) == 0 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.BASALT.defaultBlockState();
    }
}
