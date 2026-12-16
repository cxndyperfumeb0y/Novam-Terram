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
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A saguaro: a tall, thick-stemmed cactus with one to three arms that reach out sideways from the trunk and then
 * turn straight up, like a candelabra. Only ever stands on sand.
 */
public class SaguaroCactus extends Feature<NoneFeatureConfiguration> {
    public SaguaroCactus(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!level.getBlockState(origin.below()).is(BlockTags.SAND)) {
            return false;
        }
        int height = 6 + random.nextInt(5);
        for (int y = 0; y <= height; y++) {
            if (!level.isEmptyBlock(origin.above(y))) {
                return false;
            }
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            // keep the trunk clear of neighbouring solid blocks, as cacti require
            if (level.getBlockState(origin.relative(side)).isSolidRender(level, origin.relative(side))) {
                return false;
            }
        }
        for (int y = 0; y < height; y++) {
            level.setBlock(origin.above(y), Blocks.CACTUS.defaultBlockState(), 2);
        }
        int arms = 1 + random.nextInt(3);
        Direction first = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        for (int i = 0; i < arms; i++) {
            Direction side = i == 0 ? first : (i == 1 ? first.getOpposite() : first.getClockWise());
            int armY = 2 + random.nextInt(Math.max(1, height - 5));
            BlockPos start = origin.above(armY);
            BlockPos elbow = start.relative(side, 2);
            boolean clear = level.isEmptyBlock(start.relative(side)) && level.isEmptyBlock(elbow);
            int rise = 2 + random.nextInt(3);
            for (int y = 1; y <= rise && clear; y++) {
                clear = level.isEmptyBlock(elbow.above(y));
            }
            if (!clear) {
                continue;
            }
            level.setBlock(start.relative(side), Blocks.CACTUS.defaultBlockState(), 2);
            for (int y = 0; y <= rise; y++) {
                level.setBlock(elbow.above(y), Blocks.CACTUS.defaultBlockState(), 2);
            }
        }
        return true;
    }
}
