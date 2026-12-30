package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.worldgen.biome.features.bottomland.WillowBottomlandFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.carr.AlderCarrFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.cranberrybog.CranberryBogFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.fjord.FjordCoastFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.joshua.JoshuaTreeMesaFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.karst.KarstJungleFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.larchmuskeg.LarchMuskegFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.miombo.MiomboFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.monsoon.MonsoonForestFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.moraine.MoraineHillsFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.piedmont.PiedmontFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.prairie.PrairieScrubFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.sahel.SahelFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.silverbirch.SilverbirchTaigaFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.thawmeadows.ThawMeadowsFeatures;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.*;

import java.util.List;

/**
 * The "where and how often" of world generation. Every key is listed here; the rules are in:
 *   NTPlacedTrees   - trees and shrubs
 *   NTPlacedPlants  - grass, flowers, mushrooms
 *   NTPlacedTerrain - ores, boulders, logs, water, spires, dens
 */
public class NTPlacedFeatures {

    // --- GLOBAL / SHARED ---

    // --- GEOLOGY ---
    public static final ResourceKey<PlacedFeature> MARBLE_ROCK_PLACED       = registerKey("marble_rock_placed");
    public static final ResourceKey<PlacedFeature> LIMESTONE_ROCK_PLACED    = registerKey("limestone_rock_placed");
    public static final ResourceKey<PlacedFeature> SLATE_ROCK_PLACED        = registerKey("slate_rock_placed");
    public static final ResourceKey<PlacedFeature> SERPENTINITE_ROCK_PLACED = registerKey("serpentinite_rock_placed");

    // --- GEOLOGY: rhyolite, gneiss and travertine ---
    public static final ResourceKey<PlacedFeature> RHYOLITE_ROCK_PLACED   = registerKey("rhyolite_rock_placed");
    public static final ResourceKey<PlacedFeature> GNEISS_ROCK_PLACED     = registerKey("gneiss_rock_placed");
    public static final ResourceKey<PlacedFeature> TRAVERTINE_ROCK_PLACED = registerKey("travertine_rock_placed");

    // --- AUTUMNAL TAIGA ---
    public static final ResourceKey<PlacedFeature> GOLDEN_ASPEN_BIRCH_PLACED  = registerKey("golden_aspen_birch_placed");
    public static final ResourceKey<PlacedFeature> SMALL_PINE_PLACED         = registerKey("small_autumnal_pine_placed");
    public static final ResourceKey<PlacedFeature> AUTUMNAL_VEGETATION_PLACED = registerKey("autumnal_vegetation_placed");
    public static final ResourceKey<PlacedFeature> AUTUMNAL_FLOWERS_PLACED   = registerKey("autumnal_flowers_placed");
    public static final ResourceKey<PlacedFeature> AUTUMNAL_PUMPKIN_PLACED   = registerKey("autumnal_pumpkin_placed");
    public static final ResourceKey<PlacedFeature> AUTUMNAL_LEAF_PILE_PLACED = registerKey("autumnal_leaf_pile_placed");
    public static final ResourceKey<PlacedFeature> MYRTLE_LEAF_PILE_PLACED = registerKey("myrtle_leaf_pile_placed");
    public static final ResourceKey<PlacedFeature> RED_MYRTLE_LEAF_PILE_PLACED = registerKey("red_myrtle_leaf_pile_placed");
    public static final ResourceKey<PlacedFeature> PURPLE_MYRTLE_LEAF_PILE_PLACED = registerKey("purple_myrtle_leaf_pile_placed");
    public static final ResourceKey<PlacedFeature> PAULOWNIA_LEAF_PILE_PLACED = registerKey("paulownia_leaf_pile_placed");
    public static final ResourceKey<PlacedFeature> AUTUMNAL_BOULDER_PLACED   = registerKey("autumnal_boulder_placed");
    public static final ResourceKey<PlacedFeature> MUSHROOM_PATCH_PLACED     = registerKey("mushroom_patch_placed");
    public static final ResourceKey<PlacedFeature> HUGE_MUSHROOM_COMMON_PLACED = registerKey("huge_mushroom_common_placed");
    public static final ResourceKey<PlacedFeature> AUTUMNAL_DEAD_BUSH        = registerKey("autumnal_dead_bush");

    // --- MYRTLE FIELDS ---
    public static final ResourceKey<PlacedFeature> MYRTLE_GRASS_PLACED    = registerKey("myrtle_grass_placed");
    public static final ResourceKey<PlacedFeature> MYRTLE_FLOWERS_PLACED  = registerKey("myrtle_flowers_placed");

    public static final ResourceKey<PlacedFeature> MYRTLE_TREES_PLACED    = registerKey("myrtle_trees_placed");

    public static final ResourceKey<PlacedFeature> MYRTLE_TALL_GRASS      = registerKey("myrtle_tall_grass");
    public static final ResourceKey<PlacedFeature> MYRTLE_MELON           = registerKey("myrtle_melon");

    // --- ROYAL FOREST ---
    public static final ResourceKey<PlacedFeature> PAULOWNIA_TREE_PLACED     = registerKey("paulownia_tree_placed");
    public static final ResourceKey<PlacedFeature> ROYAL_FLOWER_PATCH_PLACED = registerKey("royal_flower_patch_placed");
    public static final ResourceKey<PlacedFeature> IRIS_PLACED               = registerKey("iris_placed");
    public static final ResourceKey<PlacedFeature> BLEEDING_HEART_PLACED     = registerKey("bleeding_heart_placed");
    public static final ResourceKey<PlacedFeature> SILVER_SAGE_PLACED        = registerKey("silver_sage_placed");
    public static final ResourceKey<PlacedFeature> FLORAL_FAIRY_RING_PLACED  = registerKey("floral_fairy_ring_placed");
    public static final ResourceKey<PlacedFeature> ROYAL_TALL_GRASS          = registerKey("royal_tall_grass");
    public static final ResourceKey<PlacedFeature> FOREST_FALLEN_LOG_PLACED  = registerKey("forest_fallen_log_placed");
    public static final ResourceKey<PlacedFeature> FOREST_BOULDER_PLACED     = registerKey("forest_boulder_placed");

