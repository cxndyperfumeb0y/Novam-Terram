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
 * The trees of the Karst Jungle, shaped by the towers they grow between:
 * <ul>
 *   <li>TOWER: a very tall, slender trunk on a flared root foot, with a small crown of layered leaf plates at the top;</li>
 *   <li>TERRACE: a pagoda tree whose crown is three or four flat tiers, each narrower than the one below;</li>
 *   <li>LEANER: a trunk that bends out and up toward the light, trailing curtains of vines from its crown.</li>
 * </ul>
 */
public class KarstTree extends Feature<HandTreeConfiguration> {
    public enum Style { TOWER, TERRACE, LEANER, UMBRELLA, CLOUD }

    private final Style style;

    public KarstTree(Codec<HandTreeConfiguration> codec, Style style) {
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
        for (int y = 0; y <= height + 3; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }
        Block log = config.logBlock();
        double radius = config.radius();
        BlockPos top;
        switch (this.style) {
            case TOWER -> top = tower(tree, origin, height, radius, log, random);
            case TERRACE -> top = terrace(tree, origin, height, radius, log, random);
            case UMBRELLA -> top = umbrella(tree, origin, height, radius, log, random);
            case CLOUD -> top = cloud(tree, origin, height, radius, log, random);
            default -> top = leaner(tree, origin, height, radius, log, random);
        }
        tree.bridge();
        tree.finish();
        // vines trailing off the crown
        List<BlockPos> leafList = new ArrayList<>(tree.leafPositions());
        int curtains = this.style == Style.LEANER ? 7 : 3;
        for (int i = 0; i < curtains && !leafList.isEmpty(); i++) {
            BlockPos leaf = leafList.get(random.nextInt(leafList.size()));
            tree.hangVine(leaf, Direction.Plane.HORIZONTAL.getRandomDirection(random), 2 + random.nextInt(4));
        }
        return top != null;
    }

    private static BlockPos tower(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), log, Direction.Axis.Y);
        }
        // a flared foot of root buttresses
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.8F) {
                tree.log(origin.relative(side), log, Direction.Axis.Y);
                if (random.nextBoolean()) {
                    tree.log(origin.relative(side).above(), log, Direction.Axis.Y);
                }
            }
        }
        BlockPos top = origin.above(height);
        tree.disc(top.below(3), radius * 0.6, 0.0, 0.75F);
        tree.disc(top.below(1), radius, 0.0, 0.9F);
        tree.disc(top.above(), radius * 0.7, 0.0, 0.9F);
        tree.disc(top.above(2), radius * 0.35, 0.0, 0.85F);
        tree.leaf(top.above(3));
        return top;
    }

    private static BlockPos terrace(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), log, Direction.Axis.Y);
        }
        int tiers = 3 + random.nextInt(2);
        for (int i = 0; i < tiers; i++) {
            int y = height - 2 - i * 3;
            if (y < 3) {
                break;
            }
            double r = radius * (0.55 + 0.45 * (i / (double) tiers));
            BlockPos c = origin.above(y);
            for (Direction side : Direction.Plane.HORIZONTAL) {
                tree.line(c, c.relative(side, 2), log);
            }
            tree.disc(c.above(), r, 0.0, 0.9F);
            tree.disc(c, r * 0.7, r * 0.3, 0.55F);
        }
        BlockPos top = origin.above(height);
        tree.disc(top, radius * 0.4, 0.0, 0.9F);
        tree.leaf(top.above());
        return top;
    }

    private static BlockPos leaner(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos at = origin;
        for (int y = 0; y < height; y++) {
            if (y > 2 && y % 3 == 0) {
                at = at.relative(lean);
            }
            tree.log(at.above(y), log, Direction.Axis.Y);
        }
        BlockPos top = at.above(height);
        tree.log(top, log, Direction.Axis.Y);
        tree.blob(top.above(), radius, radius * 0.6, radius, 0.9F);
        // one low bough on the lee side to carry vines
        BlockPos bough = at.above(height / 2).relative(lean.getOpposite(), 2);
        tree.line(at.above(height / 2), bough, log);
        tree.blob(bough.above(), radius * 0.55, radius * 0.4, radius * 0.55, 0.85F);
        return top;
    }

    /** A slim, slightly bowed trunk that spreads at the top into a flat, layered umbrella of leaf plates on radiating arms. */
    private static BlockPos umbrella(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos at = origin;
        for (int y = 0; y < height; y++) {
            if (y > height / 2 && y % 4 == 0) {
                at = at.relative(lean);
            }
            tree.log(at.above(y), log, Direction.Axis.Y);
        }
        BlockPos top = at.above(height);
        tree.log(top, log, Direction.Axis.Y);
        int arms = 4 + random.nextInt(3);
        for (int i = 0; i < arms; i++) {
            double angle = (Math.PI * 2 * i / arms) + random.nextDouble() * 0.4;
            int reach = (int) Math.round(radius * 0.55 + random.nextInt(2));
            BlockPos end = top.offset((int) Math.round(Math.cos(angle) * reach), 1 + random.nextInt(2), (int) Math.round(Math.sin(angle) * reach));
            tree.line(top, end, log);
            tree.disc(end, radius * 0.5, 0.0, 0.92F);
            tree.disc(end.above(), radius * 0.3, 0.0, 0.85F);
            tree.disc(end.below(), radius * 0.35, radius * 0.15, 0.5F);
        }
        tree.disc(top.above(), radius * 0.5, 0.0, 0.92F);
        return top;
    }

    /** A cloud-pruned tree: a zigzagging trunk whose side boughs each end in a rounded, flat-bottomed cloud of leaves. */
    private static BlockPos cloud(TreeBuilder tree, BlockPos origin, int height, double radius, Block log, RandomSource random) {
        Direction a = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction b = a.getClockWise();
        BlockPos at = origin;
        for (int y = 0; y < height; y++) {
            if (y > 1 && y % 3 == 0) {
                at = at.relative((y / 3) % 2 == 0 ? a : b);
            }
            tree.log(at.above(y), log, Direction.Axis.Y);
            if (y >= 4 && y < height - 2 && y % 4 == 0) {
                Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                BlockPos from = at.above(y);
                BlockPos end = from.relative(side, 3).above();
                tree.line(from, end, log);
                tree.blob(end.above(), radius * 0.6, radius * 0.3, radius * 0.6, 0.92F);
            }
        }
        BlockPos top = at.above(height);
        tree.log(top, log, Direction.Axis.Y);
        tree.blob(top.above(), radius, radius * 0.45, radius, 0.92F);
        return top;
    }
}
