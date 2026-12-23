package net.candyperfumeboy.novamterram.worldgen.biome.features;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.custom.FruitBushBlock;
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
import net.minecraft.world.level.levelgen.placement.NoiseThresholdCountPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.List;

/**
 * Update 53: the regular Jungle, enhanced and added to. Vanilla's trees, vines, bamboo, melons and cocoa all stay exactly
 * as they are; this layer puts on top of them: a few ancient emergent trees (kapoks) and tall emergent trees that rise
 * above the canopy (the same hand-built trees the Sparse Jungle uses), a richer floor (large ferns, bushes, tropical
 * blooms, podzol and moss patches), ponds, streams, mossy boulders and fallen logs, and mossy standing stones and
 * clefts from {@link Landmarks}. The Bamboo Jungle gets the floor features only. Colours: only the water changes
 * (data/minecraft/worldgen/biome/jungle.json), grass and foliage keep vanilla's.
 */
public final class JungleOverhaul {
    private JungleOverhaul() {}

    private static ResourceKey<ConfiguredFeature<?, ?>> cKey(String name) {
        return NTConfiguredFeatures.registerKey("jungle_" + name);
    }

    private static ResourceKey<PlacedFeature> pKey(String name) {
        return NTPlacedFeatures.registerKey("jungle_" + name + "_placed");
    }

    private static <FC extends net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration, F extends Feature<FC>>
    void configure(BootstrapContext<ConfiguredFeature<?, ?>> context, String name, F feature, FC config) {
        context.register(cKey(name), new ConfiguredFeature<>(feature, config));
    }

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        Block log = Blocks.JUNGLE_LOG;
        Block leaves = Blocks.JUNGLE_LEAVES;
        // The kapok: a rare two-block trunk on arching roots with a crown far above the canopy
        configure(context, "kapok", NTFeatures.SJ_GIANT.get(), HandTreeConfiguration.of(log, leaves, 30, 9.5F, 0F));
        // Banana clumps: a pseudo-stem with arching leaves and a hanging bunch that ripens
        configure(context, "banana", NTFeatures.BANANA_TREE.get(),
                HandTreeConfiguration.of(NTBlocks.BANANA_STEM.get(), NTBlocks.BANANA_LEAVES.get(), 5, 4F, 0F));
        // Tall emergent trees that clear the canopy
        configure(context, "emergent", NTFeatures.SJ_EMERGENT.get(), HandTreeConfiguration.of(log, leaves, 21, 5.5F, 0F));

