package net.candyperfumeboy.novamterram.worldgen.biome.features.carr;

import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.bottomland.WillowBottomlandFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onGround;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onSurface;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.mix;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.s;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/** Alder Carr (cold river banks): a wet, mossy alder woodland with standing pools, sedge hummocks and fungi. */
public final class AlderCarrFeatures {
    private AlderCarrFeatures() {}

    public static final ResourceKey<ConfiguredFeature<?, ?>> CARR_GROUND_KEY = NTConfiguredFeatures.registerKey("carr_ground");
    public static final ResourceKey<PlacedFeature> CARR_ALDER_PLACED = NTPlacedFeatures.registerKey("carr_alder_placed");
    public static final ResourceKey<PlacedFeature> CARR_SPRUCE_PLACED = NTPlacedFeatures.registerKey("carr_spruce_placed");
    public static final ResourceKey<PlacedFeature> CARR_BIRCH_PLACED = NTPlacedFeatures.registerKey("carr_birch_placed");
    public static final ResourceKey<PlacedFeature> CARR_REEDS_PLACED = NTPlacedFeatures.registerKey("carr_reeds_placed");
    public static final ResourceKey<PlacedFeature> CARR_GROUND_PLACED = NTPlacedFeatures.registerKey("carr_ground_placed");
    public static final ResourceKey<PlacedFeature> CARR_BERRY_PLACED = NTPlacedFeatures.registerKey("carr_berry_placed");
    public static final ResourceKey<PlacedFeature> CARR_CLUMP_PLACED = NTPlacedFeatures.registerKey("carr_clump_placed");
    public static final ResourceKey<PlacedFeature> CARR_SALLOW_PLACED = NTPlacedFeatures.registerKey("carr_sallow_placed");
    public static final ResourceKey<PlacedFeature> CARR_POOL_PLACED = NTPlacedFeatures.registerKey("carr_pool_placed");
    public static final ResourceKey<PlacedFeature> CARR_HUMMOCK_PLACED = NTPlacedFeatures.registerKey("carr_hummock_placed");
    public static final ResourceKey<PlacedFeature> CARR_MOSS_PLACED = NTPlacedFeatures.registerKey("carr_moss_placed");
    public static final ResourceKey<PlacedFeature> CARR_LOG_PLACED = NTPlacedFeatures.registerKey("carr_log_placed");
    public static final ResourceKey<PlacedFeature> CARR_FUNGUS_PLACED = NTPlacedFeatures.registerKey("carr_fungus_placed");
    public static final ResourceKey<PlacedFeature> CARR_FLOWERS_PLACED = NTPlacedFeatures.registerKey("carr_flowers_placed");
    public static final ResourceKey<PlacedFeature> CARR_TALL_PLACED = NTPlacedFeatures.registerKey("carr_tall_placed");

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        NTConfiguredFeatures.register(context, CARR_GROUND_KEY, Feature.RANDOM_PATCH,
                patch(40, 6, 3, mix()
                        .add(s(Blocks.SHORT_GRASS), 22)
                        .add(s(Blocks.FERN), 18)
                        .add(s(Blocks.LARGE_FERN), 6)));
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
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
        gate("landforms", context, CARR_POOL_PLACED, configured.getOrThrow(NTConfiguredFeatures.FEN_POOL),
                onSurface(RarityFilter.onAverageOnceEvery(3)));
        gate("landforms", context, CARR_HUMMOCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.BOG_HUMMOCK_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        gate("landforms", context, CARR_MOSS_PLACED, configured.getOrThrow(NTConfiguredFeatures.FEN_MOSS),
                onGround(CountPlacement.of(3)));
        gate("landforms", context, CARR_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.FOREST_HOLLOW_LOG),
                onGround(RarityFilter.onAverageOnceEvery(4)));
        gate("plants", context, CARR_REEDS_PLACED, configured.getOrThrow(WillowBottomlandFeatures.FLATS_REEDS_KEY),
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
    }
}
