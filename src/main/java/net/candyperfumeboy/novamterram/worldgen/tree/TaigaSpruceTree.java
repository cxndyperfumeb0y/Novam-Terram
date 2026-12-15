package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * Three spruce shapes that grow among the vanilla ones in the taigas, all in vanilla spruce blocks:
 * a SPIRE (very tall and narrow with short, sparse tiers), a WINDSWEPT spruce (leans over, boughs streaming to one side),
 * and a SNOWY spruce (heavy tiers with snow resting on the boughs).
 */
public class TaigaSpruceTree extends Feature<HandTreeConfiguration> {
    public enum Style { SPIRE, WINDSWEPT, SNOWY }

    private final Style style;

    public TaigaSpruceTree(Codec<HandTreeConfiguration> codec, Style style) {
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
        int height = config.baseHeight() + random.nextInt(5);
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        for (int y = 0; y <= height + 2; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }
        double radius = config.radius();
        Direction wind = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos top;
        if (style == Style.WINDSWEPT) {
            // the trunk bends downwind in two steps, boughs streaming to the lee side
            BlockPos at = origin;
            for (int y = 0; y < height; y++) {
                if (y == height / 3 || y == height * 2 / 3) {
                    at = at.relative(wind);
                }
                tree.log(at.above(y), config.logBlock(), Direction.Axis.Y);
            }
            top = at.above(height);
            for (int y = 3; y < height; y++) {
                double t = (double) (y - 3) / Math.max(1, height - 3);
                double r = radius * (1.0 - t) + 0.5;
                BlockPos c = at.above(y);
                if (y < height / 3) {
                    c = origin.above(y);
                } else if (y < height * 2 / 3) {
                    c = origin.relative(wind).above(y);
                }
                if ((y - 3) % 2 == 0) {
                    tree.disc(c, r * 0.6, 0.0, 0.85F);
                    tree.disc(c.relative(wind), r * 0.9, 0.0, 0.8F);
                    tree.disc(c.relative(wind, 2), r * 0.7, 0.0, 0.6F);
                } else {
                    tree.disc(c.relative(wind), Math.max(0.8, r * 0.6), 0.0, 0.7F);
                }
            }
        } else {
            for (int y = 0; y < height; y++) {
                tree.log(origin.above(y), config.logBlock(), Direction.Axis.Y);
            }
            top = origin.above(height);
            int first = style == Style.SPIRE ? 5 : 3;
            for (int y = first; y < height; y++) {
                double t = (double) (y - first) / Math.max(1, height - first);
                double r = radius * (1.0 - t * (style == Style.SPIRE ? 0.8 : 1.0)) + 0.5;
                int step = style == Style.SPIRE ? 3 : 2;
                if ((y - first) % step == 0) {
                    tree.disc(origin.above(y), r, 0.0, style == Style.SPIRE ? 0.75F : 0.95F);
                    if (style == Style.SNOWY) {
                        tree.disc(origin.above(y - 1), r, Math.max(0.0, r - 1.0), 0.6F);   // drooping under-skirt
                    }
                } else if (style == Style.SNOWY) {
                    tree.disc(origin.above(y), Math.max(0.8, r - 1.4), 0.0, 0.85F);
                } else {
                    tree.leaf(origin.above(y).relative(Direction.Plane.HORIZONTAL.getRandomDirection(random)));
                }
            }
        }
        tree.leaf(top);
        tree.leaf(top.above());
        if (style != Style.WINDSWEPT) {
            tree.leaf(top.above(2));
        }
        tree.finish();

        if (style == Style.SNOWY) {
            // snow resting on the boughs: a thin layer on top of leaves with open air above
            for (BlockPos p : new java.util.ArrayList<>(tree.leafPositions())) {
                BlockPos up = p.above();
                if (level.isEmptyBlock(up) && random.nextFloat() < 0.55F) {
                    level.setBlock(up, Blocks.SNOW.defaultBlockState(), 2);
                }
            }
        }
        return true;
    }
}
