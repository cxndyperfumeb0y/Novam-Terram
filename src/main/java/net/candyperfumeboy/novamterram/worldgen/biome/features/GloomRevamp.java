package net.candyperfumeboy.novamterram.worldgen.biome.features;

import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedTrees;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;

/**
 * Adds to the vanilla Swamp and Dark Forest without removing anything: willows, snags, hollow logs and stumps, fungus
 * and moss for the Swamp; dead snags, hollow logs, stumps, ferns, glowing-blue and brown fungus and mossy boulders for the
 * Dark Forest. Each biome has its own placed features, so no feature order cycle can come from sharing.
 */
public final class GloomRevamp {
    private GloomRevamp() {}

    private static ResourceKey<PlacedFeature> key(String name) {
        return NTPlacedFeatures.registerKey("gloom_revamp_" + name);
    }

    private static final ResourceKey<PlacedFeature> SWAMP_WISTERIA = key("swamp_wisteria");
    private static final ResourceKey<PlacedFeature> SWAMP_RED_SHROOM = key("swamp_giant_red_mushroom");
    private static final ResourceKey<PlacedFeature> SWAMP_BROWN_SHROOM = key("swamp_giant_brown_mushroom");
    private static final ResourceKey<PlacedFeature> SWAMP_SHRUB = key("swamp_willow_shrub");
    private static final ResourceKey<PlacedFeature> SWAMP_SNAG = key("swamp_snag");
    private static final ResourceKey<PlacedFeature> SWAMP_REEDS = key("swamp_reeds");
    private static final ResourceKey<PlacedFeature> SWAMP_FUNGUS = key("swamp_fungus");
    private static final ResourceKey<PlacedFeature> SWAMP_MOSS = key("swamp_moss");
    private static final ResourceKey<PlacedFeature> SWAMP_LOG = key("swamp_hollow_log");
    private static final ResourceKey<PlacedFeature> SWAMP_STUMP = key("swamp_stump");
    private static final ResourceKey<PlacedFeature> SWAMP_LILIES = key("swamp_lilies");

    private static final ResourceKey<PlacedFeature> DARK_TALL = key("dark_tall_oak");
    private static final ResourceKey<PlacedFeature> DARK_SNAG = key("dark_dead_snag");
    private static final ResourceKey<PlacedFeature> DARK_BLACK_SNAG = key("dark_black_snag");
    private static final ResourceKey<PlacedFeature> DARK_STUMP = key("dark_stump");
    private static final ResourceKey<PlacedFeature> DARK_LOG = key("dark_hollow_log");
    private static final ResourceKey<PlacedFeature> DARK_FUNGUS = key("dark_fungus");
    private static final ResourceKey<PlacedFeature> DARK_BLUE_FUNGUS = key("dark_blue_fungus");
    private static final ResourceKey<PlacedFeature> DARK_BOULDER = key("dark_boulder");
    private static final ResourceKey<PlacedFeature> DARK_FERNS = key("dark_ferns");
    private static final ResourceKey<PlacedFeature> DARK_MOSS = key("dark_moss");

    private static final ResourceKey<BiomeModifier> ADD_SWAMP = NTBiomeModifiers.registerKey("gloom_revamp_swamp");
    private static final ResourceKey<BiomeModifier> ADD_DARK = NTBiomeModifiers.registerKey("gloom_revamp_dark_forest");

