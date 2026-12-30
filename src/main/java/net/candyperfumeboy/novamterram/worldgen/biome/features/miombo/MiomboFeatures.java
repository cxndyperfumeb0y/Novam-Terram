package net.candyperfumeboy.novamterram.worldgen.biome.features.miombo;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.SpireConfiguration;
import net.candyperfumeboy.novamterram.worldgen.tree.HandTreeConfiguration;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.DeltaFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.NoiseThresholdCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onSurface;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.mix;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.rocky;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.s;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.shrub;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.weighted;

/** Miombo Woodland: its own-wood trees, thickets, dambos (damp grassy hollows with pools) and granite inselbergs. */
public final class MiomboFeatures {
    private MiomboFeatures() {}

    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_YOUNG_KEY = NTConfiguredFeatures.registerKey("miombo_young");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_ACACIA_KEY = NTConfiguredFeatures.registerKey("miombo_acacia");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_THICKET_KEY = NTConfiguredFeatures.registerKey("miombo_thicket");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_LOG_KEY = NTConfiguredFeatures.registerKey("miombo_fallen_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_DAMBO_KEY = NTConfiguredFeatures.registerKey("miombo_dambo");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_DAMBO_POOL_KEY = NTConfiguredFeatures.registerKey("miombo_dambo_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIOMBO_INSELBERG_KEY = NTConfiguredFeatures.registerKey("miombo_inselberg");
    public static final ResourceKey<PlacedFeature> MIOMBO_YOUNG_PLACED = NTPlacedFeatures.registerKey("miombo_young_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_ACACIA_PLACED = NTPlacedFeatures.registerKey("miombo_acacia_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_DAMBO_PLACED = NTPlacedFeatures.registerKey("miombo_dambo_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_DAMBO_POOL_PLACED = NTPlacedFeatures.registerKey("miombo_dambo_pool_placed");
    public static final ResourceKey<PlacedFeature> MIOMBO_INSELBERG_PLACED = NTPlacedFeatures.registerKey("miombo_inselberg_placed");

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        NTConfiguredFeatures.register(context, MIOMBO_YOUNG_KEY, NTFeatures.SAVANNA_SCRUB.get(),
                HandTreeConfiguration.of(NTBlocks.MIOMBO.log.get(), NTBlocks.MIOMBO.leaves.get(), 3, 2.6F, 0F));
        // Miombo stands (own leaves only; coloured autumn leaves belong to the Autumnal Taiga), with acacias among them
        NTConfiguredFeatures.register(context, MIOMBO_ACACIA_KEY, NTFeatures.SAVANNA_UMBRELLA.get(),
                HandTreeConfiguration.of(Blocks.ACACIA_LOG, Blocks.ACACIA_LEAVES, 8, 4.0F, 0F));
        NTConfiguredFeatures.register(context, MIOMBO_THICKET_KEY, Feature.TREE,
                shrub(NTBlocks.MIOMBO.log.get(), NTBlocks.MIOMBO.leaves.get()));
        NTConfiguredFeatures.register(context, MIOMBO_LOG_KEY, NTFeatures.DRY_FALLEN_LOG.get(),
                new BlockStateConfiguration(s(NTBlocks.MIOMBO.log.get())));
        NTConfiguredFeatures.register(context, MIOMBO_DAMBO_KEY, Feature.RANDOM_PATCH,
                patch(60, 7, 3, mix()
                        .add(s(Blocks.SHORT_GRASS), 40)
                        .add(s(Blocks.FERN), 14)
                        .add(s(NTBlocks.CATTAIL.get()), 8)
                        .add(s(Blocks.BLUE_ORCHID), 3)));
        NTConfiguredFeatures.register(context, MIOMBO_DAMBO_POOL_KEY, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(s(Blocks.WATER), s(Blocks.CLAY), UniformInt.of(3, 6), UniformInt.of(1, 2)));
        NTConfiguredFeatures.register(context, MIOMBO_INSELBERG_KEY, NTFeatures.SPIRE.get(), SpireConfiguration.builder(
                        weighted(Blocks.GRANITE, 70, Blocks.POLISHED_GRANITE, 10, Blocks.STONE, 12, Blocks.COARSE_DIRT, 8))
                .height(5, 12).radius(0.34F).taper(0.3F).lean(1).foundation(3).satellites(4).build());
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        gate("trees", context, MIOMBO_ACACIA_PLACED, configured.getOrThrow(MIOMBO_ACACIA_KEY),
                spaced(RarityFilter.onAverageOnceEvery(7)));
        gate("trees", context, MIOMBO_YOUNG_PLACED, configured.getOrThrow(MIOMBO_YOUNG_KEY),
                spaced(RarityFilter.onAverageOnceEvery(2)));
        gate("plants", context, MIOMBO_DAMBO_PLACED, configured.getOrThrow(MIOMBO_DAMBO_KEY),
                onSurface(NoiseThresholdCountPlacement.of(-0.3D, 5, 0)));
        gate("terrain", context, MIOMBO_DAMBO_POOL_PLACED, configured.getOrThrow(MIOMBO_DAMBO_POOL_KEY),
                onSurface(NoiseThresholdCountPlacement.of(-0.3D, 1, 0)));
        gate("terrain", context, MIOMBO_INSELBERG_PLACED, configured.getOrThrow(MIOMBO_INSELBERG_KEY), rocky(12));
    }
}
