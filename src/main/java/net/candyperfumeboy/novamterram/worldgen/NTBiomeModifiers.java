package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomeTags;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Set;

/**
 * NTBiomeModifiers
 * * Handles the injection of custom features into both vanilla and modded biomes.
 * This class is the "Glue" that connects your PlacedFeatures to the world.
 */
public class NTBiomeModifiers {

    // --- ORE MODIFIERS ---
    public static final ResourceKey<BiomeModifier> ADD_LIGNITE_ORE = registerKey("add_lignite_ore");
    public static final ResourceKey<BiomeModifier> ADD_NETHER_LIGNITE_ORE = registerKey("add_nether_lignite_ore");
    public static final ResourceKey<BiomeModifier> ADD_END_LIGNITE_ORE = registerKey("add_end_lignite_ore");

    // --- GEOLOGY ---
    // The names matter: modifiers are applied in alphabetical order, and keeping every biome's feature list in the same
    // order (rocks first, then the gems inside them, then gems in plain stone) avoids "feature order cycle" errors.
    public static final ResourceKey<BiomeModifier> ROCK_PURE_REGIONS = registerKey("rock_09_pure_regions");
    public static final ResourceKey<BiomeModifier> ROCK_MARBLE = registerKey("rock_00_marble");
    public static final ResourceKey<BiomeModifier> ROCK_LIMESTONE = registerKey("rock_01_limestone");
    public static final ResourceKey<BiomeModifier> ROCK_SLATE = registerKey("rock_02_slate");
    public static final ResourceKey<BiomeModifier> ROCK_SERPENTINITE = registerKey("rock_03_serpentinite");
    // Rhyolite, gneiss and travertine (names keep them in the same order in every biome)
    public static final ResourceKey<BiomeModifier> ROCK_RHYOLITE = registerKey("rock_04_rhyolite");
    public static final ResourceKey<BiomeModifier> ROCK_GNEISS = registerKey("rock_05_gneiss");
    public static final ResourceKey<BiomeModifier> ROCK_TRAVERTINE = registerKey("rock_06_travertine");

    // --- FOREST & FLOWER FOREST REVAMP ---
    public static final ResourceKey<BiomeModifier> FOREST_VISION_CLEANUP = registerKey("00_forest_vision_cleanup");
    public static final ResourceKey<BiomeModifier> APPLY_FOREST_VISION = registerKey("01_apply_forest_vision");
    public static final ResourceKey<BiomeModifier> APPLY_FLOWER_FOREST_VISION = registerKey("apply_flower_forest_vision");
    public static final ResourceKey<BiomeModifier> ADD_FOREST_CLEARINGS = registerKey("add_forest_clearings");
    public static final ResourceKey<BiomeModifier> ADD_FOREST_UNDERGROWTH = registerKey("add_forest_undergrowth");
    public static final ResourceKey<BiomeModifier> ADD_FLOWER_MEADOWS = registerKey("add_flower_meadows");
    public static final ResourceKey<BiomeModifier> ADD_FOREST_LOGS = registerKey("add_forest_logs");
    public static final ResourceKey<BiomeModifier> ADD_FOREST_BOULDERS = registerKey("add_forest_boulders");

    // --- SONGBIRDS AND BROWN BEARS IN VANILLA BIOMES ---
    public static final ResourceKey<BiomeModifier> SONGBIRDS_WOODLAND = registerKey("songbirds_woodland");
    public static final ResourceKey<BiomeModifier> SONGBIRDS_DARK_FOREST = registerKey("songbirds_dark_forest");
    public static final ResourceKey<BiomeModifier> SONGBIRDS_PLAINS = registerKey("songbirds_plains");
    public static final ResourceKey<BiomeModifier> SONGBIRDS_COLD = registerKey("songbirds_cold");
    public static final ResourceKey<BiomeModifier> SONGBIRDS_TAIGA = registerKey("songbirds_taiga");
    public static final ResourceKey<BiomeModifier> SONGBIRDS_JUNGLE = registerKey("songbirds_jungle");
    public static final ResourceKey<BiomeModifier> SONGBIRDS_SAVANNA = registerKey("songbirds_savanna");
    public static final ResourceKey<BiomeModifier> SONGBIRDS_WETLAND = registerKey("songbirds_wetland");
    public static final ResourceKey<BiomeModifier> BEARS_TAIGA = registerKey("brown_bears_taiga");
    public static final ResourceKey<BiomeModifier> BEARS_FOREST = registerKey("brown_bears_forest");
    public static final ResourceKey<BiomeModifier> BEARS_HIGHLAND = registerKey("brown_bears_highland");
    public static final ResourceKey<BiomeModifier> SEALS_COLD_SHORES = registerKey("seals_cold_shores");
    public static final ResourceKey<BiomeModifier> GOATS_HIGHLANDS = registerKey("goats_highlands");
    public static final ResourceKey<BiomeModifier> LLAMAS_UPLANDS = registerKey("llamas_uplands");
    public static final ResourceKey<BiomeModifier> CAMELS_DRY_LANDS = registerKey("camels_dry_lands");
    public static final ResourceKey<BiomeModifier> HORSES_OPEN_LANDS = registerKey("horses_open_lands");
    public static final ResourceKey<BiomeModifier> DONKEYS_DRY_LANDS = registerKey("donkeys_dry_lands");
    public static final ResourceKey<BiomeModifier> GOATS_PEAKS = registerKey("goats_peaks");
    public static final ResourceKey<BiomeModifier> GOATS_FJORD_KARST = registerKey("goats_fjord_karst");


