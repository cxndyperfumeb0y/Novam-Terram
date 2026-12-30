package net.candyperfumeboy.novamterram.worldgen.biome.features.monsoon;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.DeltaFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onGround;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onSurface;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.mix;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.s;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.shrub;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/** Monsoon Forest, the base layer: umbrella rosewood, scrub, mud wallows, pools, orchids, bamboo and the forest floor. The tall, leaning and young rosewoods are MonsoonCanopyFeatures. */
public final class MonsoonForestFeatures {
    private MonsoonForestFeatures() {}

    public static final ResourceKey<ConfiguredFeature<?, ?>> MONSOON_FLOWERS_KEY = NTConfiguredFeatures.registerKey("monsoon_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MONSOON_GROUND_KEY = NTConfiguredFeatures.registerKey("monsoon_ground");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MONSOON_POOL_KEY = NTConfiguredFeatures.registerKey("monsoon_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MONSOON_SCRUB_KEY = NTConfiguredFeatures.registerKey("monsoon_scrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MONSOON_LOG_KEY = NTConfiguredFeatures.registerKey("monsoon_fallen_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MONSOON_MUD_KEY = NTConfiguredFeatures.registerKey("monsoon_mud");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MONSOON_ORCHID_KEY = NTConfiguredFeatures.registerKey("monsoon_orchids");
    public static final ResourceKey<PlacedFeature> MONSOON_ROSEWOOD_PLACED = NTPlacedFeatures.registerKey("monsoon_rosewood_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_LOG_PLACED = NTPlacedFeatures.registerKey("monsoon_log_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_MUD_PLACED = NTPlacedFeatures.registerKey("monsoon_mud_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_LILY_PLACED = NTPlacedFeatures.registerKey("monsoon_lily_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_ORCHID_PLACED = NTPlacedFeatures.registerKey("monsoon_orchid_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_SHRUB_PLACED = NTPlacedFeatures.registerKey("monsoon_shrub_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_BAMBOO_PLACED = NTPlacedFeatures.registerKey("monsoon_bamboo_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_GROUND_PLACED = NTPlacedFeatures.registerKey("monsoon_ground_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_FERN_PLACED = NTPlacedFeatures.registerKey("monsoon_fern_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_FLOWERS_PLACED = NTPlacedFeatures.registerKey("monsoon_flowers_placed");
    public static final ResourceKey<PlacedFeature> MONSOON_POOL_PLACED = NTPlacedFeatures.registerKey("monsoon_pool_placed");

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        NTConfiguredFeatures.register(context, MONSOON_FLOWERS_KEY, Feature.RANDOM_PATCH,
                patch(24, 6, 2, mix()
                        .add(s(Blocks.ORANGE_TULIP), 4)
                        .add(s(Blocks.RED_TULIP), 3)
                        .add(s(Blocks.AZURE_BLUET), 3)
                        .add(s(NTBlocks.PROTEA.get()), 3)
                        .add(s(NTBlocks.TORCH_LILY.get()), 3)));
        NTConfiguredFeatures.register(context, MONSOON_GROUND_KEY, Feature.RANDOM_PATCH,
                patch(56, 7, 3, mix()
                        .add(s(Blocks.SHORT_GRASS), 40)
                        .add(s(Blocks.FERN), 22)
                        .add(s(Blocks.TALL_GRASS), 10)
                        .add(s(Blocks.LARGE_FERN), 6)));
        NTConfiguredFeatures.register(context, MONSOON_SCRUB_KEY, Feature.TREE,
                shrub(NTBlocks.ROSEWOOD.log.get(), NTBlocks.ROSEWOOD.leaves.get()));
        NTConfiguredFeatures.register(context, MONSOON_LOG_KEY, NTFeatures.DRY_FALLEN_LOG.get(),
                new BlockStateConfiguration(s(NTBlocks.ROSEWOOD.log.get())));
        NTConfiguredFeatures.register(context, MONSOON_MUD_KEY, Feature.DISK,
                new net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration(
                        new net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.MUD.defaultBlockState()), List.of()),
                        net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate.matchesBlocks(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.COARSE_DIRT),
                        UniformInt.of(2, 4), 1));
        NTConfiguredFeatures.register(context, MONSOON_ORCHID_KEY, Feature.RANDOM_PATCH,
                patch(22, 5, 2, mix()
                        .add(s(Blocks.BLUE_ORCHID), 5)
                        .add(s(NTBlocks.TORCH_LILY.get()), 3)
                        .add(s(NTBlocks.PROTEA.get()), 3)
                        .add(s(NTBlocks.BROMELIAD.get()), 4)));
        NTConfiguredFeatures.register(context, MONSOON_POOL_KEY, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(s(Blocks.WATER), s(Blocks.MUD), UniformInt.of(4, 7), UniformInt.of(1, 2)));
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        gate("trees", context, MONSOON_ROSEWOOD_PLACED, configured.getOrThrow(NTConfiguredFeatures.ROSEWOOD_TREE_KEY),
                spaced(CountPlacement.of(1)));   // the umbrella form; MonsoonCanopyFeatures adds the tall, leaning and young forms
        gate("trees", context, MONSOON_SHRUB_PLACED, configured.getOrThrow(MONSOON_SCRUB_KEY),
                spaced(CountPlacement.of(UniformInt.of(2, 4))));
        gate("terrain", context, MONSOON_LOG_PLACED, configured.getOrThrow(MONSOON_LOG_KEY),
                onGround(RarityFilter.onAverageOnceEvery(8)));
        gate("terrain", context, MONSOON_MUD_PLACED, configured.getOrThrow(MONSOON_MUD_KEY),
                onGround(RarityFilter.onAverageOnceEvery(6)));
        gate("plants", context, MONSOON_LILY_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_WATERLILY),
                onSurface(CountPlacement.of(3)));
        gate("plants", context, MONSOON_ORCHID_PLACED, configured.getOrThrow(MONSOON_ORCHID_KEY),
                onGround(RarityFilter.onAverageOnceEvery(3)));
        gate("plants", context, MONSOON_BAMBOO_PLACED, configured.getOrThrow(VegetationFeatures.BAMBOO_NO_PODZOL),
                onSurface(NoiseBasedCountPlacement.of(6, 120.0D, 0.0D)));
        gate("plants", context, MONSOON_GROUND_PLACED, configured.getOrThrow(MONSOON_GROUND_KEY),
                onSurface(CountPlacement.of(5)));
        gate("plants", context, MONSOON_FERN_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                onSurface(RarityFilter.onAverageOnceEvery(3)));
        gate("plants", context, MONSOON_FLOWERS_PLACED, configured.getOrThrow(MONSOON_FLOWERS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        gate("terrain", context, MONSOON_POOL_PLACED, configured.getOrThrow(MONSOON_POOL_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(8)));
    }
}
