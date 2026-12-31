package net.candyperfumeboy.novamterram.worldgen.biome.features.util;

import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedTrees;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BushFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.FancyTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.SurfaceWaterDepthFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onDryGround;

/**
 * The small builders every biome's feature class shares: weighted block mixes, random patches, shrubs, spaced tree placements
 * and the config-group gate. Each biome class pulls in only the ones it uses (static imports), so none of them carries its own copy.
 */
public final class BiomeFeatureKit {
    private BiomeFeatureKit() {}

    public static SimpleWeightedRandomList.Builder<BlockState> mix() {
        return SimpleWeightedRandomList.builder();
    }

    public static RandomPatchConfiguration patch(int tries, int xz, int y, SimpleWeightedRandomList.Builder<BlockState> blocks) {
        return new RandomPatchConfiguration(tries, xz, y, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(new WeightedStateProvider(blocks))));
    }

    /** As patch(), but each block needs air at its spot and a solid block under it: nothing ever hangs in the air or sits on water. */
    public static RandomPatchConfiguration groundedPatch(int tries, int xz, int y, SimpleWeightedRandomList.Builder<BlockState> blocks) {
        return new RandomPatchConfiguration(tries, xz, y, PlacementUtils.filtered(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(new WeightedStateProvider(blocks)),
                net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate.allOf(
                        net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate.ONLY_IN_AIR_PREDICATE,
                        net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate.solid(new net.minecraft.core.Vec3i(0, -1, 0)))));
    }

    public static BlockState s(Block block) {
        return block.defaultBlockState();
    }

    /** A random patch of single blocks from a block provider, placed only where the spot is empty. */
    public static RandomPatchConfiguration patch(int tries, int xz, int y, BlockStateProvider blocks) {
        return new RandomPatchConfiguration(tries, xz, y, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(blocks)));
    }

    /** A configured feature built on the spot (not registered), for placed features that own their one use of it. */
    public static <C extends FeatureConfiguration> Holder<ConfiguredFeature<?, ?>> inline(Feature<C> feature, C config) {
        return Holder.direct(new ConfiguredFeature<>(feature, config));
    }

    /** Registers a placed feature on the ground (any floor block) at the given rate. */
    public static void ground(BootstrapContext<PlacedFeature> context, HolderGetter<ConfiguredFeature<?, ?>> configured,
                              ResourceKey<ConfiguredFeature<?, ?>> feature, ResourceKey<PlacedFeature> key, PlacementModifier often) {
        NTPlacedFeatures.register(context, key, configured.getOrThrow(feature), NTPlacedFeatures.onGround(often));
    }

    /** A bushy one-log shrub (tinted vanilla leaves take the biome's foliage colour). */
    public static TreeConfiguration shrub(Block log, Block leaves) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(log), new StraightTrunkPlacer(1, 0, 0),
                BlockStateProvider.simple(leaves),
                new BushFoliagePlacer(ConstantInt.of(2), ConstantInt.of(1), 2),
                new TwoLayersFeatureSize(0, 0, 0)).build();
    }

    /** A broad, lone oak: a short heavy trunk and a wide round crown, one kind of leaf. */
    public static TreeConfiguration broadOak() {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_LOG), new FancyTrunkPlacer(4, 4, 0),
                BlockStateProvider.simple(Blocks.OAK_LEAVES),
                new FancyFoliagePlacer(ConstantInt.of(3), ConstantInt.of(4), 4),
                new TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4))).ignoreVines().build();
    }

    /** Dry ground with trees kept apart (same rules as the other tree placements). */
    public static List<PlacementModifier> spaced(PlacementModifier howOften) {
        List<PlacementModifier> all = new ArrayList<>(onDryGround(howOften));
        all.add(all.size() - 1, NTPlacedTrees.spaced());
        return all;
    }

    public static List<PlacementModifier> underwater(PlacementModifier howOften) {
        return List.of(howOften, InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome());
    }

    public static List<PlacementModifier> rocky(int rarity) {
        return List.of(RarityFilter.onAverageOnceEvery(rarity), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome());
    }

    public static BlockStateProvider weighted(Block a, int wa, Block b, int wb, Block c, int wc, Block d, int wd) {
        SimpleWeightedRandomList.Builder<BlockState> m = mix();
        m.add(s(a), wa);
        m.add(s(b), wb);
        m.add(s(c), wc);
        m.add(s(d), wd);
        return new WeightedStateProvider(m);
    }

    /** Registers a placed feature under its config group (trees, plants or landforms/water), so the config toggles apply. */
    public static void gate(String group, BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key,
                             net.minecraft.core.Holder<ConfiguredFeature<?, ?>> feature, List<PlacementModifier> modifiers) {
        NTPlacedFeatures.gate(group);
        NTPlacedFeatures.register(context, key, feature, modifiers);
    }

    /** Ground plants that grow under trees: any dry floor, found by the surface that ignores leaves. */
    public static List<PlacementModifier> underCanopy(PlacementModifier howOften) {
        return List.of(howOften, InSquarePlacement.spread(), SurfaceWaterDepthFilter.forMaxDepth(0),
                HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), BiomeFilter.biome());
    }

    @SafeVarargs
    public static HolderSet<Biome> biomeSet(HolderGetter<Biome> biomes, ResourceKey<Biome>... keys) {
        return HolderSet.direct(java.util.Arrays.stream(keys).map(biomes::getOrThrow).toList());
    }

    @SafeVarargs
    public static HolderSet<PlacedFeature> featureSet(HolderGetter<PlacedFeature> features, ResourceKey<PlacedFeature>... keys) {
        return HolderSet.direct(java.util.Arrays.stream(keys).map(features::getOrThrow).toList());
    }

    /** Registers a biome modifier that adds the given placed features to the given biomes at one generation step. */
    public static void addFeatures(BootstrapContext<BiomeModifier> context, ResourceKey<BiomeModifier> key,
                                   HolderSet<Biome> biomes, GenerationStep.Decoration step, HolderSet<PlacedFeature> features) {
        context.register(key, new BiomeModifiers.AddFeaturesBiomeModifier(biomes, features, step));
    }
}
