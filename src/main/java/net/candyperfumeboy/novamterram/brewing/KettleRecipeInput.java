package net.candyperfumeboy.novamterram.brewing;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.List;

/** The ingredient slots of a kettle, handed to the recipe manager. The list is the kettle's own, so recipes can use up items in it. */
public record KettleRecipeInput(List<ItemStack> items) implements RecipeInput {
    @Override
    public ItemStack getItem(int index) {
        return this.items.get(index);
    }

    @Override
    public int size() {
        return this.items.size();
    }
}
