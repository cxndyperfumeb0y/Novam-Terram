package net.candyperfumeboy.novamterram.worldgen.biome.features.aegean;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A few marble columns on the sea floor, broken off at different heights and standing on a scatter of old bricks: a colonnade the
 * sea took. The origin is the water block just above the sea floor (the ocean-floor heightmap), in water at least four deep.
 */
public class SunkenRuin extends Feature<NoneFeatureConfiguration> {
    public SunkenRuin(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!level.getBlockState(origin).is(Blocks.WATER) || !level.getBlockState(origin.above(3)).is(Blocks.WATER)) {
            return false;
        }
        Direction along = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
        int count = 2 + random.nextInt(3);
        BlockState pillar = NTBlocks.MARBLE.pillar.get().defaultBlockState();
        boolean placed = false;
        for (int i = 0; i < count; i++) {
            BlockPos column = origin.relative(along, i * 3);
            BlockPos.MutableBlockPos floor = column.mutable();
            // follow the sea floor along the row: down through water, up out of sand
            for (int k = 0; k < 6 && !level.getBlockState(floor.below()).canOcclude(); k++) floor.move(Direction.DOWN);
            for (int k = 0; k < 4 && level.getBlockState(floor).canOcclude(); k++) floor.move(Direction.UP);
            if (!level.getBlockState(floor).is(Blocks.WATER) || !(level.getBlockState(floor.below()).is(BlockTags.SAND)
                    || level.getBlockState(floor.below()).is(Blocks.GRAVEL) || level.getBlockState(floor.below()).is(BlockTags.BASE_STONE_OVERWORLD))) {
                continue;
            }
            int height = 1 + random.nextInt(4);
            for (int h = 0; h < height; h++) {
                BlockPos p = floor.above(h);
                if (level.getBlockState(p).is(Blocks.WATER)) level.setBlock(p, pillar, 2);
            }
            // a few bricks round the foot
            for (int k = 0; k < 3; k++) {
                BlockPos brick = floor.offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
                if (level.getBlockState(brick).is(Blocks.WATER) && level.getBlockState(brick.below()).canOcclude()) {
                    level.setBlock(brick, random.nextBoolean() ? NTBlocks.MARBLE.crackedBricks.get().defaultBlockState()
                            : NTBlocks.MARBLE.mossyBricks.get().defaultBlockState(), 2);
                }
            }
            placed = true;
        }
        return placed;
    }
}
