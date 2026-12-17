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
 * An overhaul of the four vanilla taigas that keeps the vanilla trees. The new hand-built shapes (fraser fir, frost spruce, black spruce) are added among them, not instead of them, and the understory is much fuller: berry thickets, bunchberry,
 * chanterelles, mushrooms, ferns, grass, berry bushes, fallen logs, hollow stumps, snags, mossy boulders and moss.
 * Podzol is rare in the plain taiga's ground (see NTSurfaceRules).
 * <p>
 * Each biome's added trees use their own placed features, and the shared understory goes in the same order everywhere,
 * so no "feature order cycle" can come from this.
 */
public final class TaigaRevamp {
    private TaigaRevamp() {}

    private static ResourceKey<PlacedFeature> key(String name) {
        return NTPlacedFeatures.registerKey("taiga_revamp_" + name);
    }

    // trees, one set per biome
    private static final ResourceKey<PlacedFeature> TAIGA_FIR = key("taiga_fir");
    private static final ResourceKey<PlacedFeature> TAIGA_FROST = key("taiga_frost_spruce");
    private static final ResourceKey<PlacedFeature> TAIGA_SPIRE = key("taiga_spire_spruce");
    private static final ResourceKey<PlacedFeature> TAIGA_WIND = key("taiga_windswept_spruce");
    private static final ResourceKey<PlacedFeature> SNOWY_LADEN = key("snowy_laden_spruce");
    private static final ResourceKey<PlacedFeature> SNOWY_WIND = key("snowy_windswept_spruce");
    private static final ResourceKey<PlacedFeature> PINE_SPIRE = key("pine_spire_spruce");
    private static final ResourceKey<PlacedFeature> SPRUCE_SPIRE = key("spruce_spire_spruce");
    private static final ResourceKey<PlacedFeature> CLEARING_GRASS = key("clearing_grass");
    private static final ResourceKey<PlacedFeature> CLEARING_FLOWERS = key("clearing_flowers");
    private static final ResourceKey<PlacedFeature> BERRY_GLADE = key("berry_glade");
    private static final ResourceKey<PlacedFeature> MUSHROOM_RING = key("mushroom_ring");
    private static final ResourceKey<PlacedFeature> ERRATIC = key("mossy_erratic");
    private static final ResourceKey<PlacedFeature> GIANT_STUMP = key("giant_stump");
    private static final ResourceKey<PlacedFeature> SNOW_PATCHES = key("snow_patches");
    private static final ResourceKey<PlacedFeature> SNOWY_FROST = key("snowy_frost_spruce");
    private static final ResourceKey<PlacedFeature> TAIGA_BLACK = key("taiga_black_spruce");
    private static final ResourceKey<PlacedFeature> SNOWY_BLACK = key("snowy_black_spruce");
    // understory shared by all four, in this order
    private static final ResourceKey<PlacedFeature> BERRIES = key("berries");
    private static final ResourceKey<PlacedFeature> BUNCHBERRY = key("bunchberry");
    private static final ResourceKey<PlacedFeature> LOGS = key("fallen_logs");
    private static final ResourceKey<PlacedFeature> STUMPS = key("hollow_stumps");
    private static final ResourceKey<PlacedFeature> SNAGS = key("snags");
    private static final ResourceKey<PlacedFeature> BOULDERS = key("boulders");
    private static final ResourceKey<PlacedFeature> FERNS = key("ferns");
    private static final ResourceKey<PlacedFeature> GRASS = key("grass");
    private static final ResourceKey<PlacedFeature> BERRY_BUSHES = key("berry_bushes");
    private static final ResourceKey<PlacedFeature> MUSHROOMS = key("mushrooms");
    private static final ResourceKey<PlacedFeature> LOGS_MORE = key("fallen_logs_more");
    // the three that are not snowy
    private static final ResourceKey<PlacedFeature> CHANTERELLES = key("chanterelles");
    private static final ResourceKey<PlacedFeature> HUCKLEBERRY = key("huckleberry");
    private static final ResourceKey<PlacedFeature> MOSS = key("moss");

