package net.candyperfumeboy.novamterram.lapidary;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class NTRecipes {
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(BuiltInRegistries.RECIPE_TYPE, NovamTerram.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, NovamTerram.MOD_ID);

    public static final Supplier<RecipeType<LapidaryRecipe>> LAPIDARY_TYPE = TYPES.register("lapidary",
            () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "lapidary")));
    public static final Supplier<RecipeSerializer<LapidaryRecipe>> LAPIDARY_SERIALIZER = SERIALIZERS.register("lapidary",
            LapidaryRecipe.Serializer::new);

    public static void register(IEventBus eventBus) {
        TYPES.register(eventBus);
        SERIALIZERS.register(eventBus);
    }
}
