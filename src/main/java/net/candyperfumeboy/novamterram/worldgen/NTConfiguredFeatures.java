package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.worldgen.biome.features.bottomland.WillowBottomlandFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.carr.AlderCarrFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.miombo.MiomboFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.monsoon.MonsoonForestFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.prairie.PrairieScrubFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.sahel.SahelFeatures;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * The "what" of world generation. Every key is listed here; the settings behind them are in:
 *   NTConfiguredTrees   - trees and shrubs
 *   NTConfiguredPlants  - grass, flowers, mushrooms
 *   NTConfiguredTerrain - ores, boulders, logs, water, spires, dens
 * Where and how often each one appears is decided in NTPlacedFeatures.
 */
public class NTConfiguredFeatures {

    // --- GEOLOGY: rock bodies ---
    public static final ResourceKey<ConfiguredFeature<?, ?>> MARBLE_ROCK_KEY       = registerKey("marble_rock");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LIMESTONE_ROCK_KEY    = registerKey("limestone_rock");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SLATE_ROCK_KEY        = registerKey("slate_rock");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SERPENTINITE_ROCK_KEY = registerKey("serpentinite_rock");

    // --- GEOLOGY: rhyolite, gneiss and travertine ---
    public static final ResourceKey<ConfiguredFeature<?, ?>> RHYOLITE_ROCK_KEY    = registerKey("rhyolite_rock");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GNEISS_ROCK_KEY      = registerKey("gneiss_rock");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TRAVERTINE_ROCK_KEY  = registerKey("travertine_rock");

