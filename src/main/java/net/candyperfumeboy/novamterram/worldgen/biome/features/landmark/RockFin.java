package net.candyperfumeboy.novamterram.worldgen.biome.features.landmark;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.SpireConfiguration;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.landmark.LandmarkGround.rock;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.landmark.LandmarkGround.surface;

/** A long thin wall of rock that rises in the middle and sinks at both ends. Height is the tallest point. */
public class RockFin extends Feature<SpireConfiguration> {
    public RockFin(Codec<SpireConfiguration> codec) {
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
        boolean alongX = random.nextBoolean();
        int half = 7 + random.nextInt(6);                    // 7 to 12
        int thickness = 2 + random.nextInt(2);
        int peak = FeatureUtil.between(random, config.minHeight(), config.maxHeight());
        double phase = random.nextDouble() * 6.28;
        double drift = random.nextDouble() * 6.28;
        int placed = 0;

        for (int u = -half; u <= half; u++) {
            double t = Math.abs(u) / (double) half;
            double profile = (1.0 - t * t) * (0.8 + 0.2 * Math.sin(u * 0.8 + phase));
            int h = Math.max(1, (int) Math.round(peak * profile));
            int sideways = (int) Math.round(2.0 * Math.sin(u * 0.22 + drift));
            for (int w = 0; w < thickness; w++) {
                int along = origin.getX() + (alongX ? u : sideways + w);
                int across = origin.getZ() + (alongX ? sideways + w : u);
                int ground = surface(level, along, across);
                if (ground == Integer.MIN_VALUE) {
                    continue;
                }
                int colTop = Math.max(ground, baseY + h - ((w == 0 || w == thickness - 1) && thickness > 2 ? 1 : 0));
                for (int y = ground - 1; y <= colTop; y++) {
                    if (y == colTop && config.crown().isPresent() && random.nextFloat() < 0.6F) {
                        level.setBlock(new BlockPos(along, y, across), config.crown().get(), 2);
                    } else {
                        rock(level, random, config, along, y, across);
                    }
                }
                placed++;
            }
        }
        return placed > 10;
    }
}
