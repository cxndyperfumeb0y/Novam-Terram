package net.candyperfumeboy.novamterram.worldgen.biome.features;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;

import net.candyperfumeboy.novamterram.worldgen.biome.features.GiantMushroomConfiguration.Shape;

/**
 * Update 140: the Mushroom Fields overhaul.
 * <ul>
 *   <li>on the islands (the vanilla biome, with everything vanilla already puts there kept): four new mushrooms of the mod,
 *       amber, violet, pearl and wisp, each as a small plant and as giants in different shapes (domes and clusters, parasols
 *       and fiddlehead crooks, pagodas and puffballs); sprouts and pale stalks for ground cover; fairy rings; podzol hollows;
 *       and the dappled mooshrooms that carry them;</li>
 *   <li>underneath them, the Fungal Reach: a cave biome of mycelium floors, glowing ceilings, hanging roots and the same
 *       mushrooms grown smaller (its own placed features are listed in {@link #CAVE_FEATURES}).</li>
 * </ul>
 * Every placed feature here belongs to this overhaul alone, so no feature-order cycle can come from sharing with another biome.
 */
public final class MushroomFieldsRevamp {
    private MushroomFieldsRevamp() {}

    private static ResourceKey<ConfiguredFeature<?, ?>> ckey(String n) { return NTConfiguredFeatures.registerKey("mushroom_" + n); }
    private static ResourceKey<PlacedFeature> pkey(String n) { return NTPlacedFeatures.registerKey("mushroom_" + n); }

    // ---- configured: the giants (the first four also grow when a small mushroom is given bone meal) ----
    public static final ResourceKey<ConfiguredFeature<?, ?>> AMBER_GIANT = ckey("amber_dome");
    public static final ResourceKey<ConfiguredFeature<?, ?>> VIOLET_GIANT = ckey("violet_parasol");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PEARL_GIANT = ckey("pearl_pagoda");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WISP_GIANT = ckey("wisp_crook");
    private static final ResourceKey<ConfiguredFeature<?, ?>> AMBER_CLUSTER_C = ckey("amber_cluster");
    private static final ResourceKey<ConfiguredFeature<?, ?>> VIOLET_CROOK_C = ckey("violet_crook");
    private static final ResourceKey<ConfiguredFeature<?, ?>> PEARL_PUFFBALL_C = ckey("pearl_puffball");
    private static final ResourceKey<ConfiguredFeature<?, ?>> WISP_CLUSTER_C = ckey("wisp_cluster");
    private static final ResourceKey<ConfiguredFeature<?, ?>> VIOLET_SMALL_C = ckey("violet_parasol_small");
    private static final ResourceKey<ConfiguredFeature<?, ?>> WISP_SMALL_C = ckey("wisp_crook_small");

    // ---- configured: plants and ground ----
    private static final ResourceKey<ConfiguredFeature<?, ?>> AMBER_PATCH_C = ckey("amber_patch");
    private static final ResourceKey<ConfiguredFeature<?, ?>> VIOLET_PATCH_C = ckey("violet_patch");
    private static final ResourceKey<ConfiguredFeature<?, ?>> PEARL_PATCH_C = ckey("pearl_patch");
    private static final ResourceKey<ConfiguredFeature<?, ?>> WISP_PATCH_C = ckey("wisp_patch");
    private static final ResourceKey<ConfiguredFeature<?, ?>> MEADOW_C = ckey("meadow");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SPROUTS_C = ckey("sprouts");
    private static final ResourceKey<ConfiguredFeature<?, ?>> STALKS_C = ckey("stalks");
    private static final ResourceKey<ConfiguredFeature<?, ?>> FAIRY_RING_C = ckey("fairy_ring");
    private static final ResourceKey<ConfiguredFeature<?, ?>> HOLLOW_C = ckey("podzol_hollow");
    private static final ResourceKey<ConfiguredFeature<?, ?>> CAVE_FLOOR_C = ckey("cave_floor");
    private static final ResourceKey<ConfiguredFeature<?, ?>> CAVE_CEILING_C = ckey("cave_ceiling");

