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
 * A wind-bent mountain birch (krummholz) for the high Adirondack slopes: a short, crooked trunk
 * that leans away from the wind under a flat crown swept to one side.
 */
public class KrummholzBirch extends Feature<HandTreeConfiguration> {
    public KrummholzBirch(Codec<HandTreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();
        BlockPos origin = context.origin();

        int height = config.baseHeight() + random.nextInt(3);
        double radius = config.radius();
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);

        var ground = level.getBlockState(origin.below());
        if (!ground.is(BlockTags.DIRT) && !ground.is(BlockTags.BASE_STONE_OVERWORLD)) {
            return false;
        }
        for (int y = 0; y <= height + 2; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }

        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        for (int y = 0; y < height; y++) {
            tree.log(column.above(y), config.logBlock(), Direction.Axis.Y);
            if (y >= 1 && y % 2 == 1 && y < height - 1) {
                column = column.relative(lean);
                tree.log(column.above(y), config.logBlock(), Direction.Axis.Y);
            }
        }
        BlockPos top = column.above(height - 1);
        // a stout side branch reaching the way the wind blows
        BlockPos branchEnd = top.relative(lean, 2).below();
        tree.line(top.below(), branchEnd, config.logBlock());

        // a low, wide crown swept downwind
        BlockPos crown = top.relative(lean, 1).above();
        tree.blob(crown, radius * 1.25, 1.1, radius, 0.9F);
        tree.blob(branchEnd.above(), radius * 0.7, 0.9, radius * 0.7, 0.85F);
        tree.finish();
        return true;
    }
}