    private static final ResourceKey<BiomeModifier> ADD_TAIGA = NTBiomeModifiers.registerKey("taiga_revamp_taiga");
    private static final ResourceKey<BiomeModifier> ADD_SNOWY = NTBiomeModifiers.registerKey("taiga_revamp_snowy");
    private static final ResourceKey<BiomeModifier> ADD_PINE = NTBiomeModifiers.registerKey("taiga_revamp_old_growth_pine");
    private static final ResourceKey<BiomeModifier> ADD_SPRUCE = NTBiomeModifiers.registerKey("taiga_revamp_old_growth_spruce");
    private static final ResourceKey<BiomeModifier> ADD_CLEARINGS = NTBiomeModifiers.registerKey("taiga_revamp_clearings");
    private static final ResourceKey<BiomeModifier> ADD_EXTRAS = NTBiomeModifiers.registerKey("taiga_revamp_extras");
    private static final ResourceKey<BiomeModifier> ADD_SNOW_LITTER = NTBiomeModifiers.registerKey("taiga_revamp_snow_litter");
    private static final ResourceKey<BiomeModifier> ADD_UNDERSTORY = NTBiomeModifiers.registerKey("taiga_revamp_understory");
    private static final ResourceKey<BiomeModifier> ADD_MILD_UNDERSTORY = NTBiomeModifiers.registerKey("taiga_revamp_mild_understory");

