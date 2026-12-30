package net.candyperfumeboy.novamterram.worldgen.biome.features;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SpringConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.treedecorators.BeehiveDecorator;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.material.Fluids;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacementFilter;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifierTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;

/**
 * Update 150: the vanilla Meadow, overhauled in place. Vanilla's flower meadow, tall grass and trees stay; on top of them come
 * drifts of a single wildflower (so the slopes read as patches of colour rather than one even mix), tall bluestem, small mountain
 * tarns, mossy boulders and scree on the slopes, fallen birch logs, sweet berry thickets and wild horses.
 * Every placed feature here has its own key and exists only in the Meadow, so no feature-order cycle can arise.
 */
public final class MeadowRevamp {
    private MeadowRevamp() {}

    private static ResourceKey<PlacedFeature> key(String name) {
        return NTPlacedFeatures.registerKey("meadow_" + name);
    }

    private static final ResourceKey<PlacedFeature> CONEFLOWERS = key("coneflower_drift");
    private static final ResourceKey<PlacedFeature> LAVENDER = key("lavender_drift");
    private static final ResourceKey<PlacedFeature> ALPINE = key("alpine_drift");
    private static final ResourceKey<PlacedFeature> DAISIES = key("daisy_drift");
    private static final ResourceKey<PlacedFeature> CLOVER = key("clover_drift");
    private static final ResourceKey<PlacedFeature> BLUESTEM = key("bluestem");
    private static final ResourceKey<PlacedFeature> TARN = key("tarn");
    private static final ResourceKey<PlacedFeature> BOULDERS = key("boulders");
    private static final ResourceKey<PlacedFeature> SCREE = key("scree");
    private static final ResourceKey<PlacedFeature> LOGS = key("fallen_log");
    private static final ResourceKey<PlacedFeature> BERRIES = key("berries");
    private static final ResourceKey<BiomeModifier> ADD_FLORA = NTBiomeModifiers.registerKey("meadow_revamp");
    private static final ResourceKey<BiomeModifier> ADD_HORSES = NTBiomeModifiers.registerKey("meadow_horses");

    private static <C extends FeatureConfiguration> Holder<ConfiguredFeature<?, ?>> inline(Feature<C> feature, C config) {
        ConfiguredFeature<?, ?> configured = new ConfiguredFeature<>(feature, config);
        return Holder.direct(configured);
    }

