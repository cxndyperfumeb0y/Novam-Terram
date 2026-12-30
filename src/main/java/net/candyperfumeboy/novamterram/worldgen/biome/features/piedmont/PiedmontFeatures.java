package net.candyperfumeboy.novamterram.worldgen.biome.features.piedmont;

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
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onGround;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onSurface;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/** Piedmont: rolling poplar-hickory countryside of tall straight poplars, open meadow and red clay. */
public final class PiedmontFeatures {
    private PiedmontFeatures() {}

    public static final ResourceKey<PlacedFeature> PIEDMONT_POPLAR_PLACED = NTPlacedFeatures.registerKey("piedmont_poplar_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_RHODODENDRON_PLACED = NTPlacedFeatures.registerKey("piedmont_rhododendron_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_OAK_PLACED = NTPlacedFeatures.registerKey("piedmont_oak_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_HICKORY_PLACED = NTPlacedFeatures.registerKey("piedmont_hickory_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_MAPLE_PLACED = NTPlacedFeatures.registerKey("piedmont_maple_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_BIRCH_PLACED = NTPlacedFeatures.registerKey("piedmont_birch_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_GRASS_PLACED = NTPlacedFeatures.registerKey("piedmont_grass_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_FERN_PLACED = NTPlacedFeatures.registerKey("piedmont_fern_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_FLOWERS_PLACED = NTPlacedFeatures.registerKey("piedmont_flowers_placed");
    public static final ResourceKey<PlacedFeature> PIEDMONT_LOG_PLACED = NTPlacedFeatures.registerKey("piedmont_log_placed");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        gate("trees", context, PIEDMONT_POPLAR_PLACED, configured.getOrThrow(NTConfiguredFeatures.POPLAR_TREE_KEY),
                spaced(PlacementUtils.countExtra(3, 0.25F, 1)));
        gate("trees", context, PIEDMONT_OAK_PLACED, configured.getOrThrow(NTConfiguredFeatures.POST_OAK_TREE_KEY),
                spaced(PlacementUtils.countExtra(1, 0.25F, 1)));
        gate("trees", context, PIEDMONT_HICKORY_PLACED, configured.getOrThrow(NTConfiguredFeatures.HICKORY_TREE_KEY),
                spaced(PlacementUtils.countExtra(0, 0.5F, 1)));
        gate("trees", context, PIEDMONT_MAPLE_PLACED, configured.getOrThrow(NTConfiguredFeatures.MAPLE_SELECTOR),
                spaced(PlacementUtils.countExtra(0, 0.25F, 1)));
        gate("trees", context, PIEDMONT_BIRCH_PLACED, configured.getOrThrow(TreeFeatures.BIRCH),
                spaced(RarityFilter.onAverageOnceEvery(12)));
        gate("trees", context, PIEDMONT_RHODODENDRON_PLACED, configured.getOrThrow(NTConfiguredFeatures.RHODODENDRON_KEY),
                spaced(RarityFilter.onAverageOnceEvery(2)));
        gate("plants", context, PIEDMONT_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                onSurface(CountPlacement.of(3)));
        gate("plants", context, PIEDMONT_FERN_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_GRASS),
                onSurface(CountPlacement.of(4)));
        gate("plants", context, PIEDMONT_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_FLOWER_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(3)));
        gate("terrain", context, PIEDMONT_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_FALLEN_LOG),
                onGround(RarityFilter.onAverageOnceEvery(9)));
    }
}
