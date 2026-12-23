package net.candyperfumeboy.novamterram.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.brewing.KettleRecipe;
import net.candyperfumeboy.novamterram.brewing.NTBrewing;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

/**
 * Shows the kettle's tea recipes in EMI (update 84). Only loaded when EMI is installed: EMI finds this class itself, and nothing
 * else in the mod refers to it. EMI is a compile-only dependency (see build.gradle); players without EMI are unaffected.
 */
@EmiEntrypoint
public class NTEmiPlugin implements EmiPlugin {
    public static final ResourceLocation KETTLE_ID = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "kettle_brewing");
    public static final EmiStack KETTLE = EmiStack.of(NTBlocks.COPPER_KETTLE.get());
    public static final EmiRecipeCategory KETTLE_CATEGORY = new EmiRecipeCategory(KETTLE_ID, KETTLE);

    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(KETTLE_CATEGORY);
        registry.addWorkstation(KETTLE_CATEGORY, KETTLE);
        for (RecipeHolder<KettleRecipe> holder : registry.getRecipeManager().getAllRecipesFor(NTBrewing.KETTLE_TYPE.get())) {
            registry.addRecipe(new KettleEmiRecipe(holder.id(), holder.value()));
        }
    }
}
