package net.candyperfumeboy.novamterram.worldgen.biome.features;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedTrees;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;

/**
 * The shared plants of the two swamps (update 116): Spanish moss let down from the trees, the inkcap and deathcap
 * mushrooms (small and giant), and the extras that make the cool vanilla Swamp its own place: alders, mud flats.
 * The Cypress Bayou (warm, cypress and moss) uses the BAYOU_ keys from its biome; the vanilla Swamp (cool, alder and inkcap)
 * gets the SWAMP_ ones through biome modifiers. Every placed feature has its own name per biome, so no feature order can clash.
 */
public final class SwampOverhaul {
    private SwampOverhaul() {}

    // ---- configured ----
    private static ResourceKey<ConfiguredFeature<?, ?>> ckey(String name) { return NTConfiguredFeatures.registerKey(name); }
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOSS_HEAVY = ckey("spanish_moss_heavy");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOSS_LIGHT = ckey("spanish_moss_light");
    public static final ResourceKey<ConfiguredFeature<?, ?>> INKCAP_PATCH = ckey("inkcap_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DEATHCAP_PATCH = ckey("deathcap_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIG_INKCAP = ckey("big_inkcap");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIG_DEATHCAP = ckey("big_deathcap");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SWAMP_MUD_DISK = ckey("swamp_mud_disk");

    // ---- placed: the Cypress Bayou ----
    private static ResourceKey<PlacedFeature> pkey(String name) { return NTPlacedFeatures.registerKey(name); }
    public static final ResourceKey<PlacedFeature> BAYOU_MOSS = pkey("bayou_spanish_moss");
    public static final ResourceKey<PlacedFeature> BAYOU_DEATHCAPS = pkey("bayou_deathcaps");
    public static final ResourceKey<PlacedFeature> BAYOU_INKCAPS = pkey("bayou_inkcaps");
    public static final ResourceKey<PlacedFeature> BAYOU_BIG_DEATHCAP = pkey("bayou_big_deathcap");

    // ---- placed: the vanilla Swamp ----
    public static final ResourceKey<PlacedFeature> SWAMP_WISTERIA = pkey("swamp_wisteria");
    public static final ResourceKey<PlacedFeature> SWAMP_ALDER_SNAG = pkey("swamp_alder_snag");
    public static final ResourceKey<PlacedFeature> SWAMP_NIGHTSHADE = pkey("swamp_nightshade");
    public static final ResourceKey<PlacedFeature> SWAMP_BELLADONNA = pkey("swamp_belladonna");
    public static final ResourceKey<PlacedFeature> SWAMP_WITCH_GARDEN = pkey("swamp_witch_garden");
    public static final ResourceKey<PlacedFeature> SWAMP_GLOWCAPS = pkey("swamp_glowcaps");
    // ---- placed: the mangrove swamp ----
    public static final ResourceKey<PlacedFeature> MANGROVE_SHOAL = pkey("mangrove_shoal");
    public static final ResourceKey<PlacedFeature> MANGROVE_SPARSE = pkey("mangrove_sparse_trees");
    public static final ResourceKey<PlacedFeature> MANGROVE_TALL = pkey("mangrove_sparse_tall");
    public static final ResourceKey<PlacedFeature> MANGROVE_INKCAPS = pkey("mangrove_inkcaps");
    public static final ResourceKey<PlacedFeature> MANGROVE_MOSS = pkey("mangrove_spanish_moss");
    public static final ResourceKey<PlacedFeature> MANGROVE_REEDS = pkey("mangrove_reeds");
    public static final ResourceKey<PlacedFeature> MANGROVE_LILIES = pkey("mangrove_lilies");
    public static final ResourceKey<PlacedFeature> MANGROVE_GLOWCAPS = pkey("mangrove_glowcaps");
    public static final ResourceKey<PlacedFeature> MANGROVE_NIGHTSHADE = pkey("mangrove_nightshade");
    public static final ResourceKey<PlacedFeature> MANGROVE_CLAY = pkey("mangrove_clay_beds");
    public static final ResourceKey<PlacedFeature> MANGROVE_MUD = pkey("mangrove_mud_banks");
    public static final ResourceKey<PlacedFeature> SWAMP_ALDER = pkey("swamp_alder");
    public static final ResourceKey<PlacedFeature> SWAMP_BIG_INKCAP = pkey("swamp_big_inkcap");
    public static final ResourceKey<PlacedFeature> SWAMP_BIG_DEATHCAP = pkey("swamp_big_deathcap");
    public static final ResourceKey<PlacedFeature> SWAMP_BIG_RED = pkey("swamp_big_red_mushroom");
    public static final ResourceKey<PlacedFeature> SWAMP_BIG_BROWN = pkey("swamp_big_brown_mushroom");
    public static final ResourceKey<PlacedFeature> SWAMP_INKCAPS = pkey("swamp_inkcaps");
    public static final ResourceKey<PlacedFeature> SWAMP_DEATHCAPS = pkey("swamp_deathcaps");
    public static final ResourceKey<PlacedFeature> SWAMP_SPANISH_MOSS = pkey("swamp_spanish_moss");
    public static final ResourceKey<PlacedFeature> SWAMP_MUD = pkey("swamp_mud_flats");

    public static final ResourceKey<ConfiguredFeature<?, ?>> SWAMP_SNAG_CONFIGURED = ckey("swamp_alder_snag");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WITCH_GARDEN = ckey("swamp_witch_garden");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NIGHTSHADE_PATCH = ckey("nightshade_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BELLADONNA_PATCH = ckey("belladonna_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLOWCAP_PATCH = ckey("swamp_glowcap_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_SHOAL_CONFIGURED = ckey("mangrove_shoal");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_CLAY_DISK = ckey("mangrove_clay_disk");
    private static final ResourceKey<BiomeModifier> MANGROVE_COLOURS = NTBiomeModifiers.registerKey("mangrove_colours");
    public static final ResourceKey<PlacedFeature> MANGROVE_GRASS = pkey("mangrove_grass");
    public static final ResourceKey<PlacedFeature> MANGROVE_TALL_GRASS = pkey("mangrove_tall_grass");
    public static final ResourceKey<PlacedFeature> MANGROVE_FERNS = pkey("mangrove_ferns");
    public static final ResourceKey<PlacedFeature> MANGROVE_FLOWERS = pkey("mangrove_flowers");
    public static final ResourceKey<PlacedFeature> SWAMP_POOLS = pkey("swamp_pools");
    public static final ResourceKey<PlacedFeature> FEN_POOLS = pkey("fen_pools");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_GRASS_PATCH = ckey("mangrove_grass_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_TALL_GRASS_PATCH = ckey("mangrove_tall_grass_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_FERN_PATCH = ckey("mangrove_fern_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_FLOWER_PATCH = ckey("mangrove_flower_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SWAMP_POOL = ckey("swamp_pool");
    // first steps on the Mirror Mire and the Karst Jungle (full overhauls to follow)
    public static final ResourceKey<ConfiguredFeature<?, ?>> KARST_POOL = ckey("karst_pool");
    public static final ResourceKey<PlacedFeature> MIRE_POOLS = pkey("mirror_mire_pools");
    public static final ResourceKey<PlacedFeature> MIRE_INKCAPS = pkey("mirror_mire_inkcaps");
    public static final ResourceKey<PlacedFeature> MIRE_GLOWCAPS = pkey("mirror_mire_glowcaps");
    public static final ResourceKey<PlacedFeature> KARST_POOLS = pkey("karst_pools");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIRE_SNAG_CONFIGURED = ckey("mirror_mire_aspen_snag");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIRE_BLOOM_PATCH = ckey("mirror_mire_blooms");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIRE_HUMMOCK = ckey("mirror_mire_hummock");
    public static final ResourceKey<PlacedFeature> MIRE_ASPEN = pkey("mirror_mire_aspen");
    public static final ResourceKey<PlacedFeature> MIRE_SNAG = pkey("mirror_mire_snag");
    public static final ResourceKey<PlacedFeature> MIRE_SPRUCE = pkey("mirror_mire_frost_spruce");
    public static final ResourceKey<PlacedFeature> MIRE_BLUE_SHROOMS = pkey("mirror_mire_blue_mushrooms");
    public static final ResourceKey<PlacedFeature> MIRE_BLOOMS = pkey("mirror_mire_blooms");
    public static final ResourceKey<PlacedFeature> MIRE_HUMMOCKS = pkey("mirror_mire_hummocks");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIRE_FROST_CONFIGURED = ckey("mirror_mire_frost");
    public static final ResourceKey<PlacedFeature> MIRE_FROST = pkey("mirror_mire_frost");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_STILT_CONFIGURED = ckey("mangrove_stilt");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_LEANER_CONFIGURED = ckey("mangrove_leaner");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_THICKET_CONFIGURED = ckey("mangrove_thicket");
    public static final ResourceKey<PlacedFeature> MANGROVE_STILT = pkey("mangrove_stilt_trees");
    public static final ResourceKey<PlacedFeature> MANGROVE_LEANER = pkey("mangrove_leaner_trees");
    public static final ResourceKey<PlacedFeature> MANGROVE_THICKET = pkey("mangrove_thicket_trees");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OWL_NEST_CONFIGURED = ckey("owl_nest");
    public static final ResourceKey<PlacedFeature> SWAMP_NESTS = pkey("swamp_owl_nests");
    public static final ResourceKey<PlacedFeature> MANGROVE_NESTS = pkey("mangrove_owl_nests");
    public static final ResourceKey<PlacedFeature> FEN_NESTS = pkey("fen_owl_nests");
    private static final ResourceKey<BiomeModifier> ADD_NESTS = NTBiomeModifiers.registerKey("owl_nests");
    private static final ResourceKey<BiomeModifier> ADD_ADDITIONAL_MANGROVE_NESTS = NTBiomeModifiers.registerKey("owl_nests_mangrove");
    private static final ResourceKey<BiomeModifier> ADD_FEN_NESTS = NTBiomeModifiers.registerKey("owl_nests_fen");
    private static final ResourceKey<BiomeModifier> ADD_MIRE = NTBiomeModifiers.registerKey("mirror_mire_additions");
    private static final ResourceKey<BiomeModifier> ADD_KARST = NTBiomeModifiers.registerKey("karst_jungle_additions");
    private static final ResourceKey<BiomeModifier> ADD_POOLS = NTBiomeModifiers.registerKey("swamp_pools");
    private static final ResourceKey<BiomeModifier> ADD_MANGROVE = NTBiomeModifiers.registerKey("mangrove_overhaul");
    private static final ResourceKey<BiomeModifier> REMOVE_MANGROVE = NTBiomeModifiers.registerKey("mangrove_overhaul_remove");
    private static final ResourceKey<BiomeModifier> SWAMP_COLOURS = NTBiomeModifiers.registerKey("swamp_colours");
    private static final ResourceKey<BiomeModifier> ADD_SWAMP = NTBiomeModifiers.registerKey("swamp_overhaul");
    private static final ResourceKey<BiomeModifier> ADD_SWAMP_FLATS = NTBiomeModifiers.registerKey("swamp_overhaul_flats");

    private static RandomPatchConfiguration patch(int tries, int xz, int y, BlockStateProvider blocks) {
        return new RandomPatchConfiguration(tries, xz, y,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(blocks)));
    }

    private static BlockState cap(net.minecraft.world.level.block.Block block, boolean top) {
        return block.defaultBlockState().setValue(HugeMushroomBlock.DOWN, false).setValue(HugeMushroomBlock.UP, top);
    }

    private static BlockStateProvider stem() {
        return BlockStateProvider.simple(Blocks.MUSHROOM_STEM.defaultBlockState()
                .setValue(HugeMushroomBlock.UP, false).setValue(HugeMushroomBlock.DOWN, false));
    }

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        // Spanish moss: a lot of it in the bayou, a little in the swamp
        NTConfiguredFeatures.register(context, MOSS_HEAVY, NTFeatures.SPANISH_MOSS.get(), new SpanishMossFeature.Config(12, 6, 2, 4, 0.12F));
        NTConfiguredFeatures.register(context, MOSS_LIGHT, NTFeatures.SPANISH_MOSS.get(), new SpanishMossFeature.Config(6, 5, 1, 3, 0.08F));
        NTConfiguredFeatures.register(context, INKCAP_PATCH, Feature.RANDOM_PATCH, patch(16, 4, 2, BlockStateProvider.simple(NTBlocks.INKCAP.get())));
        NTConfiguredFeatures.register(context, DEATHCAP_PATCH, Feature.RANDOM_PATCH, patch(14, 4, 2, BlockStateProvider.simple(NTBlocks.DEATHCAP.get())));
        // The giant ones use the vanilla huge-mushroom shapes: a flat spreading cap (inkcap) and a dome (deathcap)
        NTConfiguredFeatures.register(context, BIG_INKCAP, Feature.HUGE_BROWN_MUSHROOM,
                new HugeMushroomFeatureConfiguration(BlockStateProvider.simple(cap(NTBlocks.INKCAP_BLOCK.get(), true)), stem(), 3));
        NTConfiguredFeatures.register(context, BIG_DEATHCAP, Feature.HUGE_RED_MUSHROOM,
                new HugeMushroomFeatureConfiguration(BlockStateProvider.simple(cap(NTBlocks.DEATHCAP_BLOCK.get(), true)), stem(), 2));
        // A dead alder standing in the water, in place of the larch snag the Swamp had
        NTConfiguredFeatures.register(context, SWAMP_SNAG_CONFIGURED, NTFeatures.BOG_SNAG.get(),
                net.candyperfumeboy.novamterram.worldgen.tree.HandTreeConfiguration.of(NTBlocks.ALDER.log.get(), NTBlocks.ALDER.leaves.get(), 5, 1.6F, 0F));
        // The witch's flowers
        NTConfiguredFeatures.register(context, NIGHTSHADE_PATCH, Feature.RANDOM_PATCH, patch(14, 4, 2, BlockStateProvider.simple(NTBlocks.NIGHTSHADE.get())));
        NTConfiguredFeatures.register(context, BELLADONNA_PATCH, Feature.RANDOM_PATCH, patch(8, 3, 2, BlockStateProvider.simple(NTBlocks.BELLADONNA.get())));
        NTConfiguredFeatures.register(context, GLOWCAP_PATCH, Feature.RANDOM_PATCH, patch(10, 3, 2, BlockStateProvider.simple(NTBlocks.GLOWCAP.get())));
        // a witch's garden: a mixed bed of nightshade and belladonna among alliums, blue orchids and lilacs
        NTConfiguredFeatures.register(context, WITCH_GARDEN, Feature.FLOWER, patch(40, 5, 2,
                new net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider(
                        net.minecraft.util.random.SimpleWeightedRandomList.<BlockState>builder()
                                .add(NTBlocks.NIGHTSHADE.get().defaultBlockState(), 5)
                                .add(NTBlocks.BELLADONNA.get().defaultBlockState(), 3)
                                .add(Blocks.ALLIUM.defaultBlockState(), 3)
                                .add(Blocks.BLUE_ORCHID.defaultBlockState(), 3)
                                .add(Blocks.LILAC.defaultBlockState(), 1)
                                .add(Blocks.BROWN_MUSHROOM.defaultBlockState(), 1))));
        NTConfiguredFeatures.register(context, MANGROVE_SHOAL_CONFIGURED, NTFeatures.MANGROVE_SHOAL.get(),
                net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE);
        // clay beds on the mangrove swamp's floor, under the shallows
        NTConfiguredFeatures.register(context, MANGROVE_CLAY_DISK, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.CLAY.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.MUD, Blocks.DIRT, Blocks.SAND, Blocks.GRAVEL)),
                UniformInt.of(2, 4), 1));
        NTConfiguredFeatures.register(context, MANGROVE_GRASS_PATCH, Feature.RANDOM_PATCH, patch(32, 6, 2, BlockStateProvider.simple(Blocks.SHORT_GRASS)));
        NTConfiguredFeatures.register(context, MANGROVE_TALL_GRASS_PATCH, Feature.RANDOM_PATCH, patch(20, 5, 2, BlockStateProvider.simple(Blocks.TALL_GRASS)));
        NTConfiguredFeatures.register(context, MANGROVE_FERN_PATCH, Feature.RANDOM_PATCH, patch(24, 5, 2,
                new net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider(
                        net.minecraft.util.random.SimpleWeightedRandomList.<BlockState>builder()
                                .add(Blocks.FERN.defaultBlockState(), 3).add(Blocks.LARGE_FERN.defaultBlockState(), 1))));
        NTConfiguredFeatures.register(context, MANGROVE_FLOWER_PATCH, Feature.FLOWER, patch(20, 5, 2,
                new net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider(
                        net.minecraft.util.random.SimpleWeightedRandomList.<BlockState>builder()
                                .add(Blocks.BLUE_ORCHID.defaultBlockState(), 3).add(NTBlocks.NIGHTSHADE.get().defaultBlockState(), 2)
                                .add(Blocks.ALLIUM.defaultBlockState(), 1).add(Blocks.BROWN_MUSHROOM.defaultBlockState(), 1))));
        // shallow dark pools, so the swamps sit wetter and lower
        NTConfiguredFeatures.register(context, SWAMP_POOL, NTFeatures.SURFACE_POOL.get(),
                new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.MUD)));
        NTConfiguredFeatures.register(context, KARST_POOL, NTFeatures.SURFACE_POOL.get(),
                new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.MOSS_BLOCK)));
        // the Mirror Mire: a few pale, drowned aspen snags, frost-flowers and humps of old snow among the pools
        NTConfiguredFeatures.register(context, MIRE_SNAG_CONFIGURED, NTFeatures.BOG_SNAG.get(),
                net.candyperfumeboy.novamterram.worldgen.tree.HandTreeConfiguration.of(NTBlocks.ASPEN.log.get(), NTBlocks.ASPEN.leaves.get(), 6, 1.8F, 0F));
        NTConfiguredFeatures.register(context, MIRE_BLOOM_PATCH, Feature.FLOWER, patch(30, 5, 2,
                new net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider(
                        net.minecraft.util.random.SimpleWeightedRandomList.<BlockState>builder()
                                .add(NTBlocks.FROSTBELL.get().defaultBlockState(), 4).add(NTBlocks.GLACIER_LILY.get().defaultBlockState(), 3)
                                .add(Blocks.BLUE_ORCHID.defaultBlockState(), 2).add(Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), 2))));
        // the mire is flooded flat ground, so its dry spots are low humps of mud that just break the surface (trees and flowers root there)
        NTConfiguredFeatures.register(context, MIRE_HUMMOCK, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.MUD.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.MUD, Blocks.COARSE_DIRT, Blocks.WATER, Blocks.GRAVEL, Blocks.CLAY)),
                UniformInt.of(2, 4), 1));
        NTConfiguredFeatures.register(context, MIRE_FROST_CONFIGURED, NTFeatures.MIRE_FROST.get(),
                net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE);
        // the mangrove swamp's own tree shapes, in vanilla's mangrove wood
        NTConfiguredFeatures.register(context, MANGROVE_STILT_CONFIGURED, NTFeatures.MANGROVE_STILT_TREE.get(),
                net.candyperfumeboy.novamterram.worldgen.tree.HandTreeConfiguration.of(Blocks.MANGROVE_LOG, Blocks.MANGROVE_LEAVES, 7, 3.2F, 0F));
        NTConfiguredFeatures.register(context, MANGROVE_LEANER_CONFIGURED, NTFeatures.MANGROVE_LEANER_TREE.get(),
                net.candyperfumeboy.novamterram.worldgen.tree.HandTreeConfiguration.of(Blocks.MANGROVE_LOG, Blocks.MANGROVE_LEAVES, 6, 3.0F, 0F));
        NTConfiguredFeatures.register(context, MANGROVE_THICKET_CONFIGURED, NTFeatures.MANGROVE_THICKET_TREE.get(),
                net.candyperfumeboy.novamterram.worldgen.tree.HandTreeConfiguration.of(Blocks.MANGROVE_LOG, Blocks.MANGROVE_LEAVES, 7, 2.8F, 0F));
        // an owl's twig nest, set on top of a tree crown
        NTConfiguredFeatures.register(context, OWL_NEST_CONFIGURED, Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(NTBlocks.OWL_NEST.get())));
        // Mud flats: dark wet mud where the cool swamp's ground is lowest
        NTConfiguredFeatures.register(context, SWAMP_MUD_DISK, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.MUD.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.COARSE_DIRT)),
                UniformInt.of(2, 4), 1));
    }

    /** An owl's nest on top of a tree crown: placed where the first free air block sits directly over leaves. */
    private static void registerNest(BootstrapContext<PlacedFeature> context, HolderGetter<ConfiguredFeature<?, ?>> c,
                                     ResourceKey<PlacedFeature> key, int rarity) {
        NTPlacedFeatures.register(context, key, c.getOrThrow(OWL_NEST_CONFIGURED), List.of(
                RarityFilter.onAverageOnceEvery(rarity), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP,
                net.minecraft.world.level.levelgen.placement.BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                        BlockPredicate.ONLY_IN_AIR_PREDICATE,
                        BlockPredicate.matchesTag(new net.minecraft.core.Vec3i(0, -1, 0), net.minecraft.tags.BlockTags.LEAVES))),
                BiomeFilter.biome()));
    }

    /** Mangroves stand in the swamp's own shallow water, as in vanilla. */
    private static List<PlacementModifier> mangroves(PlacementModifier howMany) {
        return List.of(howMany, InSquarePlacement.spread(), net.minecraft.world.level.levelgen.placement.SurfaceWaterDepthFilter.forMaxDepth(5),
                PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, PlacementUtils.filteredByBlockSurvival(Blocks.MANGROVE_PROPAGULE), BiomeFilter.biome());
    }

    private static List<PlacementModifier> trees(PlacementModifier howMany) {
        List<PlacementModifier> all = new ArrayList<>(NTPlacedFeatures.onDryGround(howMany));
        all.add(all.size() - 1, NTPlacedTrees.spaced());   // before the biome filter
        return all;
    }

    /** Spanish moss starts from the ground the trees stand on (the world-gen surface), because it looks up for the leaves. */
    private static List<PlacementModifier> mossAt(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome());
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("trees");
        NTPlacedFeatures.register(context, BAYOU_BIG_DEATHCAP, c.getOrThrow(BIG_DEATHCAP), trees(RarityFilter.onAverageOnceEvery(9)));
        NTPlacedFeatures.register(context, SWAMP_ALDER, c.getOrThrow(NTConfiguredFeatures.SWAMP_ALDER_KEY), trees(PlacementUtils.countExtra(1, 0.25F, 1)));
        NTPlacedFeatures.register(context, SWAMP_BIG_INKCAP, c.getOrThrow(BIG_INKCAP), trees(RarityFilter.onAverageOnceEvery(9)));
        NTPlacedFeatures.register(context, SWAMP_BIG_DEATHCAP, c.getOrThrow(BIG_DEATHCAP), trees(RarityFilter.onAverageOnceEvery(34)));
        // the vanilla huge red and brown mushrooms, back in the Swamp
        NTPlacedFeatures.register(context, SWAMP_BIG_RED, c.getOrThrow(net.minecraft.data.worldgen.features.TreeFeatures.HUGE_RED_MUSHROOM), trees(RarityFilter.onAverageOnceEvery(14)));
        NTPlacedFeatures.register(context, SWAMP_BIG_BROWN, c.getOrThrow(net.minecraft.data.worldgen.features.TreeFeatures.HUGE_BROWN_MUSHROOM), trees(RarityFilter.onAverageOnceEvery(10)));
        // a very rare wisteria, and a dead alder snag where the larch snag used to stand
        NTPlacedFeatures.register(context, SWAMP_WISTERIA, c.getOrThrow(NTConfiguredFeatures.WISTERIA_TREE_KEY), trees(RarityFilter.onAverageOnceEvery(70)));
        NTPlacedFeatures.register(context, SWAMP_ALDER_SNAG, c.getOrThrow(SWAMP_SNAG_CONFIGURED), trees(RarityFilter.onAverageOnceEvery(4)));
        // the mangrove swamp: far fewer trees than vanilla's wall of them, in the swamp's own water only
        NTPlacedFeatures.register(context, MANGROVE_SPARSE, c.getOrThrow(net.minecraft.data.worldgen.features.TreeFeatures.MANGROVE), mangroves(CountPlacement.of(2)));
        NTPlacedFeatures.register(context, MANGROVE_TALL, c.getOrThrow(net.minecraft.data.worldgen.features.TreeFeatures.TALL_MANGROVE), mangroves(CountPlacement.of(6)));
        NTPlacedFeatures.register(context, MANGROVE_STILT, c.getOrThrow(MANGROVE_STILT_CONFIGURED), mangroves(CountPlacement.of(5)));
        NTPlacedFeatures.register(context, MANGROVE_LEANER, c.getOrThrow(MANGROVE_LEANER_CONFIGURED), mangroves(CountPlacement.of(4)));
        NTPlacedFeatures.register(context, MANGROVE_THICKET, c.getOrThrow(MANGROVE_THICKET_CONFIGURED), mangroves(CountPlacement.of(3)));
        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, MANGROVE_GRASS, c.getOrThrow(MANGROVE_GRASS_PATCH), NTPlacedFeatures.onSurface(CountPlacement.of(3)));
        NTPlacedFeatures.register(context, MANGROVE_TALL_GRASS, c.getOrThrow(MANGROVE_TALL_GRASS_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, MANGROVE_FERNS, c.getOrThrow(MANGROVE_FERN_PATCH), NTPlacedFeatures.onSurface(CountPlacement.of(2)));
        NTPlacedFeatures.register(context, MANGROVE_FLOWERS, c.getOrThrow(MANGROVE_FLOWER_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, MANGROVE_REEDS, c.getOrThrow(NTConfiguredFeatures.SHORE_REEDS_KEY), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, MANGROVE_LILIES, c.getOrThrow(NTConfiguredFeatures.CYPRESS_LILY_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, MANGROVE_GLOWCAPS, c.getOrThrow(GLOWCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(5)));
        NTPlacedFeatures.register(context, MANGROVE_NIGHTSHADE, c.getOrThrow(NIGHTSHADE_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(6)));
        NTPlacedFeatures.register(context, SWAMP_NIGHTSHADE, c.getOrThrow(NIGHTSHADE_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, SWAMP_BELLADONNA, c.getOrThrow(BELLADONNA_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(5)));
        NTPlacedFeatures.register(context, SWAMP_WITCH_GARDEN, c.getOrThrow(WITCH_GARDEN), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.register(context, SWAMP_GLOWCAPS, c.getOrThrow(GLOWCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.register(context, MANGROVE_INKCAPS, c.getOrThrow(INKCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.register(context, MANGROVE_MOSS, c.getOrThrow(MOSS_LIGHT), mossAt(1));
        NTPlacedFeatures.register(context, BAYOU_MOSS, c.getOrThrow(MOSS_HEAVY), mossAt(2));
        NTPlacedFeatures.register(context, SWAMP_SPANISH_MOSS, c.getOrThrow(MOSS_LIGHT), mossAt(1));
        NTPlacedFeatures.register(context, BAYOU_DEATHCAPS, c.getOrThrow(DEATHCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, BAYOU_INKCAPS, c.getOrThrow(INKCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(7)));
        NTPlacedFeatures.register(context, SWAMP_INKCAPS, c.getOrThrow(INKCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, SWAMP_DEATHCAPS, c.getOrThrow(DEATHCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(8)));
        NTPlacedFeatures.gate("terrain");
        NTPlacedFeatures.register(context, MIRE_POOLS, c.getOrThrow(SWAMP_POOL),
                List.of(RarityFilter.onAverageOnceEvery(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));
        NTPlacedFeatures.register(context, KARST_POOLS, c.getOrThrow(KARST_POOL),
                List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));
        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, MIRE_BLUE_SHROOMS, c.getOrThrow(NTConfiguredFeatures.BLUE_MUSHROOM_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, MIRE_BLOOMS, c.getOrThrow(MIRE_BLOOM_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, MIRE_INKCAPS, c.getOrThrow(INKCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(5)));
        NTPlacedFeatures.register(context, MIRE_GLOWCAPS, c.getOrThrow(GLOWCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.gate("trees");
        NTPlacedFeatures.register(context, MIRE_ASPEN, c.getOrThrow(NTConfiguredFeatures.SILVER_ASPEN_KEY), trees(RarityFilter.onAverageOnceEvery(6)));
        NTPlacedFeatures.register(context, MIRE_SNAG, c.getOrThrow(MIRE_SNAG_CONFIGURED), trees(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, MIRE_SPRUCE, c.getOrThrow(NTConfiguredFeatures.FROST_SPRUCE_KEY), trees(RarityFilter.onAverageOnceEvery(8)));
        NTPlacedFeatures.gate("terrain");
        NTPlacedFeatures.register(context, MIRE_HUMMOCKS, c.getOrThrow(MIRE_HUMMOCK),
                List.of(CountPlacement.of(4), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, RandomOffsetPlacement.vertical(ConstantInt.of(-1)), BiomeFilter.biome()));
        NTPlacedFeatures.register(context, MIRE_FROST, c.getOrThrow(MIRE_FROST_CONFIGURED),
                List.of(CountPlacement.of(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));
        registerNest(context, c, SWAMP_NESTS, 14);
        registerNest(context, c, MANGROVE_NESTS, 10);
        registerNest(context, c, FEN_NESTS, 14);
        NTPlacedFeatures.register(context, SWAMP_POOLS, c.getOrThrow(SWAMP_POOL),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));
        NTPlacedFeatures.register(context, FEN_POOLS, c.getOrThrow(SWAMP_POOL),
                List.of(CountPlacement.of(1), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));
        NTPlacedFeatures.register(context, MANGROVE_SHOAL, c.getOrThrow(MANGROVE_SHOAL_CONFIGURED),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome()));
        NTPlacedFeatures.register(context, MANGROVE_CLAY, c.getOrThrow(MANGROVE_CLAY_DISK),
                List.of(CountPlacement.of(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome()));
        NTPlacedFeatures.register(context, MANGROVE_MUD, c.getOrThrow(SWAMP_MUD_DISK),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID,
                        RandomOffsetPlacement.vertical(ConstantInt.of(-1)), BiomeFilter.biome()));
        NTPlacedFeatures.register(context, SWAMP_MUD, c.getOrThrow(SWAMP_MUD_DISK),
                List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID,
                        RandomOffsetPlacement.vertical(ConstantInt.of(-1)), BiomeFilter.biome()));
        NTPlacedFeatures.gate(null);
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        // The mud goes down first (local modifications), the rest with the plants; the moss is last so the trees are there to hold it
        context.register(ADD_MIRE, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.MIRROR_MIRE)),
                HolderSet.direct(List.of(features.getOrThrow(MIRE_HUMMOCKS), features.getOrThrow(MIRE_FROST))), GenerationStep.Decoration.LAKES));
        context.register(NTBiomeModifiers.registerKey("mirror_mire_mushrooms"), new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.MIRROR_MIRE)),
                HolderSet.direct(List.of(features.getOrThrow(MIRE_BLOOMS), features.getOrThrow(MIRE_ASPEN), features.getOrThrow(MIRE_SNAG),
                        features.getOrThrow(MIRE_SPRUCE), features.getOrThrow(MIRE_BLUE_SHROOMS), features.getOrThrow(MIRE_INKCAPS), features.getOrThrow(MIRE_GLOWCAPS))),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(ADD_KARST, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.KARST_JUNGLE)),
                HolderSet.direct(List.of(features.getOrThrow(KARST_POOLS))), GenerationStep.Decoration.LAKES));
        // nests last of all, so the tree crowns are there to carry them
        context.register(ADD_NESTS, new BiomeModifiers.AddFeaturesBiomeModifier(HolderSet.direct(biomes.getOrThrow(Biomes.SWAMP)),
                HolderSet.direct(features.getOrThrow(SWAMP_NESTS)), GenerationStep.Decoration.TOP_LAYER_MODIFICATION));
        context.register(ADD_ADDITIONAL_MANGROVE_NESTS, new BiomeModifiers.AddFeaturesBiomeModifier(HolderSet.direct(biomes.getOrThrow(Biomes.MANGROVE_SWAMP)),
                HolderSet.direct(features.getOrThrow(MANGROVE_NESTS)), GenerationStep.Decoration.TOP_LAYER_MODIFICATION));
        context.register(ADD_FEN_NESTS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.CYPRESS_FEN)),
                HolderSet.direct(features.getOrThrow(FEN_NESTS)), GenerationStep.Decoration.TOP_LAYER_MODIFICATION));
        context.register(ADD_POOLS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.SWAMP)), HolderSet.direct(features.getOrThrow(SWAMP_POOLS)),
                GenerationStep.Decoration.LAKES));
        context.register(NTBiomeModifiers.registerKey("fen_pools"), new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.CYPRESS_FEN)), HolderSet.direct(features.getOrThrow(FEN_POOLS)),
                GenerationStep.Decoration.LAKES));
        context.register(ADD_SWAMP_FLATS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.SWAMP)), HolderSet.direct(features.getOrThrow(SWAMP_MUD)),
                GenerationStep.Decoration.LOCAL_MODIFICATIONS));
        List<Holder<PlacedFeature>> holders = new ArrayList<>();
        for (ResourceKey<PlacedFeature> k : List.of(SWAMP_ALDER, SWAMP_BIG_INKCAP, SWAMP_BIG_DEATHCAP, SWAMP_BIG_RED, SWAMP_BIG_BROWN,
                SWAMP_WISTERIA, SWAMP_ALDER_SNAG, SWAMP_WITCH_GARDEN, SWAMP_NIGHTSHADE, SWAMP_BELLADONNA, SWAMP_GLOWCAPS,
                SWAMP_INKCAPS, SWAMP_DEATHCAPS, SWAMP_SPANISH_MOSS)) {
            holders.add(features.getOrThrow(k));
        }
        context.register(ADD_SWAMP, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.SWAMP)), HolderSet.direct(holders), GenerationStep.Decoration.VEGETAL_DECORATION));

        // the Swamp's own colours: teal-green water, livelier foliage and grass
        context.register(SWAMP_COLOURS, new net.candyperfumeboy.novamterram.worldgen.NTBiomeModifierTypes.SwampLook(
                HolderSet.direct(biomes.getOrThrow(Biomes.SWAMP)), 0x3F7F76, 0x1A3836, 0x638036, 0x6A8639));
        // the mangrove swamp: out with vanilla's dense trees, in with sparse trees, mud shoals to walk on and a few mushrooms
        context.register(REMOVE_MANGROVE, new BiomeModifiers.RemoveFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.MANGROVE_SWAMP)),
                HolderSet.direct(features.getOrThrow(ResourceKey.create(Registries.PLACED_FEATURE,
                        net.minecraft.resources.ResourceLocation.withDefaultNamespace("trees_mangrove")))),
                java.util.Set.of(GenerationStep.Decoration.VEGETAL_DECORATION)));
        context.register(ADD_MANGROVE, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.MANGROVE_SWAMP)),
                HolderSet.direct(List.of(features.getOrThrow(MANGROVE_SPARSE), features.getOrThrow(MANGROVE_TALL), features.getOrThrow(MANGROVE_STILT),
                        features.getOrThrow(MANGROVE_LEANER), features.getOrThrow(MANGROVE_THICKET),
                        features.getOrThrow(MANGROVE_INKCAPS), features.getOrThrow(MANGROVE_MOSS),
                        features.getOrThrow(MANGROVE_REEDS), features.getOrThrow(MANGROVE_LILIES), features.getOrThrow(MANGROVE_GLOWCAPS),
                        features.getOrThrow(MANGROVE_NIGHTSHADE), features.getOrThrow(MANGROVE_GRASS),
                        features.getOrThrow(MANGROVE_TALL_GRASS), features.getOrThrow(MANGROVE_FERNS), features.getOrThrow(MANGROVE_FLOWERS))),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(MANGROVE_COLOURS, new net.candyperfumeboy.novamterram.worldgen.NTBiomeModifierTypes.SwampLook(
                HolderSet.direct(biomes.getOrThrow(Biomes.MANGROVE_SWAMP)), 0x2F8F7C, 0x123A33, 0x6FA02E, 0x78A83A));
        context.register(registerKeyClay(), new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.MANGROVE_SWAMP)),
                HolderSet.direct(List.of(features.getOrThrow(MANGROVE_CLAY), features.getOrThrow(MANGROVE_MUD))),
                GenerationStep.Decoration.UNDERGROUND_ORES));
        context.register(registerKeyShoal(), new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.MANGROVE_SWAMP)), HolderSet.direct(features.getOrThrow(MANGROVE_SHOAL)),
                GenerationStep.Decoration.LOCAL_MODIFICATIONS));
    }

    private static ResourceKey<BiomeModifier> registerKeyClay() {
        return NTBiomeModifiers.registerKey("mangrove_clay_and_mud");
    }

    private static ResourceKey<BiomeModifier> registerKeyShoal() {
        return NTBiomeModifiers.registerKey("mangrove_shoals");
    }
}
