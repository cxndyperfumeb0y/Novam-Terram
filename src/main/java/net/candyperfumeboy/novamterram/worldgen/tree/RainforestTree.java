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
 * The trees of the Amazon lowland rainforest, in four storeys:
 * <ul>
 *   <li>GIANT: an emergent kapok/mahogany, a two-block trunk on tall plank-like buttress fins, rising far over the canopy
 *       to a wide crown made of several separate lobes (not one flat disc) with heavy curtains of vine;</li>
 *   <li>CANOPY: the tree that makes the roof: a straight trunk on small buttresses, branching into three or four limbs
 *       that each carry a rounded lobe of leaves, so the roof is lumpy and has gaps of sky;</li>
 *   <li>UNDERSTORY: a slim, slightly curved young tree with one or two clumps of big leaves, growing in the shade;</li>
 *   <li>PALM: a thin ringed trunk with a crown of long drooping fronds.</li>
 * </ul>
 */
public class RainforestTree extends Feature<HandTreeConfiguration> {
    public enum Style { GIANT, CANOPY, UNDERSTORY, PALM }

    private final Style style;

    public RainforestTree(Codec<HandTreeConfiguration> codec, Style style) {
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
        int curtainLength;
        switch (this.style) {
            case GIANT -> { giant(tree, origin, height, radius, log, random); curtains = 16; curtainLength = 9; }
            case CANOPY -> { canopy(tree, origin, height, radius, log, random); curtains = 7; curtainLength = 6; }
            case UNDERSTORY -> { understory(tree, origin, height, radius, log, random); curtains = 1; curtainLength = 3; }
            default -> { palm(tree, origin, height, log, random); curtains = 0; curtainLength = 0; }
        }
        tree.bridge();
        tree.finish();
        if (this.style != Style.PALM) {
            cocoa(level, origin, height, log, random);
        }
        List<BlockPos> leafList = new ArrayList<>(tree.leafPositions());
        for (int i = 0; i < curtains && !leafList.isEmpty(); i++) {
            BlockPos leaf = leafList.get(random.nextInt(leafList.size()));
            tree.hangVine(leaf, Direction.Plane.HORIZONTAL.getRandomDirection(random), 2 + random.nextInt(curtainLength));
        }
        return true;
    }

