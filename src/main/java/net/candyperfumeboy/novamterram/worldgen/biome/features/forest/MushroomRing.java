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
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.clearAndSet;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.dryDirt;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.logFor;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.podzolFor;

/**
 * A fairy ring: a circle of red and brown toadstools round a patch of podzol, with a little mossy stump in the
 * middle. A circle only goes where the ground is mostly flat, dry soil.
 */
public class MushroomRing extends Feature<NoneFeatureConfiguration> {
    public MushroomRing(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int r = 3 + random.nextInt(2);
        int baseY = FeatureUtil.groundY(level, origin.getX(), origin.getZ());

        int good = 0;
        int total = 0;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (dx * dx + dz * dz > r * r) continue;
                total++;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int g = FeatureUtil.groundY(level, x, z);
                if (Math.abs(g - baseY) <= 1 && dryDirt(level, x, g, z)) good++;
            }
        }
        if (good < total * 0.8) {
            return false;
        }

        // Podzol floor
        for (int dx = -r + 1; dx <= r - 1; dx++) {
            for (int dz = -r + 1; dz <= r - 1; dz++) {
                if (dx * dx + dz * dz > (r - 1) * (r - 1) || random.nextFloat() > 0.6F) continue;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                BlockPos ground = new BlockPos(x, FeatureUtil.groundY(level, x, z) - 1, z);
                if (level.getBlockState(ground).is(BlockTags.DIRT)) {
                    level.setBlock(ground, podzolFor(level, ground).defaultBlockState(), 2);
                }
            }
        }
        // The ring itself
        int points = r * 8;
        for (int k = 0; k < points; k++) {
            if (random.nextFloat() < 0.12F) continue;
            double angle = k * Math.PI * 2 / points;
            int x = origin.getX() + (int) Math.round(Math.cos(angle) * r);
            int z = origin.getZ() + (int) Math.round(Math.sin(angle) * r);
            BlockPos pos = new BlockPos(x, FeatureUtil.groundY(level, x, z), z);
            if (level.isEmptyBlock(pos) || level.getBlockState(pos).canBeReplaced()) {
                level.setBlock(pos, (random.nextFloat() < 0.65F ? Blocks.RED_MUSHROOM : Blocks.BROWN_MUSHROOM).defaultBlockState(), 2);
            }
        }
        // A mossy stump in the middle
        BlockPos centre = new BlockPos(origin.getX(), baseY, origin.getZ());
        clearAndSet(level, centre, logFor(level, centre).defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
        if (level.isEmptyBlock(centre.above())) {
            FeatureUtil.setGrounded(level, centre.above(), random.nextBoolean() ? Blocks.MOSS_CARPET.defaultBlockState() : Blocks.BROWN_MUSHROOM.defaultBlockState(), 2);
        }
        return true;
    }
}
