package net.candyperfumeboy.novamterram.worldgen.biome.features.karst;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.candyperfumeboy.novamterram.worldgen.tree.HandTreeConfiguration;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.CaveFeatures;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onGround;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onSurface;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/**
 * Update 63: the Karst Jungle as a Southeast Asian dipterocarp forest. The limestone towers, sinkholes, pools and boulders stay
 * (NTBiomeFactory.createKarstJungle); the trees are new: dead-straight branch-free dipterocarp columns with small crowns far
 * overhead, strangler figs (hollow lattice of roots, hanging aerial roots), an understory, palms, and a floor of ferns,
 * orchids, bromeliads and moss. Modifiers are named {@code zzz_karst_*}.
 */
public final class KarstJungleFeatures {
    private KarstJungleFeatures() {}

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
    public static final ResourceKey<PlacedFeature> K_ARCH_PLACED = NTPlacedFeatures.registerKey("newbiome_k_arch");
    public static final ResourceKey<PlacedFeature> K_PINNACLE_PLACED = NTPlacedFeatures.registerKey("newbiome_k_pinnacle");
    public static final ResourceKey<PlacedFeature> K_DRIPSTONE_PLACED = NTPlacedFeatures.registerKey("newbiome_k_dripstone");
    public static final ResourceKey<PlacedFeature> K_LARGE_DRIPSTONE_PLACED = NTPlacedFeatures.registerKey("newbiome_k_large_dripstone");
    public static final ResourceKey<PlacedFeature> K_LICHEN_PLACED = NTPlacedFeatures.registerKey("newbiome_k_glow_lichen");

    /** The mossy pools in the karst (their own names, kept from the old swamp class). */
    public static final ResourceKey<ConfiguredFeature<?, ?>> KARST_POOL = NTConfiguredFeatures.registerKey("karst_pool");
    public static final ResourceKey<PlacedFeature> KARST_POOLS = NTPlacedFeatures.registerKey("karst_pools");
    private static final ResourceKey<BiomeModifier> ADD_POOLS = NTBiomeModifiers.registerKey("karst_jungle_additions");

    private static ResourceKey<ConfiguredFeature<?, ?>> cKey(String name) {
        return NTConfiguredFeatures.registerKey("kj_" + name);
    }

    private static ResourceKey<PlacedFeature> pKey(String name) {
        return NTPlacedFeatures.registerKey("kj_" + name + "_placed");
    }

    private static <FC extends net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration, F extends Feature<FC>>
    void configure(BootstrapContext<ConfiguredFeature<?, ?>> context, String name, F feature, FC config) {
        context.register(cKey(name), new ConfiguredFeature<>(feature, config));
    }

    private static void disk(BootstrapContext<ConfiguredFeature<?, ?>> context, String name, net.minecraft.world.level.block.Block block,
                             List<net.minecraft.world.level.block.Block> on, int min, int max) {
        configure(context, name, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(block.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(on), UniformInt.of(min, max), 1));
    }

    private static void add(BootstrapContext<BiomeModifier> context, HolderGetter<PlacedFeature> features, String name,
                            HolderSet<Biome> where, GenerationStep.Decoration step) {
        context.register(NTBiomeModifiers.registerKey("zzz_karst_" + name), new BiomeModifiers.AddFeaturesBiomeModifier(
                where, HolderSet.direct(features.getOrThrow(pKey(name))), step));
    }

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        configure(context, "canopy", NTFeatures.CANOPY_TREE.get(), HandTreeConfiguration.of(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 14, 5.0F, 0F));
        configure(context, "column_jungle", NTFeatures.DIPT_COLUMN.get(), HandTreeConfiguration.of(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 22, 5.5F, 0F));
        configure(context, "column_teak", NTFeatures.DIPT_COLUMN.get(),
                HandTreeConfiguration.of(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 24, 5.0F, 0F));
        configure(context, "column_giant", NTFeatures.DIPT_COLUMN.get(),
                HandTreeConfiguration.of(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 30, 6.5F, 0F));
        // the karst's own shapes (update 126): slim towers, pagoda terraces, leaners, flat umbrellas and cloud-pruned trees, in existing woods
        configure(context, "tower", NTFeatures.KARST_TOWER_TREE.get(), HandTreeConfiguration.of(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 16, 3.5F, 0F));
        configure(context, "terrace", NTFeatures.KARST_TERRACE_TREE.get(), HandTreeConfiguration.of(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 14, 4.5F, 0F));
        configure(context, "leaner", NTFeatures.KARST_LEANER_TREE.get(), HandTreeConfiguration.of(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 11, 3.5F, 0F));
        configure(context, "umbrella", NTFeatures.KARST_UMBRELLA_TREE.get(), HandTreeConfiguration.of(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 13, 5.0F, 0F));
        configure(context, "cloud", NTFeatures.KARST_CLOUD_TREE.get(), HandTreeConfiguration.of(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 12, 3.8F, 0F));
        configure(context, "strangler", NTFeatures.DIPT_STRANGLER.get(),
                HandTreeConfiguration.of(Blocks.MANGROVE_LOG, Blocks.MANGROVE_LEAVES, 14, 5.5F, 0F));
        configure(context, "understory", NTFeatures.RF_UNDERSTORY.get(), HandTreeConfiguration.of(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 7, 2.6F, 0F));
        configure(context, "palm", NTFeatures.RF_PALM.get(), HandTreeConfiguration.of(Blocks.STRIPPED_JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 8, 2.0F, 0F));