    /** Cocoa pods on the lower trunk of jungle-log trees. */
    private static void cocoa(WorldGenLevel level, BlockPos origin, int height, Block log, RandomSource random) {
        if (log != Blocks.JUNGLE_LOG) return;
        for (int y = 2; y < Math.min(height, 9); y++) {
            BlockPos trunk = origin.above(y);
            if (!level.getBlockState(trunk).is(log)) continue;
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos pod = trunk.relative(side);
                if (random.nextFloat() < 0.1F && level.isEmptyBlock(pod)) {
                    level.setBlock(pod, Blocks.COCOA.defaultBlockState()
                            .setValue(net.minecraft.world.level.block.CocoaBlock.AGE, random.nextInt(3))
                            .setValue(net.minecraft.world.level.block.CocoaBlock.FACING, side.getOpposite()), 2);
                }
            }
        }
    }

    /** A rounded lobe of leaves: fuller on top, ragged below. */
    private static void lobe(TreeBuilder tree, BlockPos centre, double rx, double ry) {
        tree.blob(centre, rx, ry, rx, 0.78F);
        tree.blob(centre.above(), rx * 0.7, ry * 0.7, rx * 0.7, 0.9F);
    }

    private static BlockPos limb(TreeBuilder tree, BlockPos from, double angle, double reach, int rise, Block log) {
        BlockPos to = from.offset((int) Math.round(Math.cos(angle) * reach), rise, (int) Math.round(Math.sin(angle) * reach));
        tree.line(from, to, log);
        return to;
    }

    private static void giant(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        // a two-block trunk
        for (int y = 0; y < height; y++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    tree.log(origin.offset(dx, y, dz), log, Direction.Axis.Y);
                }
            }
        }
        // buttress fins: a tall wall of log on each side that thins out and drops away from the trunk
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            for (int lane = 0; lane <= 1; lane++) {
                if (random.nextFloat() < 0.35F && lane == 1) continue;
                int reach = 3 + random.nextInt(2);
                for (int k = 1; k <= reach; k++) {
                    int fin = Math.max(1, (int) Math.round((reach - k + 1) * 1.7) + (k == 1 ? 1 : 0));
                    BlockPos base;
                    if (dir.getStepZ() == 0) {
                        base = origin.offset(dir.getStepX() > 0 ? 1 + k : -k, 0, lane);
                    } else {
                        base = origin.offset(lane, 0, dir.getStepZ() > 0 ? 1 + k : -k);
                    }
                    for (int y = 0; y < fin; y++) {
                        tree.log(base.above(y), log, Direction.Axis.Y);
                    }
                }
            }
        }
        BlockPos top = origin.above(height);
        // heavy limbs spreading from the top, each carrying its own lobe
        double start = random.nextDouble() * Math.PI * 2;
        int limbs = 5 + random.nextInt(2);
        for (int i = 0; i < limbs; i++) {
            double a = start + i * Math.PI * 2 / limbs + (random.nextDouble() - 0.5) * 0.5;
            double reach = radius * (0.55 + random.nextDouble() * 0.35);
            BlockPos from = top.below(4 + random.nextInt(3)).offset(a > Math.PI ? 1 : 0, 0, 0);
            BlockPos to = limb(tree, from, a, reach, 2 + random.nextInt(3), log);
            lobe(tree, to.above(), 3.2 + random.nextDouble() * 1.8, 1.9 + random.nextDouble() * 0.8);
        }
        lobe(tree, top.above(2), radius * 0.5, 2.6);
        // a few tufts at different heights below, so the crown is not a single flat cap
        for (int i = 0; i < 3; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            BlockPos to = limb(tree, top.below(8 + i * 2), a, 3 + random.nextInt(3), 1, log);
            tree.blob(to.above(), 2.4, 1.4, 2.4, 0.85F);
        }
    }

    private static void canopy(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        int step = height / 3 + random.nextInt(3);
        for (int y = 0; y < height; y++) {
            if (y == step && random.nextFloat() < 0.7F) {
                tree.log(column.above(y), log, Direction.Axis.Y);
                column = column.relative(lean);
            }
            tree.log(column.above(y), log, Direction.Axis.Y);
        }
        // small buttresses: two blocks tall, one out
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.65F) {
                tree.log(origin.relative(side), log, Direction.Axis.Y);
                if (random.nextBoolean()) tree.log(origin.relative(side).above(), log, Direction.Axis.Y);
            }
        }
        BlockPos top = column.above(height);
        double start = random.nextDouble() * Math.PI * 2;
        int limbs = 3 + random.nextInt(2);
        for (int i = 0; i < limbs; i++) {
            double a = start + i * Math.PI * 2 / limbs + (random.nextDouble() - 0.5) * 0.6;
            double reach = radius * (0.5 + random.nextDouble() * 0.4);
            BlockPos from = column.above(height - 3 - random.nextInt(3));
            BlockPos to = limb(tree, from, a, reach, 1 + random.nextInt(3), log);
            lobe(tree, to.above(), 2.4 + random.nextDouble() * 1.4, 1.6 + random.nextDouble() * 0.6);
        }
        lobe(tree, top.above(), radius * 0.55, 2.0);
    }

    private static void understory(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos last = origin;
        int bend = 1 + random.nextInt(2);
        for (int y = 0; y < height; y++) {
            int out = (int) Math.round((double) y / height * bend);
            BlockPos here = origin.above(y).relative(lean, out);
            if (y > 0 && (here.getX() != last.getX() || here.getZ() != last.getZ())) {
                tree.log(new BlockPos(here.getX(), last.getY(), here.getZ()), log, Direction.Axis.Y);
            }
            tree.log(here, log, Direction.Axis.Y);
            last = here;
        }
        BlockPos top = last.above();
        tree.blob(top, radius, 1.7, radius, 0.92F);
        if (random.nextBoolean()) {
            BlockPos to = limb(tree, last.below(2), random.nextDouble() * Math.PI * 2, 2, 1, log);
            tree.blob(to.above(), radius * 0.6, 1.2, radius * 0.6, 0.9F);
        }
    }

    private static void palm(TreeBuilder tree, BlockPos origin, int height, Block log, RandomSource random) {
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos last = origin;
        for (int y = 0; y < height; y++) {
            int out = y > height / 2 && random.nextFloat() < 0.3F ? 1 : 0;
            BlockPos here = origin.above(y).relative(lean, y > height * 2 / 3 ? 1 : 0);
            if (out == 1 && y > height * 3 / 4) here = here.relative(lean);
            if (y > 0 && (here.getX() != last.getX() || here.getZ() != last.getZ())) {
                tree.log(new BlockPos(here.getX(), last.getY(), here.getZ()), log, Direction.Axis.Y);
            }
            tree.log(here, log, Direction.Axis.Y);
            last = here;
        }
        BlockPos top = last;
        tree.leaf(top.above());
        tree.leaf(top.above(2));
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4 + (random.nextDouble() - 0.5) * 0.3;
            int len = 3 + random.nextInt(2);
            for (int k = 1; k <= len; k++) {
                int dy = k <= 1 ? 1 : k == 2 ? 1 : k == 3 ? 0 : -1;
                BlockPos at = top.offset((int) Math.round(Math.cos(a) * k), dy, (int) Math.round(Math.sin(a) * k));
                tree.leaf(at);
                if (k >= 2) tree.leaf(at.relative(Direction.Plane.HORIZONTAL.getRandomDirection(random)));
            }
        }
    }
}
