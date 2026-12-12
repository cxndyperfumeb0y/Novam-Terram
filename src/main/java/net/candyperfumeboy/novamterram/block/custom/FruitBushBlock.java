package net.candyperfumeboy.novamterram.block.custom;

import net.candyperfumeboy.novamterram.entities.custom.foxes.AbstractNTFox;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Supplier;

/**
 * Every fruiting bush in the mod (pomegranate shrub, blueberry bush, ...). It IS a vanilla sweet berry bush, so
 * growth, bone meal, light needs, slowing, thorns, mob pathing and the shape of picking all come from vanilla and
 * stay identical. The only differences are the fruit it gives and our own foxes being immune to the thorns.
 * To add a bush: register {@code new FruitBushBlock(props, () -> NTItems.SOMETHING.get())} and give it models/loot.
 */
public class FruitBushBlock extends SweetBerryBushBlock {
    private final Supplier<Item> fruit;

    public FruitBushBlock(Properties properties, Supplier<Item> fruit) {
        super(properties);
        this.fruit = fruit;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(this.asItem());
    }

    /** Vanilla thorns (and vanilla's fox and bee immunity), plus our own foxes, which are berry-bush foxes too. */
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof AbstractNTFox) return;
        super.entityInside(state, level, pos, entity);
    }

    /** Mobs path around the thorns the way they do around a vanilla sweet berry bush. */
    public PathType getPathType(BlockState state, BlockGetter level, BlockPos pos, Mob mob) {
        return PathType.DAMAGE_OTHER;
    }

    /** Vanilla picking: ripe gives 2-3, half-ripe 1-2, and the bush drops back to its first berry stage. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        int age = state.getValue(AGE);
        if (age > 1) {
            int count = 1 + level.random.nextInt(2) + (age == 3 ? 1 : 0);
            popResource(level, pos, new ItemStack(this.fruit.get(), count));
            level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + level.random.nextFloat() * 0.4F);
            BlockState picked = state.setValue(AGE, 1);
            level.setBlock(pos, picked, 2);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, picked));
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }
}
