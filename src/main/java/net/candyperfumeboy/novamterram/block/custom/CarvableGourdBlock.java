package net.candyperfumeboy.novamterram.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Supplier;

/** A whole gourd: shears carve it into its carved block, facing you, and give four pumpkin seeds (as a pumpkin does). */
public class CarvableGourdBlock extends Block {
    private final Supplier<Block> carved;

    public CarvableGourdBlock(Properties properties, Supplier<Block> carved) {
        super(properties);
        this.carved = carved;
    }

    /** Turns this gourd into its carved block, facing the given way, and drops four pumpkin seeds. Used by shears and dispensers. */
    public void carve(Level level, BlockPos pos, Direction facing) {
        level.playSound(null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.setBlock(pos, carved.get().defaultBlockState().setValue(CarvedPumpkinBlock.FACING, facing), 11);
        ItemEntity seeds = new ItemEntity(level,
                pos.getX() + 0.5 + facing.getStepX() * 0.65, pos.getY() + 0.1, pos.getZ() + 0.5 + facing.getStepZ() * 0.65,
                new ItemStack(Items.PUMPKIN_SEEDS, 4));
        seeds.setDeltaMovement(0.05 * facing.getStepX() + level.random.nextDouble() * 0.02, 0.05,
                0.05 * facing.getStepZ() + level.random.nextDouble() * 0.02);
        level.addFreshEntity(seeds);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.SHEARS)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (level.isClientSide) {
            return ItemInteractionResult.sidedSuccess(true);
        }
        Direction clicked = hit.getDirection();
        Direction facing = clicked.getAxis() == Direction.Axis.Y ? player.getDirection().getOpposite() : clicked;
        carve(level, pos, facing);
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        level.gameEvent(player, GameEvent.SHEAR, pos);
        player.awardStat(Stats.ITEM_USED.get(Items.SHEARS));
        return ItemInteractionResult.sidedSuccess(false);
    }
}