    // ---- placed: the islands ----
    private static final ResourceKey<PlacedFeature> AMBER_DOME = pkey("amber_dome_placed");
    private static final ResourceKey<PlacedFeature> AMBER_CLUSTER = pkey("amber_cluster_placed");
    private static final ResourceKey<PlacedFeature> VIOLET_PARASOL = pkey("violet_parasol_placed");
    private static final ResourceKey<PlacedFeature> VIOLET_CROOK = pkey("violet_crook_placed");
    private static final ResourceKey<PlacedFeature> PEARL_PAGODA = pkey("pearl_pagoda_placed");
    private static final ResourceKey<PlacedFeature> PEARL_PUFFBALL = pkey("pearl_puffball_placed");
    private static final ResourceKey<PlacedFeature> WISP_CROOK = pkey("wisp_crook_placed");
    private static final ResourceKey<PlacedFeature> WISP_CLUSTER = pkey("wisp_cluster_placed");
    private static final ResourceKey<PlacedFeature> AMBER_PATCH = pkey("amber_patch_placed");
    private static final ResourceKey<PlacedFeature> VIOLET_PATCH = pkey("violet_patch_placed");
    private static final ResourceKey<PlacedFeature> PEARL_PATCH = pkey("pearl_patch_placed");
    private static final ResourceKey<PlacedFeature> WISP_PATCH = pkey("wisp_patch_placed");
    private static final ResourceKey<PlacedFeature> MEADOW = pkey("meadow_placed");
    private static final ResourceKey<PlacedFeature> SPROUTS = pkey("sprouts_placed");
    private static final ResourceKey<PlacedFeature> STALKS = pkey("stalks_placed");
    private static final ResourceKey<PlacedFeature> FAIRY_RING = pkey("fairy_ring_placed");
    private static final ResourceKey<PlacedFeature> HOLLOW = pkey("podzol_hollow_placed");

    // ---- placed: the cave (read by NTBiomeFactory.createFungalReach) ----
    private static final ResourceKey<PlacedFeature> CAVE_FLOOR = pkey("cave_floor_placed");
    private static final ResourceKey<PlacedFeature> CAVE_CEILING = pkey("cave_ceiling_placed");
    private static final ResourceKey<PlacedFeature> CAVE_AMBER = pkey("cave_amber_placed");
    private static final ResourceKey<PlacedFeature> CAVE_PEARL = pkey("cave_pearl_placed");
    private static final ResourceKey<PlacedFeature> CAVE_VIOLET = pkey("cave_violet_placed");
    private static final ResourceKey<PlacedFeature> CAVE_WISP = pkey("cave_wisp_placed");
    private static final ResourceKey<PlacedFeature> CAVE_WISP_CLUSTER = pkey("cave_wisp_cluster_placed");
    private static final ResourceKey<PlacedFeature> CAVE_RING = pkey("cave_ring_placed");

    /** The Fungal Reach's own decoration, in the order it is added to the biome. */
    public static final List<ResourceKey<PlacedFeature>> CAVE_FEATURES = List.of(
            CAVE_FLOOR, CAVE_CEILING, CAVE_AMBER, CAVE_PEARL, CAVE_VIOLET, CAVE_WISP, CAVE_WISP_CLUSTER, CAVE_RING);

    private static final ResourceKey<BiomeModifier> ADD_GROUND = NTBiomeModifiers.registerKey("mushroom_fields_ground");
    private static final ResourceKey<BiomeModifier> ADD_GIANTS = NTBiomeModifiers.registerKey("mushroom_fields_giants");
    private static final ResourceKey<BiomeModifier> ADD_PLANTS = NTBiomeModifiers.registerKey("mushroom_fields_plants");
    private static final ResourceKey<BiomeModifier> ADD_MOOSHROOMS = NTBiomeModifiers.registerKey("mushroom_fields_mooshrooms");

    private static BlockStateProvider states(Object... pairs) {
        SimpleWeightedRandomList.Builder<BlockState> b = SimpleWeightedRandomList.builder();
        for (int i = 0; i < pairs.length; i += 2) {
            b.add(((Block) pairs[i]).defaultBlockState(), (Integer) pairs[i + 1]);
        }
        return new WeightedStateProvider(b);
    }

    private static GiantMushroomConfiguration giant(Shape shape, Block cap, int minH, int maxH, int minR, int maxR) {
        return new GiantMushroomConfiguration(shape, cap, minH, maxH, minR, maxR);
    }

