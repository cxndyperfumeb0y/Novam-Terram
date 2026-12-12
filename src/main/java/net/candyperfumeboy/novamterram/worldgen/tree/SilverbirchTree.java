package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import java.util.ArrayList;
import java.util.List;

/**
 * The three trees of the Silverbirch Taiga, each with its own outline so the forest never reads as one repeated shape:
 * <ul>
 *   <li>WEEPING: a slim white trunk with arching boughs whose tips let silver strands hang down like a willow.</li>
 *   <li>STOOL: three or four leaning trunks from one root crown, each with a small narrow crown of its own.</li>
 *   <li>GHOST: a very tall, bare trunk under a thin spindle of leaves, the pale spire that shows above the canopy.</li>
 * </ul>
 */
public class SilverbirchTree extends Feature<HandTreeConfiguration> {
    public enum Kind { WEEPING, STOOL, GHOST }

    private final Kind kind;

    public SilverbirchTree(Codec<HandTreeConfiguration> codec, Kind kind) {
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
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        int height = config.baseHeight() + random.nextInt(kind == Kind.GHOST ? 7 : 4);
        for (int y = 0; y <= height + 1; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }

        List<BlockPos> strands = new ArrayList<>();
        switch (kind) {
            case WEEPING -> weeping(tree, random, config, origin, height, strands);
            case STOOL -> stool(tree, random, config, origin, height);
            case GHOST -> ghost(tree, random, config, origin, height);
        }
        tree.finish();
        // The hanging strands go in after the crown, each one only where its anchor leaf really exists
        for (BlockPos anchor : strands) {
            tree.hangLeaves(anchor, config.leavesBlock(), 2 + random.nextInt(4));
        }
        return true;
    }

    private void weeping(TreeBuilder tree, RandomSource random, HandTreeConfiguration config, BlockPos origin, int height, List<BlockPos> strands) {
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), config.logBlock(), Direction.Axis.Y);
        }
        double radius = config.radius();
        // Boughs arch out and up from the upper half of the trunk, getting shorter towards the top
        int boughs = 6 + random.nextInt(3);
        double turn = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < boughs; i++) {
            double angle = turn + i * (Math.PI * 2 / boughs) * 1.0 + (random.nextDouble() - 0.5) * 0.4;
            int fromY = height - 5 + (i % 3);
            double reach = radius * (1.0 - 0.12 * (i % 3)) + random.nextDouble();
            BlockPos root = origin.above(Math.max(3, fromY));
            BlockPos tip = root.offset((int) Math.round(Math.cos(angle) * reach), 1 + random.nextInt(2), (int) Math.round(Math.sin(angle) * reach));
            tree.line(root, tip, config.logBlock());
            tree.blob(tip, 1.5, 1.0, 1.5, 0.92F);
            // Strands start from the leaves on the underside of the tip
            for (int s = 0; s < 6; s++) {
                BlockPos anchor = tip.offset(random.nextInt(3) - 1, -1, random.nextInt(3) - 1);
                if (tree.hasLeaf(anchor)) {
                    strands.add(anchor);
                }
            }
        }
        // A small, airy top
        tree.blob(origin.above(height), 1.7, 1.6, 1.7, 0.92F);
        tree.leaf(origin.above(height + 1));
    }

    private void stool(TreeBuilder tree, RandomSource random, HandTreeConfiguration config, BlockPos origin, int height) {
        double radius = config.radius();
        int stems = 3 + random.nextInt(2);
        double turn = random.nextDouble() * Math.PI * 2;
        tree.log(origin, config.logBlock(), Direction.Axis.Y);
        for (int i = 0; i < stems; i++) {
            double angle = turn + i * (Math.PI * 2 / stems) + (random.nextDouble() - 0.5) * 0.6;
            int lean = 2 + random.nextInt(3);
            int stemHeight = height - 2 + random.nextInt(4) - i % 2;
            BlockPos end = origin.offset((int) Math.round(Math.cos(angle) * lean), stemHeight, (int) Math.round(Math.sin(angle) * lean));
            // The trunk bends: it rises straight first, then leans out for the last stretch
            BlockPos bend = origin.offset((int) Math.round(Math.cos(angle) * Math.min(1, lean)), Math.max(2, stemHeight / 2), (int) Math.round(Math.sin(angle) * Math.min(1, lean)));
            tree.line(origin, bend, config.logBlock());
            tree.line(bend, end, config.logBlock());
            // A narrow crown: tall and slim, with a thinner skirt below it
            tree.blob(end.above(), radius * 0.62, radius * 1.0, radius * 0.62, 0.95F);
            tree.blob(end.below(2), radius * 0.5, radius * 0.5, radius * 0.5, 0.7F);
        }
    }

    private void ghost(TreeBuilder tree, RandomSource random, HandTreeConfiguration config, BlockPos origin, int height) {
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), config.logBlock(), Direction.Axis.Y);
        }
        double radius = config.radius();
        int crownStart = (int) (height * 0.45);
        // A spindle: thin at the foot, widest about a third of the way up the crown, a needle at the top
        for (int y = crownStart; y < height; y++) {
            double t = (double) (y - crownStart) / Math.max(1, height - crownStart);
            double r = 0.8 + radius * Math.sin(Math.min(1.0, t * 1.15) * Math.PI) * (1.0 - 0.25 * t);
            tree.disc(origin.above(y), r, 0.0, 0.9F);
            // Short twig stubs carry the leaves outwards, so the outline is a little ragged rather than smooth
            if ((y - crownStart) % 3 == 0 && r > 1.5) {
                Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                tree.log(origin.above(y).relative(side), config.logBlock(), side.getAxis());
            }
        }
        tree.leaf(origin.above(height));
        tree.leaf(origin.above(height + 1));
    }
}
