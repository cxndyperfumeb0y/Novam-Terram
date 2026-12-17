package net.candyperfumeboy.novamterram.worldgen.biome.features;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedTrees;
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

/**
 * Update 16: the features of the transitional biomes (Monsoon Forest, the three foothills, the coasts, the river
 * ribbons, the Seagrass Shelf) and the new features for the reworked Sahel, Miombo Woodland and Prairie Scrub.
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
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_GOLD_KEY = cfg("miombo_gold_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_COPPER_KEY = cfg("miombo_copper_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_ACACIA_KEY = cfg("miombo_acacia");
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
    public static final ResourceKey<PlacedFeature> MIOMBO_GOLD_PLACED = placedKey("miombo_gold_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_COPPER_PLACED = placedKey("miombo_copper_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_ACACIA_PLACED = placedKey("miombo_acacia_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_POPLAR_PLACED = placedKey("piedmont_poplar_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_RHODODENDRON_PLACED = placedKey("piedmont_rhododendron_placed");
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
    // Silverbirch Taiga extras and the Muskeg's black spruce
    public static final ResourceKey<PlacedFeature> SB_FROST_PLACED = placedKey("sb_frost_spruce_placed");
    public static final ResourceKey<PlacedFeature> SB_BLACK_PLACED = placedKey("sb_black_spruce_placed");
    public static final ResourceKey<PlacedFeature> SB_SNAG_PLACED = placedKey("sb_snag_placed");
    public static final ResourceKey<PlacedFeature> SB_BERRY_PLACED = placedKey("sb_berry_placed");
    public static final ResourceKey<PlacedFeature> SB_CHANTERELLE_PLACED = placedKey("sb_chanterelle_placed");
    public static final ResourceKey<PlacedFeature> SB_HUCKLEBERRY_PLACED = placedKey("sb_huckleberry_placed");
    public static final ResourceKey<PlacedFeature> SB_MUSHROOM_PLACED = placedKey("sb_mushroom_placed");
    public static final ResourceKey<PlacedFeature> SB_MOSS_PLACED = placedKey("sb_moss_placed");
    public static final ResourceKey<PlacedFeature> SB_STUMP_PLACED = placedKey("sb_stump_placed");
    public static final ResourceKey<PlacedFeature> SB_ERRATIC_PLACED = placedKey("sb_erratic_placed");
    public static final ResourceKey<PlacedFeature> SB_SNOW_PLACED = placedKey("sb_snow_placed");
    public static final ResourceKey<PlacedFeature> MUSKEG_BLACK_PLACED = placedKey("muskeg_black_spruce_placed");
    public static final ResourceKey<PlacedFeature> CARR_CLUMP_PLACED = placedKey("carr_clump_placed");
    public static final ResourceKey<PlacedFeature> CARR_SALLOW_PLACED = placedKey("carr_sallow_placed");
    public static final ResourceKey<PlacedFeature> CARR_POOL_PLACED = placedKey("carr_pool_placed");
    public static final ResourceKey<PlacedFeature> CARR_HUMMOCK_PLACED = placedKey("carr_hummock_placed");
    public static final ResourceKey<PlacedFeature> CARR_MOSS_PLACED = placedKey("carr_moss_placed");
    public static final ResourceKey<PlacedFeature> CARR_LOG_PLACED = placedKey("carr_log_placed");
    public static final ResourceKey<PlacedFeature> CARR_FUNGUS_PLACED = placedKey("carr_fungus_placed");
    public static final ResourceKey<PlacedFeature> CARR_FLOWERS_PLACED = placedKey("carr_flowers_placed");
    public static final ResourceKey<PlacedFeature> CARR_TALL_PLACED = placedKey("carr_tall_placed");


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
        // Miombo colour: one stand turns gold and one copper in the dry season, and acacias rise among them (one leaf per tree)
        NTConfiguredFeatures.register(context, MIOMBO_GOLD_KEY, NTFeatures.MIOMBO_TREE.get(),
                HandTreeConfiguration.of(NTBlocks.MIOMBO.log.get(), NTBlocks.YELLOW_AUTUMNAL_LEAVES.get(), 7, 4.0F, 0F));
        NTConfiguredFeatures.register(context, MIOMBO_COPPER_KEY, NTFeatures.MIOMBO_TREE.get(),
                HandTreeConfiguration.of(NTBlocks.MIOMBO.log.get(), NTBlocks.WILLOW.leaves.get(), 7, 4.0F, 0F));
        NTConfiguredFeatures.register(context, MIOMBO_ACACIA_KEY, NTFeatures.SAVANNA_UMBRELLA.get(),
                HandTreeConfiguration.of(Blocks.ACACIA_LOG, Blocks.ACACIA_LEAVES, 8, 4.0F, 0F));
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

        // Mown lawn: short grass only, never tall grass, ferns or bushes
        // Flower beds: small, dense, single-colour drifts of tulips; and a mixed bulb garden
        // Ornamental pond: clean water edged with gravel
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
        gate("trees", context, MIOMBO_GOLD_PLACED, configured.getOrThrow(MIOMBO_GOLD_KEY),
                spaced(NoiseThresholdCountPlacement.of(0.0D, 0, 1)));
        gate("trees", context, MIOMBO_COPPER_PLACED, configured.getOrThrow(MIOMBO_COPPER_KEY),
                spaced(NoiseThresholdCountPlacement.of(0.2D, 1, 0)));
        gate("trees", context, MIOMBO_ACACIA_PLACED, configured.getOrThrow(MIOMBO_ACACIA_KEY),
                spaced(RarityFilter.onAverageOnceEvery(7)));
        gate("trees", context, MIOMBO_YOUNG_PLACED, configured.getOrThrow(MIOMBO_YOUNG_KEY),
                spaced(CountPlacement.of(UniformInt.of(1, 2))));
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
        gate("trees", context, PIEDMONT_POPLAR_PLACED, configured.getOrThrow(NTConfiguredFeatures.YELLOW_MAPLE_TREE),
                spaced(RarityFilter.onAverageOnceEvery(4)));
        gate("trees", context, PIEDMONT_RHODODENDRON_PLACED, configured.getOrThrow(NTConfiguredFeatures.RHODODENDRON_KEY),
                spaced(CountPlacement.of(1)));
        gate("plants", context, PIEDMONT_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_GRASS),
                onSurface(CountPlacement.of(4)));
        gate("plants", context, PIEDMONT_FERN_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                onSurface(RarityFilter.onAverageOnceEvery(3)));
        gate("plants", context, PIEDMONT_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_FLOWER_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(4)));
        gate("terrain", context, PIEDMONT_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_FALLEN_LOG),
                onGround(RarityFilter.onAverageOnceEvery(7)));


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

        // ---- Alder Carr (cold river banks): a wet, mossy alder woodland with standing pools, sedge hummocks and fungi ----
        gate("trees", context, CARR_ALDER_PLACED, configured.getOrThrow(NTConfiguredFeatures.ALDER_TREE_KEY),
                spaced(PlacementUtils.countExtra(2, 0.25F, 1)));   // single-stem alders
        gate("trees", context, CARR_CLUMP_PLACED, configured.getOrThrow(NTConfiguredFeatures.CARR_CLUMP_KEY),
                spaced(PlacementUtils.countExtra(2, 0.25F, 1)));   // multi-stem alder stools
        gate("trees", context, CARR_SALLOW_PLACED, configured.getOrThrow(NTConfiguredFeatures.CARR_SALLOW_KEY),
                spaced(CountPlacement.of(UniformInt.of(2, 4))));   // sallow thickets
        gate("trees", context, CARR_SPRUCE_PLACED, configured.getOrThrow(TreeFeatures.SPRUCE),
                spaced(RarityFilter.onAverageOnceEvery(9)));
        gate("trees", context, CARR_BIRCH_PLACED, configured.getOrThrow(TreeFeatures.BIRCH),
                spaced(RarityFilter.onAverageOnceEvery(6)));
        gate("trees", context, CARR_WILLOW_PLACED, configured.getOrThrow(NTConfiguredFeatures.WILLOW_SHRUB_KEY),
                spaced(CountPlacement.of(UniformInt.of(1, 3))));
        gate("landforms", context, CARR_POOL_PLACED, configured.getOrThrow(NTConfiguredFeatures.FEN_POOL),
                onSurface(RarityFilter.onAverageOnceEvery(3)));
        gate("landforms", context, CARR_HUMMOCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.BOG_HUMMOCK_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        gate("landforms", context, CARR_MOSS_PLACED, configured.getOrThrow(NTConfiguredFeatures.FEN_MOSS),
                onGround(CountPlacement.of(3)));
        gate("landforms", context, CARR_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.FOREST_HOLLOW_LOG),
                onGround(RarityFilter.onAverageOnceEvery(4)));
        gate("plants", context, CARR_REEDS_PLACED, configured.getOrThrow(FLATS_REEDS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        gate("plants", context, CARR_GROUND_PLACED, configured.getOrThrow(CARR_GROUND_KEY),
                onSurface(CountPlacement.of(3)));
        gate("plants", context, CARR_TALL_PLACED, configured.getOrThrow(net.minecraft.data.worldgen.features.VegetationFeatures.PATCH_TALL_GRASS),
                onSurface(CountPlacement.of(1)));
        gate("plants", context, CARR_FUNGUS_PLACED, configured.getOrThrow(NTConfiguredFeatures.FEN_MUSHROOM_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(2)));
        gate("plants", context, CARR_FLOWERS_PLACED, configured.getOrThrow(net.minecraft.data.worldgen.features.VegetationFeatures.FLOWER_SWAMP),
                onSurface(RarityFilter.onAverageOnceEvery(2)));
        gate("plants", context, CARR_BERRY_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBERRY_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(7)));

        // ---- Silverbirch Taiga: frosted spruces between the birches, stumps, snags, boulders and a full berry and fungus floor ----
        gate("trees", context, SB_FROST_PLACED, configured.getOrThrow(NTConfiguredFeatures.FROST_SPRUCE_KEY),
                spaced(RarityFilter.onAverageOnceEvery(4)));
        gate("trees", context, SB_BLACK_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLACK_SPRUCE_KEY),
                spaced(RarityFilter.onAverageOnceEvery(7)));
        gate("trees", context, SB_SNAG_PLACED, configured.getOrThrow(NTConfiguredFeatures.TAIGA_SNAG_KEY),
                spaced(RarityFilter.onAverageOnceEvery(8)));
        gate("plants", context, SB_BERRY_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBERRY_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(3)));
        gate("plants", context, SB_CHANTERELLE_PLACED, configured.getOrThrow(NTConfiguredFeatures.CHANTERELLE_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(5)));
        gate("plants", context, SB_HUCKLEBERRY_PLACED, configured.getOrThrow(NTConfiguredFeatures.HUCKLEBERRY_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(4)));
        gate("plants", context, SB_MUSHROOM_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLACKWOOD_MUSHROOMS_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(4)));
        gate("landforms", context, SB_MOSS_PLACED, configured.getOrThrow(NTConfiguredFeatures.SHORE_MOSS_KEY),
                onGround(CountPlacement.of(3)));
        gate("landforms", context, SB_STUMP_PLACED, configured.getOrThrow(NTConfiguredFeatures.HOLLOW_STUMP_KEY),
                onGround(RarityFilter.onAverageOnceEvery(9)));
        gate("landforms", context, SB_ERRATIC_PLACED, configured.getOrThrow(NTConfiguredFeatures.MOSSY_ERRATIC),
                onGround(RarityFilter.onAverageOnceEvery(20)));
        gate("landforms", context, SB_SNOW_PLACED, configured.getOrThrow(NTConfiguredFeatures.MUSKEG_SNOW_PATCH),
                onGround(CountPlacement.of(2)));
        // Larch Muskeg: a few stunted black spruces among the larches
        gate("trees", context, MUSKEG_BLACK_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLACK_SPRUCE_KEY),
                spaced(RarityFilter.onAverageOnceEvery(12)));

        // Lone specimen oaks standing in the open, and small copses of oak and birch (noise clumps, a few trees each)
    }
}
