package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import java.util.ArrayList;
import java.util.List;

/**
 * The trees of the Cloud Forest.
 * <ul>
 *   <li>ELFIN: a short, gnarled, buttressed tree on a crooked trunk, with low spreading limbs and flat plates of leaves
 *       (a few of them flowering), draped in moss carpet and hanging vines.</li>
 *   <li>TREE_FERN: a slim dark trunk crowned by a ring of long, drooping fronds.</li>
 * </ul>
 */
public class CloudTree extends Feature<HandTreeConfiguration> {
    public enum Kind { ELFIN, TREE_FERN }

    private final Kind kind;

    public CloudTree(Codec<HandTreeConfiguration> codec, Kind kind) {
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
        int height = config.baseHeight() + random.nextInt(kind == Kind.ELFIN ? 4 : 3);
        // the elfin trees carry a scatter of flowering leaves among the green
        TreeBuilder tree = kind == Kind.ELFIN
                ? new TreeBuilder(level, random, config.leavesBlock(), Blocks.FLOWERING_AZALEA_LEAVES, 0.15F)
                : new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        for (int y = 0; y <= height + 2; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }
        if (kind == Kind.ELFIN) {
            elfin(tree, config, origin, height, random);
        } else {
            fern(tree, config, origin, height, random);
        }
        return true;
    }

    private void elfin(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random) {
        Block log = config.logBlock();
        List<BlockPos> trunk = new ArrayList<>();

        // buttress roots splayed around the foot
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.6F) {
                tree.log(origin.relative(d), log, Direction.Axis.Y);
                if (random.nextFloat() < 0.4F) {
                    tree.log(origin.relative(d).above(), log, Direction.Axis.Y);
                }
            }
        }
        // a crooked trunk: it wanders a block sideways now and then
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        for (int y = 0; y < height; y++) {
            if (y > 1 && y % 3 == 0 && random.nextFloat() < 0.7F) {
                tree.log(column.above(y), log, Direction.Axis.Y);
                column = column.relative(random.nextFloat() < 0.65F ? lean : Direction.Plane.HORIZONTAL.getRandomDirection(random));
            }
            BlockPos p = column.above(y);
            tree.log(p, log, Direction.Axis.Y);
            trunk.add(p);
        }
        BlockPos top = column.above(height);
        tree.log(top, log, Direction.Axis.Y);

        // low spreading limbs, each carrying a flat plate of leaves
        int limbs = 3 + random.nextInt(2);
        for (int i = 0; i < limbs; i++) {
            Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos start = top.below(random.nextInt(3));
            BlockPos end = start.relative(d, 3 + random.nextInt(3)).relative(d.getClockWise(), random.nextInt(3) - 1).above(random.nextInt(2));
            tree.line(start, end, log);
            tree.disc(end.above(), 3.2, 0.0, 0.92F);
            tree.disc(end, 2.2, 0.0, 0.88F);
        }
        double r = Math.max(3.0, config.radius());
        tree.disc(top.above(), r, 0.0, 0.92F);
        tree.disc(top.above(2), r - 1.6, 0.0, 0.9F);
        tree.finish();

        // moss on the upper surfaces and long curtains of vines off the crown's edge
        List<BlockPos> leaves = new ArrayList<>(tree.leafPositions());
        for (BlockPos leaf : leaves) {
            if (tree.level.isEmptyBlock(leaf.above()) && random.nextFloat() < 0.22F) {
                tree.level.setBlock(leaf.above(), Blocks.MOSS_CARPET.defaultBlockState(), 2);
            }
            if (random.nextFloat() < 0.10F) {
                Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                tree.hangVine(leaf, side, 2 + random.nextInt(5));
            }
        }
        for (BlockPos p : trunk) {
            if (random.nextFloat() < 0.35F) {
                Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                BlockPos at = p.relative(side);
                if (tree.level.isEmptyBlock(at)) {
                    tree.level.setBlock(at, Blocks.MOSS_CARPET.defaultBlockState(), 2);
                }
            }
        }
    }

    private void fern(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random) {
        Block log = config.logBlock();
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), log, Direction.Axis.Y);
        }
        BlockPos top = origin.above(height);
        tree.log(top, log, Direction.Axis.Y);
        // eight long fronds that rise, arch and droop; the sides of each are feathered
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        for (int[] d : dirs) {
            int length = 4 + random.nextInt(2);
            for (int i = 1; i <= length; i++) {
                int rise = i <= 2 ? 1 : i == 3 ? 1 : i == 4 ? 0 : -1;
                BlockPos p = top.offset(d[0] * i, rise, d[1] * i);
                tree.leaf(p);
                if (i >= 2 && i <= length - 1) {
                    // feathering to either side of the rib
                    tree.leaf(p.offset(d[1] == 0 ? 0 : 1, 0, d[0] == 0 ? 0 : 1));
                    tree.leaf(p.offset(d[1] == 0 ? 0 : -1, 0, d[0] == 0 ? 0 : -1));
                }
            }
        }
        tree.leaf(top.above());
        tree.finish();
    }
}
