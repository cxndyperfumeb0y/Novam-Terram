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
 * The trees of the Misty Rainforest (the Olympic / Hoh rain forest): enormous conifers with long bare trunks and a clean,
 * tiered, drooping crown that starts high up.
 * <ul>
 *   <li>SITKA: a huge spruce, a 2x2 trunk thinning to one block, wide skirted tiers;</li>
 *   <li>HEMLOCK: a slimmer conifer with a nodding leader;</li>
 *   <li>CEDAR: a massively flared trunk with a ragged conical crown;</li>
 *   <li>MAPLE: no longer used (the style only remains so the registry stays valid); it builds a hemlock.</li>
 * </ul>
 * Crowns are built as smooth, solid tiers (no random speckle): each tier is a disc whose edge swells and dips in slow lobes, the
 * lowest layer a ring so light reaches the floor, and a log spoke runs out through the tier so the leaves are always on wood.
 */
public class MistyTree extends Feature<HandTreeConfiguration> {
    public enum Style { SITKA, HEMLOCK, CEDAR, MAPLE }

    private final Style style;

    public MistyTree(Codec<HandTreeConfiguration> codec, Style style) {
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
        int height = config.baseHeight() + random.nextInt(Math.max(2, config.baseHeight() / 4));
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        for (int y = 0; y <= height + 2; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }
        Block log = config.logBlock();
        double radius = config.radius();
        int curtains;
        switch (this.style) {
            case SITKA -> { conifer(tree, origin, height, radius, 0.42, 4, log, random, true, false); curtains = 7; }
            case CEDAR -> { flaredTrunk(tree, origin, log); conifer(tree, origin, height, radius, 0.30, 3, log, random, false, false); curtains = 5; }
            default -> { conifer(tree, origin, height, radius, 0.38, 3, log, random, false, true); curtains = 4; }
        }
        tree.finish(4);
        // long curtains of moss (vines) hanging from the underside of the crown, never from its flanks
        List<BlockPos> under = new ArrayList<>();
        for (BlockPos leaf : tree.leafPositions()) {
            if (level.isEmptyBlock(leaf.below())) under.add(leaf);
        }
        for (int i = 0; i < curtains && !under.isEmpty(); i++) {
            BlockPos leaf = under.get(random.nextInt(under.size()));
            tree.hangVine(leaf, Direction.Plane.HORIZONTAL.getRandomDirection(random), 2 + random.nextInt(5));
        }
        return true;
    }

