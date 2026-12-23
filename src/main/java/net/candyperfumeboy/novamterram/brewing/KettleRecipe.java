package net.candyperfumeboy.novamterram.brewing;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * A kettle recipe (type novamterram:kettle_brewing). Each part is an ingredient and how many of it ONE cup needs; the kettle
 * makes as many cups as its water and ingredients allow (up to its water level). The kettle may hold nothing but the parts of
 * one recipe: an item that belongs to no part stops it from brewing, so a stray flower never gets ignored silently.
 * <pre>
 * { "type": "novamterram:kettle_brewing",
 *   "ingredients": [ { "ingredient": { "tag": "novamterram:tea_herbs/lavender" }, "count": 2 } ],
 *   "result": { "id": "novamterram:lavender_tea" },
 *   "brew_time": 200 }
 * </pre>
 */
public class KettleRecipe implements Recipe<KettleRecipeInput> {

    /** One ingredient of a recipe: what it is and how many one cup needs. */
    public record Part(Ingredient ingredient, int count) {
        public static final Codec<Part> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(Part::ingredient),
                Codec.intRange(1, 16).optionalFieldOf("count", 1).forGetter(Part::count)
        ).apply(instance, Part::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, Part> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, Part::ingredient,
                ByteBufCodecs.VAR_INT, Part::count,
                Part::new);
    }

    private final String group;
    private final List<Part> parts;
    private final ItemStack result;
    private final int brewTime;

    public KettleRecipe(String group, List<Part> parts, ItemStack result, int brewTime) {
        this.group = group;
        this.parts = List.copyOf(parts);
        this.result = result;
        this.brewTime = brewTime;
    }

    public List<Part> parts() {
        return this.parts;
    }

    public ItemStack result() {
        return this.result;
    }

    /** Ticks of heat one pot needs. */
    public int brewTime() {
        return this.brewTime;
    }

    /** True if the item is an ingredient of this recipe. */
    public boolean usesItem(ItemStack stack) {
        for (Part part : this.parts) {
            if (part.ingredient().test(stack)) return true;
        }
        return false;
    }

    /**
     * For every slot: the index of the part it feeds (the first part that accepts it), -1 for an item that feeds none,
     * -2 for an empty slot.
     */
    private int[] assign(List<ItemStack> slots) {
        int[] assigned = new int[slots.size()];
        for (int i = 0; i < assigned.length; i++) {
            ItemStack stack = slots.get(i);
            if (stack.isEmpty()) {
                assigned[i] = -2;
                continue;
            }
            assigned[i] = -1;
            for (int p = 0; p < this.parts.size(); p++) {
                if (this.parts.get(p).ingredient().test(stack)) {
                    assigned[i] = p;
                    break;
                }
            }
        }
        return assigned;
    }

    /** How many cups the slots can make; 0 when they do not fit this recipe (a part is short, or an item belongs to no part). */
    public int cups(List<ItemStack> slots) {
        int[] assigned = assign(slots);
        int[] totals = new int[this.parts.size()];
        boolean any = false;
        for (int i = 0; i < assigned.length; i++) {
            if (assigned[i] == -1) return 0;
            if (assigned[i] >= 0) {
                totals[assigned[i]] += slots.get(i).getCount();
                any = true;
            }
        }
        if (!any) return 0;
        int cups = Integer.MAX_VALUE;
        for (int p = 0; p < this.parts.size(); p++) {
            cups = Math.min(cups, totals[p] / this.parts.get(p).count());
        }
        return cups == Integer.MAX_VALUE ? 0 : cups;
    }

    /** Uses up the ingredients for the given number of cups. */
    public void consume(List<ItemStack> slots, int cups) {
        int[] assigned = assign(slots);
        int[] need = new int[this.parts.size()];
        for (int p = 0; p < need.length; p++) {
            need[p] = this.parts.get(p).count() * cups;
        }
        for (int i = 0; i < assigned.length; i++) {
            if (assigned[i] < 0) continue;
            ItemStack stack = slots.get(i);
            int take = Math.min(need[assigned[i]], stack.getCount());
            stack.shrink(take);
            need[assigned[i]] -= take;
            if (stack.isEmpty()) slots.set(i, ItemStack.EMPTY);
        }
    }

    @Override
    public boolean matches(KettleRecipeInput input, Level level) {
        return cups(input.items()) > 0;
    }

    @Override
    public ItemStack assemble(KettleRecipeInput input, HolderLookup.Provider registries) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        for (Part part : this.parts) list.add(part.ingredient());
        return list;
    }

    /** Not a crafting-table recipe: keeps it out of the recipe book. */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public String getGroup() {
        return this.group;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return NTBrewing.KETTLE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return NTBrewing.KETTLE_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<KettleRecipe> {
        private static final MapCodec<KettleRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(KettleRecipe::getGroup),
                Part.CODEC.listOf().fieldOf("ingredients").forGetter(KettleRecipe::parts),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(KettleRecipe::result),
                Codec.intRange(20, 12000).optionalFieldOf("brew_time", 200).forGetter(KettleRecipe::brewTime)
        ).apply(instance, KettleRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, KettleRecipe> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, KettleRecipe::getGroup,
                Part.STREAM_CODEC.apply(ByteBufCodecs.list()), KettleRecipe::parts,
                ItemStack.STREAM_CODEC, KettleRecipe::result,
                ByteBufCodecs.VAR_INT, KettleRecipe::brewTime,
                KettleRecipe::new);

        @Override
        public MapCodec<KettleRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, KettleRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