    private static List<PlacementModifier> trees(PlacementModifier howMany) {
        List<PlacementModifier> all = new ArrayList<>(NTPlacedFeatures.onDryGround(howMany));
        all.add(all.size() - 1, NTPlacedTrees.spaced());   // before the biome filter
        return all;
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("trees");
        // no willows here any more: a rare wisteria, and rare tall giant mushrooms standing in the damp
        NTPlacedFeatures.register(context, SWAMP_WISTERIA, c.getOrThrow(NTConfiguredFeatures.WISTERIA_TREE_KEY), trees(RarityFilter.onAverageOnceEvery(16)));
        NTPlacedFeatures.register(context, SWAMP_RED_SHROOM, c.getOrThrow(net.minecraft.data.worldgen.features.TreeFeatures.HUGE_RED_MUSHROOM), trees(RarityFilter.onAverageOnceEvery(18)));
        NTPlacedFeatures.register(context, SWAMP_BROWN_SHROOM, c.getOrThrow(net.minecraft.data.worldgen.features.TreeFeatures.HUGE_BROWN_MUSHROOM), trees(RarityFilter.onAverageOnceEvery(18)));
        NTPlacedFeatures.register(context, SWAMP_SNAG, c.getOrThrow(NTConfiguredFeatures.BOG_SNAG_KEY), trees(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.register(context, DARK_TALL, c.getOrThrow(NTConfiguredFeatures.DARK_FOREST_TALL_OAK_KEY), trees(CountPlacement.of(4)));
        NTPlacedFeatures.register(context, DARK_SNAG, c.getOrThrow(NTConfiguredFeatures.DEAD_SNAG_TREE_KEY), trees(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, DARK_BLACK_SNAG, c.getOrThrow(NTConfiguredFeatures.BLACKWOOD_SNAG_KEY), trees(RarityFilter.onAverageOnceEvery(5)));
        NTPlacedFeatures.gate("plants");
        surface(context, c.getOrThrow(NTConfiguredFeatures.WILLOW_SHRUB_KEY), SWAMP_SHRUB, CountPlacement.of(2));
        surface(context, c.getOrThrow(NTConfiguredFeatures.SHORE_REEDS_KEY), SWAMP_REEDS, RarityFilter.onAverageOnceEvery(2));
        surface(context, c.getOrThrow(NTConfiguredFeatures.FEN_MUSHROOM_PATCH), SWAMP_FUNGUS, RarityFilter.onAverageOnceEvery(3));
        surface(context, c.getOrThrow(NTConfiguredFeatures.CYPRESS_LILY_PATCH), SWAMP_LILIES, RarityFilter.onAverageOnceEvery(5));
        surface(context, c.getOrThrow(NTConfiguredFeatures.FEN_MUSHROOM_PATCH), DARK_FUNGUS, RarityFilter.onAverageOnceEvery(3));
        surface(context, c.getOrThrow(NTConfiguredFeatures.BLUE_MUSHROOM_PATCH), DARK_BLUE_FUNGUS, RarityFilter.onAverageOnceEvery(5));
        surface(context, c.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN), DARK_FERNS, RarityFilter.onAverageOnceEvery(5));
        NTPlacedFeatures.gate("terrain");
        ground(context, c.getOrThrow(NTConfiguredFeatures.FEN_MOSS), SWAMP_MOSS, RarityFilter.onAverageOnceEvery(3));
        ground(context, c.getOrThrow(NTConfiguredFeatures.FOREST_HOLLOW_LOG), SWAMP_LOG, RarityFilter.onAverageOnceEvery(5));
        ground(context, c.getOrThrow(NTConfiguredFeatures.HOLLOW_STUMP_KEY), SWAMP_STUMP, RarityFilter.onAverageOnceEvery(8));
        ground(context, c.getOrThrow(NTConfiguredFeatures.HOLLOW_STUMP_KEY), DARK_STUMP, RarityFilter.onAverageOnceEvery(4));
        ground(context, c.getOrThrow(NTConfiguredFeatures.FOREST_HOLLOW_LOG), DARK_LOG, RarityFilter.onAverageOnceEvery(3));
        ground(context, c.getOrThrow(NTConfiguredFeatures.MOSSY_COBBLESTONE_BOULDER), DARK_BOULDER, RarityFilter.onAverageOnceEvery(8));
        ground(context, c.getOrThrow(NTConfiguredFeatures.FEN_MOSS), DARK_MOSS, RarityFilter.onAverageOnceEvery(4));
        NTPlacedFeatures.gate(null);
    }

    private static void surface(BootstrapContext<PlacedFeature> context, Holder<ConfiguredFeature<?, ?>> f,
                                ResourceKey<PlacedFeature> key, PlacementModifier often) {
        NTPlacedFeatures.register(context, key, f, NTPlacedFeatures.onSurface(often));
    }

    private static void ground(BootstrapContext<PlacedFeature> context, Holder<ConfiguredFeature<?, ?>> f,
                               ResourceKey<PlacedFeature> key, PlacementModifier often) {
        NTPlacedFeatures.register(context, key, f, NTPlacedFeatures.onGround(often));
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        add(context, biomes, features, ADD_SWAMP, Biomes.SWAMP, SWAMP_WISTERIA, SWAMP_RED_SHROOM, SWAMP_BROWN_SHROOM, SWAMP_SHRUB, SWAMP_SNAG, SWAMP_REEDS,
                SWAMP_FUNGUS, SWAMP_LILIES, SWAMP_MOSS, SWAMP_LOG, SWAMP_STUMP);
        add(context, biomes, features, ADD_DARK, Biomes.DARK_FOREST, DARK_TALL, DARK_SNAG, DARK_BLACK_SNAG, DARK_FUNGUS, DARK_BLUE_FUNGUS,
                DARK_FERNS, DARK_STUMP, DARK_LOG, DARK_BOULDER, DARK_MOSS);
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
