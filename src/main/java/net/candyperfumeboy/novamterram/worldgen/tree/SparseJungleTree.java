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
 * The trees of the Sparse Jungle, open enough to see between:
 * <ul>
 *   <li>EMERGENT: a tall trunk on buttress roots that steps over in its upper third, with a layered, umbrella-shaped crown and long curtains of vine;</li>
 *   <li>BENT: a trunk that curves out and up like a bow, with a wide flat crown far from its foot and one side limb;</li>
 *   <li>THICKET: a low tangle of two or three leaning stems, each with its own round crown;</li>
 *   <li>GIANT: a rare ancient tree with a two-block trunk held up by arching roots, and a huge crown that rises over everything;</li>
 *   <li>TEAK: a long clear trunk that only branches near the top, into limbs that end in broad, airy tufts of large leaves.</li>
 * </ul>
 */
public class SparseJungleTree extends Feature<HandTreeConfiguration> {
    public enum Style { EMERGENT, BENT, THICKET, TEAK, GIANT }

    private final Style style;

    public SparseJungleTree(Codec<HandTreeConfiguration> codec, Style style) {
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
        int height = config.baseHeight() + random.nextInt(4);
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        for (int y = 0; y <= height + 2; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }
        Block log = config.logBlock();
        double radius = config.radius();
        BlockPos top;
        int curtains;
        int curtainLength;
        switch (this.style) {
            case EMERGENT -> { top = emergent(tree, origin, height, radius, log, random); curtains = 8; curtainLength = 6; }
            case BENT -> { top = bent(tree, origin, height, radius, log, random); curtains = 6; curtainLength = 4; }
            case THICKET -> { top = thicket(tree, origin, height, radius, log, random); curtains = 2; curtainLength = 3; }
            case GIANT -> { top = giant(tree, origin, height, radius, log, random); curtains = 14; curtainLength = 8; }
            default -> { top = teak(tree, origin, height, radius, log, random); curtains = 0; curtainLength = 0; }
        }
        tree.bridge();
        tree.finish();
        cocoa(level, origin, height, config.logBlock(), random);

        List<BlockPos> leafList = new ArrayList<>(tree.leafPositions());
        for (int i = 0; i < curtains && !leafList.isEmpty(); i++) {
            BlockPos leaf = leafList.get(random.nextInt(leafList.size()));
            tree.hangVine(leaf, Direction.Plane.HORIZONTAL.getRandomDirection(random), 2 + random.nextInt(curtainLength));
        }
        return top != null;
    }

