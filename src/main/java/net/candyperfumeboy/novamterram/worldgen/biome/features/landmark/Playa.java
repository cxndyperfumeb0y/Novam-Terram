package net.candyperfumeboy.novamterram.worldgen.biome.features.landmark;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.SpireConfiguration;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.landmark.LandmarkGround.surface;

/**
 * A dry lakebed: a flat oval of cracked clay a block lower than the land round it. Min and max height are the radius range.
 * The body is the clay, the crown is the pale ring at the edge.
 */
public class Playa extends Feature<SpireConfiguration> {
    public Playa(Codec<SpireConfiguration> codec) {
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
        int rx = FeatureUtil.between(random, config.minHeight(), config.maxHeight());
        int rz = Math.max(5, (int) Math.round(rx * (0.6 + random.nextDouble() * 0.4)));
        if (random.nextBoolean()) {
            int swap = rx;
            rx = rz;
            rz = swap;
        }
        int placed = 0;
        for (int dx = -rx - 1; dx <= rx + 1; dx++) {
            for (int dz = -rz - 1; dz <= rz + 1; dz++) {
                double d = FeatureUtil.sq(dx / (double) rx) + FeatureUtil.sq(dz / (double) rz);
                if (d > 1.1) {
                    continue;
                }
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int ground = surface(level, x, z);
                if (ground == Integer.MIN_VALUE || Math.abs(ground - baseY) > 1) {
                    continue;
                }
                BlockPos top = new BlockPos(x, ground - 1, z);
                if (d > 0.8 + random.nextDouble() * 0.2) {
                    level.setBlock(top, config.crown().orElse(config.body().getState(random, top)), 2);
                } else {
                    if (d < 0.35 && FeatureUtil.isTerrain(level.getBlockState(top.below()))) {
                        level.setBlock(top, Blocks.AIR.defaultBlockState(), 2);        // the middle sinks a block
                        top = top.below();
                    }
                    level.setBlock(top, config.body().getState(random, top), 2);
                }
                BlockPos above = new BlockPos(x, ground, z);
                if (!level.getBlockState(above).isAir() && level.getBlockState(above).canBeReplaced()) {
                    level.setBlock(above, Blocks.AIR.defaultBlockState(), 2);
                }
                placed++;
            }
        }
        return placed > 25;
    }
}