    // --- RIVERS, MYRTLE FIELDS, ROYAL FOREST ---
    public static final ResourceKey<BiomeModifier> RIVER_POOLS_KELP = registerKey("river_00_pools_kelp");
    public static final ResourceKey<BiomeModifier> RIVER_LILY_PADS = registerKey("river_01_lily_pads");
    public static final ResourceKey<BiomeModifier> RIVER_BANK_CANE = registerKey("river_02_bank_cane");
    public static final ResourceKey<BiomeModifier> RIVER_BANK_REEDS = registerKey("river_03_bank_reeds");
    public static final ResourceKey<BiomeModifier> RIVER_BANK_FERNS = registerKey("river_04_bank_ferns");
    public static final ResourceKey<BiomeModifier> RIVER_FISH = registerKey("river_05_fish");
    public static final ResourceKey<BiomeModifier> MYRTLE_PONDS = registerKey("myrtle_00_ponds");
    public static final ResourceKey<BiomeModifier> MYRTLE_VEGETATION = registerKey("myrtle_01_veg");
    public static final ResourceKey<BiomeModifier> MYRTLE_LIVESTOCK = registerKey("myrtle_02_livestock");
    public static final ResourceKey<BiomeModifier> ROYAL_PONDS = registerKey("royal_00_ponds");
    public static final ResourceKey<BiomeModifier> ROYAL_SPRINGS_MOD = registerKey("royal_01_springs");
    public static final ResourceKey<BiomeModifier> ROYAL_ROCKS = registerKey("royal_02_rocks");
    public static final ResourceKey<BiomeModifier> ROYAL_VEGETATION = registerKey("royal_03_veg");
    public static final ResourceKey<BiomeModifier> PLAINS_VEGETATION = registerKey("plains_01_veg");
    public static final ResourceKey<BiomeModifier> PLAINS_PONDS = registerKey("plains_02_ponds");
    public static final ResourceKey<BiomeModifier> PLAINS_ROCKS = registerKey("plains_03_rocks");

    //BIRCH FOREST
    public static final ResourceKey<BiomeModifier> BIRCH_VISION_CLEANUP = registerKey("birch_forest_cleanup");
    public static final ResourceKey<BiomeModifier> APPLY_BIRCH_VISION = registerKey("apply_birch_vision");
    public static final ResourceKey<BiomeModifier> APPLY_OLD_BIRCH_VISION = registerKey("apply_old_birch_vision");
    public static final ResourceKey<BiomeModifier> ADD_WOODLAND_DETAILS = registerKey("add_woodland_details");
    public static final ResourceKey<BiomeModifier> ADD_WOODLAND_RINGS = registerKey("add_woodland_rings");
    public static final ResourceKey<BiomeModifier> ADD_WOODLAND_STREAMS = registerKey("add_woodland_streams");
    public static final ResourceKey<BiomeModifier> ADD_WOODLAND_ARCHES = registerKey("add_woodland_arches");
    public static final ResourceKey<BiomeModifier> ADD_FLOWER_ARCHES = registerKey("add_flower_arches");
    public static final ResourceKey<BiomeModifier> ADD_FLOWER_APIARIES = registerKey("add_flower_apiaries");
    public static final ResourceKey<BiomeModifier> ADD_RARE_APIARIES = registerKey("add_rare_apiaries");
    // These three have "zy" and "zz" names on purpose: modifiers run in name order, and the golden trees must be
    // planted after the normal trees, and the leaf litter after the golden trees (it only appears under yellow leaves).
    public static final ResourceKey<BiomeModifier> GOLDEN_LEAF_LITTER = registerKey("zz_golden_leaf_litter");
    public static final ResourceKey<BiomeModifier> ADD_BIRCH_VARIETY = registerKey("add_birch_variety");
    public static final ResourceKey<BiomeModifier> ADD_OLD_BIRCH_UNDERGROWTH = registerKey("add_old_birch_undergrowth");
    public static final ResourceKey<BiomeModifier> ADD_BIRCH_SHRUBS = registerKey("add_birch_shrubs");
    public static final ResourceKey<BiomeModifier> BIRCH_BAMBOO_GROVES = registerKey("add_birch_bamboo");
    public static final ResourceKey<BiomeModifier> ADD_BIRCH_GEOLOGY = registerKey("add_birch_geology");
    public static final ResourceKey<BiomeModifier> ADD_SILVER_UNDERGROWTH = registerKey("add_silver_undergrowth");

    // --- FLOWER FOREST EXCLUSIVES ---
    public static final ResourceKey<BiomeModifier> ADD_ANCIENT_OAK_FLOWER_FOREST = registerKey("add_ancient_oak_flower_forest");
    public static final ResourceKey<BiomeModifier> ADD_ENCHANTED_FLORA_FEATURES = registerKey("add_enchanted_flora_features");
    public static final ResourceKey<BiomeModifier> ADD_MAGICAL_GEOLOGY = registerKey("add_magical_geology");
    public static final ResourceKey<BiomeModifier> ADD_GOLDEN_ASPEN_BIRCH = registerKey("add_golden_aspen_birch");
    public static final ResourceKey<BiomeModifier> ADD_FOREST_SHRUBS = registerKey("add_forest_shrubs");
    public static final ResourceKey<BiomeModifier> ADD_FOREST_GRASS = registerKey("add_silver_grass");

