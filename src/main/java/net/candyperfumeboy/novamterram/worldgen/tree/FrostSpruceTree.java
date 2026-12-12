package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * The tall, narrow red spruce of the Adirondack boreal forest: a bare trunk under a ragged spire of
 * tiered boughs, with the lowest tiers drooping into a skirt. The leaves are the frosted ones.
 */
public class FrostSpruceTree extends Feature<HandTreeConfiguration> {
    public FrostSpruceTree(Codec<HandTreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();
        BlockPos origin = context.origin();

        int height = config.baseHeight() + random.nextInt(7);
        double radius = config.radius();
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);

        for (int y = 0; y <= height + 2; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }
        BlockState ground = level.getBlockState(origin.below());
        if (!ground.is(net.minecraft.tags.BlockTags.DIRT) && !ground.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)) {
            return false;
        }

        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), config.logBlock(), Direction.Axis.Y);
        }

        // Tiers every second block: wide at the foot, tapering to a spire. Odd tiers are thinner so the boughs read as layers.
        int firstTier = 7;   // the lowest branches: the bare trunk below keeps the forest floor open
        for (int y = firstTier; y < height; y++) {
            double t = (double) (y - firstTier) / Math.max(1, height - firstTier);
            double r = radius * (1.0 - t) + 0.6;
            boolean wide = (y - firstTier) % 2 == 0;
            tree.disc(origin.above(y), wide ? r : Math.max(0.8, r - 1.2), 0.0, wide ? 0.92F : 0.85F);
            if (wide && y <= firstTier + 4) {
                // the drooping skirt: a ring of leaves hanging one block below the tier's edge
                tree.disc(origin.above(y - 1), r, Math.max(0.0, r - 1.2), 0.55F);
            }
        }
        tree.leaf(origin.above(height));
        tree.leaf(origin.above(height + 1));
        tree.leaf(origin.above(height + 2));
        tree.finish();
        return true;
    }
}
