package net.candyperfumeboy.novamterram.block.custom;

import com.mojang.serialization.MapCodec;
import net.candyperfumeboy.novamterram.brewing.KettleBlockEntity;
import net.candyperfumeboy.novamterram.brewing.KettleRecipe;
import net.candyperfumeboy.novamterram.brewing.NTBrewing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * The copper tea kettle. Place it on a lit heat source (a campfire, soul campfire, furnace, smoker, blast furnace or the mod's
 * fireplace; the tag novamterram:kettle_heat) or anywhere else sturdy and it simply waits. On a campfire it stands on a little
 * iron frame (property TRIPOD) so it sits right on the fire.
 * <ul>
 *   <li>Water bucket: fills it (4 cups). Water bottle: adds one cup.</li>
 *   <li>Right-click with a herb, flower, berry or other kettle ingredient: puts ONE in (up to four kinds, 16 of each).</li>
 *   <li>Empty hand: shows what it holds and what it is doing. Sneak + empty hand: takes the last ingredient back out.</li>
 *   <li>Glass bottle: pours one cup of finished tea.</li>
 * </ul>
 * The brewing itself (which recipe, how long, how many cups) is in {@link KettleBlockEntity} and {@link KettleRecipe}.
 */
public class KettleBlock extends BaseEntityBlock {
    public static final MapCodec<KettleBlock> CODEC = simpleCodec(KettleBlock::new);
    /** The way the spout points. */
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    /** On a campfire: the model has legs that reach down to its top. */
    public static final BooleanProperty TRIPOD = BooleanProperty.create("tripod");
    /** Steaming (heated, watered and holding a complete recipe). */
    public static final BooleanProperty BREWING = BooleanProperty.create("brewing");

    private static final VoxelShape SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 14.0D, 13.0D);

    public KettleBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH).setValue(TRIPOD, false).setValue(BREWING, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, TRIPOD, BREWING);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState below = context.getLevel().getBlockState(context.getClickedPos().below());
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(TRIPOD, below.is(BlockTags.CAMPFIRES));
    }

    /** It can stand on a campfire (whose top is not a full face) or on any block with a sturdy top. */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        return below.is(BlockTags.CAMPFIRES) || below.isFaceSturdy(level, belowPos, Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN) {
            if (!state.canSurvive(level, pos)) return Blocks.AIR.defaultBlockState();
            return state.setValue(TRIPOD, neighborState.is(BlockTags.CAMPFIRES));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.getRotation(state.getValue(FACING)).rotate(state.getValue(FACING)));
    }

    // ---------------- heat ----------------

    /** True if the block under the kettle is a heat source (tag novamterram:kettle_heat) that is currently burning. */
    public static boolean isHeated(BlockGetter level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        if (!below.is(NTBrewing.KETTLE_HEAT)) return false;
        return !below.hasProperty(BlockStateProperties.LIT) || below.getValue(BlockStateProperties.LIT);
    }

    // ---------------- block entity ----------------

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KettleBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, NTBrewing.KETTLE.get(), KettleBlockEntity::serverTick);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof KettleBlockEntity kettle) {
            kettle.dropContents(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof KettleBlockEntity kettle ? kettle.comparatorLevel() : 0;
    }

    // ---------------- using it ----------------

    private static boolean isWaterBottle(ItemStack stack) {
        if (!stack.is(Items.POTION)) return false;
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents != null && contents.is(Potions.WATER);
    }

    /** True if any kettle recipe uses this item. */
    private static boolean isIngredient(Level level, ItemStack stack) {
        for (RecipeHolder<KettleRecipe> holder : level.getRecipeManager().getAllRecipesFor(NTBrewing.KETTLE_TYPE.get())) {
            if (holder.value().usesItem(stack)) return true;
        }
        return false;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        boolean bucket = stack.is(Items.WATER_BUCKET);
        boolean waterBottle = isWaterBottle(stack);
        boolean emptyBottle = stack.is(Items.GLASS_BOTTLE);
        boolean ingredient = !bucket && !waterBottle && !emptyBottle && isIngredient(level, stack);
        if (!(bucket || waterBottle || emptyBottle || ingredient)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof KettleBlockEntity kettle)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (bucket) {
            if (kettle.addWater(KettleBlockEntity.MAX_WATER)) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            } else {
                player.displayClientMessage(Component.translatable("message.novamterram.kettle.water_full"), true);
            }
        } else if (waterBottle) {
            if (kettle.addWater(1)) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            } else {
                player.displayClientMessage(Component.translatable("message.novamterram.kettle.water_full"), true);
            }
        } else if (emptyBottle) {
            ItemStack tea = kettle.takeTea();
            if (tea.isEmpty()) {
                player.displayClientMessage(Component.translatable("message.novamterram.kettle.no_tea"), true);
            } else {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, tea));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        } else {
            if (kettle.insertOne(stack)) {
                if (!player.hasInfiniteMaterials()) stack.shrink(1);
                level.playSound(null, pos, SoundEvents.COMPOSTER_FILL, SoundSource.BLOCKS, 0.8F, 1.1F);
            } else {
                player.displayClientMessage(Component.translatable("message.novamterram.kettle.no_room"), true);
            }
        }
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (level.getBlockEntity(pos) instanceof KettleBlockEntity kettle) {
            if (player.isShiftKeyDown() && player.getMainHandItem().isEmpty() && kettle.hasIngredients()) {
                ItemStack back = kettle.removeLastIngredient();
                if (!player.getInventory().add(back)) {
                    player.drop(back, false);
                }
                level.playSound(null, pos, SoundEvents.COMPOSTER_FILL, SoundSource.BLOCKS, 0.6F, 0.8F);
            } else {
                player.displayClientMessage(kettle.status(level, pos), true);
            }
        }
        return InteractionResult.CONSUME;
    }

    // ---------------- looks ----------------

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(BREWING)) return;
        Direction facing = state.getValue(FACING);
        double x = pos.getX() + 0.5D + facing.getStepX() * 0.42D;
        double y = pos.getY() + 0.58D;
        double z = pos.getZ() + 0.5D + facing.getStepZ() * 0.42D;
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.CLOUD, x + (random.nextDouble() - 0.5D) * 0.06D, y, z + (random.nextDouble() - 0.5D) * 0.06D,
                    facing.getStepX() * 0.012D, 0.03D, facing.getStepZ() * 0.012D);
        }
    }
}