        // Tropical blooms in the clearings
        SimpleWeightedRandomList.Builder<BlockState> blooms = SimpleWeightedRandomList.builder();
        blooms.add(Blocks.BLUE_ORCHID.defaultBlockState(), 3);
        blooms.add(Blocks.ORANGE_TULIP.defaultBlockState(), 3);
        blooms.add(Blocks.RED_TULIP.defaultBlockState(), 2);
        blooms.add(Blocks.PINK_TULIP.defaultBlockState(), 2);
        blooms.add(Blocks.PEONY.defaultBlockState(), 3);
        blooms.add(Blocks.LILAC.defaultBlockState(), 2);
        blooms.add(Blocks.ROSE_BUSH.defaultBlockState(), 2);
        configure(context, "blooms", Feature.RANDOM_PATCH, new RandomPatchConfiguration(36, 6, 2,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(blooms.build())))));

        // Forest floor: leaf-litter podzol and moss
        configure(context, "podzol", Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.PODZOL.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.GRASS_BLOCK, Blocks.DIRT)),
                UniformInt.of(2, 4), 1));
        configure(context, "moss", Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.MOSS_BLOCK.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.PODZOL)),
                UniformInt.of(2, 3), 1));

        // Wild tropical fruit: ripe or nearly ripe plants in small clumps
        SimpleWeightedRandomList.Builder<BlockState> fruit = SimpleWeightedRandomList.builder();
        for (Block plant : new Block[]{NTBlocks.PINEAPPLE_PLANT.get(), NTBlocks.BANANA_PLANT.get(),
                NTBlocks.PAPAYA_PLANT.get(), NTBlocks.PASSION_FRUIT_VINE.get()}) {
            fruit.add(plant.defaultBlockState().setValue(FruitBushBlock.AGE, 3), 3);
            fruit.add(plant.defaultBlockState().setValue(FruitBushBlock.AGE, 2), 2);
        }
        configure(context, "fruit", Feature.RANDOM_PATCH, new RandomPatchConfiguration(7, 4, 2,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(fruit.build())))));

        // Ponds in the hollows, and fallen jungle logs
        configure(context, "pool", NTFeatures.SEALED_POOL.get(), new DeltaFeatureConfiguration(
                Blocks.WATER.defaultBlockState(), Blocks.MUD.defaultBlockState(), UniformInt.of(3, 5), UniformInt.of(1, 2)));
        configure(context, "fallen_log", NTFeatures.DRY_FALLEN_LOG.get(), new BlockStateConfiguration(Blocks.JUNGLE_LOG.defaultBlockState()));
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        // The jungle canopy is dense, so these use plain ground placement (no spacing filter, which would reject almost every spot)
        NTPlacedFeatures.gate("trees");
        NTPlacedFeatures.register(context, pKey("kapok"), configured.getOrThrow(cKey("kapok")),
                NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(14)));
        NTPlacedFeatures.register(context, pKey("emergent"), configured.getOrThrow(cKey("emergent")),
                NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, pKey("banana"), configured.getOrThrow(cKey("banana")),
                NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(4)));
        // Rare jacarandas flowering among the jungle trees
        NTPlacedFeatures.register(context, pKey("jacaranda"), configured.getOrThrow(NTConfiguredFeatures.JACARANDA_TREE_KEY),
                NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(10)));
        NTPlacedFeatures.register(context, pKey("bush"), configured.getOrThrow(TreeFeatures.JUNGLE_BUSH),
                // The vanilla jungle's oak shrubs were taken out of its tree mix (data/minecraft/.../trees_jungle.json) and come back
                // here, but not everywhere: in the broad patches where the biome noise is high there are none, which leaves a
                // clearing between the big trees.
                NTPlacedFeatures.onDryGround(NoiseThresholdCountPlacement.of(0.3D, 22, 0)));

        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, pKey("blooms"), configured.getOrThrow(cKey("blooms")),
                NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, pKey("fruit"), configured.getOrThrow(cKey("fruit")),
                NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.register(context, pKey("ferns"), configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                NTPlacedFeatures.onSurface(CountPlacement.of(2)));

        NTPlacedFeatures.gate("terrain");
        NTPlacedFeatures.register(context, pKey("podzol"), configured.getOrThrow(cKey("podzol")),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, pKey("moss"), configured.getOrThrow(cKey("moss")),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.register(context, pKey("pool"), configured.getOrThrow(cKey("pool")),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(10)));
        NTPlacedFeatures.register(context, pKey("stream"), configured.getOrThrow(NTConfiguredFeatures.FOREST_STREAM),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(9)));
        NTPlacedFeatures.register(context, pKey("boulder"), configured.getOrThrow(NTConfiguredFeatures.MOSSY_COBBLESTONE_BOULDER),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(5)));
        NTPlacedFeatures.register(context, pKey("fallen_log"), configured.getOrThrow(cKey("fallen_log")),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(2)));
    }

    private static void add(BootstrapContext<BiomeModifier> context, HolderGetter<PlacedFeature> features, String name,
                            String suffix, HolderSet<Biome> where, GenerationStep.Decoration step) {
        context.register(NTBiomeModifiers.registerKey("zzz_jungle_" + suffix + name), new BiomeModifiers.AddFeaturesBiomeModifier(
                where, HolderSet.direct(features.getOrThrow(pKey(name))), step));
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> f = context.lookup(Registries.PLACED_FEATURE);
        HolderSet<Biome> jungle = HolderSet.direct(biomes.getOrThrow(Biomes.JUNGLE));
        HolderSet<Biome> bamboo = HolderSet.direct(biomes.getOrThrow(Biomes.BAMBOO_JUNGLE));
        GenerationStep.Decoration local = GenerationStep.Decoration.LOCAL_MODIFICATIONS;
        GenerationStep.Decoration vegetal = GenerationStep.Decoration.VEGETAL_DECORATION;

        // Earth and water first, so the plants and trees that follow grow on the finished ground
        add(context, f, "podzol", "", jungle, local);
        add(context, f, "moss", "", jungle, local);
        add(context, f, "pool", "", jungle, GenerationStep.Decoration.LAKES);
        for (String name : new String[]{"stream", "boulder", "fallen_log"}) {
            add(context, f, name, "", jungle, local);
        }
        for (String name : new String[]{"kapok", "emergent", "banana", "jacaranda", "bush", "blooms", "ferns", "fruit"}) {
            add(context, f, name, "", jungle, vegetal);
        }

        // The Bamboo Jungle: floor features only (its own modifier names, but the same relative order)
        for (String name : new String[]{"stream", "boulder", "fallen_log"}) {
            add(context, f, name, "bamboo_", bamboo, local);
        }
        add(context, f, "ferns", "bamboo_", bamboo, vegetal);
        add(context, f, "jacaranda", "bamboo_", bamboo, vegetal);
        add(context, f, "banana", "bamboo_", bamboo, vegetal);
        add(context, f, "banana", "sparse_", HolderSet.direct(biomes.getOrThrow(Biomes.SPARSE_JUNGLE)), vegetal);
        add(context, f, "fruit", "bamboo_", bamboo, vegetal);
        // The Sparse Jungle gets the wild fruit too (its own plants are in SparseJungleOverhaul)
        add(context, f, "fruit", "sparse_", HolderSet.direct(biomes.getOrThrow(Biomes.SPARSE_JUNGLE)), vegetal);
    }
}
