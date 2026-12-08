package net.candyperfumeboy.novamterram.block.custom;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A sap spout. Knock it into the side of a maple log (made from copper and sticks) and sap slowly collects.
 * When it is full (it drips), right-click with a glass bottle to collect the sap; boil that in a furnace for syrup.
 */
public class SpoutBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;   // points away from the log
    public static final IntegerProperty SAP = IntegerProperty.create("sap", 0, 3);

    private static final VoxelShape NORTH = Block.box(6, 4, 8, 10, 11, 16);
    private static final VoxelShape SOUTH = Block.box(6, 4, 0, 10, 11, 8);
    private static final VoxelShape EAST = Block.box(0, 4, 6, 8, 11, 10);
    private static final VoxelShape WEST = Block.box(8, 4, 6, 16, 11, 10);

    public SpoutBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SAP, 0));
    }

    private static boolean isMaple(BlockState state) {
        return state.is(NTBlocks.MAPLE.log.get()) || state.is(NTBlocks.MAPLE.wood.get());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            case WEST -> WEST;
            default -> NORTH;
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        if (face.getAxis().isHorizontal()) {
            BlockState behind = context.getLevel().getBlockState(context.getClickedPos().relative(face.getOpposite()));
            if (isMaple(behind)) {
                return this.defaultBlockState().setValue(FACING, face);
            }
        }
        return null;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return isMaple(level.getBlockState(pos.relative(state.getValue(FACING).getOpposite())));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos currentPos, BlockPos neighborPos) {
        return direction == state.getValue(FACING).getOpposite() && !state.canSurvive(level, currentPos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighborState, level, currentPos, neighborPos);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(SAP) < 3;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int sap = state.getValue(SAP);
        if (sap < 3 && random.nextInt(6) == 0) {
            level.setBlock(pos, state.setValue(SAP, sap + 1), 2);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.GLASS_BOTTLE) && state.getValue(SAP) == 3) {
            if (!level.isClientSide) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(NTItems.MAPLE_SAP.get())));
                level.setBlock(pos, state.setValue(SAP, 0), 3);
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(SAP) == 3 && random.nextInt(8) == 0) {
            Direction facing = state.getValue(FACING);
            level.addParticle(ParticleTypes.DRIPPING_HONEY,
                    pos.getX() + 0.5 + facing.getStepX() * 0.2, pos.getY() + 0.3, pos.getZ() + 0.5 + facing.getStepZ() * 0.2,
                    0.0, 0.0, 0.0);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SAP);
    }
}
