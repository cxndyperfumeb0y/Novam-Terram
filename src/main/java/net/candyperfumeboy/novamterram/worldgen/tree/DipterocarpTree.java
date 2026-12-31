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
 * The trees of the Karst Jungle, a Southeast Asian dipterocarp forest:
 * <ul>
 *   <li>COLUMN: a dead-straight, branch-free trunk rising twenty blocks or more on thin buttress fins, with a small
 *       spreading crown only at the very top (the great dipterocarps of Borneo);</li>
 *   <li>STRANGLER: a strangler fig, a hollow lattice of woven roots around an empty core, with a broad crown and aerial
 *       roots hanging from its branches.</li>
 * </ul>
 */
public class DipterocarpTree extends Feature<HandTreeConfiguration> {
    public enum Style { COLUMN, STRANGLER }

    private final Style style;

    public DipterocarpTree(Codec<HandTreeConfiguration> codec, Style style) {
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
        if (this.style == Style.COLUMN) {
            column(tree, origin, height, radius, log, random);
        } else {
            strangler(tree, origin, height, radius, log, random);
        }
        tree.bridge();
        tree.finish();
        List<BlockPos> leafList = new ArrayList<>(tree.leafPositions());
        int curtains = this.style == Style.COLUMN ? 5 : 10;
        for (int i = 0; i < curtains && !leafList.isEmpty(); i++) {
            BlockPos leaf = leafList.get(random.nextInt(leafList.size()));
            tree.hangVine(leaf, Direction.Plane.HORIZONTAL.getRandomDirection(random), 2 + random.nextInt(6));
        }
        return true;
    }

    private static void lobe(TreeBuilder tree, BlockPos centre, double rx, double ry) {
        tree.blob(centre, rx, ry, rx, 0.75F);
    }

    private static void column(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        boolean thick = height >= 26;
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), log, Direction.Axis.Y);
            if (thick) {
                tree.log(origin.offset(1, y, 0), log, Direction.Axis.Y);
                tree.log(origin.offset(0, y, 1), log, Direction.Axis.Y);
                tree.log(origin.offset(1, y, 1), log, Direction.Axis.Y);
            }
        }
        // thin buttress fins: a wall of log one block thick that drops away from the trunk
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.55F) {
                int off = thick && (dir == Direction.EAST || dir == Direction.SOUTH) ? 1 : 0;
                for (int k = 1; k <= 3; k++) {
                    BlockPos base = origin.offset(dir.getStepX() * (k + off), 0, dir.getStepZ() * (k + off));
                    int fin = Math.max(1, 5 - k * 2 + random.nextInt(2));
                    for (int y = 0; y < fin; y++) {
                        tree.log(base.above(y), log, Direction.Axis.Y);
                    }
                }
            }
        }
        BlockPos top = origin.above(height);
        // a small crown only at the top: a vase of short limbs, each with a flat-topped tuft
        double start = random.nextDouble() * Math.PI * 2;
        int limbs = 4 + random.nextInt(2);
        for (int i = 0; i < limbs; i++) {
            double a = start + i * Math.PI * 2 / limbs + (random.nextDouble() - 0.5) * 0.5;
            double reach = radius * (0.5 + random.nextDouble() * 0.35);
            BlockPos from = top.below(2 + random.nextInt(3));
            BlockPos to = from.offset((int) Math.round(Math.cos(a) * reach), 2 + random.nextInt(2), (int) Math.round(Math.sin(a) * reach));
            tree.line(from, to, log);
            lobe(tree, to.above(), 2.8 + random.nextDouble() * 1.2, 1.3);
        }
        lobe(tree, top.above(2), radius * 0.45, 1.8);
    }

    private static void strangler(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        // a ring of root columns around an empty core, woven: each column leans in and out a little as it climbs
        int[][] ring = {{-1, -1}, {0, -1}, {1, -1}, {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}};
        for (int[] cell : ring) {
            int dx = cell[0], dz = cell[1];
            for (int y = 0; y < height; y++) {
                boolean gap = y > 2 && y < height - 3 && random.nextFloat() < 0.18F;
                if (gap) continue;
                tree.log(origin.offset(dx, y, dz), log, Direction.Axis.Y);
            }
        }
        // cross roots wind round the lattice at a few heights
        for (int y = 3; y < height - 2; y += 3 + random.nextInt(2)) {
            for (int[] cell : ring) {
                if (random.nextFloat() < 0.6F) {
                    tree.log(origin.offset(cell[0] * 2, y, cell[1] * 2), log, Direction.Axis.Y);
                }
            }
        }
        // spreading root feet
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            tree.log(origin.relative(dir, 2), log, dir.getAxis());
            tree.log(origin.relative(dir, 3), log, dir.getAxis());
            tree.log(origin.relative(dir, 2).above(), log, Direction.Axis.Y);
        }
        BlockPos top = origin.above(height);
        double start = random.nextDouble() * Math.PI * 2;
        int limbs = 5;
        for (int i = 0; i < limbs; i++) {
            double a = start + i * Math.PI * 2 / limbs + (random.nextDouble() - 0.5) * 0.5;
            double reach = radius * (0.6 + random.nextDouble() * 0.35);
            BlockPos from = top.below(2);
            BlockPos to = from.offset((int) Math.round(Math.cos(a) * reach), 1 + random.nextInt(3), (int) Math.round(Math.sin(a) * reach));
            tree.line(from, to, log);
            lobe(tree, to.above(), 3.0 + random.nextDouble() * 1.5, 1.8);
            // aerial roots hang from the limbs and reach the ground
            if (random.nextFloat() < 0.7F) {
                tree.aerialRoot(to.below(), 14, false);
            }
        }
        lobe(tree, top.above(2), radius * 0.55, 2.2);
    }
}
