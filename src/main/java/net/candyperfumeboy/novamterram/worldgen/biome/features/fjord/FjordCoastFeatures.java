package net.candyperfumeboy.novamterram.worldgen.biome.features.fjord;

import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.AquaticFeatures;
import net.minecraft.data.worldgen.features.MiscOverworldFeatures;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.SurfaceRelativeThresholdFilter;

import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onGround;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onSurface;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/** Fjord Coast: spruce and pine on the slopes, erratics, tarns, kelp and short waterfalls. */
public final class FjordCoastFeatures {
    private FjordCoastFeatures() {}

    public static final ResourceKey<PlacedFeature> F_SPRUCE_PLACED = NTPlacedFeatures.registerKey("newbiome_f_spruce");
    public static final ResourceKey<PlacedFeature> F_PINE_PLACED = NTPlacedFeatures.registerKey("newbiome_f_pine");
    public static final ResourceKey<PlacedFeature> F_FROST_PLACED = NTPlacedFeatures.registerKey("newbiome_f_frost");
    public static final ResourceKey<PlacedFeature> F_BIRCH_PLACED = NTPlacedFeatures.registerKey("newbiome_f_birch");
    public static final ResourceKey<PlacedFeature> F_GRASS_PLACED = NTPlacedFeatures.registerKey("newbiome_f_grass");
    public static final ResourceKey<PlacedFeature> F_FERNS_PLACED = NTPlacedFeatures.registerKey("newbiome_f_ferns");
    public static final ResourceKey<PlacedFeature> F_REEDS_PLACED = NTPlacedFeatures.registerKey("newbiome_f_reeds");
    public static final ResourceKey<PlacedFeature> F_MOSS_PLACED = NTPlacedFeatures.registerKey("newbiome_f_moss");
    public static final ResourceKey<PlacedFeature> F_ERRATIC_PLACED = NTPlacedFeatures.registerKey("newbiome_f_erratic");
    public static final ResourceKey<PlacedFeature> F_ROCK_PLACED = NTPlacedFeatures.registerKey("newbiome_f_rock");
    public static final ResourceKey<PlacedFeature> F_TARN_PLACED = NTPlacedFeatures.registerKey("newbiome_f_tarn");
    public static final ResourceKey<PlacedFeature> F_SNOW_PLACED = NTPlacedFeatures.registerKey("newbiome_f_snow");
    public static final ResourceKey<PlacedFeature> F_STACK_PLACED = NTPlacedFeatures.registerKey("newbiome_f_stack");
    public static final ResourceKey<PlacedFeature> F_KELP_PLACED = NTPlacedFeatures.registerKey("newbiome_f_kelp");
    public static final ResourceKey<PlacedFeature> F_WATERFALL_PLACED = NTPlacedFeatures.registerKey("newbiome_f_waterfall");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        gate("trees", context, F_SPRUCE_PLACED, configured.getOrThrow(TreeFeatures.SPRUCE), spaced(CountPlacement.of(3)));
        gate("trees", context, F_PINE_PLACED, configured.getOrThrow(TreeFeatures.PINE), spaced(RarityFilter.onAverageOnceEvery(2)));
        gate("trees", context, F_FROST_PLACED, configured.getOrThrow(NTConfiguredFeatures.FROST_SPRUCE_KEY), spaced(RarityFilter.onAverageOnceEvery(5)));
        gate("trees", context, F_BIRCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.KRUMMHOLZ_BIRCH_KEY), spaced(RarityFilter.onAverageOnceEvery(6)));
        gate("plants", context, F_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_GRASS), onSurface(CountPlacement.of(2)));
        gate("plants", context, F_FERNS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN), onSurface(RarityFilter.onAverageOnceEvery(2)));
        gate("plants", context, F_REEDS_PLACED, configured.getOrThrow(NTConfiguredFeatures.FROSTED_REEDS_CONFIGURED), onSurface(RarityFilter.onAverageOnceEvery(4)));
        gate("terrain", context, F_MOSS_PLACED, configured.getOrThrow(NTConfiguredFeatures.SHORE_MOSS_KEY), onGround(CountPlacement.of(3)));
        gate("terrain", context, F_ERRATIC_PLACED, configured.getOrThrow(NTConfiguredFeatures.GLACIAL_ERRATIC), onGround(RarityFilter.onAverageOnceEvery(8)));
        gate("terrain", context, F_ROCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.MOSSY_ERRATIC), onGround(RarityFilter.onAverageOnceEvery(12)));
        gate("terrain", context, F_TARN_PLACED, configured.getOrThrow(NTConfiguredFeatures.BOREAL_TARN), onGround(RarityFilter.onAverageOnceEvery(14)));
        gate("terrain", context, F_SNOW_PLACED, configured.getOrThrow(NTConfiguredFeatures.MUSKEG_SNOW_PATCH), onGround(CountPlacement.of(2)));
        gate("terrain", context, F_STACK_PLACED, configured.getOrThrow(NTConfiguredFeatures.FJORD_STACK_KEY),
                List.of(RarityFilter.onAverageOnceEvery(9), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome()));
        gate("plants", context, F_KELP_PLACED, configured.getOrThrow(AquaticFeatures.KELP),
                List.of(NoiseBasedCountPlacement.of(40, 80.0D, 0.0D), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome()));
        gate("terrain", context, F_WATERFALL_PLACED, configured.getOrThrow(MiscOverworldFeatures.SPRING_WATER),
                // Few, and only near the top of a cliff above the sea: the water leaves the wall within 12 blocks of the clifftop
                // and falls into the channel, so each fall is short and ends in the sea, not in a long stream across the land.
                List.of(CountPlacement.of(10), InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(68), VerticalAnchor.absolute(100)),
                        SurfaceRelativeThresholdFilter.of(Heightmap.Types.OCEAN_FLOOR_WG, -12, -2), BiomeFilter.biome()));
        NTPlacedFeatures.gate(null);
    }
}
