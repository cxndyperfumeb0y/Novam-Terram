package net.candyperfumeboy.novamterram.worldgen.biome.features.prairie;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.DeltaFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onSurface;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.broadOak;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.mix;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.s;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/** Prairie Scrub: a lone broad oak, tallgrass and potholes. */
public final class PrairieScrubFeatures {
    private PrairieScrubFeatures() {}

    public static final ResourceKey<ConfiguredFeature<?, ?>> PRAIRIE_BUR_OAK_KEY = NTConfiguredFeatures.registerKey("prairie_bur_oak");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PRAIRIE_TALL_KEY = NTConfiguredFeatures.registerKey("prairie_tall");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PRAIRIE_POTHOLE_KEY = NTConfiguredFeatures.registerKey("prairie_pothole");
    public static final ResourceKey<PlacedFeature> PRAIRIE_OAK_PLACED = NTPlacedFeatures.registerKey("prairie_bur_oak_placed");
    public static final ResourceKey<PlacedFeature> PRAIRIE_TALL_PLACED = NTPlacedFeatures.registerKey("prairie_tall_placed");
    public static final ResourceKey<PlacedFeature> PRAIRIE_POTHOLE_PLACED = NTPlacedFeatures.registerKey("prairie_pothole_placed");

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        NTConfiguredFeatures.register(context, PRAIRIE_BUR_OAK_KEY, Feature.TREE, broadOak());
        NTConfiguredFeatures.register(context, PRAIRIE_TALL_KEY, Feature.RANDOM_PATCH,
                patch(44, 6, 2, mix()
                        .add(s(NTBlocks.BLUESTEM.get()), 8)
                        .add(s(Blocks.TALL_GRASS), 4)));
        NTConfiguredFeatures.register(context, PRAIRIE_POTHOLE_KEY, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(s(Blocks.WATER), s(Blocks.CLAY), UniformInt.of(3, 6), UniformInt.of(1, 2)));
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        gate("trees", context, PRAIRIE_OAK_PLACED, configured.getOrThrow(PRAIRIE_BUR_OAK_KEY),
                spaced(RarityFilter.onAverageOnceEvery(22)));
        gate("plants", context, PRAIRIE_TALL_PLACED, configured.getOrThrow(PRAIRIE_TALL_KEY),
                onSurface(CountPlacement.of(2)));
        gate("terrain", context, PRAIRIE_POTHOLE_PLACED, configured.getOrThrow(PRAIRIE_POTHOLE_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(7)));
    }
}
