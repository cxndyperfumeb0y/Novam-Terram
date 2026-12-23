package net.candyperfumeboy.novamterram.datagen;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.brewing.KettleRecipe;
import net.candyperfumeboy.novamterram.brewing.NTTeas;
import net.minecraft.advancements.Criterion;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Writes a kettle recipe (novamterram:kettle_brewing) to data/novamterram/recipe/kettle/NAME.json. No recipe-book advancement. */
public class KettleRecipeBuilder implements RecipeBuilder {
    private final ItemLike result;
    private final List<KettleRecipe.Part> parts = new ArrayList<>();
    private final int brewTime;
    @Nullable
    private String group;

    public KettleRecipeBuilder(ItemLike result, int brewTime) {
        this.result = result;
        this.brewTime = brewTime;
    }

    public KettleRecipeBuilder part(NTTeas.Part part) {
        this.parts.add(new KettleRecipe.Part(Ingredient.of(part.tag()), part.perCup()));
        return this;
    }

    @Override
    public RecipeBuilder unlockedBy(String name, Criterion<?> criterion) {
        return this; // kettle recipes are not in the recipe book
    }

    @Override
    public RecipeBuilder group(@Nullable String group) {
        this.group = group;
        return this;
    }

    @Override
    public Item getResult() {
        return this.result.asItem();
    }

    @Override
    public void save(RecipeOutput output, ResourceLocation id) {
        KettleRecipe recipe = new KettleRecipe(this.group == null ? "" : this.group, this.parts, new ItemStack(this.result), this.brewTime);
        output.accept(id, recipe, null);
    }

    /** Saves under novamterram:kettle/NAME. */
    public void save(RecipeOutput output, String name) {
        save(output, ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "kettle/" + name));
    }
}
