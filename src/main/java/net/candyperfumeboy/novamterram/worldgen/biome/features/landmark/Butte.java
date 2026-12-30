package net.candyperfumeboy.novamterram.worldgen.biome.features.landmark;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.SpireConfiguration;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.landmark.LandmarkGround.buriedFind;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.landmark.LandmarkGround.rock;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.landmark.LandmarkGround.surface;

/**
 * A flat-topped hill with steep sides, a skirt of rubble round the foot and stripes of colour up the face.
 * Height is the height of the cliff; the crown is the top layer (with its plant, now and then).
 */
public class Butte extends Feature<SpireConfiguration> {
    private static final int SKIRT = 4;

    public Butte(Codec<SpireConfiguration> codec) {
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
        int height = FeatureUtil.between(random, config.minHeight(), config.maxHeight());
        int radius = 5 + random.nextInt(4);                  // 5 to 8, plus the skirt, never more than 12
        double p1 = random.nextDouble() * 6.28;
        double p2 = random.nextDouble() * 6.28;
        int top = baseY + height;
        int placed = 0;

        int reach = radius + SKIRT;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                double angle = Math.atan2(dz, dx);
                double edge = radius * (1.0 + 0.12 * Math.sin(angle * 3 + p1) + 0.08 * Math.sin(angle * 5 + p2));
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;

                int colTop;
                boolean flat = false;
                if (dist <= edge) {
                    colTop = top - (dist > edge - 1.5 && random.nextFloat() < 0.35F ? 1 : 0);
                    flat = true;
                } else if (dist <= edge + SKIRT) {
                    double t = 1.0 - (dist - edge) / SKIRT;
                    colTop = baseY + (int) Math.round(height * 0.4 * t * t);
                } else {
                    continue;
                }
                int ground = surface(level, x, z);
                if (ground == Integer.MIN_VALUE || colTop < ground) {
                    continue;
                }
                for (int y = ground; y <= colTop; y++) {
                    if (flat && y == colTop && config.crown().isPresent()) {
                        level.setBlock(new BlockPos(x, y, z), config.crown().get(), 2);
                    } else {
                        rock(level, random, config, x, y, z);
                    }
                }
                if (flat && config.crownPlant().isPresent() && dist < edge - 1 && random.nextFloat() < 0.12F) {
                    BlockPos above = new BlockPos(x, colTop + 1, z);
                    if (level.getBlockState(above).isAir()) {
                        level.setBlock(above, config.crownPlant().get(), 2);
                    }
                }
                placed++;
            }
        }
        if (placed > 30 && random.nextFloat() < 0.4F) {
            int fx = origin.getX() + radius + SKIRT - 1;
            int fy = surface(level, fx, origin.getZ());
            if (fy != Integer.MIN_VALUE) {
                buriedFind(level, random, new BlockPos(fx, fy - 1, origin.getZ()));   // at the foot, past the rubble
            }
        }
        return placed > 30;
    }
}
