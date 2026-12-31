package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.tree.*;
import net.candyperfumeboy.novamterram.worldgen.tree.GlowGardenTreeDecorator;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleRandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.ThreeLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.*;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.*;
import net.minecraft.world.level.levelgen.feature.trunkplacers.*;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.List;
import java.util.OptionalInt;

import static net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures.*;

/**
 * Shapes of the trees and shrubs, grouped by biome. The keys are listed in NTConfiguredFeatures.
 * Trees built by hand (not from vanilla trunk and foliage parts) live in worldgen/tree.
 */
final class NTConfiguredTrees {
    static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        HolderGetter<PlacedFeature> placedFeatures = context.lookup(Registries.PLACED_FEATURE);

        // =====================================================================================
        //  FOREST AND BIRCH TREES (the revamped vanilla forests, Bluebell Woods)
        // =====================================================================================
        register(context, HIGHLAND_BIRCH_KEY, Feature.TREE, birch(9, 4, List.of()));
        register(context, TALL_BIRCH_KEY, Feature.TREE, birch(10, 4, List.of(
                new LeaveVineDecorator(0.20F), new TrunkVineDecorator(), new SafeBeehiveDecorator(0.05F))));

        // Own versions of the vanilla bee-nest birches (the vanilla decorator can crash; ours cannot)
        register(context, BIRCH_SHORT_KEY, Feature.TREE, birch(5, 2, List.of(new SafeBeehiveDecorator(0.002F))));
        register(context, BIRCH_GIANT_KEY, Feature.TREE, birch(11, 6, List.of(new SafeBeehiveDecorator(0.002F))));

        // A medium birch, between the short vanilla one and the tall highland one
        register(context, BIRCH_MID_KEY, Feature.TREE, birch(7, 3, List.of(new SafeBeehiveDecorator(0.002F))));

