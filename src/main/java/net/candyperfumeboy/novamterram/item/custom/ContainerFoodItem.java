package net.candyperfumeboy.novamterram.item.custom;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ItemLike;

/** A food that comes in a container (a bowl of stew): you get the container back when you finish it. */
public class ContainerFoodItem extends Item {
    private final ItemLike container;

    public ContainerFoodItem(Properties properties, ItemLike container) {
        super(properties);
        this.container = container;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        super.finishUsingItem(stack, level, entity);
        if (stack.isEmpty()) {
            return new ItemStack(container);
        }
        if (entity instanceof Player player && !player.hasInfiniteMaterials()) {
            ItemStack back = new ItemStack(container);
            if (!player.getInventory().add(back)) {
                player.drop(back, false);
            }
        }
        return stack;
    }
}
