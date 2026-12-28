package net.candyperfumeboy.novamterram.block.custom;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Spanish moss: grey-green strands that hang from the branches of the bayou and swamp trees, or from any ceiling
 * (a vine that hangs straight down). It can be climbed like a vine, grows slowly longer, and breaks if what it hangs from goes.
 * TIP is true for the lowest block of a strand (it draws the shorter, frayed texture).
 */
public class SpanishMossBlock extends Block {
    public static final BooleanProperty TIP = BooleanProperty.create("tip");
    private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D);
    /** A strand never grows longer than this by itself. */
    private static final int MAX_LENGTH = 9;

    public SpanishMossBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(TIP, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TIP);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** What a strand may hang from: another strand, leaves, logs (branches), or the underside of any solid block. */
    public static boolean hangsFrom(BlockGetter level, BlockPos pos) {
        BlockPos abovePos = pos.above();
        BlockState above = level.getBlockState(abovePos);
        return above.is(NTBlocks.SPANISH_MOSS.get()) || above.is(BlockTags.LEAVES) || above.is(BlockTags.LOGS)
                || above.isFaceSturdy(level, abovePos, Direction.DOWN);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return hangsFrom(level, pos);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState below = context.getLevel().getBlockState(context.getClickedPos().below());
        return this.defaultBlockState().setValue(TIP, !below.is(this));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.UP && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (direction == Direction.DOWN) {
            return state.setValue(TIP, !neighborState.is(this));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    // The lowest block of a strand slowly lets out another one
    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(TIP);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(10) != 0 || !level.isEmptyBlock(pos.below())) {
            return;
        }
        int length = 1;
        BlockPos up = pos.above();
        while (length < MAX_LENGTH && level.getBlockState(up).is(this)) {
            length++;
            up = up.above();
        }
        if (length >= MAX_LENGTH) {
            return;
        }
        level.setBlock(pos, state.setValue(TIP, false), 2);
        level.setBlock(pos.below(), this.defaultBlockState().setValue(TIP, true), 2);
    }
}
