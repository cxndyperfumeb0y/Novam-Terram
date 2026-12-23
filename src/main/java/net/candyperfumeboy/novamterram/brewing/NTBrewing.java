package net.candyperfumeboy.novamterram.brewing;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * Update 83: the tea kettle. Registers the kettle's block entity, its recipe type and serializer, and the heat-source tag.
 * Blocks themselves live in {@link NTBlocks} (copper_kettle, fireplace).
 */
public final class NTBrewing {
    private NTBrewing() {}

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, NovamTerram.MOD_ID);
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, NovamTerram.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, NovamTerram.MOD_ID);

    public static final Supplier<BlockEntityType<KettleBlockEntity>> KETTLE = BLOCK_ENTITIES.register("kettle",
            () -> BlockEntityType.Builder.of(KettleBlockEntity::new, NTBlocks.COPPER_KETTLE.get()).build(null));

    public static final Supplier<RecipeType<KettleRecipe>> KETTLE_TYPE = RECIPE_TYPES.register("kettle_brewing",
            () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "kettle_brewing")));
    public static final Supplier<RecipeSerializer<KettleRecipe>> KETTLE_SERIALIZER = RECIPE_SERIALIZERS.register("kettle_brewing",
            KettleRecipe.Serializer::new);

    /**
     * Blocks that can heat a kettle placed on top of them. A block that has a LIT property only heats while it is lit
     * (campfires, furnaces, the fireplace); others (magma) always heat. Packs and mods may add to this tag.
     */
    public static final TagKey<Block> KETTLE_HEAT = BlockTags.create(ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "kettle_heat"));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
        RECIPE_TYPES.register(eventBus);
        RECIPE_SERIALIZERS.register(eventBus);
    }
}
