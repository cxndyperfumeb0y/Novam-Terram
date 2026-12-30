package net.candyperfumeboy.novamterram.worldgen.biome.features.landmark;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.SpireConfiguration;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.landmark.LandmarkGround.buriedChest;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.landmark.LandmarkGround.rock;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.landmark.LandmarkGround.surface;

/** A flattened boulder sitting on a narrow neck. Height is the neck; radiusRatio is not used. */
public class BalancedRock extends Feature<SpireConfiguration> {
    public BalancedRock(Codec<SpireConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<SpireConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        SpireConfiguration config = context.config();
        BlockPos origin = context.origin();

        int y = surface(level, origin.getX(), origin.getZ());
        if (y == Integer.MIN_VALUE) {
            return false;
        }
        int neck = FeatureUtil.between(random, config.minHeight(), config.maxHeight());
        int x = origin.getX();
        int z = origin.getZ();

        for (int k = -config.foundation() / 2; k < neck; k++) {
            rock(level, random, config, x, y + k, z);
            if (k < 2) {                                   // the foot is a little wider
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    rock(level, random, config, new BlockPos(x, y + k, z).relative(d));
                }
            }
        }

        if (random.nextFloat() < 0.5F) {
            buriedChest(level, random, new BlockPos(x, y - 3, z));    // under the neck, a few blocks down
        }

        int r = 3 + random.nextInt(2);
        double ry = r * 0.55;
        int cx = x + random.nextInt(3) - 1;                // not quite centred, so it looks precarious
        int cz = z + random.nextInt(3) - 1;
        int cy = y + neck + (int) Math.round(ry) - 1;
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -(int) Math.ceil(ry); dy <= (int) Math.ceil(ry); dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    double d = FeatureUtil.sq(dx / (double) r) + FeatureUtil.sq(dy / ry) + FeatureUtil.sq(dz / (double) r);
                    if (d <= 1.0 && (d < 0.85 || random.nextFloat() < 0.6F)) {
                        rock(level, random, config, cx + dx, cy + dy, cz + dz);
                    }
                }
            }
        }
        return true;
    }
}
