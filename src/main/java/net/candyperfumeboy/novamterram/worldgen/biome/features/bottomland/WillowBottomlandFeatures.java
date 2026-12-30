package net.candyperfumeboy.novamterram.worldgen.biome.features.bottomland;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.TreeFeatures;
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

/** Willow Bottomland (temperate river banks), and the cattail reed patch it shares with the Alder Carr. */
public final class WillowBottomlandFeatures {
    private WillowBottomlandFeatures() {}

    public static final ResourceKey<ConfiguredFeature<?, ?>> FLATS_REEDS_KEY = NTConfiguredFeatures.registerKey("flats_reeds");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BOTTOM_GROUND_KEY = NTConfiguredFeatures.registerKey("bottomland_ground");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BOTTOM_FLOWERS_KEY = NTConfiguredFeatures.registerKey("bottomland_flowers");
    public static final ResourceKey<PlacedFeature> BOTTOM_OAK_PLACED = NTPlacedFeatures.registerKey("bottomland_oak_placed");
    public static final ResourceKey<PlacedFeature> BOTTOM_BIRCH_PLACED = NTPlacedFeatures.registerKey("bottomland_birch_placed");
    public static final ResourceKey<PlacedFeature> BOTTOM_WILLOW_PLACED = NTPlacedFeatures.registerKey("bottomland_willow_placed");
    public static final ResourceKey<PlacedFeature> BOTTOM_REEDS_PLACED = NTPlacedFeatures.registerKey("bottomland_reeds_placed");
    public static final ResourceKey<PlacedFeature> BOTTOM_GROUND_PLACED = NTPlacedFeatures.registerKey("bottomland_ground_placed");
    public static final ResourceKey<PlacedFeature> BOTTOM_FLOWERS_PLACED = NTPlacedFeatures.registerKey("bottomland_flowers_placed");
    public static final ResourceKey<PlacedFeature> BOTTOM_WILLOW_TREE_PLACED = NTPlacedFeatures.registerKey("bottom_willow_tree_placed");

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        NTConfiguredFeatures.register(context, FLATS_REEDS_KEY, Feature.RANDOM_PATCH,
                patch(30, 5, 2, mix().add(s(NTBlocks.CATTAIL.get()), 1)));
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
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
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
    }
}
