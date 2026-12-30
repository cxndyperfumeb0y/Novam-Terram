package net.candyperfumeboy.novamterram.worldgen.biome.features.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import javax.annotation.Nullable;

/** Small helpers shared by the custom features, so each one stays short and places blocks safely. */
public final class FeatureUtil {
    private FeatureUtil() {}

    /** Air, water, grass, flowers and other things a structure may simply overwrite. */
    public static boolean canReplace(BlockState state) {
        return state.isAir() || state.canBeReplaced();
    }

    /** Natural ground: soil, sand, gravel and plain rock. Not trees, buildings or plants. */
    public static boolean isTerrain(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(BlockTags.TERRACOTTA) || state.is(Blocks.GRAVEL) || state.is(Blocks.CALCITE) || state.is(net.candyperfumeboy.novamterram.block.NTBlocks.MARBLE.rock.get())
                || state.is(Blocks.SANDSTONE) || state.is(Blocks.RED_SANDSTONE);
    }

    /** True for carpets (moss and the leaf carpets), which must lie on a solid top face to look right. */
    public static boolean isCarpet(BlockState state) {
        return state.is(Blocks.MOSS_CARPET) || state.getBlock() instanceof net.minecraft.world.level.block.CarpetBlock;
    }

    /** A free spot with a solid, full top face underneath: not floating, and not on top of another carpet or a plant. */
    public static boolean grounded(WorldGenLevel level, BlockPos pos) {
        if (!canReplace(level.getBlockState(pos))) return false;
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    /** Like setBlock, but a carpet is only placed where it is properly grounded. */
    public static boolean setGrounded(WorldGenLevel level, BlockPos pos, BlockState state, int flags) {
        if (isCarpet(state) && !grounded(level, pos)) return false;
        level.setBlock(pos, state, flags);
        return true;
    }

    /** Overwrites only what is safe to overwrite (air, water, plants). */
    public static boolean setIfReplaceable(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (canReplace(level.getBlockState(pos))) {
            level.setBlock(pos, state, 2);
            return true;
        }
        return false;
    }

    /**
     * The empty block just above the real ground, looking through any tree standing there.
     * Heightmaps of neighbouring chunks can be stale while features run, so this also climbs out of solid
     * ground when the map reads too low, and walks down through air when it reads too high.
     */
    /** A random whole number from min to max, both included (min when the range is empty). */
    public static int between(RandomSource random, int min, int max) {
        return max <= min ? min : min + random.nextInt(max - min + 1);
    }

    public static double sq(double value) {
        return value * value;
    }

    public static int groundY(WorldGenLevel level, int x, int z) {
        int minY = level.getMinBuildHeight() + 1;
        int maxY = level.getMaxBuildHeight() - 2;
        int h = Math.max(minY, Math.min(maxY, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z)));
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, h, z);
        for (int i = 0; i < 24 && p.getY() < maxY; i++) {
            BlockState here = level.getBlockState(p);
            if (canReplace(here) || here.is(BlockTags.LOGS) || here.is(BlockTags.LEAVES)) break;
            p.move(Direction.UP);
        }
        for (int i = 0; i < 80 && p.getY() > minY; i++) {
            BlockState below = level.getBlockState(p.below());
            boolean open = canReplace(below) && below.getFluidState().isEmpty();
            if (open || below.is(BlockTags.LOGS) || below.is(BlockTags.LEAVES)) {
                p.move(Direction.DOWN);
            } else {
                break;
            }
        }
        return p.getY();
    }

    /**
     * Makes sure water placed by a feature can never run off: every open side of every water block gets a wall
     * of {@code rim} up to the water level (and down to the ground), and any hole under the water is plugged.
     * Call it after the water is placed, with every water position the feature made.
     */
    public static void sealWater(WorldGenLevel level, java.util.Collection<BlockPos> water, BlockState rim) {
        java.util.Set<BlockPos> wet = new java.util.HashSet<>(water);
        for (BlockPos w : wet) {
            BlockPos under = w.below();
            if (!wet.contains(under) && canReplace(level.getBlockState(under)) && level.getBlockState(under).getFluidState().isEmpty()) {
                level.setBlock(under, rim, 2);
            }
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos n = w.relative(d);
                if (wet.contains(n)) continue;
                BlockState s = level.getBlockState(n);
                if (!canReplace(s) || !s.getFluidState().isEmpty()) continue;   // already solid (or other water): nothing to do
                BlockPos above = n.above();
                BlockState up = level.getBlockState(above);
                if (!up.isAir() && canReplace(up) && up.getFluidState().isEmpty()) {
                    level.setBlock(above, Blocks.AIR.defaultBlockState(), 2);   // no plant left hanging on the wall
                }
                level.setBlock(n, rim, 2);
                for (int k = 1; k <= 10; k++) {
                    BlockPos b = n.below(k);
                    BlockState bs = level.getBlockState(b);
                    if (!canReplace(bs)) break;
                    level.setBlock(b, rim, 2);
                }
            }
        }
    }

    /**
     * Walks down from {@code start} through air, water and plants to the first real block.
     * Returns that ground block, or null if it is not natural ground (a tree, say) or too far down.
     */
    @Nullable
    public static BlockPos groundBelow(WorldGenLevel level, BlockPos start) {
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
