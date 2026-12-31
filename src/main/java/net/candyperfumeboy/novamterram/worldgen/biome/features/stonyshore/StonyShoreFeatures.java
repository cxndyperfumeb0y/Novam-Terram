package net.candyperfumeboy.novamterram.worldgen.biome.features.stonyshore;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.SpireConfiguration;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.DeltaFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.ground;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/**
 * Overhaul of the vanilla Stony Shore, added on top of everything vanilla already places: weathered sea stacks, wave-cut
 * plinths, needles and a rare sea arch standing in the shallows, skerries, a blowhole, tide pools, pebble beds, scree
 * boulders, driftwood, and wind-bent spruce and birch where the shore has soil. Every key is this biome's own
 * (prefix {@code stony_shore_}).
 */
public final class StonyShoreFeatures {
    private StonyShoreFeatures() {}

    private static ResourceKey<ConfiguredFeature<?, ?>> ckey(String n) { return NTConfiguredFeatures.registerKey("stony_shore_" + n); }
    private static ResourceKey<PlacedFeature> pkey(String n) { return NTPlacedFeatures.registerKey("stony_shore_" + n); }

    // ---- configured ----
    private static final ResourceKey<ConfiguredFeature<?, ?>> STACK_C = ckey("stack");
    private static final ResourceKey<ConfiguredFeature<?, ?>> TOWER_C = ckey("tower");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ARCH_C = ckey("arch");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ROCK_C = ckey("rock");
    private static final ResourceKey<ConfiguredFeature<?, ?>> COBBLE_C = ckey("cobble_rock");
    private static final ResourceKey<ConfiguredFeature<?, ?>> PEBBLES_C = ckey("pebbles");
    private static final ResourceKey<ConfiguredFeature<?, ?>> POOL_C = ckey("tide_pool");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SKERRY_C = ckey("skerry");
    private static final ResourceKey<ConfiguredFeature<?, ?>> PLINTH_C = ckey("plinth");
    private static final ResourceKey<ConfiguredFeature<?, ?>> NEEDLE_C = ckey("needle");
    private static final ResourceKey<ConfiguredFeature<?, ?>> BLOWHOLE_C = ckey("blowhole");
    private static final ResourceKey<ConfiguredFeature<?, ?>> THRIFT_C = ckey("thrift");
    private static final ResourceKey<ConfiguredFeature<?, ?>> HEATH_C = ckey("heath");
    private static final ResourceKey<ConfiguredFeature<?, ?>> WRACK_C = ckey("wrack");

    // ---- placed ----
    private static final ResourceKey<PlacedFeature> STACK = pkey("stack");
    private static final ResourceKey<PlacedFeature> TOWER = pkey("tower");
    private static final ResourceKey<PlacedFeature> ARCH = pkey("arch");
    private static final ResourceKey<PlacedFeature> ROCK = pkey("rock");
    private static final ResourceKey<PlacedFeature> COBBLE = pkey("cobble_rock");
    private static final ResourceKey<PlacedFeature> PEBBLES = pkey("pebbles");
    private static final ResourceKey<PlacedFeature> POOL = pkey("tide_pool");
    private static final ResourceKey<PlacedFeature> SKERRY = pkey("skerry");
    private static final ResourceKey<PlacedFeature> PLINTH = pkey("plinth");
    private static final ResourceKey<PlacedFeature> NEEDLE = pkey("needle");
    private static final ResourceKey<PlacedFeature> BLOWHOLE = pkey("blowhole");
    private static final ResourceKey<PlacedFeature> DRIFTWOOD = pkey("driftwood");
    private static final ResourceKey<PlacedFeature> MOSS = pkey("moss");
    private static final ResourceKey<PlacedFeature> SPRUCE = pkey("spruce");
    private static final ResourceKey<PlacedFeature> KRUMMHOLZ = pkey("krummholz");
    private static final ResourceKey<PlacedFeature> THRIFT = pkey("thrift");
    private static final ResourceKey<PlacedFeature> HEATH = pkey("heath");
    private static final ResourceKey<PlacedFeature> WRACK = pkey("wrack");

