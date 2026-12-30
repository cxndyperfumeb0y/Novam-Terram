package net.candyperfumeboy.novamterram.worldgen.biome.features.darkforest;

import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedTrees;
import net.candyperfumeboy.novamterram.worldgen.biome.features.mushroomfields.MushroomFieldsFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.plant.SpanishMossFeature;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.inline;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/**
 * Adds to the vanilla Swamp and Dark Forest without removing anything: snags, hollow logs and stumps, reeds
 * and moss for the Swamp (its alders, mushrooms and Spanish moss are in SwampFeatures); dead snags, hollow logs, stumps, ferns, glowing-blue and brown fungus and mossy boulders for the
 * Dark Forest. Each biome has its own placed features, so no feature order cycle can come from sharing.
 */
public final class DarkForestFeatures {
    private DarkForestFeatures() {}

    private static ResourceKey<PlacedFeature> key(String name) {
        return NTPlacedFeatures.registerKey("gloom_revamp_" + name);
    }

    private static final ResourceKey<PlacedFeature> SWAMP_SNAG = key("swamp_snag");
    private static final ResourceKey<PlacedFeature> SWAMP_REEDS = key("swamp_reeds");
    private static final ResourceKey<PlacedFeature> SWAMP_FUNGUS = key("swamp_fungus");
    private static final ResourceKey<PlacedFeature> SWAMP_MOSS = key("swamp_moss");
    private static final ResourceKey<PlacedFeature> SWAMP_LOG = key("swamp_hollow_log");
    private static final ResourceKey<PlacedFeature> SWAMP_STUMP = key("swamp_stump");
    private static final ResourceKey<PlacedFeature> SWAMP_LILIES = key("swamp_lilies");

    private static final ResourceKey<PlacedFeature> DARK_TALL = key("dark_tall_oak");
    private static final ResourceKey<PlacedFeature> DARK_WOODS = key("dark_forest_woods");
    private static final ResourceKey<BiomeModifier> REMOVE_DARK_VEGETATION = NTBiomeModifiers.registerKey("gloom_remove_dark_vegetation");
    private static final ResourceKey<PlacedFeature> DARK_SNAG = key("dark_dead_snag");
    private static final ResourceKey<PlacedFeature> DARK_STUMP = key("dark_stump");
    private static final ResourceKey<PlacedFeature> DARK_LOG = key("dark_hollow_log");
    private static final ResourceKey<PlacedFeature> DARK_FUNGUS = key("dark_fungus");
    private static final ResourceKey<PlacedFeature> DARK_BLUE_FUNGUS = key("dark_blue_fungus");
    private static final ResourceKey<PlacedFeature> DARK_BOULDER = key("dark_boulder");
    private static final ResourceKey<PlacedFeature> DARK_FERNS = key("dark_ferns");
    private static final ResourceKey<PlacedFeature> DARK_MOSS = key("dark_moss");
    private static final ResourceKey<PlacedFeature> DARK_COARSE = key("dark_coarse_dirt");
    private static final ResourceKey<PlacedFeature> DARK_HANGING_MOSS = key("dark_hanging_moss");
    private static final ResourceKey<PlacedFeature> DARK_BERRIES = key("dark_berries");
    private static final ResourceKey<PlacedFeature> DARK_GROWTH = key("dark_undergrowth");
    private static final ResourceKey<PlacedFeature> DARK_WEBS = key("dark_cobwebs");
    private static final ResourceKey<PlacedFeature> DARK_WISPS = key("dark_wisp_patch");
    private static final ResourceKey<PlacedFeature> DARK_WISP_CROOK = key("dark_wisp_crook");
    private static final ResourceKey<PlacedFeature> DARK_WISP_CLUSTER = key("dark_wisp_cluster");
    private static final ResourceKey<PlacedFeature> DARK_RED_TOADSTOOL = key("dark_red_toadstool");
    private static final ResourceKey<PlacedFeature> DARK_RED_LEANER = key("dark_red_leaner");
    private static final ResourceKey<PlacedFeature> DARK_RED_BELL = key("dark_red_bell");
    private static final ResourceKey<PlacedFeature> DARK_BROWN_TOADSTOOL = key("dark_brown_toadstool");
    private static final ResourceKey<PlacedFeature> DARK_BROWN_LEANER = key("dark_brown_leaner");
    private static final ResourceKey<PlacedFeature> DARK_BROWN_BELL = key("dark_brown_bell");
    private static final ResourceKey<PlacedFeature> DARK_HUGE_RED = key("dark_huge_red");
    private static final ResourceKey<PlacedFeature> DARK_HUGE_BROWN = key("dark_huge_brown");
    private static final ResourceKey<BiomeModifier> DARK_WOLVES = NTBiomeModifiers.registerKey("dark_forest_wolves");

