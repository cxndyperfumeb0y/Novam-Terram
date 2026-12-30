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

import static net.candyperfumeboy.novamterram.worldgen.biome.features.landmark.LandmarkGround.buriedFind;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.landmark.LandmarkGround.rock;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.landmark.LandmarkGround.surface;

/**
 * With satellites > 0 this is a ring of 5 to (5 + satellites) stones around the start; with 0 it is one
 * lone menhir. Stones lean a little, a few are broken short, and each is wider at the foot than the top.
 */
public class StandingStones extends Feature<SpireConfiguration> {
    public StandingStones(Codec<SpireConfiguration> codec) {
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
        boolean ring = config.satellites() > 0;
        int count = ring ? 5 + random.nextInt(config.satellites() + 1) : 1;
        double radius = ring ? 4.5 + random.nextDouble() * 2.0 : 0.0;
        double phase = random.nextDouble() * Math.PI * 2.0;

        int standing = 0;
        for (int i = 0; i < count; i++) {
            double angle = phase + i * Math.PI * 2.0 / count;
            int x = origin.getX() + (int) Math.round(Math.cos(angle) * radius);
            int z = origin.getZ() + (int) Math.round(Math.sin(angle) * radius);
            int y = surface(level, x, z);
            if (y == Integer.MIN_VALUE || Math.abs(y - baseY) > 2) {
                continue;
            }
            int height = FeatureUtil.between(random, config.minHeight(), config.maxHeight());
            if (ring && random.nextFloat() < 0.25F) {
                height = Math.max(2, height / 2);     // a broken stump
            }
            stone(level, random, config, x, y, z, height);
            standing++;
        }
        if (standing >= (ring ? 3 : 1) && random.nextFloat() < (ring ? 0.45F : 0.2F)) {
            buriedFind(level, random, new BlockPos(origin.getX(), baseY - 1, origin.getZ()));   // the middle of the ring
        }
        return standing >= (ring ? 3 : 1);
    }

    private void stone(WorldGenLevel level, RandomSource random, SpireConfiguration config, int x, int y, int z, int height) {
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction broad = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
        boolean leans = height >= 4 && random.nextFloat() < 0.5F;
        for (int k = -2; k < height; k++) {
            int shift = leans ? (k * 1) / Math.max(3, height / 2 + 1) : 0;
            BlockPos at = new BlockPos(x, y + k, z).relative(lean, Math.max(0, shift));
            rock(level, random, config, at);
            if (k < height * 0.6F) {
                rock(level, random, config, at.relative(broad));
            }
        }
    }
}
