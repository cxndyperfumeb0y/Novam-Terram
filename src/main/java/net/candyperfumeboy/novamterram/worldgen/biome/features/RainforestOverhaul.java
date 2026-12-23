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
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
 * Update 62: the Emerald Rainforest rebuilt as an Amazon lowland forest. Four storeys of {@link net.candyperfumeboy.novamterram.worldgen.tree.RainforestTree}
 * (emergent kapoks and mahoganies on buttress fins, a lumpy canopy of teak, jungle and balsa, an understory, palms), a rich floor of
 * ferns, bromeliads, azaleas, orchids and moss, plus the fruit, banana, bush, fern, fallen log and boulder features the
 * Jungle already has (reused by key from {@link JungleOverhaul}). Everything is added by biome modifiers named
 * {@code zzz_rainforest_*}; the biome itself (NTBiomeFactory.createRainforest) only keeps its water, reeds, vines and streams.
 */
public final class RainforestOverhaul {
    private RainforestOverhaul() {}

    private static ResourceKey<ConfiguredFeature<?, ?>> cKey(String name) {
        return NTConfiguredFeatures.registerKey("rf_" + name);
    }

    private static ResourceKey<PlacedFeature> pKey(String name) {
        return NTPlacedFeatures.registerKey("rf_" + name + "_placed");
    }

    private static ResourceKey<PlacedFeature> jungleKey(String name) {
        return NTPlacedFeatures.registerKey("jungle_" + name + "_placed");
    }

    private static <FC extends net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration, F extends Feature<FC>>
    void configure(BootstrapContext<ConfiguredFeature<?, ?>> context, String name, F feature, FC config) {
        context.register(cKey(name), new ConfiguredFeature<>(feature, config));
    }

