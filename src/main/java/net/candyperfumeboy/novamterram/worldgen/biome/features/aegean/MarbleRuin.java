package net.candyperfumeboy.novamterram.worldgen.biome.features.aegean;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * The remains of a small marble colonnade: a row of three to six columns on bricked plinths, some still standing under their
 * capitals (and joined by a beam where two neighbours stand), some broken off at the knee with their drums lying beside them.
 * Weathered by position (plain, cracked and mossy bricks). Only on level, dry ground; never in water.
 */
public class MarbleRuin extends Feature<NoneFeatureConfiguration> {
    public MarbleRuin(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        Direction along = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
        Direction across = along.getClockWise();
        int count = 3 + random.nextInt(4);
        int gap = 3;

        int[] ground = new int[count];
        int baseY = FeatureUtil.groundY(level, origin.getX(), origin.getZ());
        for (int i = 0; i < count; i++) {
            BlockPos at = origin.relative(along, i * gap);
            ground[i] = FeatureUtil.groundY(level, at.getX(), at.getZ());
            BlockPos floor = new BlockPos(at.getX(), ground[i] - 1, at.getZ());
            boolean dry = level.getFluidState(floor.above()).isEmpty() && level.getFluidState(floor).isEmpty();
            if (Math.abs(ground[i] - baseY) > 1 || !dry || !FeatureUtil.isTerrain(level.getBlockState(floor))) {
                return false;   // not level, wet, or not natural ground
            }
        }

        boolean[] standing = new boolean[count];
        int[] height = new int[count];
        boolean anyStanding = false;
        for (int i = 0; i < count; i++) {
            standing[i] = random.nextFloat() < 0.5F;
            height[i] = standing[i] ? 4 + random.nextInt(3) : 1 + random.nextInt(3);
            anyStanding |= standing[i];
        }
        if (!anyStanding) {
            standing[random.nextInt(count)] = true;
        }

        BlockState pillar = NTBlocks.MARBLE.pillar.get().defaultBlockState();
        for (int i = 0; i < count; i++) {
            BlockPos at = origin.relative(along, i * gap);
            int y = ground[i];
            // the plinth: a 3x3 of bricks, one block into the ground
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos p = new BlockPos(at.getX() + dx, y - 1, at.getZ() + dz);
                    if (FeatureUtil.isTerrain(level.getBlockState(p)) && random.nextFloat() < 0.9F) {
                        level.setBlock(p, brick(random), 2);
                        BlockPos above = p.above();
                        if (level.getBlockState(above).isAir() || level.getBlockState(above).canBeReplaced()) {
                            level.setBlock(above, air(), 2);
                        }
                    }
                }
            }
            // the shaft
            int top = height[i];
            for (int h = 0; h < top; h++) {
                level.setBlock(new BlockPos(at.getX(), y + h, at.getZ()), pillar, 2);
            }
            if (standing[i]) {
                level.setBlock(new BlockPos(at.getX(), y + top, at.getZ()), NTBlocks.MARBLE.chiseled.get().defaultBlockState(), 2);
            } else {
                // broken off: the drums lie beside it, and a few bricks of rubble
                BlockPos drum = at.relative(random.nextBoolean() ? across : across.getOpposite(), 2).atY(y);
                int length = 1 + random.nextInt(2);
                for (int k = 0; k < length; k++) {
                    BlockPos d = drum.relative(along, k);
                    if (FeatureUtil.canReplace(level.getBlockState(d)) && FeatureUtil.isTerrain(level.getBlockState(d.below()))) {
                        level.setBlock(d, pillar.setValue(RotatedPillarBlock.AXIS, along.getAxis()), 2);
                    }
                }
                BlockPos rubble = at.relative(along, random.nextBoolean() ? 1 : -1).atY(y);
                if (FeatureUtil.canReplace(level.getBlockState(rubble)) && FeatureUtil.isTerrain(level.getBlockState(rubble.below()))) {
                    level.setBlock(rubble, NTBlocks.MARBLE.crackedBricks.get().defaultBlockState(), 2);
                }
            }
        }
        // a beam over two standing neighbours
        for (int i = 0; i + 1 < count; i++) {
            if (standing[i] && standing[i + 1] && height[i] == height[i + 1]) {
                BlockPos a = origin.relative(along, i * gap).atY(ground[i] + height[i] + 1);
                for (int k = 0; k <= gap; k++) {
                    BlockPos p = a.relative(along, k);
                    if (FeatureUtil.canReplace(level.getBlockState(p))) {
                        level.setBlock(p, NTBlocks.MARBLE.polished.get().defaultBlockState(), 2);
                    }
                }
            }
        }
        return true;
    }

    private static BlockState brick(RandomSource random) {
        float roll = random.nextFloat();
        if (roll < 0.15F) {
            return NTBlocks.MARBLE.mossyBricks.get().defaultBlockState();
        }
        if (roll < 0.40F) {
            return NTBlocks.MARBLE.crackedBricks.get().defaultBlockState();
        }
        return NTBlocks.MARBLE.bricks.get().defaultBlockState();
    }

    private static BlockState air() {
        return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
    }
}
