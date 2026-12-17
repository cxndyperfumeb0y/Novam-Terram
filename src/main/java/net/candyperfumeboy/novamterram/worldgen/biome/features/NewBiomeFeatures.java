package net.candyperfumeboy.novamterram.worldgen.biome.features;

import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedTrees;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.AquaticFeatures;
import net.minecraft.data.worldgen.features.CaveFeatures;
import net.minecraft.data.worldgen.features.MiscOverworldFeatures;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.SurfaceRelativeThresholdFilter;
import net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import java.util.ArrayList;
import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onGround;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onSurface;

/**
 * The placed features of the five newest biomes: Karst Jungle (K_), Fjord Coast (F_), Meltwater Basin (M_),
 * Joshua Tree Mesa (J_) and Cranberry Bog (C_). Every biome has its own placed features (never shared), so no feature
 * order cycle can come from them. The configured features are mostly the mod's existing ones.
 */
public final class NewBiomeFeatures {
    private NewBiomeFeatures() {}

    public static final ResourceKey<PlacedFeature> K_JUNGLE_PLACED = NTPlacedFeatures.registerKey("newbiome_k_jungle");
    public static final ResourceKey<PlacedFeature> K_MEGA_PLACED = NTPlacedFeatures.registerKey("newbiome_k_mega");
    public static final ResourceKey<PlacedFeature> K_BUSH_PLACED = NTPlacedFeatures.registerKey("newbiome_k_bush");
    public static final ResourceKey<PlacedFeature> K_TOWER_PLACED = NTPlacedFeatures.registerKey("newbiome_k_tower");
    public static final ResourceKey<PlacedFeature> K_TERRACE_PLACED = NTPlacedFeatures.registerKey("newbiome_k_terrace");
    public static final ResourceKey<PlacedFeature> K_LEANER_PLACED = NTPlacedFeatures.registerKey("newbiome_k_leaner");
    public static final ResourceKey<PlacedFeature> K_TEAK_PLACED = NTPlacedFeatures.registerKey("newbiome_k_teak");
    public static final ResourceKey<PlacedFeature> K_TREE_FERN_PLACED = NTPlacedFeatures.registerKey("newbiome_k_tree_fern");
    public static final ResourceKey<PlacedFeature> K_FERNS_PLACED = NTPlacedFeatures.registerKey("newbiome_k_ferns");
    public static final ResourceKey<PlacedFeature> K_GRASS_PLACED = NTPlacedFeatures.registerKey("newbiome_k_grass");
    public static final ResourceKey<PlacedFeature> K_BAMBOO_PLACED = NTPlacedFeatures.registerKey("newbiome_k_bamboo");
    public static final ResourceKey<PlacedFeature> K_UNDERGROWTH_PLACED = NTPlacedFeatures.registerKey("newbiome_k_undergrowth");
    public static final ResourceKey<PlacedFeature> K_VINES_PLACED = NTPlacedFeatures.registerKey("newbiome_k_vines");
    public static final ResourceKey<PlacedFeature> K_SINKHOLE_PLACED = NTPlacedFeatures.registerKey("newbiome_k_sinkhole");
    public static final ResourceKey<PlacedFeature> K_POOL_PLACED = NTPlacedFeatures.registerKey("newbiome_k_pool");
    public static final ResourceKey<PlacedFeature> K_BOULDER_PLACED = NTPlacedFeatures.registerKey("newbiome_k_boulder");
    public static final ResourceKey<PlacedFeature> K_MOSSY_PLACED = NTPlacedFeatures.registerKey("newbiome_k_mossy");
    public static final ResourceKey<PlacedFeature> F_SPRUCE_PLACED = NTPlacedFeatures.registerKey("newbiome_f_spruce");
    public static final ResourceKey<PlacedFeature> F_PINE_PLACED = NTPlacedFeatures.registerKey("newbiome_f_pine");
    public static final ResourceKey<PlacedFeature> F_FROST_PLACED = NTPlacedFeatures.registerKey("newbiome_f_frost");
    public static final ResourceKey<PlacedFeature> F_BIRCH_PLACED = NTPlacedFeatures.registerKey("newbiome_f_birch");
    public static final ResourceKey<PlacedFeature> F_GRASS_PLACED = NTPlacedFeatures.registerKey("newbiome_f_grass");
    public static final ResourceKey<PlacedFeature> F_FERNS_PLACED = NTPlacedFeatures.registerKey("newbiome_f_ferns");
    public static final ResourceKey<PlacedFeature> F_LINGONBERRY_PLACED = NTPlacedFeatures.registerKey("newbiome_f_lingonberry");
    public static final ResourceKey<PlacedFeature> F_REEDS_PLACED = NTPlacedFeatures.registerKey("newbiome_f_reeds");
    public static final ResourceKey<PlacedFeature> F_MOSS_PLACED = NTPlacedFeatures.registerKey("newbiome_f_moss");
    public static final ResourceKey<PlacedFeature> F_ERRATIC_PLACED = NTPlacedFeatures.registerKey("newbiome_f_erratic");
    public static final ResourceKey<PlacedFeature> F_ROCK_PLACED = NTPlacedFeatures.registerKey("newbiome_f_rock");
    public static final ResourceKey<PlacedFeature> F_TARN_PLACED = NTPlacedFeatures.registerKey("newbiome_f_tarn");
    public static final ResourceKey<PlacedFeature> F_SNOW_PLACED = NTPlacedFeatures.registerKey("newbiome_f_snow");
    public static final ResourceKey<PlacedFeature> M_SPRUCE_PLACED = NTPlacedFeatures.registerKey("newbiome_m_spruce");
    public static final ResourceKey<PlacedFeature> M_BIRCH_PLACED = NTPlacedFeatures.registerKey("newbiome_m_birch");
    public static final ResourceKey<PlacedFeature> M_WILLOW_PLACED = NTPlacedFeatures.registerKey("newbiome_m_willow");
    public static final ResourceKey<PlacedFeature> M_GRASS_PLACED = NTPlacedFeatures.registerKey("newbiome_m_grass");
    public static final ResourceKey<PlacedFeature> M_FLOWERS_PLACED = NTPlacedFeatures.registerKey("newbiome_m_flowers");
    public static final ResourceKey<PlacedFeature> M_CROCUS_PLACED = NTPlacedFeatures.registerKey("newbiome_m_crocus");
    public static final ResourceKey<PlacedFeature> M_REEDS_PLACED = NTPlacedFeatures.registerKey("newbiome_m_reeds");
    public static final ResourceKey<PlacedFeature> M_POOL_PLACED = NTPlacedFeatures.registerKey("newbiome_m_pool");
    public static final ResourceKey<PlacedFeature> M_TARN_PLACED = NTPlacedFeatures.registerKey("newbiome_m_tarn");
    public static final ResourceKey<PlacedFeature> M_ERRATIC_PLACED = NTPlacedFeatures.registerKey("newbiome_m_erratic");
    public static final ResourceKey<PlacedFeature> M_ICE_PLACED = NTPlacedFeatures.registerKey("newbiome_m_ice");
    public static final ResourceKey<PlacedFeature> M_SNOW_PLACED = NTPlacedFeatures.registerKey("newbiome_m_snow");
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
    public static final ResourceKey<PlacedFeature> C_LARCH_PLACED = NTPlacedFeatures.registerKey("newbiome_c_larch");
    public static final ResourceKey<PlacedFeature> C_SNAG_PLACED = NTPlacedFeatures.registerKey("newbiome_c_snag");
    public static final ResourceKey<PlacedFeature> C_SPRUCE_PLACED = NTPlacedFeatures.registerKey("newbiome_c_spruce");
    public static final ResourceKey<PlacedFeature> K_ARCH_PLACED = NTPlacedFeatures.registerKey("newbiome_k_arch");
    public static final ResourceKey<PlacedFeature> K_PINNACLE_PLACED = NTPlacedFeatures.registerKey("newbiome_k_pinnacle");
    public static final ResourceKey<PlacedFeature> K_DRIPSTONE_PLACED = NTPlacedFeatures.registerKey("newbiome_k_dripstone");
    public static final ResourceKey<PlacedFeature> K_LARGE_DRIPSTONE_PLACED = NTPlacedFeatures.registerKey("newbiome_k_large_dripstone");
    public static final ResourceKey<PlacedFeature> K_LICHEN_PLACED = NTPlacedFeatures.registerKey("newbiome_k_glow_lichen");
    public static final ResourceKey<PlacedFeature> F_STACK_PLACED = NTPlacedFeatures.registerKey("newbiome_f_stack");
    public static final ResourceKey<PlacedFeature> F_KELP_PLACED = NTPlacedFeatures.registerKey("newbiome_f_kelp");
    public static final ResourceKey<PlacedFeature> F_WATERFALL_PLACED = NTPlacedFeatures.registerKey("newbiome_f_waterfall");
    public static final ResourceKey<PlacedFeature> J_ARCH_PLACED = NTPlacedFeatures.registerKey("newbiome_j_arch");
    public static final ResourceKey<PlacedFeature> J_HOODOO_PLACED = NTPlacedFeatures.registerKey("newbiome_j_hoodoo");
    public static final ResourceKey<PlacedFeature> C_SPHAGNUM_PLACED = NTPlacedFeatures.registerKey("newbiome_c_sphagnum");
    public static final ResourceKey<PlacedFeature> J_YUCCA_PLACED = NTPlacedFeatures.registerKey("newbiome_j_yucca");
    public static final ResourceKey<PlacedFeature> C_CRANBERRY_PLACED = NTPlacedFeatures.registerKey("newbiome_c_cranberry");
    public static final ResourceKey<PlacedFeature> C_HUCKLEBERRY_PLACED = NTPlacedFeatures.registerKey("newbiome_c_huckleberry");
    public static final ResourceKey<PlacedFeature> C_PLANTS_PLACED = NTPlacedFeatures.registerKey("newbiome_c_plants");
    public static final ResourceKey<PlacedFeature> C_TEA_PLACED = NTPlacedFeatures.registerKey("newbiome_c_tea");
    public static final ResourceKey<PlacedFeature> C_REEDS_PLACED = NTPlacedFeatures.registerKey("newbiome_c_reeds");
    public static final ResourceKey<PlacedFeature> C_MOSS_PLACED = NTPlacedFeatures.registerKey("newbiome_c_moss");
    public static final ResourceKey<PlacedFeature> C_HUMMOCK_PLACED = NTPlacedFeatures.registerKey("newbiome_c_hummock");
    public static final ResourceKey<PlacedFeature> C_BOG_POOL_PLACED = NTPlacedFeatures.registerKey("newbiome_c_bog_pool");
    public static final ResourceKey<PlacedFeature> C_FEN_POOL_PLACED = NTPlacedFeatures.registerKey("newbiome_c_fen_pool");
    public static final ResourceKey<PlacedFeature> C_LOG_PLACED = NTPlacedFeatures.registerKey("newbiome_c_log");

