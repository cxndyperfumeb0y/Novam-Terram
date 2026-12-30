package net.candyperfumeboy.novamterram.worldgen.biome.features.swamp;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.plant.SpanishMossFeature;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.patch;

/**
 * What the wetland biomes share: the configured shapes of Spanish moss, inkcaps, deathcaps, the witch's flowers, glowcaps,
 * shallow pools, mud flats and the owl's nest, plus the moss and nest placements. Every biome's own class (SwampFeatures,
 * MangroveSwampFeatures, CypressBayouFeatures, MirrorMireFeatures, CypressFenFeatures) makes its own placed features from these,
 * with its own names, so no feature order can clash.
 */
public final class WetlandKit {
    private WetlandKit() {}

    private static ResourceKey<ConfiguredFeature<?, ?>> ckey(String name) { return NTConfiguredFeatures.registerKey(name); }

    public static final ResourceKey<ConfiguredFeature<?, ?>> MOSS_HEAVY = ckey("spanish_moss_heavy");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOSS_LIGHT = ckey("spanish_moss_light");
    public static final ResourceKey<ConfiguredFeature<?, ?>> INKCAP_PATCH = ckey("inkcap_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DEATHCAP_PATCH = ckey("deathcap_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIG_INKCAP = ckey("big_inkcap");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIG_DEATHCAP = ckey("big_deathcap");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SWAMP_MUD_DISK = ckey("swamp_mud_disk");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NIGHTSHADE_PATCH = ckey("nightshade_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BELLADONNA_PATCH = ckey("belladonna_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLOWCAP_PATCH = ckey("swamp_glowcap_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SWAMP_POOL = ckey("swamp_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OWL_NEST_CONFIGURED = ckey("owl_nest");

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        // Spanish moss: a lot of it in the bayou, a little in the swamp
        NTConfiguredFeatures.register(context, MOSS_HEAVY, NTFeatures.SPANISH_MOSS.get(), new SpanishMossFeature.Config(12, 6, 2, 4, 0.12F));
        NTConfiguredFeatures.register(context, MOSS_LIGHT, NTFeatures.SPANISH_MOSS.get(), new SpanishMossFeature.Config(6, 5, 1, 3, 0.08F));
        NTConfiguredFeatures.register(context, INKCAP_PATCH, Feature.RANDOM_PATCH, patch(16, 4, 2, BlockStateProvider.simple(NTBlocks.INKCAP.get())));
        NTConfiguredFeatures.register(context, DEATHCAP_PATCH, Feature.RANDOM_PATCH, patch(14, 4, 2, BlockStateProvider.simple(NTBlocks.DEATHCAP.get())));
        // The giant ones use the vanilla huge-mushroom shapes: a flat spreading cap (inkcap) and a dome (deathcap)
        NTConfiguredFeatures.register(context, BIG_INKCAP, Feature.HUGE_BROWN_MUSHROOM,
                new HugeMushroomFeatureConfiguration(BlockStateProvider.simple(cap(NTBlocks.INKCAP_BLOCK.get(), true)), stem(), 3));
        NTConfiguredFeatures.register(context, BIG_DEATHCAP, Feature.HUGE_RED_MUSHROOM,
                new HugeMushroomFeatureConfiguration(BlockStateProvider.simple(cap(NTBlocks.DEATHCAP_BLOCK.get(), true)), stem(), 2));
        // The witch's flowers
        NTConfiguredFeatures.register(context, NIGHTSHADE_PATCH, Feature.RANDOM_PATCH, patch(14, 4, 2, BlockStateProvider.simple(NTBlocks.NIGHTSHADE.get())));
        NTConfiguredFeatures.register(context, BELLADONNA_PATCH, Feature.RANDOM_PATCH, patch(8, 3, 2, BlockStateProvider.simple(NTBlocks.BELLADONNA.get())));
        NTConfiguredFeatures.register(context, GLOWCAP_PATCH, Feature.RANDOM_PATCH, patch(10, 3, 2, BlockStateProvider.simple(NTBlocks.GLOWCAP.get())));
        // shallow dark pools, so the swamps sit wetter and lower
        NTConfiguredFeatures.register(context, SWAMP_POOL, NTFeatures.SURFACE_POOL.get(),
                new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.MUD)));
        // an owl's twig nest, set on top of a tree crown
        NTConfiguredFeatures.register(context, OWL_NEST_CONFIGURED, Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(NTBlocks.OWL_NEST.get())));
        // Mud flats: dark wet mud where the cool swamp's ground is lowest
        NTConfiguredFeatures.register(context, SWAMP_MUD_DISK, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.MUD.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.COARSE_DIRT)),
                UniformInt.of(2, 4), 1));
    }

    private static BlockState cap(net.minecraft.world.level.block.Block block, boolean top) {
        return block.defaultBlockState().setValue(HugeMushroomBlock.DOWN, false).setValue(HugeMushroomBlock.UP, top);
    }

    private static BlockStateProvider stem() {
        return BlockStateProvider.simple(Blocks.MUSHROOM_STEM.defaultBlockState()
                .setValue(HugeMushroomBlock.UP, false).setValue(HugeMushroomBlock.DOWN, false));
    }

    /** An owl's nest on top of a tree crown: placed where the first free air block sits directly over leaves. */
    public static void registerNest(BootstrapContext<PlacedFeature> context, HolderGetter<ConfiguredFeature<?, ?>> c,
                                     ResourceKey<PlacedFeature> key, int rarity) {
        NTPlacedFeatures.register(context, key, c.getOrThrow(OWL_NEST_CONFIGURED), List.of(
                RarityFilter.onAverageOnceEvery(rarity), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP,
                net.minecraft.world.level.levelgen.placement.BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                        BlockPredicate.ONLY_IN_AIR_PREDICATE,
                        BlockPredicate.matchesTag(new net.minecraft.core.Vec3i(0, -1, 0), net.minecraft.tags.BlockTags.LEAVES))),
                BiomeFilter.biome()));
    }

    /** Spanish moss starts from the ground the trees stand on (the world-gen surface), because it looks up for the leaves. */
    public static List<PlacementModifier> mossAt(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome());
    }
}
