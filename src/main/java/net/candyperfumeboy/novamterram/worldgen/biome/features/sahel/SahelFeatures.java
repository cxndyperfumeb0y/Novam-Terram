package net.candyperfumeboy.novamterram.worldgen.biome.features.sahel;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onGround;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.mix;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.s;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.shrub;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/** The Sahel: a dense low acacia shrub and dry-country flowers. */
public final class SahelFeatures {
    private SahelFeatures() {}

    public static final ResourceKey<ConfiguredFeature<?, ?>> SAHEL_SHRUB_KEY = NTConfiguredFeatures.registerKey("sahel_shrub");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAHEL_FLOWERS_KEY = NTConfiguredFeatures.registerKey("sahel_flowers");
    public static final ResourceKey<PlacedFeature> SAHEL_SHRUB_PLACED = NTPlacedFeatures.registerKey("sahel_shrub_placed");
    public static final ResourceKey<PlacedFeature> SAHEL_FLOWERS_PLACED = NTPlacedFeatures.registerKey("sahel_flowers_placed");

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        NTConfiguredFeatures.register(context, SAHEL_SHRUB_KEY, Feature.TREE, shrub(Blocks.ACACIA_LOG, Blocks.ACACIA_LEAVES));
        NTConfiguredFeatures.register(context, SAHEL_FLOWERS_KEY, Feature.RANDOM_PATCH,
                patch(26, 6, 2, mix()
                        .add(s(NTBlocks.DESERT_MARIGOLD.get()), 6)
                        .add(s(NTBlocks.RED_ALOE.get()), 3)
                        .add(s(NTBlocks.SAGEBRUSH.get()), 3)
                        .add(s(Blocks.DANDELION), 2)));
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        gate("trees", context, SAHEL_SHRUB_PLACED, configured.getOrThrow(SAHEL_SHRUB_KEY),
                spaced(CountPlacement.of(UniformInt.of(3, 5))));
        gate("plants", context, SAHEL_FLOWERS_PLACED, configured.getOrThrow(SAHEL_FLOWERS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));
    }
}