    // ---- biome modifiers ----
    private static final ResourceKey<BiomeModifier> ADD_ROCKS = NTBiomeModifiers.registerKey("stony_shore_rocks");
    private static final ResourceKey<BiomeModifier> ADD_WATER = NTBiomeModifiers.registerKey("stony_shore_water");
    private static final ResourceKey<BiomeModifier> ADD_PLANTS = NTBiomeModifiers.registerKey("stony_shore_plants");

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        // wave-worn stacks of stone, andesite and tuff, banded with the shore's pale chalk
        BlockStateProvider rock = mix(Blocks.STONE, 45, Blocks.ANDESITE, 25, Blocks.COBBLESTONE, 10, Blocks.TUFF, 12, Blocks.MOSSY_COBBLESTONE, 8);
        NTConfiguredFeatures.register(context, STACK_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(rock)
                .height(5, 12).radius(0.3F).taper(0.5F).lean(1).foundation(5).satellites(2).build());
        NTConfiguredFeatures.register(context, TOWER_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(rock)
                .band(Blocks.CALCITE.defaultBlockState(), 7, 2)
                .height(13, 22).radius(0.22F).taper(0.55F).lean(2).foundation(6).satellites(1).build());
        NTConfiguredFeatures.register(context, ARCH_C, NTFeatures.NATURAL_ARCH.get(), SpireConfiguration.builder(rock)
                .height(9, 13).radius(0.25F).foundation(6).build());
        // skerries, a wave-cut plinth with a flat cap, a banded needle and the blowhole
        NTConfiguredFeatures.register(context, SKERRY_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(rock)
                .height(2, 4).radius(0.55F).taper(0.4F).foundation(6).satellites(3).build());
        NTConfiguredFeatures.register(context, PLINTH_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(rock)
                .band(Blocks.CALCITE.defaultBlockState(), 5, 1)
                .height(6, 10).radius(0.25F).neck(0.3F).cap(2).foundation(5).build());
        NTConfiguredFeatures.register(context, NEEDLE_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(
                        mix(Blocks.TUFF, 55, Blocks.CALCITE, 20, Blocks.STONE, 25))
                .height(8, 15).radius(0.2F).taper(0.7F).lean(2).foundation(5).satellites(2).build());
        NTConfiguredFeatures.register(context, BLOWHOLE_C, NTFeatures.SHORE_BLOWHOLE.get(), NoneFeatureConfiguration.INSTANCE);
        // scree, pebbles and tide pools
        NTConfiguredFeatures.register(context, ROCK_C, Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.ANDESITE.defaultBlockState()));
        NTConfiguredFeatures.register(context, COBBLE_C, Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.COBBLESTONE.defaultBlockState()));
        NTConfiguredFeatures.register(context, PEBBLES_C, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.GRAVEL.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.STONE, Blocks.GRAVEL, Blocks.SAND, Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.ANDESITE, Blocks.COBBLESTONE)),
                UniformInt.of(3, 5), 1));
        NTConfiguredFeatures.register(context, POOL_C, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(Blocks.WATER.defaultBlockState(), Blocks.ANDESITE.defaultBlockState(), UniformInt.of(3, 5), UniformInt.of(1, 2)));
        // the shore's own plants
        NTConfiguredFeatures.register(context, THRIFT_C, Feature.RANDOM_PATCH, patch(30, 4, 2, states(
                Blocks.PINK_PETALS.defaultBlockState(), 4, Blocks.AZURE_BLUET.defaultBlockState(), 2,
                Blocks.OXEYE_DAISY.defaultBlockState(), 2, Blocks.FERN.defaultBlockState(), 2)));
        NTConfiguredFeatures.register(context, HEATH_C, Feature.RANDOM_PATCH, patch(36, 5, 2, states(
                NTBlocks.HEATHER.get().defaultBlockState(), 6, Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 3), 2,
                Blocks.FERN.defaultBlockState(), 2)));
        NTConfiguredFeatures.register(context, WRACK_C, Feature.RANDOM_PATCH, groundPatch(8, 3,
                BlockStateProvider.simple(Blocks.DRIED_KELP_BLOCK.defaultBlockState())));
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("terrain");
        // onGround looks at the sea floor, so the stacks and pools may stand in the shallows
        ground(context, c, STACK_C, STACK, RarityFilter.onAverageOnceEvery(7));
        ground(context, c, TOWER_C, TOWER, RarityFilter.onAverageOnceEvery(24));
        ground(context, c, ARCH_C, ARCH, RarityFilter.onAverageOnceEvery(100));
        ground(context, c, ROCK_C, ROCK, RarityFilter.onAverageOnceEvery(4));
        ground(context, c, COBBLE_C, COBBLE, RarityFilter.onAverageOnceEvery(5));
        ground(context, c, PEBBLES_C, PEBBLES, CountPlacement.of(2));
        ground(context, c, POOL_C, POOL, RarityFilter.onAverageOnceEvery(9));
        ground(context, c, NTConfiguredFeatures.SHORE_MOSS_KEY, MOSS, RarityFilter.onAverageOnceEvery(4));
        ground(context, c, SKERRY_C, SKERRY, RarityFilter.onAverageOnceEvery(7));
        ground(context, c, PLINTH_C, PLINTH, RarityFilter.onAverageOnceEvery(28));
        ground(context, c, NEEDLE_C, NEEDLE, RarityFilter.onAverageOnceEvery(22));
        ground(context, c, BLOWHOLE_C, BLOWHOLE, RarityFilter.onAverageOnceEvery(24));
        ground(context, c, NTConfiguredFeatures.FALLEN_SPRUCE_KEY, DRIFTWOOD, RarityFilter.onAverageOnceEvery(9));
        NTPlacedFeatures.gate("trees");
        NTPlacedFeatures.register(context, SPRUCE, c.getOrThrow(NTConfiguredFeatures.FROST_SPRUCE_KEY), spaced(RarityFilter.onAverageOnceEvery(12)));
        NTPlacedFeatures.register(context, KRUMMHOLZ, c.getOrThrow(NTConfiguredFeatures.KRUMMHOLZ_BIRCH_KEY), spaced(RarityFilter.onAverageOnceEvery(8)));
        NTPlacedFeatures.gate("plants");
        ground(context, c, THRIFT_C, THRIFT, RarityFilter.onAverageOnceEvery(3));
        ground(context, c, HEATH_C, HEATH, RarityFilter.onAverageOnceEvery(3));
        ground(context, c, WRACK_C, WRACK, RarityFilter.onAverageOnceEvery(3));
        NTPlacedFeatures.gate(null);
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        addFeatures(context, biomes, features, ADD_ROCKS, GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                STACK, TOWER, ARCH, ROCK, COBBLE, PEBBLES, SKERRY, PLINTH, NEEDLE, BLOWHOLE, DRIFTWOOD);
        addFeatures(context, biomes, features, ADD_WATER, GenerationStep.Decoration.LAKES, POOL);
        addFeatures(context, biomes, features, ADD_PLANTS, GenerationStep.Decoration.VEGETAL_DECORATION,
                MOSS, SPRUCE, KRUMMHOLZ, THRIFT, HEATH, WRACK);
    }

    @SafeVarargs
    private static void addFeatures(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features,
                                    ResourceKey<BiomeModifier> modifier, GenerationStep.Decoration step, ResourceKey<PlacedFeature>... list) {
        List<Holder<PlacedFeature>> holders = new ArrayList<>();
        for (ResourceKey<PlacedFeature> k : list) {
            holders.add(features.getOrThrow(k));
        }
        context.register(modifier, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.STONY_SHORE)), HolderSet.direct(holders), step));
    }

    /** A single block set only on top of something solid, so it never floats. */
    private static RandomPatchConfiguration groundPatch(int tries, int xz, BlockStateProvider blocks) {
        return new RandomPatchConfiguration(tries, xz, 1, PlacementUtils.filtered(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(blocks),
                BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE,
                        BlockPredicate.hasSturdyFace(new Vec3i(0, -1, 0), Direction.UP))));
    }

    private static BlockStateProvider mix(Object... pairs) {
        SimpleWeightedRandomList.Builder<BlockState> b = SimpleWeightedRandomList.builder();
        for (int i = 0; i < pairs.length; i += 2) {
            b.add(((Block) pairs[i]).defaultBlockState(), (Integer) pairs[i + 1]);
        }
        return new WeightedStateProvider(b);
    }

    private static BlockStateProvider states(Object... pairs) {
        SimpleWeightedRandomList.Builder<BlockState> b = SimpleWeightedRandomList.builder();
        for (int i = 0; i < pairs.length; i += 2) {
            b.add((BlockState) pairs[i], (Integer) pairs[i + 1]);
        }
        return new WeightedStateProvider(b);
    }
}
