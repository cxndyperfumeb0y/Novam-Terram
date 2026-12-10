package net.candyperfumeboy.novamterram.worldgen.tree;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collection;
import java.util.function.BiConsumer;

/**
 * Trunk bases: a log shows its rings on its two cut ends. On the stepped buttresses, flares and roots at the foot of a
 * big trunk those ends stick out, so the base looks wrong. This swaps such blocks for the matching wood block (bark on
 * all six faces) wherever a cut end would be visible near the ground.
 */
public final class TrunkBase {
    private static final int BASE_HEIGHT = 3;

    private TrunkBase() {}

    /** The wood block that matches a log ("x_log" becomes "x_wood"), or null if the wood has none. */
    public static BlockState woodFor(BlockState log) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(log.getBlock());
        String path = id.getPath();
        if (!path.endsWith("_log") || path.startsWith("stripped_")) return null;
        ResourceLocation woodId = id.withPath(path.substring(0, path.length() - 4) + "_wood");
        Block wood = BuiltInRegistries.BLOCK.getOptional(woodId).orElse(null);
        if (wood == null) return null;
        BlockState state = wood.defaultBlockState();
        return state.hasProperty(RotatedPillarBlock.AXIS)
                ? state.setValue(RotatedPillarBlock.AXIS, log.getValue(RotatedPillarBlock.AXIS)) : state;
    }

    /** Swaps every log in the bottom few blocks of the tree whose cut end is showing for its wood block. */
    public static void bark(LevelReader level, Collection<BlockPos> logs, BiConsumer<BlockPos, BlockState> setter) {
        if (logs.isEmpty()) return;
        int minY = Integer.MAX_VALUE;
        for (BlockPos p : logs) minY = Math.min(minY, p.getY());
        for (BlockPos p : logs) {
            if (p.getY() > minY + BASE_HEIGHT) continue;
            BlockState state = level.getBlockState(p);
            if (!state.is(BlockTags.LOGS) || !state.hasProperty(RotatedPillarBlock.AXIS)) continue;
            Direction.Axis axis = state.getValue(RotatedPillarBlock.AXIS);
            boolean exposed;
            if (axis == Direction.Axis.Y) {
                exposed = !level.getBlockState(p.above()).is(BlockTags.LOGS);
            } else {
                Direction d = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
                exposed = !level.getBlockState(p.relative(d)).is(BlockTags.LOGS)
                        || !level.getBlockState(p.relative(d.getOpposite())).is(BlockTags.LOGS);
            }
            if (!exposed) continue;
            BlockState wood = woodFor(state);
            if (wood != null) setter.accept(p.immutable(), wood);
        }
    }
}
