package net.candyperfumeboy.novamterram.worldgen.biome.features.mangrove;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.swamp.WetlandKit;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.patch;

/**
 * The Mangrove Swamp: vanilla's wall of mangroves is removed and replaced by sparse trees, stilt, leaner and thicket
 * mangroves (in vanilla's mangrove wood), clay beds and mud banks on the floor, mud shoals to walk on, reeds, lilies,
 * grass, ferns, flowers, a few mushrooms, Spanish moss and owl nests, with the swamp's own teal water colours.
 */
public final class MangroveSwampFeatures {
    private MangroveSwampFeatures() {}

    private static ResourceKey<ConfiguredFeature<?, ?>> ckey(String name) { return NTConfiguredFeatures.registerKey(name); }
    private static ResourceKey<PlacedFeature> pkey(String name) { return NTPlacedFeatures.registerKey(name); }

    public static final ResourceKey<PlacedFeature> MANGROVE_SHOAL = pkey("mangrove_shoal");
    public static final ResourceKey<PlacedFeature> MANGROVE_SPARSE = pkey("mangrove_sparse_trees");
    public static final ResourceKey<PlacedFeature> MANGROVE_TALL = pkey("mangrove_sparse_tall");
    public static final ResourceKey<PlacedFeature> MANGROVE_INKCAPS = pkey("mangrove_inkcaps");
    public static final ResourceKey<PlacedFeature> MANGROVE_MOSS = pkey("mangrove_spanish_moss");
    public static final ResourceKey<PlacedFeature> MANGROVE_REEDS = pkey("mangrove_reeds");
    public static final ResourceKey<PlacedFeature> MANGROVE_LILIES = pkey("mangrove_lilies");
    public static final ResourceKey<PlacedFeature> MANGROVE_GLOWCAPS = pkey("mangrove_glowcaps");
    public static final ResourceKey<PlacedFeature> MANGROVE_NIGHTSHADE = pkey("mangrove_nightshade");
    public static final ResourceKey<PlacedFeature> MANGROVE_CLAY = pkey("mangrove_clay_beds");
    public static final ResourceKey<PlacedFeature> MANGROVE_MUD = pkey("mangrove_mud_banks");
    public static final ResourceKey<PlacedFeature> MANGROVE_GRASS = pkey("mangrove_grass");
    public static final ResourceKey<PlacedFeature> MANGROVE_TALL_GRASS = pkey("mangrove_tall_grass");
    public static final ResourceKey<PlacedFeature> MANGROVE_FERNS = pkey("mangrove_ferns");
    public static final ResourceKey<PlacedFeature> MANGROVE_FLOWERS = pkey("mangrove_flowers");
    public static final ResourceKey<PlacedFeature> MANGROVE_STILT = pkey("mangrove_stilt_trees");
    public static final ResourceKey<PlacedFeature> MANGROVE_LEANER = pkey("mangrove_leaner_trees");
    public static final ResourceKey<PlacedFeature> MANGROVE_THICKET = pkey("mangrove_thicket_trees");
    public static final ResourceKey<PlacedFeature> MANGROVE_NESTS = pkey("mangrove_owl_nests");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_SHOAL_CONFIGURED = ckey("mangrove_shoal");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_CLAY_DISK = ckey("mangrove_clay_disk");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_GRASS_PATCH = ckey("mangrove_grass_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_TALL_GRASS_PATCH = ckey("mangrove_tall_grass_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_FERN_PATCH = ckey("mangrove_fern_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_FLOWER_PATCH = ckey("mangrove_flower_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_STILT_CONFIGURED = ckey("mangrove_stilt");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_LEANER_CONFIGURED = ckey("mangrove_leaner");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_THICKET_CONFIGURED = ckey("mangrove_thicket");
    private static final ResourceKey<BiomeModifier> MANGROVE_COLOURS = NTBiomeModifiers.registerKey("mangrove_colours");
    private static final ResourceKey<BiomeModifier> ADD_NESTS = NTBiomeModifiers.registerKey("owl_nests_mangrove");
    private static final ResourceKey<BiomeModifier> ADD_MANGROVE = NTBiomeModifiers.registerKey("mangrove_overhaul");
    private static final ResourceKey<BiomeModifier> REMOVE_MANGROVE = NTBiomeModifiers.registerKey("mangrove_overhaul_remove");
    private static final ResourceKey<BiomeModifier> ADD_CLAY = NTBiomeModifiers.registerKey("mangrove_clay_and_mud");
    private static final ResourceKey<BiomeModifier> ADD_SHOALS = NTBiomeModifiers.registerKey("mangrove_shoals");

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        NTConfiguredFeatures.register(context, MANGROVE_SHOAL_CONFIGURED, NTFeatures.MANGROVE_SHOAL.get(),
                net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE);
        // clay beds on the mangrove swamp's floor, under the shallows
        NTConfiguredFeatures.register(context, MANGROVE_CLAY_DISK, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.CLAY.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.MUD, Blocks.DIRT, Blocks.SAND, Blocks.GRAVEL)),
                UniformInt.of(2, 4), 1));
        NTConfiguredFeatures.register(context, MANGROVE_GRASS_PATCH, Feature.RANDOM_PATCH, patch(32, 6, 2, BlockStateProvider.simple(Blocks.SHORT_GRASS)));
        NTConfiguredFeatures.register(context, MANGROVE_TALL_GRASS_PATCH, Feature.RANDOM_PATCH, patch(20, 5, 2, BlockStateProvider.simple(Blocks.TALL_GRASS)));
        NTConfiguredFeatures.register(context, MANGROVE_FERN_PATCH, Feature.RANDOM_PATCH, patch(24, 5, 2,
                new net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider(
                        net.minecraft.util.random.SimpleWeightedRandomList.<BlockState>builder()
                                .add(Blocks.FERN.defaultBlockState(), 3).add(Blocks.LARGE_FERN.defaultBlockState(), 1))));
        NTConfiguredFeatures.register(context, MANGROVE_FLOWER_PATCH, Feature.FLOWER, patch(20, 5, 2,
                new net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider(
                        net.minecraft.util.random.SimpleWeightedRandomList.<BlockState>builder()
                                .add(Blocks.BLUE_ORCHID.defaultBlockState(), 3).add(NTBlocks.NIGHTSHADE.get().defaultBlockState(), 2)
                                .add(Blocks.ALLIUM.defaultBlockState(), 1).add(Blocks.BROWN_MUSHROOM.defaultBlockState(), 1))));
        // the mangrove swamp's own tree shapes, in vanilla's mangrove wood
        NTConfiguredFeatures.register(context, MANGROVE_STILT_CONFIGURED, NTFeatures.MANGROVE_STILT_TREE.get(),
                net.candyperfumeboy.novamterram.worldgen.tree.HandTreeConfiguration.of(Blocks.MANGROVE_LOG, Blocks.MANGROVE_LEAVES, 7, 3.2F, 0F));
        NTConfiguredFeatures.register(context, MANGROVE_LEANER_CONFIGURED, NTFeatures.MANGROVE_LEANER_TREE.get(),
                net.candyperfumeboy.novamterram.worldgen.tree.HandTreeConfiguration.of(Blocks.MANGROVE_LOG, Blocks.MANGROVE_LEAVES, 6, 3.0F, 0F));
        NTConfiguredFeatures.register(context, MANGROVE_THICKET_CONFIGURED, NTFeatures.MANGROVE_THICKET_TREE.get(),
                net.candyperfumeboy.novamterram.worldgen.tree.HandTreeConfiguration.of(Blocks.MANGROVE_LOG, Blocks.MANGROVE_LEAVES, 7, 2.8F, 0F));
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("trees");
        // the mangrove swamp: far fewer trees than vanilla's wall of them, in the swamp's own water only
        NTPlacedFeatures.register(context, MANGROVE_SPARSE, c.getOrThrow(net.minecraft.data.worldgen.features.TreeFeatures.MANGROVE), mangroves(CountPlacement.of(2)));
        NTPlacedFeatures.register(context, MANGROVE_TALL, c.getOrThrow(net.minecraft.data.worldgen.features.TreeFeatures.TALL_MANGROVE), mangroves(CountPlacement.of(6)));
        NTPlacedFeatures.register(context, MANGROVE_STILT, c.getOrThrow(MANGROVE_STILT_CONFIGURED), mangroves(CountPlacement.of(5)));
        NTPlacedFeatures.register(context, MANGROVE_LEANER, c.getOrThrow(MANGROVE_LEANER_CONFIGURED), mangroves(CountPlacement.of(4)));
        NTPlacedFeatures.register(context, MANGROVE_THICKET, c.getOrThrow(MANGROVE_THICKET_CONFIGURED), mangroves(CountPlacement.of(3)));
        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, MANGROVE_GRASS, c.getOrThrow(MANGROVE_GRASS_PATCH), NTPlacedFeatures.onSurface(CountPlacement.of(3)));
        NTPlacedFeatures.register(context, MANGROVE_TALL_GRASS, c.getOrThrow(MANGROVE_TALL_GRASS_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, MANGROVE_FERNS, c.getOrThrow(MANGROVE_FERN_PATCH), NTPlacedFeatures.onSurface(CountPlacement.of(2)));
        NTPlacedFeatures.register(context, MANGROVE_FLOWERS, c.getOrThrow(MANGROVE_FLOWER_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, MANGROVE_REEDS, c.getOrThrow(NTConfiguredFeatures.SHORE_REEDS_KEY), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, MANGROVE_LILIES, c.getOrThrow(NTConfiguredFeatures.CYPRESS_LILY_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, MANGROVE_GLOWCAPS, c.getOrThrow(WetlandKit.GLOWCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(5)));
        NTPlacedFeatures.register(context, MANGROVE_NIGHTSHADE, c.getOrThrow(WetlandKit.NIGHTSHADE_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(6)));
        NTPlacedFeatures.register(context, MANGROVE_INKCAPS, c.getOrThrow(WetlandKit.INKCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.register(context, MANGROVE_MOSS, c.getOrThrow(WetlandKit.MOSS_LIGHT), WetlandKit.mossAt(1));
        NTPlacedFeatures.gate("terrain");
        WetlandKit.registerNest(context, c, MANGROVE_NESTS, 10);
        NTPlacedFeatures.register(context, MANGROVE_SHOAL, c.getOrThrow(MANGROVE_SHOAL_CONFIGURED),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome()));
        NTPlacedFeatures.register(context, MANGROVE_CLAY, c.getOrThrow(MANGROVE_CLAY_DISK),
                List.of(CountPlacement.of(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome()));
        NTPlacedFeatures.register(context, MANGROVE_MUD, c.getOrThrow(WetlandKit.SWAMP_MUD_DISK),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID,
                        RandomOffsetPlacement.vertical(ConstantInt.of(-1)), BiomeFilter.biome()));
        NTPlacedFeatures.gate(null);
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        HolderSet<Biome> mangrove = HolderSet.direct(biomes.getOrThrow(Biomes.MANGROVE_SWAMP));
        context.register(ADD_NESTS, new BiomeModifiers.AddFeaturesBiomeModifier(mangrove,
                HolderSet.direct(features.getOrThrow(MANGROVE_NESTS)), GenerationStep.Decoration.TOP_LAYER_MODIFICATION));
        // out with vanilla's dense trees, in with sparse trees, mud shoals to walk on and a few mushrooms
        context.register(REMOVE_MANGROVE, new BiomeModifiers.RemoveFeaturesBiomeModifier(mangrove,
                HolderSet.direct(features.getOrThrow(ResourceKey.create(Registries.PLACED_FEATURE,
                        net.minecraft.resources.ResourceLocation.withDefaultNamespace("trees_mangrove")))),
                java.util.Set.of(GenerationStep.Decoration.VEGETAL_DECORATION)));
        context.register(ADD_MANGROVE, new BiomeModifiers.AddFeaturesBiomeModifier(mangrove,
                HolderSet.direct(List.of(features.getOrThrow(MANGROVE_SPARSE), features.getOrThrow(MANGROVE_TALL), features.getOrThrow(MANGROVE_STILT),
                        features.getOrThrow(MANGROVE_LEANER), features.getOrThrow(MANGROVE_THICKET),
                        features.getOrThrow(MANGROVE_INKCAPS), features.getOrThrow(MANGROVE_MOSS),
                        features.getOrThrow(MANGROVE_REEDS), features.getOrThrow(MANGROVE_LILIES), features.getOrThrow(MANGROVE_GLOWCAPS),
                        features.getOrThrow(MANGROVE_NIGHTSHADE), features.getOrThrow(MANGROVE_GRASS),
                        features.getOrThrow(MANGROVE_TALL_GRASS), features.getOrThrow(MANGROVE_FERNS), features.getOrThrow(MANGROVE_FLOWERS))),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(MANGROVE_COLOURS, new net.candyperfumeboy.novamterram.worldgen.NTBiomeModifierTypes.SwampLook(
                mangrove, 0x2F8F7C, 0x123A33, 0x6FA02E, 0x78A83A));
        context.register(ADD_CLAY, new BiomeModifiers.AddFeaturesBiomeModifier(mangrove,
                HolderSet.direct(List.of(features.getOrThrow(MANGROVE_CLAY), features.getOrThrow(MANGROVE_MUD))),
                GenerationStep.Decoration.UNDERGROUND_ORES));
        context.register(ADD_SHOALS, new BiomeModifiers.AddFeaturesBiomeModifier(mangrove,
                HolderSet.direct(features.getOrThrow(MANGROVE_SHOAL)), GenerationStep.Decoration.LOCAL_MODIFICATIONS));
    }

    /** Mangroves stand in the swamp's own shallow water, as in vanilla. */
    private static List<PlacementModifier> mangroves(PlacementModifier howMany) {
        return List.of(howMany, InSquarePlacement.spread(), net.minecraft.world.level.levelgen.placement.SurfaceWaterDepthFilter.forMaxDepth(5),
                PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, PlacementUtils.filteredByBlockSurvival(Blocks.MANGROVE_PROPAGULE), BiomeFilter.biome());
    }
}
