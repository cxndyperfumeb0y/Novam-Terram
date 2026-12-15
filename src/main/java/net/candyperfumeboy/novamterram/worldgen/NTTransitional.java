package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.biome.features.SpireConfiguration;
import net.candyperfumeboy.novamterram.worldgen.tree.HandTreeConfiguration;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.AquaticFeatures;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.DeltaFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BushFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.FancyTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement;
import net.minecraft.world.level.levelgen.placement.NoiseThresholdCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onDryGround;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onGround;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onSurface;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.withHeight;

/**
 * Update 16: the features of the transitional biomes (Monsoon Forest, the three foothills, the coasts, the river
 * ribbons, Parkland, the Seagrass Shelf) and the new features for the reworked Sahel, Miombo Woodland and Prairie Scrub.
 * Every placed feature here has its own name and its own modifiers, so no two biomes share one (which would risk
 * Minecraft's "feature order cycle" error).
 */
public final class NTTransitional {
    private NTTransitional() {}

    // =====================================================================================
    //  Configured feature keys
    // =====================================================================================
    private static ResourceKey<ConfiguredFeature<?, ?>> cfg(String name) {
        return NTConfiguredFeatures.registerKey(name);
    }

    public static final ResourceKey<ConfiguredFeature<?, ?>> SAHEL_SHRUB_KEY = cfg("sahel_shrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAHEL_FLOWERS_KEY = cfg("sahel_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_YOUNG_KEY = cfg("miombo_young");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_THICKET_KEY = cfg("miombo_thicket");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_LOG_KEY = cfg("miombo_fallen_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_DAMBO_KEY = cfg("miombo_dambo");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_DAMBO_POOL_KEY = cfg("miombo_dambo_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_INSELBERG_KEY = cfg("miombo_inselberg");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PRAIRIE_BUR_OAK_KEY = cfg("prairie_bur_oak");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PRAIRIE_TALL_KEY = cfg("prairie_tall");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PRAIRIE_POTHOLE_KEY = cfg("prairie_pothole");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MONSOON_FLOWERS_KEY = cfg("monsoon_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MONSOON_GROUND_KEY = cfg("monsoon_ground");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MONSOON_POOL_KEY = cfg("monsoon_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MONSOON_SCRUB_KEY = cfg("monsoon_scrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MONSOON_LOG_KEY = cfg("monsoon_fallen_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MONSOON_MUD_KEY = cfg("monsoon_mud");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MONSOON_ORCHID_KEY = cfg("monsoon_orchids");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLADE_FLOWERS_KEY = cfg("glade_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DUNE_MOUND_KEY = cfg("dune_mound");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DUNE_SCRUB_KEY = cfg("dune_scrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DUNE_GRASS_KEY = cfg("dune_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DRIFTWOOD_KEY = cfg("driftwood");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLATS_POOL_KEY = cfg("flats_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLATS_REEDS_KEY = cfg("flats_reeds");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLATS_GRASS_KEY = cfg("flats_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BOTTOM_GROUND_KEY = cfg("bottomland_ground");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BOTTOM_FLOWERS_KEY = cfg("bottomland_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CARR_GROUND_KEY = cfg("carr_ground");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PARK_FLOWERS_KEY = cfg("park_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PARK_GRASS_KEY = cfg("park_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PARK_OAK_KEY = cfg("park_oak");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PARK_BED_KEY = cfg("park_bed");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PARK_GARDEN_KEY = cfg("park_garden");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PARK_POND_KEY = cfg("park_pond");

    // =====================================================================================
    //  Placed feature keys
    // =====================================================================================
    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return NTPlacedFeatures.registerKey(name);
    }

    // Sahel, Miombo, Prairie
    public static final ResourceKey<PlacedFeature> SAHEL_SHRUB_PLACED = placedKey("sahel_shrub_placed");
    public static final ResourceKey<PlacedFeature> SAHEL_FLOWERS_PLACED = placedKey("sahel_flowers_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_YOUNG_PLACED = placedKey("miombo_young_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_DAMBO_PLACED = placedKey("miombo_dambo_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_DAMBO_POOL_PLACED = placedKey("miombo_dambo_pool_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_INSELBERG_PLACED = placedKey("miombo_inselberg_placed");
    public static final ResourceKey<PlacedFeature> PRAIRIE_OAK_PLACED = placedKey("prairie_bur_oak_placed");
    public static final ResourceKey<PlacedFeature> PRAIRIE_TALL_PLACED = placedKey("prairie_tall_placed");
    public static final ResourceKey<PlacedFeature> PRAIRIE_POTHOLE_PLACED = placedKey("prairie_pothole_placed");

    // Monsoon Forest
    public static final ResourceKey<PlacedFeature> MONSOON_ROSEWOOD_PLACED = placedKey("monsoon_rosewood_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_LOG_PLACED = placedKey("monsoon_log_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_MUD_PLACED = placedKey("monsoon_mud_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_LILY_PLACED = placedKey("monsoon_lily_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_ORCHID_PLACED = placedKey("monsoon_orchid_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_SHRUB_PLACED = placedKey("monsoon_shrub_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_BAMBOO_PLACED = placedKey("monsoon_bamboo_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_GROUND_PLACED = placedKey("monsoon_ground_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_FERN_PLACED = placedKey("monsoon_fern_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_FLOWERS_PLACED = placedKey("monsoon_flowers_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_POOL_PLACED = placedKey("monsoon_pool_placed");

    // Foothills
    public static final ResourceKey<PlacedFeature> MORAINE_SPRUCE_PLACED = placedKey("moraine_spruce_placed");
    public static final ResourceKey<PlacedFeature> MORAINE_BIRCH_PLACED = placedKey("moraine_birch_placed");
    public static final ResourceKey<PlacedFeature> MORAINE_ASPEN_PLACED = placedKey("moraine_aspen_placed");
    public static final ResourceKey<PlacedFeature> MORAINE_ERRATIC_PLACED = placedKey("moraine_erratic_placed");
    public static final ResourceKey<PlacedFeature> MORAINE_GRASS_PLACED = placedKey("moraine_grass_placed");
    public static final ResourceKey<PlacedFeature> MORAINE_BERRY_PLACED = placedKey("moraine_berry_placed");
    public static final ResourceKey<PlacedFeature> MORAINE_BUNCHBERRY_PLACED = placedKey("moraine_bunchberry_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_OAK_PLACED = placedKey("piedmont_oak_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_HICKORY_PLACED = placedKey("piedmont_hickory_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_MAPLE_PLACED = placedKey("piedmont_maple_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_BIRCH_PLACED = placedKey("piedmont_birch_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_GRASS_PLACED = placedKey("piedmont_grass_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_FERN_PLACED = placedKey("piedmont_fern_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_FLOWERS_PLACED = placedKey("piedmont_flowers_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_LOG_PLACED = placedKey("piedmont_log_placed");
    public static final ResourceKey<PlacedFeature> GLADE_CEDAR_PLACED = placedKey("glade_cedar_placed");
    public static final ResourceKey<PlacedFeature> GLADE_OAK_PLACED = placedKey("glade_oak_placed");
    public static final ResourceKey<PlacedFeature> GLADE_GRASS_PLACED = placedKey("glade_grass_placed");
    public static final ResourceKey<PlacedFeature> GLADE_FLOWERS_PLACED = placedKey("glade_flowers_placed");
    public static final ResourceKey<PlacedFeature> GLADE_STUMP_PLACED = placedKey("glade_stump_placed");

    // Coasts
    public static final ResourceKey<PlacedFeature> DUNE_MOUND_PLACED = placedKey("dune_mound_placed");
    public static final ResourceKey<PlacedFeature> DUNE_SCRUB_PLACED = placedKey("dune_scrub_placed");
    public static final ResourceKey<PlacedFeature> DUNE_GRASS_PLACED = placedKey("dune_grass_placed");
    public static final ResourceKey<PlacedFeature> DUNE_DRIFTWOOD_PLACED = placedKey("dune_driftwood_placed");
    public static final ResourceKey<PlacedFeature> DUNE_CANE_PLACED = placedKey("dune_cane_placed");
    public static final ResourceKey<PlacedFeature> FLATS_POOL_PLACED = placedKey("flats_pool_placed");
    public static final ResourceKey<PlacedFeature> FLATS_REEDS_PLACED = placedKey("flats_reeds_placed");
    public static final ResourceKey<PlacedFeature> FLATS_GRASS_PLACED = placedKey("flats_grass_placed");
    public static final ResourceKey<PlacedFeature> FLATS_DRIFTWOOD_PLACED = placedKey("flats_driftwood_placed");

    // River valleys
    public static final ResourceKey<PlacedFeature> BOTTOM_OAK_PLACED = placedKey("bottomland_oak_placed");
    public static final ResourceKey<PlacedFeature> BOTTOM_BIRCH_PLACED = placedKey("bottomland_birch_placed");
    public static final ResourceKey<PlacedFeature> BOTTOM_WILLOW_PLACED = placedKey("bottomland_willow_placed");
    public static final ResourceKey<PlacedFeature> BOTTOM_REEDS_PLACED = placedKey("bottomland_reeds_placed");
    public static final ResourceKey<PlacedFeature> BOTTOM_GROUND_PLACED = placedKey("bottomland_ground_placed");
    public static final ResourceKey<PlacedFeature> BOTTOM_FLOWERS_PLACED = placedKey("bottomland_flowers_placed");
    public static final ResourceKey<PlacedFeature> BOTTOM_WILLOW_TREE_PLACED = placedKey("bottom_willow_tree_placed");
    public static final ResourceKey<PlacedFeature> CARR_ALDER_PLACED = placedKey("carr_alder_placed");
    public static final ResourceKey<PlacedFeature> CARR_SPRUCE_PLACED = placedKey("carr_spruce_placed");
    public static final ResourceKey<PlacedFeature> CARR_BIRCH_PLACED = placedKey("carr_birch_placed");
    public static final ResourceKey<PlacedFeature> CARR_WILLOW_PLACED = placedKey("carr_willow_placed");
    public static final ResourceKey<PlacedFeature> CARR_REEDS_PLACED = placedKey("carr_reeds_placed");
    public static final ResourceKey<PlacedFeature> CARR_GROUND_PLACED = placedKey("carr_ground_placed");
    public static final ResourceKey<PlacedFeature> CARR_BERRY_PLACED = placedKey("carr_berry_placed");

    // Parkland
    public static final ResourceKey<PlacedFeature> PARK_COPSE_PLACED = placedKey("park_copse_placed");
    public static final ResourceKey<PlacedFeature> PARK_BED_PLACED = placedKey("park_bed_placed");
    public static final ResourceKey<PlacedFeature> PARK_GARDEN_PLACED = placedKey("park_garden_placed");
    public static final ResourceKey<PlacedFeature> PARK_POND_PLACED = placedKey("park_pond_placed");
    public static final ResourceKey<PlacedFeature> PARK_LILY_PLACED = placedKey("park_lily_placed");
    public static final ResourceKey<PlacedFeature> PARK_OAK_PLACED = placedKey("park_oak_placed");
    public static final ResourceKey<PlacedFeature> PARK_BIRCH_PLACED = placedKey("park_birch_placed");
    public static final ResourceKey<PlacedFeature> PARK_GRASS_PLACED = placedKey("park_grass_placed");
    public static final ResourceKey<PlacedFeature> PARK_FLOWERS_PLACED = placedKey("park_flowers_placed");
    public static final ResourceKey<PlacedFeature> PARK_BERRY_PLACED = placedKey("park_berry_placed");

    // Seagrass Shelf
    public static final ResourceKey<PlacedFeature> SHELF_SEAGRASS_PLACED = placedKey("shelf_seagrass_placed");
    public static final ResourceKey<PlacedFeature> SHELF_TALL_SEAGRASS_PLACED = placedKey("shelf_tall_seagrass_placed");
    public static final ResourceKey<PlacedFeature> SHELF_KELP_PLACED = placedKey("shelf_kelp_placed");
    public static final ResourceKey<PlacedFeature> SHELF_PICKLE_PLACED = placedKey("shelf_pickle_placed");

    // =====================================================================================
    //  Small helpers
    // =====================================================================================
    private static SimpleWeightedRandomList.Builder<BlockState> mix() {
        return SimpleWeightedRandomList.builder();
    }

    private static RandomPatchConfiguration patch(int tries, int xz, int y, SimpleWeightedRandomList.Builder<BlockState> blocks) {
        return new RandomPatchConfiguration(tries, xz, y, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(new WeightedStateProvider(blocks))));
    }

    private static BlockState s(Block block) {
        return block.defaultBlockState();
    }

    /** A bushy one-log shrub (tinted vanilla leaves take the biome's foliage colour). */
    private static TreeConfiguration shrub(Block log, Block leaves) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(log), new StraightTrunkPlacer(1, 0, 0),
                BlockStateProvider.simple(leaves),
                new BushFoliagePlacer(ConstantInt.of(2), ConstantInt.of(1), 2),
                new TwoLayersFeatureSize(0, 0, 0)).build();
    }

    /** A broad, lone oak: a short heavy trunk and a wide round crown, one kind of leaf. */
    private static TreeConfiguration broadOak() {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_LOG), new FancyTrunkPlacer(4, 4, 0),
                BlockStateProvider.simple(Blocks.OAK_LEAVES),
                new FancyFoliagePlacer(ConstantInt.of(3), ConstantInt.of(4), 4),
                new TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4))).ignoreVines().build();
    }

    /** Dry ground with trees kept apart (same rules as the other tree placements). */
    private static List<PlacementModifier> spaced(PlacementModifier howOften) {
        List<PlacementModifier> all = new ArrayList<>(onDryGround(howOften));
        all.add(all.size() - 1, NTPlacedTrees.spaced());
        return all;
    }

    private static List<PlacementModifier> underwater(PlacementModifier howOften) {
        return List.of(howOften, InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome());
    }

    private static List<PlacementModifier> rocky(int rarity) {
        return List.of(RarityFilter.onAverageOnceEvery(rarity), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome());
    }

    // =====================================================================================
    //  Configured features
    // =====================================================================================
    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        // ---- Sahel: a dense low acacia shrub, and dry-country flowers ----
        NTConfiguredFeatures.register(context, SAHEL_SHRUB_KEY, Feature.TREE, shrub(Blocks.ACACIA_LOG, Blocks.ACACIA_LEAVES));
        NTConfiguredFeatures.register(context, SAHEL_FLOWERS_KEY, Feature.RANDOM_PATCH,
                patch(26, 6, 2, mix()
                        .add(s(NTBlocks.DESERT_MARIGOLD.get()), 6)
                        .add(s(NTBlocks.BLANKET_FLOWER.get()), 5)
                        .add(s(NTBlocks.RED_ALOE.get()), 3)
                        .add(s(NTBlocks.SAGEBRUSH.get()), 3)
                        .add(s(Blocks.DANDELION), 2)));

        // ---- Miombo: own-wood trees, thickets, dambos (damp grassy hollows with pools) and granite inselbergs ----
        NTConfiguredFeatures.register(context, MIOMBO_YOUNG_KEY, NTFeatures.SAVANNA_SCRUB.get(),
                HandTreeConfiguration.of(NTBlocks.MIOMBO.log.get(), NTBlocks.MIOMBO.leaves.get(), 3, 2.6F, 0F));
        NTConfiguredFeatures.register(context, MIOMBO_THICKET_KEY, Feature.TREE,
                shrub(NTBlocks.MIOMBO.log.get(), NTBlocks.MIOMBO.leaves.get()));
        NTConfiguredFeatures.register(context, MIOMBO_LOG_KEY, NTFeatures.DRY_FALLEN_LOG.get(),
                new BlockStateConfiguration(s(NTBlocks.MIOMBO.log.get())));
        NTConfiguredFeatures.register(context, MIOMBO_DAMBO_KEY, Feature.RANDOM_PATCH,
                patch(60, 7, 3, mix()
                        .add(s(Blocks.SHORT_GRASS), 40)
                        .add(s(Blocks.FERN), 14)
                        .add(s(NTBlocks.CATTAIL.get()), 8)
                        .add(s(Blocks.BLUE_ORCHID), 3)
                        .add(s(NTBlocks.ELEPHANT_GRASS.get()), 6)));
        NTConfiguredFeatures.register(context, MIOMBO_DAMBO_POOL_KEY, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(s(Blocks.WATER), s(Blocks.CLAY), UniformInt.of(3, 6), UniformInt.of(1, 2)));
        NTConfiguredFeatures.register(context, MIOMBO_INSELBERG_KEY, NTFeatures.SPIRE.get(), SpireConfiguration.builder(
                        weighted(Blocks.GRANITE, 70, Blocks.POLISHED_GRANITE, 10, Blocks.STONE, 12, Blocks.COARSE_DIRT, 8))
                .height(5, 12).radius(0.34F).taper(0.3F).lean(1).foundation(3).satellites(4).build());

        // ---- Prairie: a lone broad oak, tallgrass, potholes ----
        NTConfiguredFeatures.register(context, PRAIRIE_BUR_OAK_KEY, Feature.TREE, broadOak());
        NTConfiguredFeatures.register(context, PRAIRIE_TALL_KEY, Feature.RANDOM_PATCH,
                patch(44, 6, 2, mix()
                        .add(s(NTBlocks.BLUESTEM.get()), 8)
                        .add(s(Blocks.TALL_GRASS), 4)));
        NTConfiguredFeatures.register(context, PRAIRIE_POTHOLE_KEY, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(s(Blocks.WATER), s(Blocks.CLAY), UniformInt.of(3, 6), UniformInt.of(1, 2)));

        // ---- Monsoon Forest ----
        NTConfiguredFeatures.register(context, MONSOON_FLOWERS_KEY, Feature.RANDOM_PATCH,
                patch(24, 6, 2, mix()
                        .add(s(Blocks.ORANGE_TULIP), 4)
                        .add(s(Blocks.RED_TULIP), 3)
                        .add(s(Blocks.AZURE_BLUET), 3)
                        .add(s(NTBlocks.PROTEA.get()), 3)
                        .add(s(NTBlocks.TORCH_LILY.get()), 3)));
        NTConfiguredFeatures.register(context, MONSOON_GROUND_KEY, Feature.RANDOM_PATCH,
                patch(56, 7, 3, mix()
                        .add(s(Blocks.SHORT_GRASS), 40)
                        .add(s(Blocks.FERN), 22)
                        .add(s(Blocks.TALL_GRASS), 10)
                        .add(s(Blocks.LARGE_FERN), 6)));
        NTConfiguredFeatures.register(context, MONSOON_SCRUB_KEY, Feature.TREE,
                shrub(NTBlocks.ROSEWOOD.log.get(), NTBlocks.ROSEWOOD.leaves.get()));
        NTConfiguredFeatures.register(context, MONSOON_LOG_KEY, NTFeatures.DRY_FALLEN_LOG.get(),
                new BlockStateConfiguration(s(NTBlocks.ROSEWOOD.log.get())));
        NTConfiguredFeatures.register(context, MONSOON_MUD_KEY, Feature.DISK,
                new net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration(
                        new net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.MUD.defaultBlockState()), List.of()),
                        net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate.matchesBlocks(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.COARSE_DIRT),
                        UniformInt.of(2, 4), 1));
        NTConfiguredFeatures.register(context, MONSOON_ORCHID_KEY, Feature.RANDOM_PATCH,
                patch(22, 5, 2, mix()
                        .add(s(Blocks.BLUE_ORCHID), 5)
                        .add(s(NTBlocks.TORCH_LILY.get()), 3)
                        .add(s(NTBlocks.PROTEA.get()), 3)
                        .add(s(NTBlocks.BROMELIAD.get()), 4)));
        NTConfiguredFeatures.register(context, MONSOON_POOL_KEY, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(s(Blocks.WATER), s(Blocks.MUD), UniformInt.of(4, 7), UniformInt.of(1, 2)));

        // ---- Ozark Glades: open stony ground with prairie wildflowers ----
        NTConfiguredFeatures.register(context, GLADE_FLOWERS_KEY, Feature.RANDOM_PATCH,
                patch(26, 6, 2, mix()
                        .add(s(NTBlocks.PURPLE_CONEFLOWER.get()), 5)
                        .add(s(NTBlocks.BLANKET_FLOWER.get()), 3)
                        .add(s(NTBlocks.SAGEBRUSH.get()), 3)
                        .add(s(Blocks.OXEYE_DAISY), 2)));

        // ---- Coasts ----
        NTConfiguredFeatures.register(context, DUNE_MOUND_KEY, Feature.FOREST_ROCK, new BlockStateConfiguration(s(Blocks.SAND)));
        NTConfiguredFeatures.register(context, DUNE_SCRUB_KEY, Feature.RANDOM_PATCH,
                patch(16, 6, 2, mix().add(s(Blocks.DEAD_BUSH), 1)));
        NTConfiguredFeatures.register(context, DUNE_GRASS_KEY, Feature.RANDOM_PATCH,
                patch(40, 6, 2, mix()
                        .add(s(Blocks.SHORT_GRASS), 12)
                        .add(s(Blocks.FERN), 1)
                        .add(s(Blocks.TALL_GRASS), 2)));
        NTConfiguredFeatures.register(context, DRIFTWOOD_KEY, NTFeatures.DRY_FALLEN_LOG.get(),
                new BlockStateConfiguration(s(Blocks.OAK_LOG)));
        NTConfiguredFeatures.register(context, FLATS_POOL_KEY, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(s(Blocks.WATER), s(Blocks.MUD), UniformInt.of(3, 7), UniformInt.of(1, 2)));
        NTConfiguredFeatures.register(context, FLATS_REEDS_KEY, Feature.RANDOM_PATCH,
                patch(30, 5, 2, mix().add(s(NTBlocks.CATTAIL.get()), 1)));
        NTConfiguredFeatures.register(context, FLATS_GRASS_KEY, Feature.RANDOM_PATCH,
                patch(30, 6, 2, mix().add(s(Blocks.SHORT_GRASS), 8).add(s(Blocks.FERN), 1)));

        // ---- River valleys ----
        NTConfiguredFeatures.register(context, BOTTOM_GROUND_KEY, Feature.RANDOM_PATCH,
                patch(48, 7, 3, mix()
                        .add(s(Blocks.SHORT_GRASS), 30)
                        .add(s(Blocks.TALL_GRASS), 12)
                        .add(s(Blocks.FERN), 10)));
        NTConfiguredFeatures.register(context, BOTTOM_FLOWERS_KEY, Feature.RANDOM_PATCH,
                patch(22, 6, 2, mix()
                        .add(s(Blocks.BLUE_ORCHID), 3)
                        .add(s(Blocks.ALLIUM), 3)
                        .add(s(Blocks.AZURE_BLUET), 3)
                        .add(s(Blocks.LILY_OF_THE_VALLEY), 2)));
        NTConfiguredFeatures.register(context, CARR_GROUND_KEY, Feature.RANDOM_PATCH,
                patch(40, 6, 3, mix()
                        .add(s(Blocks.SHORT_GRASS), 22)
                        .add(s(Blocks.FERN), 18)
                        .add(s(Blocks.LARGE_FERN), 6)));

        // ---- Parkland ----
        NTConfiguredFeatures.register(context, PARK_OAK_KEY, Feature.TREE, broadOak());
        // Mown lawn: short grass only, never tall grass, ferns or bushes
        NTConfiguredFeatures.register(context, PARK_GRASS_KEY, Feature.RANDOM_PATCH,
                patch(64, 8, 3, mix().add(s(Blocks.SHORT_GRASS), 1)));
        // Flower beds: small, dense, single-colour drifts of tulips; and a mixed bulb garden
        NTConfiguredFeatures.register(context, PARK_BED_KEY, Feature.RANDOM_PATCH,
                patch(60, 3, 1, mix()
                        .add(s(Blocks.RED_TULIP), 1).add(s(Blocks.ORANGE_TULIP), 1)
                        .add(s(Blocks.PINK_TULIP), 1).add(s(Blocks.WHITE_TULIP), 1)));
        NTConfiguredFeatures.register(context, PARK_GARDEN_KEY, Feature.RANDOM_PATCH,
                patch(40, 4, 1, mix()
                        .add(s(Blocks.ALLIUM), 3).add(s(Blocks.CORNFLOWER), 3)
                        .add(s(Blocks.LILY_OF_THE_VALLEY), 2).add(s(Blocks.AZURE_BLUET), 2)));
        // Ornamental pond: clean water edged with gravel
        NTConfiguredFeatures.register(context, PARK_POND_KEY, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(s(Blocks.WATER), s(Blocks.GRAVEL), UniformInt.of(3, 5), UniformInt.of(1, 2)));
        NTConfiguredFeatures.register(context, PARK_FLOWERS_KEY, Feature.RANDOM_PATCH,
                patch(28, 6, 2, mix()
                        .add(s(Blocks.DANDELION), 4)
                        .add(s(Blocks.OXEYE_DAISY), 4)
                        .add(s(Blocks.CORNFLOWER), 3)
                        .add(s(Blocks.POPPY), 2)
                        .add(s(Blocks.AZURE_BLUET), 2)));
    }

    private static BlockStateProvider weighted(Block a, int wa, Block b, int wb, Block c, int wc, Block d, int wd) {
        SimpleWeightedRandomList.Builder<BlockState> m = mix();
        m.add(s(a), wa);
        m.add(s(b), wb);
        m.add(s(c), wc);
        m.add(s(d), wd);
        return new WeightedStateProvider(m);
    }

    // =====================================================================================
    //  Placed features
    // =====================================================================================
    /** Registers a placed feature under its config group (trees, plants or landforms/water), so the config toggles apply. */
    private static void gate(String group, BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key,
                             net.minecraft.core.Holder<ConfiguredFeature<?, ?>> feature, List<PlacementModifier> modifiers) {
        NTPlacedFeatures.gate(group);
        NTPlacedFeatures.register(context, key, feature, modifiers);
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        // ---- Sahel ----
        gate("trees", context, SAHEL_SHRUB_PLACED, configured.getOrThrow(SAHEL_SHRUB_KEY),
                spaced(CountPlacement.of(UniformInt.of(3, 5))));
        gate("plants", context, SAHEL_FLOWERS_PLACED, configured.getOrThrow(SAHEL_FLOWERS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));

        // ---- Miombo: trees are thin out where the noise dips (the dambos), and grass, pools and flowers take over there ----
        gate("trees", context, MIOMBO_YOUNG_PLACED, configured.getOrThrow(MIOMBO_YOUNG_KEY),
                spaced(CountPlacement.of(UniformInt.of(2, 4))));
        gate("plants", context, MIOMBO_DAMBO_PLACED, configured.getOrThrow(MIOMBO_DAMBO_KEY),
                onSurface(NoiseThresholdCountPlacement.of(-0.3D, 5, 0)));
        gate("terrain", context, MIOMBO_DAMBO_POOL_PLACED, configured.getOrThrow(MIOMBO_DAMBO_POOL_KEY),
                onSurface(NoiseThresholdCountPlacement.of(-0.3D, 1, 0)));
        gate("terrain", context, MIOMBO_INSELBERG_PLACED, configured.getOrThrow(MIOMBO_INSELBERG_KEY), rocky(12));

        // ---- Prairie ----
        gate("trees", context, PRAIRIE_OAK_PLACED, configured.getOrThrow(PRAIRIE_BUR_OAK_KEY),
                spaced(RarityFilter.onAverageOnceEvery(22)));
        gate("plants", context, PRAIRIE_TALL_PLACED, configured.getOrThrow(PRAIRIE_TALL_KEY),
                onSurface(CountPlacement.of(2)));
        gate("terrain", context, PRAIRIE_POTHOLE_PLACED, configured.getOrThrow(PRAIRIE_POTHOLE_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(7)));

        // ---- Monsoon Forest ----
        gate("trees", context, MONSOON_ROSEWOOD_PLACED, configured.getOrThrow(NTConfiguredFeatures.ROSEWOOD_TREE_KEY),
                spaced(PlacementUtils.countExtra(2, 0.25F, 1)));
        gate("trees", context, MONSOON_SHRUB_PLACED, configured.getOrThrow(MONSOON_SCRUB_KEY),
                spaced(CountPlacement.of(UniformInt.of(2, 4))));
        gate("terrain", context, MONSOON_LOG_PLACED, configured.getOrThrow(MONSOON_LOG_KEY),
                onGround(RarityFilter.onAverageOnceEvery(8)));
        gate("terrain", context, MONSOON_MUD_PLACED, configured.getOrThrow(MONSOON_MUD_KEY),
                onGround(RarityFilter.onAverageOnceEvery(6)));
        gate("plants", context, MONSOON_LILY_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_WATERLILY),
                onSurface(CountPlacement.of(3)));
        gate("plants", context, MONSOON_ORCHID_PLACED, configured.getOrThrow(MONSOON_ORCHID_KEY),
                onGround(RarityFilter.onAverageOnceEvery(3)));
        gate("plants", context, MONSOON_BAMBOO_PLACED, configured.getOrThrow(VegetationFeatures.BAMBOO_NO_PODZOL),
                onSurface(NoiseBasedCountPlacement.of(6, 120.0D, 0.0D)));
        gate("plants", context, MONSOON_GROUND_PLACED, configured.getOrThrow(MONSOON_GROUND_KEY),
                onSurface(CountPlacement.of(5)));
        gate("plants", context, MONSOON_FERN_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                onSurface(RarityFilter.onAverageOnceEvery(3)));
        gate("plants", context, MONSOON_FLOWERS_PLACED, configured.getOrThrow(MONSOON_FLOWERS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        gate("terrain", context, MONSOON_POOL_PLACED, configured.getOrThrow(MONSOON_POOL_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(8)));

        // ---- Moraine Hills (Adirondack foothills): spruce, birch and aspen, erratics, berries ----
        gate("trees", context, MORAINE_SPRUCE_PLACED, configured.getOrThrow(TreeFeatures.SPRUCE),
                spaced(PlacementUtils.countExtra(2, 0.2F, 1)));
        gate("trees", context, MORAINE_BIRCH_PLACED, configured.getOrThrow(TreeFeatures.BIRCH),
                spaced(RarityFilter.onAverageOnceEvery(4)));
        gate("trees", context, MORAINE_ASPEN_PLACED, configured.getOrThrow(NTConfiguredFeatures.SILVER_ASPEN_KEY),
                spaced(NoiseThresholdCountPlacement.of(-0.2D, 0, 4)));   // aspen stands: the only place aspens grow now
        gate("terrain", context, MORAINE_ERRATIC_PLACED, configured.getOrThrow(NTConfiguredFeatures.GLACIAL_ERRATIC),
                onGround(RarityFilter.onAverageOnceEvery(5)));
        gate("plants", context, MORAINE_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_GRASS),
                onSurface(CountPlacement.of(3)));
        gate("plants", context, MORAINE_BERRY_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBERRY_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(9)));
        gate("plants", context, MORAINE_BUNCHBERRY_PLACED, configured.getOrThrow(NTConfiguredFeatures.BUNCHBERRY_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(3)));

        // ---- Piedmont (Appalachian foothills): oak-hickory-maple woods ----
        gate("trees", context, PIEDMONT_OAK_PLACED, configured.getOrThrow(NTConfiguredFeatures.POST_OAK_TREE_KEY),
                spaced(PlacementUtils.countExtra(2, 0.25F, 1)));
        gate("trees", context, PIEDMONT_HICKORY_PLACED, configured.getOrThrow(NTConfiguredFeatures.HICKORY_TREE_KEY),
                spaced(PlacementUtils.countExtra(0, 0.5F, 1)));
        gate("trees", context, PIEDMONT_MAPLE_PLACED, configured.getOrThrow(NTConfiguredFeatures.MAPLE_SELECTOR),
                spaced(PlacementUtils.countExtra(1, 0.25F, 1)));
        gate("trees", context, PIEDMONT_BIRCH_PLACED, configured.getOrThrow(TreeFeatures.BIRCH),
                spaced(RarityFilter.onAverageOnceEvery(5)));
        gate("plants", context, PIEDMONT_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_GRASS),
                onSurface(CountPlacement.of(4)));
        gate("plants", context, PIEDMONT_FERN_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                onSurface(RarityFilter.onAverageOnceEvery(3)));
        gate("plants", context, PIEDMONT_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_FLOWER_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(4)));
        gate("terrain", context, PIEDMONT_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_FALLEN_LOG),
                onGround(RarityFilter.onAverageOnceEvery(7)));

        // ---- Ozark Glades: open post-oak savanna and red cedars on stony ground ----
        gate("trees", context, GLADE_CEDAR_PLACED, configured.getOrThrow(NTConfiguredFeatures.RED_CEDAR_TREE_KEY),
                spaced(RarityFilter.onAverageOnceEvery(3)));
        gate("trees", context, GLADE_OAK_PLACED, configured.getOrThrow(NTConfiguredFeatures.POST_OAK_TREE_KEY),
                spaced(PlacementUtils.countExtra(0, 0.5F, 1)));
        gate("plants", context, GLADE_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_GRASS),
                onSurface(CountPlacement.of(5)));
        gate("plants", context, GLADE_FLOWERS_PLACED, configured.getOrThrow(GLADE_FLOWERS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        gate("terrain", context, GLADE_STUMP_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_STUMP),
                onGround(RarityFilter.onAverageOnceEvery(10)));

        // ---- Coastal Dunes ----
        gate("terrain", context, DUNE_MOUND_PLACED, configured.getOrThrow(DUNE_MOUND_KEY),
                onGround(RarityFilter.onAverageOnceEvery(3)));
        gate("plants", context, DUNE_SCRUB_PLACED, configured.getOrThrow(DUNE_SCRUB_KEY),
                onGround(RarityFilter.onAverageOnceEvery(3)));
        gate("plants", context, DUNE_GRASS_PLACED, configured.getOrThrow(DUNE_GRASS_KEY),
                onGround(CountPlacement.of(2)));
        gate("terrain", context, DUNE_DRIFTWOOD_PLACED, configured.getOrThrow(DRIFTWOOD_KEY),
                onGround(RarityFilter.onAverageOnceEvery(9)));
        gate("plants", context, DUNE_CANE_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_SUGAR_CANE),
                onGround(RarityFilter.onAverageOnceEvery(4)));

        // ---- Tidal Flats ----
        gate("terrain", context, FLATS_POOL_PLACED, configured.getOrThrow(FLATS_POOL_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(3)));
        gate("plants", context, FLATS_REEDS_PLACED, configured.getOrThrow(FLATS_REEDS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        gate("plants", context, FLATS_GRASS_PLACED, configured.getOrThrow(FLATS_GRASS_KEY),
                onGround(CountPlacement.of(2)));
        gate("terrain", context, FLATS_DRIFTWOOD_PLACED, configured.getOrThrow(DRIFTWOOD_KEY),
                onGround(RarityFilter.onAverageOnceEvery(11)));

        // ---- Willow Bottomland (temperate river banks) ----
        gate("trees", context, BOTTOM_WILLOW_TREE_PLACED, configured.getOrThrow(NTConfiguredFeatures.WILLOW_TREE_KEY),
                spaced(PlacementUtils.countExtra(3, 0.25F, 1)));   // the willow is the signature tree here
        gate("trees", context, BOTTOM_OAK_PLACED, configured.getOrThrow(TreeFeatures.FANCY_OAK),
                spaced(RarityFilter.onAverageOnceEvery(4)));
        gate("trees", context, BOTTOM_BIRCH_PLACED, configured.getOrThrow(TreeFeatures.BIRCH),
                spaced(RarityFilter.onAverageOnceEvery(3)));
        gate("trees", context, BOTTOM_WILLOW_PLACED, configured.getOrThrow(NTConfiguredFeatures.WILLOW_SHRUB_KEY),
                spaced(CountPlacement.of(UniformInt.of(2, 4))));
        gate("plants", context, BOTTOM_REEDS_PLACED, configured.getOrThrow(FLATS_REEDS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(3)));
        gate("plants", context, BOTTOM_GROUND_PLACED, configured.getOrThrow(BOTTOM_GROUND_KEY),
                onSurface(CountPlacement.of(4)));
        gate("plants", context, BOTTOM_FLOWERS_PLACED, configured.getOrThrow(BOTTOM_FLOWERS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(3)));

        // ---- Alder Carr (cold river banks) ----
        gate("trees", context, CARR_ALDER_PLACED, configured.getOrThrow(NTConfiguredFeatures.ALDER_TREE_KEY),
                spaced(PlacementUtils.countExtra(4, 0.25F, 1)));   // alder is the signature tree here
        gate("trees", context, CARR_SPRUCE_PLACED, configured.getOrThrow(TreeFeatures.SPRUCE),
                spaced(RarityFilter.onAverageOnceEvery(5)));
        gate("trees", context, CARR_BIRCH_PLACED, configured.getOrThrow(TreeFeatures.BIRCH),
                spaced(RarityFilter.onAverageOnceEvery(5)));
        gate("trees", context, CARR_WILLOW_PLACED, configured.getOrThrow(NTConfiguredFeatures.WILLOW_SHRUB_KEY),
                spaced(CountPlacement.of(UniformInt.of(3, 5))));
        gate("plants", context, CARR_REEDS_PLACED, configured.getOrThrow(FLATS_REEDS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(4)));
        gate("plants", context, CARR_GROUND_PLACED, configured.getOrThrow(CARR_GROUND_KEY),
                onSurface(CountPlacement.of(3)));
        gate("plants", context, CARR_BERRY_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBERRY_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(7)));

        // ---- Parkland ----
        // Lone specimen oaks standing in the open, and small copses of oak and birch (noise clumps, a few trees each)
        gate("trees", context, PARK_OAK_PLACED, configured.getOrThrow(PARK_OAK_KEY),
                spaced(PlacementUtils.countExtra(0, 0.5F, 1)));
        gate("trees", context, PARK_COPSE_PLACED, configured.getOrThrow(TreeFeatures.OAK),
                spaced(NoiseThresholdCountPlacement.of(0.3D, 0, 5)));
        gate("trees", context, PARK_BIRCH_PLACED, configured.getOrThrow(TreeFeatures.BIRCH),
                spaced(NoiseThresholdCountPlacement.of(0.3D, 0, 4)));
        gate("plants", context, PARK_BED_PLACED, configured.getOrThrow(PARK_BED_KEY),
                onGround(RarityFilter.onAverageOnceEvery(4)));
        gate("plants", context, PARK_GARDEN_PLACED, configured.getOrThrow(PARK_GARDEN_KEY),
                onGround(RarityFilter.onAverageOnceEvery(5)));
        gate("terrain", context, PARK_POND_PLACED, configured.getOrThrow(PARK_POND_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(9)));
        gate("plants", context, PARK_LILY_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_WATERLILY),
                onSurface(CountPlacement.of(2)));
        gate("plants", context, PARK_GRASS_PLACED, configured.getOrThrow(PARK_GRASS_KEY),
                onSurface(CountPlacement.of(4)));
        gate("plants", context, PARK_FLOWERS_PLACED, configured.getOrThrow(PARK_FLOWERS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        gate("plants", context, PARK_BERRY_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_BERRY_BUSH),
                onSurface(RarityFilter.onAverageOnceEvery(30)));

        // ---- Seagrass Shelf ----
        gate("plants", context, SHELF_SEAGRASS_PLACED, configured.getOrThrow(AquaticFeatures.SEAGRASS_MID),
                underwater(CountPlacement.of(48)));
        gate("plants", context, SHELF_TALL_SEAGRASS_PLACED, configured.getOrThrow(AquaticFeatures.SEAGRASS_TALL),
                underwater(NoiseBasedCountPlacement.of(40, 80.0D, 0.0D)));
        gate("plants", context, SHELF_KELP_PLACED, configured.getOrThrow(AquaticFeatures.KELP),
                underwater(NoiseBasedCountPlacement.of(30, 80.0D, 0.0D)));
        gate("plants", context, SHELF_PICKLE_PLACED, configured.getOrThrow(AquaticFeatures.SEA_PICKLE),
                underwater(RarityFilter.onAverageOnceEvery(14)));
    }
}