    private static void thickTrunk(TreeBuilder tree, BlockPos origin, int height, Block log, RandomSource random) {
        for (int y = 0; y <= height; y++) {
            tree.log(origin.above(y), log, Direction.Axis.Y);
            if (y <= height - 9) {   // a two-block trunk, thinning to a single leader at the top
                tree.log(origin.offset(1, y, 0), log, Direction.Axis.Y);
                tree.log(origin.offset(0, y, 1), log, Direction.Axis.Y);
                tree.log(origin.offset(1, y, 1), log, Direction.Axis.Y);
            }
        }
        // root flare
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.7F) {
                int offX = dir == Direction.EAST ? 1 : 0, offZ = dir == Direction.SOUTH ? 1 : 0;
                BlockPos base = origin.offset(dir.getStepX() * 2 + offX, 0, dir.getStepZ() * 2 + offZ);
                tree.log(base, log, dir.getAxis());
                tree.log(base.above(), log, Direction.Axis.Y);
            }
        }
    }

    /** The wide, fluted foot of a cedar (the trunk above it is drawn by conifer()). */
    private static void flaredTrunk(TreeBuilder tree, BlockPos origin, Block log) {
        for (int y = 0; y < 3; y++) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                tree.log(origin.relative(dir).above(y), log, Direction.Axis.Y);
                if (y < 2) tree.log(origin.relative(dir).relative(dir.getClockWise()).above(y), log, Direction.Axis.Y);
                if (y == 0) tree.log(origin.relative(dir, 2), log, Direction.Axis.Y);
            }
        }
    }

    // ------------------------------------------------------------------ conifers

    /**
     * A conifer: a long bare trunk, then solid tiers that shrink smoothly toward a spire. Every tier layer is a disc with a gently
     * lobed edge; the lowest layer of a wide tier is a ring (open underneath), the layer above it is full, and a log spoke runs
     * through that full layer, so each leaf is next to wood or to a leaf that is.
     */
    private static void conifer(TreeBuilder tree, BlockPos origin, int height, double maxRadius, double crownStart, int tierStep,
                                Block log, RandomSource random, boolean wideTrunk, boolean noddingLeader) {
        if (wideTrunk) {
            thickTrunk(tree, origin, height, log, random);
        } else {
            for (int y = 0; y <= height; y++) tree.log(origin.above(y), log, Direction.Axis.Y);
        }
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        if (noddingLeader) {
            // the last blocks of the trunk bend over to one side: the nodding tip of a hemlock
            tree.log(origin.relative(lean).above(height - 1), log, lean.getAxis());
            tree.log(origin.relative(lean).above(height), log, Direction.Axis.Y);
        }
        int start = Math.max(4, (int) (height * crownStart));
        double phaseA = random.nextDouble() * Math.PI * 2, phaseB = random.nextDouble() * Math.PI * 2;
        for (int base = start; base <= height - 2; base += tierStep) {
            double t = (double) (base - start) / Math.max(1, height - 2 - start);
            double r = Math.max(1.6, maxRadius * Math.pow(1.0 - t, 0.9));
            double taper = r >= 4.0 ? 1.0 : 0.7;
            phaseA += 1.7;
            phaseB += 2.4;
            for (int k = 0; k < tierStep; k++) {
                int y = base + k;
                boolean wideHere = wideTrunk && y <= height - 9;
                double rad = Math.max(1.0, r - k * taper);
                double inner = (k == 0 && r >= 4.0) ? r - 2.2 : 0.0;
                disc(tree, origin, y, rad, inner, wideHere, phaseA, phaseB);
                if (k == 1 || tierStep == 1) spokes(tree, origin, y, (int) Math.floor(rad) - 1, wideHere, log);
            }
        }
        // the spire above the last tier
        BlockPos top = noddingLeader ? origin.relative(lean).above(height) : origin.above(height);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            tree.leaf(top.relative(d));
            tree.leaf(top.below().relative(d));
        }
        tree.leaf(top.above());
        tree.leaf(top.above(2));
        if (noddingLeader) {
            BlockPos beyond = top.relative(lean);
            tree.leaf(beyond);
            tree.leaf(beyond.below());
            tree.leaf(beyond.below(2));
        }
    }

    /** One layer of a tier: a disc around the trunk with a slowly lobed edge (no random speckle). */
    private static void disc(TreeBuilder tree, BlockPos origin, int y, double rad, double inner, boolean wide, double phaseA, double phaseB) {
        double cx = wide ? 0.5 : 0.0;
        int reach = (int) Math.ceil(rad * 1.25) + 1;
        for (int dx = -reach; dx <= reach + (wide ? 1 : 0); dx++) {
            for (int dz = -reach; dz <= reach + (wide ? 1 : 0); dz++) {
                double ox = dx - cx, oz = dz - cx;
                double d = Math.sqrt(ox * ox + oz * oz);
                if (d < inner) continue;
                double ang = Math.atan2(oz, ox);
                double edge = rad * (1.0 + 0.11 * Math.sin(2 * ang + phaseA) + 0.07 * Math.sin(5 * ang + phaseB)) + 0.3;
                if (d <= edge) tree.leaf(origin.offset(dx, y, dz));
            }
        }
    }

    /** Four log spokes out of the trunk through a tier, so its leaves are fixed to wood. */
    private static void spokes(TreeBuilder tree, BlockPos origin, int y, int length, boolean wide, Block log) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int ex = dir == Direction.EAST ? (wide ? 2 : 1) : dir == Direction.WEST ? -1 : 0;
            int ez = dir == Direction.SOUTH ? (wide ? 2 : 1) : dir == Direction.NORTH ? -1 : 0;
            BlockPos p = origin.offset(ex, y, ez);
            for (int i = 0; i < Math.max(1, length); i++) {
                tree.log(p, log, dir.getAxis());
                p = p.relative(dir);
            }
        }
        // four diagonal spokes (a face-connected staircase), so no part of the tier's rim is far from wood
        for (Direction a : new Direction[]{Direction.NORTH, Direction.SOUTH}) {
            for (Direction b : new Direction[]{Direction.EAST, Direction.WEST}) {
                int sx = b == Direction.EAST ? (wide ? 2 : 1) : -1;
                int sz = wide && a == Direction.SOUTH ? 1 : 0;   // starts against the trunk's flank, like the cardinal spokes
                BlockPos p = origin.offset(sx, y, sz);
                int steps = Math.max(2, (int) (length * 1.4));
                for (int i = 0; i < steps; i++) {
                    tree.log(p, log, i % 2 == 0 ? a.getAxis() : b.getAxis());
                    p = (i % 2 == 0) ? p.relative(a) : p.relative(b);
                }
            }
        }
    }
}
