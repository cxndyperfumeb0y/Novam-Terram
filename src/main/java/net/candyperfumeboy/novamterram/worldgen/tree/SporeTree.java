package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * The sporewood of the mushroom islands: a pale, knotted trunk, a little crooked, that spreads at the top into a broad, layered
 * cap like a toadstool's, with a ragged fringe under its rim where the "gills" hang. The radius sets the width of the cap.
 */
public class SporeTree extends Feature<HandTreeConfiguration> {
    public SporeTree(Codec<HandTreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();
        BlockPos origin = context.origin();

        if (!FeatureUtil.isTerrain(level.getBlockState(origin.below())) || !level.getFluidState(origin).isEmpty()) {
            return false;
        }
        int height = config.baseHeight() + random.nextInt(4);
        double radius = config.radius();
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        for (int y = 0; y <= height + 2; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }

        // the trunk: one or two kinks, and a small flare of roots at the foot
        Direction kink = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        for (int y = 0; y < height; y++) {
            if ((y == height / 3 || y == (height * 2) / 3) && random.nextBoolean()) {
                tree.log(column.above(y), config.logBlock(), Direction.Axis.Y);
                column = column.relative(kink);
            }
            tree.log(column.above(y), config.logBlock(), Direction.Axis.Y);
        }
        BlockPos top = column.above(height);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.5F) {
                tree.log(origin.relative(side), config.logBlock(), side.getAxis());
            }
        }
        // two limbs that carry the rim out
        double angle = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 2; i++) {
            double a = angle + i * Math.PI + (random.nextDouble() - 0.5) * 0.6;
            int reach = (int) Math.round(radius * 0.6);
            BlockPos from = column.above(height - 2);
            tree.line(from, from.offset((int) Math.round(Math.cos(a) * reach), 1, (int) Math.round(Math.sin(a) * reach)), config.logBlock());
        }

        // the cap: a low dome of three discs, the lowest ringed with a hollow underside
        tree.disc(top.above(2), radius - 2.0, 0, 1F);
        tree.disc(top.above(), radius - 0.8, 0, 1F);
        tree.disc(top, radius, 0, 1F);
        tree.disc(top.below(), radius - 0.2, radius - 1.6, 0.6F);
        tree.finish();

        // the fringe: short curtains hanging from the rim
        for (int i = 0; i < 10; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            double r = radius * (0.75 + random.nextDouble() * 0.25);
            BlockPos rim = top.offset((int) Math.round(Math.cos(a) * r), -1, (int) Math.round(Math.sin(a) * r));
            if (tree.hasLeaf(rim) || level.getBlockState(rim).is(config.leavesBlock())) {
                tree.hangLeaves(rim.below(), config.leavesBlock(), 1 + random.nextInt(2));
            }
        }
        return true;
    }
}
