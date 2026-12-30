package net.candyperfumeboy.novamterram.worldgen.biome.features.blackwood;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Details of the Blackwood Forest. (Its trees are BlackwoodTree; its lakes are SealedPool with big radii; its fallen
 * logs are SilverbirchTaigaFeatures.FallenLog with a red spruce log.)
 */
public final class BlackwoodForestFeatures {
    private BlackwoodForestFeatures() {}

    /**
     * Cattails along a lake shore: tall reeds on the bank blocks right beside the water, in a loose stand.
     * Tries a couple of dozen spots round the origin and only plants where open water touches the bank.
     */
    public static class ShoreReeds extends Feature<NoneFeatureConfiguration> {
        public ShoreReeds(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();
            BlockState reed = NTBlocks.CATTAIL.get().defaultBlockState();
            int planted = 0;

            for (int i = 0; i < 28; i++) {
                int x = origin.getX() + random.nextInt(11) - 5;
                int z = origin.getZ() + random.nextInt(11) - 5;
                BlockPos pos = new BlockPos(x, FeatureUtil.groundY(level, x, z), z);
                BlockPos bank = pos.below();
                BlockState ground = level.getBlockState(bank);
                if (!(ground.is(BlockTags.DIRT) || ground.is(BlockTags.SAND) || ground.is(Blocks.GRAVEL) || ground.is(Blocks.CLAY) || ground.is(Blocks.MUD))) {
                    continue;
                }
                if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()) {
                    continue;
                }
                boolean wet = false;
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    if (level.getBlockState(bank.relative(d)).is(Blocks.WATER)) {
                        wet = true;
                        break;
                    }
                }
                if (!wet) {
                    continue;
                }
                DoublePlantBlock.placeAt(level, reed, pos, 2);
                planted++;
            }
            return planted > 0;
        }
    }

    /** Moss on the banks of the lakes: moss blocks on the ground within a few blocks of the water, often with a carpet over them. */
    public static class ShoreMoss extends Feature<NoneFeatureConfiguration> {
        public ShoreMoss(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();
            int placed = 0;
            for (int i = 0; i < 30; i++) {
                int x = origin.getX() + random.nextInt(13) - 6;
                int z = origin.getZ() + random.nextInt(13) - 6;
                BlockPos pos = new BlockPos(x, FeatureUtil.groundY(level, x, z), z);
                BlockPos bank = pos.below();
                BlockState ground = level.getBlockState(bank);
                if (!(ground.is(BlockTags.DIRT) || ground.is(Blocks.GRAVEL) || ground.is(Blocks.MUD))) {
                    continue;
                }
                if (!level.getBlockState(pos).isAir()) {
                    continue;
                }
                boolean nearWater = false;
                for (int dx = -3; dx <= 3 && !nearWater; dx++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        if (level.getBlockState(bank.offset(dx, 0, dz)).is(Blocks.WATER)) {
                            nearWater = true;
                            break;
                        }
                    }
                }
                if (!nearWater) {
                    continue;
                }
                level.setBlock(bank, Blocks.MOSS_BLOCK.defaultBlockState(), 2);
                if (random.nextFloat() < 0.6F) {
                    level.setBlock(pos, Blocks.MOSS_CARPET.defaultBlockState(), 2);
                }
                placed++;
            }
            return placed > 0;
        }
    }

    /**
     * A hollow stump: the broken ring of an old red spruce's trunk, 3x3 with an open middle that holds a patch of
     * podzol with a mushroom or a fern growing in it. Only on flat, open ground.
     */
    public static class HollowStump extends Feature<NoneFeatureConfiguration> {
        public HollowStump(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockState above = level.getBlockState(origin.offset(dx, 0, dz));
                    if (!level.getBlockState(origin.offset(dx, -1, dz)).is(BlockTags.DIRT) || !(above.isAir() || above.canBeReplaced())) {
                        return false;
                    }
                }
            }
            BlockState log = NTBlocks.RED_SPRUCE.log.get().defaultBlockState();
            int ring = 0;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    if (random.nextFloat() < 0.12F) {
                        continue;   // a gap, where the wall has rotted away
                    }
                    boolean corner = dx != 0 && dz != 0;
                    int height = (corner ? 1 : 2) + random.nextInt(2);
                    for (int y = 0; y < height; y++) {
                        level.setBlock(origin.offset(dx, y, dz), log, 2);
                    }
                    ring++;
                }
            }
            if (ring < 5) {
                return true;
            }
            level.setBlock(origin.below(), Blocks.PODZOL.defaultBlockState(), 2);
            BlockState growth = switch (random.nextInt(5)) {
                case 0 -> NTBlocks.PORCINI.get().defaultBlockState();
                case 1 -> Blocks.RED_MUSHROOM.defaultBlockState();
                case 2 -> Blocks.BROWN_MUSHROOM.defaultBlockState();
                case 3 -> Blocks.FERN.defaultBlockState();
                default -> Blocks.AIR.defaultBlockState();
            };
            if (!growth.isAir()) {
                level.setBlock(origin, growth, 2);
            }
            return true;
        }
    }
}
