package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MangrovePropaguleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import java.util.ArrayList;
import java.util.List;

/**
 * The mangrove swamp's own trees (update 127), all standing in shallow water on arching prop roots, in vanilla's mangrove wood:
 * <ul>
 *   <li>STILT: a tall trunk lifted clear of the water on a cage of 4-6 curving prop roots, under a broad, rounded crown;</li>
 *   <li>LEANER: a bowed trunk that reaches out over the water, with a wide one-sided crown and roots at both ends;</li>
 *   <li>THICKET: two or three slim trunks sharing one tangle of roots, each with a small crown.</li>
 * </ul>
 * Propagules hang from the leaves.
 */
public class MangroveTree extends Feature<HandTreeConfiguration> {
    public enum Kind { STILT, LEANER, THICKET }

    private final Kind kind;

    public MangroveTree(Codec<HandTreeConfiguration> codec, Kind kind) {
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
        int depth = 0;
        while (depth < 6 && level.getBlockState(origin.above(depth)).is(Blocks.WATER)) {
            depth++;
        }
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F).wet();
        int height = config.baseHeight() + depth + random.nextInt(3);
        for (int y = 0; y <= height + 3; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }
        Block log = config.logBlock();
        double radius = config.radius();
        switch (this.kind) {
            case STILT -> stilt(tree, origin, height, radius, log, random);
            case LEANER -> leaner(tree, origin, height, radius, log, random);
            default -> thicket(tree, origin, height, radius, log, random);
        }
        tree.finish();
        List<BlockPos> leafList = new ArrayList<>(tree.leafPositions());
        int fruit = Math.min(leafList.size(), 6 + random.nextInt(6));
        for (int i = 0; i < fruit; i++) {
            BlockPos leaf = leafList.get(random.nextInt(leafList.size()));
            BlockPos below = leaf.below();
            if (level.isEmptyBlock(below)) {
                level.setBlock(below, Blocks.MANGROVE_PROPAGULE.defaultBlockState()
                        .setValue(MangrovePropaguleBlock.HANGING, true)
                        .setValue(MangrovePropaguleBlock.AGE, random.nextInt(5)), 2);
            }
        }
        return true;
    }

    /** One block of prop root, waterlogged where it stands in water. */
    private static void root(TreeBuilder tree, BlockPos p) {
        if (!tree.canHold(p)) {
            return;
        }
        boolean water = tree.level.getBlockState(p).is(Blocks.WATER);
        tree.level.setBlock(p, Blocks.MANGROVE_ROOTS.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, water), 2);
    }

    /** A root that arcs out from the trunk and comes down to the bed. */
    private static void propRoot(TreeBuilder tree, BlockPos from, BlockPos ground, Direction out, int reach) {
        BlockPos at = from;
        int span = Math.max(1, from.getY() - ground.getY());
        for (int i = 0; i < span + reach; i++) {
            if (i < reach) {
                at = at.relative(out);
            }
            if (i >= reach / 2 || i >= reach) {
                at = at.below();
            }
            root(tree, at);
            if (at.getY() <= ground.getY()) {
                break;
            }
        }
        for (BlockPos p = at.below(); p.getY() >= ground.getY() - 1 && tree.level.getBlockState(p).is(Blocks.WATER); p = p.below()) {
            root(tree, p);
        }
    }

    private static void stilt(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        int lift = 2 + random.nextInt(2);
        BlockPos base = origin.above(lift);
        for (int y = 0; y < height; y++) {
            tree.log(base.above(y), log, Direction.Axis.Y);
        }
        int roots = 4 + random.nextInt(3);
        for (int i = 0; i < roots; i++) {
            Direction out = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            propRoot(tree, base.above(random.nextInt(2)), origin, out, 2 + random.nextInt(3));
        }
        BlockPos top = base.above(height);
        tree.blob(top, radius, radius * 0.55, radius, 0.92F);
        for (int i = 0; i < 3; i++) {
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos from = base.above(height - 2 - random.nextInt(2));
            BlockPos end = from.relative(side, 3).above();
            tree.line(from, end, log);
            tree.blob(end.above(), radius * 0.6, radius * 0.4, radius * 0.6, 0.9F);
        }
    }

    private static void leaner(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos at = origin.above(1 + random.nextInt(2));
        BlockPos start = at;
        for (int y = 0; y < height; y++) {
            if (y > 1 && y % 2 == 0) {
                at = at.relative(lean);
            }
            tree.log(at.above(y), log, Direction.Axis.Y);
        }
        BlockPos top = at.above(height);
        // roots at the foot and a second set where the bent trunk would nearly touch the water again
        for (int i = 0; i < 3; i++) {
            propRoot(tree, start.above(random.nextInt(2)), origin, Direction.Plane.HORIZONTAL.getRandomDirection(random), 1 + random.nextInt(3));
        }
        BlockPos mid = start.relative(lean, height / 4).above(height / 2);
        propRoot(tree, mid, origin.relative(lean, height / 2 + 1), lean, 2);
        tree.blob(top.relative(lean), radius * 1.15, radius * 0.5, radius * 0.9, 0.92F);
        tree.blob(top.relative(lean.getOpposite(), 2), radius * 0.6, radius * 0.4, radius * 0.6, 0.9F);
    }

    private static void thicket(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        int trunks = 2 + random.nextInt(2);
        for (int t = 0; t < trunks; t++) {
            BlockPos foot = origin.offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
            BlockPos base = foot.above(1 + random.nextInt(2));
            int h = Math.max(4, height - 2 - random.nextInt(3));
            for (int y = 0; y < h; y++) {
                tree.log(base.above(y), log, Direction.Axis.Y);
            }
            propRoot(tree, base, foot, Direction.Plane.HORIZONTAL.getRandomDirection(random), 1 + random.nextInt(2));
            propRoot(tree, base, foot, Direction.Plane.HORIZONTAL.getRandomDirection(random), 1 + random.nextInt(2));
            tree.blob(base.above(h), radius * 0.75, radius * 0.45, radius * 0.75, 0.92F);
        }
    }
}
