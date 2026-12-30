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

import java.util.ArrayList;
import java.util.List;

/**
 * The trees of the wet lowlands and the monsoon forest.
 * <ul>
 *   <li>WILLOW: a short, thick, leaning trunk that splits into arching boughs under a low dome of leaves, with long
 *       curtains of leaves hanging from the rim almost to the water.</li>
 *   <li>ALDER: a slender upright trunk under a narrow, layered, cone-shaped crown, the tree of the carr.</li>
 *   <li>BLUE_ASPEN: the Blue Grove's aspen: a slim pale trunk with a slight lean under a narrow, banded spindle of foliage with drooping tips.</li>
 *   <li>POPLAR: a tall, dead-straight, branch-free trunk under a high, oval, slightly lumpy crown (the tulip poplar of the Piedmont).</li>
 *   <li>ROSEWOOD: a tall, straight, dark trunk on a flared base that opens high up into a few wide flat crowns,
 *       with lianas hanging from the limbs.</li>
 *   <li>ROSEWOOD_TALL (update 154): an emergent giant, 20 blocks and more, on deep buttresses, under one huge crown.</li>
 *   <li>ROSEWOOD_LEANER: a trunk that leans and bends, with a broad crown thrown out to one side.</li>
 *   <li>ROSEWOOD_YOUNG: a slim young tree under a small rounded crown, no lianas.</li>
 * </ul>
 */
public class RiparianTree extends Feature<HandTreeConfiguration> {
    public enum Kind { WILLOW, ALDER, ROSEWOOD, POPLAR, BLUE_ASPEN, ROSEWOOD_TALL, ROSEWOOD_LEANER, ROSEWOOD_YOUNG }

    private final Kind kind;

    public RiparianTree(Codec<HandTreeConfiguration> codec, Kind kind) {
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
        int height = config.baseHeight() + random.nextInt(kind == Kind.ROSEWOOD || kind == Kind.ROSEWOOD_TALL ? 5 : 3);
        // one kind of leaf per tree
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        if (kind == Kind.WILLOW) {
            tree.wet();
        }
        for (int y = 0; y <= height + 2; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }
        List<BlockPos> limbTips = new ArrayList<>();
        switch (kind) {
            case WILLOW -> willow(tree, config, origin, height, random, limbTips);
            case ALDER -> alder(tree, config, origin, height, random);
            case ROSEWOOD -> rosewood(tree, config, origin, height, random, limbTips);
            case POPLAR -> poplar(tree, config, origin, height, random);
            case BLUE_ASPEN -> blueAspen(tree, config, origin, height, random);
            case ROSEWOOD_TALL -> rosewoodTall(tree, config, origin, height, random, limbTips);
            case ROSEWOOD_LEANER -> rosewoodLeaner(tree, config, origin, height, random, limbTips);
            case ROSEWOOD_YOUNG -> rosewoodYoung(tree, config, origin, height, random);
        }
        tree.finish();

        // Hanging parts go in after the crown, each only where its anchor leaf really exists
        if (kind == Kind.WILLOW) {
            for (BlockPos tip : limbTips) {
                for (int i = 0; i < 14; i++) {
                    double a = random.nextDouble() * Math.PI * 2;
                    int r = 2 + random.nextInt(2);
                    BlockPos anchor = tip.offset((int) Math.round(Math.cos(a) * r), -1, (int) Math.round(Math.sin(a) * r));
                    if (tree.hasLeaf(anchor)) {
                        tree.hangLeaves(anchor, config.leavesBlock(), 3 + random.nextInt(5));
                    }
                }
            }
        } else if (kind == Kind.ROSEWOOD || kind == Kind.ROSEWOOD_TALL || kind == Kind.ROSEWOOD_LEANER) {
            for (BlockPos tip : limbTips) {
                for (int i = 0; i < 5; i++) {
                    BlockPos anchor = tip.offset(random.nextInt(5) - 2, -1, random.nextInt(5) - 2);
                    if (tree.hasLeaf(anchor)) {
                        tree.hangVine(anchor, Direction.Plane.HORIZONTAL.getRandomDirection(random), 3 + random.nextInt(6));
                    }
                }
            }
        }
        return true;
    }