    private static RandomPatchConfiguration patch(int tries, int xz, int y, SimpleWeightedRandomList.Builder<BlockState> blocks) {
        return new RandomPatchConfiguration(tries, xz, y,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(blocks.build()))));
    }

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        // ---- trees ----
        configure(context, "giant_kapok", NTFeatures.RF_GIANT.get(), HandTreeConfiguration.of(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 32, 9.0F, 0F));
        configure(context, "giant_mahogany", NTFeatures.RF_GIANT.get(),
                HandTreeConfiguration.of(NTBlocks.MAHOGANY.log.get(), NTBlocks.MAHOGANY.leaves.get(), 27, 8.0F, 0F));
        configure(context, "canopy_teak", NTFeatures.RF_CANOPY.get(),
                HandTreeConfiguration.of(NTBlocks.TEAK.log.get(), NTBlocks.TEAK.leaves.get(), 17, 5.5F, 0F));
        configure(context, "canopy_jungle", NTFeatures.RF_CANOPY.get(),
                HandTreeConfiguration.of(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 15, 5.0F, 0F));
        configure(context, "canopy_balsa", NTFeatures.RF_CANOPY.get(),
                HandTreeConfiguration.of(NTBlocks.BALSA.log.get(), NTBlocks.BALSA.leaves.get(), 13, 3.6F, 0F));
        configure(context, "understory", NTFeatures.RF_UNDERSTORY.get(),
                HandTreeConfiguration.of(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 7, 2.6F, 0F));
        configure(context, "palm", NTFeatures.RF_PALM.get(),
                HandTreeConfiguration.of(Blocks.STRIPPED_JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 8, 2.0F, 0F));

        // ---- floor plants ----
        SimpleWeightedRandomList.Builder<BlockState> ferns = SimpleWeightedRandomList.builder();
        ferns.add(Blocks.FERN.defaultBlockState(), 5);
        ferns.add(Blocks.LARGE_FERN.defaultBlockState(), 4);
        ferns.add(Blocks.SHORT_GRASS.defaultBlockState(), 2);
        configure(context, "ferns", Feature.RANDOM_PATCH, patch(42, 7, 3, ferns));

        // broad-leaved understory: azaleas for the dense leafy shrubs, bromeliads and orchids for colour
        SimpleWeightedRandomList.Builder<BlockState> shrubs = SimpleWeightedRandomList.builder();
        shrubs.add(Blocks.AZALEA.defaultBlockState(), 5);
        shrubs.add(Blocks.FLOWERING_AZALEA.defaultBlockState(), 2);
        shrubs.add(Blocks.FERN.defaultBlockState(), 3);
        configure(context, "shrubs", Feature.RANDOM_PATCH, patch(14, 5, 2, shrubs));

        SimpleWeightedRandomList.Builder<BlockState> blooms = SimpleWeightedRandomList.builder();
        blooms.add(NTBlocks.BROMELIAD.get().defaultBlockState(), 6);
        blooms.add(Blocks.BLUE_ORCHID.defaultBlockState(), 3);
        blooms.add(Blocks.ORANGE_TULIP.defaultBlockState(), 3);
        blooms.add(Blocks.RED_TULIP.defaultBlockState(), 3);
        blooms.add(Blocks.PEONY.defaultBlockState(), 2);
        blooms.add(Blocks.ROSE_BUSH.defaultBlockState(), 1);
        configure(context, "blooms", Feature.RANDOM_PATCH, patch(26, 5, 2, blooms));

        // ---- water: many ponds, and some real lakes, in the hollows (the Jungle's pool is 3-5 wide; these are bigger and more frequent) ----
        configure(context, "pond", NTFeatures.SEALED_POOL.get(), new net.minecraft.world.level.levelgen.feature.configurations.DeltaFeatureConfiguration(
                Blocks.WATER.defaultBlockState(), Blocks.MUD.defaultBlockState(), UniformInt.of(4, 7), UniformInt.of(1, 2)));
        configure(context, "lake", NTFeatures.SEALED_POOL.get(), new net.minecraft.world.level.levelgen.feature.configurations.DeltaFeatureConfiguration(
                Blocks.WATER.defaultBlockState(), Blocks.CLAY.defaultBlockState(), UniformInt.of(8, 13), UniformInt.of(2, 3)));

        // ---- the floor itself: leaf mould and moss ----
        configure(context, "podzol", Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.PODZOL.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.GRASS_BLOCK, Blocks.DIRT)),
                UniformInt.of(2, 5), 1));
        configure(context, "moss", Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.MOSS_BLOCK.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.PODZOL)),
                UniformInt.of(2, 3), 1));
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        // Trees go on any dry ground: the canopy is far too dense for a spacing filter
        NTPlacedFeatures.gate("trees");
        NTPlacedFeatures.register(context, pKey("giant_kapok"), configured.getOrThrow(cKey("giant_kapok")),
                NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(12)));
        NTPlacedFeatures.register(context, pKey("giant_mahogany"), configured.getOrThrow(cKey("giant_mahogany")),
                NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(10)));
        NTPlacedFeatures.register(context, pKey("canopy_teak"), configured.getOrThrow(cKey("canopy_teak")),
                NTPlacedFeatures.onDryGround(CountPlacement.of(1)));
        NTPlacedFeatures.register(context, pKey("canopy_jungle"), configured.getOrThrow(cKey("canopy_jungle")),
                NTPlacedFeatures.onDryGround(CountPlacement.of(2)));
        NTPlacedFeatures.register(context, pKey("canopy_balsa"), configured.getOrThrow(cKey("canopy_balsa")),
                NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, pKey("understory"), configured.getOrThrow(cKey("understory")),
                NTPlacedFeatures.onDryGround(CountPlacement.of(3)));
        NTPlacedFeatures.register(context, pKey("palm"), configured.getOrThrow(cKey("palm")),
                NTPlacedFeatures.onDryGround(CountPlacement.of(2)));

        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, pKey("ferns"), configured.getOrThrow(cKey("ferns")),
                NTPlacedFeatures.onGround(CountPlacement.of(3)));
        // shrubs come in broad patches (the same noise trick as the jungle's bushes): thick thickets, then open floor
        NTPlacedFeatures.register(context, pKey("shrubs"), configured.getOrThrow(cKey("shrubs")),
                NTPlacedFeatures.onGround(NoiseThresholdCountPlacement.of(0.1D, 1, 4)));
        NTPlacedFeatures.register(context, pKey("blooms"), configured.getOrThrow(cKey("blooms")),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(2)));

        NTPlacedFeatures.gate("terrain");
        NTPlacedFeatures.register(context, pKey("pond"), configured.getOrThrow(cKey("pond")), NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, pKey("lake"), configured.getOrThrow(cKey("lake")), NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(8)));
        NTPlacedFeatures.register(context, pKey("podzol"), configured.getOrThrow(cKey("podzol")),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, pKey("moss"), configured.getOrThrow(cKey("moss")),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(3)));
    }

    private static void add(BootstrapContext<BiomeModifier> context, HolderGetter<PlacedFeature> features, String name,
                            ResourceKey<PlacedFeature> key, HolderSet<Biome> where, GenerationStep.Decoration step) {
        context.register(NTBiomeModifiers.registerKey("zzz_rainforest_" + name), new BiomeModifiers.AddFeaturesBiomeModifier(
                where, HolderSet.direct(features.getOrThrow(key)), step));
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> f = context.lookup(Registries.PLACED_FEATURE);
        HolderSet<Biome> rain = HolderSet.direct(biomes.getOrThrow(NTBiomes.RAINFOREST));
        GenerationStep.Decoration local = GenerationStep.Decoration.LOCAL_MODIFICATIONS;
        GenerationStep.Decoration vegetal = GenerationStep.Decoration.VEGETAL_DECORATION;

        // Earth first, so the plants and trees that follow grow on the finished ground
        add(context, f, "pond", pKey("pond"), rain, GenerationStep.Decoration.LAKES);
        add(context, f, "lake", pKey("lake"), rain, GenerationStep.Decoration.LAKES);
        // Ground plants go in the LOCAL_MODIFICATIONS step, before the trees, so they sit on the real ground and not on the leaves
        for (String name : new String[]{"ferns", "shrubs", "blooms"}) {
            add(context, f, name, pKey(name), rain, local);
        }
        add(context, f, "podzol", pKey("podzol"), rain, local);
        add(context, f, "moss", pKey("moss"), rain, local);
        add(context, f, "boulder", jungleKey("boulder"), rain, local);
        add(context, f, "fallen_log", jungleKey("fallen_log"), rain, local);

        // The jungle's own banana clumps, fruit and bushes
        add(context, f, "banana", jungleKey("banana"), rain, vegetal);
        add(context, f, "bush", jungleKey("bush"), rain, vegetal);
        add(context, f, "fruit", jungleKey("fruit"), rain, vegetal);
        add(context, f, "jacaranda", jungleKey("jacaranda"), rain, vegetal);
        for (String name : new String[]{"giant_kapok", "giant_mahogany", "canopy_teak", "canopy_jungle", "canopy_balsa", "understory", "palm"}) {
            add(context, f, name, pKey(name), rain, vegetal);
        }
    }
}
