package net.candyperfumeboy.novamterram.entities.custom.fish;

import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Update 76: the table of the mod's extra fish. Each species is one row: its model (vanilla cod = short and deep, salmon = long),
 * size, school size, spawn-egg colours and WHERE it lives (biome tags / biome keys). Entity types, spawn eggs and buckets,
 * attributes, spawn rules, renderers, biome spawns and bucket datagen all loop over {@link #ALL}, so a new fish is one line here
 * plus its texture files ({@code textures/entity/fish/<name>.png}, {@code textures/item/<name>_bucket.png}, a spawn-egg model and a loot table).
 */
public final class NTFish {
    private NTFish() {}

    public static final class Species {
        public final String name;
        public final boolean salmonBody;
        public final float width, height, scale;
        public final double health;
        public final int school;
        public final int egg1, egg2;
        public final int weight, min, max;
        public final List<Function<HolderGetter<Biome>, HolderSet<Biome>>> where;
        public DeferredHolder<EntityType<?>, EntityType<NTFishEntity>> type;
        public DeferredItem<DeferredSpawnEggItem> egg;
        public DeferredItem<Item> bucket;

        Species(String name, boolean salmonBody, float width, float height, float scale, double health, int school, int egg1, int egg2,
                int weight, int min, int max, List<Function<HolderGetter<Biome>, HolderSet<Biome>>> where) {
            this.name = name; this.salmonBody = salmonBody; this.width = width; this.height = height; this.scale = scale;
            this.health = health; this.school = school; this.egg1 = egg1; this.egg2 = egg2;
            this.weight = weight; this.min = min; this.max = max; this.where = where;
        }
    }

    public static final List<Species> ALL = new ArrayList<>();

    private static Function<HolderGetter<Biome>, HolderSet<Biome>> tag(TagKey<Biome> tag) {
        return getter -> getter.getOrThrow(tag);
    }

    @SafeVarargs
    private static Function<HolderGetter<Biome>, HolderSet<Biome>> keys(ResourceKey<Biome>... keys) {
        return getter -> HolderSet.direct(java.util.Arrays.stream(keys).map(getter::getOrThrow).toList());
    }

    @SafeVarargs
    private static void add(String name, boolean salmon, float w, float h, float scale, double health, int school, int egg1, int egg2,
                            int weight, int min, int max, Function<HolderGetter<Biome>, HolderSet<Biome>>... where) {
        ALL.add(new Species(name, salmon, w, h, scale, health, school, egg1, egg2, weight, min, max, List.of(where)));
    }

    static {
        // ---- freshwater, by region ----
        add("trout", true, 0.34F, 0.24F, 0.85F, 4, 5, 0x6C7F4A, 0xD7849A, 9, 2, 4,
                tag(BiomeTags.IS_RIVER), tag(BiomeTags.IS_TAIGA),
                keys(NTBiomes.FJORD_COAST, NTBiomes.MELTWATER_BASIN, NTBiomes.APPALACHIAN_HIGHLANDS,
                        NTBiomes.ADIRONDACK_HIGHLANDS, NTBiomes.SILVERBIRCH_TAIGA, NTBiomes.AUTUMNAL_TAIGA, NTBiomes.ANDEAN_HILLS));
        add("steelhead", true, 0.42F, 0.3F, 1.1F, 6, 2, 0x7E8C94, 0xD66A7C, 9, 1, 3,
                keys(NTBiomes.FJORD_COAST, NTBiomes.ALDER_CARR, NTBiomes.COASTAL_CHAPARRAL));
        add("arctic_char", true, 0.31F, 0.22F, 0.9F, 5, 4, 0x4E6272, 0xF0894A, 8, 2, 4,
                keys(Biomes.SNOWY_TAIGA, Biomes.SNOWY_PLAINS, Biomes.FROZEN_RIVER, Biomes.GROVE, Biomes.SNOWY_SLOPES,
                        NTBiomes.MELTWATER_BASIN, NTBiomes.LARCH_MUSKEG, NTBiomes.FJORD_COAST));
        add("bass", false, 0.31F, 0.22F, 1.25F, 6, 2, 0x5B6E3A, 0xCFC98A, 8, 1, 3,
                tag(BiomeTags.IS_FOREST),
                keys(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.SWAMP, NTBiomes.OZARK_FOREST, NTBiomes.WILLOW_BOTTOMLAND,
                        NTBiomes.PIEDMONT, NTBiomes.ROYAL_FOREST, NTBiomes.PRAIRIE_SCRUB));
        add("catfish", false, 0.39F, 0.28F, 1.3F, 8, 1, 0x6B5B45, 0xC9BFA4, 8, 1, 2,
                keys(Biomes.SWAMP, Biomes.MANGROVE_SWAMP, Biomes.RIVER, NTBiomes.CYPRESS_FEN, NTBiomes.MIRROR_MIRE,
                        NTBiomes.WILLOW_BOTTOMLAND, NTBiomes.MIOMBO_WOODLAND, NTBiomes.ALDER_CARR),
                tag(BiomeTags.IS_JUNGLE));
        add("gar", true, 0.45F, 0.32F, 1.45F, 8, 1, 0x4F5B3A, 0xC8B97A, 6, 1, 1,
                keys(Biomes.SWAMP, Biomes.MANGROVE_SWAMP, NTBiomes.CYPRESS_FEN, NTBiomes.MIRROR_MIRE, NTBiomes.WILLOW_BOTTOMLAND));
        add("carp", false, 0.34F, 0.24F, 1.3F, 6, 3, 0x9A7A3A, 0xD9B44A, 7, 2, 4,
                tag(BiomeTags.IS_RIVER),
                keys(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW, NTBiomes.ROYAL_FOREST, NTBiomes.PRAIRIE_SCRUB,
                        NTBiomes.MYRTLE_FIELDS, NTBiomes.PIEDMONT, NTBiomes.THAW_MEADOWS));
        add("koi", false, 0.25F, 0.18F, 1.0F, 4, 4, 0xF1EEE6, 0xE2552B, 9, 2, 4,
                keys(NTBiomes.KARST_JUNGLE, NTBiomes.MONSOON_FOREST, NTBiomes.ROYAL_FOREST, Biomes.CHERRY_GROVE, Biomes.BAMBOO_JUNGLE));
        add("snakehead", true, 0.39F, 0.28F, 1.15F, 6, 1, 0x4A5238, 0xB0A06A, 7, 1, 2,
                keys(NTBiomes.KARST_JUNGLE, NTBiomes.MONSOON_FOREST, Biomes.MANGROVE_SWAMP, Biomes.SWAMP));
        add("piranha", false, 0.2F, 0.15F, 0.85F, 3, 8, 0x5E6B72, 0xC8302A, 9, 4, 8,
                keys(NTBiomes.RAINFOREST), tag(BiomeTags.IS_JUNGLE));
        add("neon_tetra", false, 0.2F, 0.15F, 0.45F, 1, 14, 0x2E7FE0, 0xE0392E, 10, 8, 14,
                keys(NTBiomes.RAINFOREST), tag(BiomeTags.IS_JUNGLE));
        add("tilapia", false, 0.25F, 0.18F, 1.0F, 4, 5, 0x8A9096, 0xD9A24C, 9, 2, 5,
                keys(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA, NTBiomes.MIOMBO_WOODLAND, NTBiomes.SAHEL,
                        NTBiomes.RIVERINE_OASIS));
        add("pupfish", false, 0.2F, 0.15F, 0.5F, 1, 8, 0x4D7CC9, 0xE8D45A, 9, 4, 8,
                keys(NTBiomes.RIVERINE_OASIS, Biomes.DESERT, NTBiomes.AMBER_SANDS, NTBiomes.JOSHUA_TREE_MESA));
        add("sturgeon", true, 0.51F, 0.36F, 2.0F, 14, 1, 0x5B6269, 0xC9C2AE, 3, 1, 1,
                tag(BiomeTags.IS_RIVER), keys(NTBiomes.FJORD_COAST));
        // ---- the sea ----
        add("tuna", true, 0.45F, 0.32F, 1.6F, 12, 4, 0x2D4766, 0xC8D2DA, 8, 1, 3,
                keys(Biomes.OCEAN, Biomes.DEEP_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.WARM_OCEAN));
        add("mackerel", true, 0.28F, 0.2F, 0.8F, 3, 12, 0x3E7D78, 0xD6DEDC, 10, 6, 12,
                keys(Biomes.COLD_OCEAN, Biomes.DEEP_COLD_OCEAN, Biomes.OCEAN, Biomes.DEEP_OCEAN, NTBiomes.FJORD_COAST));
        add("herring", false, 0.23F, 0.16F, 0.7F, 2, 14, 0x6C8DA8, 0xE4EAEE, 12, 8, 14,
                keys(Biomes.COLD_OCEAN, Biomes.DEEP_COLD_OCEAN, Biomes.FROZEN_OCEAN, Biomes.DEEP_FROZEN_OCEAN, NTBiomes.FJORD_COAST));
        add("grouper", false, 0.37F, 0.26F, 1.5F, 12, 1, 0x7A5B3A, 0xC9B48A, 5, 1, 1,
                keys(Biomes.WARM_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN));
        add("blue_tang", false, 0.2F, 0.15F, 0.75F, 3, 5, 0x1F57C9, 0xF2D13A, 10, 3, 6,
                keys(Biomes.WARM_OCEAN, Biomes.LUKEWARM_OCEAN));
        add("angelfish", false, 0.2F, 0.15F, 0.75F, 3, 3, 0xE4C84A, 0x2B2B2B, 8, 2, 4,
                keys(Biomes.WARM_OCEAN));
        add("mahi_mahi", true, 0.42F, 0.3F, 1.35F, 8, 3, 0x2F9E8C, 0xE8C83A, 6, 1, 3,
                keys(Biomes.WARM_OCEAN, Biomes.LUKEWARM_OCEAN));
        add("swordfish", true, 0.56F, 0.4F, 2.1F, 16, 1, 0x34506E, 0xAEB9C4, 3, 1, 1,
                keys(Biomes.DEEP_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN));
    }

    private static boolean entitiesDone, itemsDone;

    /** Called from NTEntities.register (before the registry is attached to the mod bus). */
    public static void registerEntities() {
        if (entitiesDone) return;
        entitiesDone = true;
        for (Species s : ALL) {
            s.type = NTEntities.fish(s.name, b -> b.sized(s.width, s.height).eyeHeight(s.height / 2.0F));
        }
    }

    /** Called from NTItems.register (before the registry is attached to the mod bus). */
    public static void registerItems() {
        registerEntities();
        if (itemsDone) return;
        itemsDone = true;
        for (Species s : ALL) {
            s.egg = NTItems.spawnEgg(s.name + "_spawn_egg", s.type, s.egg1, s.egg2);
            s.bucket = NTItems.fishBucket(s.name + "_bucket", s.type);
        }
    }

    public static Species of(EntityType<?> type) {
        for (Species s : ALL) {
            if (s.type != null && s.type.get() == type) return s;
        }
        return null;
    }

    /** Biome spawns: every species is added to its own biomes (and only those), so the water of each biome has its own fish. */
    public static void registerSpawns(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes) {
        for (Species s : ALL) {
            int i = 0;
            for (Function<HolderGetter<Biome>, HolderSet<Biome>> where : s.where) {
                context.register(NTBiomeModifiers.registerKey("fish_" + s.name + "_" + i++),
                        new BiomeModifiers.AddSpawnsBiomeModifier(where.apply(biomes), List.of(
                                new MobSpawnSettings.SpawnerData(s.type.get(), s.weight, s.min, s.max))));
            }
        }
    }
}
