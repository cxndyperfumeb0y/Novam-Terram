package net.candyperfumeboy.novamterram.worldgen.biome.features.forest;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.clearAndSet;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.dryDirt;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.logFor;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.podzolFor;

/** A tree stump one or two blocks high, with moss and mushrooms on top and roots and podzol around its foot. */
public class Stump extends Feature<NoneFeatureConfiguration> {
    public Stump(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        int r = random.nextInt(3) == 0 ? 2 : 1;
        int limit = r * r + (r == 2 ? 1 : 0);
        int baseY = FeatureUtil.groundY(level, origin.getX(), origin.getZ());

        for (int dx = -r - 1; dx <= r + 1; dx++) {
            for (int dz = -r - 1; dz <= r + 1; dz++) {
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int g = FeatureUtil.groundY(level, x, z);
                int d2 = dx * dx + dz * dz;
                if (d2 <= limit && (Math.abs(g - baseY) > 1 || !dryDirt(level, x, g, z)
                        || level.getBlockState(new BlockPos(x, baseY, z)).is(BlockTags.LOGS))) {
                    return false;
                }
            }
        }

        BlockState log = logFor(level, origin).defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        for (int dx = -r - 1; dx <= r + 1; dx++) {
            for (int dz = -r - 1; dz <= r + 1; dz++) {
                int d2 = dx * dx + dz * dz;
                BlockPos base = new BlockPos(origin.getX() + dx, baseY, origin.getZ() + dz);
                if (d2 <= limit) {
                    int height = d2 <= 1 && random.nextBoolean() ? 2 : 1;
                    for (int up = 0; up < height; up++) {
                        clearAndSet(level, base.above(up), log);
                    }
                    BlockPos top = base.above(height);
                    float roll = random.nextFloat();
                    if (roll < 0.4F && level.isEmptyBlock(top)) {
                        FeatureUtil.setGrounded(level, top, Blocks.MOSS_CARPET.defaultBlockState(), 2);
                    } else if (roll < 0.55F && level.isEmptyBlock(top)) {
                        level.setBlock(top, (random.nextBoolean() ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM).defaultBlockState(), 2);
                    }
                } else if (random.nextFloat() < 0.65F && level.getBlockState(base.below()).is(BlockTags.DIRT)) {
                    // roots and podzol at its foot
                    float roll = random.nextFloat();
                    level.setBlock(base.below(), (roll < 0.4F ? podzolFor(level, base) : roll < 0.7F ? Blocks.ROOTED_DIRT : Blocks.COARSE_DIRT).defaultBlockState(), 2);
                }
            }
        }
        return true;
    }
}
