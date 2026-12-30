package net.candyperfumeboy.novamterram.worldgen.biome.features.shape;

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

/**
 * The half-buried skeleton of something enormous: a long spine, arching ribs and a skull,
 * sinking into the sand. Built from bone blocks.
 */
public class GiantBones extends Feature<NoneFeatureConfiguration> {
    public GiantBones(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        int groundY = FeatureUtil.groundY(level, origin.getX(), origin.getZ());
        BlockPos centre = new BlockPos(origin.getX(), groundY, origin.getZ());
        if (!level.getBlockState(centre.below()).is(BlockTags.SAND) || !level.getFluidState(centre).isEmpty()) {
            return false;
        }

        Direction along = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
        Direction across = along.getClockWise();
        int length = 10 + random.nextInt(5);
        int half = length / 2;

        // Look first: the spine's whole run must sit on fairly level sand
        for (int i = -half; i <= half; i++) {
            BlockPos p = centre.relative(along, i);
            int g = FeatureUtil.groundY(level, p.getX(), p.getZ());
            if (Math.abs(g - groundY) > 1 || !level.getBlockState(new BlockPos(p.getX(), g - 1, p.getZ())).is(BlockTags.SAND)) {
                return false;
            }
        }

        // The spine runs just under the surface so only its top shows
        for (int i = -half; i <= half; i++) {
            if (random.nextFloat() < 0.9F) {
                bone(level, centre.relative(along, i).below(), along.getAxis());
                if (i % 3 == 0) {
                    bone(level, centre.relative(along, i), along.getAxis());   // vertebrae poking out
                }
            }
        }

        // Ribs: arches over the spine, taller towards the middle, some snapped off
        for (int i = -half + 2; i <= half - 3; i += 2) {
            int arch = 3 - Math.min(2, Math.abs(i) / 3);   // rib height
            for (int side = -1; side <= 1; side += 2) {
                if (random.nextFloat() < 0.2F) {
                    continue;
                }
                BlockPos base = centre.relative(along, i).relative(across, side);
                bone(level, base.below(), Direction.Axis.Y);
                bone(level, base, Direction.Axis.Y);
                int snap = random.nextFloat() < 0.25F ? 1 : 0;
                if (arch - snap >= 2) {
                    bone(level, base.above().relative(across, side), Direction.Axis.Y);
                }
                if (arch - snap >= 3) {
                    bone(level, base.above(2).relative(across, side), Direction.Axis.Y);
                    bone(level, base.above(3), across.getAxis());
                }
            }
        }

        // Skull at one end: a blocky head with two dark eye sockets and a jaw
        Direction facing = random.nextBoolean() ? along : along.getOpposite();
        BlockPos skull = centre.relative(facing, half + 2);
        BlockPos jaw = skull.below();
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                BlockPos col = skull.relative(across, a).relative(facing, b);
                if (b >= 0) {
                    bone(level, col, Direction.Axis.Y);
                }
                if (b == 1 || (a != 0 && b == 0)) {
                    bone(level, col.above(), Direction.Axis.Y);
                }
                if (b == -1 && a == 0) {
                    bone(level, col.above(), Direction.Axis.Y);
                }
            }
        }
        // Eye sockets: carve two holes on the face looking along the spine
        for (int a = -1; a <= 1; a += 2) {
            BlockPos eye = skull.relative(across, a).relative(facing, 1).above();
            if (level.getBlockState(eye).is(Blocks.BONE_BLOCK)) {
                level.setBlock(eye, Blocks.AIR.defaultBlockState(), 2);
            }
        }
        // Teeth/jaw line
        for (int a = -1; a <= 1; a++) {
            bone(level, jaw.relative(across, a).relative(facing, 1), facing.getAxis());
        }
        return true;
    }

    private static void bone(WorldGenLevel level, BlockPos pos, Direction.Axis axis) {
        BlockState existing = level.getBlockState(pos);
        if (existing.isAir() || existing.is(BlockTags.SAND) || existing.is(BlockTags.REPLACEABLE_BY_TREES) || existing.canBeReplaced()) {
            level.setBlock(pos, Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis), 2);
        }
    }
}