    public static void bootstrap(BootstrapContext<BiomeModifier> context) {
        var placedFeatures = context.lookup(Registries.PLACED_FEATURE);
        var biomes = context.lookup(Registries.BIOME);

        registerOreModifiers(context, biomes, placedFeatures);
        registerVanillaSpawns(context, biomes);

        // Golden aspens grow in loose stands among the birches of vanilla birch forests
        context.register(ADD_GOLDEN_ASPEN_BIRCH, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.BIRCH_FOREST), biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                HolderSet.direct(placedFeatures.getOrThrow(NTPlacedFeatures.GOLDEN_ASPEN_BIRCH_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        registerForestRevampModifiers(context, biomes, placedFeatures);
        registerFlowerForestExclusives(context, biomes, placedFeatures);
        registerBirchRevampModifiers(context, biomes, placedFeatures);
        registerGeologyModifiers(context, biomes, placedFeatures);
        NTGeologyWorldgen.modifiers(context);
        registerRiverAndMeadowModifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.SparseJungleJacaranda.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.SavannaRevamp.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.DesertRevamp.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.TaigaRevamp.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.GloomRevamp.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.BurrowFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.Landmarks.modifiers(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.SparseJungleOverhaul.modifiers(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.JungleOverhaul.modifiers(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.RainforestOverhaul.modifiers(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.KarstOverhaul.modifiers(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.ShoreFlora.modifiers(context);

    }

    private static void registerOreModifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        context.register(ADD_LIGNITE_ORE, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.LIGNITE_ORE_PLACED_KEY)),
                GenerationStep.Decoration.UNDERGROUND_ORES));

        context.register(ADD_NETHER_LIGNITE_ORE, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_NETHER),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.NETHER_LIGNITE_ORE_PLACED_KEY)),
                GenerationStep.Decoration.UNDERGROUND_ORES));