    // --- TREES ---
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_FIR_TALL_KEY         = registerKey("blue_fir_tall");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_FIR_KEY              = registerKey("blue_fir");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_FIR_SMALL_KEY        = registerKey("blue_fir_small");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_FIR_SELECTOR_KEY     = registerKey("blue_fir_selector");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OLIVE_TREE_KEY            = registerKey("olive_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PALM_TREE_KEY             = registerKey("palm_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SPOREWOOD_TREE_KEY        = registerKey("sporewood_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TEAK_TREE_KEY             = registerKey("teak_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CLOUD_SLIM_KEY = registerKey("cloud_slim_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> VILLAGE_JUNGLE_KEY = registerKey("village_jungle_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BALSA_TREE_KEY            = registerKey("balsa_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MAHOGANY_SHRUB_KEY        = registerKey("mahogany_shrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SILVER_ASPEN_KEY          = registerKey("silver_aspen");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GOLDEN_ASPEN_KEY          = registerKey("golden_aspen");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CYPRESS_TREE_CONFIGURED   = registerKey("cypress_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GHOST_CYPRESS_CONFIGURED  = registerKey("ghost_cypress");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIRROR_MIRE_TREE_SELECTOR = registerKey("mirror_mire_tree_selector");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORANGE_AUTUMNAL_PINE      = registerKey("orange_autumnal_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> YELLOW_AUTUMNAL_PINE      = registerKey("yellow_autumnal_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_ORANGE_PINE         = registerKey("small_orange_autumnal_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_YELLOW_PINE         = registerKey("small_yellow_autumnal_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_PINE_SELECTOR       = registerKey("small_autumnal_pine_selector");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PAULOWNIA_TREE_KEY        = registerKey("paulownia_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WHITE_MYRTLE_TREE_KEY          = registerKey("white_myrtle_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RED_MYRTLE_TREE_KEY          = registerKey("red_myrtle_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PURPLE_MYRTLE_TREE_KEY          = registerKey("purple_myrtle_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYRTLE_TREES_SELECTOR = registerKey("myrtle_trees_selector");

    public static final ResourceKey<ConfiguredFeature<?, ?>> ANCIENT_OAK               = registerKey("ancient_oak");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FUNGAL_CANOPY_TREE        = registerKey("fungal_canopy_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GROTTO_TREE_KEY           = registerKey("grotto_tree");

    // --- VEGETATION (FLOWERS, GRASS, PATCHES) ---
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_GROVE_SNOW_PATCH     = registerKey("blue_grove_snow_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HEATH_POND_CONFIG         = registerKey("heath_pond");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIRROR_ICE_PATCH          = registerKey("mirror_ice_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SILVER_SAGE_PATCH         = registerKey("silver_sage_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLEEDING_HEART_PATCH      = registerKey("bleeding_heart_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> IRIS_PATCH                = registerKey("iris_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ALLIUM_PATCH              = registerKey("allium_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OXEYE_DAISY_PATCH         = registerKey("oxeye_daisy_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HEATHER_PATCH             = registerKey("heather_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HEATHER_PETALS_PATCH      = registerKey("heather_petals_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVENDER_PATCH            = registerKey("lavender_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVENDER_PETALS_PATCH     = registerKey("lavender_petals_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OZARK_FLOWER_PATCH = registerKey("ozark_flower_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_GROVE_FLOWER_PATCH   = registerKey("blue_grove_flower_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ASTER_PETALS_PATCH        = registerKey("aster_petals_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CYPRESS_LILY_PATCH        = registerKey("cypress_lily_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FEN_MUSHROOM_PATCH        = registerKey("fen_mushroom_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ROYAL_FLOWER_PATCH_KEY    = registerKey("royal_flower_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AUTUMNAL_VEGETATION_CONFIG = registerKey("autumnal_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AUTUMNAL_FLOWERS_CONFIG   = registerKey("autumnal_flowers_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLORAL_FAIRY_RING         = registerKey("floral_fairy_ring");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_GROVE_GRASS          = registerKey("blue_grove_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HEATH_GRASS               = registerKey("heath_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RAINFOREST_GRASS          = registerKey("rainforest_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANDEAN_GRASS              = registerKey("andean_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEDITERRANEAN_GRASS       = registerKey("mediterranean_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANDEAN_VEGETATION_PATCH   = registerKey("andean_vegetation_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYRTLE_GRASS_CONFIG       = registerKey("myrtle_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYRTLE_FLOWERS_CONFIG     = registerKey("myrtle_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AUTUMNAL_PUMPKIN_PATCH_CONFIG = registerKey("autumnal_pumpkin_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AUTUMNAL_MUSHROOM_PATCH   = registerKey("autumnal_mushroom_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAFFRON_VEGETATION        = registerKey("saffron_vegetation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AMBER_SANDS_VEGETATION    = registerKey("amber_sands_vegetation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FUNGAL_REACH_VEGETATION   = registerKey("fungal_reach_vegetation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PERIDOT_SPRING_CONFIGURED = registerKey("peridot_spring");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GEOTHERMAL_VENT_CONFIGURED = registerKey("geothermal_vent");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GROTTO_VEGETATION         = registerKey("grotto_vegetation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TALL_OAK_KEY = registerKey("tall_oak");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FOREST_TREE_SELECTOR = registerKey("forest_tree_selector");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_FOREST_TREE_SELECTOR = registerKey("flower_forest_tree_selector");
    // --- BOULDERS, PILES, COLUMNS, STRUCTURES ---
    public static final ResourceKey<ConfiguredFeature<?, ?>> CALCITE_BOULDER           = registerKey("calcite_boulder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TUFF_BOULDER              = registerKey("tuff_boulder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOSSY_COBBLESTONE_BOULDER = registerKey("mossy_cobblestone_boulder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DIORITE_MAGICAL_ROCK      = registerKey("diorite_magical_rock");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DIORITE_ROCK_B            = registerKey("diorite_rock_b");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANDEAN_SPIRE_KEY          = registerKey("andean_spire");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BURIED_FIND_LAND_KEY = registerKey("buried_find_land");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BURIED_FIND_LAKE_KEY = registerKey("buried_find_lake");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANDEAN_NEEDLE_KEY = registerKey("andean_needle");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANDEAN_STUB_KEY = registerKey("andean_stub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANDEAN_TWIN_KEY = registerKey("andean_twin");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HEATH_SCRUB_PATCH          = registerKey("heath_scrub_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANZANITA_TREE_KEY         = registerKey("manzanita_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHAPARRAL_POPPY_FIELD      = registerKey("chaparral_poppy_field");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHAPARRAL_SCRUB_PATCH      = registerKey("chaparral_scrub_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHAPARRAL_SHRUB_KEY        = registerKey("chaparral_shrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHAPARRAL_FLOWERS         = registerKey("chaparral_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HEATH_TOR                 = registerKey("heath_tor");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FEN_MOSS                  = registerKey("fen_moss");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FEN_POOL                  = registerKey("fen_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FEN_KNEES                 = registerKey("fen_knees");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HEATH_BOG_POOL            = registerKey("heath_bog_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HEATH_WILDFLOWERS         = registerKey("heath_wildflowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHAPARRAL_ROCK            = registerKey("chaparral_rock");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_BOULDER_FIELD         = registerKey("blue_boulder_field");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_POOL                  = registerKey("blue_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_STUMP_KEY             = registerKey("blue_stump");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_MUSHROOM_PATCH        = registerKey("blue_mushroom_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_FROST_MEADOW          = registerKey("blue_frost_meadow");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_LUPINE_PATCH          = registerKey("blue_lupine_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> APPALACHIAN_BALD_SHRUBS     = registerKey("appalachian_bald_shrubs");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUEBERRY_PATCH            = registerKey("blueberry_patch");

    // --- MYRTLE FIELDS, ROYAL FOREST ---
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYRTLE_POND_CONFIG          = registerKey("myrtle_pond");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYRTLE_HEDGE_CONFIG         = registerKey("myrtle_hedge");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYRTLE_DRIFT_FLOWERS        = registerKey("myrtle_drift_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYRTLE_SHRUB_CONFIG         = registerKey("myrtle_shrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RED_MYRTLE_SHRUB_CONFIG     = registerKey("red_myrtle_shrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PURPLE_MYRTLE_SHRUB_CONFIG  = registerKey("purple_myrtle_shrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYRTLE_DRY_GRASS            = registerKey("myrtle_dry_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WHITE_PAULOWNIA_TREE_KEY    = registerKey("white_paulownia_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> VIOLET_PAULOWNIA_TREE_KEY   = registerKey("violet_paulownia_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WISTERIA_TREE_KEY           = registerKey("wisteria_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FROST_SPRUCE_KEY            = registerKey("frost_spruce");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SPIRE_SPRUCE_KEY            = registerKey("spire_spruce");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WINDSWEPT_SPRUCE_KEY        = registerKey("windswept_spruce");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SNOWY_SPRUCE_KEY            = registerKey("snowy_spruce");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MATORRAL_DOME_KEY            = registerKey("matorral_dome_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MATORRAL_UMBRELLA_KEY        = registerKey("matorral_umbrella_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MATORRAL_COLUMN_KEY          = registerKey("matorral_column_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> KARST_TOWER_KEY             = registerKey("karst_tower_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> KARST_TERRACE_KEY           = registerKey("karst_terrace_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> KARST_LEANER_KEY            = registerKey("karst_leaner_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RABBIT_BURROW_KEY           = registerKey("rabbit_burrow");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAGUARO_KEY                 = registerKey("saguaro");
    public static final ResourceKey<ConfiguredFeature<?, ?>> JOSHUA_TREE_KEY            = registerKey("joshua_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FRASER_FIR_KEY              = registerKey("fraser_fir");
    public static final ResourceKey<ConfiguredFeature<?, ?>> KRUMMHOLZ_BIRCH_KEY         = registerKey("krummholz_birch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RHODODENDRON_KEY            = registerKey("rhododendron_thicket");

    // --- SILVERBIRCH TAIGA, LARCH MUSKEG AND THAW MEADOWS ---
    public static final ResourceKey<ConfiguredFeature<?, ?>> SILVERBIRCH_WEEPING_KEY     = registerKey("silverbirch_weeping");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SILVERBIRCH_STOOL_KEY       = registerKey("silverbirch_stool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SILVERBIRCH_GHOST_KEY       = registerKey("silverbirch_ghost");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SILVERBIRCH_TREES_SELECTOR  = registerKey("silverbirch_trees");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LARCH_TREE_KEY              = registerKey("larch_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BOG_SNAG_KEY                = registerKey("bog_snag");
    public static final ResourceKey<ConfiguredFeature<?, ?>> THAW_SQUILL_KEY = registerKey("thaw_squill");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SILVERBIRCH_RED_KEY = registerKey("silverbirch_red");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MUSKEG_POOL_KEY = registerKey("muskeg_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SILVERBIRCH_SHRUB_KEY = registerKey("silverbirch_shrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WILLOW_SHRUB_KEY            = registerKey("willow_shrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_SILVERBIRCH_KEY      = registerKey("fallen_silverbirch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_LARCH_KEY            = registerKey("fallen_larch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BOG_HUMMOCK_KEY             = registerKey("bog_hummock");
    public static final ResourceKey<ConfiguredFeature<?, ?>> THAW_SNOW_KEY               = registerKey("thaw_snow");
    public static final ResourceKey<ConfiguredFeature<?, ?>> THAW_FLOWERS_KEY            = registerKey("thaw_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> THAW_CROCUS_KEY             = registerKey("thaw_crocus_drift");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BOG_PLANTS_KEY              = registerKey("bog_plants");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SILVERBIRCH_FLOWERS_KEY     = registerKey("silverbirch_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SILVERBIRCH_SNOWBELLS_KEY   = registerKey("silverbirch_snowbells");

    // --- BLACKWOOD FOREST ---
    public static final ResourceKey<ConfiguredFeature<?, ?>> RED_SPRUCE_TREE_KEY         = registerKey("red_spruce_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GREAT_RED_SPRUCE_KEY        = registerKey("great_red_spruce");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLACK_PINE_KEY              = registerKey("black_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLACKWOOD_SNAG_KEY          = registerKey("blackwood_snag");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RED_SHRUB_KEY               = registerKey("red_shrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLACKWOOD_LAKE_KEY          = registerKey("blackwood_lake");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLACKWOOD_POOL_KEY          = registerKey("blackwood_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FEN_TUPELO_KEY              = registerKey("fen_tupelo");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FEN_POND_CYPRESS_KEY        = registerKey("fen_pond_cypress");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FEN_BUTTONBUSH_KEY          = registerKey("fen_buttonbush");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CARR_CLUMP_KEY              = registerKey("carr_alder_clump");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CARR_SALLOW_KEY             = registerKey("carr_sallow");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DARK_FOREST_TALL_OAK_KEY    = registerKey("dark_forest_tall_oak");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DARK_FOREST_SNAG_KEY        = registerKey("dark_forest_snag");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DARK_FOREST_VEGETATION_KEY = registerKey("dark_forest_vegetation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLACK_SPRUCE_KEY            = registerKey("black_spruce");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TAIGA_SNAG_KEY              = registerKey("taiga_snag");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_SPRUCE_KEY           = registerKey("fallen_spruce");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_RED_SPRUCE_KEY       = registerKey("fallen_red_spruce");
    public static final ResourceKey<ConfiguredFeature<?, ?>> JACARANDA_TREE_KEY          = registerKey("jacaranda_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAVANNA_BAOBAB_KEY          = registerKey("savanna_baobab");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAVANNA_UMBRELLA_KEY        = registerKey("savanna_umbrella");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAVANNA_SCRUB_KEY           = registerKey("savanna_scrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAVANNA_MOUND_KEY           = registerKey("savanna_mound");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAVANNA_POOL_KEY            = registerKey("savanna_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAVANNA_LOG_KEY             = registerKey("savanna_fallen_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAVANNA_BOULDER_KEY         = registerKey("savanna_boulder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAVANNA_GRASS_KEY           = registerKey("savanna_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_TREE_KEY = registerKey("miombo_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WILLOW_TREE_KEY = registerKey("willow_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ALDER_TREE_KEY = registerKey("alder_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ROSEWOOD_TREE_KEY = registerKey("rosewood_tree");
    /** The cypress a sapling grows into: a modest bayou cypress (the big ones of the bayou are FEN_CYPRESS_KEY). */
    public static final ResourceKey<ConfiguredFeature<?, ?>> SWAMP_ALDER_KEY = registerKey("swamp_alder_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CYPRESS_TREE_KEY = registerKey("bayou_cypress_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> POPLAR_TREE_KEY = registerKey("poplar_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_ASPEN_KEY = registerKey("blue_aspen");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_BLUE_SPRUCE_KEY = registerKey("mega_blue_spruce");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_SPRUCE_SHRUB_KEY = registerKey("blue_spruce_shrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_BLUE_ELDER_KEY = registerKey("mega_blue_elder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_BLUE_STOUT_KEY = registerKey("mega_blue_stout");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_BLUE_SELECTOR_KEY = registerKey("mega_blue_selector");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_GROUND_KEY = registerKey("miombo_ground");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_FLOWERS_KEY = registerKey("miombo_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PRAIRIE_BUTTE_KEY = registerKey("prairie_butte");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PRAIRIE_SHRUB_KEY = registerKey("prairie_shrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PRAIRIE_GRASS_KEY = registerKey("prairie_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PRAIRIE_FLOWERS_KEY = registerKey("prairie_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DESERT_BUTTE_KEY = registerKey("desert_butte");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DESERT_ROCK_KEY = registerKey("desert_rock");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DESERT_FLOWERS_KEY = registerKey("desert_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAHEL_GRASS_KEY               = registerKey("sahel_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MATORRAL_FLOWERS_KEY            = registerKey("matorral_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MATORRAL_TALL_KEY               = registerKey("matorral_tall");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MATORRAL_TOR_KEY                = registerKey("matorral_tor");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANDEAN_QUENUA_KEY           = registerKey("andean_quenua");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANDEAN_KRUMMHOLZ_KEY        = registerKey("andean_krummholz");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANDEAN_TARN_KEY             = registerKey("andean_tarn");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANDEAN_TALUS_KEY            = registerKey("andean_talus");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANDEAN_FLOWERS_KEY          = registerKey("andean_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANDEAN_PUYA_KEY             = registerKey("andean_puya");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAVANNA_TALL_KEY            = registerKey("savanna_tall");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAVANNA_FLOWERS_KEY         = registerKey("savanna_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SHORE_REEDS_KEY             = registerKey("shore_reeds");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SHORE_MOSS_KEY              = registerKey("shore_moss");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HOLLOW_STUMP_KEY            = registerKey("hollow_stump");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MUSKEG_SNOW_PATCH           = registerKey("muskeg_snow_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MUSKEG_ICE_PATCH            = registerKey("muskeg_ice_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLACKWOOD_FLOOR_KEY         = registerKey("blackwood_floor");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLACKWOOD_MUSHROOMS_KEY     = registerKey("blackwood_mushrooms");
    public static final ResourceKey<ConfiguredFeature<?, ?>> KARST_ARCH_KEY              = registerKey("karst_arch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> KARST_PINNACLE_KEY          = registerKey("karst_pinnacle");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FJORD_STACK_KEY             = registerKey("fjord_stack");
    public static final ResourceKey<ConfiguredFeature<?, ?>> JOSHUA_ARCH_KEY             = registerKey("joshua_arch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> JOSHUA_HOODOO_KEY           = registerKey("joshua_hoodoo");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CRANBERRY_PATCH             = registerKey("cranberry_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> YUCCA_PATCH                 = registerKey("yucca_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HUCKLEBERRY_PATCH           = registerKey("huckleberry_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> COVE_WILDFLOWER_PATCH       = registerKey("cove_wildflower_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ROYAL_TREES_SELECTOR        = registerKey("royal_trees_selector");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PLAINS_TREES_SELECTOR       = registerKey("plains_trees_selector");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PLAINS_WILDFLOWERS          = registerKey("plains_wildflowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PAULOWNIA_GRAND_TREE_KEY    = registerKey("paulownia_grand_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ROYAL_LOG_X_CONFIG          = registerKey("royal_fallen_log_x");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ROYAL_LOG_Z_CONFIG          = registerKey("royal_fallen_log_z");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ROYAL_MOSS_CONFIG           = registerKey("royal_moss_carpet");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYRTLE_BEE_OAK              = registerKey("myrtle_bee_oak");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ROYAL_GARDEN_FLOWERS        = registerKey("royal_garden_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ROYAL_ROOTS_CONFIG          = registerKey("royal_hanging_roots");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ROYAL_POND_CONFIG           = registerKey("royal_pond");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ROYAL_GLADE_FLOWERS         = registerKey("royal_glade_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_SNOW_BOUGH            = registerKey("blue_snow_bough");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_SNAG_KEY              = registerKey("blue_snag");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_BLUE_LOG_KEY        = registerKey("fallen_blue_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_ERRATIC               = registerKey("blue_erratic");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_GROVE_MEADOW          = registerKey("blue_grove_meadow");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FEN_CYPRESS_KEY = registerKey("fen_cypress");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FEN_GHOST_CYPRESS_KEY = registerKey("fen_ghost_cypress");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SUNKEN_LOG_CONFIGURED     = registerKey("sunken_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FROSTED_REEDS_CONFIGURED  = registerKey("frosted_reeds");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AUTUMNAL_LEAF_PILE_KEY    = registerKey("autumnal_leaf_pile");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYRTLE_LEAF_PILE_KEY = registerKey("myrtle_leaf_pile");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RED_MYRTLE_LEAF_PILE_KEY = registerKey("red_myrtle_leaf_pile");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PURPLE_MYRTLE_LEAF_PILE_KEY = registerKey("purple_myrtle_leaf_pile");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PAULOWNIA_LEAF_PILE_KEY = registerKey("paulownia_leaf_pile");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AUTUMNAL_BOULDER_CONFIG   = registerKey("autumnal_boulder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FOREST_HOLLOW_LOG = registerKey("forest_hollow_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FOREST_STUMP = registerKey("forest_stump");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FOREST_MUSHROOM_RING = registerKey("forest_mushroom_ring");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FOREST_STREAM = registerKey("forest_stream");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CANOPY_VINES = registerKey("canopy_vines");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OZARK_SINKHOLE = registerKey("ozark_sinkhole");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OZARK_OUTCROP  = registerKey("ozark_outcrop");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OZARK_FALLEN_LOG = registerKey("ozark_fallen_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OZARK_STUMP      = registerKey("ozark_stump");
    // Autumnal Taiga revamp
    public static final ResourceKey<ConfiguredFeature<?, ?>> AUTUMNAL_FALLEN_LOG = registerKey("autumnal_fallen_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AUTUMNAL_STUMP      = registerKey("autumnal_stump");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BOREAL_TARN             = registerKey("boreal_tarn");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIAL_ERRATIC         = registerKey("glacial_erratic");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOSSY_ERRATIC           = registerKey("mossy_erratic");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AUTUMNAL_TARN       = registerKey("autumnal_tarn");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORANGE_MAPLE_TREE    = registerKey("orange_maple_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> YELLOW_MAPLE_TREE    = registerKey("yellow_maple_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MAPLE_SELECTOR       = registerKey("maple_selector");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ALMOND_TREE_KEY           = registerKey("almond_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PISTACHIO_TREE_KEY        = registerKey("pistachio_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> POMEGRANATE_PATCH         = registerKey("pomegranate_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAFFRON_OASIS             = registerKey("saffron_oasis");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAFFRON_FLOWERS_PATCH      = registerKey("saffron_flowers_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAFFRON_CROCUS_FIELD      = registerKey("saffron_crocus_field");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHANTERELLE_PATCH    = registerKey("chanterelle_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RED_MAPLE_TREE       = registerKey("red_maple_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RED_MEGA_TREE        = registerKey("red_mega_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AUTUMNAL_BRAMBLES    = registerKey("autumnal_brambles");
    public static final ResourceKey<ConfiguredFeature<?, ?>> POST_OAK_TREE_KEY  = registerKey("post_oak_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GREAT_OAK_TREE_KEY = registerKey("great_oak_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DEAD_SNAG_TREE_KEY = registerKey("dead_snag_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OZARK_SPRING   = registerKey("ozark_spring");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HICKORY_TREE_KEY  = registerKey("hickory_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RED_CEDAR_TREE_KEY = registerKey("red_cedar_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FOREST_ARCH = registerKey("forest_arch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FOREST_APIARY = registerKey("forest_apiary");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIRCH_MID_KEY = registerKey("birch_mid");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIRCH_FOREST_SELECTOR = registerKey("birch_forest_selector");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OLD_BIRCH_SELECTOR = registerKey("old_birch_selector");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TALL_BIRCH_KEY             = registerKey("tall_birch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIRCH_SHORT_KEY            = registerKey("birch_short");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIRCH_GIANT_KEY            = registerKey("birch_giant");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HIGHLAND_BIRCH_KEY         = registerKey("highland_birch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIRCH_SHRUB_KEY            = registerKey("birch_shrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SILVER_FOREST_FLOWERS_KEY  = registerKey("silver_forest_flowers");
    // --- DENS ---
    public static final ResourceKey<ConfiguredFeature<?, ?>> SILVER_FOX_DEN_KEY        = registerKey("silver_fox_den");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANDEAN_BEAR_DEN_KEY       = registerKey("andean_bear_den");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CLIFF_SPIKE_KEY           = registerKey("cliff_spike");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AMBER_HOODOO_KEY          = registerKey("amber_hoodoo");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AMBER_ARCH_KEY            = registerKey("amber_arch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_BONES_KEY           = registerKey("giant_bones");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AMBER_DUNES_KEY           = registerKey("amber_dunes");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PETRIFIED_CACTUS_KEY      = registerKey("petrified_cactus");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AMBER_SCRUB_KEY           = registerKey("amber_scrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CLOUD_ELFIN_KEY           = registerKey("cloud_elfin");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CLOUD_TREE_FERN_KEY       = registerKey("cloud_tree_fern");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CLOUD_POOL_KEY            = registerKey("cloud_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CLOUD_GIANT_TREE_KEY      = registerKey("cloud_giant_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CLOUD_UNDERGROWTH_KEY     = registerKey("cloud_undergrowth");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RIVERINE_REEDS_KEY = registerKey("riverine_reeds");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RIVERINE_FIG_KEY = registerKey("riverine_fig");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RIVERINE_CROWN_KEY = registerKey("riverine_crown");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RIVERINE_SHRUB_KEY = registerKey("riverine_shrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RIVERINE_UNDERGROWTH_KEY   = registerKey("riverine_undergrowth");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AMBER_COPPER_KEY          = registerKey("amber_copper");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AMBER_GOLD_KEY            = registerKey("amber_gold");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AMBER_OASIS_KEY           = registerKey("amber_oasis");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CALDERA_SPIKE_KEY         = registerKey("caldera_spike");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OBSIDIAN_COLUMN_KEY       = registerKey("obsidian_column");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANDEAN_CAIRN_KEY          = registerKey("andean_cairn");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TALL_HIGHLAND_BAMBOO = registerKey("tall_highland_bamboo");

    // --- BLUEBELL WOODS ---
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUEBELL_TREES = registerKey("bluebell_trees");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUEBELL_SHRUB = registerKey("bluebell_shrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUEBELL_FALLEN_LOG = registerKey("bluebell_fallen_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUEBELL_FLOOR = registerKey("bluebell_floor");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GREAT_OAK_RING = registerKey("great_oak_ring");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUEBELL_POND = registerKey("bluebell_pond");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUEBELL_RUIN = registerKey("bluebell_ruin");

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        NTConfiguredTrees.bootstrap(context);
        NTConfiguredPlants.bootstrap(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.swamp.WetlandKit.configured(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.swamp.SwampFeatures.configured(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.mangrove.MangroveSwampFeatures.configured(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.mire.MirrorMireFeatures.configured(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.stonyshore.StonyShoreFeatures.configured(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.icespikes.IceSpikesFeatures.configured(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.mushroomfields.MushroomFieldsFeatures.configured(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.configured(context);
        NTConfiguredTerrain.bootstrap(context);
        NTGeologyWorldgen.configured(context);
        SahelFeatures.configured(context);
        MiomboFeatures.configured(context);
        PrairieScrubFeatures.configured(context);
        MonsoonForestFeatures.configured(context);
        WillowBottomlandFeatures.configured(context);
        AlderCarrFeatures.configured(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveEntrance.configured(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.shore.ShoreGrowth.configured(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.jungle.SparseJungleFeatures.configured(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.jungle.JungleFeatures.configured(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.monsoon.MonsoonCanopyFeatures.configured(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.rainforest.RainforestFeatures.configured(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.karst.KarstJungleFeatures.configured(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.taiga.ConiferSaplingFeatures.configured(context);
    }

    /** One boulder of each of our rocks, keyed by rock name ("gneiss" -> gneiss_boulder). */
    public static final java.util.Map<String, ResourceKey<ConfiguredFeature<?, ?>>> ROCK_BOULDERS = new java.util.LinkedHashMap<>();
    static {
        for (String rock : "marble limestone slate serpentinite rhyolite gneiss travertine chalk shale soapstone".split(" ")) {
            ROCK_BOULDERS.put(rock, registerKey(rock + "_boulder"));
        }
    }

    public static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE,
                ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, name));
    }

    public static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(
            BootstrapContext<ConfiguredFeature<?, ?>> context,
            ResourceKey<ConfiguredFeature<?, ?>> key,
            F feature, FC configuration) {
        context.register(key, new ConfiguredFeature<>(feature, configuration));
    }
}
