package net.candyperfumeboy.novamterram.worldgen.biome.features.shape;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.landmark.LandmarkGround;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * A natural rock arch standing on two legs. Uses the same {@link SpireConfiguration} as the spires:
 * the height range, stripes, rock mix, radius ratio (leg thickness) and foundation all apply.
 */
public class NaturalArch extends Feature<SpireConfiguration> {
    public NaturalArch(Codec<SpireConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<SpireConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        SpireConfiguration config = context.config();

        BlockPos middle = FeatureUtil.groundBelow(level, context.origin());
        if (middle == null) {
            return false;
        }

        int height = config.minHeight() + random.nextInt(config.maxHeight() - config.minHeight() + 1);
        int thickness = Mth.clamp(Math.round(height * config.radiusRatio()), 2, 3);
        int half = Math.round(height * 0.7F);                 // from the middle to the centre of each leg
        Direction along = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
        Direction across = along.getClockWise();

        // Both legs need real ground at about the same height
        BlockPos legA = FeatureUtil.groundBelow(level, middle.relative(along, half).above(5));
        BlockPos legB = FeatureUtil.groundBelow(level, middle.relative(along, -half).above(5));
        if (legA == null || legB == null
                || Math.abs(legA.getY() - middle.getY()) > 3 || Math.abs(legB.getY() - middle.getY()) > 3) {
            return false;
        }
        int baseY = Math.min(legA.getY(), legB.getY());

        double outerX = half + thickness * 0.5 + 0.5;
        double innerX = half - thickness * 0.5 - 0.5;
        double innerY = height - thickness;

        for (int u = -(int) Math.ceil(outerX); u <= (int) Math.ceil(outerX); u++) {
            boolean insideSpan = Math.abs(u) < innerX;
            for (int y = 0; y <= height; y++) {
                boolean inOuter = FeatureUtil.sq(u / outerX) + FeatureUtil.sq((double) y / height) <= 1.0;
                boolean inInner = insideSpan && FeatureUtil.sq(u / innerX) + FeatureUtil.sq(y / innerY) < 1.0;
                if (!inOuter || inInner) {
                    continue;
                }
                for (int v = -thickness / 2; v <= thickness / 2; v++) {
                    BlockPos pos = new BlockPos(middle.getX(), baseY + 1 + y, middle.getZ())
                            .relative(along, u).relative(across, v);
                    placeRock(level, random, config, pos);

                    // Legs get a foundation so they never stand over a gap
                    if (y == 0) {
                        for (int d = 1; d <= config.foundation(); d++) {
                            placeRock(level, random, config, pos.below(d));
                        }
                    }
                }
            }
        }
        if (random.nextFloat() < 0.4F) {
            LandmarkGround.buriedFind(level, random, middle);   // a find on the ground between the legs, if it allows
        }
        return true;
    }


    private void placeRock(WorldGenLevel level, RandomSource random, SpireConfiguration config, BlockPos pos) {
        BlockState existing = level.getBlockState(pos);
        if (!FeatureUtil.canReplace(existing) && !existing.is(BlockTags.DIRT) && !existing.is(BlockTags.SAND)) {
            return;
        }
        BlockState state = config.body().getState(random, pos);
        if (config.band().isPresent() && Math.floorMod(pos.getY(), config.bandPeriod()) < config.bandThickness()) {
            state = config.band().get();
        }
        level.setBlock(pos, state, 2);
    }
}
