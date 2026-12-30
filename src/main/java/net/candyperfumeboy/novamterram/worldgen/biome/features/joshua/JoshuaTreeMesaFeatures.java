package net.candyperfumeboy.novamterram.worldgen.biome.features.joshua;

import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onGround;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onSurface;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/** Joshua Tree Mesa: joshua trees, saguaros, buttes, arches, hoodoos and desert flowers. */
public final class JoshuaTreeMesaFeatures {
    private JoshuaTreeMesaFeatures() {}

    public static final ResourceKey<PlacedFeature> J_SAGUARO_PLACED = NTPlacedFeatures.registerKey("newbiome_j_saguaro");
    public static final ResourceKey<PlacedFeature> J_TREE_PLACED = NTPlacedFeatures.registerKey("newbiome_j_tree");
    public static final ResourceKey<PlacedFeature> J_TREE_SPARSE_PLACED = NTPlacedFeatures.registerKey("newbiome_j_tree_sparse");
    public static final ResourceKey<PlacedFeature> J_DEAD_BUSH_PLACED = NTPlacedFeatures.registerKey("newbiome_j_dead_bush");
    public static final ResourceKey<PlacedFeature> J_CACTUS_PLACED = NTPlacedFeatures.registerKey("newbiome_j_cactus");
    public static final ResourceKey<PlacedFeature> J_GRASS_PLACED = NTPlacedFeatures.registerKey("newbiome_j_grass");
    public static final ResourceKey<PlacedFeature> J_FLOWERS_PLACED = NTPlacedFeatures.registerKey("newbiome_j_flowers");
    public static final ResourceKey<PlacedFeature> J_BUTTE_PLACED = NTPlacedFeatures.registerKey("newbiome_j_butte");
    public static final ResourceKey<PlacedFeature> J_ROCK_PLACED = NTPlacedFeatures.registerKey("newbiome_j_rock");
    public static final ResourceKey<PlacedFeature> J_BOULDER_PLACED = NTPlacedFeatures.registerKey("newbiome_j_boulder");
    public static final ResourceKey<PlacedFeature> J_ARCH_PLACED = NTPlacedFeatures.registerKey("newbiome_j_arch");
    public static final ResourceKey<PlacedFeature> J_HOODOO_PLACED = NTPlacedFeatures.registerKey("newbiome_j_hoodoo");
    public static final ResourceKey<PlacedFeature> J_YUCCA_PLACED = NTPlacedFeatures.registerKey("newbiome_j_yucca");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        gate("trees", context, J_TREE_PLACED, configured.getOrThrow(NTConfiguredFeatures.JOSHUA_TREE_KEY), spaced(CountPlacement.of(UniformInt.of(1, 2))));
        gate("trees", context, J_TREE_SPARSE_PLACED, configured.getOrThrow(NTConfiguredFeatures.JOSHUA_TREE_KEY), spaced(RarityFilter.onAverageOnceEvery(2)));
        gate("trees", context, J_SAGUARO_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAGUARO_KEY), spaced(RarityFilter.onAverageOnceEvery(3)));
        gate("plants", context, J_DEAD_BUSH_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_DEAD_BUSH), onSurface(CountPlacement.of(2)));
        gate("plants", context, J_CACTUS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_CACTUS), onSurface(RarityFilter.onAverageOnceEvery(8)));
        gate("plants", context, J_GRASS_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAHEL_GRASS_KEY), onSurface(CountPlacement.of(2)));
        gate("plants", context, J_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.DESERT_FLOWERS_KEY), onGround(RarityFilter.onAverageOnceEvery(3)));
        gate("terrain", context, J_BUTTE_PLACED, configured.getOrThrow(NTConfiguredFeatures.DESERT_BUTTE_KEY), onGround(RarityFilter.onAverageOnceEvery(14)));
        gate("terrain", context, J_ROCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.DESERT_ROCK_KEY), onGround(RarityFilter.onAverageOnceEvery(5)));
        gate("terrain", context, J_BOULDER_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_BOULDER_KEY), onGround(RarityFilter.onAverageOnceEvery(10)));
        gate("terrain", context, J_ARCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.JOSHUA_ARCH_KEY), onGround(RarityFilter.onAverageOnceEvery(26)));
        gate("terrain", context, J_HOODOO_PLACED, configured.getOrThrow(NTConfiguredFeatures.JOSHUA_HOODOO_KEY), onGround(RarityFilter.onAverageOnceEvery(12)));
        gate("plants", context, J_YUCCA_PLACED, configured.getOrThrow(NTConfiguredFeatures.YUCCA_PATCH), onSurface(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.gate(null);
    }
}
