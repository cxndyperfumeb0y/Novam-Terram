package net.candyperfumeboy.novamterram.worldgen.biome.features;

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
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.NoiseThresholdCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.List;

/**
 * Formerly the Misty Rainforest's features (removed in update 78); now only the Sitka spruce and hemlock sapling trees.
 */
public final class MistyOverhaul {
    private MistyOverhaul() {}

    private static ResourceKey<ConfiguredFeature<?, ?>> cKey(String name) {
        return NTConfiguredFeatures.registerKey("misty_" + name);
    }

    private static ResourceKey<PlacedFeature> pKey(String name) {
        return NTPlacedFeatures.registerKey("misty_" + name + "_placed");
    }

    private static <FC extends net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration, F extends Feature<FC>>
    void configure(BootstrapContext<ConfiguredFeature<?, ?>> context, String name, F feature, FC config) {
        context.register(cKey(name), new ConfiguredFeature<>(feature, config));
    }

    private static RandomPatchConfiguration patch(int tries, int xz, int y, SimpleWeightedRandomList.Builder<BlockState> blocks) {
        return new RandomPatchConfiguration(tries, xz, y,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(blocks.build()))));
    }

    private static void disk(BootstrapContext<ConfiguredFeature<?, ?>> context, String name, net.minecraft.world.level.block.Block block,
                             List<net.minecraft.world.level.block.Block> on, int min, int max) {
        configure(context, name, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(block.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(on), UniformInt.of(min, max), 1));
    }

    private static void add(BootstrapContext<BiomeModifier> context, HolderGetter<PlacedFeature> features, String name,
                            HolderSet<Biome> where, GenerationStep.Decoration step) {
        context.register(NTBiomeModifiers.registerKey("zzz_misty_" + name), new BiomeModifiers.AddFeaturesBiomeModifier(
                where, HolderSet.direct(features.getOrThrow(pKey(name))), step));
    }

    /** Everything the Misty Rainforest had is gone (updates 78-79); kept as an empty stub so nothing else needs to change. */
    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context) {
    }
}
