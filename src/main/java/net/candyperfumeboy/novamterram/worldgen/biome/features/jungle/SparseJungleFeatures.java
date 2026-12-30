package net.candyperfumeboy.novamterram.worldgen.biome.features.jungle;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedTrees;
import net.candyperfumeboy.novamterram.worldgen.tree.HandTreeConfiguration;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.DeltaFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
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

import java.util.List;

/**
 * Update 46: the Sparse Jungle, overhauled. A warm, open tropical woodland (dry-season teak and jungle trees with
 * room between them) mixed with flowering meadow (blooms, tall grass, ferns, bushes), a few small ponds and streams,
 * mossy boulders, patches of bare red-brown earth, and a very rare giant tree that you can see from far away.
 * The vanilla trees stay removed (see {@link SparseJungleJacarandaFeatures}, which still adds the jacarandas).
 * The colours are in data/minecraft/worldgen/biome/sparse_jungle.json. No karst: that belongs to the Karst Jungle.
 */
public final class SparseJungleFeatures {
    private SparseJungleFeatures() {}

    private static ResourceKey<ConfiguredFeature<?, ?>> cKey(String name) {
        return NTConfiguredFeatures.registerKey("sparse_jungle_" + name);
    }

    private static ResourceKey<PlacedFeature> pKey(String name) {
        return NTPlacedFeatures.registerKey("sparse_jungle_" + name + "_placed");
    }

    private static <FC extends net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration, F extends Feature<FC>>
    void configure(BootstrapContext<ConfiguredFeature<?, ?>> context, String name, F feature, FC config) {
        context.register(cKey(name), new ConfiguredFeature<>(feature, config));
    }

    private static HandTreeConfiguration hand(Block log, Block leaves, int height, float radius) {
        return HandTreeConfiguration.of(log, leaves, height, radius, 0F);
    }

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        Block log = Blocks.JUNGLE_LOG;
        Block leaves = Blocks.JUNGLE_LEAVES;
        configure(context, "emergent", NTFeatures.SJ_EMERGENT.get(), hand(log, leaves, 14, 4.5F));
        configure(context, "bent", NTFeatures.SJ_BENT.get(), hand(log, leaves, 9, 4.0F));
        configure(context, "thicket", NTFeatures.SJ_THICKET.get(), hand(log, leaves, 7, 3.4F));
        configure(context, "teak", NTFeatures.SJ_TEAK.get(), hand(NTBlocks.TEAK.log.get(), NTBlocks.TEAK.leaves.get(), 13, 5.0F));
        configure(context, "giant", NTFeatures.SJ_GIANT.get(), hand(log, leaves, 22, 7.5F));