    // --- BLUE GROVE ---
    public static final ResourceKey<PlacedFeature> BLUESPRUCE_TAIGA_PLACED_KEY  = registerKey("bluespruce_taiga_placed");
    public static final ResourceKey<PlacedFeature> BLUE_FROST_SPRUCE_PLACED     = registerKey("blue_frost_spruce_placed");
    public static final ResourceKey<PlacedFeature> BLUE_RHODODENDRON_PLACED     = registerKey("blue_rhododendron_placed");
    public static final ResourceKey<PlacedFeature> BLUE_FERN_PLACED             = registerKey("blue_fern_placed");
    public static final ResourceKey<PlacedFeature> BLUE_ASPEN_PLACED            = registerKey("blue_aspen_placed");
    public static final ResourceKey<PlacedFeature> MEGA_BLUE_SPRUCE_PLACED_KEY  = registerKey("mega_blue_spruce_placed");
    public static final ResourceKey<PlacedFeature> MEGA_BLUE_ELDER_PLACED_KEY   = registerKey("mega_blue_elder_placed");
    public static final ResourceKey<PlacedFeature> BLUE_SPRUCE_SHRUB_PLACED     = registerKey("blue_spruce_shrub_placed");
    public static final ResourceKey<PlacedFeature> SILVERBIRCH_GROVE_PLACED     = registerKey("silverbirch_grove_placed");
    public static final ResourceKey<PlacedFeature> SILVERBIRCH_GLADE_PLACED     = registerKey("silverbirch_glade_placed");
    public static final ResourceKey<PlacedFeature> SILVERBIRCH_MEADOW_PLACED    = registerKey("silverbirch_meadow_placed");
    public static final ResourceKey<PlacedFeature> HEATH_SCRUB_PLACED           = registerKey("heath_scrub_placed");
    public static final ResourceKey<PlacedFeature> MANZANITA_PLACED             = registerKey("manzanita_placed");
    public static final ResourceKey<PlacedFeature> CHAPARRAL_POPPY_FIELD_PLACED = registerKey("chaparral_poppy_field_placed");
    public static final ResourceKey<PlacedFeature> CHAPARRAL_SCRUB_PLACED       = registerKey("chaparral_scrub_placed");
    public static final ResourceKey<PlacedFeature> CHAPARRAL_SHRUB_PLACED       = registerKey("chaparral_shrub_placed");
    public static final ResourceKey<PlacedFeature> CHAPARRAL_OAK_PLACED         = registerKey("chaparral_oak_placed");
    public static final ResourceKey<PlacedFeature> CHAPARRAL_FLOWERS_PLACED     = registerKey("chaparral_flowers_placed");
    public static final ResourceKey<PlacedFeature> HEATH_TOR_PLACED             = registerKey("heath_tor_placed");
    public static final ResourceKey<PlacedFeature> FEN_MOSS_PLACED               = registerKey("fen_moss_placed");
    public static final ResourceKey<PlacedFeature> FEN_MANGROVE_PLACED           = registerKey("fen_mangrove_placed");
    public static final ResourceKey<PlacedFeature> FEN_TALL_GRASS_PLACED         = registerKey("fen_tall_grass_placed");
    public static final ResourceKey<PlacedFeature> FEN_FERN_PLACED               = registerKey("fen_fern_placed");
    public static final ResourceKey<PlacedFeature> FEN_FLOWERS_PLACED            = registerKey("fen_flowers_placed");
    public static final ResourceKey<PlacedFeature> FEN_CANE_PLACED               = registerKey("fen_cane_placed");
    public static final ResourceKey<PlacedFeature> FEN_REEDS_PLACED              = registerKey("fen_reeds_placed");
    public static final ResourceKey<PlacedFeature> FEN_POOL_PLACED               = registerKey("fen_pool_placed");
    public static final ResourceKey<PlacedFeature> FEN_KNEES_PLACED              = registerKey("fen_knees_placed");
    public static final ResourceKey<PlacedFeature> FEN_GHOST_TREES_PLACED        = registerKey("fen_ghost_trees_placed");
    public static final ResourceKey<PlacedFeature> HEATH_BOG_POOL_PLACED        = registerKey("heath_bog_pool_placed");
    public static final ResourceKey<PlacedFeature> HEATH_WILDFLOWERS_PLACED     = registerKey("heath_wildflowers_placed");
    public static final ResourceKey<PlacedFeature> CHAPARRAL_ROCK_PLACED        = registerKey("chaparral_rock_placed");
    public static final ResourceKey<PlacedFeature> BLUE_BOULDER_FIELD_PLACED    = registerKey("blue_boulder_field_placed");
    public static final ResourceKey<PlacedFeature> BLUE_POOL_PLACED             = registerKey("blue_pool_placed");
    public static final ResourceKey<PlacedFeature> BLUE_STUMP_PLACED            = registerKey("blue_stump_placed");
    public static final ResourceKey<PlacedFeature> BLUE_MUSHROOM_PLACED         = registerKey("blue_mushroom_placed");
    public static final ResourceKey<PlacedFeature> BLUE_FROST_MEADOW_PLACED     = registerKey("blue_frost_meadow_placed");
    public static final ResourceKey<PlacedFeature> BLUE_LUPINE_PLACED           = registerKey("blue_lupine_placed");
    public static final ResourceKey<PlacedFeature> BLUE_SNOW_BOUGHS_PLACED      = registerKey("blue_snow_boughs_placed");
    public static final ResourceKey<PlacedFeature> BLUE_SNAG_PLACED             = registerKey("blue_snag_placed");
    public static final ResourceKey<PlacedFeature> FALLEN_BLUE_LOG_PLACED       = registerKey("fallen_blue_log_placed");
    public static final ResourceKey<PlacedFeature> BLUE_ERRATIC_PLACED          = registerKey("blue_erratic_placed");
    public static final ResourceKey<PlacedFeature> BLUE_MOSSY_ROCK_PLACED       = registerKey("blue_mossy_rock_placed");
    public static final ResourceKey<PlacedFeature> BLUE_GROVE_MEADOW_PLACED     = registerKey("blue_grove_meadow_placed");
    public static final ResourceKey<PlacedFeature> BLUE_GROVE_BERRIES_PLACED    = registerKey("blue_grove_berries_placed");
    public static final ResourceKey<PlacedFeature> BLUE_GROVE_GRASS_PLACED      = registerKey("blue_grove_grass_placed");
    public static final ResourceKey<PlacedFeature> OZARK_FLOWER_PATCH_PLACED = registerKey("ozark_flower_patch_placed");
    public static final ResourceKey<PlacedFeature> BLUE_GROVE_FLOWER_PATCH_PLACED = registerKey("blue_grove_flower_patch_placed");
    public static final ResourceKey<PlacedFeature> ASTER_PETALS_PLACED          = registerKey("aster_petals_placed");
    public static final ResourceKey<PlacedFeature> OXEYE_DAISY_PLACED           = registerKey("oxeye_daisy_placed");
    public static final ResourceKey<PlacedFeature> BLUE_GROVE_SNOW_PLACED_KEY   = registerKey("blue_grove_snow_placed");
    public static final ResourceKey<PlacedFeature> SILVER_FOX_DEN_PLACED        = registerKey("silver_fox_den_placed");
    public static final ResourceKey<PlacedFeature> BLUE_GROVE_LARGE_FERN        = registerKey("blue_grove_large_fern");

    // --- HEATH ---
    public static final ResourceKey<PlacedFeature> HEATH_POND_PLACED      = registerKey("heath_pond_placed");

    // --- MYRTLE FIELDS, ROYAL FOREST AND RIVERS ---
    public static final ResourceKey<PlacedFeature> MYRTLE_POND_PLACED = registerKey("myrtle_pond_placed");
    public static final ResourceKey<PlacedFeature> MYRTLE_GROVES = registerKey("myrtle_groves");
    public static final ResourceKey<PlacedFeature> MYRTLE_SHRUBS = registerKey("myrtle_shrubs");
    public static final ResourceKey<PlacedFeature> RED_MYRTLE_SHRUBS = registerKey("red_myrtle_shrubs");
    public static final ResourceKey<PlacedFeature> PURPLE_MYRTLE_SHRUBS = registerKey("purple_myrtle_shrubs");
    public static final ResourceKey<PlacedFeature> MYRTLE_BOULDERS = registerKey("myrtle_boulders");
    public static final ResourceKey<PlacedFeature> MYRTLE_DRY_PATCHES = registerKey("myrtle_dry_patches");
    public static final ResourceKey<PlacedFeature> MYRTLE_POND_LILIES = registerKey("myrtle_pond_lilies");
    public static final ResourceKey<PlacedFeature> MYRTLE_HEDGE_PLACED = registerKey("myrtle_hedge_placed");
    public static final ResourceKey<PlacedFeature> MYRTLE_SWEET_BERRIES = registerKey("myrtle_sweet_berries");
    public static final ResourceKey<PlacedFeature> MYRTLE_BLUEBERRIES = registerKey("myrtle_blueberries");
    public static final ResourceKey<PlacedFeature> MYRTLE_DRIFTS = registerKey("myrtle_drifts");
    public static final ResourceKey<PlacedFeature> MYRTLE_BEE_TREES = registerKey("myrtle_bee_trees");
    public static final ResourceKey<PlacedFeature> ROYAL_BOULDERS = registerKey("royal_boulders");
    public static final ResourceKey<PlacedFeature> ROYAL_GLADES = registerKey("royal_glades");
    public static final ResourceKey<PlacedFeature> ROYAL_BROWN_MUSHROOMS = registerKey("royal_brown_mushrooms");
    public static final ResourceKey<PlacedFeature> ROYAL_RED_MUSHROOMS = registerKey("royal_red_mushrooms");
    public static final ResourceKey<PlacedFeature> ROYAL_CANOPY_TREES = registerKey("royal_canopy_trees");
    public static final ResourceKey<PlacedFeature> ROYAL_VINES = registerKey("royal_vines");
    public static final ResourceKey<PlacedFeature> ROYAL_PETAL_GROUND = registerKey("royal_petal_ground");
    public static final ResourceKey<PlacedFeature> ROYAL_POND_PLACED = registerKey("royal_pond_placed");
    public static final ResourceKey<PlacedFeature> ROYAL_WISTERIA = registerKey("royal_wisteria");
    public static final ResourceKey<PlacedFeature> ROYAL_GROVES = registerKey("royal_groves");
    public static final ResourceKey<PlacedFeature> ROYAL_GRAND_TREES = registerKey("royal_grand_trees");
    public static final ResourceKey<PlacedFeature> ROYAL_LOGS_X = registerKey("royal_logs_x");
    public static final ResourceKey<PlacedFeature> ROYAL_LOGS_Z = registerKey("royal_logs_z");
    public static final ResourceKey<PlacedFeature> ROYAL_MOSS = registerKey("royal_moss");
    public static final ResourceKey<PlacedFeature> ROYAL_BLUEBERRIES = registerKey("royal_blueberries");
    public static final ResourceKey<PlacedFeature> ROYAL_AZALEAS = registerKey("royal_azaleas");
    public static final ResourceKey<PlacedFeature> ROYAL_GARDENS = registerKey("royal_gardens");
    public static final ResourceKey<PlacedFeature> ROYAL_HUGE_RED = registerKey("royal_huge_red_mushrooms");
    public static final ResourceKey<PlacedFeature> ROYAL_HUGE_BROWN = registerKey("royal_huge_brown_mushrooms");
    public static final ResourceKey<PlacedFeature> ROYAL_ROOTS = registerKey("royal_hanging_roots");
    public static final ResourceKey<PlacedFeature> PLAINS_COPSES = registerKey("plains_copses");
    public static final ResourceKey<PlacedFeature> PLAINS_LONE_TREES = registerKey("plains_lone_trees");
    public static final ResourceKey<PlacedFeature> PLAINS_WILDFLOWERS_PLACED = registerKey("plains_wildflowers_placed");
    public static final ResourceKey<PlacedFeature> PLAINS_TALL_GRASS = registerKey("plains_tall_grass");
    public static final ResourceKey<PlacedFeature> PLAINS_BERRIES = registerKey("plains_berries");
    public static final ResourceKey<PlacedFeature> PLAINS_POND_PLACED = registerKey("plains_pond");
    public static final ResourceKey<PlacedFeature> PLAINS_BOULDERS = registerKey("plains_boulders");
    public static final ResourceKey<PlacedFeature> ROYAL_SPRINGS = registerKey("royal_springs");
    public static final ResourceKey<PlacedFeature> RIVER_KELP_POOLS = registerKey("river_kelp_pools");
    public static final ResourceKey<PlacedFeature> RIVER_LILY_PADS = registerKey("river_lily_pads");
    public static final ResourceKey<PlacedFeature> RIVER_BANK_CANE = registerKey("river_bank_cane");
    public static final ResourceKey<PlacedFeature> RIVER_BANK_REEDS = registerKey("river_bank_reeds");
    public static final ResourceKey<PlacedFeature> RIVER_BANK_FERNS = registerKey("river_bank_ferns");
    public static final ResourceKey<PlacedFeature> HEATHER_PATCH_PLACED   = registerKey("heather_placed");
    public static final ResourceKey<PlacedFeature> HEATHER_PETALS_PLACED  = registerKey("heather_petals_placed");
    public static final ResourceKey<PlacedFeature> HEATH_GRASS_PLACED     = registerKey("heath_grass_placed");
    public static final ResourceKey<PlacedFeature> ALLIUM_PATCH_PLACED    = registerKey("allium_patch_placed");
    public static final ResourceKey<PlacedFeature> HEATH_WATERLILY        = registerKey("heath_waterlily");
    public static final ResourceKey<PlacedFeature> HEATH_GRASS_PLAIN      = registerKey("heath_grass_plain");

