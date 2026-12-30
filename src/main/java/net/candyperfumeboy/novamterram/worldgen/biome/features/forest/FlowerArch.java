package net.candyperfumeboy.novamterram.worldgen.biome.features.forest;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.clearAndSet;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.dryDirt;

/**
 * A flower arch: two stripped birch posts joined by a stepped lintel, covered in leaves and flowering azalea
 * blossom, with wildflowers round its feet.
 */
public class FlowerArch extends Feature<NoneFeatureConfiguration> {
    public FlowerArch(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    private static BlockState leaf(RandomSource random) {
        Block block = random.nextFloat() < 0.55F ? Blocks.OAK_LEAVES : Blocks.FLOWERING_AZALEA_LEAVES;
        return block.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        Direction span = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;   // the direction the arch is wide in
        Direction thick = span.getClockWise();
        int baseY = FeatureUtil.groundY(level, origin.getX(), origin.getZ());

        for (int s = -3; s <= 3; s++) {
            for (int a = -1; a <= 1; a++) {
                BlockPos col = origin.relative(span, s).relative(thick, a);
                int g = FeatureUtil.groundY(level, col.getX(), col.getZ());
                if (Math.abs(g - baseY) > 1 || !dryDirt(level, col.getX(), g, col.getZ())) {
                    return false;
                }
                for (int up = 0; up <= 5; up++) {
                    if (level.getBlockState(new BlockPos(col.getX(), baseY + up, col.getZ())).is(BlockTags.LOGS)) {
                        return false;
                    }
                }
            }
        }

        BlockPos base = new BlockPos(origin.getX(), baseY, origin.getZ());
        BlockState post = Blocks.STRIPPED_BIRCH_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState beam = Blocks.STRIPPED_BIRCH_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, span.getAxis());
        for (int s = -2; s <= 2; s += 4) {
            for (int up = 0; up <= 2; up++) {
                clearAndSet(level, base.relative(span, s).above(up), post);
            }
        }
        for (int s = -2; s <= 2; s++) {
            clearAndSet(level, base.relative(span, s).above(3), beam);
        }
        clearAndSet(level, base.above(4), beam);

        // Leaves and blossom draped over the top and sides
        for (int s = -2; s <= 2; s++) {
            for (int a = -1; a <= 1; a += 2) {
                if (random.nextFloat() < 0.65F) clearAndSet(level, base.relative(span, s).relative(thick, a).above(3), leaf(random));
            }
        }
        for (int s = -1; s <= 1; s += 2) {
            if (random.nextFloat() < 0.9F) clearAndSet(level, base.relative(span, s).above(4), leaf(random));
            for (int a = -1; a <= 1; a += 2) {
                if (random.nextFloat() < 0.4F) clearAndSet(level, base.relative(span, s).relative(thick, a).above(4), leaf(random));
            }
        }
        for (int a = -1; a <= 1; a += 2) {
            if (random.nextFloat() < 0.55F) clearAndSet(level, base.relative(thick, a).above(4), leaf(random));
        }
        if (random.nextFloat() < 0.9F) clearAndSet(level, base.above(5), leaf(random));
        for (int s = -2; s <= 2; s += 4) {
            for (int a = -1; a <= 1; a += 2) {
                if (random.nextFloat() < 0.5F) clearAndSet(level, base.relative(span, s).relative(thick, a).above(2), leaf(random));
            }
        }

        // Wildflowers round the feet
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz > 10 || random.nextFloat() > 0.45F) continue;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                BlockPos pos = new BlockPos(x, FeatureUtil.groundY(level, x, z), z);
                if (level.isEmptyBlock(pos) || level.getBlockState(pos).canBeReplaced()) {
                    level.setBlock(pos, ForestGround.MEADOW_FLOWERS[random.nextInt(ForestGround.MEADOW_FLOWERS.length - 1)].defaultBlockState(), 2);
                }
            }
        }
        return true;
    }
}
