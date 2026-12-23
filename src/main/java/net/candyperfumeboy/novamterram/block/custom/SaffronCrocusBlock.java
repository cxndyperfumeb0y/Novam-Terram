package net.candyperfumeboy.novamterram.block.custom;

import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Saffron crocus. Right-click a flowering one to pick its threads (the red stigmas); it then grows them back
 * in time. Breaking the flower still gives the crocus itself.
 */
public class SaffronCrocusBlock extends FlowerBlock {
    public static final BooleanProperty PICKED = BlockStateProperties.BERRIES;   // any boolean will do; "picked" = threads taken

    public SaffronCrocusBlock(Holder<MobEffect> effect, float seconds, Properties properties) {
        super(effect, seconds, properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(PICKED, false));
    }

    /** Saffron crocus grows only on saffron moss. */
    @Override
    protected boolean mayPlaceOn(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        return state.is(net.candyperfumeboy.novamterram.block.NTBlocks.SAFFRON_MOSS.get());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PICKED);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(PICKED);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(PICKED) && random.nextInt(4) == 0) {
            level.setBlock(pos, state.setValue(PICKED, false), 2);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(PICKED)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            popResource(level, pos, new ItemStack(NTItems.SAFFRON_THREADS.get(), 1 + level.random.nextInt(2)));
            level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.9F + level.random.nextFloat() * 0.3F);
            level.setBlock(pos, state.setValue(PICKED, true), 2);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
