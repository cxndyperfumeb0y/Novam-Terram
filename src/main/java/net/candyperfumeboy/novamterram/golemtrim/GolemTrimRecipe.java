package net.candyperfumeboy.novamterram.golemtrim;

import com.mojang.serialization.MapCodec;
import net.candyperfumeboy.novamterram.Config;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;

/**
 * The smithing-table recipe for golem trims, like vanilla's armor trim: a golem trim template, golem plating and a trim
 * material make trimmed plating. One recipe covers every pattern and material, so it has no data of its own.
 */
public class GolemTrimRecipe implements SmithingRecipe {
    public static final MapCodec<GolemTrimRecipe> CODEC = MapCodec.unit(GolemTrimRecipe::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, GolemTrimRecipe> STREAM_CODEC = StreamCodec.unit(new GolemTrimRecipe());
    public static final RecipeSerializer<GolemTrimRecipe> SERIALIZER = new RecipeSerializer<>() {
        @Override
        public MapCodec<GolemTrimRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, GolemTrimRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    };

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return NTGolemTrims.patternOf(stack.getItem()) != null;
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return stack.is(NTItems.GOLEM_PLATING.get());
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return NTGolemTrims.materialOf(stack.getItem()) != null;
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        return Config.ENABLE_GOLEM_TRIMS.get() && isTemplateIngredient(input.template()) && isBaseIngredient(input.base()) && isAdditionIngredient(input.addition());
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider registries) {
        ItemStack result = input.base().copyWithCount(1);
        result.set(NTGolemTrims.TRIM_COMPONENT.get(), new GolemTrim(
                NTGolemTrims.patternOf(input.template().getItem()), NTGolemTrims.materialOf(input.addition().getItem())));
        return result;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        ItemStack result = new ItemStack(NTItems.GOLEM_PLATING.get());
        result.set(NTGolemTrims.TRIM_COMPONENT.get(), new GolemTrim("chevron", "iron"));
        return result;
    }

    // not marked @Override: the recipe has no ingredient lists, so it must never count as incomplete
    public boolean isIncomplete() {
        return false;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    // The codec is a unit codec: it only encodes a recipe that equals its one instance. This recipe has no state, so all are equal.
    @Override
    public boolean equals(Object other) {
        return other instanceof GolemTrimRecipe;
    }

    @Override
    public int hashCode() {
        return GolemTrimRecipe.class.hashCode();
    }
}