    private static final ResourceKey<BiomeModifier> ADD_SWAMP = NTBiomeModifiers.registerKey("gloom_revamp_swamp");
    private static final ResourceKey<BiomeModifier> ADD_DARK = NTBiomeModifiers.registerKey("gloom_revamp_dark_forest");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("trees");
        // no willows or wisteria here any more; the alders, the mushrooms and the moss are SwampFeatures's
        NTPlacedFeatures.register(context, SWAMP_SNAG, c.getOrThrow(NTConfiguredFeatures.BOG_SNAG_KEY), spaced(RarityFilter.onAverageOnceEvery(4)));
        // Update 154: far fewer trees (the noise count was up to 32 a chunk), none over water (a tree on water got a block of dirt
        // under it and floated), and every tree clear of its neighbours' canopy. The same slow noise still makes close stands and glades.
        NTPlacedFeatures.register(context, DARK_WOODS, c.getOrThrow(NTConfiguredFeatures.DARK_FOREST_VEGETATION_KEY),
                NTPlacedTrees.spacedDryGround(net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement.of(7, 160.0D, 0.25D)));
        NTPlacedFeatures.register(context, DARK_TALL, c.getOrThrow(NTConfiguredFeatures.DARK_FOREST_TALL_OAK_KEY), spaced(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, DARK_SNAG, c.getOrThrow(NTConfiguredFeatures.DARK_FOREST_SNAG_KEY), spaced(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.gate("plants");
        // grey-green moss hanging from the canopy, the odd sweet berry thicket and shaded ferns and grass between the trunks
        NTPlacedFeatures.register(context, DARK_HANGING_MOSS, inline(NTFeatures.SPANISH_MOSS.get(), new SpanishMossFeature.Config(8, 5, 1, 3, 0.07F)),
                List.of(CountPlacement.of(2), net.minecraft.world.level.levelgen.placement.InSquarePlacement.spread(),
                        net.minecraft.data.worldgen.placement.PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        net.minecraft.world.level.levelgen.placement.BiomeFilter.biome()));
        surface(context, c.getOrThrow(VegetationFeatures.PATCH_BERRY_BUSH), DARK_BERRIES, RarityFilter.onAverageOnceEvery(6));
        surface(context, c.getOrThrow(VegetationFeatures.PATCH_TAIGA_GRASS), DARK_GROWTH, RarityFilter.onAverageOnceEvery(2));
        // spiders' webs between the trunks near the ground
        surface(context, inline(Feature.RANDOM_PATCH, FeatureUtils.simpleRandomPatchConfiguration(3,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.COBWEB))))),
                DARK_WEBS, RarityFilter.onAverageOnceEvery(5));
        // Update 154: the forest floor is mushroom country. Small browns and reds, patches of glowing wisp caps, and the giant mushrooms
        // in every shape (the mod's toadstools, leaners and bells in red and brown, glowing wisp crooks, and vanilla's huge ones)
        surface(context, c.getOrThrow(MushroomFieldsFeatures.WISP_PATCH_C), DARK_WISPS, RarityFilter.onAverageOnceEvery(3));
        mushroom(context, c, MushroomFieldsFeatures.WISP_SMALL_C, DARK_WISP_CROOK, 9);
        mushroom(context, c, MushroomFieldsFeatures.WISP_CLUSTER_C, DARK_WISP_CLUSTER, 8);
        mushroom(context, c, MushroomFieldsFeatures.RED_TOADSTOOL_C, DARK_RED_TOADSTOOL, 10);
        mushroom(context, c, MushroomFieldsFeatures.RED_LEANER_C, DARK_RED_LEANER, 14);
        mushroom(context, c, MushroomFieldsFeatures.RED_BELL_C, DARK_RED_BELL, 14);
        mushroom(context, c, MushroomFieldsFeatures.BROWN_TOADSTOOL_C, DARK_BROWN_TOADSTOOL, 10);
        mushroom(context, c, MushroomFieldsFeatures.BROWN_LEANER_C, DARK_BROWN_LEANER, 14);
        mushroom(context, c, MushroomFieldsFeatures.BROWN_BELL_C, DARK_BROWN_BELL, 14);
        mushroom(context, c, TreeFeatures.HUGE_RED_MUSHROOM, DARK_HUGE_RED, 8);
        mushroom(context, c, TreeFeatures.HUGE_BROWN_MUSHROOM, DARK_HUGE_BROWN, 8);
        surface(context, c.getOrThrow(NTConfiguredFeatures.SHORE_REEDS_KEY), SWAMP_REEDS, RarityFilter.onAverageOnceEvery(2));
        surface(context, c.getOrThrow(NTConfiguredFeatures.FEN_MUSHROOM_PATCH), SWAMP_FUNGUS, RarityFilter.onAverageOnceEvery(3));
        surface(context, c.getOrThrow(NTConfiguredFeatures.CYPRESS_LILY_PATCH), SWAMP_LILIES, RarityFilter.onAverageOnceEvery(5));
        surface(context, c.getOrThrow(NTConfiguredFeatures.FEN_MUSHROOM_PATCH), DARK_FUNGUS, RarityFilter.onAverageOnceEvery(2));
        surface(context, c.getOrThrow(NTConfiguredFeatures.BLUE_MUSHROOM_PATCH), DARK_BLUE_FUNGUS, RarityFilter.onAverageOnceEvery(3));
        surface(context, c.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN), DARK_FERNS, RarityFilter.onAverageOnceEvery(5));
        NTPlacedFeatures.gate("terrain");
        ground(context, c.getOrThrow(NTConfiguredFeatures.FEN_MOSS), SWAMP_MOSS, RarityFilter.onAverageOnceEvery(3));
        ground(context, c.getOrThrow(NTConfiguredFeatures.FOREST_HOLLOW_LOG), SWAMP_LOG, RarityFilter.onAverageOnceEvery(5));
        ground(context, c.getOrThrow(NTConfiguredFeatures.HOLLOW_STUMP_KEY), SWAMP_STUMP, RarityFilter.onAverageOnceEvery(8));
        ground(context, c.getOrThrow(NTConfiguredFeatures.HOLLOW_STUMP_KEY), DARK_STUMP, RarityFilter.onAverageOnceEvery(4));
        ground(context, c.getOrThrow(NTConfiguredFeatures.FOREST_HOLLOW_LOG), DARK_LOG, RarityFilter.onAverageOnceEvery(3));
        ground(context, c.getOrThrow(NTConfiguredFeatures.MOSSY_COBBLESTONE_BOULDER), DARK_BOULDER, RarityFilter.onAverageOnceEvery(8));
        // bare earth under the deepest canopy: coarse dirt (no podzol, update 154)
        ground(context, disk(Blocks.COARSE_DIRT, 1, 3), DARK_COARSE, RarityFilter.onAverageOnceEvery(4));
        ground(context, c.getOrThrow(NTConfiguredFeatures.FEN_MOSS), DARK_MOSS, RarityFilter.onAverageOnceEvery(4));
        NTPlacedFeatures.gate(null);
    }

    /** A giant mushroom, once in every {@code onceEvery} chunks, on dry ground (the feature itself checks for room). */
    private static void mushroom(BootstrapContext<PlacedFeature> context, HolderGetter<ConfiguredFeature<?, ?>> c,
                                 ResourceKey<ConfiguredFeature<?, ?>> feature, ResourceKey<PlacedFeature> key, int onceEvery) {
        NTPlacedFeatures.register(context, key, c.getOrThrow(feature), NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(onceEvery)));
    }

    private static void surface(BootstrapContext<PlacedFeature> context, Holder<ConfiguredFeature<?, ?>> f,
                                ResourceKey<PlacedFeature> key, PlacementModifier often) {
        NTPlacedFeatures.register(context, key, f, NTPlacedFeatures.onSurface(often));
    }

    /** A small disc of the given block laid over dirt or grass. */
    private static Holder<ConfiguredFeature<?, ?>> disk(net.minecraft.world.level.block.Block block, int minRadius, int maxRadius) {
        return inline(Feature.DISK, new DiskConfiguration(
                RuleBasedBlockStateProvider.simple(block),
                BlockPredicate.matchesBlocks(List.of(Blocks.DIRT, Blocks.GRASS_BLOCK)),
                UniformInt.of(minRadius, maxRadius), 1));
    }

    private static void ground(BootstrapContext<PlacedFeature> context, Holder<ConfiguredFeature<?, ?>> f,
                               ResourceKey<PlacedFeature> key, PlacementModifier often) {
        NTPlacedFeatures.register(context, key, f, NTPlacedFeatures.onGround(often));
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        add(context, biomes, features, ADD_SWAMP, Biomes.SWAMP, SWAMP_REEDS,
                SWAMP_FUNGUS, SWAMP_LILIES, SWAMP_MOSS, SWAMP_LOG, SWAMP_STUMP);
        // every tree of the vanilla Dark Forest is taller now: its own tree mix gives way to ours
        context.register(REMOVE_DARK_VEGETATION, new net.candyperfumeboy.novamterram.worldgen.NTBiomeModifierTypes.GatedRemove(
                HolderSet.direct(biomes.getOrThrow(Biomes.DARK_FOREST)),
                HolderSet.direct(features.getOrThrow(net.minecraft.data.worldgen.placement.VegetationPlacements.DARK_FOREST_VEGETATION)),
                GenerationStep.Decoration.VEGETAL_DECORATION, "dark_forest"));
        add(context, biomes, features, ADD_DARK, Biomes.DARK_FOREST, DARK_WOODS, DARK_TALL, DARK_SNAG, DARK_FUNGUS, DARK_BLUE_FUNGUS,
                DARK_FERNS, DARK_STUMP, DARK_LOG, DARK_BOULDER, DARK_COARSE, DARK_MOSS,
                DARK_HANGING_MOSS, DARK_BERRIES, DARK_GROWTH, DARK_WEBS, DARK_WISPS, DARK_WISP_CROOK, DARK_WISP_CLUSTER,
                DARK_RED_TOADSTOOL, DARK_RED_LEANER, DARK_RED_BELL, DARK_BROWN_TOADSTOOL, DARK_BROWN_LEANER, DARK_BROWN_BELL,
                DARK_HUGE_RED, DARK_HUGE_BROWN);
        // wolves hunt in packs under the canopy (the vanilla wolf, as in the taigas)
        context.register(DARK_WOLVES, new BiomeModifiers.AddSpawnsBiomeModifier(HolderSet.direct(biomes.getOrThrow(Biomes.DARK_FOREST)),
                List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.minecraft.world.entity.EntityType.WOLF, 5, 3, 5))));
    }

    @SafeVarargs
    private static void add(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features,
                            ResourceKey<BiomeModifier> modifier, ResourceKey<Biome> biome, ResourceKey<PlacedFeature>... list) {
        List<Holder<PlacedFeature>> holders = new ArrayList<>();
        for (ResourceKey<PlacedFeature> k : list) {
            holders.add(features.getOrThrow(k));
        }
        context.register(modifier, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(biome)), HolderSet.direct(holders), GenerationStep.Decoration.VEGETAL_DECORATION));
    }
}
