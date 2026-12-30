package net.candyperfumeboy.novamterram.worldgen.biome.features.landmark;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.SpireConfiguration;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.landmark.LandmarkGround.surface;

/**
 * A shallow bowl with a raised rim. Min and max height are the radius range. The body is the floor; the crown is
 * the rim.
 */
public class Crater extends Feature<SpireConfiguration> {
    public Crater(Codec<SpireConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<SpireConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        SpireConfiguration config = context.config();
        BlockPos origin = context.origin();

        int baseY = surface(level, origin.getX(), origin.getZ());
        if (baseY == Integer.MIN_VALUE) {
            return false;
        }
        int radius = FeatureUtil.between(random, config.minHeight(), config.maxHeight());
        int depth = Math.max(2, radius / 3);
        double rimWidth = 2.5;

        // Every point round the edge has to be dry ground at about the same height, or the bowl would drain or float
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6.0;
            int ey = surface(level, origin.getX() + (int) Math.round(Math.cos(a) * (radius + 2)),
                    origin.getZ() + (int) Math.round(Math.sin(a) * (radius + 2)));
            if (ey == Integer.MIN_VALUE || Math.abs(ey - baseY) > 2) {
                return false;
            }
        }

        int reach = (int) Math.ceil(radius + rimWidth);
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int ground = surface(level, x, z);
                if (ground == Integer.MIN_VALUE || Math.abs(ground - baseY) > 3) {
                    continue;
                }
                if (dist <= radius) {
                    double t = dist / radius;
                    int cut = (int) Math.round(depth * (1.0 - t * t));
                    for (int y = ground - cut; y <= ground + 1; y++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        BlockState here = level.getBlockState(pos);
                        if (!here.isAir() && here.getFluidState().isEmpty()
                                && (FeatureUtil.canReplace(here) || FeatureUtil.isTerrain(here))) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                    BlockPos floor = new BlockPos(x, ground - cut - 1, z);
                    if (random.nextFloat() < 0.9F && FeatureUtil.isTerrain(level.getBlockState(floor))) {
                        level.setBlock(floor, config.body().getState(random, floor), 2);
                    }
                } else if (dist <= radius + rimWidth) {
                    double t = 1.0 - (dist - radius) / rimWidth;
                    int rise = Math.max(1, (int) Math.round(2 * t));
                    for (int k = 0; k < rise; k++) {
                        BlockPos pos = new BlockPos(x, ground + k, z);
                        BlockState rim = config.crown().orElse(config.body().getState(random, pos));
                        if (FeatureUtil.canReplace(level.getBlockState(pos))) {
                            level.setBlock(pos, rim, 2);
                        }
                    }
                }
            }
        }
        return true;
    }
}
