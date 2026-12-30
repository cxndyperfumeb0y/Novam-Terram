package net.candyperfumeboy.novamterram.worldgen.biome.features.mire;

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
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/**
 * The Mirror Mire: flooded flat ground with low mud humps, frost, pale drowned aspen snags and silver aspens, frost spruces,
 * frost-flowers, blue mushrooms, inkcaps and glowcaps among the pools.
 */
public final class MirrorMireFeatures {
    private MirrorMireFeatures() {}

    private static ResourceKey<ConfiguredFeature<?, ?>> ckey(String name) { return NTConfiguredFeatures.registerKey(name); }
    private static ResourceKey<PlacedFeature> pkey(String name) { return NTPlacedFeatures.registerKey(name); }

    public static final ResourceKey<PlacedFeature> MIRE_POOLS = pkey("mirror_mire_pools");
    public static final ResourceKey<PlacedFeature> MIRE_INKCAPS = pkey("mirror_mire_inkcaps");
    public static final ResourceKey<PlacedFeature> MIRE_GLOWCAPS = pkey("mirror_mire_glowcaps");
    public static final ResourceKey<PlacedFeature> MIRE_ASPEN = pkey("mirror_mire_aspen");
    public static final ResourceKey<PlacedFeature> MIRE_SNAG = pkey("mirror_mire_snag");
    public static final ResourceKey<PlacedFeature> MIRE_SPRUCE = pkey("mirror_mire_frost_spruce");
    public static final ResourceKey<PlacedFeature> MIRE_BLUE_SHROOMS = pkey("mirror_mire_blue_mushrooms");
    public static final ResourceKey<PlacedFeature> MIRE_BLOOMS = pkey("mirror_mire_blooms");
    public static final ResourceKey<PlacedFeature> MIRE_HUMMOCKS = pkey("mirror_mire_hummocks");
    public static final ResourceKey<PlacedFeature> MIRE_FROST = pkey("mirror_mire_frost");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIRE_SNAG_CONFIGURED = ckey("mirror_mire_aspen_snag");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIRE_BLOOM_PATCH = ckey("mirror_mire_blooms");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIRE_HUMMOCK = ckey("mirror_mire_hummock");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIRE_FROST_CONFIGURED = ckey("mirror_mire_frost");
    private static final ResourceKey<BiomeModifier> ADD_MIRE = NTBiomeModifiers.registerKey("mirror_mire_additions");
    private static final ResourceKey<BiomeModifier> ADD_PLANTS = NTBiomeModifiers.registerKey("mirror_mire_mushrooms");

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        // the Mirror Mire: a few pale, drowned aspen snags, frost-flowers and humps of old snow among the pools
        NTConfiguredFeatures.register(context, MIRE_SNAG_CONFIGURED, NTFeatures.BOG_SNAG.get(),
                net.candyperfumeboy.novamterram.worldgen.tree.HandTreeConfiguration.of(NTBlocks.ASPEN.log.get(), NTBlocks.ASPEN.leaves.get(), 6, 1.8F, 0F));
        NTConfiguredFeatures.register(context, MIRE_BLOOM_PATCH, Feature.FLOWER, patch(30, 5, 2,
                new net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider(
                        net.minecraft.util.random.SimpleWeightedRandomList.<BlockState>builder()
                                .add(NTBlocks.FROSTBELL.get().defaultBlockState(), 4).add(NTBlocks.GLACIER_LILY.get().defaultBlockState(), 3)
                                .add(Blocks.BLUE_ORCHID.defaultBlockState(), 2).add(Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), 2))));
        // the mire is flooded flat ground, so its dry spots are low humps of mud that just break the surface (trees and flowers root there)
        NTConfiguredFeatures.register(context, MIRE_HUMMOCK, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.MUD.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.MUD, Blocks.COARSE_DIRT, Blocks.WATER, Blocks.GRAVEL, Blocks.CLAY)),
                UniformInt.of(2, 4), 1));
        NTConfiguredFeatures.register(context, MIRE_FROST_CONFIGURED, NTFeatures.MIRE_FROST.get(),
                net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE);
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("terrain");
        NTPlacedFeatures.register(context, MIRE_POOLS, c.getOrThrow(WetlandKit.SWAMP_POOL),
                List.of(RarityFilter.onAverageOnceEvery(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));
        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, MIRE_BLUE_SHROOMS, c.getOrThrow(NTConfiguredFeatures.BLUE_MUSHROOM_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, MIRE_BLOOMS, c.getOrThrow(MIRE_BLOOM_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, MIRE_INKCAPS, c.getOrThrow(WetlandKit.INKCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(5)));
        NTPlacedFeatures.register(context, MIRE_GLOWCAPS, c.getOrThrow(WetlandKit.GLOWCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.gate("trees");
        NTPlacedFeatures.register(context, MIRE_ASPEN, c.getOrThrow(NTConfiguredFeatures.SILVER_ASPEN_KEY), spaced(RarityFilter.onAverageOnceEvery(6)));
        NTPlacedFeatures.register(context, MIRE_SNAG, c.getOrThrow(MIRE_SNAG_CONFIGURED), spaced(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, MIRE_SPRUCE, c.getOrThrow(NTConfiguredFeatures.FROST_SPRUCE_KEY), spaced(RarityFilter.onAverageOnceEvery(8)));
        NTPlacedFeatures.gate("terrain");
        NTPlacedFeatures.register(context, MIRE_HUMMOCKS, c.getOrThrow(MIRE_HUMMOCK),
                List.of(CountPlacement.of(4), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, RandomOffsetPlacement.vertical(ConstantInt.of(-1)), BiomeFilter.biome()));
        NTPlacedFeatures.register(context, MIRE_FROST, c.getOrThrow(MIRE_FROST_CONFIGURED),
                List.of(CountPlacement.of(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));
        NTPlacedFeatures.gate(null);
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        HolderSet<Biome> mire = HolderSet.direct(biomes.getOrThrow(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.MIRROR_MIRE));
        // the mud humps and frost go down first (lakes), the rest with the plants
        context.register(ADD_MIRE, new BiomeModifiers.AddFeaturesBiomeModifier(mire,
                HolderSet.direct(List.of(features.getOrThrow(MIRE_HUMMOCKS), features.getOrThrow(MIRE_FROST))), GenerationStep.Decoration.LAKES));
        context.register(ADD_PLANTS, new BiomeModifiers.AddFeaturesBiomeModifier(mire,
                HolderSet.direct(List.of(features.getOrThrow(MIRE_BLOOMS), features.getOrThrow(MIRE_ASPEN), features.getOrThrow(MIRE_SNAG),
                        features.getOrThrow(MIRE_SPRUCE), features.getOrThrow(MIRE_BLUE_SHROOMS), features.getOrThrow(MIRE_INKCAPS), features.getOrThrow(MIRE_GLOWCAPS))),
                GenerationStep.Decoration.VEGETAL_DECORATION));
    }
}
