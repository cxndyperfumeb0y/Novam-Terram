package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.custom.CoconutHangingBlock;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * A palm: a slender trunk that leans and curves (a little more than a quarter of its height from the foot to the crown), and a crown
 * of drooping fronds that spring up from the top, arch out and hang down at the tips. The radius sets how long the fronds are
 * (2.5 is a short beach palm, 4 a tall one); the height is the base height plus up to three.
 */
public class PalmTree extends Feature<HandTreeConfiguration> {
    /** Height of a frond above the crown, block by block outwards. */
    private static final int[] ARCH = {1, 1, 0, -1, -2, -3};

    public PalmTree(Codec<HandTreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();
        BlockPos origin = context.origin();

        if (!FeatureUtil.isTerrain(level.getBlockState(origin.below())) || !level.getFluidState(origin).isEmpty()) {
            return false;
        }
        int height = config.baseHeight() + random.nextInt(4);
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        for (int y = 0; y <= height + 3; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }

        // the trunk: leans one way, more towards the top
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        double sway = 1.0D + random.nextInt(3) + random.nextDouble();
        int previous = 0;
        for (int y = 0; y < height; y++) {
            double t = (double) y / height;
            int offset = (int) Math.round(sway * t * t);
            BlockPos column = origin.relative(lean, offset).above(y);
            if (offset != previous) {
                // a step sideways: the log below it is shifted too, so the trunk stays in one piece
                tree.log(origin.relative(lean, offset).above(y - 1), config.logBlock(), Direction.Axis.Y);
            }
            tree.log(column, config.logBlock(), Direction.Axis.Y);
            previous = offset;
        }
        BlockPos top = origin.relative(lean, previous).above(height);
        tree.log(top, config.logBlock(), Direction.Axis.Y);

        // the crown: a tuft in the middle, then fronds in eight directions that arch out and droop
        tree.leaf(top.above());
        tree.leaf(top.above(2));
        int reach = Math.max(3, Math.min(ARCH.length, Math.round(config.radius() + 0.5F)));
        for (Direction d : Direction.Plane.HORIZONTAL) {
            frond(tree, top, d.getStepX(), d.getStepZ(), reach + random.nextInt(2) - 1, random);
        }
        for (int dx = -1; dx <= 1; dx += 2) {
            for (int dz = -1; dz <= 1; dz += 2) {
                frond(tree, top, dx, dz, Math.max(2, reach - 2 + random.nextInt(2)), random);
            }
        }
        // a few coconuts-worth of leaf tufts just under the crown
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.4F) {
                tree.leaf(top.relative(d));
            }
        }
        tree.finish();
        // coconuts hang from the crown, under the leaves of the four main fronds (most of them ripe)
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos nut = top.relative(d);
            if (random.nextFloat() < 0.5F && level.isEmptyBlock(nut) && level.getBlockState(nut.above()).is(config.leavesBlock())) {
                level.setBlock(nut, NTBlocks.COCONUT_HANGING.get().defaultBlockState()
                        .setValue(CoconutHangingBlock.AGE, random.nextFloat() < 0.7F ? 2 : random.nextInt(2)), 2);
            }
        }
        return true;
    }

    private static void frond(TreeBuilder tree, BlockPos top, int dx, int dz, int length, RandomSource random) {
        boolean diagonal = dx != 0 && dz != 0;
        for (int i = 1; i <= Math.min(length, ARCH.length); i++) {
            BlockPos at = top.offset(dx * i, ARCH[i - 1], dz * i);
            tree.leaf(at);
            // a second leaf beside the middle of the frond, so it has some width
            if (!diagonal && (i == 2 || i == 3)) {
                tree.leaf(at.offset(dz, -1, dx));
                tree.leaf(at.offset(-dz, -1, -dx));
            }
            // the tip hangs down one more
            if (i == length && random.nextFloat() < 0.6F) {
                tree.leaf(at.below());
            }
        }
    }
}