        SimpleWeightedRandomList.Builder<BlockState> ferns = SimpleWeightedRandomList.builder();
        ferns.add(Blocks.FERN.defaultBlockState(), 5);
        ferns.add(Blocks.LARGE_FERN.defaultBlockState(), 5);
        configure(context, "ferns", Feature.RANDOM_PATCH, patch(44, 7, 3, ferns));

        SimpleWeightedRandomList.Builder<BlockState> blooms = SimpleWeightedRandomList.builder();
        blooms.add(NTBlocks.BROMELIAD.get().defaultBlockState(), 5);
        blooms.add(Blocks.BLUE_ORCHID.defaultBlockState(), 5);
        blooms.add(Blocks.ALLIUM.defaultBlockState(), 1);
        blooms.add(Blocks.PINK_TULIP.defaultBlockState(), 2);
        blooms.add(Blocks.AZALEA.defaultBlockState(), 3);
        configure(context, "blooms", Feature.RANDOM_PATCH, patch(24, 5, 2, blooms));

        NTConfiguredFeatures.register(context, KARST_POOL, NTFeatures.SURFACE_POOL.get(),
                new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.MOSS_BLOCK)));
        disk(context, "moss", Blocks.MOSS_BLOCK, List.of(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.PODZOL), 2, 4);
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("trees");
        NTPlacedFeatures.register(context, pKey("column_jungle"), configured.getOrThrow(cKey("column_jungle")), NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, pKey("column_teak"), configured.getOrThrow(cKey("column_teak")), NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(5)));
        NTPlacedFeatures.register(context, pKey("column_giant"), configured.getOrThrow(cKey("column_giant")), NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(14)));
        NTPlacedFeatures.register(context, pKey("strangler"), configured.getOrThrow(cKey("strangler")), NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(9)));
        NTPlacedFeatures.register(context, pKey("understory"), configured.getOrThrow(cKey("understory")), NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, pKey("palm"), configured.getOrThrow(cKey("palm")), NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(3)));
        for (String[] t : new String[][]{{"tower", "3"}, {"terrace", "6"}, {"leaner", "5"}, {"umbrella", "6"}, {"cloud", "5"}}) {
            NTPlacedFeatures.register(context, pKey(t[0]), configured.getOrThrow(cKey(t[0])), NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(Integer.parseInt(t[1]))));
        }
        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, pKey("ferns"), configured.getOrThrow(cKey("ferns")), NTPlacedFeatures.onGround(CountPlacement.of(2)));
        NTPlacedFeatures.register(context, pKey("blooms"), configured.getOrThrow(cKey("blooms")), NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.gate("terrain");
        NTPlacedFeatures.register(context, pKey("moss"), configured.getOrThrow(cKey("moss")), NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, KARST_POOLS, configured.getOrThrow(KARST_POOL),
                List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> f = context.lookup(Registries.PLACED_FEATURE);
        HolderSet<Biome> karst = HolderSet.direct(biomes.getOrThrow(NTBiomes.KARST_JUNGLE));
        context.register(ADD_POOLS, new BiomeModifiers.AddFeaturesBiomeModifier(karst,
                HolderSet.direct(f.getOrThrow(KARST_POOLS)), GenerationStep.Decoration.LAKES));
        // ground plants before the trees (LOCAL_MODIFICATIONS), so they sit on the real ground
        for (String name : new String[]{"moss", "ferns", "blooms"}) {
            add(context, f, name, karst, GenerationStep.Decoration.LOCAL_MODIFICATIONS);
        }
        for (String name : new String[]{"column_jungle", "column_teak", "column_giant", "strangler", "understory", "palm", "tower", "terrace", "leaner", "umbrella", "cloud"}) {
            add(context, f, name, karst, GenerationStep.Decoration.VEGETAL_DECORATION);
        }
    }

    public static void placedScenery(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        // vanilla jungle trees thinned out to make room for the karst-shaped trees
        gate("trees", context, K_JUNGLE_PLACED, configured.getOrThrow(TreeFeatures.JUNGLE_TREE_NO_VINE), spaced(CountPlacement.of(UniformInt.of(1, 2))));
        gate("trees", context, K_TOWER_PLACED, configured.getOrThrow(NTConfiguredFeatures.KARST_TOWER_KEY), spaced(CountPlacement.of(UniformInt.of(1, 3))));
        gate("trees", context, K_TERRACE_PLACED, configured.getOrThrow(NTConfiguredFeatures.KARST_TERRACE_KEY), spaced(RarityFilter.onAverageOnceEvery(2)));
        gate("trees", context, K_LEANER_PLACED, configured.getOrThrow(NTConfiguredFeatures.KARST_LEANER_KEY), spaced(CountPlacement.of(UniformInt.of(1, 2))));
        gate("trees", context, K_MEGA_PLACED, configured.getOrThrow(TreeFeatures.MEGA_JUNGLE_TREE), spaced(RarityFilter.onAverageOnceEvery(4)));
        gate("trees", context, K_BUSH_PLACED, configured.getOrThrow(TreeFeatures.JUNGLE_BUSH), spaced(CountPlacement.of(2)));
        gate("trees", context, K_TEAK_PLACED, configured.getOrThrow(cKey("canopy")), spaced(RarityFilter.onAverageOnceEvery(3)));
        gate("trees", context, K_TREE_FERN_PLACED, configured.getOrThrow(NTConfiguredFeatures.CLOUD_TREE_FERN_KEY), spaced(CountPlacement.of(1)));
        gate("plants", context, K_FERNS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN), onSurface(CountPlacement.of(3)));
        gate("plants", context, K_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS), onSurface(CountPlacement.of(2)));
        gate("plants", context, K_BAMBOO_PLACED, configured.getOrThrow(VegetationFeatures.BAMBOO_SOME_PODZOL), onGround(RarityFilter.onAverageOnceEvery(3)));
        gate("plants", context, K_UNDERGROWTH_PLACED, configured.getOrThrow(NTConfiguredFeatures.CLOUD_UNDERGROWTH_KEY), onSurface(RarityFilter.onAverageOnceEvery(2)));
        gate("plants", context, K_VINES_PLACED, configured.getOrThrow(NTConfiguredFeatures.CANOPY_VINES), onSurface(CountPlacement.of(2)));
        gate("terrain", context, K_SINKHOLE_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_SINKHOLE), onGround(RarityFilter.onAverageOnceEvery(14)));
        gate("terrain", context, K_POOL_PLACED, configured.getOrThrow(NTConfiguredFeatures.CLOUD_POOL_KEY), onGround(RarityFilter.onAverageOnceEvery(10)));
        gate("terrain", context, K_BOULDER_PLACED, configured.getOrThrow(NTConfiguredFeatures.CALCITE_BOULDER), onGround(RarityFilter.onAverageOnceEvery(5)));
        gate("terrain", context, K_MOSSY_PLACED, configured.getOrThrow(NTConfiguredFeatures.MOSSY_COBBLESTONE_BOULDER), onGround(RarityFilter.onAverageOnceEvery(9)));
        List<PlacementModifier> underground = List.of(CountPlacement.of(UniformInt.of(30, 60)), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(20), VerticalAnchor.absolute(140)), BiomeFilter.biome());
        gate("terrain", context, K_ARCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.KARST_ARCH_KEY), onGround(RarityFilter.onAverageOnceEvery(28)));
        gate("terrain", context, K_PINNACLE_PLACED, configured.getOrThrow(NTConfiguredFeatures.KARST_PINNACLE_KEY), onGround(RarityFilter.onAverageOnceEvery(10)));
        gate("terrain", context, K_DRIPSTONE_PLACED, configured.getOrThrow(CaveFeatures.DRIPSTONE_CLUSTER), underground);
        gate("terrain", context, K_LARGE_DRIPSTONE_PLACED, configured.getOrThrow(CaveFeatures.LARGE_DRIPSTONE),
                List.of(CountPlacement.of(UniformInt.of(10, 24)), InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(20), VerticalAnchor.absolute(140)), BiomeFilter.biome()));
        gate("terrain", context, K_LICHEN_PLACED, configured.getOrThrow(CaveFeatures.GLOW_LICHEN),
                List.of(CountPlacement.of(UniformInt.of(40, 80)), InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(20), VerticalAnchor.absolute(140)), BiomeFilter.biome()));
        NTPlacedFeatures.gate(null);
    }
}