    // --- AEGEAN ---
    public static final ResourceKey<PlacedFeature> OLIVE_TREE_PLACED_KEY      = registerKey("olive_tree_placed");
    public static final ResourceKey<PlacedFeature> LAVENDER_PATCH_PLACED      = registerKey("lavender_placed");
    public static final ResourceKey<PlacedFeature> LAVENDER_PETALS_PLACED     = registerKey("lavender_petals_placed");
    public static final ResourceKey<PlacedFeature> CALCITE_BOULDER_PLACED     = registerKey("calcite_boulder_placed");
    public static final ResourceKey<PlacedFeature> MEDITERRANEAN_GRASS_PLACED = registerKey("mediterranean_grass_placed");
    public static final ResourceKey<PlacedFeature> AEGEAN_SUNFLOWER           = registerKey("aegean_sunflower");
    public static final ResourceKey<PlacedFeature> AEGEAN_SUGAR_CANE          = registerKey("aegean_sugar_cane");

    // --- MAQUIS ---
    public static final ResourceKey<PlacedFeature> MAQUIS_SHRUB_PLACED_KEY = registerKey("maquis_shrub_placed");
    public static final ResourceKey<PlacedFeature> MAQUIS_SUNFLOWER        = registerKey("maquis_sunflower");
    public static final ResourceKey<PlacedFeature> MAQUIS_SUGAR_CANE       = registerKey("maquis_sugar_cane");
    public static final ResourceKey<PlacedFeature> RIVERINE_SHRUB_PLACED = registerKey("riverine_shrub_placed");
    public static final ResourceKey<PlacedFeature> FOREST_SHRUBS_PLACED = registerKey("forest_shrubs_placed");
    public static final ResourceKey<PlacedFeature> FLOWER_FOREST_TREES_PLACED   = registerKey("flower_forest_trees_placed");
    public static final ResourceKey<PlacedFeature> FOREST_CLEARING_GRASS_PLACED = registerKey("forest_clearing_grass_placed");
    public static final ResourceKey<PlacedFeature> FOREST_FERNS_PLACED          = registerKey("forest_ferns_placed");
    public static final ResourceKey<PlacedFeature> FOREST_BERRIES_PLACED        = registerKey("forest_berries_placed");
    public static final ResourceKey<PlacedFeature> FOREST_MUSHROOMS_PLACED      = registerKey("forest_mushrooms_placed");
    public static final ResourceKey<PlacedFeature> FLOWER_MEADOW_PLACED         = registerKey("flower_meadow_placed");
    public static final ResourceKey<PlacedFeature> FLOWER_MEADOW_TALL_PLACED    = registerKey("flower_meadow_tall_placed");
    // --- ANDEAN HILLS ---
    // Note: ANDEAN_VEGETATION height clamp (Y 80-180) is intentional — andesite surface rules
    // only apply at high altitude, so vegetation is restricted to match that zone.
    public static final ResourceKey<PlacedFeature> ANDEAN_SPIRE_PLACED_KEY = registerKey("andean_spire_placed");
    /** One tree of each wood, placed as the village decor and tree pools expect: no spread, only a check that it can grow there. */
    public static final java.util.Map<String, ResourceKey<PlacedFeature>> VILLAGE_TREES = villageTrees();

    private static java.util.Map<String, ResourceKey<PlacedFeature>> villageTrees() {
        java.util.Map<String, ResourceKey<PlacedFeature>> map = new java.util.LinkedHashMap<>();
        for (String name : new String[]{"teak", "balsa", "mahogany", "miombo", "willow", "rosewood", "poplar", "hickory", "red_spruce", "maple", "cypress", "alder"}) {
            map.put(name, registerKey("village_tree_" + name));
        }
        return java.util.Collections.unmodifiableMap(map);
    }
    public static final ResourceKey<PlacedFeature> BURIED_FIND_LAND_PLACED_KEY = registerKey("buried_find_land_placed");
    public static final ResourceKey<PlacedFeature> BURIED_FIND_LAKE_PLACED_KEY = registerKey("buried_find_lake_placed");
    public static final ResourceKey<PlacedFeature> ANDEAN_NEEDLE_PLACED_KEY = registerKey("andean_needle_placed");
    public static final ResourceKey<PlacedFeature> ANDEAN_STUB_PLACED_KEY = registerKey("andean_stub_placed");
    public static final ResourceKey<PlacedFeature> ANDEAN_TWIN_PLACED_KEY = registerKey("andean_twin_placed");
    public static final ResourceKey<PlacedFeature> ANDEAN_BEAR_CAVE_PLACED = registerKey("andean_bear_den_placed");
    public static final ResourceKey<PlacedFeature> TUFF_BOULDER_PLACED     = registerKey("tuff_boulder_placed");
    public static final ResourceKey<PlacedFeature> ANDEAN_GRASS_PLACED     = registerKey("andean_grass_placed");
    public static final ResourceKey<PlacedFeature> ANDEAN_VEGETATION_PLACED = registerKey("andean_vegetation_placed");

    // --- RAINFOREST ---
    public static final ResourceKey<PlacedFeature> RAINFOREST_GRASS_PLACED  = registerKey("rainforest_grass_placed");
    public static final ResourceKey<PlacedFeature> RAINFOREST_MELON         = registerKey("rainforest_melon");
    public static final ResourceKey<PlacedFeature> RAINFOREST_WATERLILY     = registerKey("rainforest_waterlily");
    public static final ResourceKey<PlacedFeature> RAINFOREST_VINES_PLACED  = registerKey("rainforest_vines_placed");
    public static final ResourceKey<PlacedFeature> RAINFOREST_STREAM_PLACED = registerKey("rainforest_stream_placed");
    public static final ResourceKey<PlacedFeature> RAINFOREST_SUGAR_CANE    = registerKey("rainforest_sugar_cane");

