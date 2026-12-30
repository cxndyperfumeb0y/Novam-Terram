package net.candyperfumeboy.novamterram.worldgen.biome.features.cranberrybog;

import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onGround;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onSurface;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/** Cranberry Bog: larch, snags, berries, hummocks and bog pools. */
public final class CranberryBogFeatures {
    private CranberryBogFeatures() {}

    public static final ResourceKey<PlacedFeature> C_LARCH_PLACED = NTPlacedFeatures.registerKey("newbiome_c_larch");
    public static final ResourceKey<PlacedFeature> C_SNAG_PLACED = NTPlacedFeatures.registerKey("newbiome_c_snag");
    public static final ResourceKey<PlacedFeature> C_SPRUCE_PLACED = NTPlacedFeatures.registerKey("newbiome_c_spruce");
    public static final ResourceKey<PlacedFeature> C_CRANBERRY_PLACED = NTPlacedFeatures.registerKey("newbiome_c_cranberry");
    public static final ResourceKey<PlacedFeature> C_HUCKLEBERRY_PLACED = NTPlacedFeatures.registerKey("newbiome_c_huckleberry");
    public static final ResourceKey<PlacedFeature> C_PLANTS_PLACED = NTPlacedFeatures.registerKey("newbiome_c_plants");
    public static final ResourceKey<PlacedFeature> C_REEDS_PLACED = NTPlacedFeatures.registerKey("newbiome_c_reeds");
    public static final ResourceKey<PlacedFeature> C_MOSS_PLACED = NTPlacedFeatures.registerKey("newbiome_c_moss");
    public static final ResourceKey<PlacedFeature> C_HUMMOCK_PLACED = NTPlacedFeatures.registerKey("newbiome_c_hummock");
    public static final ResourceKey<PlacedFeature> C_BOG_POOL_PLACED = NTPlacedFeatures.registerKey("newbiome_c_bog_pool");
    public static final ResourceKey<PlacedFeature> C_FEN_POOL_PLACED = NTPlacedFeatures.registerKey("newbiome_c_fen_pool");
    public static final ResourceKey<PlacedFeature> C_LOG_PLACED = NTPlacedFeatures.registerKey("newbiome_c_log");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        gate("trees", context, C_LARCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.LARCH_TREE_KEY), spaced(RarityFilter.onAverageOnceEvery(10)));
        gate("trees", context, C_SNAG_PLACED, configured.getOrThrow(NTConfiguredFeatures.BOG_SNAG_KEY), spaced(RarityFilter.onAverageOnceEvery(8)));
        gate("trees", context, C_SPRUCE_PLACED, configured.getOrThrow(TreeFeatures.SPRUCE), spaced(RarityFilter.onAverageOnceEvery(8)));
        gate("plants", context, C_CRANBERRY_PLACED, configured.getOrThrow(NTConfiguredFeatures.CRANBERRY_PATCH), onSurface(CountPlacement.of(3)));
        gate("plants", context, C_HUCKLEBERRY_PLACED, configured.getOrThrow(NTConfiguredFeatures.HUCKLEBERRY_PATCH), onSurface(RarityFilter.onAverageOnceEvery(2)));
        gate("plants", context, C_PLANTS_PLACED, configured.getOrThrow(NTConfiguredFeatures.BOG_PLANTS_KEY), onSurface(CountPlacement.of(3)));
        gate("plants", context, C_REEDS_PLACED, configured.getOrThrow(NTConfiguredFeatures.SHORE_REEDS_KEY), onSurface(RarityFilter.onAverageOnceEvery(2)));
        gate("terrain", context, C_MOSS_PLACED, configured.getOrThrow(NTConfiguredFeatures.FEN_MOSS), onGround(CountPlacement.of(4)));
        gate("terrain", context, C_HUMMOCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.BOG_HUMMOCK_KEY), onGround(RarityFilter.onAverageOnceEvery(2)));
        gate("terrain", context, C_BOG_POOL_PLACED, configured.getOrThrow(NTConfiguredFeatures.MUSKEG_POOL_KEY), onGround(CountPlacement.of(2)));
        gate("terrain", context, C_FEN_POOL_PLACED, configured.getOrThrow(NTConfiguredFeatures.FEN_POOL), onGround(CountPlacement.of(1)));
        gate("terrain", context, C_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.SUNKEN_LOG_CONFIGURED), onSurface(RarityFilter.onAverageOnceEvery(6)));
        NTPlacedFeatures.gate(null);
        NTPlacedFeatures.gate(null);
    }
}
