package net.candyperfumeboy.novamterram.worldgen.biome.features.forest;

import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onGround;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.addFeatures;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.biomeSet;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.featureSet;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;

/**
 * The ground details all four vanilla woodland biomes share: hollow logs, stumps, ponds, mushroom rings, winding streams,
 * flower arches and bee-keeper's meadows. (The shapes themselves are the HollowLog, Stump, MushroomRing, ForestStream,
 * FlowerArch and Apiary classes beside this one.) The Flower Forest gets arches and apiaries often, the rest rarely,
 * and the Flower Forest has its own flower rings so it gets no mushroom rings.
 */
public final class WoodlandFeatures {
    private WoodlandFeatures() {}

    public static final ResourceKey<PlacedFeature> HOLLOW_LOG = NTPlacedFeatures.registerKey("forest_hollow_log_placed");
    public static final ResourceKey<PlacedFeature> STUMP = NTPlacedFeatures.registerKey("forest_stump_placed");
    public static final ResourceKey<PlacedFeature> POND = NTPlacedFeatures.registerKey("forest_pond_placed");
    public static final ResourceKey<PlacedFeature> RING = NTPlacedFeatures.registerKey("forest_ring_placed");
    public static final ResourceKey<PlacedFeature> STREAM = NTPlacedFeatures.registerKey("forest_stream_placed");
    public static final ResourceKey<PlacedFeature> ARCH = NTPlacedFeatures.registerKey("forest_arch_placed");
    public static final ResourceKey<PlacedFeature> ARCH_RARE = NTPlacedFeatures.registerKey("forest_arch_rare_placed");
    public static final ResourceKey<PlacedFeature> APIARY = NTPlacedFeatures.registerKey("forest_apiary_placed");
    public static final ResourceKey<PlacedFeature> APIARY_RARE = NTPlacedFeatures.registerKey("forest_apiary_rare_placed");

    private static final ResourceKey<BiomeModifier> ADD_DETAILS = NTBiomeModifiers.registerKey("add_woodland_details");
    private static final ResourceKey<BiomeModifier> ADD_RINGS = NTBiomeModifiers.registerKey("add_woodland_rings");
    private static final ResourceKey<BiomeModifier> ADD_STREAMS = NTBiomeModifiers.registerKey("add_woodland_streams");
    private static final ResourceKey<BiomeModifier> ADD_ARCHES = NTBiomeModifiers.registerKey("add_flower_arches");
    private static final ResourceKey<BiomeModifier> ADD_RARE_ARCHES = NTBiomeModifiers.registerKey("add_woodland_arches");
    private static final ResourceKey<BiomeModifier> ADD_APIARIES = NTBiomeModifiers.registerKey("add_flower_apiaries");
    private static final ResourceKey<BiomeModifier> ADD_RARE_APIARIES = NTBiomeModifiers.registerKey("add_rare_apiaries");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        gate("terrain", context, HOLLOW_LOG, configured.getOrThrow(NTConfiguredFeatures.FOREST_HOLLOW_LOG),
                onGround(RarityFilter.onAverageOnceEvery(24)));
        gate("terrain", context, STUMP, configured.getOrThrow(NTConfiguredFeatures.FOREST_STUMP),
                onGround(RarityFilter.onAverageOnceEvery(7)));
        gate("terrain", context, POND, configured.getOrThrow(NTConfiguredFeatures.BLUEBELL_POND),
                onGround(RarityFilter.onAverageOnceEvery(14)));
        gate("terrain", context, RING, configured.getOrThrow(NTConfiguredFeatures.FOREST_MUSHROOM_RING),
                onGround(RarityFilter.onAverageOnceEvery(20)));
        gate("terrain", context, STREAM, configured.getOrThrow(NTConfiguredFeatures.FOREST_STREAM),
                onGround(RarityFilter.onAverageOnceEvery(16)));
        gate("terrain", context, ARCH, configured.getOrThrow(NTConfiguredFeatures.FOREST_ARCH),
                onGround(RarityFilter.onAverageOnceEvery(34)));
        gate("terrain", context, ARCH_RARE, configured.getOrThrow(NTConfiguredFeatures.FOREST_ARCH),
                onGround(RarityFilter.onAverageOnceEvery(120)));
        gate("terrain", context, APIARY, configured.getOrThrow(NTConfiguredFeatures.FOREST_APIARY),
                onGround(RarityFilter.onAverageOnceEvery(10)));
        gate("terrain", context, APIARY_RARE, configured.getOrThrow(NTConfiguredFeatures.FOREST_APIARY),
                onGround(RarityFilter.onAverageOnceEvery(45)));
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        HolderSet<Biome> all = biomeSet(biomes, Biomes.FOREST, Biomes.FLOWER_FOREST, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST);
        HolderSet<Biome> flower = biomeSet(biomes, Biomes.FLOWER_FOREST);
        HolderSet<Biome> others = biomeSet(biomes, Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST);
        GenerationStep.Decoration plants = GenerationStep.Decoration.VEGETAL_DECORATION;

        addFeatures(context, ADD_DETAILS, all, plants, featureSet(features, HOLLOW_LOG, STUMP, POND));
        addFeatures(context, ADD_STREAMS, all, plants, featureSet(features, STREAM));
        addFeatures(context, ADD_RINGS, others, plants, featureSet(features, RING));
        addFeatures(context, ADD_ARCHES, flower, plants, featureSet(features, ARCH));
        addFeatures(context, ADD_RARE_ARCHES, others, plants, featureSet(features, ARCH_RARE));
        addFeatures(context, ADD_APIARIES, flower, plants, featureSet(features, APIARY));
        addFeatures(context, ADD_RARE_APIARIES, others, plants, featureSet(features, APIARY_RARE));
    }
}
