package net.candyperfumeboy.novamterram.entities;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.entities.custom.bears.BrownBearEntity;
import net.candyperfumeboy.novamterram.entities.custom.seal.SealEntity;
import net.candyperfumeboy.novamterram.entities.custom.bears.SpectacledBearEntity;
import net.candyperfumeboy.novamterram.entities.custom.faun.FaunEntity;
import net.candyperfumeboy.novamterram.entities.custom.foxes.DesertFoxEntity;
import net.candyperfumeboy.novamterram.entities.custom.foxes.SilverFoxEntity;
import net.candyperfumeboy.novamterram.entities.custom.hyena.HyenaEntity;
import net.candyperfumeboy.novamterram.entities.custom.songbird.SongbirdEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.UnaryOperator;

public class NTEntities {
    // 1. Entity Type Registry
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, NovamTerram.MOD_ID);

    // 2. Cat Variant Registry
    public static final DeferredRegister<CatVariant> CAT_VARIANTS =
            DeferredRegister.create(Registries.CAT_VARIANT, NovamTerram.MOD_ID);

    // --- Entities ---
    // sized = hitbox (width, height), eyeHeight = where the mob sees and suffocates from,
    // clientTrackingRange = how far away players can see it, in chunks (vanilla animals use 8-10)

    public static final DeferredHolder<EntityType<?>, EntityType<SilverFoxEntity>> SILVER_FOX =
            creature("silver_fox", SilverFoxEntity::new, builder -> builder
                    .sized(0.6F, 0.7F).eyeHeight(0.4F).clientTrackingRange(8)
                    .immuneTo(Blocks.SWEET_BERRY_BUSH));

    public static final DeferredHolder<EntityType<?>, EntityType<DesertFoxEntity>> DESERT_FOX =
            creature("desert_fox", DesertFoxEntity::new, builder -> builder
                    .sized(0.6F, 0.7F).eyeHeight(0.4F).clientTrackingRange(8)
                    .immuneTo(Blocks.SWEET_BERRY_BUSH));

    public static final DeferredHolder<EntityType<?>, EntityType<HyenaEntity>> HYENA =
            creature("hyena", HyenaEntity::new, builder -> builder
                    .sized(0.75F, 0.95F).eyeHeight(0.8F).clientTrackingRange(10));

    public static final DeferredHolder<EntityType<?>, EntityType<FaunEntity>> FAUN =
            creature("faun", FaunEntity::new, builder -> builder
                    .sized(0.8F, 1.9F).eyeHeight(1.8F).clientTrackingRange(10));

    public static final DeferredHolder<EntityType<?>, EntityType<SongbirdEntity>> SONGBIRD =
            creature("songbird", SongbirdEntity::new, builder -> builder
                    .sized(0.4F, 0.5F).eyeHeight(0.35F).clientTrackingRange(8));

    public static final DeferredHolder<EntityType<?>, EntityType<net.candyperfumeboy.novamterram.entities.custom.owl.OwlEntity>> OWL =
            creature("owl", net.candyperfumeboy.novamterram.entities.custom.owl.OwlEntity::new, builder -> builder
                    .sized(0.5F, 0.95F).eyeHeight(0.8F).clientTrackingRange(8));

    public static final DeferredHolder<EntityType<?>, EntityType<SpectacledBearEntity>> SPECTACLED_BEAR =
            creature("spectacled_bear", SpectacledBearEntity::new, builder -> builder
                    .sized(1.4F, 1.4F).clientTrackingRange(10));

    public static final DeferredHolder<EntityType<?>, EntityType<net.candyperfumeboy.novamterram.entities.custom.bears.SunBearEntity>> SUN_BEAR =
            creature("sun_bear", net.candyperfumeboy.novamterram.entities.custom.bears.SunBearEntity::new, builder -> builder
                    .sized(1.0F, 0.95F).clientTrackingRange(10));

    public static final DeferredHolder<EntityType<?>, EntityType<BrownBearEntity>> BROWN_BEAR =
            creature("brown_bear", BrownBearEntity::new, builder -> builder
                    .sized(1.5F, 1.5F).clientTrackingRange(10));

    public static final DeferredHolder<EntityType<?>, EntityType<SealEntity>> SEAL =
            creature("seal", SealEntity::new, builder -> builder
                    .sized(1.35F, 0.95F).eyeHeight(0.68F).clientTrackingRange(10));

    /** The mooshrooms of the mushroom islands: four kinds, one for each of the mod's mushrooms (update 140). */
    public static final DeferredHolder<EntityType<?>, EntityType<net.candyperfumeboy.novamterram.entities.custom.mooshroom.DappledMooshroom>> DAPPLED_MOOSHROOM =
            creature("dappled_mooshroom", net.candyperfumeboy.novamterram.entities.custom.mooshroom.DappledMooshroom::new, builder -> builder
                    .sized(0.9F, 1.4F).eyeHeight(1.3F).clientTrackingRange(10));

    /** The rare pink river dolphin (a water creature like the vanilla dolphin). */
    public static final DeferredHolder<EntityType<?>, EntityType<net.candyperfumeboy.novamterram.entities.custom.dolphin.RiverDolphinEntity>> RIVER_DOLPHIN =
            ENTITY_TYPES.register("river_dolphin", () -> EntityType.Builder.of(
                    net.candyperfumeboy.novamterram.entities.custom.dolphin.RiverDolphinEntity::new, MobCategory.WATER_CREATURE)
                    .sized(0.9F, 0.6F).eyeHeight(0.3F).clientTrackingRange(10).build("river_dolphin"));

    /** A dolphin calf, born when two dolphins breed; grows into a dolphin (update 84). */
    public static final DeferredHolder<EntityType<?>, EntityType<net.candyperfumeboy.novamterram.entities.custom.dolphin.DolphinCalfEntity>> DOLPHIN_CALF =
            ENTITY_TYPES.register("dolphin_calf", () -> EntityType.Builder.of(
                    net.candyperfumeboy.novamterram.entities.custom.dolphin.DolphinCalfEntity::new, MobCategory.WATER_CREATURE)
                    .sized(0.5F, 0.35F).eyeHeight(0.18F).clientTrackingRange(10).build("dolphin_calf"));

    // --- Fish (update 69): drawn with the vanilla cod / salmon models ---

    public static DeferredHolder<EntityType<?>, EntityType<net.candyperfumeboy.novamterram.entities.custom.fish.NTFishEntity>> fish(
            String name, UnaryOperator<EntityType.Builder<net.candyperfumeboy.novamterram.entities.custom.fish.NTFishEntity>> settings) {
        return ENTITY_TYPES.register(name, () -> settings.apply(EntityType.Builder.of(
                net.candyperfumeboy.novamterram.entities.custom.fish.NTFishEntity::new, MobCategory.WATER_AMBIENT)
                .clientTrackingRange(4)).build(name));
    }

    // --- Frog variants (update 116): the Cypress Bayou's bullfrogs and tree frogs, the cool Swamp's bog and leopard frogs ---
    public static final DeferredRegister<net.minecraft.world.entity.animal.FrogVariant> FROG_VARIANTS =
            DeferredRegister.create(Registries.FROG_VARIANT, NovamTerram.MOD_ID);
    public static final DeferredHolder<net.minecraft.world.entity.animal.FrogVariant, net.minecraft.world.entity.animal.FrogVariant> BULLFROG = frogVariant("bullfrog");
    public static final DeferredHolder<net.minecraft.world.entity.animal.FrogVariant, net.minecraft.world.entity.animal.FrogVariant> TREEFROG = frogVariant("treefrog");
    public static final DeferredHolder<net.minecraft.world.entity.animal.FrogVariant, net.minecraft.world.entity.animal.FrogVariant> BOG_FROG = frogVariant("bog_frog");
    public static final DeferredHolder<net.minecraft.world.entity.animal.FrogVariant, net.minecraft.world.entity.animal.FrogVariant> LEOPARD_FROG = frogVariant("leopard_frog");

    private static DeferredHolder<net.minecraft.world.entity.animal.FrogVariant, net.minecraft.world.entity.animal.FrogVariant> frogVariant(String name) {
        return FROG_VARIANTS.register(name, () -> new net.minecraft.world.entity.animal.FrogVariant(
                ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/frog/" + name + ".png")));
    }

    // --- Cat Variants ---
    public static final DeferredHolder<CatVariant, CatVariant> SALEEM =
            CAT_VARIANTS.register("saleem", () -> new CatVariant(ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/cat/saleem.png")));
    public static final DeferredHolder<CatVariant, CatVariant> GOJI =
            CAT_VARIANTS.register("goji", () -> new CatVariant(ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/cat/goji.png")));
    public static final DeferredHolder<CatVariant, CatVariant> PICKLES =
            CAT_VARIANTS.register("pickles", () -> new CatVariant(ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/cat/pickles.png")));
    public static final DeferredHolder<CatVariant, CatVariant> BULLEIT =
            CAT_VARIANTS.register("bulleit", () -> new CatVariant(ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/cat/bulleit.png")));

    /** More coats (update 51): silver, grey, cream and cinnamon tabbies, bicolours, pointed cats, tuxedos and more. Texture file cat_<name>.png. */
    public static final java.util.List<String> MORE_CAT_COATS = java.util.List.of(
            "bicolor_black",
            "bicolor_grey",
            "blue_point",
            "charcoal",
            "chestnut",
            "chocolate_persian",
            "chocolate_point",
            "cinnamon_tabby",
            "cream",
            "cream_tabby",
            "dilute_calico",
            "flame_point",
            "ginger_tuxedo",
            "grey_tabby",
            "grey_tuxedo",
            "lilac",
            "lilac_point",
            "silver_tabby",
            "smoke",
            "tortie_white");
    static {
        for (String coat : MORE_CAT_COATS) {
            CAT_VARIANTS.register(coat, () -> new CatVariant(ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/cat/cat_" + coat + ".png")));
        }
    }

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> creature(
            String name, EntityType.EntityFactory<T> factory, UnaryOperator<EntityType.Builder<T>> settings) {
        return ENTITY_TYPES.register(name,
                () -> settings.apply(EntityType.Builder.of(factory, MobCategory.CREATURE)).build(name));
    }

    public static void register(IEventBus eventBus) {
        net.candyperfumeboy.novamterram.entities.custom.fish.NTFish.registerEntities();
        ENTITY_TYPES.register(eventBus);
        CAT_VARIANTS.register(eventBus);
        FROG_VARIANTS.register(eventBus);
    }
}