    /** Cocoa pods on the lower trunk of jungle-log trees, like the vanilla jungle trees have (only where the trunk is straight). */
    private static void cocoa(WorldGenLevel level, BlockPos origin, int height, Block log, RandomSource random) {
        if (log != net.minecraft.world.level.block.Blocks.JUNGLE_LOG) return;
        for (int y = 2; y < Math.min(height, 8); y++) {
            BlockPos trunk = origin.above(y);
            if (!level.getBlockState(trunk).is(log)) continue;
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos pod = trunk.relative(side);
                if (random.nextFloat() < 0.12F && level.isEmptyBlock(pod)) {
                    level.setBlock(pod, net.minecraft.world.level.block.Blocks.COCOA.defaultBlockState()
                            .setValue(net.minecraft.world.level.block.CocoaBlock.AGE, random.nextInt(3))
                            .setValue(net.minecraft.world.level.block.CocoaBlock.FACING, side.getOpposite()), 2);
                }
            }
        }
    }

    /** Short roots splaying out from the foot of the trunk. */
    private static void buttress(TreeBuilder tree, BlockPos origin, Block log, RandomSource random, float chance) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < chance) {
                tree.log(origin.relative(side), log, side.getAxis());
                tree.log(origin.relative(side).above(), log, Direction.Axis.Y);
            }
        }
    }

    private static BlockPos emergent(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        int step = height * 2 / 3;
        for (int y = 0; y < height; y++) {
            if (y == step) {
                tree.log(column.above(y), log, Direction.Axis.Y);
                column = column.relative(lean);
            }
            tree.log(column.above(y), log, Direction.Axis.Y);
        }
        buttress(tree, origin, log, random, 0.85F);
        BlockPos top = column.above(height);
        // three tiers, each narrower than the one below, with air showing between them
        tree.disc(top.below(3), radius, radius * 0.45, 0.8F);
        tree.disc(top.below(), radius * 0.8, 0, 0.95F);
        tree.disc(top.above(), radius * 0.45, 0, 1F);
        double start = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 3; i++) {
            double a = start + i * Math.PI * 2 / 3;
            BlockPos from = column.above(height - 4);
            BlockPos to = from.offset((int) Math.round(Math.cos(a) * radius * 0.6), 2, (int) Math.round(Math.sin(a) * radius * 0.6));
            tree.line(from, to, log);
            tree.blob(to.above(), 2.2, 1.3, 2.2, 0.9F);
        }
        return top;
    }

    private static BlockPos bent(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction side = lean.getClockWise();
        int bend = 3 + random.nextInt(3);
        int sway = random.nextInt(3) - 1;
        BlockPos last = origin;
        for (int y = 0; y < height; y++) {
            double t = (double) y / height;
            int out = (int) Math.round(t * t * bend);
            int drift = (int) Math.round(t * sway);
            BlockPos here = origin.above(y).relative(lean, out).relative(side, drift);
            // a bend must stay joined: fill the corner when the trunk steps sideways
            if (y > 0 && (here.getX() != last.getX() || here.getZ() != last.getZ())) {
                tree.log(new BlockPos(here.getX(), last.getY(), here.getZ()), log, Direction.Axis.Y);
            }
            tree.log(here, log, Direction.Axis.Y);
            last = here;
        }
        buttress(tree, origin, log, random, 0.5F);
        BlockPos top = last.above();
        tree.blob(top, radius, 2.0, radius, 0.92F);
        tree.disc(top.above(2), radius * 0.6, 0, 0.9F);
        // one limb on the other side, balancing the crown
        BlockPos from = origin.above(height * 2 / 3).relative(lean, Math.max(1, bend * 4 / 9));
        BlockPos to = from.relative(lean.getOpposite(), 3).above(2);
        tree.line(from, to, log);
        tree.blob(to.above(), 2.4, 1.4, 2.4, 0.9F);
        return top;
    }

    private static BlockPos thicket(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        int stems = 2 + random.nextInt(2);
        double start = random.nextDouble() * Math.PI * 2;
        BlockPos tallest = origin;
        for (int i = 0; i < stems; i++) {
            double a = start + i * Math.PI * 2 / stems;
            int h = Math.max(4, height / 2 + random.nextInt(3));
            BlockPos to = origin.offset((int) Math.round(Math.cos(a) * 2), h, (int) Math.round(Math.sin(a) * 2));
            tree.line(origin, to, log);
            tree.blob(to.above(), radius * 0.6, 1.6, radius * 0.6, 0.9F);
            if (to.getY() > tallest.getY()) {
                tallest = to;
            }
        }
        return tallest;
    }

    private static BlockPos teak(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        for (int y = 0; y < height; y++) {
            if (y == height / 3 && random.nextFloat() < 0.6F) {
                tree.log(column.above(y), log, Direction.Axis.Y);
                column = column.relative(lean);
            }
            tree.log(column.above(y), log, Direction.Axis.Y);
        }
        buttress(tree, origin, log, random, 0.4F);
        BlockPos top = column.above(height);
        // four limbs rising from just under the crown, each ending in a tuft of big flat leaves
        double start = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 4; i++) {
            double a = start + i * Math.PI / 2 + (random.nextDouble() - 0.5) * 0.5;
            int reach = (int) Math.round(radius * (0.55 + random.nextDouble() * 0.2));
            BlockPos from = column.above(height - 3 - random.nextInt(2));
            BlockPos to = from.offset((int) Math.round(Math.cos(a) * reach), 2 + random.nextInt(2), (int) Math.round(Math.sin(a) * reach));
            tree.line(from, to, log);
            tree.disc(to.above(), 2.6, 0, 0.8F);
            tree.disc(to, 1.8, 0, 0.7F);
        }
        tree.disc(top.above(), radius * 0.55, 0, 0.85F);
        tree.disc(top, radius * 0.4, 0, 0.8F);
        return top;
    }

    private static BlockPos giant(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        for (int y = 0; y < height; y++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    tree.log(origin.offset(dx, y, dz), log, Direction.Axis.Y);
                }
            }
        }
        // arching roots: each leaves the trunk at about head height and comes down three or four blocks out
        double start = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 6; i++) {
            double a = start + i * Math.PI / 3 + (random.nextDouble() - 0.5) * 0.4;
            int reach = 3 + random.nextInt(2);
            BlockPos from = origin.offset(a > Math.PI ? 1 : 0, 6 + random.nextInt(4), 0);
            BlockPos to = origin.offset((int) Math.round(Math.cos(a) * (reach + 1)), 0, (int) Math.round(Math.sin(a) * (reach + 1)));
            tree.line(from, to, log);
            tree.log(to.above(), log, Direction.Axis.Y);
            tree.log(from.relative(Direction.Plane.HORIZONTAL.getRandomDirection(random)), log, Direction.Axis.Y);
        }
        BlockPos top = origin.above(height);
        tree.disc(top.below(5), radius * 0.85, radius * 0.4, 0.7F);
        tree.disc(top.below(2), radius, 0, 0.9F);
        tree.disc(top, radius * 0.8, 0, 1F);
        tree.disc(top.above(2), radius * 0.45, 0, 1F);
        double limb = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 5; i++) {
            double a = limb + i * Math.PI * 2 / 5;
            BlockPos from = top.below(6);
            BlockPos to = from.offset((int) Math.round(Math.cos(a) * radius * 0.7), 3, (int) Math.round(Math.sin(a) * radius * 0.7));
            tree.line(from, to, log);
            tree.blob(to.above(), 2.8, 1.6, 2.8, 0.9F);
        }
        return top;
    }
}
