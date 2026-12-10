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
 * A rhododendron "slick": a dense, glossy mound of pink-blossomed shrub on short, twisted stems,
 * with a few smaller mounds crowding round it, the way the thickets grow on Appalachian slopes.
 */
public class RhododendronThicket extends Feature<HandTreeConfiguration> {
    public RhododendronThicket(Codec<HandTreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();
        BlockPos origin = context.origin();

        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        var ground = level.getBlockState(origin.below());
        if (!ground.is(BlockTags.DIRT)) {
            return false;
        }
        int stem = Math.max(1, config.baseHeight()) + random.nextInt(2);
        for (int y = 0; y <= stem + 1; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }

        double radius = config.radius();
        for (int y = 0; y < stem; y++) {
            tree.log(origin.above(y), config.logBlock(), Direction.Axis.Y);
        }
        tree.blob(origin.above(stem), radius, radius * 0.6, radius, 0.96F);

        // a few lesser mounds round the main one, each on its own stub, but only where the ground is also soil
        int extra = 2 + random.nextInt(3);
        for (int i = 0; i < extra; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double reach = radius * (0.9 + random.nextDouble() * 0.8);
            BlockPos at = origin.offset((int) Math.round(Math.cos(angle) * reach), 0, (int) Math.round(Math.sin(angle) * reach));
            if (!level.getBlockState(at.below()).is(BlockTags.DIRT) || !tree.canHold(at) || !tree.canHold(at.above())) {
                continue;
            }
            tree.log(at, config.logBlock(), Direction.Axis.Y);
            tree.blob(at.above(), radius * 0.6, radius * 0.45, radius * 0.6, 0.94F);
        }
        tree.finish();
        return true;
    }
}
