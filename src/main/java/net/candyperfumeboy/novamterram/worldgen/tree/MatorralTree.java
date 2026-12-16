package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * The few trees of the Matorral Hills, each a clear silhouette on the open scrub:
 * <ul>
 *   <li>DOME: a holm-oak style tree, a short trunk that splits into three or four limbs under one broad, dense, lumpy dome;</li>
 *   <li>UMBRELLA: a thorn tree with a leaning, bent trunk and a wide, flat, layered crown;</li>
 *   <li>COLUMN: a tall, narrow, flame-shaped evergreen (a cypress), alone or in the lee of a rock.</li>
 * </ul>
 */
public class MatorralTree extends Feature<HandTreeConfiguration> {
    public enum Style { DOME, UMBRELLA, COLUMN }

    private final Style style;

    public MatorralTree(Codec<HandTreeConfiguration> codec, Style style) {
        super(codec);
        this.style = style;
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();
        BlockPos origin = context.origin();

        if (!level.getBlockState(origin.below()).is(BlockTags.DIRT)) {
            return false;
        }
        int height = config.baseHeight() + random.nextInt(3);
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        for (int y = 0; y <= height + 3; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }
        Block log = config.logBlock();
        double radius = config.radius();
        switch (this.style) {
            case DOME -> dome(tree, origin, height, radius, log, random);
            case UMBRELLA -> umbrella(tree, origin, height, radius, log, random);
            case COLUMN -> column(tree, origin, height, radius, log);
        }
        tree.finish();
        return true;
    }

    private static void dome(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        int trunk = Math.max(2, height / 2);
        for (int y = 0; y < trunk; y++) {
            tree.log(origin.above(y), log, Direction.Axis.Y);
        }
        BlockPos fork = origin.above(trunk);
        tree.log(fork, log, Direction.Axis.Y);
        int limbs = 3 + random.nextInt(2);
        double turn = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < limbs; i++) {
            double a = turn + i * (Math.PI * 2 / limbs) + (random.nextDouble() - 0.5) * 0.5;
            int reach = 2 + random.nextInt(2);
            BlockPos end = fork.offset((int) Math.round(Math.cos(a) * reach), 2 + random.nextInt(2), (int) Math.round(Math.sin(a) * reach));
            tree.line(fork, end, log);
            tree.blob(end.above(), radius * 0.75, radius * 0.6, radius * 0.75, 0.9F);
        }
        // the dome itself, lumpy on top
        tree.blob(fork.above(2), radius, radius * 0.7, radius, 0.92F);
        tree.blob(fork.above(3).offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1), radius * 0.6, radius * 0.5, radius * 0.6, 0.85F);
    }

    private static void umbrella(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos at = origin;
        for (int y = 0; y < height; y++) {
            if (y == height / 2 || y == height - 1) {
                at = at.relative(lean);
            }
            tree.log(at.above(y), log, Direction.Axis.Y);
        }
        BlockPos top = at.above(height);
        tree.log(top, log, Direction.Axis.Y);
        // a few boughs out across the crown, then flat layers of leaves
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.75F) {
                BlockPos end = top.relative(side, 2).above(random.nextInt(2));
                tree.line(top, end, log);
                tree.disc(end.above(), radius * 0.6, 0.0, 0.85F);
            }
        }
        tree.disc(top.above(), radius, 0.0, 0.88F);
        tree.disc(top.above(2), radius * 0.6, 0.0, 0.8F);
        tree.disc(top, radius * 0.8, radius * 0.4, 0.5F);
    }

    private static void column(TreeBuilder tree, BlockPos origin, int height, double radius, Block log) {
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), log, Direction.Axis.Y);
        }
        // widest about a third of the way up, tapering to a point
        for (int y = 2; y <= height + 2; y++) {
            double t = (double) (y - 2) / Math.max(1, height);
            double r = (t < 0.35 ? 0.9 + t * 3.0 : (1.0 - t) * 2.2) * radius * 0.6;
            if (r > 0.4) {
                tree.disc(origin.above(y), r, 0.0, 0.92F);
            } else {
                tree.leaf(origin.above(y));
            }
        }
    }
}
