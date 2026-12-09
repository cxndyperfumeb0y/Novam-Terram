package net.candyperfumeboy.novamterram.worldgen.biome.features;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import javax.annotation.Nullable;

/** Small helpers shared by the custom features, so each one stays short and places blocks safely. */
final class FeatureUtil {
    private FeatureUtil() {}

    /** Air, water, grass, flowers and other things a structure may simply overwrite. */
    static boolean canReplace(BlockState state) {
        return state.isAir() || state.canBeReplaced();
    }

    /** Natural ground: soil, sand, gravel and plain rock. Not trees, buildings or plants. */
    static boolean isTerrain(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(BlockTags.TERRACOTTA) || state.is(Blocks.GRAVEL) || state.is(Blocks.CALCITE) || state.is(net.candyperfumeboy.novamterram.block.NTBlocks.MARBLE.rock.get())
                || state.is(Blocks.SANDSTONE) || state.is(Blocks.RED_SANDSTONE);
    }

    /** True for carpets (moss and the leaf carpets), which must lie on a solid top face to look right. */
    static boolean isCarpet(BlockState state) {
        return state.is(Blocks.MOSS_CARPET) || state.getBlock() instanceof net.minecraft.world.level.block.CarpetBlock;
    }

    /** A free spot with a solid, full top face underneath: not floating, and not on top of another carpet or a plant. */
    static boolean grounded(WorldGenLevel level, BlockPos pos) {
        if (!canReplace(level.getBlockState(pos))) return false;
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    /** Like setBlock, but a carpet is only placed where it is properly grounded. */
    static boolean setGrounded(WorldGenLevel level, BlockPos pos, BlockState state, int flags) {
        if (isCarpet(state) && !grounded(level, pos)) return false;
        level.setBlock(pos, state, flags);
        return true;
    }

    /** Overwrites only what is safe to overwrite (air, water, plants). */
    static boolean setIfReplaceable(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (canReplace(level.getBlockState(pos))) {
            level.setBlock(pos, state, 2);
            return true;
        }
        return false;
    }

    /** The empty block just above the real ground, looking through any tree standing there. */
    static int groundY(WorldGenLevel level, int x, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        while (p.getY() > level.getMinBuildHeight()) {
            BlockState below = level.getBlockState(p.below());
            if (!below.is(BlockTags.LOGS) && !below.is(BlockTags.LEAVES)) {
                break;
            }
            p.move(Direction.DOWN);
        }
        return p.getY();
    }

    /**
     * Walks down from {@code start} through air, water and plants to the first real block.
     * Returns that ground block, or null if it is not natural ground (a tree, say) or too far down.
     */
    @Nullable
    static BlockPos groundBelow(WorldGenLevel level, BlockPos start) {
        BlockPos.MutableBlockPos p = start.mutable();
        for (int i = 0; i < 48 && p.getY() > level.getMinBuildHeight() + 2; i++) {
            BlockState state = level.getBlockState(p);
            if (!canReplace(state)) {
                return isTerrain(state) ? p.immutable() : null;
            }
            p.move(Direction.DOWN);
        }
        return null;
    }
}