        // Birch Forest: a mix of heights, so the canopy is uneven (short 45%, medium 30%, tall 25%)
        register(context, BIRCH_FOREST_SELECTOR, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(BIRCH_SHORT_KEY)), 0.45F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(BIRCH_MID_KEY)), 0.5455F)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(HIGHLAND_BIRCH_KEY))));

        // Old Growth Birch Forest: tall birches only, a third each of highland, vined tall and the vanilla giant birch
        register(context, OLD_BIRCH_SELECTOR, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(HIGHLAND_BIRCH_KEY)), 0.35F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(TALL_BIRCH_KEY)), 0.5F)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(BIRCH_GIANT_KEY))));

        register(context, BIRCH_SHRUB_KEY, Feature.TREE, shrub(Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES));

        register(context, TALL_OAK_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_LOG),
                new StraightTrunkPlacer(6, 3, 2),
                BlockStateProvider.simple(Blocks.OAK_LEAVES),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 1, 1))
                // The ground around the trunk gets some coarse dirt and the odd rooted dirt, the rest stays grass
                .decorators(List.of(new AlterGroundDecorator(new WeightedStateProvider(
                        net.minecraft.util.random.SimpleWeightedRandomList.<net.minecraft.world.level.block.state.BlockState>builder()
                                .add(Blocks.COARSE_DIRT.defaultBlockState(), 5)
                                .add(Blocks.ROOTED_DIRT.defaultBlockState(), 2)
                                .add(Blocks.GRASS_BLOCK.defaultBlockState(), 6)))))
                .forceDirt().build());

        // Vanilla Forest and Flower Forest: mostly oak and birch like vanilla, with a few more big oaks.
        // (Each chance is tested in order, so these work out to: oak 32%, fancy oak 26%, birch 18%, tall oak 24%.)
        register(context, FOREST_TREE_SELECTOR, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(Feature.TREE, safeOak(0.002F)), 0.32F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(Feature.TREE, safeFancyOak(0.002F)), 0.3824F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(Feature.TREE, safeBirch(0.002F)), 0.4286F)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(TALL_OAK_KEY))));

        // Flower Forest: lighter and brighter, with more birch and oak and the beehive-heavy vanilla trees.
        // (Works out to: oak 35%, birch 30%, fancy oak 14%, tall oak 21%.)
        register(context, FLOWER_FOREST_TREE_SELECTOR, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(Feature.TREE, safeOak(0.02F)), 0.35F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(Feature.TREE, safeBirch(0.02F)), 0.4615F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(Feature.TREE, safeFancyOak(0.02F)), 0.4F)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(TALL_OAK_KEY))));

        // Bluebell Woods: mostly tall slim birches, some oaks (several can hold bee nests), no paulownias
        register(context, BLUEBELL_TREES, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(Feature.TREE, safeOak(0.02F)), 0.18F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(Feature.TREE, safeFancyOak(0.02F)), 0.12F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(Feature.TREE, safeBirch(0.02F)), 0.2F)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(HIGHLAND_BIRCH_KEY))));
        register(context, BLUEBELL_SHRUB, Feature.TREE, shrub(Blocks.OAK_LOG, Blocks.OAK_LEAVES));

        // =====================================================================================
        //  SWAMP: Mirror Mire cypress
        // =====================================================================================
        register(context, CYPRESS_TREE_CONFIGURED, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_LOG),
                new CypressTrunkPlacer(12, 4, 3),
                // Persistent, so the swamp canopy never decays away
                BlockStateProvider.simple(Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true)),
                new RandomSpreadFoliagePlacer(ConstantInt.of(4), ConstantInt.of(0), ConstantInt.of(2), 80),
                new TwoLayersFeatureSize(1, 1, 2))
                .decorators(List.of(new TrunkBaseDecorator(), new LeaveVineDecorator(0.4F), new TrunkVineDecorator()))
                .build());

        // A bare, dead cypress (no leaves) for atmosphere
        register(context, GHOST_CYPRESS_CONFIGURED, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_LOG),
                new CypressTrunkPlacer(8, 4, 2),
                BlockStateProvider.simple(Blocks.AIR),
                new BlobFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0), 0),
                new TwoLayersFeatureSize(1, 0, 1)).decorators(List.of(new TrunkBaseDecorator())).build());

        register(context, MIRROR_MIRE_TREE_SELECTOR, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(CYPRESS_TREE_CONFIGURED)), 0.8F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(GHOST_CYPRESS_CONFIGURED)), 0.2F)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(GHOST_CYPRESS_CONFIGURED))));

        // =====================================================================================
        //  COLD FORESTS: Blue Grove, Autumnal Taiga
        // =====================================================================================
        // a slim white trunk with a rounded, leafy crown (the old spruce-shaped crown made aspens look like pale spruces).
        // Blue Grove: silver leaves (the aspen leaf texture itself is silver). Saffron Grove: golden-yellow leaves.
        register(context, SILVER_ASPEN_KEY, Feature.TREE, aspen(NTBlocks.ASPEN.leaves.get()));
        register(context, GOLDEN_ASPEN_KEY, Feature.TREE, aspen(NTBlocks.GOLDEN_ASPEN_LEAVES.get()));

        // Stumps: a few broken, mossy trunk bases
        register(context, BLUE_STUMP_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get()),
                new GiantTrunkPlacer(1, 1, 1),
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get()),
                new BlobFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0), 0),
                new TwoLayersFeatureSize(1, 0, 1)).decorators(List.of(new TrunkBaseDecorator(), new AlterGroundDecorator(blueGround())))
                .ignoreVines().build());

        // Spires: tall, narrow blue spruces that break up the skyline
        // Snags: dead, leafless trunks (a bare top log instead of foliage)
        register(context, BLUE_SNAG_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get()),
                new StraightTrunkPlacer(5, 3, 2),
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get()),
                new BlobFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0), 0),
                new TwoLayersFeatureSize(1, 0, 1)).ignoreVines().build());

        // Blue firs: tall tiered spires in the frosted-tip spruce's shape, but of blue spruce wood and leaves (three sizes)
        register(context, BLUE_FIR_TALL_KEY, NTFeatures.FROST_SPRUCE_TREE.get(),
                hand(NTBlocks.BLUE_SPRUCE.log.get(), NTBlocks.BLUE_SPRUCE.leaves.get(), 22, 4.2F, 0F));
        register(context, BLUE_FIR_KEY, NTFeatures.FROST_SPRUCE_TREE.get(),
                hand(NTBlocks.BLUE_SPRUCE.log.get(), NTBlocks.BLUE_SPRUCE.leaves.get(), 17, 3.5F, 0F));
        register(context, BLUE_FIR_SMALL_KEY, NTFeatures.FROST_SPRUCE_TREE.get(),
                hand(NTBlocks.BLUE_SPRUCE.log.get(), NTBlocks.BLUE_SPRUCE.leaves.get(), 13, 2.9F, 0F));
        // The old-growth giants of the Blue Grove: a vast, round-crowned spruce, a towering slender elder and a short heavy stout
        register(context, MEGA_BLUE_ELDER_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get()),
                new AutumnMegaTrunkPlacer(27, 8, 4),
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.leaves.get()),
                new AutumnMegaFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), ConstantInt.of(3)),
                new TwoLayersFeatureSize(1, 0, 2)).decorators(List.of(new TrunkBaseDecorator(), new AlterGroundDecorator(blueGround()), new GlowGardenTreeDecorator()))
                .ignoreVines().build());
        register(context, MEGA_BLUE_STOUT_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get()),
                new GiantTrunkPlacer(13, 5, 5),
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.leaves.get()),
                new net.minecraft.world.level.levelgen.feature.foliageplacers.MegaPineFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0), UniformInt.of(7, 10)),
                new TwoLayersFeatureSize(1, 1, 2)).decorators(List.of(new TrunkBaseDecorator(), new AlterGroundDecorator(blueGround())))
                .ignoreVines().build());
        register(context, MEGA_BLUE_SPRUCE_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get()),
                new GiantTrunkPlacer(20, 8, 15),
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.leaves.get()),
                new net.minecraft.world.level.levelgen.feature.foliageplacers.MegaPineFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0), UniformInt.of(13, 17)),
                new TwoLayersFeatureSize(1, 1, 2)).decorators(List.of(new TrunkBaseDecorator(), new AlterGroundDecorator(blueGround())))
                .ignoreVines().build());
        register(context, MEGA_BLUE_SELECTOR_KEY, Feature.SIMPLE_RANDOM_SELECTOR, new SimpleRandomFeatureConfiguration(HolderSet.direct(
                PlacementUtils.inlinePlaced(configured.getOrThrow(MEGA_BLUE_SPRUCE_KEY)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(MEGA_BLUE_SPRUCE_KEY)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(MEGA_BLUE_SPRUCE_KEY)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(MEGA_BLUE_STOUT_KEY)))));   // the elder is placed on its own, super rare
        // Low blue spruce shrubs: a spruce thicket of a block or two, now and then among the trees
        register(context, BLUE_SPRUCE_SHRUB_KEY, NTFeatures.RHODODENDRON_THICKET.get(),
                hand(NTBlocks.BLUE_SPRUCE.log.get(), NTBlocks.BLUE_SPRUCE.leaves.get(), 1, 1.8F, 0F));
        register(context, BLUE_FIR_SELECTOR_KEY, Feature.SIMPLE_RANDOM_SELECTOR, new SimpleRandomFeatureConfiguration(HolderSet.direct(
                PlacementUtils.inlinePlaced(configured.getOrThrow(BLUE_FIR_TALL_KEY)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(BLUE_FIR_TALL_KEY)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(BLUE_FIR_KEY)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(BLUE_FIR_KEY)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(BLUE_FIR_KEY)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(BLUE_FIR_SMALL_KEY)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(BLUE_FIR_SMALL_KEY)))));

        register(context, ORANGE_AUTUMNAL_PINE, Feature.TREE, autumnMega(Blocks.SPRUCE_LOG, NTBlocks.ORANGE_AUTUMNAL_LEAVES.get(), 26, 8));
        register(context, YELLOW_AUTUMNAL_PINE, Feature.TREE, autumnMega(Blocks.SPRUCE_LOG, NTBlocks.YELLOW_AUTUMNAL_LEAVES.get(), 23, 7));
        register(context, SMALL_ORANGE_PINE, Feature.TREE, smallPine(NTBlocks.ORANGE_AUTUMNAL_LEAVES.get()));
        register(context, SMALL_YELLOW_PINE, Feature.TREE, smallPine(NTBlocks.YELLOW_AUTUMNAL_LEAVES.get()));

        // Orange, yellow, or a vanilla spruce for variety

        // ---- Autumnal Taiga maples: broad, forking, round-crowned trees in orange or yellow ----
        register(context, ORANGE_MAPLE_TREE, Feature.TREE, maple(NTBlocks.ORANGE_AUTUMNAL_LEAVES.get()));
        register(context, YELLOW_MAPLE_TREE, Feature.TREE, maple(NTBlocks.YELLOW_AUTUMNAL_LEAVES.get()));
        register(context, RED_MAPLE_TREE, Feature.TREE, maple(NTBlocks.MAPLE.leaves.get()));
        // Orange and yellow maples belong to the Autumnal Taiga only (the wild mix picks which colour each tree gets)
        register(context, MAPLE_SELECTOR, Feature.SIMPLE_RANDOM_SELECTOR, new SimpleRandomFeatureConfiguration(HolderSet.direct(
                PlacementUtils.inlinePlaced(configured.getOrThrow(ORANGE_MAPLE_TREE)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(ORANGE_MAPLE_TREE)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(ORANGE_MAPLE_TREE)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(YELLOW_MAPLE_TREE)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(YELLOW_MAPLE_TREE)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(RED_MAPLE_TREE)))));

        // The giant red tree: very rare in the wild, and what a 2x2 of maple saplings grows
        register(context, RED_MEGA_TREE, Feature.TREE, autumnMega(NTBlocks.MAPLE.log.get(), NTBlocks.MAPLE.leaves.get(), 26, 8));

        // The taiga backbone: ordinary spruces and pines with the odd small autumn pine

        register(context, SMALL_PINE_SELECTOR, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(SMALL_ORANGE_PINE)), 0.4F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(SMALL_YELLOW_PINE)), 0.4F)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(TreeFeatures.SPRUCE))));

        // =====================================================================================
        //  ROYAL FOREST AND MYRTLE FIELDS (blossom trees)
        // =====================================================================================
        // Large magical oak with beehives and spore blossoms
        register(context, ANCIENT_OAK, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_LOG),
                new AncientOakTrunkPlacer(8, 4, 3),
                // Persistent, so the outer leaves (far from the trunk) never decay away
                BlockStateProvider.simple(Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true)),
                new AncientOakFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), ConstantInt.of(6)),
                new TwoLayersFeatureSize(1, 0, 1))
                .decorators(List.of(new TrunkBaseDecorator(),
                        new SafeBeehiveDecorator(0.05F),
                        new AttachedToLeavesDecorator(0.04F, 2, 1,   // a few spore blossoms, not hundreds (each gives off particles)

                                BlockStateProvider.simple(Blocks.SPORE_BLOSSOM.defaultBlockState()),
                                3, List.of(Direction.DOWN))))
                .ignoreVines().build());

        // Hand-built (see worldgen/tree): umbrella paulownia, vase-shaped myrtles
        register(context, PAULOWNIA_TREE_KEY, NTFeatures.PAULOWNIA_TREE.get(),
                hand(Blocks.OAK_LOG, NTBlocks.PAULOWNIA_LEAVES.get(), 8, 3.2F, 0.08F));
        register(context, PAULOWNIA_GRAND_TREE_KEY, NTFeatures.PAULOWNIA_TREE.get(),
                hand(Blocks.OAK_LOG, NTBlocks.PAULOWNIA_LEAVES.get(), 13, 4.6F, 0.05F));
        register(context, MYRTLE_BEE_OAK, Feature.TREE, safeOak(0.05F));
        // Plains: a few bee-safe oaks and birches in small copses, plus a rare, wide-crowned great oak standing alone
        register(context, PLAINS_TREES_SELECTOR, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(Feature.TREE, safeOak(0.01F)), 0.5F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(Feature.TREE, safeFancyOak(0.01F)), 0.3F)),
                PlacementUtils.inlinePlaced(Feature.TREE, safeBirch(0.01F))));
        // Vanilla Dark Forest: a taller dark oak (vanilla's is 6 to 9 tall) that lifts the canopy above the old one
        register(context, DARK_FOREST_TALL_OAK_KEY, Feature.TREE, tallDarkOak());
        // Update 148: the Dark Forest's whole tree mix, replacing vanilla's dark_forest_vegetation so that EVERY tree rises to the canopy:
        // the same odds as vanilla (huge mushrooms 2.5% / 5%, dark oak 66.7%, birch 20%, oak 10%), but dark oaks 4 blocks taller,
        // birches and oaks as their tall forms, and the fancy oak (default) kept.
        HolderGetter<ConfiguredFeature<?, ?>> vanilla = context.lookup(Registries.CONFIGURED_FEATURE);
        register(context, DARK_FOREST_VEGETATION_KEY, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(Feature.TREE, elderDarkOak()), 0.06F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(vanilla.getOrThrow(TreeFeatures.HUGE_BROWN_MUSHROOM)), 0.025F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(vanilla.getOrThrow(TreeFeatures.HUGE_RED_MUSHROOM)), 0.05F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(Feature.TREE, tallDarkOak()), 0.6666667F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(vanilla.getOrThrow(TreeFeatures.SUPER_BIRCH_BEES_0002)), 0.2F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(vanilla.getOrThrow(TreeFeatures.FANCY_OAK)), 0.1F)),
                PlacementUtils.inlinePlaced(vanilla.getOrThrow(TreeFeatures.FANCY_OAK))));
        register(context, WHITE_PAULOWNIA_TREE_KEY, NTFeatures.PAULOWNIA_TREE.get(),
                hand(Blocks.OAK_LOG, NTBlocks.WHITE_PAULOWNIA_LEAVES.get(), 8, 3.2F, 0.08F));
        register(context, VIOLET_PAULOWNIA_TREE_KEY, NTFeatures.PAULOWNIA_TREE.get(),
                hand(Blocks.OAK_LOG, NTBlocks.VIOLET_PAULOWNIA_LEAVES.get(), 8, 3.2F, 0.08F));
        register(context, FROST_SPRUCE_KEY, NTFeatures.FROST_SPRUCE_TREE.get(),
                hand(Blocks.SPRUCE_LOG, NTBlocks.FROSTED_SPRUCE_LEAVES.get(), 19, 3.6F, 0F));
        register(context, SPIRE_SPRUCE_KEY, NTFeatures.SPIRE_SPRUCE_TREE.get(),
                hand(Blocks.SPRUCE_LOG, Blocks.SPRUCE_LEAVES, 20, 2.6F, 0F));
        register(context, WINDSWEPT_SPRUCE_KEY, NTFeatures.WINDSWEPT_SPRUCE_TREE.get(),
                hand(Blocks.SPRUCE_LOG, Blocks.SPRUCE_LEAVES, 11, 3.4F, 0F));
        register(context, BLACK_SPRUCE_KEY, NTFeatures.BLACK_SPRUCE_TREE.get(),
                hand(Blocks.SPRUCE_LOG, Blocks.SPRUCE_LEAVES, 12, 2.2F, 0F));
        register(context, TAIGA_SNAG_KEY, NTFeatures.BLACKWOOD_SNAG.get(),
                hand(Blocks.SPRUCE_LOG, Blocks.SPRUCE_LEAVES, 7, 1.6F, 0F));
        register(context, SNOWY_SPRUCE_KEY, NTFeatures.SNOWY_SPRUCE_TREE.get(),
                hand(Blocks.SPRUCE_LOG, Blocks.SPRUCE_LEAVES, 13, 3.4F, 0F));
        register(context, RABBIT_BURROW_KEY, NTFeatures.RABBIT_BURROW.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, SAGUARO_KEY, NTFeatures.SAGUARO.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, KARST_TOWER_KEY, NTFeatures.KARST_TOWER_TREE.get(),
                hand(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 15, 3.4F, 0F));
        register(context, KARST_TERRACE_KEY, NTFeatures.KARST_TERRACE_TREE.get(),
                hand(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 12, 4.4F, 0F));
        register(context, KARST_LEANER_KEY, NTFeatures.KARST_LEANER_TREE.get(),
                hand(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 9, 3.6F, 0F));
        register(context, MATORRAL_DOME_KEY, NTFeatures.MATORRAL_DOME_TREE.get(),
                hand(Blocks.DARK_OAK_LOG, Blocks.OAK_LEAVES, 5, 3.4F, 0F));
        register(context, MATORRAL_UMBRELLA_KEY, NTFeatures.MATORRAL_UMBRELLA_TREE.get(),
                hand(Blocks.ACACIA_LOG, Blocks.ACACIA_LEAVES, 5, 3.6F, 0F));
        register(context, MATORRAL_COLUMN_KEY, NTFeatures.MATORRAL_COLUMN_TREE.get(),
                hand(Blocks.SPRUCE_LOG, Blocks.SPRUCE_LEAVES, 11, 2.6F, 0F));
        register(context, JOSHUA_TREE_KEY, NTFeatures.JOSHUA_TREE.get(),
                hand(Blocks.ACACIA_LOG, Blocks.AZALEA_LEAVES, 5, 1.5F, 0F));
        register(context, FRASER_FIR_KEY, NTFeatures.FRASER_FIR_TREE.get(),
                hand(Blocks.SPRUCE_LOG, NTBlocks.FRASER_FIR_LEAVES.get(), 14, 2.6F, 0F));
        register(context, KRUMMHOLZ_BIRCH_KEY, NTFeatures.KRUMMHOLZ_BIRCH.get(),
                hand(Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES, 4, 2.2F, 0F));
        register(context, RHODODENDRON_KEY, NTFeatures.RHODODENDRON_THICKET.get(),
                hand(Blocks.OAK_LOG, NTBlocks.RHODODENDRON_LEAVES.get(), 1, 2.0F, 0F));
        register(context, WISTERIA_TREE_KEY, NTFeatures.WISTERIA_TREE.get(),
                hand(Blocks.OAK_LOG, NTBlocks.WISTERIA_LEAVES.get(), 5, 3.6F, 0.1F));
        register(context, ROYAL_TREES_SELECTOR, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(WHITE_PAULOWNIA_TREE_KEY)), 0.22F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(VIOLET_PAULOWNIA_TREE_KEY)), 0.28F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(WISTERIA_TREE_KEY)), 0.15F)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(PAULOWNIA_TREE_KEY))));
        // Silverbirch Taiga: white birch trunks under silver leaves, in three outlines (see SilverbirchTree)
        register(context, SILVERBIRCH_WEEPING_KEY, NTFeatures.SILVERBIRCH_WEEPING.get(),
                hand(Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES, 10, 3.4F, 0F));
        register(context, SILVERBIRCH_STOOL_KEY, NTFeatures.SILVERBIRCH_STOOL.get(),
                hand(Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES, 9, 2.6F, 0F));
        register(context, SILVERBIRCH_GHOST_KEY, NTFeatures.SILVERBIRCH_GHOST.get(),
                hand(Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES, 19, 2.8F, 0F));
        register(context, SILVERBIRCH_TREES_SELECTOR, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(SILVERBIRCH_STOOL_KEY)), 0.38F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(SILVERBIRCH_GHOST_KEY)), 0.14F)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(SILVERBIRCH_WEEPING_KEY))));
        // Cypress Fen: the bald cypress (see BayouCypress) and its dead grey cousin
        register(context, FEN_CYPRESS_KEY, NTFeatures.BAYOU_CYPRESS.get(),
                hand(NTBlocks.CYPRESS.log.get(), NTBlocks.CYPRESS.leaves.get(), 14, 5.0F, 0F));
        register(context, CYPRESS_TREE_KEY, NTFeatures.BAYOU_CYPRESS.get(),
                hand(NTBlocks.CYPRESS.log.get(), NTBlocks.CYPRESS.leaves.get(), 10, 3.4F, 0F));
        register(context, FEN_TUPELO_KEY, NTFeatures.FEN_TUPELO_TREE.get(),
                hand(Blocks.MANGROVE_LOG, Blocks.JUNGLE_LEAVES, 8, 3.0F, 0F));
        register(context, FEN_POND_CYPRESS_KEY, NTFeatures.FEN_POND_CYPRESS_TREE.get(),
                hand(NTBlocks.CYPRESS.log.get(), NTBlocks.CYPRESS.leaves.get(), 11, 2.0F, 0F));
        register(context, FEN_BUTTONBUSH_KEY, NTFeatures.FEN_BUTTONBUSH.get(),
                hand(Blocks.OAK_LOG, Blocks.FLOWERING_AZALEA_LEAVES, 2, 2.0F, 0F));
        register(context, CARR_CLUMP_KEY, NTFeatures.CARR_ALDER_CLUMP.get(),
                hand(NTBlocks.ALDER.log.get(), NTBlocks.ALDER.leaves.get(), 8, 2.0F, 0F));
        register(context, CARR_SALLOW_KEY, NTFeatures.FEN_BUTTONBUSH.get(),
                hand(NTBlocks.ALDER.log.get(), NTBlocks.ALDER.leaves.get(), 2, 2.0F, 0F));
        register(context, FEN_GHOST_CYPRESS_KEY, NTFeatures.BAYOU_GHOST_CYPRESS.get(),
                hand(NTBlocks.CYPRESS.log.get(), NTBlocks.CYPRESS.leaves.get(), 9, 2.0F, 0F));
        // Larch Muskeg: lacy gold larches and drowned grey snags (see LarchTree); willow shrubs are low catkin thickets
        register(context, LARCH_TREE_KEY, NTFeatures.LARCH_TREE.get(),
                hand(NTBlocks.LARCH.log.get(), NTBlocks.LARCH.leaves.get(), 13, 3.4F, 0F));
        register(context, BOG_SNAG_KEY, NTFeatures.BOG_SNAG.get(),
                hand(NTBlocks.LARCH.log.get(), NTBlocks.LARCH.leaves.get(), 5, 1.6F, 0F));
        // Blackwood Forest: dark red spruces, the giant red spruce on a 2x2 trunk, black pines and dead snags (see BlackwoodTree)
        register(context, RED_SPRUCE_TREE_KEY, NTFeatures.RED_SPRUCE_TREE.get(),
                hand(NTBlocks.RED_SPRUCE.log.get(), NTBlocks.RED_SPRUCE.leaves.get(), 15, 3.2F, 0F));
        register(context, GREAT_RED_SPRUCE_KEY, NTFeatures.GREAT_RED_SPRUCE.get(),
                hand(NTBlocks.RED_SPRUCE.log.get(), NTBlocks.RED_SPRUCE.leaves.get(), 28, 6.0F, 0F));
        register(context, BLACK_PINE_KEY, NTFeatures.BLACK_PINE.get(),
                hand(NTBlocks.RED_SPRUCE.log.get(), NTBlocks.RED_SPRUCE.leaves.get(), 17, 2.8F, 0F));
        // a tiny shrub: dark oak stem under a small tuft of red maple leaves, on a patch of red podzol
        register(context, RED_SHRUB_KEY, NTFeatures.RED_SHRUB.get(),
                hand(Blocks.DARK_OAK_LOG, NTBlocks.MAPLE.leaves.get(), 1, 1.5F, 0F));
        // Revamped savannas: a giant baobab, a tall umbrella tree and low thorn scrub
        register(context, SAVANNA_BAOBAB_KEY, NTFeatures.SAVANNA_BAOBAB.get(),
                hand(NTBlocks.BAOBAB.wood.get(), NTBlocks.BAOBAB.leaves.get(), 15, 3.0F, 0F));
        register(context, SAVANNA_UMBRELLA_KEY, NTFeatures.SAVANNA_UMBRELLA.get(),
                hand(Blocks.ACACIA_LOG, Blocks.ACACIA_LEAVES, 8, 4.0F, 0F));
        register(context, SAVANNA_SCRUB_KEY, NTFeatures.SAVANNA_SCRUB.get(),
                hand(Blocks.ACACIA_LOG, Blocks.ACACIA_LEAVES, 2, 2.4F, 0F));
        register(context, ANDEAN_QUENUA_KEY, NTFeatures.ANDEAN_QUENUA.get(),
                hand(Blocks.MANGROVE_LOG, Blocks.AZALEA_LEAVES, 5, 2.4F, 0F));
        register(context, ANDEAN_KRUMMHOLZ_KEY, NTFeatures.ANDEAN_KRUMMHOLZ.get(),
                hand(Blocks.MANGROVE_LOG, Blocks.AZALEA_LEAVES, 2, 2.0F, 0F));
        register(context, JACARANDA_TREE_KEY, NTFeatures.JACARANDA_TREE.get(),
                hand(Blocks.JUNGLE_LOG, NTBlocks.JACARANDA_LEAVES.get(), 8, 3.6F, 0F));
        register(context, BLACKWOOD_SNAG_KEY, NTFeatures.BLACKWOOD_SNAG.get(),
                hand(NTBlocks.RED_SPRUCE.log.get(), NTBlocks.RED_SPRUCE.leaves.get(), 7, 1.6F, 0F));
        register(context, SILVERBIRCH_SHRUB_KEY, NTFeatures.RHODODENDRON_THICKET.get(),
                hand(Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES, 1, 1.8F, 0F));
        register(context, WILLOW_SHRUB_KEY, NTFeatures.RHODODENDRON_THICKET.get(),
                hand(Blocks.OAK_LOG, NTBlocks.WILLOW.leaves.get(), 1, 1.7F, 0F));
        register(context, WHITE_MYRTLE_TREE_KEY, NTFeatures.MYRTLE_TREE.get(),
                hand(Blocks.OAK_LOG, NTBlocks.WHITE_MYRTLE_LEAVES.get(), 5, 2.3F, 0.1F));
        register(context, RED_MYRTLE_TREE_KEY, NTFeatures.MYRTLE_TREE.get(),
                hand(Blocks.OAK_LOG, NTBlocks.RED_MYRTLE_LEAVES.get(), 5, 2.3F, 0.1F));
        register(context, PURPLE_MYRTLE_TREE_KEY, NTFeatures.MYRTLE_TREE.get(),
                hand(Blocks.OAK_LOG, NTBlocks.PURPLE_MYRTLE_LEAVES.get(), 5, 2.3F, 0.1F));
        register(context, MYRTLE_TREES_SELECTOR, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(WHITE_MYRTLE_TREE_KEY)), 0.4F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(RED_MYRTLE_TREE_KEY)), 0.3F)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(PURPLE_MYRTLE_TREE_KEY))));

        // Ozark canopy: hickory (tall oval crown with limbs) and red cedar (dense narrow cone), both with their own placers
        register(context, HICKORY_TREE_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.HICKORY.log.get()),
                new HickoryTrunkPlacer(9, 3, 1),
                BlockStateProvider.simple(NTBlocks.HICKORY.leaves.get()),
                new HickoryFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), ConstantInt.of(4)),
                new TwoLayersFeatureSize(1, 0, 2)).decorators(List.of(new TrunkBaseDecorator(), new AlterGroundDecorator(woodlandGround())))
                .ignoreVines().build());
        register(context, RED_CEDAR_TREE_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.RED_CEDAR.log.get()),
                new RedCedarTrunkPlacer(8, 2, 0),
                BlockStateProvider.simple(NTBlocks.RED_CEDAR.leaves.get()),
                new RedCedarFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), UniformInt.of(6, 7)),
                new TwoLayersFeatureSize(2, 0, 2)).decorators(List.of(new AlterGroundDecorator(woodlandGround())))
                .ignoreVines().build());

        // Post oak: the short, crooked, flat-topped oak of the Ozark ridges
        // Saffron Grove: almond (airy, forking, blossom-clouded) and pistachio (crooked trunk, broad low canopy)
        register(context, ALMOND_TREE_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.ALMOND.log.get()),
                new ForkingTrunkPlacer(4, 2, 1),
                BlockStateProvider.simple(NTBlocks.ALMOND.leaves.get()),
                new RandomSpreadFoliagePlacer(ConstantInt.of(3), ConstantInt.of(1), ConstantInt.of(2), 76),
                new TwoLayersFeatureSize(1, 0, 2))
                .decorators(List.of(new SafeBeehiveDecorator(0.04F)))
                .ignoreVines().build());
        register(context, PISTACHIO_TREE_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.PISTACHIO.log.get()),
                new BendingTrunkPlacer(4, 1, 1, 3, ConstantInt.of(1)),
                BlockStateProvider.simple(NTBlocks.PISTACHIO.leaves.get()),
                new BlobFoliagePlacer(ConstantInt.of(3), ConstantInt.of(1), 2),   // offset 1: a layer of leaves over the top log
                new TwoLayersFeatureSize(1, 0, 2))
                .decorators(List.of(new SafeBeehiveDecorator(0.03F), new AlterGroundDecorator(new WeightedStateProvider(
                        SimpleWeightedRandomList.<BlockState>builder()
                                .add(Blocks.COARSE_DIRT.defaultBlockState(), 3)
                                .add(Blocks.GRASS_BLOCK.defaultBlockState(), 5)
                                .add(NTBlocks.SAFFRON_MOSS.get().defaultBlockState(), 2)))))
                .ignoreVines().build());

        register(context, POST_OAK_TREE_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_LOG),
                new ForkingTrunkPlacer(3, 2, 1),
                BlockStateProvider.simple(Blocks.OAK_LEAVES),
                new AcaciaFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0)),
                new TwoLayersFeatureSize(1, 0, 2)).decorators(List.of(new AlterGroundDecorator(woodlandGround())))
                .ignoreVines().build());
        // Great oak: a rare, old, thick-trunked oak with a huge round crown
        register(context, GREAT_OAK_TREE_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_LOG),
                new DarkOakTrunkPlacer(7, 2, 1),
                BlockStateProvider.simple(Blocks.OAK_LEAVES),
                new DarkOakFoliagePlacer(ConstantInt.of(1), ConstantInt.of(0)),
                new ThreeLayersFeatureSize(1, 1, 0, 1, 2, OptionalInt.empty())).decorators(List.of(new TrunkBaseDecorator(), new AlterGroundDecorator(woodlandGround())))
                .ignoreVines().build());
        // Dead snag: a bare, forked, grey trunk with no leaves at all
        register(context, DEAD_SNAG_TREE_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.SPRUCE_LOG),
                new ForkingTrunkPlacer(4, 2, 2),
                BlockStateProvider.simple(Blocks.AIR),
                new BlobFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0), 0),
                new TwoLayersFeatureSize(1, 0, 1)).ignoreVines().build());

        // Update 154: the Dark Forest's own dead trees, in dark oak (it used to borrow the Ozark's spruce snag and the Blackwood's red spruce one)
        register(context, DARK_FOREST_SNAG_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.DARK_OAK_LOG),
                new ForkingTrunkPlacer(5, 2, 2),
                BlockStateProvider.simple(Blocks.AIR),
                new BlobFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0), 0),
                new TwoLayersFeatureSize(1, 0, 1)).ignoreVines().build());

        // Ozark understory: small flowering dogwood (white) and redbud (pink) under the oaks

        // The cherry keeps the cherry-style shape

        // Miombo woodland: broad flat-crowned trees of miombo wood; Prairie Scrub: low oak thickets
        register(context, MIOMBO_TREE_KEY, NTFeatures.MIOMBO_TREE.get(),
                hand(NTBlocks.MIOMBO.log.get(), NTBlocks.MIOMBO.leaves.get(), 7, 4.0F, 0F));
        // The wet-lowland and monsoon trees: each its own wood, its own single leaf
        register(context, WILLOW_TREE_KEY, NTFeatures.WILLOW_TREE.get(),
                hand(NTBlocks.WILLOW.log.get(), NTBlocks.WILLOW.leaves.get(), 7, 4.5F, 0F));
        register(context, SWAMP_ALDER_KEY, NTFeatures.SWAMP_ALDER_TREE.get(),
                hand(NTBlocks.ALDER.log.get(), NTBlocks.ALDER.leaves.get(), 6, 3.0F, 0F));
        register(context, ALDER_TREE_KEY, NTFeatures.ALDER_TREE.get(),
                hand(NTBlocks.ALDER.log.get(), NTBlocks.ALDER.leaves.get(), 10, 3.4F, 0F));
        register(context, BLUE_ASPEN_KEY, NTFeatures.BLUE_ASPEN_TREE.get(),
                hand(NTBlocks.ASPEN.log.get(), NTBlocks.ASPEN.leaves.get(), 17, 2.5F, 0F));
        register(context, POPLAR_TREE_KEY, NTFeatures.POPLAR_TREE.get(),
                hand(NTBlocks.POPLAR.log.get(), NTBlocks.POPLAR.leaves.get(), 14, 3.2F, 0F));
        register(context, ROSEWOOD_TREE_KEY, NTFeatures.ROSEWOOD_TREE.get(),
                hand(NTBlocks.ROSEWOOD.log.get(), NTBlocks.ROSEWOOD.leaves.get(), 14, 4.2F, 0F));
        // Prairie shrubs: low oak thickets whose ordinary leaves take the prairie's own bright foliage colour (no olive, that is Matorral)
        register(context, PRAIRIE_SHRUB_KEY, Feature.TREE, shrub(Blocks.OAK_LOG, Blocks.OAK_LEAVES));
        register(context, OLIVE_TREE_KEY, NTFeatures.OLIVE_TREE.get(),
                hand(Blocks.OAK_LOG, NTBlocks.OLIVE_LEAVES.get(), 4, 2.6F, 0F));
        // Chaparral: low, tough, tangled scrub oak
        // Manzanita: a gnarled, forking little tree with smooth red-orange bark
        register(context, MANZANITA_TREE_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.STRIPPED_ACACIA_LOG),
                new ForkingTrunkPlacer(3, 2, 2),
                BlockStateProvider.simple(Blocks.OAK_LEAVES),
                new RandomSpreadFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), ConstantInt.of(2), 55),
                new TwoLayersFeatureSize(1, 0, 1))
                .ignoreVines().build());
        register(context, CHAPARRAL_SHRUB_KEY, Feature.TREE, shrub(Blocks.OAK_LOG, Blocks.OAK_LEAVES));

        // =====================================================================================
        //  JUNGLE AND RAINFOREST: Rainforest, Caldera Grotto, Fungal Reach
        // =====================================================================================
        // Hand-built (see worldgen/tree): tall canopy trees, a volcanic banyan, a mushroom-crowned sporecap
        register(context, TEAK_TREE_KEY, NTFeatures.CANOPY_TREE.get(),
                hand(NTBlocks.TEAK.log.get(), NTBlocks.TEAK.leaves.get(), 14, 5.0F, 0F));
        // Update 161: the White Sand Shore's palm and the mushroom islands' sporewood
        register(context, PALM_TREE_KEY, NTFeatures.PALM_TREE.get(),
                hand(NTBlocks.PALM.log.get(), NTBlocks.PALM.leaves.get(), 7, 4.0F, 0F));
        register(context, SPOREWOOD_TREE_KEY, NTFeatures.SPORE_TREE.get(),
                hand(NTBlocks.SPOREWOOD.log.get(), NTBlocks.SPOREWOOD.leaves.get(), 6, 4.2F, 0F));
        register(context, BALSA_TREE_KEY, NTFeatures.CANOPY_TREE.get(),
                hand(NTBlocks.BALSA.log.get(), NTBlocks.BALSA.leaves.get(), 11, 3.2F, 0F));
        // Cloud Forest emergent giants: dark mahogany, tall enough to rise out of the mist
        // Cloud Forest: gnarled moss-hung elfin trees and tree ferns grow under the giants
        register(context, CLOUD_ELFIN_KEY, NTFeatures.CLOUD_ELFIN.get(),
                hand(Blocks.JUNGLE_LOG, Blocks.AZALEA_LEAVES, 9, 3.8F, 0F));
        register(context, CLOUD_TREE_FERN_KEY, NTFeatures.CLOUD_TREE_FERN.get(),
                hand(Blocks.DARK_OAK_WOOD, Blocks.JUNGLE_LEAVES, 4, 2.0F, 0F));
        register(context, CLOUD_GIANT_TREE_KEY, NTFeatures.CANOPY_TREE.get(),
                hand(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 20, 4.6F, 0F));
        // the slim trees under the giants (update 164: vanilla jungle wood; balsa and mahogany belong to the rainforest)
        register(context, CLOUD_SLIM_KEY, NTFeatures.CANOPY_TREE.get(), hand(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 11, 3.2F, 0F));
        // the jungle village's tree (vanilla jungle wood)
        register(context, VILLAGE_JUNGLE_KEY, NTFeatures.CANOPY_TREE.get(), hand(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, 10, 3.4F, 0F));
        // Riverine Oasis: riverside trees with wide, flat, umbrella-shaped crowns in acacia wood (not the tall jungle teak
        // and balsa of the rainforest). Leafy vines hang from them. The "fig" has a forking trunk, the "crown" a thick one.
        register(context, RIVERINE_FIG_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.ACACIA_LOG),
                new ForkingTrunkPlacer(7, 3, 3),
                BlockStateProvider.simple(Blocks.ACACIA_LEAVES),
                new AcaciaFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0)),
                new TwoLayersFeatureSize(1, 0, 2))
                .decorators(List.of(new LeaveVineDecorator(0.12F))).ignoreVines().build());
        register(context, RIVERINE_CROWN_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.ACACIA_LOG),
                new DarkOakTrunkPlacer(6, 2, 1),
                BlockStateProvider.simple(Blocks.ACACIA_LEAVES),
                new DarkOakFoliagePlacer(ConstantInt.of(1), ConstantInt.of(0)),
                new ThreeLayersFeatureSize(1, 1, 0, 1, 2, OptionalInt.empty()))
                .decorators(List.of(new TrunkBaseDecorator(), new LeaveVineDecorator(0.1F))).ignoreVines().build());
        register(context, RIVERINE_SHRUB_KEY, Feature.TREE, shrub(Blocks.ACACIA_LOG, Blocks.ACACIA_LEAVES));

        register(context, MAHOGANY_SHRUB_KEY, Feature.TREE, shrub(NTBlocks.MAHOGANY.log.get(), NTBlocks.MAHOGANY.leaves.get()));
        register(context, GROTTO_TREE_KEY, NTFeatures.CALDERA_BANYAN.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, FUNGAL_CANOPY_TREE, NTFeatures.SPORECAP_TREE.get(), NoneFeatureConfiguration.INSTANCE);

        // =====================================================================================
        //  ANDEAN HILLS
        // =====================================================================================
        // Twisted azalea tree with vines and the odd beehive
    }

    // ----------------------------------------------------------------------------------------
    //  Shapes used by more than one tree
    // ----------------------------------------------------------------------------------------

    /** The settings for a hand-built tree: log, leaves, base height, crown radius, bee nest chance. */
    private static HandTreeConfiguration hand(Block log, Block leaves, int baseHeight, float radius, float beeChance) {
        return HandTreeConfiguration.of(log, leaves, baseHeight, radius, beeChance);
    }

    /** A straight birch with a round crown. Height is base + 0 to rand. */
    private static TreeConfiguration birch(int base, int rand, List<TreeDecorator> decorators) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.BIRCH_LOG),
                new StraightTrunkPlacer(base, rand, 0),
                BlockStateProvider.simple(Blocks.BIRCH_LEAVES),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 0, 2))
                .decorators(decorators)
                .ignoreVines()
                .build();
    }

    // The vanilla bee-nest trees can crash world generation (their decorator throws if a tree has leaves but no logs),
    // so these copies of the vanilla oak, fancy oak and birch use our safe decorator instead.
    private static TreeConfiguration safeOak(float bees) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_LOG), new StraightTrunkPlacer(4, 2, 0),
                BlockStateProvider.simple(Blocks.OAK_LEAVES), new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 0, 1)).decorators(List.of(new SafeBeehiveDecorator(bees))).ignoreVines().build();
    }

    private static TreeConfiguration safeFancyOak(float bees) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_LOG), new FancyTrunkPlacer(3, 11, 0),
                BlockStateProvider.simple(Blocks.OAK_LEAVES), new FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(4), 4),
                new TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4))).decorators(List.of(new SafeBeehiveDecorator(bees))).ignoreVines().build();
    }

    private static TreeConfiguration safeBirch(float bees) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.BIRCH_LOG), new StraightTrunkPlacer(5, 2, 0),
                BlockStateProvider.simple(Blocks.BIRCH_LEAVES), new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 0, 1)).decorators(List.of(new SafeBeehiveDecorator(bees))).ignoreVines().build();
    }

    /** One log high with a low, bushy top. */
    private static TreeConfiguration shrub(Block log, Block leaves) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(log),
                new StraightTrunkPlacer(1, 0, 0),
                BlockStateProvider.simple(leaves),
                new BushFoliagePlacer(ConstantInt.of(2), ConstantInt.of(1), 2),
                new TwoLayersFeatureSize(0, 0, 0))
                .build();
    }

    private static TreeConfiguration aspen(Block leaves) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.ASPEN.log.get()),
                // tall slim trunk (11-16 blocks) topped by a narrow oval crown, see AspenTrunkPlacer / AspenFoliagePlacer
                new AspenTrunkPlacer(11, 3, 2),
                BlockStateProvider.simple(leaves),
                new AspenFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), UniformInt.of(7, 9)),
                new TwoLayersFeatureSize(1, 0, 1)).ignoreVines().build();
    }

    /** The mega autumn tree (see AutumnMegaTrunkPlacer): a huge spiral-limbed tree with a tiered leaf crown. */
    private static TreeConfiguration autumnMega(Block log, Block leaves, int height, int extraHeight) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(log),
                new AutumnMegaTrunkPlacer(height, extraHeight, 4),
                BlockStateProvider.simple(leaves),
                new AutumnMegaFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), ConstantInt.of(3)),
                new TwoLayersFeatureSize(1, 0, 2))
                .decorators(List.of(new TrunkBaseDecorator(),
                        new AlterGroundDecorator(rootedGround()),
                        new SafeBeehiveDecorator(0.05F)))
                .ignoreVines()
                .build();
    }

    private static TreeConfiguration smallPine(Block leaves) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.SPRUCE_LOG),
                new StraightTrunkPlacer(7, 2, 1),
                BlockStateProvider.simple(leaves),
                new SpruceFoliagePlacer(UniformInt.of(2, 3), UniformInt.of(0, 2), UniformInt.of(1, 2)),
                new TwoLayersFeatureSize(1, 0, 1))
                .ignoreVines()
                .build();
    }

    /** A maple (see MapleTrunkPlacer): a short trunk forking into limbs, with round clumps of ONE leaf colour. */
    private static TreeConfiguration maple(Block leaves) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.MAPLE.log.get()),
                new MapleTrunkPlacer(8, 2, 2),
                BlockStateProvider.simple(leaves),
                new AutumnMegaFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), ConstantInt.of(3)),
                new TwoLayersFeatureSize(1, 0, 2))
                .decorators(List.of(new TrunkBaseDecorator(), new AlterGroundDecorator(rootedGround())))
                .ignoreVines().build();
    }

    /** The ground around an autumn tree's trunk: podzol, coarse dirt and the odd patch of rooted dirt. */
    private static BlockStateProvider rootedGround() {
        return new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                .add(Blocks.PODZOL.defaultBlockState(), 5)
                .add(Blocks.COARSE_DIRT.defaultBlockState(), 3)
                .add(Blocks.ROOTED_DIRT.defaultBlockState(), 2));
    }

    /** Woodland floor around the Ozark trees: leaf-litter podzol, coarse dirt, a little rooted dirt, and plain grass. */
    private static BlockStateProvider woodlandGround() {
        return new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                .add(Blocks.PODZOL.defaultBlockState(), 4)
                .add(Blocks.COARSE_DIRT.defaultBlockState(), 3)
                .add(Blocks.ROOTED_DIRT.defaultBlockState(), 1)
                .add(Blocks.GRASS_BLOCK.defaultBlockState(), 4));
    }

    /** Blue Grove floor around the blue spruces: blue podzol with coarse and rooted dirt. */
    private static BlockStateProvider blueGround() {
        // blue podzol only, the same as the surface, so trees no longer speckle the floor with other blocks
        return BlockStateProvider.simple(NTBlocks.BLUE_PODZOL.get());
    }

    /** A dark oak 10 to 13 blocks tall (vanilla's is 6 to 9). */
    private static TreeConfiguration tallDarkOak() {
        return darkOak(7, 4, 4);   // 7 to 15 blocks: the old height (10 to 15) is now the top of the range, and some are shorter
    }

    /** An elder dark oak, 12 to 20 blocks tall, that stands over the rest of the wood. */
    private static TreeConfiguration elderDarkOak() {
        return darkOak(12, 4, 4);   // 12 to 20
    }

    /** Dark oaks with the odd vine and cobweb hanging from the canopy (no podzol round the roots since update 154). */
    private static TreeConfiguration darkOak(int base, int randA, int randB) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.DARK_OAK_LOG),
                new DarkOakTrunkPlacer(base, randA, randB),
                BlockStateProvider.simple(Blocks.DARK_OAK_LEAVES),
                new DarkOakFoliagePlacer(ConstantInt.of(1), ConstantInt.of(0)),
                new ThreeLayersFeatureSize(1, 1, 0, 1, 2, OptionalInt.empty()))
                .ignoreVines()
                .decorators(List.of(new net.minecraft.world.level.levelgen.feature.treedecorators.LeaveVineDecorator(0.04F),
                        // spiders' webs hang only from the canopy: under a leaf with two free blocks below it, never loose in the air or over water
                        new AttachedToLeavesDecorator(0.015F, 1, 0, BlockStateProvider.simple(Blocks.COBWEB), 2, List.of(Direction.DOWN))))
                .build();
    }
}
