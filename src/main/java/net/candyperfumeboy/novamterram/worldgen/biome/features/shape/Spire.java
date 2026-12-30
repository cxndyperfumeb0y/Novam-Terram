package net.candyperfumeboy.novamterram.worldgen.biome.features.shape;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * A tower of rock. One feature, many looks: what it is made of, how tall, how pointed, whether it
 * leans, has stripes, a pinched neck and a wide cap (a hoodoo), or little neighbours, is all in the
 * {@link SpireConfiguration}. The sides are wobbled by noise so no two look alike.
 */
public class Spire extends Feature<SpireConfiguration> {
    public Spire(Codec<SpireConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<SpireConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        SpireConfiguration config = context.config();

        BlockPos base = FeatureUtil.groundBelow(level, context.origin());
        if (base == null) {
            return false;
        }

        int height = config.minHeight() + random.nextInt(config.maxHeight() - config.minHeight() + 1);
        int maxRadius = config.satellites() > 0 ? 5 : 7; // keeps the whole group inside the area a feature may touch
        int radius = Mth.clamp(Math.round(height * config.radiusRatio()) + random.nextInt(2), 2, maxRadius);

        build(level, random, config, base, height, radius);

        for (int i = random.nextInt(config.satellites() + 1); i > 0; i--) {
            double angle = random.nextDouble() * Mth.TWO_PI;
            double distance = radius + 1 + random.nextInt(2);
            BlockPos spot = base.offset((int) Math.round(Math.cos(angle) * distance), 6, (int) Math.round(Math.sin(angle) * distance));
            BlockPos ground = FeatureUtil.groundBelow(level, spot);
            if (ground != null && Math.abs(ground.getY() - base.getY()) <= 6) {
                int smaller = Math.max(4, (int) (height * (0.35 + 0.3 * random.nextDouble())));
                build(level, random, config, ground, smaller, Math.max(2, Math.round(radius * 0.6F)));
            }
        }
        return true;
    }

    private void build(WorldGenLevel level, RandomSource random, SpireConfiguration config, BlockPos base, int height, int baseRadius) {
        float phaseA = random.nextFloat() * Mth.TWO_PI;
        float phaseB = random.nextFloat() * Mth.TWO_PI;
        double leanAngle = random.nextDouble() * Mth.TWO_PI;
        int lean = config.lean() > 0 ? random.nextInt(config.lean() + 1) : 0;
        BlockPos tip = null;

        // 1. The tower, one ring at a time
        for (int y = 0; y < height; y++) {
            float t = (float) y / height;
            double radius = baseRadius * (1.0 - config.taper() * t);
            if (config.neck() > 0) {
                radius *= 1.0 - config.neck() * Math.sin(Math.PI * t);
            }
            if (config.cap() > 0 && y >= height - 2) {
                radius = baseRadius * 0.8 + config.cap();
            } else {
                radius = Math.max(radius, y == height - 1 ? 0.4 : 0.9);
            }

            // The lean grows toward the top
            int shiftX = (int) Math.round(Math.cos(leanAngle) * lean * t * t);
            int shiftZ = (int) Math.round(Math.sin(leanAngle) * lean * t * t);
            int reach = (int) Math.ceil(radius * 1.3 + 1);

            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    double angle = Math.atan2(dz, dx);
                    double wobble = 1.0 + 0.16 * Math.sin(3 * angle + phaseA) + 0.10 * Math.sin(5 * angle + phaseB);
                    double limit = radius * wobble + 0.5;
                    if (dx * dx + dz * dz > limit * limit) {
                        continue;
                    }
                    BlockPos pos = base.offset(shiftX + dx, y + 1, shiftZ + dz);
                    if (placeRock(level, random, config, pos) && y == height - 1 && dx == 0 && dz == 0) {
                        tip = pos;
                    }
                }
            }
        }

        // 2. The foundation, so it never hangs over a ledge
        for (int d = 0; d < config.foundation(); d++) {
            for (int dx = -baseRadius; dx <= baseRadius; dx++) {
                for (int dz = -baseRadius; dz <= baseRadius; dz++) {
                    if (dx * dx + dz * dz <= (baseRadius + 0.5) * (baseRadius + 0.5)) {
                        placeRock(level, random, config, base.offset(dx, -d, dz));
                    }
                }
            }
        }

        // 3. The crown
        if (tip != null && config.crown().isPresent()) {
            level.setBlock(tip, config.crown().get(), 2);
            if (config.crownPlant().isPresent() && level.isEmptyBlock(tip.above())) {
                level.setBlock(tip.above(), config.crownPlant().get(), 2);
            }
        }
    }

    /** Places one block of the formation if the spot is free (or is soft ground). */
    private boolean placeRock(WorldGenLevel level, RandomSource random, SpireConfiguration config, BlockPos pos) {
        BlockState existing = level.getBlockState(pos);
        if (!FeatureUtil.canReplace(existing) && !existing.is(BlockTags.DIRT) && !existing.is(BlockTags.SAND)) {
            return false;
        }
        BlockState state = config.body().getState(random, pos);
        if (config.band().isPresent() && Math.floorMod(pos.getY(), config.bandPeriod()) < config.bandThickness()) {
            state = config.band().get();
        }
        level.setBlock(pos, state, 2);
        return true;
    }
}
