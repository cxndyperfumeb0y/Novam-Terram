package net.candyperfumeboy.novamterram.worldgen.biome.features.aegean;

import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement;
import net.minecraft.world.level.levelgen.placement.NoiseThresholdCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.inline;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/**
 * The Aegean Coast (update 159 overhaul): open, bright marble country by the sea. Loose olive groves in the hollows with the odd
 * dark cypress between them, low scrub of the same olive leaves, lavender and wildflowers on the dry grass, white outcrops, and
 * the broken colonnades of an older people. (No sunflowers and no sugar cane, which never belonged on a Greek hillside.) The biome
 * itself, its terrain and its look are NTBiomeFactory's and the island noise's; NTBiomeFactory lists these keys.
 */
public final class AegeanFeatures {
    private AegeanFeatures() {}

    private static ResourceKey<PlacedFeature> pkey(String name) { return NTPlacedFeatures.registerKey(name); }

    public static final ResourceKey<PlacedFeature> OLIVE_GROVES = pkey("aegean_olive_groves");
    public static final ResourceKey<PlacedFeature> CYPRESSES = pkey("aegean_cypresses");
    public static final ResourceKey<PlacedFeature> SCRUB = pkey("aegean_olive_scrub");
    public static final ResourceKey<PlacedFeature> LAVENDER = pkey("aegean_lavender");
    public static final ResourceKey<PlacedFeature> LAVENDER_PETALS = pkey("aegean_lavender_petals");
    public static final ResourceKey<PlacedFeature> GRASS = pkey("aegean_dry_grass");
    public static final ResourceKey<PlacedFeature> WILDFLOWERS = pkey("aegean_wildflowers");
    public static final ResourceKey<PlacedFeature> OUTCROPS = pkey("calcite_boulder_aegean");
    public static final ResourceKey<PlacedFeature> RUINS = pkey("aegean_ruins");
    public static final ResourceKey<PlacedFeature> SUNKEN_RUINS = pkey("aegean_sunken_ruins");
    public static final ResourceKey<PlacedFeature> REEF = pkey("aegean_reef");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("trees");
        // loose groves: the noise gathers them into stands with open ground between
        NTPlacedFeatures.register(context, OLIVE_GROVES, c.getOrThrow(NTConfiguredFeatures.OLIVE_TREE_KEY),
                spaced(NoiseBasedCountPlacement.of(3, 80.0D, 0.0D)));
        NTPlacedFeatures.register(context, CYPRESSES, MediterraneanKit.cypress(), spaced(RarityFilter.onAverageOnceEvery(5)));
        NTPlacedFeatures.register(context, SCRUB, MediterraneanKit.oliveScrub(), NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, LAVENDER, c.getOrThrow(NTConfiguredFeatures.LAVENDER_PATCH), NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, LAVENDER_PETALS, c.getOrThrow(NTConfiguredFeatures.LAVENDER_PETALS_PATCH), NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.register(context, GRASS, c.getOrThrow(NTConfiguredFeatures.MEDITERRANEAN_GRASS),
                NTPlacedFeatures.onSurface(NoiseThresholdCountPlacement.of(-0.8D, 3, 7)));
        NTPlacedFeatures.register(context, WILDFLOWERS, MediterraneanKit.wildflowers(), NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.gate("terrain");
        NTPlacedFeatures.register(context, OUTCROPS, c.getOrThrow(NTConfiguredFeatures.CALCITE_BOULDER), NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(7)));
        NTPlacedFeatures.register(context, RUINS, MediterraneanKit.ruin(), NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(45)));
        // under the water round the coast: a sunken colonnade now and then (the sea meadows are vanilla's warm seagrass and pickles)
        NTPlacedFeatures.register(context, SUNKEN_RUINS, inline(NTFeatures.SUNKEN_RUIN.get(), NoneFeatureConfiguration.INSTANCE),
                List.of(RarityFilter.onAverageOnceEvery(14), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome()));
        // update 161: coral reefs round the coast (vanilla's warm-ocean vegetation, in its own placement)
        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, REEF, c.getOrThrow(net.minecraft.data.worldgen.features.AquaticFeatures.WARM_OCEAN_VEGETATION),
                List.of(net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement.of(12, 140.0D, 0.0D), InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome()));
        NTPlacedFeatures.gate(null);
    }
}
