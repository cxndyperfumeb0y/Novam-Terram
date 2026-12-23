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
 * The trees of the revamped vanilla savannas.
 * <ul>
 *   <li>BAOBAB: a huge swollen grey trunk that narrows towards the top, with a flared base and a few thick limbs
 *       that end in sparse tufts of leaves.</li>
 *   <li>UMBRELLA: a tall slim tree that forks near the top into limbs carrying wide, flat, layered canopies.</li>
 *   <li>SCRUB: a low, twisted, flat-topped thorn tree.</li>
 *   <li>MIOMBO: a broad, flat-crowned woodland tree on a short forked trunk, with a scatter of copper new leaves.</li>
 * </ul>
 */
public class SavannaTree extends Feature<HandTreeConfiguration> {
    public enum Kind { BAOBAB, UMBRELLA, SCRUB, MIOMBO }

    private final Kind kind;

    public SavannaTree(Codec<HandTreeConfiguration> codec, Kind kind) {
        super(codec);
        this.kind = kind;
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
        int height = config.baseHeight() + random.nextInt(kind == Kind.BAOBAB ? 5 : kind == Kind.UMBRELLA ? 5 : kind == Kind.MIOMBO ? 3 : 2);
        // one kind of leaf per tree
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        for (int y = 0; y <= height + 2; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }
        switch (kind) {
            case BAOBAB -> baobab(tree, config, origin, height, random);
            case UMBRELLA -> umbrella(tree, config, origin, height, random);
            case SCRUB -> scrub(tree, config, origin, height, random);
            case MIOMBO -> miombo(tree, config, origin, height, random);
        }
        tree.finish();
        return true;
    }

    /** A rounded disc of trunk, radius r (so r = 2 is a fat 5 by 5 with trimmed corners). */
    private static void thick(TreeBuilder tree, Block log, BlockPos centre, int r) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (dx * dx + dz * dz <= r * r + r / 2) {
                    tree.log(centre.offset(dx, 0, dz), log, Direction.Axis.Y);
                }
            }
        }
    }

    private void baobab(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random) {
        Block log = config.logBlock();
        for (int y = 0; y < height; y++) {
            int r = y < 2 ? 3 : y < height * 0.6 ? 2 : 1;
            thick(tree, log, origin.above(y), r);
        }
        BlockPos top = origin.above(height);
        thick(tree, log, top, 1);

        // the great limbs, bent upward, each ending in a loose tuft of leaves
        int limbs = 5 + random.nextInt(3);
        for (int i = 0; i < limbs; i++) {
            Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos start = top.below(random.nextInt(3)).relative(d, 1);
            BlockPos mid = start.relative(d, 2 + random.nextInt(2)).relative(d.getClockWise(), random.nextInt(3) - 1).above(1 + random.nextInt(2));
            BlockPos end = mid.relative(d, 2 + random.nextInt(3)).above(2 + random.nextInt(2));
            tree.line(start, mid, log);
            tree.line(mid, end, log);
            tree.blob(end.above(), 3.0, 1.6, 3.0, 0.72F);
            if (random.nextFloat() < 0.6F) {
                BlockPos twig = mid.relative(d.getOpposite().getClockWise(), 2).above(2);
                tree.line(mid, twig, log);
                tree.blob(twig.above(), 2.4, 1.3, 2.4, 0.7F);
            }
        }
        tree.blob(top.above(2), 3.0, 1.4, 3.0, 0.65F);
    }

    private void umbrella(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random) {
        Block log = config.logBlock();
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        for (int y = 0; y < height; y++) {
            if (y == height / 2 || y == height * 3 / 4) {
                tree.log(column.above(y), log, Direction.Axis.Y);
                if (random.nextFloat() < 0.7F) {
                    column = column.relative(lean);
                }
            }
            tree.log(column.above(y), log, Direction.Axis.Y);
        }
        BlockPos top = column.above(height);
        int limbs = 2 + random.nextInt(2);
        for (int i = 0; i < limbs; i++) {
            Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos start = top.below(1 + random.nextInt(2));
            BlockPos end = start.relative(d, 3 + random.nextInt(3)).relative(d.getClockWise(), random.nextInt(3) - 1).above(1 + random.nextInt(2));
            tree.line(start, end, log);
            tree.disc(end.above(), 3.6, 0.0, 0.95F);
            tree.disc(end, 2.4, 0.0, 0.9F);
        }
        double r = Math.max(3.0, config.radius());
        tree.disc(top, r, 0.0, 0.95F);
        tree.disc(top.above(), r - 1.5, 0.0, 0.95F);
    }

    private void miombo(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random) {
        Block log = config.logBlock();
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        int fork = Math.max(2, height * 2 / 3);
        for (int y = 0; y < fork; y++) {
            if (y == fork / 2 && random.nextFloat() < 0.6F) {
                tree.log(column.above(y), log, Direction.Axis.Y);
                column = column.relative(lean);
            }
            tree.log(column.above(y), log, Direction.Axis.Y);
        }
        BlockPos fork0 = column.above(fork);
        // three or four spreading limbs, each carrying its own flat, layered plate of leaves
        int limbs = 3 + random.nextInt(2);
        for (int i = 0; i < limbs; i++) {
            Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos start = fork0.below(random.nextInt(2));
            BlockPos end = start.relative(d, 3 + random.nextInt(3)).relative(d.getClockWise(), random.nextInt(3) - 1).above(2 + random.nextInt(2));
            tree.line(start, end, log);
            // each limb carries a rounded mound of leaf rather than a flat plate
            tree.disc(end.below(), 1.8, 0.0, 0.8F);
            tree.disc(end, 2.9, 0.0, 0.92F);
            tree.disc(end.above(), 3.2, 0.0, 0.92F);
            tree.disc(end.above(2), 2.2, 0.0, 0.9F);
            tree.disc(end.above(3), 1.0, 0.0, 0.9F);
        }
        tree.log(fork0, log, Direction.Axis.Y);
        double r = Math.max(3.0, config.radius());
        // the central crown: a low dome, fuller in the middle than at the rim
        tree.disc(fork0.above(1), r - 1.2, 0.0, 0.85F);
        tree.disc(fork0.above(2), r, 0.0, 0.92F);
        tree.disc(fork0.above(3), r - 0.6, 0.0, 0.92F);
        tree.disc(fork0.above(4), r - 1.8, 0.0, 0.92F);
        tree.disc(fork0.above(5), r - 3.0, 0.0, 0.92F);
    }

    private void scrub(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random) {
        Block log = config.logBlock();
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        for (int y = 0; y < height; y++) {
            if (y == 1) {
                tree.log(column.above(y), log, Direction.Axis.Y);
                column = column.relative(lean);
            }
            tree.log(column.above(y), log, Direction.Axis.Y);
        }
        BlockPos top = column.above(height);
        for (int i = 0; i < 2; i++) {
            Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos end = top.relative(d, 2).above(random.nextInt(2));
            tree.line(top, end, log);
            tree.disc(end.above(), 2.0, 0.0, 0.9F);
        }
        double r = Math.max(2.0, config.radius());
        tree.disc(top, r, 0.0, 0.92F);
        tree.disc(top.above(), r - 1.0, 0.0, 0.9F);
    }
}
