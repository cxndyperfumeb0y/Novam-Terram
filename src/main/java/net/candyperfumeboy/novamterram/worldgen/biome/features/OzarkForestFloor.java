package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Forest-floor decoration for the Ozarks: fallen logs and old tree stumps.
 * Mostly spruce, with hickory, red cedar and oak mixed in. Small, and only placed on natural ground.
 */
public final class OzarkForestFloor {
    private OzarkForestFloor() {}

    /** Autumnal Taiga logs: mostly oak and dark oak (the maples), some spruce and birch. */
    private static Block pickAutumnLog(RandomSource random) {
        float roll = random.nextFloat();
        if (roll < 0.35F) return Blocks.OAK_LOG;
        if (roll < 0.60F) return Blocks.DARK_OAK_LOG;
        if (roll < 0.85F) return Blocks.SPRUCE_LOG;
        return Blocks.BIRCH_LOG;
    }

    private static Block pickLog(RandomSource random, boolean autumn) {
        if (autumn) return pickAutumnLog(random);
        return pickLog(random);
    }

    private static Block pickLog(RandomSource random) {
        float roll = random.nextFloat();
        if (roll < 0.55F) return Blocks.SPRUCE_LOG;
        if (roll < 0.72F) return NTBlocks.HICKORY.log.get();
        if (roll < 0.86F) return NTBlocks.RED_CEDAR.log.get();
        return Blocks.OAK_LOG;
    }

    private static boolean put(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (!level.ensureCanWrite(pos)) return false;
        return FeatureUtil.setGrounded(level, pos, state, 2);
    }

    /** Moss, a mushroom or nothing on top of a log. */
    private static void decorateTop(WorldGenLevel level, RandomSource random, BlockPos top, boolean autumn) {
        if (!level.isEmptyBlock(top)) return;
        float roll = random.nextFloat();
        if (autumn) {
            // fallen leaves and toadstools instead of moss
            if (roll < 0.30F) {
                put(level, top, (random.nextBoolean() ? NTBlocks.ORANGE_AUTUMNAL_LEAF_CARPET : NTBlocks.YELLOW_AUTUMNAL_LEAF_CARPET)
                        .get().defaultBlockState());
            } else if (roll < 0.58F) {
                put(level, top, Blocks.MOSS_CARPET.defaultBlockState());        // old logs go mossy
            } else if (roll < 0.70F) {
                put(level, top, Blocks.BROWN_MUSHROOM.defaultBlockState());
            } else if (roll < 0.75F) {
                put(level, top, Blocks.RED_MUSHROOM.defaultBlockState());
            }
            return;
        }
        if (roll < 0.40F) {
            put(level, top, Blocks.MOSS_CARPET.defaultBlockState());
        } else if (roll < 0.52F) {
            put(level, top, Blocks.BROWN_MUSHROOM.defaultBlockState());
        } else if (roll < 0.58F) {
            put(level, top, Blocks.RED_MUSHROOM.defaultBlockState());
        }
    }

    // =========================================================================================
    /** A tree trunk lying on the ground, 3 to 7 blocks long, following the slope. */
    public static class FallenLog extends Feature<NoneFeatureConfiguration> {
        private final boolean autumn;

        public FallenLog(Codec<NoneFeatureConfiguration> codec) {
            this(codec, false);
        }

        public FallenLog(Codec<NoneFeatureConfiguration> codec, boolean autumn) {
            super(codec);
            this.autumn = autumn;
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();
            Direction dir = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
            Direction.Axis axis = dir.getAxis();
            int length = 3 + random.nextInt(5);
            Block log = pickLog(random, autumn);
            BlockState state = log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);

            // Walk along the line and collect the spots; stop where the ground has a step of 2+ or is not natural.
            BlockPos[] spots = new BlockPos[length];
            int count = 0;
            int lastY = Integer.MIN_VALUE;
            for (int i = 0; i < length; i++) {
                int x = origin.getX() + dir.getStepX() * i;
                int z = origin.getZ() + dir.getStepZ() * i;
                int gy = FeatureUtil.groundY(level, x, z);
                BlockPos ground = new BlockPos(x, gy - 1, z);
                if (!FeatureUtil.isTerrain(level.getBlockState(ground))) break;
                if (!level.getFluidState(ground.above()).isEmpty()) break;
                if (lastY != Integer.MIN_VALUE && Math.abs(gy - lastY) > 1) break;
                BlockPos spot = new BlockPos(x, gy, z);
                if (!level.isEmptyBlock(spot) && !FeatureUtil.canReplace(level.getBlockState(spot))) break;
                spots[count++] = spot;
                lastY = gy;
            }
            if (count < 3) return false;

            for (int i = 0; i < count; i++) {
                put(level, spots[i], state);
                decorateTop(level, random, spots[i].above(), autumn);
            }
            // a broken-off branch stub sticking up from the middle of the log, now and then
            if (random.nextFloat() < 0.3F) {
                BlockPos stub = spots[count / 2].above();
                if (level.isEmptyBlock(stub)) {
                    put(level, stub, log.defaultBlockState());
                }
            }
            return true;
        }
    }

    // =========================================================================================
    /** What is left of a cut-down tree: one or two logs standing, with moss or fungi on top. */
    public static class Stump extends Feature<NoneFeatureConfiguration> {
        private final boolean autumn;

        public Stump(Codec<NoneFeatureConfiguration> codec) {
            this(codec, false);
        }

        public Stump(Codec<NoneFeatureConfiguration> codec, boolean autumn) {
            super(codec);
            this.autumn = autumn;
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();
            int gy = FeatureUtil.groundY(level, origin.getX(), origin.getZ());
            BlockPos ground = new BlockPos(origin.getX(), gy - 1, origin.getZ());
            if (!FeatureUtil.isTerrain(level.getBlockState(ground))) return false;
            if (!level.getFluidState(ground.above()).isEmpty()) return false;

            Block log = pickLog(random, autumn);
            int height = 1 + random.nextInt(2);
            for (int i = 0; i < height; i++) {
                BlockPos pos = ground.above(i + 1);
                if (!level.isEmptyBlock(pos) && !FeatureUtil.canReplace(level.getBlockState(pos))) return i > 0;
                put(level, pos, log.defaultBlockState());
            }
            decorateTop(level, random, ground.above(height + 1), autumn);
            // roots spreading out: a little moss on the ground round the stump
            for (Direction d : Direction.Plane.HORIZONTAL) {
                if (random.nextFloat() < 0.35F) {
                    BlockPos side = ground.above().relative(d);
                    if (level.isEmptyBlock(side) && FeatureUtil.isTerrain(level.getBlockState(side.below()))) {
                        put(level, side, autumn ? NTBlocks.ORANGE_AUTUMNAL_LEAF_CARPET.get().defaultBlockState()
                                : Blocks.MOSS_CARPET.defaultBlockState());
                    }
                }
            }
            return true;
        }
    }
}
