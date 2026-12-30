package net.candyperfumeboy.novamterram.worldgen.biome.features.plant;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** An ancient oak with a fairy ring of mushrooms around it. No oak, no ring. */
public class GreatOakRing extends Feature<NoneFeatureConfiguration> {
    private static final double RADIUS = 6;
    private static final int SPOTS = 30;

    public GreatOakRing(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos centre = context.origin();

        boolean grew = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE)
                .getOrThrow(NTConfiguredFeatures.ANCIENT_OAK)
                .place(level, context.chunkGenerator(), random, centre);
        if (!grew) {
            return false;
        }

        for (int i = 0; i < SPOTS; i++) {
            float angle = Mth.TWO_PI * i / SPOTS;
            int x = centre.getX() + (int) Math.round(Math.cos(angle) * RADIUS);
            int z = centre.getZ() + (int) Math.round(Math.sin(angle) * RADIUS);
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);

            // Skip cliffs, water, rocks, and a few spots so the ring looks natural
            if (Math.abs(pos.getY() - centre.getY()) > 3
                    || !level.isEmptyBlock(pos)
                    || !level.getBlockState(pos.below()).is(BlockTags.DIRT)
                    || random.nextInt(6) == 0) {
                continue;
            }

            Block mushroom = random.nextInt(5) < 3 ? Blocks.RED_MUSHROOM : Blocks.BROWN_MUSHROOM;
            level.setBlock(pos.below(), Blocks.PODZOL.defaultBlockState(), 2);
            level.setBlock(pos, mushroom.defaultBlockState(), 2);
        }

        carpetInside(level, random, centre);
        seat(level, random, centre);
        return true;
    }

    /** Moss, lily of the valley and ferns on the ground inside the ring. */
    private static void carpetInside(WorldGenLevel level, RandomSource random, BlockPos centre) {
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                if (dx * dx + dz * dz > 30 || random.nextFloat() >= 0.35F) {
                    continue;
                }
                int x = centre.getX() + dx;
                int z = centre.getZ() + dz;
                BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                if (Math.abs(pos.getY() - centre.getY()) > 3 || !level.isEmptyBlock(pos)
                        || !level.getBlockState(pos.below()).is(BlockTags.DIRT)) {
                    continue;
                }
                float roll = random.nextFloat();
                if (roll < 0.5F) {
                    if (random.nextFloat() < 0.3F) {
                        level.setBlock(pos.below(), Blocks.MOSS_BLOCK.defaultBlockState(), 2);
                    }
                    FeatureUtil.setGrounded(level, pos, Blocks.MOSS_CARPET.defaultBlockState(), 2);
                } else if (roll < 0.8F) {
                    level.setBlock(pos, Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), 2);
                } else {
                    level.setBlock(pos, Blocks.FERN.defaultBlockState(), 2);
                }
            }
        }
    }

    /** A mossy stone seat on the edge of the ring, facing the tree. */
    private static void seat(WorldGenLevel level, RandomSource random, BlockPos centre) {
        double angle = random.nextDouble() * Mth.TWO_PI;
        int x = centre.getX() + (int) Math.round(Math.cos(angle) * 4);
        int z = centre.getZ() + (int) Math.round(Math.sin(angle) * 4);
        BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        if (Math.abs(pos.getY() - centre.getY()) <= 1 && level.isEmptyBlock(pos)
                && level.getBlockState(pos.below()).is(BlockTags.DIRT)) {
            Direction toTree = Direction.getNearest(centre.getX() - x, 0, centre.getZ() - z);
            level.setBlock(pos, Blocks.MOSSY_STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, toTree), 2);
        }
    }
}
