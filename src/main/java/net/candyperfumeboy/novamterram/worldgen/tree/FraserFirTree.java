package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * The Fraser fir of the high Appalachians: a dense, dark, very narrow cone of boughs that runs
 * almost to the ground, like a Christmas tree.
 */
public class FraserFirTree extends Feature<HandTreeConfiguration> {
    public FraserFirTree(Codec<HandTreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();
        BlockPos origin = context.origin();

        int height = config.baseHeight() + random.nextInt(6);
        double radius = config.radius();
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);

        for (int y = 0; y <= height + 2; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }
        var ground = level.getBlockState(origin.below());
        if (!ground.is(BlockTags.DIRT) && !ground.is(BlockTags.BASE_STONE_OVERWORLD)) {
            return false;
        }

        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), config.logBlock(), Direction.Axis.Y);
        }
        int firstTier = 5 + random.nextInt(2);   // the bare trunk below keeps the forest floor open
        for (int y = firstTier; y < height; y++) {
            double t = (double) (y - firstTier) / Math.max(1, height - firstTier);
            double r = radius * Math.pow(1.0 - t, 0.9) + 0.5;
            // every other layer is a little fuller, giving the stepped outline of a fir
            tree.disc(origin.above(y), (y - firstTier) % 2 == 0 ? r : r * 0.72, 0.0, 0.97F);
        }
        tree.leaf(origin.above(height));
        tree.leaf(origin.above(height + 1));
        tree.leaf(origin.above(height + 2));
        tree.finish();
        return true;
    }
}
