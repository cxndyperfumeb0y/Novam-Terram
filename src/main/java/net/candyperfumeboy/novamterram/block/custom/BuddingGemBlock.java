package net.candyperfumeboy.novamterram.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

import java.util.function.Supplier;

/**
 * Works like budding amethyst: now and then a crystal grows on one of its sides, and grows from a small bud to a
 * medium bud, a large bud and a full cluster. Each gem has its own set of buds, so they are given to it here.
 */
public class BuddingGemBlock extends Block {
    private static final Direction[] DIRECTIONS = Direction.values();

    private final Supplier<Block> small;
    private final Supplier<Block> medium;
    private final Supplier<Block> large;
    private final Supplier<Block> cluster;

    public BuddingGemBlock(Properties properties, Supplier<Block> small, Supplier<Block> medium,
                           Supplier<Block> large, Supplier<Block> cluster) {
        super(properties);
        this.small = small;
        this.medium = medium;
        this.large = large;
        this.cluster = cluster;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(5) != 0) {
            return;
        }
        Direction direction = DIRECTIONS[random.nextInt(DIRECTIONS.length)];
        BlockPos target = pos.relative(direction);
        BlockState current = level.getBlockState(target);
        Block next = null;
        if (canClusterGrowAt(current)) {
            next = small.get();
        } else if (current.is(small.get()) && current.getValue(AmethystClusterBlock.FACING) == direction) {
            next = medium.get();
        } else if (current.is(medium.get()) && current.getValue(AmethystClusterBlock.FACING) == direction) {
            next = large.get();
        } else if (current.is(large.get()) && current.getValue(AmethystClusterBlock.FACING) == direction) {
            next = cluster.get();
        }
        if (next != null) {
            BlockState grown = next.defaultBlockState()
                    .setValue(AmethystClusterBlock.FACING, direction)
                    .setValue(AmethystClusterBlock.WATERLOGGED, current.getFluidState().getType() == Fluids.WATER);
            level.setBlockAndUpdate(target, grown);
        }
    }

    private static boolean canClusterGrowAt(BlockState state) {
        return state.isAir() || (state.is(Blocks.WATER) && state.getFluidState().getAmount() == 8);
    }
}