    // --- OZARK FOREST ---
    public static final ResourceKey<PlacedFeature> OZARK_OAK_PLACED      = registerKey("ozark_oak_placed");
    public static final ResourceKey<PlacedFeature> OZARK_HICKORY_PLACED  = registerKey("ozark_hickory_placed");
    public static final ResourceKey<PlacedFeature> OZARK_PINE_PLACED     = registerKey("ozark_pine_placed");
    public static final ResourceKey<PlacedFeature> OZARK_GRASS_PLACED    = registerKey("ozark_grass_placed");
    public static final ResourceKey<PlacedFeature> OZARK_FERN_PLACED     = registerKey("ozark_fern_placed");
    public static final ResourceKey<PlacedFeature> OZARK_BERRY_PLACED    = registerKey("ozark_berry_placed");
    public static final ResourceKey<PlacedFeature> OZARK_STREAM_PLACED   = registerKey("ozark_stream_placed");
    public static final ResourceKey<PlacedFeature> OZARK_SINKHOLE_PLACED = registerKey("ozark_sinkhole_placed");
    public static final ResourceKey<PlacedFeature> OZARK_SPRING_PLACED   = registerKey("ozark_spring_placed");
    public static final ResourceKey<PlacedFeature> OZARK_FALLEN_LOG_PLACED = registerKey("ozark_fallen_log_placed");
    public static final ResourceKey<PlacedFeature> OZARK_STUMP_PLACED     = registerKey("ozark_stump_placed");
    // Adirondack Highlands
    public static final ResourceKey<PlacedFeature> ADIRONDACK_SPRUCE_PLACED   = registerKey("adirondack_spruce_placed");
    public static final ResourceKey<PlacedFeature> ADIRONDACK_PINE_PLACED     = registerKey("adirondack_pine_placed");
    public static final ResourceKey<PlacedFeature> ADIRONDACK_BIRCH_PLACED    = registerKey("adirondack_birch_placed");
    public static final ResourceKey<PlacedFeature> ADIRONDACK_TARN_PLACED     = registerKey("adirondack_tarn_placed");
    public static final ResourceKey<PlacedFeature> ADIRONDACK_STREAM_PLACED   = registerKey("adirondack_stream_placed");
    public static final ResourceKey<PlacedFeature> ADIRONDACK_LOG_PLACED      = registerKey("adirondack_fallen_log_placed");
    public static final ResourceKey<PlacedFeature> ADIRONDACK_GRASS_PLACED    = registerKey("adirondack_grass_placed");
    public static final ResourceKey<PlacedFeature> ADIRONDACK_FERN_PLACED     = registerKey("adirondack_fern_placed");
    public static final ResourceKey<PlacedFeature> ADIRONDACK_BERRY_PLACED    = registerKey("adirondack_berry_placed");
    // Appalachian Highlands
    public static final ResourceKey<PlacedFeature> ADIRONDACK_ERRATIC_PLACED = registerKey("adirondack_erratic_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_BALD_ROCKS_PLACED = registerKey("appalachian_bald_rocks_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_BALD_OAK_PLACED = registerKey("appalachian_bald_oak_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_BALD_BERRY_PLACED = registerKey("appalachian_bald_berry_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_LAUREL_PLACED = registerKey("appalachian_laurel_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_FIR_PLACED = registerKey("appalachian_fir_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_RHODODENDRON_PLACED = registerKey("appalachian_rhododendron_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_COVE_FLOWERS_PLACED = registerKey("appalachian_cove_flowers_placed");
    public static final ResourceKey<PlacedFeature> ADIRONDACK_FROST_SPRUCE_PLACED = registerKey("adirondack_frost_spruce_placed");
    public static final ResourceKey<PlacedFeature> ADIRONDACK_KRUMMHOLZ_PLACED = registerKey("adirondack_krummholz_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_BALD_SHRUBS_PLACED = registerKey("appalachian_bald_shrubs_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_BALD_GRASS_PLACED  = registerKey("appalachian_bald_grass_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_BALD_FLOWERS_PLACED = registerKey("appalachian_bald_flowers_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_MAPLE_PLACED    = registerKey("appalachian_maple_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_OAK_PLACED      = registerKey("appalachian_oak_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_HICKORY_PLACED  = registerKey("appalachian_hickory_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_BIRCH_PLACED    = registerKey("appalachian_birch_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_SPRUCE_PLACED   = registerKey("appalachian_spruce_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_STREAM_PLACED   = registerKey("appalachian_stream_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_SPRING_PLACED   = registerKey("appalachian_spring_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_LOG_PLACED      = registerKey("appalachian_fallen_log_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_GRASS_PLACED    = registerKey("appalachian_grass_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_FERN_PLACED     = registerKey("appalachian_fern_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_FLOWER_PLACED   = registerKey("appalachian_flower_placed");
    public static final ResourceKey<PlacedFeature> APPALACHIAN_BERRY_PLACED    = registerKey("appalachian_berry_placed");
    // Autumnal Taiga revamp
    public static final ResourceKey<PlacedFeature> AUTUMNAL_FALLEN_LOG_PLACED = registerKey("autumnal_fallen_log_placed");
    public static final ResourceKey<PlacedFeature> AUTUMNAL_STUMP_PLACED      = registerKey("autumnal_stump_placed");
    public static final ResourceKey<PlacedFeature> AUTUMNAL_TARN_PLACED       = registerKey("autumnal_tarn_placed");
    public static final ResourceKey<PlacedFeature> MAPLE_PLACED               = registerKey("maple_placed");
    public static final ResourceKey<PlacedFeature> SAFFRON_ALMOND_PLACED      = registerKey("saffron_almond_placed");
    public static final ResourceKey<PlacedFeature> SAFFRON_PISTACHIO_PLACED   = registerKey("saffron_pistachio_placed");
    public static final ResourceKey<PlacedFeature> SAFFRON_POMEGRANATE_PLACED = registerKey("saffron_pomegranate_placed");
    public static final ResourceKey<PlacedFeature> SAFFRON_OASIS_PLACED       = registerKey("saffron_oasis_placed");
    public static final ResourceKey<PlacedFeature> SAFFRON_FLOWERS_PLACED     = registerKey("saffron_flowers_placed");
    public static final ResourceKey<PlacedFeature> SAFFRON_CROCUS_FIELD_PLACED = registerKey("saffron_crocus_field_placed");
    public static final ResourceKey<PlacedFeature> SAFFRON_CYPRESS_PLACED     = registerKey("saffron_cypress_placed");
    public static final ResourceKey<PlacedFeature> SAFFRON_BOULDER_PLACED     = registerKey("saffron_boulder_placed");
    public static final ResourceKey<PlacedFeature> CHANTERELLE_PLACED         = registerKey("chanterelle_placed");
    public static final ResourceKey<PlacedFeature> RED_MEGA_PLACED            = registerKey("red_mega_placed");
    public static final ResourceKey<PlacedFeature> AUTUMNAL_BRAMBLES_PLACED   = registerKey("autumnal_brambles_placed");
    public static final ResourceKey<PlacedFeature> OZARK_GREAT_OAK_PLACED  = registerKey("ozark_great_oak_placed");
    public static final ResourceKey<PlacedFeature> OZARK_SNAG_PLACED       = registerKey("ozark_snag_placed");
    public static final ResourceKey<PlacedFeature> OZARK_CEDAR_PLACED    = registerKey("ozark_cedar_placed");
    public static final ResourceKey<PlacedFeature> OZARK_WILDFLOWERS_PLACED = registerKey("ozark_wildflowers_placed");
    public static final ResourceKey<PlacedFeature> OZARK_SAGE_PLACED     = registerKey("ozark_sage_placed");
    public static final ResourceKey<PlacedFeature> OZARK_BLEEDING_HEART_PLACED = registerKey("ozark_bleeding_heart_placed");
    public static final ResourceKey<PlacedFeature> OZARK_IRIS_PLACED     = registerKey("ozark_iris_placed");

    // --- CYPRESS FEN ---
    public static final ResourceKey<PlacedFeature> CYPRESS_TREE_PLACED     = registerKey("cypress_tree_placed");
    public static final ResourceKey<PlacedFeature> CYPRESS_LILY_PLACED     = registerKey("cypress_lily_placed");
    public static final ResourceKey<PlacedFeature> FEN_MUSHROOM_PLACED     = registerKey("fen_mushroom_placed");
    public static final ResourceKey<PlacedFeature> CYPRESS_WATERLILY       = registerKey("cypress_waterlily");
    // Slightly reduced from count 10 → 7 to be less dense than Heath while still lush
    public static final ResourceKey<PlacedFeature> CYPRESS_GRASS_PLACED    = registerKey("cypress_grass_placed");

    // --- MIRROR MIRE ---
    public static final ResourceKey<PlacedFeature> MIRROR_MIRE_TREES   = registerKey("mirror_mire_trees");
    public static final ResourceKey<PlacedFeature> SUNKEN_LOG_PLACED    = registerKey("sunken_log_placed");
    public static final ResourceKey<PlacedFeature> MIRROR_ICE_PLACED    = registerKey("mirror_ice_placed");
    public static final ResourceKey<PlacedFeature> FROSTED_REEDS_PLACED = registerKey("frosted_reeds_placed");
    public static final ResourceKey<PlacedFeature> MIRROR_WATERLILY     = registerKey("mirror_waterlily");
    public static final ResourceKey<PlacedFeature> MIRROR_DEAD_BUSH     = registerKey("mirror_dead_bush");

    // --- SAFFRON GROVE ---
    public static final ResourceKey<PlacedFeature> SAFFRON_VEGETATION_PLACED = registerKey("saffron_vegetation_placed");

    // --- AMBER SANDS ---
    public static final ResourceKey<PlacedFeature> AMBER_SANDS_VEGETATION_PLACED = registerKey("amber_sands_vegetation_placed");

    // --- CALDERA GROTTO ---
    // Note: the Peridot Spring is deliberately common (rarity 3) - it defines the caldera floor.
    public static final ResourceKey<PlacedFeature> GROTTO_TREE_PLACED      = registerKey("grotto_tree_placed");
    public static final ResourceKey<PlacedFeature> PERIDOT_SPRING_PLACED   = registerKey("peridot_spring_placed");
    public static final ResourceKey<PlacedFeature> GEOTHERMAL_VENT_PLACED  = registerKey("geothermal_vent_placed");
    public static final ResourceKey<PlacedFeature> GROTTO_VEGETATION_PLACED = registerKey("grotto_vegetation_placed");
    public static final ResourceKey<PlacedFeature> CLIFF_SPIKE_PLACED      = registerKey("cliff_spike_placed");
    public static final ResourceKey<PlacedFeature> CALDERA_SPIKE_PLACED    = registerKey("caldera_spike_placed");
    public static final ResourceKey<PlacedFeature> OBSIDIAN_COLUMN_PLACED  = registerKey("obsidian_column_placed");
    // --- AMBER SANDS ROCKS ---
    public static final ResourceKey<PlacedFeature> AMBER_HOODOO_PLACED     = registerKey("amber_hoodoo_placed");
    public static final ResourceKey<PlacedFeature> AMBER_ARCH_PLACED       = registerKey("amber_arch_placed");
    public static final ResourceKey<PlacedFeature> GIANT_BONES_PLACED      = registerKey("giant_bones_placed");
    public static final ResourceKey<PlacedFeature> AMBER_DUNES_PLACED      = registerKey("amber_dunes_placed");
    public static final ResourceKey<PlacedFeature> PETRIFIED_CACTUS_PLACED = registerKey("petrified_cactus_placed");
    public static final ResourceKey<PlacedFeature> AMBER_SCRUB_PLACED      = registerKey("amber_scrub_placed");
    // --- CLOUD FOREST ---
    public static final ResourceKey<PlacedFeature> CLOUD_ELFIN_PLACED      = registerKey("cloud_elfin_placed");
    public static final ResourceKey<PlacedFeature> CLOUD_TREE_FERN_PLACED  = registerKey("cloud_tree_fern_placed");
    public static final ResourceKey<PlacedFeature> CLOUD_POOL_PLACED       = registerKey("cloud_pool_placed");
    public static final ResourceKey<PlacedFeature> CLOUD_GIANT_PLACED      = registerKey("cloud_giant_placed");
    public static final ResourceKey<PlacedFeature> CLOUD_TREE_PLACED       = registerKey("cloud_tree_placed");
    public static final ResourceKey<PlacedFeature> CLOUD_UNDERGROWTH_PLACED = registerKey("cloud_undergrowth_placed");
    // --- RIVERINE OASIS ---
    public static final ResourceKey<PlacedFeature> RIVERINE_ALMOND_PLACED     = registerKey("riverine_almond_placed");
    public static final ResourceKey<PlacedFeature> RIVERINE_PISTACHIO_PLACED  = registerKey("riverine_pistachio_placed");
    public static final ResourceKey<PlacedFeature> RIVERINE_REEDS_PLACED      = registerKey("riverine_reeds_placed");
    public static final ResourceKey<PlacedFeature> RIVERINE_LOG_PLACED        = registerKey("riverine_log_placed");
    public static final ResourceKey<PlacedFeature> RIVERINE_ROCK_PLACED       = registerKey("riverine_rock_placed");
    public static final ResourceKey<PlacedFeature> RIVERINE_FIG_PLACED      = registerKey("riverine_fig_placed");
    public static final ResourceKey<PlacedFeature> RIVERINE_CROWN_PLACED    = registerKey("riverine_crown_placed");
    public static final ResourceKey<PlacedFeature> RIVERINE_UNDERGROWTH_PLACED = registerKey("riverine_undergrowth_placed");
    public static final ResourceKey<PlacedFeature> AMBER_COPPER_PLACED     = registerKey("amber_copper_placed");
    public static final ResourceKey<PlacedFeature> AMBER_GOLD_PLACED       = registerKey("amber_gold_placed");
    public static final ResourceKey<PlacedFeature> AMBER_OASIS_PLACED      = registerKey("amber_oasis_placed");
    // --- ANDEAN CAIRNS ---
    public static final ResourceKey<PlacedFeature> ANDEAN_QUENUA_PLACED     = registerKey("andean_quenua_placed");
    public static final ResourceKey<PlacedFeature> ANDEAN_KRUMMHOLZ_PLACED  = registerKey("andean_krummholz_placed");
    public static final ResourceKey<PlacedFeature> ANDEAN_TARN_PLACED       = registerKey("andean_tarn_placed");
    public static final ResourceKey<PlacedFeature> ANDEAN_TALUS_PLACED      = registerKey("andean_talus_placed");
    public static final ResourceKey<PlacedFeature> ANDEAN_STREAM_PLACED     = registerKey("andean_stream_placed");
    public static final ResourceKey<PlacedFeature> ANDEAN_FLOWERS_PLACED    = registerKey("andean_flowers_placed");
    public static final ResourceKey<PlacedFeature> ANDEAN_PUYA_PLACED       = registerKey("andean_puya_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_TREE_PLACED = registerKey("miombo_tree_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_SCRUB_PLACED = registerKey("miombo_scrub_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_GROUND_PLACED = registerKey("miombo_ground_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_TALL_PLACED = registerKey("miombo_tall_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_FLOWERS_PLACED = registerKey("miombo_flowers_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_LOG_PLACED = registerKey("miombo_log_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_MOUND_PLACED = registerKey("miombo_mound_placed");
    public static final ResourceKey<PlacedFeature> PRAIRIE_BUTTE_PLACED = registerKey("prairie_butte_placed");
    public static final ResourceKey<PlacedFeature> PRAIRIE_BOULDER_PLACED = registerKey("prairie_boulder_placed");
    public static final ResourceKey<PlacedFeature> PRAIRIE_SHRUB_PLACED = registerKey("prairie_shrub_placed");
    public static final ResourceKey<PlacedFeature> PRAIRIE_GRASS_PLACED = registerKey("prairie_grass_placed");
    public static final ResourceKey<PlacedFeature> PRAIRIE_FLOWERS_PLACED = registerKey("prairie_flowers_placed");
    public static final ResourceKey<PlacedFeature> DESERT_BUTTE_PLACED = registerKey("desert_butte_placed");
    public static final ResourceKey<PlacedFeature> DESERT_ROCK_PLACED = registerKey("desert_rock_placed");
    public static final ResourceKey<PlacedFeature> DESERT_FLOWERS_PLACED = registerKey("desert_flowers_placed");
    public static final ResourceKey<PlacedFeature> SAHEL_BAOBAB_PLACED         = registerKey("sahel_baobab_placed");
    public static final ResourceKey<PlacedFeature> SAHEL_UMBRELLA_PLACED       = registerKey("sahel_umbrella_placed");
    public static final ResourceKey<PlacedFeature> SAHEL_SCRUB_PLACED          = registerKey("sahel_scrub_placed");
    public static final ResourceKey<PlacedFeature> SAHEL_GRASS_PLACED          = registerKey("sahel_grass_placed");
    public static final ResourceKey<PlacedFeature> SAHEL_TALL_PLACED           = registerKey("sahel_tall_placed");
    public static final ResourceKey<PlacedFeature> SAHEL_MOUND_PLACED          = registerKey("sahel_mound_placed");
    public static final ResourceKey<PlacedFeature> SAHEL_LOG_PLACED            = registerKey("sahel_log_placed");
    public static final ResourceKey<PlacedFeature> SAHEL_BOULDER_PLACED        = registerKey("sahel_boulder_placed");
    public static final ResourceKey<PlacedFeature> MATORRAL_SHRUB_PLACED       = registerKey("matorral_shrub_placed");
    public static final ResourceKey<PlacedFeature> MATORRAL_TOR_PLACED          = registerKey("matorral_tor_placed");
    public static final ResourceKey<PlacedFeature> MATORRAL_BOULDER_PLACED      = registerKey("matorral_boulder_placed");
    public static final ResourceKey<PlacedFeature> MATORRAL_SCRUB_PLACED        = registerKey("matorral_scrub_placed");
    public static final ResourceKey<PlacedFeature> MATORRAL_GRASS_PLACED        = registerKey("matorral_grass_placed");
    public static final ResourceKey<PlacedFeature> MATORRAL_TALL_PLACED         = registerKey("matorral_tall_placed");
    public static final ResourceKey<PlacedFeature> MATORRAL_FLOWERS_PLACED      = registerKey("matorral_flowers_placed");
    public static final ResourceKey<PlacedFeature> ANDEAN_CAIRN_PLACED     = registerKey("andean_cairn_placed");

    // --- FUNGAL REACH ---
    public static final ResourceKey<PlacedFeature> FUNGAL_REACH_VEGETATION_PLACED = registerKey("fungal_reach_vegetation_placed");
    public static final ResourceKey<PlacedFeature> FUNGAL_CANOPY_TREE_PLACED      = registerKey("fungal_canopy_tree_placed");

    // --- MISC / SHARED ACROSS BIOMES ---
    public static final ResourceKey<PlacedFeature> RARE_ANCIENT_OAK_PLACED    = registerKey("rare_ancient_oak_placed");
    public static final ResourceKey<PlacedFeature> MOSSY_BOULDER_PLACED       = registerKey("mossy_boulder_placed");
    public static final ResourceKey<PlacedFeature> DIORITE_MAGICAL_ROCK_PLACED = registerKey("diorite_magical_rock_placed");
    public static final ResourceKey<PlacedFeature> REVAMPED_FOREST_TREES_PLACED = registerKey("revamped_forest_trees_placed");
    public static final ResourceKey<PlacedFeature> TALL_HIGHLAND_BAMBOO_PLACED = registerKey("tall_highland_bamboo_placed");
    // --- BIRCH FOREST ---
    public static final ResourceKey<PlacedFeature> FOREST_HOLLOW_LOG_PLACED     = registerKey("forest_hollow_log_placed");
    public static final ResourceKey<PlacedFeature> FOREST_STUMP_PLACED          = registerKey("forest_stump_placed");
    public static final ResourceKey<PlacedFeature> FOREST_POND_PLACED           = registerKey("forest_pond_placed");
    public static final ResourceKey<PlacedFeature> FOREST_RING_PLACED           = registerKey("forest_ring_placed");
    public static final ResourceKey<PlacedFeature> FOREST_STREAM_PLACED         = registerKey("forest_stream_placed");
    public static final ResourceKey<PlacedFeature> FOREST_ARCH_PLACED           = registerKey("forest_arch_placed");
    public static final ResourceKey<PlacedFeature> FOREST_ARCH_RARE_PLACED      = registerKey("forest_arch_rare_placed");
    public static final ResourceKey<PlacedFeature> FOREST_APIARY_PLACED         = registerKey("forest_apiary_placed");
    public static final ResourceKey<PlacedFeature> FOREST_APIARY_RARE_PLACED    = registerKey("forest_apiary_rare_placed");
    public static final ResourceKey<PlacedFeature> BIRCH_FOREST_TREES_PLACED    = registerKey("birch_forest_trees_placed");
    public static final ResourceKey<PlacedFeature> OLD_BIRCH_TREES_PLACED       = registerKey("old_birch_trees_placed");
    public static final ResourceKey<PlacedFeature> BIRCH_SHRUBS_PLACED          = registerKey("birch_shrubs_placed");
    public static final ResourceKey<PlacedFeature> SILVER_FOREST_FLOWERS_PLACED = registerKey("silver_forest_flowers_placed");

    // --- BLUEBELL WOODS ---
    public static final ResourceKey<PlacedFeature> BLUEBELL_TREES_PLACED = registerKey("bluebell_trees_placed");
    public static final ResourceKey<PlacedFeature> BLUEBELL_SHRUBS_PLACED = registerKey("bluebell_shrubs_placed");
    public static final ResourceKey<PlacedFeature> BLUEBELL_FALLEN_LOG_PLACED = registerKey("bluebell_fallen_log_placed");
    public static final ResourceKey<PlacedFeature> BLUEBELL_BOULDER_PLACED = registerKey("bluebell_boulder_placed");
    public static final ResourceKey<PlacedFeature> BLUEBELL_FLOOR_PLACED = registerKey("bluebell_floor_placed");
    public static final ResourceKey<PlacedFeature> GREAT_OAK_RING_PLACED = registerKey("great_oak_ring_placed");
    public static final ResourceKey<PlacedFeature> BLUEBELL_POND_PLACED = registerKey("bluebell_pond_placed");
    public static final ResourceKey<PlacedFeature> BLUEBELL_RUIN_PLACED = registerKey("bluebell_ruin_placed");

    // --- Thaw Meadows, Silverbirch Taiga, Larch Muskeg ---
    public static final ResourceKey<PlacedFeature> THAW_TARN_PLACED            = registerKey("thaw_tarn_placed");
    public static final ResourceKey<PlacedFeature> THAW_SNOW_PLACED            = registerKey("thaw_snow_placed");
    public static final ResourceKey<PlacedFeature> THAW_FLOWERS_PLACED         = registerKey("thaw_flowers_placed");
    public static final ResourceKey<PlacedFeature> THAW_CROCUS_PLACED          = registerKey("thaw_crocus_placed");
    public static final ResourceKey<PlacedFeature> THAW_GRASS_PLACED           = registerKey("thaw_grass_placed");
    public static final ResourceKey<PlacedFeature> MATORRAL_DOME_PLACED = registerKey("matorral_dome_placed");
    public static final ResourceKey<PlacedFeature> MATORRAL_UMBRELLA_PLACED = registerKey("matorral_umbrella_placed");
    public static final ResourceKey<PlacedFeature> MATORRAL_COLUMN_PLACED = registerKey("matorral_column_placed");
    public static final ResourceKey<PlacedFeature> SILVERBIRCH_TREES_PLACED    = registerKey("silverbirch_trees_placed");
    public static final ResourceKey<PlacedFeature> THAW_SQUILL_PLACED = registerKey("thaw_squill_placed");
    public static final ResourceKey<PlacedFeature> THAW_SPRUCE_PLACED = registerKey("thaw_spruce_placed");
    public static final ResourceKey<PlacedFeature> THAW_FROST_SPRUCE_PLACED = registerKey("thaw_frost_spruce_placed");
    public static final ResourceKey<PlacedFeature> THAW_LARCH_PLACED = registerKey("thaw_larch_placed");
    public static final ResourceKey<PlacedFeature> THAW_KRUMMHOLZ_PLACED = registerKey("thaw_krummholz_placed");
    public static final ResourceKey<PlacedFeature> THAW_BIRCH_SHRUB_PLACED = registerKey("thaw_birch_shrub_placed");
    public static final ResourceKey<PlacedFeature> THAW_FROST_BLOOM_PLACED = registerKey("thaw_frost_bloom_placed");
    public static final ResourceKey<PlacedFeature> THAW_BIRCH_PLACED = registerKey("thaw_birch_placed");
    public static final ResourceKey<PlacedFeature> THAW_SHRUB_PLACED = registerKey("thaw_shrub_placed");
    public static final ResourceKey<PlacedFeature> THAW_TALL_GRASS_PLACED = registerKey("thaw_tall_grass_placed");
    public static final ResourceKey<PlacedFeature> THAW_BLOOMS_PLACED = registerKey("thaw_blooms_placed");
    public static final ResourceKey<PlacedFeature> THAW_FERN_PLACED = registerKey("thaw_fern_placed");
    public static final ResourceKey<PlacedFeature> SILVERBIRCH_RED_PLACED = registerKey("silverbirch_red_placed");
    public static final ResourceKey<PlacedFeature> MUSKEG_POOL_PLACED = registerKey("muskeg_pool_placed");
    public static final ResourceKey<PlacedFeature> SILVERBIRCH_SHRUB_PLACED = registerKey("silverbirch_shrub_placed");
    public static final ResourceKey<PlacedFeature> SILVERBIRCH_LOG_PLACED      = registerKey("silverbirch_log_placed");
    public static final ResourceKey<PlacedFeature> SILVERBIRCH_FERN_PLACED     = registerKey("silverbirch_fern_placed");
    public static final ResourceKey<PlacedFeature> SILVERBIRCH_GRASS_PLACED    = registerKey("silverbirch_grass_placed");
    public static final ResourceKey<PlacedFeature> SILVERBIRCH_FLOWERS_PLACED  = registerKey("silverbirch_flowers_placed");
    public static final ResourceKey<PlacedFeature> SILVERBIRCH_SNOWBELLS_PLACED = registerKey("silverbirch_snowbells_placed");
    public static final ResourceKey<PlacedFeature> LARCH_PLACED                = registerKey("larch_placed");
    public static final ResourceKey<PlacedFeature> BOG_SNAG_PLACED             = registerKey("bog_snag_placed");
    public static final ResourceKey<PlacedFeature> MUSKEG_TARN_PLACED          = registerKey("muskeg_tarn_placed");
    public static final ResourceKey<PlacedFeature> MUSKEG_HUMMOCK_PLACED       = registerKey("muskeg_hummock_placed");
    public static final ResourceKey<PlacedFeature> MUSKEG_LOG_PLACED           = registerKey("muskeg_log_placed");
    public static final ResourceKey<PlacedFeature> MUSKEG_PLANTS_PLACED        = registerKey("muskeg_plants_placed");
    public static final ResourceKey<PlacedFeature> MUSKEG_BERRIES_PLACED       = registerKey("muskeg_berries_placed");
    public static final ResourceKey<PlacedFeature> MUSKEG_GRASS_PLACED         = registerKey("muskeg_grass_placed");

    // --- BLACKWOOD FOREST ---
    public static final ResourceKey<PlacedFeature> FEN_TUPELO_PLACED          = registerKey("fen_tupelo_placed");
    public static final ResourceKey<PlacedFeature> FEN_POND_CYPRESS_PLACED    = registerKey("fen_pond_cypress_placed");
    public static final ResourceKey<PlacedFeature> FEN_BUTTONBUSH_PLACED      = registerKey("fen_buttonbush_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_SPRUCE_PLACED     = registerKey("blackwood_spruce_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_GREAT_PLACED      = registerKey("blackwood_great_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_PINE_PLACED       = registerKey("blackwood_pine_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_SNAG_PLACED       = registerKey("blackwood_snag_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_SHRUB_PLACED      = registerKey("blackwood_shrub_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_LAKE_PLACED       = registerKey("blackwood_lake_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_POOL_PLACED       = registerKey("blackwood_pool_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_LAKE_REEDS_PLACED = registerKey("blackwood_lake_reeds_placed");
    public static final ResourceKey<PlacedFeature> JUNGLE_JACARANDA_PLACED     = registerKey("sparse_jungle_jacaranda_placed");
    public static final ResourceKey<PlacedFeature> SAVANNA_BAOBAB_PLACED      = registerKey("savanna_baobab_placed");
    public static final ResourceKey<PlacedFeature> SAVANNA_UMBRELLA_PLACED    = registerKey("savanna_umbrella_placed");
    public static final ResourceKey<PlacedFeature> SAVANNA_SCRUB_PLACED       = registerKey("savanna_scrub_placed");
    public static final ResourceKey<PlacedFeature> SAVANNA_MOUND_PLACED       = registerKey("savanna_mound_placed");
    public static final ResourceKey<PlacedFeature> SAVANNA_POOL_PLACED        = registerKey("savanna_pool_placed");
    public static final ResourceKey<PlacedFeature> SAVANNA_LOG_PLACED         = registerKey("savanna_log_placed");
    public static final ResourceKey<PlacedFeature> SAVANNA_BOULDER_PLACED     = registerKey("savanna_boulder_placed");
    public static final ResourceKey<PlacedFeature> SAVANNA_GRASS_PLACED       = registerKey("savanna_grass_placed");
    public static final ResourceKey<PlacedFeature> SAVANNA_TALL_PLACED        = registerKey("savanna_tall_placed");
    public static final ResourceKey<PlacedFeature> SAVANNA_FLOWERS_PLACED     = registerKey("savanna_flowers_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_MOSS_PLACED       = registerKey("blackwood_moss_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_STUMP_PLACED      = registerKey("blackwood_stump_placed");
    public static final ResourceKey<PlacedFeature> MUSKEG_SNOW_PLACED          = registerKey("muskeg_snow_placed");
    public static final ResourceKey<PlacedFeature> MUSKEG_ICE_PLACED           = registerKey("muskeg_ice_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_LAKE_LILIES_PLACED = registerKey("blackwood_lake_lilies_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_LOG_PLACED        = registerKey("blackwood_log_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_FLOOR_PLACED      = registerKey("blackwood_floor_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_MUSHROOMS_PLACED  = registerKey("blackwood_mushrooms_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_HUCKLEBERRY_PLACED = registerKey("blackwood_huckleberry_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_FERN_PLACED       = registerKey("blackwood_fern_placed");
    public static final ResourceKey<PlacedFeature> BLACKWOOD_GRASS_PLACED      = registerKey("blackwood_grass_placed");

    /** Where each rock's boulders are placed, keyed by rock name. */
    public static final java.util.Map<String, ResourceKey<PlacedFeature>> ROCK_BOULDERS = new java.util.LinkedHashMap<>();
    static {
        for (String rock : "marble limestone slate serpentinite rhyolite gneiss travertine chalk shale soapstone".split(" ")) {
            ROCK_BOULDERS.put(rock, registerKey(rock + "_boulder_placed"));
        }
    }

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        gateSource = "trees";
        NTPlacedTrees.bootstrap(context);
        gateSource = "plants";
        NTPlacedPlants.bootstrap(context);
        gateSource = "terrain";
        NTPlacedTerrain.bootstrap(context);
        NTGeologyWorldgen.placed(context);
        SahelFeatures.placed(context);
        MiomboFeatures.placed(context);
        PrairieScrubFeatures.placed(context);
        MonsoonForestFeatures.placed(context);
        MoraineHillsFeatures.placed(context);
        PiedmontFeatures.placed(context);
        WillowBottomlandFeatures.placed(context);
        AlderCarrFeatures.placed(context);
        SilverbirchTaigaFeatures.placed(context);
        LarchMuskegFeatures.placed(context);
        gateSource = "landmarks";
        net.candyperfumeboy.novamterram.worldgen.biome.features.landmark.Landmarks.placed(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveEntrance.placed(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.shore.ShoreGrowth.placed(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.meadow.MeadowFeatures.placed(context);
        gateSource = "terrain";
        net.candyperfumeboy.novamterram.worldgen.biome.features.jungle.SparseJungleFeatures.placed(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.jungle.JungleFeatures.placed(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.rainforest.RainforestFeatures.placed(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.karst.KarstJungleFeatures.placed(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.taiga.ConiferSaplingFeatures.placed(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.taiga.TaigaFeatures.placed(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.darkforest.DarkForestFeatures.placed(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.swamp.SwampFeatures.placed(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.coldcoast.ColdCoastFeatures.placed(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.mushroomfields.MushroomFieldsFeatures.placed(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.placed(context);
        KarstJungleFeatures.placedScenery(context);
        FjordCoastFeatures.placed(context);
        ThawMeadowsFeatures.placed(context);
        JoshuaTreeMesaFeatures.placed(context);
        CranberryBogFeatures.placed(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.den.BurrowFeatures.placed(context);
        net.candyperfumeboy.novamterram.worldgen.biome.features.monsoon.MonsoonCanopyFeatures.placed(context);
        gateSource = null;
        net.candyperfumeboy.novamterram.worldgen.biome.features.savanna.SavannaFeatures.variants(context);
    }

    /** Every placed feature built through register(), so a biome-specific copy can be made of it. */
    public static final java.util.Map<ResourceKey<PlacedFeature>, PlacedFeature> BUILT = new java.util.HashMap<>();

    /** Which file is being registered right now; used to pick each feature's config group. */
    private static String gateSource = null;

    /** Sets which config group the next registered features belong to (used by the biome feature classes). */
    public static void gate(String group) {
        gateSource = group;
    }

    private static final String[] ROCK_NAMES = {"marble", "limestone", "slate", "serpentinite", "rhyolite", "gneiss", "travertine", "chalk", "shale", "soapstone"};

    private static String groupFor(ResourceKey<PlacedFeature> key) {
        String name = key.location().getPath();
        String base = baseGroup(key);
        StringBuilder group = new StringBuilder(base);
        // Per-rock switches (see Config): a feature that only exists because of one rock is tied to its switch
        for (String rock : ROCK_NAMES) {
            if (name.startsWith(rock + "_rock") || name.startsWith(rock + "_boulder") || name.startsWith(rock + "_dike")
                    || name.startsWith(rock + "_cave") || name.startsWith(rock + "_terraces")) {
                group.append("+rock_").append(rock);
            }
        }
        if (name.startsWith("contact_marble") || name.startsWith("calcite_boulder")) group.append("+rock_marble");
        if (name.startsWith("travertine_terraces")) group.append("+rock_travertine");
        if (name.startsWith("karst_arch") || name.startsWith("karst_pinnacle")) group.append("+rock_limestone");
        if (name.startsWith("fjord_stack")) group.append("+rock_gneiss");
        return group.toString();
    }

    private static String baseGroup(ResourceKey<PlacedFeature> key) {
        if ("trees".equals(gateSource) || "plants".equals(gateSource) || "mushroom".equals(gateSource)) {
            return gateSource;
        }
        String name = key.location().getPath();
        if ("landmarks".equals(gateSource)
                || name.matches(".*(_arch|_hoodoo|_spire|_butte|_tor|_cairn|_column|_dome|_umbrella|_pinnacle|_stack|_needle|_stub|_twin|giant_bones|cliff_spike)(_[a-z0-9]+)*_placed")) {
            return "landmarks";
        }
        if (name.matches(".*(pool|pond|tarn|spring|sinkhole|oasis|stream|lake|bog|waterfall).*")) {
            return "water";
        }
        return "landforms";
    }

    // ---- ore placement (count/rarity + spread + height + biome filter) ----
    static List<PlacementModifier> orePlacement(PlacementModifier countOrRarity, PlacementModifier heightRange) {
        return List.of(countOrRarity, net.minecraft.world.level.levelgen.placement.InSquarePlacement.spread(), heightRange,
                net.minecraft.world.level.levelgen.placement.BiomeFilter.biome());
    }

    static List<PlacementModifier> commonOrePlacement(int count, PlacementModifier heightRange) {
        return orePlacement(net.minecraft.world.level.levelgen.placement.CountPlacement.of(count), heightRange);
    }

    static List<PlacementModifier> rareOrePlacement(int chance, PlacementModifier heightRange) {
        return orePlacement(net.minecraft.world.level.levelgen.placement.RarityFilter.onAverageOnceEvery(chance), heightRange);
    }

    public static ResourceKey<PlacedFeature> registerKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE,
                ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, name));
    }

    public static void register(
            BootstrapContext<PlacedFeature> context,
            ResourceKey<PlacedFeature> key,
            Holder<ConfiguredFeature<?, ?>> configuration,
            List<PlacementModifier> modifiers) {
        List<PlacementModifier> gated = modifiers;
        if (gateSource != null) {
            gated = new java.util.ArrayList<>(modifiers.size() + 2);
            gated.add(NTPlacementFilter.config(groupFor(key)));   // a plain config read: first, so a switched-off group costs nothing
            gated.addAll(modifiers);
            cheapestFirst(gated);
            // Update 152: every surface landmark (buttes, spires, arches, hoodoos...) not already on the landmark grid is three times rarer
            // and only stands on dry, open, level ground: never in the sea, in a tree or beside another feature's trunk
            boolean surface = modifiers.stream().anyMatch(m -> m instanceof net.minecraft.world.level.levelgen.placement.HeightmapPlacement);
            boolean placedBySite = modifiers.stream().anyMatch(m -> m instanceof NTPlacementFilter f && f.isSiteOrGrid());
            if (surface && !placedBySite && "landmarks".equals(baseGroup(key))) {
                gated.add(1, net.minecraft.world.level.levelgen.placement.RarityFilter.onAverageOnceEvery(3));
                gated.add(NTPlacementFilter.site());
            }
        }
        PlacedFeature built = new PlacedFeature(configuration, gated);
        BUILT.put(key, built);
        context.register(key, built);
    }

    /**
     * Orders a gated feature's modifiers so the cheap tests run before the expensive ones: once the position is
     * spread and on the surface, the biome test (and our vanilla-family test, which needs the final position)
     * goes before the first block-predicate test, so attempts outside the biome stop early.
     */
    private static void cheapestFirst(List<PlacementModifier> list) {
        int biome = -1, block = -1, spread = -1, height = -1;
        for (int i = 0; i < list.size(); i++) {
            PlacementModifier m = list.get(i);
            if (m instanceof net.minecraft.world.level.levelgen.placement.BiomeFilter) biome = i;
            else if (m instanceof net.minecraft.world.level.levelgen.placement.BlockPredicateFilter && block < 0) block = i;
            else if (m instanceof InSquarePlacement && spread < 0) spread = i;
            else if (m instanceof net.minecraft.world.level.levelgen.placement.HeightmapPlacement && height < 0) height = i;
        }
        if (biome < 0) {
            list.add(NTPlacementFilter.vanilla());
            return;
        }
        if (block >= 0 && block < biome && spread >= 0 && spread < block && height >= 0 && height < block) {
            PlacementModifier biomeFilter = list.remove(biome);
            list.add(block, biomeFilter);
            list.add(block + 1, NTPlacementFilter.vanilla());
        } else {
            list.add(biome + 1, NTPlacementFilter.vanilla());
        }
    }

    // ----------------------------------------------------------------------------------------
    // Helpers. "how often" is a rarity, count or noise modifier.
    // ----------------------------------------------------------------------------------------

    /** On whatever the surface is, including water and leaves. */
    public static List<PlacementModifier> onSurface(PlacementModifier howOften) {
        return List.of(howOften, InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome());
    }

    /** On the top solid block. */
    /** A landmark: at most one per cell of the world (see NTPlacementFilter.landmark), only on dry, level ground inside one biome. */
    public static List<PlacementModifier> landmarkSpot(int index, int count) {
        return List.of(NTPlacementFilter.landmark(index, count), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID,
                BiomeFilter.biome(), NTPlacementFilter.site());
    }

    public static List<PlacementModifier> onGround(PlacementModifier howOften) {
        return List.of(howOften, InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome());
    }

    /** The Appalachian tree line: trees stop here, and the heath balds (open grass, flowers and azalea shrubs) take over. */
    public static final int APPALACHIAN_TREELINE = 134;

    /** Below this height the Appalachian hardwoods thrive; above it the spruce-fir belt takes over until the tree line. */
    public static final int APPALACHIAN_FIR_LINE = 100;

    /** The Adirondack tree line: above it the domes are bare granite. */
    public static final int ADIRONDACK_TREELINE = 134;

    /** The same rules with a height limit added just before the biome filter. */
    static List<PlacementModifier> withHeight(List<PlacementModifier> rules, PlacementModifier height) {
        java.util.ArrayList<PlacementModifier> all = new java.util.ArrayList<>(rules);
        all.add(all.size() - 1, height);
        return all;
    }

    /** On the top solid block, never under water. */
    public static List<PlacementModifier> onDryGround(PlacementModifier howOften) {
        return List.of(howOften, InSquarePlacement.spread(), SurfaceWaterDepthFilter.forMaxDepth(0),
                PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome());
    }
}