        context.register(ADD_END_LIGNITE_ORE, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_END),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.END_LIGNITE_ORE_PLACED_KEY)),
                GenerationStep.Decoration.UNDERGROUND_ORES));
    }

    /** Songbirds and brown bears also live in vanilla woodland. Songbird and bear colours follow the biome (see SongbirdColor and BrownBearEntity). */
    private static void registerVanillaSpawns(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes) {
        songbirds(context, biomes, SONGBIRDS_WOODLAND, 10, 4,
                Biomes.FOREST, Biomes.FLOWER_FOREST, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST,
                Biomes.WINDSWEPT_FOREST, Biomes.CHERRY_GROVE, Biomes.MEADOW);
        songbirds(context, biomes, SONGBIRDS_DARK_FOREST, 4, 3, Biomes.DARK_FOREST);
        songbirds(context, biomes, SONGBIRDS_PLAINS, 6, 4, Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS);
        songbirds(context, biomes, SONGBIRDS_COLD, 4, 3, Biomes.SNOWY_PLAINS, Biomes.GROVE);
        songbirds(context, biomes, SONGBIRDS_TAIGA, 8, 4, Biomes.TAIGA, Biomes.SNOWY_TAIGA,
                Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA);
        songbirds(context, biomes, SONGBIRDS_JUNGLE, 8, 4, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE);
        songbirds(context, biomes, SONGBIRDS_SAVANNA, 5, 3, Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA);
        songbirds(context, biomes, SONGBIRDS_WETLAND, 5, 3, Biomes.SWAMP, Biomes.MANGROVE_SWAMP);

        // Brown bears: rare, alone or with a cub
        bears(context, biomes, BEARS_TAIGA, 6, Biomes.TAIGA, Biomes.SNOWY_TAIGA,
                Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA);
        bears(context, biomes, BEARS_FOREST, 4, Biomes.FOREST, Biomes.BIRCH_FOREST,
                Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.DARK_FOREST);
        bears(context, biomes, BEARS_HIGHLAND, 3, Biomes.WINDSWEPT_FOREST, Biomes.MEADOW, Biomes.GROVE);

        // Goat herds on our rocky highlands and moraines, llama herds on the dry uplands and prairie scrub
        context.register(GOATS_HIGHLANDS, new BiomeModifiers.AddSpawnsBiomeModifier(
                biomeSet(biomes, net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.ADIRONDACK_HIGHLANDS,
                        net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.MORAINE_HILLS,
                        net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.APPALACHIAN_HIGHLANDS),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.minecraft.world.entity.EntityType.GOAT, 6, 2, 4))));
        // big herds on the Andean heights, smaller ones on the fjord cliffs and the karst towers
        context.register(GOATS_PEAKS, new BiomeModifiers.AddSpawnsBiomeModifier(
                biomeSet(biomes, net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.ANDEAN_HILLS),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.minecraft.world.entity.EntityType.GOAT, 12, 3, 6))));
        context.register(GOATS_FJORD_KARST, new BiomeModifiers.AddSpawnsBiomeModifier(
                biomeSet(biomes, net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.FJORD_COAST,
                        net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.KARST_JUNGLE),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.minecraft.world.entity.EntityType.GOAT, 5, 2, 3))));
        context.register(LLAMAS_UPLANDS, new BiomeModifiers.AddSpawnsBiomeModifier(
                biomeSet(biomes, net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.MATORRAL_HILLS,
                        net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.PRAIRIE_SCRUB),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.minecraft.world.entity.EntityType.LLAMA, 5, 3, 5))));

        // wild camel herds in the vanilla deserts and badlands (our own dry biomes list camels in their own spawns)
        context.register(CAMELS_DRY_LANDS, new BiomeModifiers.AddSpawnsBiomeModifier(
                biomeSet(biomes, Biomes.DESERT, Biomes.BADLANDS, Biomes.ERODED_BADLANDS),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.minecraft.world.entity.EntityType.CAMEL, 4, 2, 4))));

        // wild cats outside the jungle (coats follow the biome, see NTOcelotEvents.pickVariant); the jungles keep vanilla's ocelots
        wildCats(context, biomes, "wild_cats_savanna", 3, 1, 2, Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA,
                Biomes.BADLANDS, Biomes.WOODED_BADLANDS, Biomes.ERODED_BADLANDS);
        wildCats(context, biomes, "wild_cats_desert", 1, 1, 1, Biomes.DESERT);
        wildCats(context, biomes, "wild_cats_cold", 2, 1, 1, Biomes.SNOWY_TAIGA, Biomes.SNOWY_SLOPES, Biomes.GROVE,
                Biomes.SNOWY_PLAINS, Biomes.WINDSWEPT_HILLS);
        wildCats(context, biomes, "wild_cats_woods", 1, 1, 1, Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA,
                Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.DARK_FOREST);
        wildCats(context, biomes, "wild_cats_wet", 2, 1, 1, Biomes.SWAMP, Biomes.MANGROVE_SWAMP);

        // wild horse herds on the prairie scrub and the matorral hills; feral donkeys on those hills and in the badlands
        context.register(HORSES_OPEN_LANDS, new BiomeModifiers.AddSpawnsBiomeModifier(
                biomeSet(biomes, net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.PRAIRIE_SCRUB,
                        net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.MATORRAL_HILLS),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.minecraft.world.entity.EntityType.HORSE, 6, 2, 5))));
        context.register(DONKEYS_DRY_LANDS, new BiomeModifiers.AddSpawnsBiomeModifier(
                biomeSet(biomes, net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.MATORRAL_HILLS,
                        Biomes.BADLANDS, Biomes.ERODED_BADLANDS),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.minecraft.world.entity.EntityType.DONKEY, 3, 1, 3))));

        // Sun bears in the jungles and the rainforest
        context.register(registerKey("sun_bears_jungles"), new BiomeModifiers.AddSpawnsBiomeModifier(
                biomeSet(biomes, Biomes.JUNGLE, Biomes.BAMBOO_JUNGLE, Biomes.SPARSE_JUNGLE,
                        net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.RAINFOREST,
                        net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.KARST_JUNGLE),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.candyperfumeboy.novamterram.entities.NTEntities.SUN_BEAR.get(), 5, 1, 2))));

        // Seals haul out on cold beaches and rocky shores (they also live in the Fjord Coast and Meltwater Basin)
        context.register(SEALS_COLD_SHORES, new BiomeModifiers.AddSpawnsBiomeModifier(
                biomeSet(biomes, Biomes.SNOWY_BEACH, Biomes.STONY_SHORE),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.candyperfumeboy.novamterram.entities.NTEntities.SEAL.get(), 4, 2, 5))));

        fishSpawns(context, biomes);
        net.candyperfumeboy.novamterram.entities.custom.fish.NTFish.registerSpawns(context, biomes);
    }

    /** Update 69: more fish. Our own fish plus extra weight for the vanilla ones; the spawn rules in NTEntityEvents keep each kind to the right water. */
    private static void fishSpawns(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes) {
        var overworld = biomes.getOrThrow(net.minecraft.tags.BiomeTags.IS_OVERWORLD);
        var ocean = biomes.getOrThrow(net.minecraft.tags.BiomeTags.IS_OCEAN);
        var river = biomes.getOrThrow(net.minecraft.tags.BiomeTags.IS_RIVER);
        // freshwater: every overworld biome, so rivers AND the ponds and lakes of every land biome have fish
        context.register(registerKey("fish_freshwater"), new BiomeModifiers.AddSpawnsBiomeModifier(overworld, java.util.List.of(
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.candyperfumeboy.novamterram.entities.NTEntities.PERCH.get(), 10, 3, 6),
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.candyperfumeboy.novamterram.entities.NTEntities.PIKE.get(), 6, 1, 2),
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.candyperfumeboy.novamterram.entities.NTEntities.ARAPAIMA.get(), 4, 1, 1),
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.minecraft.world.entity.EntityType.SALMON, 6, 1, 4))));
        context.register(registerKey("fish_ocean"), new BiomeModifiers.AddSpawnsBiomeModifier(ocean, java.util.List.of(
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.candyperfumeboy.novamterram.entities.NTEntities.SARDINE.get(), 14, 6, 12),
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.candyperfumeboy.novamterram.entities.NTEntities.CLOWNFISH.get(), 8, 2, 4),
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.minecraft.world.entity.EntityType.COD, 8, 3, 6))));
        // Wet forest wildlife: frogs around the ponds of the two rainforests, pandas in the Karst Jungle's bamboo-and-limestone country
        context.register(registerKey("wet_forest_frogs"), new BiomeModifiers.AddSpawnsBiomeModifier(
                biomeSet(biomes, net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.RAINFOREST,
                        net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.KARST_JUNGLE),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.minecraft.world.entity.EntityType.FROG, 8, 2, 4))));
        context.register(registerKey("karst_pandas"), new BiomeModifiers.AddSpawnsBiomeModifier(
                biomeSet(biomes, net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.KARST_JUNGLE),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.minecraft.world.entity.EntityType.PANDA, 3, 1, 2))));
        // Otters along the banks, and the coast for sea otters
        var forest = biomes.getOrThrow(net.minecraft.tags.BiomeTags.IS_FOREST);
        var taiga = biomes.getOrThrow(net.minecraft.tags.BiomeTags.IS_TAIGA);
        var jungle = biomes.getOrThrow(net.minecraft.tags.BiomeTags.IS_JUNGLE);
        for (var entry : java.util.Map.of("otters_forest", forest, "otters_taiga", taiga, "otters_jungle", jungle).entrySet()) {
            context.register(registerKey(entry.getKey()), new BiomeModifiers.AddSpawnsBiomeModifier(entry.getValue(), java.util.List.of(
                    new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.candyperfumeboy.novamterram.entities.NTEntities.OTTER.get(), 3, 2, 4))));
        }
        context.register(registerKey("otters_wet_lands"), new BiomeModifiers.AddSpawnsBiomeModifier(
                biomeSet(biomes, Biomes.SWAMP, Biomes.MANGROVE_SWAMP, Biomes.BEACH, Biomes.STONY_SHORE,
                        net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.RAINFOREST),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.candyperfumeboy.novamterram.entities.NTEntities.OTTER.get(), 5, 2, 4))));
        // Dolphins: bigger pods in the open and warm oceans (vanilla spawns 1-2), and the rare pink river dolphin
        context.register(registerKey("dolphin_pods"), new BiomeModifiers.AddSpawnsBiomeModifier(
                biomeSet(biomes, Biomes.OCEAN, Biomes.DEEP_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.WARM_OCEAN),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.minecraft.world.entity.EntityType.DOLPHIN, 6, 3, 6))));
        context.register(registerKey("river_dolphins"), new BiomeModifiers.AddSpawnsBiomeModifier(
                biomes.getOrThrow(net.minecraft.tags.BiomeTags.IS_OVERWORLD),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.candyperfumeboy.novamterram.entities.NTEntities.RIVER_DOLPHIN.get(), 1, 1, 3))));
        context.register(registerKey("fish_rivers_more"), new BiomeModifiers.AddSpawnsBiomeModifier(river, java.util.List.of(
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.candyperfumeboy.novamterram.entities.NTEntities.PERCH.get(), 10, 3, 6),
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.minecraft.world.entity.EntityType.SALMON, 8, 2, 5))));
    }

    @SafeVarargs
    private static void songbirds(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes,
                                  ResourceKey<BiomeModifier> key, int weight, int maxGroup, ResourceKey<Biome>... where) {
        context.register(key, new BiomeModifiers.AddSpawnsBiomeModifier(biomeSet(biomes, where),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.candyperfumeboy.novamterram.entities.NTEntities.SONGBIRD.get(), weight, 1, maxGroup))));
    }

    @SafeVarargs
    private static void bears(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes,
                              ResourceKey<BiomeModifier> key, int weight, ResourceKey<Biome>... where) {
        context.register(key, new BiomeModifiers.AddSpawnsBiomeModifier(biomeSet(biomes, where),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.candyperfumeboy.novamterram.entities.NTEntities.BROWN_BEAR.get(), weight, 1, 2))));
    }


    @SafeVarargs
    private static void wildCats(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, String name,
                                 int weight, int min, int max, ResourceKey<Biome>... where) {
        context.register(registerKey(name), new BiomeModifiers.AddSpawnsBiomeModifier(
                HolderSet.direct(java.util.Arrays.stream(where).map(biomes::getOrThrow).toList()),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.minecraft.world.entity.EntityType.OCELOT, weight, min, max))));
    }
    @SafeVarargs
    private static HolderSet<Biome> biomeSet(HolderGetter<Biome> biomes, ResourceKey<Biome>... keys) {
        return HolderSet.direct(java.util.Arrays.stream(keys).map(biomes::getOrThrow).toList());
    }

    private static void registerForestRevampModifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        // 1. Remove Vanilla Trees (Cleanup)
        context.register(FOREST_VISION_CLEANUP, new BiomeModifiers.RemoveFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FOREST), biomes.getOrThrow(Biomes.FLOWER_FOREST)),
                HolderSet.direct(
                        features.getOrThrow(VegetationPlacements.TREES_BIRCH_AND_OAK),
                        features.getOrThrow(VegetationPlacements.TREES_FLOWER_FOREST)
                ),
                Set.of(GenerationStep.Decoration.VEGETAL_DECORATION)
        ));

        // 2. Inject New Tall Oak Vision
        context.register(APPLY_FOREST_VISION, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.REVAMPED_FOREST_TREES_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));

        // Flower Forest has its own, sparser trees so its meadows stay open
        context.register(APPLY_FLOWER_FOREST_VISION, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FLOWER_FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.FLOWER_FOREST_TREES_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));

        // Grassy spots where the trees thin out (both biomes)
        context.register(ADD_FOREST_CLEARINGS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FOREST), biomes.getOrThrow(Biomes.FLOWER_FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.FOREST_CLEARING_GRASS_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));

        // Forest only: ferns, berry bushes and mushrooms under the canopy
        context.register(ADD_FOREST_UNDERGROWTH, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FOREST)),
                HolderSet.direct(
                        features.getOrThrow(NTPlacedFeatures.FOREST_FERNS_PLACED),
                        features.getOrThrow(NTPlacedFeatures.FOREST_BERRIES_PLACED),
                        features.getOrThrow(NTPlacedFeatures.FOREST_MUSHROOMS_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));

        // Flower Forest only: wildflower meadows in the open
        context.register(ADD_FLOWER_MEADOWS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FLOWER_FOREST)),
                HolderSet.direct(
                        features.getOrThrow(NTPlacedFeatures.FLOWER_MEADOW_PLACED),
                        features.getOrThrow(NTPlacedFeatures.FLOWER_MEADOW_TALL_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));


        context.register(ADD_FOREST_SHRUBS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(
                        biomes.getOrThrow(Biomes.FOREST),
                        biomes.getOrThrow(Biomes.FLOWER_FOREST)
                ),
                // This points to the PlacedFeature we just created
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.FOREST_SHRUBS_PLACED)),

                // Decoration step for small ground plants
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));

        context.register(ADD_FOREST_GRASS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(
                        biomes.getOrThrow(Biomes.FOREST),
                        biomes.getOrThrow(Biomes.FLOWER_FOREST)
                ),
                // This points to the PlacedFeature we just created
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.BLUE_GROVE_GRASS_PLACED)),

                // Decoration step for small ground plants
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));
        // (The big rooted dirt patches that used to be added here were removed: they looked out of place.
        //  Small coarse and rooted dirt patches now come from the surface rules instead.)
        context.register(ADD_FOREST_LOGS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.FOREST_FALLEN_LOG_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));
        context.register(ADD_FOREST_BOULDERS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.FOREST_BOULDER_PLACED)),
                GenerationStep.Decoration.LOCAL_MODIFICATIONS
        ));
    }
    private static void registerBirchRevampModifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        // 1. Remove Vanilla Birch Trees
        context.register(BIRCH_VISION_CLEANUP, new BiomeModifiers.RemoveFeaturesBiomeModifier(
                HolderSet.direct(
                        biomes.getOrThrow(Biomes.BIRCH_FOREST),
                        biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)
                ),
                HolderSet.direct(
                        features.getOrThrow(VegetationPlacements.TREES_BIRCH),
                        // This targets the taller "Old Growth" variants specifically
                        features.getOrThrow(VegetationPlacements.BIRCH_TALL)

                ),
                Set.of(GenerationStep.Decoration.VEGETAL_DECORATION)
        ));

        // 2. Apply Custom Tall Birches
        context.register(APPLY_BIRCH_VISION, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.BIRCH_FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.BIRCH_FOREST_TREES_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));
        context.register(APPLY_OLD_BIRCH_VISION, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.OLD_BIRCH_TREES_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));

        // Both: grassy glades where the trees thin out, and the odd fallen birch log
        context.register(ADD_BIRCH_VARIETY, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.BIRCH_FOREST), biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                HolderSet.direct(
                        features.getOrThrow(NTPlacedFeatures.FOREST_CLEARING_GRASS_PLACED),
                        features.getOrThrow(NTPlacedFeatures.FOREST_FALLEN_LOG_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));

        // Hollow logs, stumps and ponds in all four woodland biomes
        context.register(ADD_WOODLAND_DETAILS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FOREST), biomes.getOrThrow(Biomes.FLOWER_FOREST),
                        biomes.getOrThrow(Biomes.BIRCH_FOREST), biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                HolderSet.direct(
                        features.getOrThrow(NTPlacedFeatures.FOREST_HOLLOW_LOG_PLACED),
                        features.getOrThrow(NTPlacedFeatures.FOREST_STUMP_PLACED),
                        features.getOrThrow(NTPlacedFeatures.FOREST_POND_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));

        // Mushroom fairy rings (not in Flower Forest, which has its own flower rings)
        context.register(ADD_WOODLAND_RINGS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FOREST), biomes.getOrThrow(Biomes.BIRCH_FOREST),
                        biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.FOREST_RING_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));

        // Small winding streams in all four woodland biomes
        context.register(ADD_WOODLAND_STREAMS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FOREST), biomes.getOrThrow(Biomes.FLOWER_FOREST),
                        biomes.getOrThrow(Biomes.BIRCH_FOREST), biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.FOREST_STREAM_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));

        // Flower arches: fairly common in Flower Forest, a rare find elsewhere
        context.register(ADD_FLOWER_ARCHES, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FLOWER_FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.FOREST_ARCH_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));
        context.register(ADD_WOODLAND_ARCHES, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FOREST), biomes.getOrThrow(Biomes.BIRCH_FOREST),
                        biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.FOREST_ARCH_RARE_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));

        // Bee-keeper's meadows: common in Flower Forest, a rare find elsewhere
        context.register(ADD_FLOWER_APIARIES, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FLOWER_FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.FOREST_APIARY_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));
        context.register(ADD_RARE_APIARIES, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FOREST), biomes.getOrThrow(Biomes.BIRCH_FOREST),
                        biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.FOREST_APIARY_RARE_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));

        // (No yellow autumnal birch stands any more: the golden aspens already supply the yellow, so only the fallen leaves remain.)
        context.register(GOLDEN_LEAF_LITTER, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.BIRCH_FOREST), biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.GOLDEN_LEAF_PILE_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));

        // Old Growth only: ferns and mushrooms in the deep shade
        context.register(ADD_OLD_BIRCH_UNDERGROWTH, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                HolderSet.direct(
                        features.getOrThrow(NTPlacedFeatures.FOREST_FERNS_PLACED),
                        features.getOrThrow(NTPlacedFeatures.FOREST_MUSHROOMS_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));
        // 3. Add Tiny Birch Shrubs
        context.register(ADD_BIRCH_SHRUBS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.BIRCH_FOREST), biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.BIRCH_SHRUBS_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));

        context.register(BIRCH_BAMBOO_GROVES, new BiomeModifiers.AddFeaturesBiomeModifier(
                // Targeting the Old Growth variant specifically for that "Ancient" feel
                HolderSet.direct(biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                HolderSet.direct(
                        // Using the vanilla Bamboo placement but wrapped in our rarity
                        features.getOrThrow(NTPlacedFeatures.TALL_HIGHLAND_BAMBOO_PLACED)
                ),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));
        // 4. Silver Undergrowth (Ferns, Flowers, and Dirt Patches)
        context.register(ADD_SILVER_UNDERGROWTH, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.BIRCH_FOREST), biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                HolderSet.direct(
                        features.getOrThrow(NTPlacedFeatures.SILVER_FOREST_FLOWERS_PLACED),
                        features.getOrThrow(NTPlacedFeatures.BLUE_GROVE_GRASS_PLACED),

                        features.getOrThrow(NTPlacedFeatures.SILVER_SAGE_PLACED)
                ),
                GenerationStep.Decoration.VEGETAL_DECORATION
        ));
        // Magical Geology (Boulders & Mossy Diorite)
        context.register(ADD_BIRCH_GEOLOGY, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                HolderSet.direct(
                        features.getOrThrow(NTPlacedFeatures.MOSSY_BOULDER_PLACED)
                ),
                GenerationStep.Decoration.LOCAL_MODIFICATIONS));
    }
    private static void registerGeologyModifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        HolderSet<Biome> marble = biomes.getOrThrow(NTBiomeTags.HAS_MARBLE);
        HolderSet<Biome> limestone = biomes.getOrThrow(NTBiomeTags.HAS_LIMESTONE);
        HolderSet<Biome> slate = biomes.getOrThrow(NTBiomeTags.HAS_SLATE);
        HolderSet<Biome> serpentinite = biomes.getOrThrow(NTBiomeTags.HAS_SERPENTINITE);
        HolderSet<Biome> rhyolite = biomes.getOrThrow(NTBiomeTags.HAS_RHYOLITE);
        HolderSet<Biome> gneiss = biomes.getOrThrow(NTBiomeTags.HAS_GNEISS);
        HolderSet<Biome> travertine = biomes.getOrThrow(NTBiomeTags.HAS_TRAVERTINE);

        // Where a rock is the whole ground (see NTSurfaceRules.deepRock), vanilla's filler blobs of granite, diorite
        // and andesite would be carved out of it (they replace anything in STONE_ORE_REPLACEABLES, which our rocks
        // have to be in so that real ores can generate). Real ores (coal, iron, copper, gold, redstone, lapis, diamond,
        // emerald) and modded ores are left alone: they still generate in the rock.
        context.register(ROCK_PURE_REGIONS, new BiomeModifiers.RemoveFeaturesBiomeModifier(
                biomeSet(biomes, NTBiomes.AEGEAN, NTBiomes.MAQUIS, NTBiomes.OZARK_FOREST, NTBiomes.BLUE_GROVE,
                        NTBiomes.CLOUD_FOREST, NTBiomes.SAFFRON_GROVE, NTBiomes.HEATH),
                HolderSet.direct(
                        features.getOrThrow(net.minecraft.data.worldgen.placement.OrePlacements.ORE_GRANITE_UPPER),
                        features.getOrThrow(net.minecraft.data.worldgen.placement.OrePlacements.ORE_GRANITE_LOWER),
                        features.getOrThrow(net.minecraft.data.worldgen.placement.OrePlacements.ORE_DIORITE_UPPER),
                        features.getOrThrow(net.minecraft.data.worldgen.placement.OrePlacements.ORE_DIORITE_LOWER),
                        features.getOrThrow(net.minecraft.data.worldgen.placement.OrePlacements.ORE_ANDESITE_UPPER),
                        features.getOrThrow(net.minecraft.data.worldgen.placement.OrePlacements.ORE_ANDESITE_LOWER)),
                Set.of(GenerationStep.Decoration.UNDERGROUND_ORES)));

        // Rock bodies
        undergroundOre(context, features, ROCK_MARBLE, marble, NTPlacedFeatures.MARBLE_ROCK_PLACED);
        undergroundOre(context, features, ROCK_LIMESTONE, limestone, NTPlacedFeatures.LIMESTONE_ROCK_PLACED);
        undergroundOre(context, features, ROCK_SLATE, slate, NTPlacedFeatures.SLATE_ROCK_PLACED);
        undergroundOre(context, features, ROCK_SERPENTINITE, serpentinite, NTPlacedFeatures.SERPENTINITE_ROCK_PLACED);

        // Gems inside their host rock (same biomes as the rock)

        // Rhyolite, gneiss and travertine, with their gems
        undergroundOre(context, features, ROCK_RHYOLITE, rhyolite, NTPlacedFeatures.RHYOLITE_ROCK_PLACED);
        undergroundOre(context, features, ROCK_GNEISS, gneiss, NTPlacedFeatures.GNEISS_ROCK_PLACED);
        undergroundOre(context, features, ROCK_TRAVERTINE, travertine, NTPlacedFeatures.TRAVERTINE_ROCK_PLACED);

        // Rarer gems in plain stone
    }

    private static void undergroundOre(BootstrapContext<BiomeModifier> context, HolderGetter<PlacedFeature> features,
                                       ResourceKey<BiomeModifier> key, HolderSet<Biome> biomes, ResourceKey<PlacedFeature> feature) {
        context.register(key, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes,
                HolderSet.direct(features.getOrThrow(feature)),
                GenerationStep.Decoration.UNDERGROUND_ORES));
    }

    private static void registerFlowerForestExclusives(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        // Double-Density Ancient Oaks for Flower Forests
        context.register(ADD_ANCIENT_OAK_FLOWER_FOREST, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FLOWER_FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.RARE_ANCIENT_OAK_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION));

        // Enchanted Flora (Fairy Rings)
        context.register(ADD_ENCHANTED_FLORA_FEATURES, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FLOWER_FOREST)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.FLORAL_FAIRY_RING_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION));


        // Magical Geology (Boulders & Mossy Diorite)
        context.register(ADD_MAGICAL_GEOLOGY, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FLOWER_FOREST)),
                HolderSet.direct(
                        features.getOrThrow(NTPlacedFeatures.DIORITE_MAGICAL_ROCK_PLACED),
                        features.getOrThrow(NTPlacedFeatures.MOSSY_BOULDER_PLACED)
                ),
                GenerationStep.Decoration.LOCAL_MODIFICATIONS));
    }

    @SafeVarargs
    private static HolderSet<PlacedFeature> placed(HolderGetter<PlacedFeature> features, ResourceKey<PlacedFeature>... keys) {
        return HolderSet.direct(java.util.Arrays.stream(keys).map(features::getOrThrow).toList());
    }

    private static ResourceKey<Biome> nt(String name) {
        return ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, name));
    }

    @SuppressWarnings("unchecked")
    private static void registerRiverAndMeadowModifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        HolderSet<Biome> river = biomeSet(biomes, Biomes.RIVER);
        GenerationStep.Decoration veg = GenerationStep.Decoration.VEGETAL_DECORATION;

        // Rivers: kelp in the deep pools, lily pads, sugar cane on the banks, more fish
        context.register(RIVER_POOLS_KELP, new BiomeModifiers.AddFeaturesBiomeModifier(river, placed(features, NTPlacedFeatures.RIVER_KELP_POOLS), veg));
        context.register(RIVER_LILY_PADS, new BiomeModifiers.AddFeaturesBiomeModifier(river, placed(features, NTPlacedFeatures.RIVER_LILY_PADS), veg));
        context.register(RIVER_BANK_CANE, new BiomeModifiers.AddFeaturesBiomeModifier(river, placed(features, NTPlacedFeatures.RIVER_BANK_CANE), veg));
        // Banks in Novam Terram's own biomes: reeds in the warm and wet ones, ferns in the cool and shady ones
        context.register(RIVER_BANK_REEDS, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomeSet(biomes, nt("heath"), nt("myrtle_fields"), nt("bluebell_woods"), nt("saffron_grove"), nt("riverine_oasis"),
                        nt("mirror_mire"), nt("coastal_chaparral"), nt("maquis"), nt("aegean")),
                placed(features, NTPlacedFeatures.RIVER_BANK_REEDS), veg));
        context.register(RIVER_BANK_FERNS, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomeSet(biomes, nt("blue_grove"), nt("autumnal_taiga"), nt("ozark_forest"), nt("royal_forest"),
                        nt("cloud_forest"), nt("rainforest")),
                placed(features, NTPlacedFeatures.RIVER_BANK_FERNS), veg));
        context.register(RIVER_FISH, new BiomeModifiers.AddSpawnsBiomeModifier(river, java.util.List.of(
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.minecraft.world.entity.EntityType.COD, 10, 3, 6),
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.minecraft.world.entity.EntityType.PUFFERFISH, 2, 1, 3),
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.minecraft.world.entity.EntityType.SQUID, 4, 1, 2))));

        // Myrtle Fields
        HolderSet<Biome> myrtle = biomeSet(biomes, NTBiomes.MYRTLE_FIELDS);
        context.register(MYRTLE_PONDS, new BiomeModifiers.AddFeaturesBiomeModifier(myrtle,
                placed(features, NTPlacedFeatures.MYRTLE_POND_PLACED), GenerationStep.Decoration.LAKES));
        context.register(MYRTLE_VEGETATION, new BiomeModifiers.AddFeaturesBiomeModifier(myrtle,
                placed(features, NTPlacedFeatures.MYRTLE_GROVES, NTPlacedFeatures.MYRTLE_SHRUBS, NTPlacedFeatures.RED_MYRTLE_SHRUBS, NTPlacedFeatures.PURPLE_MYRTLE_SHRUBS,
                        NTPlacedFeatures.MYRTLE_BOULDERS, NTPlacedFeatures.MYRTLE_DRY_PATCHES, NTPlacedFeatures.MYRTLE_POND_LILIES, NTPlacedFeatures.MYRTLE_HEDGE_PLACED,
                        NTPlacedFeatures.MYRTLE_SWEET_BERRIES, NTPlacedFeatures.MYRTLE_BLUEBERRIES,
                        NTPlacedFeatures.MYRTLE_DRIFTS, NTPlacedFeatures.MYRTLE_BEE_TREES), veg));
        context.register(MYRTLE_LIVESTOCK, new BiomeModifiers.AddSpawnsBiomeModifier(myrtle, java.util.List.of(
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.minecraft.world.entity.EntityType.HORSE, 6, 2, 5),
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.minecraft.world.entity.EntityType.DONKEY, 2, 1, 3))));

        // Plains and Sunflower Plains (vanilla-plus)
        HolderSet<Biome> plains = biomeSet(biomes, Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS);
        context.register(PLAINS_VEGETATION, new BiomeModifiers.AddFeaturesBiomeModifier(plains,
                placed(features, NTPlacedFeatures.PLAINS_COPSES, NTPlacedFeatures.PLAINS_LONE_TREES,
                        NTPlacedFeatures.PLAINS_WILDFLOWERS_PLACED,
                        NTPlacedFeatures.PLAINS_TALL_GRASS, NTPlacedFeatures.PLAINS_BERRIES), veg));
        context.register(PLAINS_PONDS, new BiomeModifiers.AddFeaturesBiomeModifier(plains,
                placed(features, NTPlacedFeatures.PLAINS_POND_PLACED), GenerationStep.Decoration.LAKES));
        context.register(PLAINS_ROCKS, new BiomeModifiers.AddFeaturesBiomeModifier(plains,
                placed(features, NTPlacedFeatures.PLAINS_BOULDERS), GenerationStep.Decoration.LOCAL_MODIFICATIONS));

        // Royal Forest
        HolderSet<Biome> royal = biomeSet(biomes, NTBiomes.ROYAL_FOREST);
        context.register(ROYAL_PONDS, new BiomeModifiers.AddFeaturesBiomeModifier(royal,
                placed(features, NTPlacedFeatures.ROYAL_POND_PLACED), GenerationStep.Decoration.LAKES));
        context.register(ROYAL_SPRINGS_MOD, new BiomeModifiers.AddFeaturesBiomeModifier(royal,
                placed(features, NTPlacedFeatures.ROYAL_SPRINGS), GenerationStep.Decoration.FLUID_SPRINGS));
        context.register(ROYAL_ROCKS, new BiomeModifiers.AddFeaturesBiomeModifier(royal,
                placed(features, NTPlacedFeatures.ROYAL_BOULDERS), GenerationStep.Decoration.LOCAL_MODIFICATIONS));
        context.register(ROYAL_VEGETATION, new BiomeModifiers.AddFeaturesBiomeModifier(royal,
                placed(features, NTPlacedFeatures.ROYAL_CANOPY_TREES, NTPlacedFeatures.ROYAL_GLADES,
                        NTPlacedFeatures.ROYAL_BROWN_MUSHROOMS, NTPlacedFeatures.ROYAL_RED_MUSHROOMS,
                        NTPlacedFeatures.ROYAL_PETAL_GROUND, NTPlacedFeatures.ROYAL_VINES,
                        NTPlacedFeatures.ROYAL_GROVES, NTPlacedFeatures.ROYAL_WISTERIA, NTPlacedFeatures.ROYAL_GRAND_TREES, NTPlacedFeatures.ROYAL_LOGS_X,
                        NTPlacedFeatures.ROYAL_LOGS_Z, NTPlacedFeatures.ROYAL_MOSS,
                        NTPlacedFeatures.ROYAL_BLUEBERRIES, NTPlacedFeatures.ROYAL_AZALEAS, NTPlacedFeatures.ROYAL_GARDENS,
                        NTPlacedFeatures.ROYAL_HUGE_RED, NTPlacedFeatures.ROYAL_HUGE_BROWN, NTPlacedFeatures.ROYAL_ROOTS), veg));
    }

    public static ResourceKey<BiomeModifier> registerKey(String name) {
        return ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, name));
    }
}