    /** A drift: many tries in a broad blob of one kind of flower (a few weighted states mixed in). */
    private static Holder<ConfiguredFeature<?, ?>> drift(int tries, int spread, Object... pairs) {
        SimpleWeightedRandomList.Builder<BlockState> builder = SimpleWeightedRandomList.builder();
        for (int i = 0; i < pairs.length; i += 2) {
            builder.add(((Block) pairs[i]).defaultBlockState(), (Integer) pairs[i + 1]);
        }
        return inline(Feature.RANDOM_PATCH, new RandomPatchConfiguration(tries, spread, 2, PlacementUtils.onlyWhenEmpty(
                Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(builder.build())))));
    }

    /** Heights of the zones: lush pasture below LOW, bare alpine meadow from HIGH up, the general mix in between. */
    private static final int LOW = 96;
    private static final int HIGH = 112;
    private static final int ALL = 0;
    private static final int LUSH = -1;
    private static final int ALPINE_ZONE = 1;

    private static final ResourceKey<PlacedFeature> HEDGEROW = key("hedgerow");
    private static final ResourceKey<PlacedFeature> BEE_OAKS = key("bee_oaks");
    private static final ResourceKey<PlacedFeature> BEE_BIRCHES = key("bee_birches");
    private static final ResourceKey<PlacedFeature> SPRINGS = key("springs");
    private static final ResourceKey<PlacedFeature> TARN_REEDS = key("tarn_reeds");
    private static final ResourceKey<PlacedFeature> TARN_WATER_REEDS = key("tarn_water_reeds");
    private static final ResourceKey<PlacedFeature> SHEEPFOLD = key("sheepfold");
    private static final ResourceKey<PlacedFeature> CAIRNS = key("cairns");
    private static final ResourceKey<PlacedFeature> CAIRNS_HIGH = key("cairns_high");
    private static final ResourceKey<PlacedFeature> HIGH_BOULDERS = key("high_boulders");
    private static final ResourceKey<BiomeModifier> COLOURS = NTBiomeModifiers.registerKey("meadow_colours");
    private static final ResourceKey<BiomeModifier> ADD_FOXES = NTBiomeModifiers.registerKey("meadow_foxes");

    /** A wild tree with a good chance of a bee nest in it (vanilla's is 5% a tree; here 35%). */
    private static TreeConfiguration beeTree(Block log, Block leaves, int height) {
        return new TreeConfiguration.TreeConfigurationBuilder(BlockStateProvider.simple(log),
                new StraightTrunkPlacer(height, 2, 0), BlockStateProvider.simple(leaves),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3), new TwoLayersFeatureSize(1, 0, 1))
                .ignoreVines().decorators(List.of(new BeehiveDecorator(0.35F))).build();
    }

    private static List<PlacementModifier> zone(List<PlacementModifier> base, int zone) {
        if (zone == ALL) return base;
        List<PlacementModifier> list = new ArrayList<>(base);
        list.add(list.size() - 1, zone == LUSH ? NTPlacementFilter.below(LOW) : NTPlacementFilter.atOrAbove(HIGH));   // before the biome filter
        return list;
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("plants");
        // drifts: each species in its own broad patches. Lush low pasture, the general mix, then bare alpine ground higher up
        surface(context, drift(34, 6, NTBlocks.PURPLE_CONEFLOWER.get(), 6, NTBlocks.PRAIRIE_CLOVER.get(), 2, NTBlocks.BLUESTEM.get(), 2), CONEFLOWERS, 3, ALL);
        surface(context, drift(30, 6, NTBlocks.LAVENDER.get(), 7, Blocks.ALLIUM, 1), LAVENDER, 4, ALL);
        surface(context, drift(28, 5, NTBlocks.ALPINE_GENTIAN.get(), 5, NTBlocks.THISTLE.get(), 3, NTBlocks.WILD_COLUMBINE.get(), 2), ALPINE, 2, ALPINE_ZONE);
        surface(context, drift(34, 6, Blocks.OXEYE_DAISY, 6, Blocks.CORNFLOWER, 3, Blocks.AZURE_BLUET, 2), DAISIES, 3, LUSH);
        surface(context, drift(26, 5, NTBlocks.ASTER.get(), 5, Blocks.DANDELION, 3), CLOVER, 4, LUSH);
        surface(context, drift(40, 6, NTBlocks.BLUESTEM.get(), 6, Blocks.SHORT_GRASS, 3), BLUESTEM, 2, LUSH);
        surface(context, c.getOrThrow(VegetationFeatures.PATCH_BERRY_BUSH), BERRIES, 9, LUSH);
        // hedgerows of wild roses, lilac and peony with berry bushes in the low pasture: bees and foxes live in them
        surface(context, drift(22, 4, Blocks.ROSE_BUSH, 3, Blocks.LILAC, 3, Blocks.PEONY, 2, Blocks.SWEET_BERRY_BUSH, 3), HEDGEROW, 5, LUSH);
        // lone wild trees with bee nests
        NTPlacedFeatures.gate("trees");
        List<PlacementModifier> oakBase = new ArrayList<>(VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(7), Blocks.OAK_SAPLING));
        List<PlacementModifier> birchBase = new ArrayList<>(VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(9), Blocks.BIRCH_SAPLING));
        NTPlacedFeatures.register(context, BEE_OAKS, inline(Feature.TREE, beeTree(Blocks.OAK_LOG, Blocks.OAK_LEAVES, 5)), zone(oakBase, LUSH));
        NTPlacedFeatures.register(context, BEE_BIRCHES, inline(Feature.TREE, beeTree(Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES, 6)), zone(birchBase, LUSH));
        NTPlacedFeatures.gate("plants");
        // cattails round the tarns: on the banks and standing in the shallows
        NTPlacedFeatures.register(context, TARN_REEDS, c.getOrThrow(NTConfiguredFeatures.SHORE_REEDS_KEY), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, TARN_WATER_REEDS, c.getOrThrow(ShoreGrowth.waterReedsKey()), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.gate("terrain");
        // mountain tarns, mossy boulders, scree and fallen birch logs
        NTPlacedFeatures.register(context, TARN, c.getOrThrow(NTConfiguredFeatures.BLUEBELL_POND), NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(16)));
        NTPlacedFeatures.register(context, BOULDERS, c.getOrThrow(NTConfiguredFeatures.MOSSY_COBBLESTONE_BOULDER), NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(12)));
        NTPlacedFeatures.register(context, HIGH_BOULDERS, c.getOrThrow(NTConfiguredFeatures.MOSSY_COBBLESTONE_BOULDER), zone(NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(5)), ALPINE_ZONE));
        NTPlacedFeatures.register(context, SCREE, inline(Feature.DISK, new DiskConfiguration(
                RuleBasedBlockStateProvider.simple(Blocks.GRAVEL), BlockPredicate.matchesBlocks(List.of(Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.COARSE_DIRT)),
                UniformInt.of(2, 3), 1)), zone(NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(4)), ALPINE_ZONE));
        NTPlacedFeatures.register(context, LOGS, c.getOrThrow(NTConfiguredFeatures.FOREST_HOLLOW_LOG), zone(NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(14)), LUSH));
        // springs that break out of the slopes and trickle down to the tarns (vanilla's spring feature: it needs a rock or earth face with one open side)
        NTPlacedFeatures.register(context, SPRINGS, inline(Feature.SPRING, new SpringConfiguration(Fluids.WATER.defaultFluidState(), true, 4, 1,
                HolderSet.direct(BuiltInRegistries.BLOCK::wrapAsHolder, Blocks.STONE, Blocks.GRANITE, Blocks.DIORITE, Blocks.ANDESITE, Blocks.TUFF,
                        Blocks.CALCITE, Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.GRAVEL))),
                List.of(CountPlacement.of(14), InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(80), VerticalAnchor.absolute(150)), BiomeFilter.biome()));
        // ruins built by code: a tumbled sheepfold on level ground and cairns on the higher slopes
        NTPlacedFeatures.gate("landmarks");
        NTPlacedFeatures.register(context, SHEEPFOLD, inline(NTFeatures.MEADOW_SHEEPFOLD.get(), NoneFeatureConfiguration.INSTANCE),
                List.of(RarityFilter.onAverageOnceEvery(30), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome(), NTPlacementFilter.site()));
        NTPlacedFeatures.register(context, CAIRNS, inline(NTFeatures.MEADOW_CAIRN.get(), NoneFeatureConfiguration.INSTANCE),
                List.of(RarityFilter.onAverageOnceEvery(22), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome()));
        NTPlacedFeatures.register(context, CAIRNS_HIGH, inline(NTFeatures.MEADOW_CAIRN.get(), NoneFeatureConfiguration.INSTANCE),
                zone(List.of(RarityFilter.onAverageOnceEvery(8), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome()), ALPINE_ZONE));
        NTPlacedFeatures.gate(null);
    }

    private static void surface(BootstrapContext<PlacedFeature> context, Holder<ConfiguredFeature<?, ?>> f, ResourceKey<PlacedFeature> key, int once, int zone) {
        NTPlacedFeatures.register(context, key, f, zone(NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(once)), zone));
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> features = context.lookup(Registries.PLACED_FEATURE);
        List<Holder<PlacedFeature>> list = new ArrayList<>();
        for (ResourceKey<PlacedFeature> k : List.of(CONEFLOWERS, LAVENDER, ALPINE, DAISIES, CLOVER, BLUESTEM, BERRIES, HEDGEROW, BEE_OAKS, BEE_BIRCHES, TARN, TARN_REEDS, TARN_WATER_REEDS,
                BOULDERS, HIGH_BOULDERS, SCREE, LOGS, SPRINGS, SHEEPFOLD, CAIRNS, CAIRNS_HIGH)) {
            list.add(features.getOrThrow(k));
        }
        HolderSet<Biome> meadow = HolderSet.direct(biomes.getOrThrow(Biomes.MEADOW));
        context.register(ADD_FLORA, new BiomeModifiers.AddFeaturesBiomeModifier(meadow, HolderSet.direct(list), GenerationStep.Decoration.VEGETAL_DECORATION));
        // wild horses graze the high meadows (the vanilla horse; the Meadow already has donkeys, rabbits and sheep)
        context.register(ADD_HORSES, new BiomeModifiers.AddSpawnsBiomeModifier(meadow,
                List.of(new MobSpawnSettings.SpawnerData(EntityType.HORSE, 4, 2, 4))));
        // foxes den in the hedgerows and the bee trees' shade (the vanilla fox)
        context.register(ADD_FOXES, new BiomeModifiers.AddSpawnsBiomeModifier(meadow,
                List.of(new MobSpawnSettings.SpawnerData(EntityType.FOX, 3, 1, 3))));
        // vanilla meadow colours (grass 0x83BB6D, foliage 0x63A948, water 0x0E4ECF) with only a slight lift, so it still reads as the old meadow
        context.register(COLOURS, new NTBiomeModifierTypes.SwampLook(meadow, 0x1856D3, 0x050533, 0x66AC48, 0x88BF66));
    }
}