    private static RandomPatchConfiguration patch(int tries, int xz, int y, BlockStateProvider blocks) {
        return new RandomPatchConfiguration(tries, xz, y, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(blocks)));
    }

    // ================================================================================================
    // configured
    // ================================================================================================
    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        Block amber = NTBlocks.AMBER_CAP_BLOCK.get(), violet = NTBlocks.VIOLET_CAP_BLOCK.get();
        Block pearl = NTBlocks.PEARL_CAP_BLOCK.get(), wisp = NTBlocks.WISP_CAP_BLOCK.get();
        var giantMushroom = NTFeatures.GIANT_MUSHROOM.get();

        NTConfiguredFeatures.register(context, AMBER_GIANT, giantMushroom, giant(Shape.DOME, amber, 3, 5, 4, 5));
        NTConfiguredFeatures.register(context, AMBER_CLUSTER_C, giantMushroom, giant(Shape.CLUSTER, amber, 3, 4, 3, 3));
        NTConfiguredFeatures.register(context, VIOLET_GIANT, giantMushroom, giant(Shape.PARASOL, violet, 7, 11, 5, 7));
        NTConfiguredFeatures.register(context, VIOLET_CROOK_C, giantMushroom, giant(Shape.CROOK, violet, 7, 9, 3, 4));
        NTConfiguredFeatures.register(context, VIOLET_SMALL_C, giantMushroom, giant(Shape.PARASOL, violet, 4, 6, 3, 4));
        NTConfiguredFeatures.register(context, PEARL_GIANT, giantMushroom, giant(Shape.PAGODA, pearl, 10, 15, 5, 6));
        NTConfiguredFeatures.register(context, PEARL_PUFFBALL_C, giantMushroom, giant(Shape.PUFFBALL, pearl, 1, 1, 2, 4));
        NTConfiguredFeatures.register(context, WISP_GIANT, giantMushroom, giant(Shape.CROOK, wisp, 8, 11, 3, 4));
        NTConfiguredFeatures.register(context, WISP_SMALL_C, giantMushroom, giant(Shape.CROOK, wisp, 4, 6, 3, 3));
        NTConfiguredFeatures.register(context, WISP_CLUSTER_C, giantMushroom, giant(Shape.CLUSTER, wisp, 2, 3, 3, 3));

        // small mushrooms: a single kind per patch, and a mixed meadow with sprouts and stalks among them
        NTConfiguredFeatures.register(context, AMBER_PATCH_C, Feature.RANDOM_PATCH, patch(22, 5, 2, BlockStateProvider.simple(NTBlocks.AMBER_CAP.get())));
        NTConfiguredFeatures.register(context, VIOLET_PATCH_C, Feature.RANDOM_PATCH, patch(18, 5, 2, BlockStateProvider.simple(NTBlocks.VIOLET_CAP.get())));
        NTConfiguredFeatures.register(context, PEARL_PATCH_C, Feature.RANDOM_PATCH, patch(22, 5, 2, BlockStateProvider.simple(NTBlocks.PEARL_CAP.get())));
        NTConfiguredFeatures.register(context, WISP_PATCH_C, Feature.RANDOM_PATCH, patch(16, 4, 2, BlockStateProvider.simple(NTBlocks.WISP_CAP.get())));
        NTConfiguredFeatures.register(context, MEADOW_C, Feature.RANDOM_PATCH, patch(40, 7, 2, states(
                NTBlocks.AMBER_CAP.get(), 3, NTBlocks.VIOLET_CAP.get(), 3, NTBlocks.PEARL_CAP.get(), 3, NTBlocks.WISP_CAP.get(), 1,
                NTBlocks.SPORE_SPROUT.get(), 6, Blocks.RED_MUSHROOM, 1, Blocks.BROWN_MUSHROOM, 1)));
        NTConfiguredFeatures.register(context, SPROUTS_C, Feature.RANDOM_PATCH, patch(52, 6, 2, BlockStateProvider.simple(NTBlocks.SPORE_SPROUT.get())));
        NTConfiguredFeatures.register(context, STALKS_C, Feature.RANDOM_PATCH, patch(20, 4, 2, BlockStateProvider.simple(NTBlocks.PALE_STALKS.get())));
        NTConfiguredFeatures.register(context, FAIRY_RING_C, NTFeatures.FAIRY_RING.get(), NoneFeatureConfiguration.INSTANCE);
        NTConfiguredFeatures.register(context, HOLLOW_C, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.PODZOL.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.MYCELIUM)), UniformInt.of(2, 4), 1));

        // the cave: mycelium and podzol floors with mushrooms and sprouts, a ceiling of mycelium and shroomlight hung with roots
        BlockStateProvider floorPlants = states(
                NTBlocks.AMBER_CAP.get(), 3, NTBlocks.VIOLET_CAP.get(), 3, NTBlocks.PEARL_CAP.get(), 3, NTBlocks.WISP_CAP.get(), 4,
                NTBlocks.SPORE_SPROUT.get(), 6, NTBlocks.PALE_STALKS.get(), 2);
        NTConfiguredFeatures.register(context, CAVE_FLOOR_C, Feature.VEGETATION_PATCH, new VegetationPatchConfiguration(
                BlockTags.MOSS_REPLACEABLE, states(Blocks.MYCELIUM, 8, Blocks.PODZOL, 3),
                PlacementUtils.inlinePlaced(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(floorPlants)),
                CaveSurface.FLOOR, ConstantInt.of(1), 0.0F, 5, 0.22F, UniformInt.of(4, 7), 0.3F));
        NTConfiguredFeatures.register(context, CAVE_CEILING_C, Feature.VEGETATION_PATCH, new VegetationPatchConfiguration(
                BlockTags.MOSS_REPLACEABLE, states(Blocks.MYCELIUM, 7, Blocks.SHROOMLIGHT, 1),
                PlacementUtils.inlinePlaced(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.HANGING_ROOTS))),
                CaveSurface.CEILING, UniformInt.of(1, 2), 0.0F, 5, 0.12F, UniformInt.of(3, 6), 0.3F));
    }

    // ================================================================================================
    // placed
    // ================================================================================================
    private static List<PlacementModifier> caveFloor(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                EnvironmentScanPlacement.scanningFor(Direction.DOWN, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12),
                RandomOffsetPlacement.vertical(ConstantInt.of(1)), BiomeFilter.biome());
    }

    private static List<PlacementModifier> caveCeiling(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                EnvironmentScanPlacement.scanningFor(Direction.UP, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12),
                RandomOffsetPlacement.vertical(ConstantInt.of(-1)), BiomeFilter.biome());
    }

    private static void dry(BootstrapContext<PlacedFeature> context, HolderGetter<ConfiguredFeature<?, ?>> c,
                            ResourceKey<ConfiguredFeature<?, ?>> feature, ResourceKey<PlacedFeature> key, PlacementModifier often) {
        NTPlacedFeatures.register(context, key, c.getOrThrow(feature), NTPlacedFeatures.onDryGround(often));
    }

    private static void ground(BootstrapContext<PlacedFeature> context, HolderGetter<ConfiguredFeature<?, ?>> c,
                               ResourceKey<ConfiguredFeature<?, ?>> feature, ResourceKey<PlacedFeature> key, PlacementModifier often) {
        NTPlacedFeatures.register(context, key, c.getOrThrow(feature), NTPlacedFeatures.onGround(often));
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);

        // the islands (switched together by features/mushroom overhaul in the config)
        NTPlacedFeatures.gate("mushroom");
        CountPlacement upToTwo = CountPlacement.of(UniformInt.of(0, 2));
        dry(context, c, AMBER_GIANT, AMBER_DOME, upToTwo);
        dry(context, c, AMBER_CLUSTER_C, AMBER_CLUSTER, RarityFilter.onAverageOnceEvery(3));
        dry(context, c, VIOLET_GIANT, VIOLET_PARASOL, upToTwo);
        dry(context, c, VIOLET_CROOK_C, VIOLET_CROOK, RarityFilter.onAverageOnceEvery(4));
        dry(context, c, PEARL_GIANT, PEARL_PAGODA, RarityFilter.onAverageOnceEvery(3));
        dry(context, c, PEARL_PUFFBALL_C, PEARL_PUFFBALL, upToTwo);
        dry(context, c, WISP_GIANT, WISP_CROOK, RarityFilter.onAverageOnceEvery(4));
        dry(context, c, WISP_CLUSTER_C, WISP_CLUSTER, RarityFilter.onAverageOnceEvery(3));

        ground(context, c, HOLLOW_C, HOLLOW, RarityFilter.onAverageOnceEvery(3));
        ground(context, c, AMBER_PATCH_C, AMBER_PATCH, RarityFilter.onAverageOnceEvery(2));
        ground(context, c, VIOLET_PATCH_C, VIOLET_PATCH, RarityFilter.onAverageOnceEvery(2));
        ground(context, c, PEARL_PATCH_C, PEARL_PATCH, RarityFilter.onAverageOnceEvery(2));
        ground(context, c, WISP_PATCH_C, WISP_PATCH, RarityFilter.onAverageOnceEvery(3));
        ground(context, c, MEADOW_C, MEADOW, CountPlacement.of(2));
        ground(context, c, SPROUTS_C, SPROUTS, CountPlacement.of(3));
        ground(context, c, STALKS_C, STALKS, CountPlacement.of(2));
        ground(context, c, FAIRY_RING_C, FAIRY_RING, RarityFilter.onAverageOnceEvery(6));

        // the cave (always on with the biome: the biome itself is what the config switch turns off)
        NTPlacedFeatures.gate(null);
        NTPlacedFeatures.register(context, CAVE_FLOOR, c.getOrThrow(CAVE_FLOOR_C), caveFloor(36));
        NTPlacedFeatures.register(context, CAVE_CEILING, c.getOrThrow(CAVE_CEILING_C), caveCeiling(26));
        NTPlacedFeatures.register(context, CAVE_AMBER, c.getOrThrow(AMBER_CLUSTER_C), caveFloor(6));
        NTPlacedFeatures.register(context, CAVE_PEARL, c.getOrThrow(PEARL_PUFFBALL_C), caveFloor(7));
        NTPlacedFeatures.register(context, CAVE_VIOLET, c.getOrThrow(VIOLET_SMALL_C), caveFloor(5));
        NTPlacedFeatures.register(context, CAVE_WISP, c.getOrThrow(WISP_SMALL_C), caveFloor(5));
        NTPlacedFeatures.register(context, CAVE_WISP_CLUSTER, c.getOrThrow(WISP_CLUSTER_C), caveFloor(5));
        NTPlacedFeatures.register(context, CAVE_RING, c.getOrThrow(FAIRY_RING_C), caveFloor(2));
    }

    // ================================================================================================
    // biome modifiers: what the vanilla Mushroom Fields gain
    // ================================================================================================
    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        add(context, biomes, features, ADD_GROUND, GenerationStep.Decoration.LOCAL_MODIFICATIONS, HOLLOW);
        add(context, biomes, features, ADD_GIANTS, GenerationStep.Decoration.VEGETAL_DECORATION,
                AMBER_DOME, AMBER_CLUSTER, VIOLET_PARASOL, VIOLET_CROOK, PEARL_PAGODA, PEARL_PUFFBALL, WISP_CROOK, WISP_CLUSTER);
        add(context, biomes, features, ADD_PLANTS, GenerationStep.Decoration.VEGETAL_DECORATION,
                AMBER_PATCH, VIOLET_PATCH, PEARL_PATCH, WISP_PATCH, MEADOW, SPROUTS, STALKS, FAIRY_RING);
        // the vanilla red and brown mooshrooms stay; the dappled ones join them
        context.register(ADD_MOOSHROOMS, new BiomeModifiers.AddSpawnsBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.MUSHROOM_FIELDS)),
                List.of(new MobSpawnSettings.SpawnerData(NTEntities.DAPPLED_MOOSHROOM.get(), 10, 2, 4))));
    }

    @SafeVarargs
    private static void add(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features,
                            ResourceKey<BiomeModifier> modifier, GenerationStep.Decoration step, ResourceKey<PlacedFeature>... list) {
        List<Holder<PlacedFeature>> holders = new ArrayList<>();
        for (ResourceKey<PlacedFeature> k : list) {
            holders.add(features.getOrThrow(k));
        }
        context.register(modifier, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.MUSHROOM_FIELDS)), HolderSet.direct(holders), step));
    }
}
