package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.custom.BananaHangingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * A clump of banana "trees": a tall green pseudo-stem with a crown of long arching leaves that droop at the tips,
 * and a bunch (blossom, green or ripe bananas) hanging from the crown beside the stem. A clump is one main stem and
 * up to three shorter suckers around it, like a real banana plant.
 */
public class BananaTree extends Feature<HandTreeConfiguration> {
    public BananaTree(Codec<HandTreeConfiguration> codec) {
        super(codec);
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
        boolean any = stem(level, random, origin, config.baseHeight() + random.nextInt(3));
        int suckers = random.nextInt(4);
        for (int i = 0; i < suckers; i++) {
            BlockPos at = ground(level, origin.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2));
            if (at != null && !at.equals(origin)) {
                any |= stem(level, random, at, Math.max(3, config.baseHeight() - 1 - random.nextInt(2)));
            }
        }
        return any;
    }

    private static boolean free(WorldGenLevel level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        return s.isAir() || s.is(BlockTags.REPLACEABLE_BY_TREES);
    }

    /** The spot for a sucker: dirt below and room above, within two blocks up or down. */
    private static BlockPos ground(WorldGenLevel level, BlockPos p) {
        for (int dy : new int[]{0, -1, 1, -2, 2}) {
            BlockPos q = p.above(dy);
            if (level.getBlockState(q.below()).is(BlockTags.DIRT) && free(level, q)) {
                return q;
            }
        }
        return null;
    }

    private boolean stem(WorldGenLevel level, RandomSource random, BlockPos base, int height) {
        for (int y = 0; y <= height + 1; y++) {
            if (!free(level, base.above(y))) {
                return false;
            }
        }
        BlockState stem = NTBlocks.BANANA_STEM.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        for (int y = 0; y < height; y++) {
            level.setBlock(base.above(y), stem, 2);
        }
        BlockPos top = base.above(height - 1);
        BlockState leaf = NTBlocks.BANANA_LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);

        // a small tuft in the middle
        leaf(level, top.above(), leaf);
        leaf(level, top.above(2), leaf);

        // 7 or 8 fronds arching out from the top: up, out, out, then drooping
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, 1}, {1, -1}, {-1, -1}};
        for (int[] d : dirs) {
            if (d[0] != 0 && d[1] != 0 && random.nextFloat() < 0.3F) {
                continue;
            }
            int length = 3 + random.nextInt(2);
            for (int k = 1; k <= length; k++) {
                int dy = k <= 2 ? 1 : k == 3 ? 0 : -1;
                BlockPos at = top.offset(d[0] * k, dy, d[1] * k);
                leaf(level, at, leaf);
                // a broad blade: a leaf beside the middle of the frond
                if ((k == 2 || k == 3) && random.nextFloat() < 0.6F) {
                    leaf(level, at.offset(d[1] != 0 && d[0] == 0 ? 1 : 0, 0, d[0] != 0 && d[1] == 0 ? 1 : 0), leaf);
                }
            }
        }

        // bunches hang from the first leaf of the crown, right beside the stem
        int bunches = 1 + random.nextInt(2);
        for (int i = 0; i < bunches; i++) {
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos hang = top.relative(side);
            if (level.isEmptyBlock(hang) && level.getBlockState(hang.above()).is(NTBlocks.BANANA_LEAVES.get())) {
                level.setBlock(hang, NTBlocks.BANANA_HANGING.get().defaultBlockState()
                        .setValue(BananaHangingBlock.AGE, random.nextInt(3)), 2);
            }
        }
        return true;
    }

    private static void leaf(WorldGenLevel level, BlockPos p, BlockState leaf) {
        if (free(level, p)) {
            level.setBlock(p, leaf, 2);
        }
    }
}
