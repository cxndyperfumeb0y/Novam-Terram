package net.candyperfumeboy.novamterram.compat.emi;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.brewing.KettleRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * One kettle recipe as EMI draws it: the herbs (with how many one cup needs), the water and heat the kettle also needs,
 * an arrow that fills over the brewing time, and the tea.
 */
public class KettleEmiRecipe implements EmiRecipe {
    private final ResourceLocation id;
    private final KettleRecipe recipe;
    private final List<EmiIngredient> inputs = new ArrayList<>();
    private final EmiStack output;

    public KettleEmiRecipe(ResourceLocation id, KettleRecipe recipe) {
        this.id = id;
        this.recipe = recipe;
        for (KettleRecipe.Part part : recipe.parts()) {
            this.inputs.add(EmiIngredient.of(part.ingredient()).setAmount(part.count()));
        }
        this.output = EmiStack.of(recipe.result());
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return NTEmiPlugin.KETTLE_CATEGORY;
    }

    @Nullable
    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return this.inputs;
    }

    @Override
    public List<EmiStack> getOutputs() {
        return List.of(this.output);
    }

    @Override
    public int getDisplayWidth() {
        return 118;
    }

    @Override
    public int getDisplayHeight() {
        return 40;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        // the herbs, one slot each
        for (int i = 0; i < this.inputs.size(); i++) {
            widgets.addSlot(this.inputs.get(i), i * 18, 0).recipeContext(this);
        }
        // what the kettle also needs: water, and a fire underneath
        widgets.addSlot(EmiStack.of(Items.WATER_BUCKET), 0, 22).catalyst(true);
        widgets.addSlot(EmiIngredient.of(List.of(
                EmiStack.of(NTBlocks.FIREPLACE.get()), EmiStack.of(Items.CAMPFIRE), EmiStack.of(Items.SOUL_CAMPFIRE),
                EmiStack.of(Items.FURNACE), EmiStack.of(Items.SMOKER), EmiStack.of(Items.BLAST_FURNACE))), 18, 22).catalyst(true);
        // brewing
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 62, 4);
        widgets.addAnimatedTexture(EmiTexture.FULL_ARROW, 62, 4, this.recipe.brewTime() * 50, true, false, false);
        widgets.addText(Component.translatable("emi.novamterram.kettle.time", this.recipe.brewTime() / 20), 59, 26, 0xFF404040, false);
        widgets.addSlot(this.output, 90, 0).large(true).recipeContext(this);
    }
}
