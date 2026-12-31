package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomeTags;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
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

    // --- GEOLOGY ---
    // The names matter: modifiers are applied in alphabetical order, and keeping every biome's feature list in the same
    // order (every rock body in the same fixed order) avoids "feature order cycle" errors.
    public static final ResourceKey<BiomeModifier> ROCK_PURE_REGIONS = registerKey("rock_09_pure_regions");
    public static final ResourceKey<BiomeModifier> ROCK_MARBLE = registerKey("rock_00_marble");
    public static final ResourceKey<BiomeModifier> ROCK_LIMESTONE = registerKey("rock_01_limestone");
    public static final ResourceKey<BiomeModifier> ROCK_SLATE = registerKey("rock_02_slate");
    public static final ResourceKey<BiomeModifier> ROCK_SERPENTINITE = registerKey("rock_03_serpentinite");
    // Rhyolite, gneiss and travertine (names keep them in the same order in every biome)
    public static final ResourceKey<BiomeModifier> ROCK_RHYOLITE = registerKey("rock_04_rhyolite");
    public static final ResourceKey<BiomeModifier> ROCK_GNEISS = registerKey("rock_05_gneiss");
    public static final ResourceKey<BiomeModifier> ROCK_TRAVERTINE = registerKey("rock_06_travertine");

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
    public static final ResourceKey<BiomeModifier> SUNFLOWER_PLAINS_VEGETATION = registerKey("sunflower_plains_sunflowers");
    public static final ResourceKey<BiomeModifier> PLAINS_PONDS = registerKey("plains_02_ponds");
    public static final ResourceKey<BiomeModifier> PLAINS_ROCKS = registerKey("plains_03_rocks");

    public static void bootstrap(BootstrapContext<BiomeModifier> context) {
        var placedFeatures = context.lookup(Registries.PLACED_FEATURE);
        var biomes = context.lookup(Registries.BIOME);

        registerVanillaSpawns(context, biomes);

        net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.forest.WoodlandFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.birch.BirchForestFeatures.modifiers(context, biomes, placedFeatures);
        registerGeologyModifiers(context, biomes, placedFeatures);
        NTGeologyWorldgen.modifiers(context);
        registerRiverAndMeadowModifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.jungle.SparseJungleJacarandaFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.savanna.SavannaFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.desert.DesertFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.taiga.TaigaFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.snowytaiga.SnowyTaigaFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.pinetaiga.OldGrowthPineTaigaFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.sprucetaiga.OldGrowthSpruceTaigaFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.darkforest.DarkForestFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.swamp.SwampFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.mangrove.MangroveSwampFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.mire.MirrorMireFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.cypressfen.CypressFenFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.stonyshore.StonyShoreFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.icespikes.IceSpikesFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.mushroomfields.MushroomFieldsFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.den.BurrowFeatures.modifiers(context, biomes, placedFeatures);
        net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveEntrance.modifiers(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.shore.ShoreGrowth.modifiers(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.meadow.MeadowFeatures.modifiers(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.jungle.SparseJungleFeatures.modifiers(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.jungle.JungleFeatures.modifiers(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.monsoon.MonsoonCanopyFeatures.modifiers(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.rainforest.RainforestFeatures.modifiers(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.karst.KarstJungleFeatures.modifiers(context);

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

        vanillaWildlife(context, biomes);
        fishSpawns(context, biomes);
        net.candyperfumeboy.novamterram.entities.custom.fish.NTFish.registerSpawns(context, biomes);
    }

    /**
     * Update 163: the mod's animals in the vanilla biomes, so they are part of the whole world and not only of the new biomes. Each one lives
     * where its real-world kind would (silver foxes in the northern woods, owls in forests, spectacled bears in highlands and jungle edges,
     * desert foxes in the badlands, seals on the beaches); the new biomes list their own in NTBiomeFactory.
     */
    private static void vanillaWildlife(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes) {
        spawns(context, biomes, "silver_foxes_woods", net.candyperfumeboy.novamterram.entities.NTEntities.SILVER_FOX.get(), 4, 1, 3,
                Biomes.TAIGA, Biomes.SNOWY_TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.GROVE,
                Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.DARK_FOREST, Biomes.WINDSWEPT_FOREST);
        spawns(context, biomes, "owls_woods", net.candyperfumeboy.novamterram.entities.NTEntities.OWL.get(), 5, 1, 2,
                Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.DARK_FOREST, Biomes.TAIGA,
                Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.WINDSWEPT_FOREST, Biomes.CHERRY_GROVE);
        spawns(context, biomes, "spectacled_bears_highlands", net.candyperfumeboy.novamterram.entities.NTEntities.SPECTACLED_BEAR.get(), 3, 1, 2,
                Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_FOREST, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.MEADOW,
                Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.CHERRY_GROVE);
        spawns(context, biomes, "desert_foxes_badlands", net.candyperfumeboy.novamterram.entities.NTEntities.DESERT_FOX.get(), 3, 1, 3,
                Biomes.BADLANDS, Biomes.WOODED_BADLANDS, Biomes.ERODED_BADLANDS, Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU);
        spawns(context, biomes, "hyenas_dry_lands", net.candyperfumeboy.novamterram.entities.NTEntities.HYENA.get(), 3, 2, 4,
                Biomes.WINDSWEPT_SAVANNA, Biomes.WOODED_BADLANDS);
        spawns(context, biomes, "seals_beaches", net.candyperfumeboy.novamterram.entities.NTEntities.SEAL.get(), 2, 2, 4,
                Biomes.BEACH);
    }

    @SafeVarargs
    private static void spawns(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, String name,
                               net.minecraft.world.entity.EntityType<?> type, int weight, int min, int max, ResourceKey<Biome>... where) {
        context.register(registerKey(name), new BiomeModifiers.AddSpawnsBiomeModifier(biomeSet(biomes, where),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(type, weight, min, max))));
    }

    /** Wet-forest wildlife and dolphins; the mod's fish are added per biome by NTFish.registerSpawns (update 86: one fish per biome). */
    private static void fishSpawns(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes) {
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
        // More frogs in the cool Swamp (vanilla has a few); their variants come from FrogVariants
        context.register(registerKey("frogs_swamp"), new BiomeModifiers.AddSpawnsBiomeModifier(biomeSet(biomes, Biomes.SWAMP),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.minecraft.world.entity.EntityType.FROG, 12, 2, 4))));
        // Owls roost in the trees of the cool vanilla Swamp (the Cypress Bayou lists them in its own biome)
        context.register(registerKey("owls_swamp"), new BiomeModifiers.AddSpawnsBiomeModifier(biomeSet(biomes, Biomes.SWAMP),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.candyperfumeboy.novamterram.entities.NTEntities.OWL.get(), 10, 1, 2))));
        // The mangrove swamp gets owls and more frogs too
        context.register(registerKey("owls_mangrove"), new BiomeModifiers.AddSpawnsBiomeModifier(biomeSet(biomes, Biomes.MANGROVE_SWAMP),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.candyperfumeboy.novamterram.entities.NTEntities.OWL.get(), 8, 1, 2))));
        context.register(registerKey("frogs_mangrove"), new BiomeModifiers.AddSpawnsBiomeModifier(biomeSet(biomes, Biomes.MANGROVE_SWAMP),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.minecraft.world.entity.EntityType.FROG, 10, 2, 4))));
        // Dolphins: bigger pods in the open and warm oceans (vanilla spawns 1-2), and the rare pink river dolphin
        context.register(registerKey("dolphin_pods"), new BiomeModifiers.AddSpawnsBiomeModifier(
                biomeSet(biomes, Biomes.OCEAN, Biomes.DEEP_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.WARM_OCEAN),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.minecraft.world.entity.EntityType.DOLPHIN, 6, 3, 6))));
        // the pink river dolphin is a variant of the dolphin (see NTDolphinEvents): it lives in the vanilla river, and very rarely in the jungles
        context.register(registerKey("river_dolphins"), new BiomeModifiers.AddSpawnsBiomeModifier(biomeSet(biomes, Biomes.RIVER),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.minecraft.world.entity.EntityType.DOLPHIN, 3, 1, 2))));
        context.register(registerKey("river_dolphins_jungle"), new BiomeModifiers.AddSpawnsBiomeModifier(
                biomeSet(biomes, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE, Biomes.MANGROVE_SWAMP,
                        NTBiomes.RAINFOREST, NTBiomes.MONSOON_FOREST, NTBiomes.KARST_JUNGLE),
                java.util.List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        net.minecraft.world.entity.EntityType.DOLPHIN, 1, 1, 1))));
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
                        NTBiomes.CLOUD_FOREST, NTBiomes.VOLCANIC_JUNGLE, NTBiomes.SAFFRON_GROVE, NTBiomes.HEATH),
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

        // Rhyolite, gneiss and travertine
        undergroundOre(context, features, ROCK_RHYOLITE, rhyolite, NTPlacedFeatures.RHYOLITE_ROCK_PLACED);
        undergroundOre(context, features, ROCK_GNEISS, gneiss, NTPlacedFeatures.GNEISS_ROCK_PLACED);
        undergroundOre(context, features, ROCK_TRAVERTINE, travertine, NTPlacedFeatures.TRAVERTINE_ROCK_PLACED);

    }

    private static void undergroundOre(BootstrapContext<BiomeModifier> context, HolderGetter<PlacedFeature> features,
                                       ResourceKey<BiomeModifier> key, HolderSet<Biome> biomes, ResourceKey<PlacedFeature> feature) {
        context.register(key, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes,
                HolderSet.direct(features.getOrThrow(feature)),
                GenerationStep.Decoration.UNDERGROUND_ORES));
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
                        nt("cloud_forest"), nt("volcanic_jungle"), nt("rainforest")),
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
        context.register(SUNFLOWER_PLAINS_VEGETATION, new BiomeModifiers.AddFeaturesBiomeModifier(biomeSet(biomes, Biomes.SUNFLOWER_PLAINS),
                placed(features, NTPlacedFeatures.PLAINS_SUNFLOWERS_PLACED), veg));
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