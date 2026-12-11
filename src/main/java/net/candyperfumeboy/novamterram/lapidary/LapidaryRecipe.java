package net.candyperfumeboy.novamterram.lapidary;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * Cutting a gem at the Lapidary Table: a rough gem and an abrasive (sand) become the cut gem.
 * Later systems (jewelry) can add more recipes of this type with other ingredients.
 */
public record LapidaryRecipe(Ingredient gem, Ingredient abrasive, ItemStack result) implements Recipe<LapidaryRecipe.Input> {

    /** The two input slots of the table. */
    public record Input(ItemStack gem, ItemStack abrasive) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return index == 0 ? gem : abrasive;
        }

        @Override
        public int size() {
            return 2;
        }
    }

    @Override
    public boolean matches(Input input, Level level) {
        return gem.test(input.gem()) && abrasive.test(input.abrasive());
    }

    @Override
    public ItemStack assemble(Input input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, gem, abrasive);
    }

    @Override
    public boolean isSpecial() {
        return true; // not shown in the recipe book
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return NTRecipes.LAPIDARY_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return NTRecipes.LAPIDARY_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<LapidaryRecipe> {
        public static final MapCodec<LapidaryRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("gem").forGetter(LapidaryRecipe::gem),
                Ingredient.CODEC_NONEMPTY.fieldOf("abrasive").forGetter(LapidaryRecipe::abrasive),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(LapidaryRecipe::result)
        ).apply(instance, LapidaryRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, LapidaryRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, LapidaryRecipe::gem,
                Ingredient.CONTENTS_STREAM_CODEC, LapidaryRecipe::abrasive,
                ItemStack.STREAM_CODEC, LapidaryRecipe::result,
                LapidaryRecipe::new);

        @Override
        public MapCodec<LapidaryRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, LapidaryRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
