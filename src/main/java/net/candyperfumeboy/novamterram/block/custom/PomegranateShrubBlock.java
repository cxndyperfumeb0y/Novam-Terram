package net.candyperfumeboy.novamterram.block.custom;

import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A fruiting shrub that works like the vanilla sweet berry bush (four growth stages, grows over time, can be
 * bone-meal'd) but without the thorns. Right-click a ripe bush to pick its fruit; it drops back to stage 1 and regrows.
 * Subclasses change the fruit.
 */
public class PomegranateShrubBlock extends SweetBerryBushBlock {
    public PomegranateShrubBlock(Properties properties) {
        super(properties);
    }

    /** What a ripe shrub gives (other fruiting shrubs override this). */
    protected Item fruit() {
        return NTItems.POMEGRANATE.get();
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(this.asItem());
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        // no thorns
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(AGE) == 3) {
            if (!level.isClientSide) {
                popResource(level, pos, new ItemStack(fruit(), 1 + level.random.nextInt(3)));
                level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + level.random.nextFloat() * 0.4F);
                level.setBlock(pos, state.setValue(AGE, 1), 2);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }
}
