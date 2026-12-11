package net.candyperfumeboy.novamterram.lapidary;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

/** Datagen helper: writes a lapidary recipe file. */
public class LapidaryRecipeBuilder {
    /** One rough gem and one abrasive make one result. */
    public static void save(RecipeOutput output, ItemLike roughGem, Ingredient abrasive, ItemLike result, String name) {
        LapidaryRecipe recipe = new LapidaryRecipe(Ingredient.of(roughGem), abrasive, new ItemStack(result));
        output.accept(ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "lapidary/" + name), recipe, null);
    }
}