        // Wildflowers and a few tall blooms, scattered over the grass
        SimpleWeightedRandomList.Builder<BlockState> blooms = SimpleWeightedRandomList.builder();
        blooms.add(Blocks.POPPY.defaultBlockState(), 3);
        blooms.add(Blocks.ORANGE_TULIP.defaultBlockState(), 3);
        blooms.add(Blocks.RED_TULIP.defaultBlockState(), 2);
        blooms.add(Blocks.CORNFLOWER.defaultBlockState(), 2);
        blooms.add(Blocks.ALLIUM.defaultBlockState(), 1);
        blooms.add(Blocks.PEONY.defaultBlockState(), 2);
        blooms.add(Blocks.LILAC.defaultBlockState(), 2);
        blooms.add(Blocks.ROSE_BUSH.defaultBlockState(), 1);
        configure(context, "blooms", Feature.RANDOM_PATCH, new RandomPatchConfiguration(40, 6, 2,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(blooms.build())))));

        // Bare red-brown earth showing through between the grass
        configure(context, "laterite", Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.COARSE_DIRT.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.GRASS_BLOCK, Blocks.DIRT)),
                UniformInt.of(2, 4), 1));

        // Small ponds in the hollows, and fallen jungle logs
        configure(context, "pool", NTFeatures.SEALED_POOL.get(), new DeltaFeatureConfiguration(
                Blocks.WATER.defaultBlockState(), Blocks.MUD.defaultBlockState(), UniformInt.of(3, 5), UniformInt.of(1, 2)));
        configure(context, "fallen_log", NTFeatures.DRY_FALLEN_LOG.get(), new BlockStateConfiguration(Blocks.JUNGLE_LOG.defaultBlockState()));
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        NTPlacedFeatures.gate("trees");
        NTPlacedFeatures.register(context, pKey("emergent"), configured.getOrThrow(cKey("emergent")),
                NTPlacedTrees.spacedTallDryGround(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, pKey("bent"), configured.getOrThrow(cKey("bent")),
                NTPlacedTrees.spacedTallDryGround(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, pKey("thicket"), configured.getOrThrow(cKey("thicket")),
                NTPlacedTrees.spacedDryGround(RarityFilter.onAverageOnceEvery(1)));
        NTPlacedFeatures.register(context, pKey("teak"), configured.getOrThrow(cKey("teak")),
                NTPlacedTrees.spacedTallDryGround(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, pKey("giant"), configured.getOrThrow(cKey("giant")),
                NTPlacedTrees.spacedTallDryGround(RarityFilter.onAverageOnceEvery(28)));
        NTPlacedFeatures.register(context, pKey("bush"), configured.getOrThrow(TreeFeatures.JUNGLE_BUSH),
                NTPlacedTrees.spacedDryGround(CountPlacement.of(1)));

        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, pKey("blooms"), configured.getOrThrow(cKey("blooms")),
                NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, pKey("tall_grass"), configured.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                NTPlacedFeatures.onSurface(CountPlacement.of(2)));
        NTPlacedFeatures.register(context, pKey("ferns"), configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(2)));

        NTPlacedFeatures.gate("terrain");
        NTPlacedFeatures.register(context, pKey("laterite"), configured.getOrThrow(cKey("laterite")),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, pKey("pool"), configured.getOrThrow(cKey("pool")),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(12)));
        NTPlacedFeatures.register(context, pKey("stream"), configured.getOrThrow(NTConfiguredFeatures.FOREST_STREAM),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(14)));
        NTPlacedFeatures.register(context, pKey("boulder"), configured.getOrThrow(NTConfiguredFeatures.MOSSY_COBBLESTONE_BOULDER),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(7)));
        NTPlacedFeatures.register(context, pKey("fallen_log"), configured.getOrThrow(cKey("fallen_log")),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(3)));
    }

    private static void add(BootstrapContext<BiomeModifier> context, HolderGetter<PlacedFeature> features, String name,
                            HolderSet<Biome> where, GenerationStep.Decoration step) {
        context.register(NTBiomeModifiers.registerKey("zzz_sparse_jungle_" + name), new BiomeModifiers.AddFeaturesBiomeModifier(
                where, HolderSet.direct(features.getOrThrow(pKey(name))), step));
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> f = context.lookup(Registries.PLACED_FEATURE);
        HolderSet<Biome> here = HolderSet.direct(biomes.getOrThrow(Biomes.SPARSE_JUNGLE));
        GenerationStep.Decoration vegetal = GenerationStep.Decoration.VEGETAL_DECORATION;

        // Earth and water first, so the plants and trees that follow grow on the finished ground
        add(context, f, "laterite", here, GenerationStep.Decoration.LOCAL_MODIFICATIONS);
        add(context, f, "pool", here, GenerationStep.Decoration.LAKES);
        add(context, f, "stream", here, GenerationStep.Decoration.LOCAL_MODIFICATIONS);
        add(context, f, "boulder", here, GenerationStep.Decoration.LOCAL_MODIFICATIONS);
        add(context, f, "fallen_log", here, GenerationStep.Decoration.LOCAL_MODIFICATIONS);
        for (String tree : new String[]{"emergent", "bent", "thicket", "teak", "giant", "bush", "blooms", "tall_grass", "ferns"}) {
            add(context, f, tree, here, vegetal);
        }
    }
}