    /** Willow: a leaning, doubled-up trunk, arching boughs, a low dome and curtains of leaves. */
    private void willow(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random, List<BlockPos> tips) {
        Block log = config.logBlock();
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        int bend = Math.max(2, height / 2);
        for (int y = 0; y < height; y++) {
            if (y == bend || y == bend + 2) {
                column = column.relative(lean);
            }
            tree.log(column.above(y), log, Direction.Axis.Y);
            if (y < 3) {   // a fat, rooty base
                tree.log(column.above(y).relative(lean.getClockWise()), log, Direction.Axis.Y);
            }
        }
        BlockPos top = column.above(height);
        tree.log(top, log, Direction.Axis.Y);
        double reach = Math.max(3.5, config.radius());
        int boughs = 5 + random.nextInt(3);
        double turn = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < boughs; i++) {
            double a = turn + i * (Math.PI * 2 / boughs) + (random.nextDouble() - 0.5) * 0.4;
            BlockPos start = top.below(random.nextInt(3));
            double r = reach * (0.8 + random.nextDouble() * 0.5);
            BlockPos mid = start.offset((int) Math.round(Math.cos(a) * r * 0.5), 1 + random.nextInt(2), (int) Math.round(Math.sin(a) * r * 0.5));
            BlockPos end = start.offset((int) Math.round(Math.cos(a) * r), 0, (int) Math.round(Math.sin(a) * r));
            tree.line(start, mid, log);
            tree.line(mid, end, log);
            coverBough(tree, start, mid);
            coverBough(tree, mid, end);
            tree.blob(end.above(), 2.4, 1.5, 2.4, 0.88F);
            tips.add(end);
        }
        // the low dome that joins the boughs together, with a guaranteed cap so the top of the trunk is never bare
        capTrunk(tree, top);
        tree.disc(top.above(2), reach - 0.8, 0.0, 0.9F);
        tree.disc(top.above(1), reach + 0.8, 0.0, 0.85F);
        tree.disc(top, reach + 1.6, 1.8, 0.7F);
        tips.add(top);
    }

    /** Alder: a slim straight trunk under stacked, shrinking rings of leaves. */
    private void alder(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random) {
        Block log = config.logBlock();
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), log, Direction.Axis.Y);
        }
        double base = Math.max(2.4, config.radius());
        int crown = height - 3;                        // the leaf cone starts a third of the way up
        for (int y = height + 1; y >= height - crown; y--) {
            double t = (double) (height + 1 - y) / (crown + 1);     // 0 at the tip, 1 at the lowest ring
            double r = 0.6 + base * t;
            // every second ring is a little narrower, so the cone has a layered edge
            if (((height + 1 - y) & 1) == 1) r -= 0.7;
            if (r > 0.4) {
                tree.disc(origin.above(y), r, 0.0, 0.92F);
            }
            if (y <= height - 2 && ((height - y) % 3 == 0)) {
                Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                tree.log(origin.above(y).relative(d), log, d.getAxis());   // a short side twig
            }
        }
        // an unbroken spine of leaf from the log to the tip, so the tip is never floating
        capTrunk(tree, origin.above(height - 1));
        tree.leaf(origin.above(height + 1));
        tree.leaf(origin.above(height + 2));
    }

    /** Poplar: a straight bare trunk, then a high oval crown that is widest about two thirds of the way up, with a few lumpy limbs. */
    private void blueAspen(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random) {
        Block log = config.logBlock();
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        // the trunk drifts one block toward the lean twice on the way up, so no two stand quite alike
        int shiftA = height / 3 + random.nextInt(2);
        int shiftB = (height * 2) / 3 + random.nextInt(2);
        BlockPos[] spine = new BlockPos[height + 3];
        BlockPos at = origin;
        for (int y = 0; y < height + 3; y++) {
            if (y == shiftA || y == shiftB) at = at.relative(lean);
            spine[y] = at.above(y);
            if (y < height) tree.log(spine[y], log, Direction.Axis.Y);
        }
        double widest = Math.max(2.0, config.radius());
        int bottom = Math.max(4, (int) (height * 0.38));
        int top = height + 2;
        for (int y = top; y >= bottom; y--) {
            double t = (double) (y - bottom) / (top - bottom);      // 0 at the lowest ring, 1 at the tip
            double spindle = Math.sin(Math.PI * Math.pow(t, 0.7));    // a narrow spindle, fullest low-middle
            double band = 0.78 + 0.32 * Math.cos(y * 1.9);            // soft horizontal tiers
            double r = widest * spindle * band + (random.nextDouble() - 0.5) * 0.5;
            if (r > 0.6) tree.disc(spine[y], r, 0.0, 0.88F);
            // a drooping leaf under the rim of the lower tiers
            if (t < 0.6 && r > 1.4 && random.nextInt(2) == 0) {
                Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                tree.leaf(spine[y].relative(d, (int) Math.round(r)).below());
            }
        }
        tree.leaf(spine[height + 1].above());
        tree.leaf(spine[height + 2]);
    }

    private void poplar(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random) {
        Block log = config.logBlock();
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), log, Direction.Axis.Y);
            if (y == 0) {   // a slight root flare
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    if (random.nextInt(3) == 0) tree.log(origin.relative(d), log, Direction.Axis.Y);
                }
            }
        }
        double widest = Math.max(2.6, config.radius());
        int crown = Math.max(7, (int) (height * 0.55));
        int bottom = height - crown;
        for (int y = height + 2; y >= bottom; y--) {
            double t = (double) (y - bottom) / (crown + 2);          // 0 at the lowest ring, 1 at the tip
            double r = widest * Math.sin(Math.PI * Math.pow(t, 0.8));  // a fat oval, fullest a little above the middle
            r += (random.nextDouble() - 0.5) * 0.9;                    // lumpy edge
            if (r > 0.5) {
                tree.disc(origin.above(y), r, 0.0, 0.9F);
            }
            if (y > bottom + 1 && y < height - 1 && random.nextInt(4) == 0) {
                Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                tree.log(origin.above(y).relative(d), log, d.getAxis());   // a stubby limb
                tree.leaf(origin.above(y).relative(d, 2));
            }
        }
        capTrunk(tree, origin.above(height - 1));
        tree.leaf(origin.above(height + 1));
        tree.leaf(origin.above(height + 2));
    }

    /** A layer of leaf over every log of a bough (and a thinner one above that), so no log ever shows through the top of the crown. */
    private static void coverBough(TreeBuilder tree, BlockPos a, BlockPos b) {
        int n = Math.max(Math.abs(b.getX() - a.getX()), Math.max(Math.abs(b.getY() - a.getY()), Math.abs(b.getZ() - a.getZ())));
        for (int i = 0; i <= n; i++) {
            double t = n == 0 ? 0 : (double) i / n;
            BlockPos p = a.offset((int) Math.round((b.getX() - a.getX()) * t), (int) Math.round((b.getY() - a.getY()) * t),
                    (int) Math.round((b.getZ() - a.getZ()) * t));
            tree.leaf(p.above());
            tree.leaf(p.above(2));
        }
    }

    /** A solid cap over the top log: the block above it and its four neighbours, so the end of the trunk is never exposed. */
    private static void capTrunk(TreeBuilder tree, BlockPos topLog) {
        tree.leaf(topLog.above());
        for (Direction d : Direction.Plane.HORIZONTAL) {
            tree.leaf(topLog.above().relative(d));
            tree.leaf(topLog.relative(d));
        }
    }

    /** Rosewood: a tall dark straight trunk, flared base, a few wide flat crowns near the top. */
    private void rosewood(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random, List<BlockPos> tips) {
        Block log = config.logBlock();
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), log, Direction.Axis.Y);
        }
        // the flared base: short buttresses
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.75F) {
                tree.log(origin.relative(d), log, Direction.Axis.Y);
                if (random.nextBoolean()) {
                    tree.log(origin.relative(d).above(), log, Direction.Axis.Y);
                }
            }
        }
        BlockPos top = origin.above(height);
        tree.log(top, log, Direction.Axis.Y);
        int limbs = 3 + random.nextInt(2);
        double turn = random.nextDouble() * Math.PI * 2;
        double crown = Math.max(3.6, config.radius());
        for (int i = 0; i < limbs; i++) {
            double a = turn + i * (Math.PI * 2 / limbs) + (random.nextDouble() - 0.5) * 0.5;
            int r = 3 + random.nextInt(3);
            BlockPos start = top.below(random.nextInt(3));
            BlockPos mid = start.offset((int) Math.round(Math.cos(a) * r * 0.5), 1, (int) Math.round(Math.sin(a) * r * 0.5));
            BlockPos end = start.offset((int) Math.round(Math.cos(a) * r), 2 + random.nextInt(2), (int) Math.round(Math.sin(a) * r));
            tree.line(start, mid, log);
            tree.line(mid, end, log);
            coverBough(tree, start, mid);
            coverBough(tree, mid, end);
            crownDome(tree, end, crown * (0.8 + random.nextDouble() * 0.2), random);
            tips.add(end);
        }
        // two lower limbs partway up the trunk, each with a smaller dome, so the tree is more than a head on a pole
        double lowTurn = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 2; i++) {
            double a = lowTurn + i * Math.PI + (random.nextDouble() - 0.5) * 0.6;
            int r = 2 + random.nextInt(2);
            BlockPos start = origin.above(Math.max(4, (int) (height * (0.52 + 0.12 * i))));
            BlockPos end = start.offset((int) Math.round(Math.cos(a) * r), 1 + random.nextInt(2), (int) Math.round(Math.sin(a) * r));
            tree.line(start, end, log);
            coverBough(tree, start, end);
            crownDome(tree, end, crown * 0.62, random);
            tips.add(end);
        }
        // the main crown over the top of the trunk: a deep, rounded canopy in two tiers with a full underside
        capTrunk(tree, top);
        tree.blob(top.above(2), crown, 2.6, crown, 0.94F);
        tree.blob(top.above(4), crown - 1.6, 1.9, crown - 1.6, 0.92F);
        tree.blob(top, crown - 1.2, 1.3, crown - 1.2, 0.72F);
        tips.add(top);
    }

    /** Tall rosewood: an emergent giant, deep buttresses, a few high limbs and one huge crown over everything. */
    private void rosewoodTall(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random, List<BlockPos> tips) {
        Block log = config.logBlock();
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), log, Direction.Axis.Y);
        }
        // buttresses: a plank-root on every side, three or four high, and a short one on the diagonals
        for (Direction d : Direction.Plane.HORIZONTAL) {
            int rise = 2 + random.nextInt(3);
            for (int y = 0; y < rise; y++) {
                tree.log(origin.relative(d).above(y), log, Direction.Axis.Y);
            }
            if (random.nextBoolean()) {
                tree.log(origin.relative(d, 2), log, Direction.Axis.Y);
            }
        }
        BlockPos top = origin.above(height);
        tree.log(top, log, Direction.Axis.Y);
        double crown = Math.max(5.0, config.radius());
        // three or four high limbs, each ending in a broad dome
        int limbs = 3 + random.nextInt(2);
        double turn = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < limbs; i++) {
            double a = turn + i * (Math.PI * 2 / limbs) + (random.nextDouble() - 0.5) * 0.4;
            int r = 4 + random.nextInt(3);
            BlockPos start = top.below(2 + random.nextInt(3));
            BlockPos mid = start.offset((int) Math.round(Math.cos(a) * r * 0.5), 1, (int) Math.round(Math.sin(a) * r * 0.5));
            BlockPos end = start.offset((int) Math.round(Math.cos(a) * r), 2 + random.nextInt(2), (int) Math.round(Math.sin(a) * r));
            tree.line(start, mid, log);
            tree.line(mid, end, log);
            coverBough(tree, start, mid);
            coverBough(tree, mid, end);
            crownDome(tree, end, crown * (0.62 + random.nextDouble() * 0.12), random);
            tips.add(end);
        }
        capTrunk(tree, top);
        tree.blob(top.above(2), crown, 2.8, crown, 0.95F);
        tree.blob(top.above(5), crown - 2.0, 2.0, crown - 2.0, 0.92F);
        tree.blob(top, crown - 1.4, 1.4, crown - 1.4, 0.74F);
        tips.add(top);
    }

    /** Leaning rosewood: a bent trunk, a low branch on the high side and a crown thrown out over one side. */
    private void rosewoodLeaner(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random, List<BlockPos> tips) {
        Block log = config.logBlock();
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        for (int y = 0; y < height; y++) {
            if (y > 2 && y % 3 == 0) {
                column = column.relative(lean);
            }
            tree.log(column.above(y), log, Direction.Axis.Y);
            if (y < 2) {
                tree.log(column.above(y).relative(lean.getOpposite()), log, Direction.Axis.Y);   // a root on the low side
            }
        }
        BlockPos top = column.above(height);
        tree.log(top, log, Direction.Axis.Y);
        double crown = Math.max(3.4, config.radius());
        // one big limb out over the lean, one short one back
        BlockPos start = top.below(1);
        BlockPos out = start.relative(lean, 4 + random.nextInt(2)).above(2);
        tree.line(start, out, log);
        coverBough(tree, start, out);
        crownDome(tree, out, crown * 0.9, random);
        tips.add(out);
        BlockPos back = column.above(Math.max(4, height - 4)).relative(lean.getOpposite(), 3).above(1);
        tree.line(column.above(Math.max(4, height - 4)), back, log);
        crownDome(tree, back, crown * 0.6, random);
        tips.add(back);
        capTrunk(tree, top);
        tree.blob(top.above(2), crown, 2.4, crown, 0.93F);
        tree.blob(top.above(4), crown - 1.4, 1.6, crown - 1.4, 0.9F);
        tips.add(top);
    }

    /** Young rosewood: a slim straight trunk under one small rounded crown. */
    private void rosewoodYoung(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random) {
        Block log = config.logBlock();
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), log, Direction.Axis.Y);
        }
        BlockPos top = origin.above(height);
        tree.log(top, log, Direction.Axis.Y);
        double crown = Math.max(2.4, config.radius());
        capTrunk(tree, top);
        tree.blob(top.above(1), crown, 2.0, crown, 0.94F);
        tree.blob(top.above(3), crown - 1.0, 1.3, crown - 1.0, 0.9F);
        tree.blob(top.below(1), crown - 0.8, 1.1, crown - 0.8, 0.7F);
        if (random.nextBoolean()) {   // one low side twig with a tuft
            Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos start = origin.above(Math.max(3, height - 3));
            BlockPos end = start.relative(d, 2).above(1);
            tree.line(start, end, log);
            tree.blob(end.above(), 1.6, 1.2, 1.6, 0.9F);
        }
    }

    /** One broad, domed crown: a thick rounded top, a fuller underside, a cap and a few clumps round the rim, so it is never a flat plate. */
    private static void crownDome(TreeBuilder tree, BlockPos centre, double radius, RandomSource random) {
        tree.blob(centre.above(1), radius, 2.1, radius, 0.94F);
        tree.blob(centre.below(1), Math.max(1.5, radius - 1.4), 1.3, Math.max(1.5, radius - 1.4), 0.85F);
        tree.blob(centre.above(3), Math.max(1.5, radius - 1.9), 1.2, Math.max(1.5, radius - 1.9), 0.9F);
        for (int i = 0; i < 4; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            BlockPos rim = centre.offset((int) Math.round(Math.cos(a) * (radius - 1.0)), random.nextInt(2), (int) Math.round(Math.sin(a) * (radius - 1.0)));
            tree.blob(rim, 1.8, 1.4, 1.8, 0.88F);
        }
    }
}
