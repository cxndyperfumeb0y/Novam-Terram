package net.candyperfumeboy.novamterram.worldgen.biome.features.moraine;

import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.NoiseThresholdCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onGround;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onSurface;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/** Moraine Hills (the Adirondack foothills): spruce, birch and aspen, erratics and berries. */
public final class MoraineHillsFeatures {
    private MoraineHillsFeatures() {}

    public static final ResourceKey<PlacedFeature> MORAINE_SPRUCE_PLACED = NTPlacedFeatures.registerKey("moraine_spruce_placed");
    public static final ResourceKey<PlacedFeature> MORAINE_BIRCH_PLACED = NTPlacedFeatures.registerKey("moraine_birch_placed");
    public static final ResourceKey<PlacedFeature> MORAINE_ASPEN_PLACED = NTPlacedFeatures.registerKey("moraine_aspen_placed");
    public static final ResourceKey<PlacedFeature> MORAINE_ERRATIC_PLACED = NTPlacedFeatures.registerKey("moraine_erratic_placed");
    public static final ResourceKey<PlacedFeature> MORAINE_GRASS_PLACED = NTPlacedFeatures.registerKey("moraine_grass_placed");
    public static final ResourceKey<PlacedFeature> MORAINE_BERRY_PLACED = NTPlacedFeatures.registerKey("moraine_berry_placed");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        gate("trees", context, MORAINE_SPRUCE_PLACED, configured.getOrThrow(TreeFeatures.SPRUCE),
                spaced(PlacementUtils.countExtra(2, 0.2F, 1)));
        gate("trees", context, MORAINE_BIRCH_PLACED, configured.getOrThrow(TreeFeatures.BIRCH),
                spaced(RarityFilter.onAverageOnceEvery(4)));
        gate("trees", context, MORAINE_ASPEN_PLACED, configured.getOrThrow(NTConfiguredFeatures.SILVER_ASPEN_KEY),
                spaced(NoiseThresholdCountPlacement.of(-0.2D, 0, 4)));   // aspen stands: the only place aspens grow now
        gate("terrain", context, MORAINE_ERRATIC_PLACED, configured.getOrThrow(NTConfiguredFeatures.GLACIAL_ERRATIC),
                onGround(RarityFilter.onAverageOnceEvery(5)));
        gate("plants", context, MORAINE_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_GRASS),
                onSurface(CountPlacement.of(3)));
        gate("plants", context, MORAINE_BERRY_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBERRY_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(9)));
    }
}