    /** Trees kept apart from each other, on dry ground. */
    private static List<PlacementModifier> trees(PlacementModifier howMany) {
        List<PlacementModifier> all = new ArrayList<>(NTPlacedFeatures.onDryGround(howMany));
        all.add(all.size() - 1, NTPlacedTrees.spaced());   // before the biome filter
        return all;
    }

    private static void p(BootstrapContext<PlacedFeature> context, String group, ResourceKey<PlacedFeature> key,
                          Holder<ConfiguredFeature<?, ?>> feature, List<PlacementModifier> placement) {
        NTPlacedFeatures.gate(group);
        NTPlacedFeatures.register(context, key, feature, placement);
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        // ---- Karst ----
        // vanilla jungle trees thinned out to make room for the karst-shaped trees
        p(context, "trees", K_JUNGLE_PLACED, c.getOrThrow(TreeFeatures.JUNGLE_TREE_NO_VINE), trees(CountPlacement.of(UniformInt.of(1, 2))));
        p(context, "trees", K_TOWER_PLACED, c.getOrThrow(NTConfiguredFeatures.KARST_TOWER_KEY), trees(CountPlacement.of(UniformInt.of(1, 3))));
        p(context, "trees", K_TERRACE_PLACED, c.getOrThrow(NTConfiguredFeatures.KARST_TERRACE_KEY), trees(RarityFilter.onAverageOnceEvery(2)));
        p(context, "trees", K_LEANER_PLACED, c.getOrThrow(NTConfiguredFeatures.KARST_LEANER_KEY), trees(CountPlacement.of(UniformInt.of(1, 2))));
        p(context, "trees", K_MEGA_PLACED, c.getOrThrow(TreeFeatures.MEGA_JUNGLE_TREE), trees(RarityFilter.onAverageOnceEvery(4)));
        p(context, "trees", K_BUSH_PLACED, c.getOrThrow(TreeFeatures.JUNGLE_BUSH), trees(CountPlacement.of(2)));
        p(context, "trees", K_TEAK_PLACED, c.getOrThrow(NTConfiguredFeatures.TEAK_TREE_KEY), trees(RarityFilter.onAverageOnceEvery(3)));
        p(context, "trees", K_TREE_FERN_PLACED, c.getOrThrow(NTConfiguredFeatures.CLOUD_TREE_FERN_KEY), trees(CountPlacement.of(1)));
        p(context, "plants", K_FERNS_PLACED, c.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN), onSurface(CountPlacement.of(3)));
        p(context, "plants", K_GRASS_PLACED, c.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS), onSurface(CountPlacement.of(2)));
        p(context, "plants", K_BAMBOO_PLACED, c.getOrThrow(VegetationFeatures.BAMBOO_SOME_PODZOL), onGround(RarityFilter.onAverageOnceEvery(3)));
        p(context, "plants", K_UNDERGROWTH_PLACED, c.getOrThrow(NTConfiguredFeatures.CLOUD_UNDERGROWTH_KEY), onSurface(RarityFilter.onAverageOnceEvery(2)));
        p(context, "plants", K_VINES_PLACED, c.getOrThrow(NTConfiguredFeatures.CANOPY_VINES), onSurface(CountPlacement.of(2)));
        p(context, "terrain", K_SINKHOLE_PLACED, c.getOrThrow(NTConfiguredFeatures.OZARK_SINKHOLE), onGround(RarityFilter.onAverageOnceEvery(14)));
        p(context, "terrain", K_POOL_PLACED, c.getOrThrow(NTConfiguredFeatures.CLOUD_POOL_KEY), onGround(RarityFilter.onAverageOnceEvery(10)));
        p(context, "terrain", K_BOULDER_PLACED, c.getOrThrow(NTConfiguredFeatures.CALCITE_BOULDER), onGround(RarityFilter.onAverageOnceEvery(5)));
        p(context, "terrain", K_MOSSY_PLACED, c.getOrThrow(NTConfiguredFeatures.MOSSY_COBBLESTONE_BOULDER), onGround(RarityFilter.onAverageOnceEvery(9)));
        // ---- Fjord ----
        p(context, "trees", F_SPRUCE_PLACED, c.getOrThrow(TreeFeatures.SPRUCE), trees(CountPlacement.of(3)));
        p(context, "trees", F_PINE_PLACED, c.getOrThrow(TreeFeatures.PINE), trees(RarityFilter.onAverageOnceEvery(2)));
        p(context, "trees", F_FROST_PLACED, c.getOrThrow(NTConfiguredFeatures.FROST_SPRUCE_KEY), trees(RarityFilter.onAverageOnceEvery(5)));
        p(context, "trees", F_BIRCH_PLACED, c.getOrThrow(NTConfiguredFeatures.KRUMMHOLZ_BIRCH_KEY), trees(RarityFilter.onAverageOnceEvery(6)));
        p(context, "plants", F_GRASS_PLACED, c.getOrThrow(VegetationFeatures.PATCH_GRASS), onSurface(CountPlacement.of(2)));
        p(context, "plants", F_FERNS_PLACED, c.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN), onSurface(RarityFilter.onAverageOnceEvery(2)));
        p(context, "plants", F_LINGONBERRY_PLACED, c.getOrThrow(NTConfiguredFeatures.LINGONBERRY_PATCH), onSurface(RarityFilter.onAverageOnceEvery(6)));
        p(context, "plants", F_REEDS_PLACED, c.getOrThrow(NTConfiguredFeatures.FROSTED_REEDS_CONFIGURED), onSurface(RarityFilter.onAverageOnceEvery(4)));
        p(context, "terrain", F_MOSS_PLACED, c.getOrThrow(NTConfiguredFeatures.SHORE_MOSS_KEY), onGround(CountPlacement.of(3)));
        p(context, "terrain", F_ERRATIC_PLACED, c.getOrThrow(NTConfiguredFeatures.GLACIAL_ERRATIC), onGround(RarityFilter.onAverageOnceEvery(8)));
        p(context, "terrain", F_ROCK_PLACED, c.getOrThrow(NTConfiguredFeatures.MOSSY_ERRATIC), onGround(RarityFilter.onAverageOnceEvery(12)));
        p(context, "terrain", F_TARN_PLACED, c.getOrThrow(NTConfiguredFeatures.BOREAL_TARN), onGround(RarityFilter.onAverageOnceEvery(14)));
        p(context, "terrain", F_SNOW_PLACED, c.getOrThrow(NTConfiguredFeatures.MUSKEG_SNOW_PATCH), onGround(CountPlacement.of(2)));
        // ---- Melt ----
        p(context, "trees", M_SPRUCE_PLACED, c.getOrThrow(TreeFeatures.SPRUCE), trees(RarityFilter.onAverageOnceEvery(3)));
        p(context, "trees", M_BIRCH_PLACED, c.getOrThrow(NTConfiguredFeatures.KRUMMHOLZ_BIRCH_KEY), trees(RarityFilter.onAverageOnceEvery(5)));
        p(context, "trees", M_WILLOW_PLACED, c.getOrThrow(NTConfiguredFeatures.WILLOW_SHRUB_KEY), trees(CountPlacement.of(2)));
        p(context, "plants", M_GRASS_PLACED, c.getOrThrow(VegetationFeatures.PATCH_GRASS), onSurface(CountPlacement.of(2)));
        p(context, "plants", M_FLOWERS_PLACED, c.getOrThrow(NTConfiguredFeatures.THAW_FLOWERS_KEY), onGround(RarityFilter.onAverageOnceEvery(2)));
        p(context, "plants", M_CROCUS_PLACED, c.getOrThrow(NTConfiguredFeatures.THAW_CROCUS_KEY), onGround(RarityFilter.onAverageOnceEvery(3)));
        p(context, "plants", M_REEDS_PLACED, c.getOrThrow(NTConfiguredFeatures.FROSTED_REEDS_CONFIGURED), onSurface(RarityFilter.onAverageOnceEvery(2)));
        p(context, "terrain", M_POOL_PLACED, c.getOrThrow(NTConfiguredFeatures.BLUE_POOL), onGround(RarityFilter.onAverageOnceEvery(4)));
        p(context, "terrain", M_TARN_PLACED, c.getOrThrow(NTConfiguredFeatures.BOREAL_TARN), onGround(RarityFilter.onAverageOnceEvery(6)));
        p(context, "terrain", M_ERRATIC_PLACED, c.getOrThrow(NTConfiguredFeatures.GLACIAL_ERRATIC), onGround(RarityFilter.onAverageOnceEvery(5)));
        p(context, "terrain", M_ICE_PLACED, c.getOrThrow(NTConfiguredFeatures.MUSKEG_ICE_PATCH), onSurface(CountPlacement.of(2)));
        p(context, "terrain", M_SNOW_PLACED, c.getOrThrow(NTConfiguredFeatures.MUSKEG_SNOW_PATCH), onGround(RarityFilter.onAverageOnceEvery(2)));
        // ---- Joshua ----
        p(context, "trees", J_TREE_PLACED, c.getOrThrow(NTConfiguredFeatures.JOSHUA_TREE_KEY), trees(CountPlacement.of(UniformInt.of(1, 2))));
        p(context, "trees", J_TREE_SPARSE_PLACED, c.getOrThrow(NTConfiguredFeatures.JOSHUA_TREE_KEY), trees(RarityFilter.onAverageOnceEvery(2)));
        p(context, "trees", J_SAGUARO_PLACED, c.getOrThrow(NTConfiguredFeatures.SAGUARO_KEY), trees(RarityFilter.onAverageOnceEvery(3)));
        p(context, "plants", J_DEAD_BUSH_PLACED, c.getOrThrow(VegetationFeatures.PATCH_DEAD_BUSH), onSurface(CountPlacement.of(2)));
        p(context, "plants", J_CACTUS_PLACED, c.getOrThrow(VegetationFeatures.PATCH_CACTUS), onSurface(RarityFilter.onAverageOnceEvery(8)));
        p(context, "plants", J_GRASS_PLACED, c.getOrThrow(NTConfiguredFeatures.SAHEL_GRASS_KEY), onSurface(CountPlacement.of(2)));
        p(context, "plants", J_FLOWERS_PLACED, c.getOrThrow(NTConfiguredFeatures.DESERT_FLOWERS_KEY), onGround(RarityFilter.onAverageOnceEvery(3)));
        p(context, "terrain", J_BUTTE_PLACED, c.getOrThrow(NTConfiguredFeatures.DESERT_BUTTE_KEY), onGround(RarityFilter.onAverageOnceEvery(14)));
        p(context, "terrain", J_ROCK_PLACED, c.getOrThrow(NTConfiguredFeatures.DESERT_ROCK_KEY), onGround(RarityFilter.onAverageOnceEvery(5)));
        p(context, "terrain", J_BOULDER_PLACED, c.getOrThrow(NTConfiguredFeatures.SAVANNA_BOULDER_KEY), onGround(RarityFilter.onAverageOnceEvery(10)));
        // ---- Bog ----
        p(context, "trees", C_LARCH_PLACED, c.getOrThrow(NTConfiguredFeatures.LARCH_TREE_KEY), trees(RarityFilter.onAverageOnceEvery(10)));
        p(context, "trees", C_SNAG_PLACED, c.getOrThrow(NTConfiguredFeatures.BOG_SNAG_KEY), trees(RarityFilter.onAverageOnceEvery(8)));
        p(context, "trees", C_SPRUCE_PLACED, c.getOrThrow(TreeFeatures.SPRUCE), trees(RarityFilter.onAverageOnceEvery(8)));
        p(context, "plants", C_CRANBERRY_PLACED, c.getOrThrow(NTConfiguredFeatures.CRANBERRY_PATCH), onSurface(CountPlacement.of(3)));
        // ---- rock, caves and water that give each biome its own look ----
        List<PlacementModifier> underground = List.of(CountPlacement.of(UniformInt.of(30, 60)), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(20), VerticalAnchor.absolute(140)), BiomeFilter.biome());
        p(context, "terrain", K_ARCH_PLACED, c.getOrThrow(NTConfiguredFeatures.KARST_ARCH_KEY), onGround(RarityFilter.onAverageOnceEvery(28)));
        p(context, "terrain", K_PINNACLE_PLACED, c.getOrThrow(NTConfiguredFeatures.KARST_PINNACLE_KEY), onGround(RarityFilter.onAverageOnceEvery(10)));
        p(context, "terrain", K_DRIPSTONE_PLACED, c.getOrThrow(CaveFeatures.DRIPSTONE_CLUSTER), underground);
        p(context, "terrain", K_LARGE_DRIPSTONE_PLACED, c.getOrThrow(CaveFeatures.LARGE_DRIPSTONE),
                List.of(CountPlacement.of(UniformInt.of(10, 24)), InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(20), VerticalAnchor.absolute(140)), BiomeFilter.biome()));
        p(context, "terrain", K_LICHEN_PLACED, c.getOrThrow(CaveFeatures.GLOW_LICHEN),
                List.of(CountPlacement.of(UniformInt.of(40, 80)), InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(20), VerticalAnchor.absolute(140)), BiomeFilter.biome()));
        p(context, "terrain", F_STACK_PLACED, c.getOrThrow(NTConfiguredFeatures.FJORD_STACK_KEY),
                List.of(RarityFilter.onAverageOnceEvery(9), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome()));
        p(context, "plants", F_KELP_PLACED, c.getOrThrow(AquaticFeatures.KELP),
                List.of(NoiseBasedCountPlacement.of(40, 80.0D, 0.0D), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome()));
        p(context, "terrain", F_WATERFALL_PLACED, c.getOrThrow(MiscOverworldFeatures.SPRING_WATER),
                // Few, and only near the top of a cliff above the sea: the water leaves the wall within 12 blocks of the clifftop
                // and falls into the channel, so each fall is short and ends in the sea, not in a long stream across the land.
                List.of(CountPlacement.of(10), InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(68), VerticalAnchor.absolute(100)),
                        SurfaceRelativeThresholdFilter.of(Heightmap.Types.OCEAN_FLOOR_WG, -12, -2), BiomeFilter.biome()));
        p(context, "terrain", J_ARCH_PLACED, c.getOrThrow(NTConfiguredFeatures.JOSHUA_ARCH_KEY), onGround(RarityFilter.onAverageOnceEvery(26)));
        p(context, "terrain", J_HOODOO_PLACED, c.getOrThrow(NTConfiguredFeatures.JOSHUA_HOODOO_KEY), onGround(RarityFilter.onAverageOnceEvery(12)));
        p(context, "plants", C_SPHAGNUM_PLACED, c.getOrThrow(NTConfiguredFeatures.SPHAGNUM_PATCH), onGround(RarityFilter.onAverageOnceEvery(2)));
        p(context, "plants", J_YUCCA_PLACED, c.getOrThrow(NTConfiguredFeatures.YUCCA_PATCH), onSurface(RarityFilter.onAverageOnceEvery(2)));
        p(context, "plants", C_HUCKLEBERRY_PLACED, c.getOrThrow(NTConfiguredFeatures.HUCKLEBERRY_PATCH), onSurface(RarityFilter.onAverageOnceEvery(2)));
        p(context, "plants", C_PLANTS_PLACED, c.getOrThrow(NTConfiguredFeatures.BOG_PLANTS_KEY), onSurface(CountPlacement.of(3)));
        p(context, "plants", C_TEA_PLACED, c.getOrThrow(NTConfiguredFeatures.BOG_TEA_KEY), onSurface(CountPlacement.of(2)));
        p(context, "plants", C_REEDS_PLACED, c.getOrThrow(NTConfiguredFeatures.SHORE_REEDS_KEY), onSurface(RarityFilter.onAverageOnceEvery(2)));
        p(context, "terrain", C_MOSS_PLACED, c.getOrThrow(NTConfiguredFeatures.FEN_MOSS), onGround(CountPlacement.of(4)));
        p(context, "terrain", C_HUMMOCK_PLACED, c.getOrThrow(NTConfiguredFeatures.BOG_HUMMOCK_KEY), onGround(RarityFilter.onAverageOnceEvery(2)));
        p(context, "terrain", C_BOG_POOL_PLACED, c.getOrThrow(NTConfiguredFeatures.MUSKEG_POOL_KEY), onGround(CountPlacement.of(2)));
        p(context, "terrain", C_FEN_POOL_PLACED, c.getOrThrow(NTConfiguredFeatures.FEN_POOL), onGround(CountPlacement.of(1)));
        p(context, "terrain", C_LOG_PLACED, c.getOrThrow(NTConfiguredFeatures.SUNKEN_LOG_CONFIGURED), onSurface(RarityFilter.onAverageOnceEvery(6)));
        NTPlacedFeatures.gate(null);
    }
}