    /** Trees kept apart from each other and on dry ground. */
    private static List<PlacementModifier> trees(PlacementModifier howMany) {
        List<PlacementModifier> all = new ArrayList<>(NTPlacedFeatures.onDryGround(howMany));
        all.add(all.size() - 1, NTPlacedTrees.spaced());   // before the biome filter
        return all;
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("trees");
        // New shapes among the vanilla trees, never replacing them
        tree(context, configured.getOrThrow(NTConfiguredFeatures.FRASER_FIR_KEY), TAIGA_FIR, RarityFilter.onAverageOnceEvery(3));
        tree(context, configured.getOrThrow(NTConfiguredFeatures.FROST_SPRUCE_KEY), TAIGA_FROST, RarityFilter.onAverageOnceEvery(4));
        tree(context, configured.getOrThrow(NTConfiguredFeatures.SPIRE_SPRUCE_KEY), TAIGA_SPIRE, RarityFilter.onAverageOnceEvery(5));
        tree(context, configured.getOrThrow(NTConfiguredFeatures.WINDSWEPT_SPRUCE_KEY), TAIGA_WIND, RarityFilter.onAverageOnceEvery(6));
        tree(context, configured.getOrThrow(NTConfiguredFeatures.SNOWY_SPRUCE_KEY), SNOWY_LADEN, RarityFilter.onAverageOnceEvery(2));
        tree(context, configured.getOrThrow(NTConfiguredFeatures.WINDSWEPT_SPRUCE_KEY), SNOWY_WIND, RarityFilter.onAverageOnceEvery(8));
        tree(context, configured.getOrThrow(NTConfiguredFeatures.SPIRE_SPRUCE_KEY), PINE_SPIRE, RarityFilter.onAverageOnceEvery(4));
        tree(context, configured.getOrThrow(NTConfiguredFeatures.SPIRE_SPRUCE_KEY), SPRUCE_SPIRE, RarityFilter.onAverageOnceEvery(4));
        tree(context, configured.getOrThrow(NTConfiguredFeatures.FROST_SPRUCE_KEY), SNOWY_FROST, RarityFilter.onAverageOnceEvery(2));
        // black spruce: variety in the plain and the snowy taiga only (not the old-growth taigas)
        tree(context, configured.getOrThrow(NTConfiguredFeatures.BLACK_SPRUCE_KEY), TAIGA_BLACK, RarityFilter.onAverageOnceEvery(3));
        tree(context, configured.getOrThrow(NTConfiguredFeatures.BLACK_SPRUCE_KEY), SNOWY_BLACK, RarityFilter.onAverageOnceEvery(3));

        NTPlacedFeatures.gate("plants");
        plant(context, configured.getOrThrow(NTConfiguredFeatures.BLUEBERRY_PATCH), BERRIES, RarityFilter.onAverageOnceEvery(2));
        plant(context, configured.getOrThrow(NTConfiguredFeatures.BUNCHBERRY_PATCH), BUNCHBERRY, RarityFilter.onAverageOnceEvery(2));
        plant(context, configured.getOrThrow(NTConfiguredFeatures.CHANTERELLE_PATCH), CHANTERELLES, RarityFilter.onAverageOnceEvery(4));
        plant(context, configured.getOrThrow(NTConfiguredFeatures.HUCKLEBERRY_PATCH), HUCKLEBERRY, RarityFilter.onAverageOnceEvery(3));
        plant(context, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN), FERNS, CountPlacement.of(3));
        plant(context, configured.getOrThrow(VegetationFeatures.PATCH_GRASS), GRASS, CountPlacement.of(2));
        plant(context, configured.getOrThrow(VegetationFeatures.PATCH_BERRY_BUSH), BERRY_BUSHES, RarityFilter.onAverageOnceEvery(3));
        plant(context, configured.getOrThrow(NTConfiguredFeatures.BLACKWOOD_MUSHROOMS_KEY), MUSHROOMS, RarityFilter.onAverageOnceEvery(3));
        plant(context, configured.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS), CLEARING_GRASS, RarityFilter.onAverageOnceEvery(3));
        plant(context, configured.getOrThrow(VegetationFeatures.FLOWER_DEFAULT), CLEARING_FLOWERS, RarityFilter.onAverageOnceEvery(4));
        plant(context, configured.getOrThrow(NTConfiguredFeatures.BLUEBERRY_PATCH), BERRY_GLADE, RarityFilter.onAverageOnceEvery(14));
        plant(context, configured.getOrThrow(NTConfiguredFeatures.FOREST_MUSHROOM_RING), MUSHROOM_RING, RarityFilter.onAverageOnceEvery(22));
        NTPlacedFeatures.gate("terrain");
        ground(context, configured.getOrThrow(NTConfiguredFeatures.MOSSY_ERRATIC), ERRATIC, RarityFilter.onAverageOnceEvery(24));
        ground(context, configured.getOrThrow(NTConfiguredFeatures.HOLLOW_STUMP_KEY), GIANT_STUMP, RarityFilter.onAverageOnceEvery(16));
        ground(context, configured.getOrThrow(NTConfiguredFeatures.MUSKEG_SNOW_PATCH), SNOW_PATCHES, CountPlacement.of(3));
        ground(context, configured.getOrThrow(NTConfiguredFeatures.FALLEN_SPRUCE_KEY), LOGS_MORE, RarityFilter.onAverageOnceEvery(3));
        ground(context, configured.getOrThrow(NTConfiguredFeatures.FALLEN_SPRUCE_KEY), LOGS, RarityFilter.onAverageOnceEvery(2));
        ground(context, configured.getOrThrow(NTConfiguredFeatures.HOLLOW_STUMP_KEY), STUMPS, RarityFilter.onAverageOnceEvery(4));
        ground(context, configured.getOrThrow(NTConfiguredFeatures.TAIGA_SNAG_KEY), SNAGS, RarityFilter.onAverageOnceEvery(5));
        ground(context, configured.getOrThrow(NTConfiguredFeatures.MOSSY_COBBLESTONE_BOULDER), BOULDERS, RarityFilter.onAverageOnceEvery(6));
        ground(context, configured.getOrThrow(NTConfiguredFeatures.SHORE_MOSS_KEY), MOSS, CountPlacement.of(5));
        NTPlacedFeatures.gate(null);
    }

    private static void tree(BootstrapContext<PlacedFeature> context, Holder<ConfiguredFeature<?, ?>> feature,
                             ResourceKey<PlacedFeature> key, PlacementModifier howMany) {
        NTPlacedFeatures.register(context, key, feature, trees(howMany));
    }

    private static void plant(BootstrapContext<PlacedFeature> context, Holder<ConfiguredFeature<?, ?>> feature,
                              ResourceKey<PlacedFeature> key, PlacementModifier howOften) {
        NTPlacedFeatures.register(context, key, feature, NTPlacedFeatures.onSurface(howOften));
    }

    private static void ground(BootstrapContext<PlacedFeature> context, Holder<ConfiguredFeature<?, ?>> feature,
                               ResourceKey<PlacedFeature> key, PlacementModifier howOften) {
        NTPlacedFeatures.register(context, key, feature, NTPlacedFeatures.onGround(howOften));
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        HolderSet<Biome> all = HolderSet.direct(biomes.getOrThrow(Biomes.TAIGA), biomes.getOrThrow(Biomes.SNOWY_TAIGA),
                biomes.getOrThrow(Biomes.OLD_GROWTH_PINE_TAIGA), biomes.getOrThrow(Biomes.OLD_GROWTH_SPRUCE_TAIGA));
        add(context, biomes, features, ADD_TAIGA, Biomes.TAIGA, TAIGA_FIR, TAIGA_FROST, TAIGA_SPIRE, TAIGA_WIND, TAIGA_BLACK);
        add(context, biomes, features, ADD_SNOWY, Biomes.SNOWY_TAIGA, SNOWY_FROST, SNOWY_LADEN, SNOWY_WIND, SNOWY_BLACK);
        add(context, biomes, features, ADD_PINE, Biomes.OLD_GROWTH_PINE_TAIGA, PINE_SPIRE);
        add(context, biomes, features, ADD_SPRUCE, Biomes.OLD_GROWTH_SPRUCE_TAIGA, SPRUCE_SPIRE);

        context.register(ADD_CLEARINGS, new BiomeModifiers.AddFeaturesBiomeModifier(HolderSet.direct(biomes.getOrThrow(Biomes.TAIGA)),
                HolderSet.direct(features.getOrThrow(CLEARING_GRASS), features.getOrThrow(CLEARING_FLOWERS)),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(ADD_EXTRAS, new BiomeModifiers.AddFeaturesBiomeModifier(all,
                HolderSet.direct(features.getOrThrow(BERRY_GLADE), features.getOrThrow(MUSHROOM_RING),
                        features.getOrThrow(ERRATIC), features.getOrThrow(GIANT_STUMP)),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(ADD_SNOW_LITTER, new BiomeModifiers.AddFeaturesBiomeModifier(HolderSet.direct(biomes.getOrThrow(Biomes.SNOWY_TAIGA)),
                HolderSet.direct(features.getOrThrow(SNOW_PATCHES)), GenerationStep.Decoration.VEGETAL_DECORATION));

        // the understory: the same features, in the same order, in every taiga
        context.register(ADD_UNDERSTORY, new BiomeModifiers.AddFeaturesBiomeModifier(all,
                HolderSet.direct(features.getOrThrow(BERRIES), features.getOrThrow(BUNCHBERRY), features.getOrThrow(LOGS),
                        features.getOrThrow(STUMPS), features.getOrThrow(SNAGS), features.getOrThrow(BOULDERS),
                        features.getOrThrow(FERNS), features.getOrThrow(GRASS), features.getOrThrow(BERRY_BUSHES),
                        features.getOrThrow(MUSHROOMS), features.getOrThrow(LOGS_MORE)),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(ADD_MILD_UNDERSTORY, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.TAIGA), biomes.getOrThrow(Biomes.OLD_GROWTH_PINE_TAIGA),
                        biomes.getOrThrow(Biomes.OLD_GROWTH_SPRUCE_TAIGA)),
                HolderSet.direct(features.getOrThrow(CHANTERELLES), features.getOrThrow(HUCKLEBERRY), features.getOrThrow(MOSS)),
                GenerationStep.Decoration.VEGETAL_DECORATION));
    }

    @SafeVarargs
    private static void add(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features,
                            ResourceKey<BiomeModifier> modifier, ResourceKey<Biome> biome, ResourceKey<PlacedFeature>... trees) {
        List<Holder<PlacedFeature>> list = new ArrayList<>();
        for (ResourceKey<PlacedFeature> tree : trees) {
            list.add(features.getOrThrow(tree));
        }
        context.register(modifier, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(biome)), HolderSet.direct(list), GenerationStep.Decoration.VEGETAL_DECORATION));
    }
}
