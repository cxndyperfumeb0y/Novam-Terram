package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.tree.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.util.valueproviders.*;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature;
import net.minecraft.world.level.levelgen.feature.configurations.*;
import net.minecraft.world.level.levelgen.feature.featuresize.ThreeLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.*;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.*;
import net.candyperfumeboy.novamterram.worldgen.tree.SafeBeehiveDecorator;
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
        // Golden birch: the same slim birch, but with yellow autumn leaves (and the odd orange one), for the golden stands
        register(context, GOLDEN_BIRCH_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.BIRCH_LOG),
                new StraightTrunkPlacer(8, 4, 0),
                new WeightedStateProvider(net.minecraft.util.random.SimpleWeightedRandomList.<net.minecraft.world.level.block.state.BlockState>builder()
                        .add(NTBlocks.YELLOW_AUTUMNAL_LEAVES.get().defaultBlockState(), 6)
                        .add(NTBlocks.ORANGE_AUTUMNAL_LEAVES.get().defaultBlockState(), 1)),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 0, 2))
                .ignoreVines().build());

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

        register(context, SLENDER_DARK_OAK, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.DARK_OAK_LOG),
                new StraightTrunkPlacer(8, 4, 2),
                BlockStateProvider.simple(Blocks.DARK_OAK_LEAVES),
                new PineFoliagePlacer(ConstantInt.of(2), ConstantInt.of(1), ConstantInt.of(4)),
                new TwoLayersFeatureSize(1, 1, 1))
                .forceDirt().build());

        // Vanilla Forest and Flower Forest: mostly oak and birch like vanilla, with a few more big oaks.
        // (Each chance is tested in order, so these work out to: oak 32%, fancy oak 26%, birch 18%, tall oak 24%.)
        register(context, FOREST_TREE_SELECTOR, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(TreeFeatures.OAK_BEES_0002)), 0.32F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(TreeFeatures.FANCY_OAK_BEES_0002)), 0.3824F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(TreeFeatures.BIRCH_BEES_0002)), 0.4286F)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(TALL_OAK_KEY))));

        // Flower Forest: lighter and brighter, with more birch and oak and the beehive-heavy vanilla trees.
        // (Works out to: oak 35%, birch 30%, fancy oak 14%, tall oak 21%.)
        register(context, FLOWER_FOREST_TREE_SELECTOR, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(TreeFeatures.OAK_BEES_002)), 0.35F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(TreeFeatures.BIRCH_BEES_002)), 0.4615F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(TreeFeatures.FANCY_OAK_BEES_002)), 0.4F)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(TALL_OAK_KEY))));

        // Bluebell Woods: mostly tall slim birches, some oaks (several can hold bee nests), no paulownias
        register(context, BLUEBELL_TREES, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(TreeFeatures.OAK_BEES_002)), 0.18F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(TreeFeatures.FANCY_OAK_BEES_002)), 0.12F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(TreeFeatures.BIRCH_BEES_002)), 0.2F)),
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
                .decorators(List.of(new LeaveVineDecorator(0.4F), new TrunkVineDecorator()))
                .build());

        // A bare, dead cypress (no leaves) for atmosphere
        register(context, GHOST_CYPRESS_CONFIGURED, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_LOG),
                new CypressTrunkPlacer(8, 4, 2),
                BlockStateProvider.simple(Blocks.AIR),
                new BlobFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0), 0),
                new TwoLayersFeatureSize(1, 0, 1)).build());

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

        register(context, BLUESPRUCE_TAIGA_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get()),
                new StraightTrunkPlacer(5, 2, 1),
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.leaves.get()),
                new SpruceFoliagePlacer(ConstantInt.of(2), ConstantInt.of(1), ConstantInt.of(3)),
                new TwoLayersFeatureSize(1, 0, 1)).decorators(List.of(new AlterGroundDecorator(blueGround())))
                .ignoreVines().build());

        // Elder: a towering, slender giant with a deep layered crown
        register(context, MEGA_BLUE_ELDER_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get()),
                new AutumnMegaTrunkPlacer(27, 8, 4),
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.leaves.get()),
                new AutumnMegaFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), ConstantInt.of(3)),
                new TwoLayersFeatureSize(1, 0, 2)).decorators(List.of(new AlterGroundDecorator(blueGround())))
                .ignoreVines().build());
        // Stout: a short, broad, heavy old spruce
        register(context, MEGA_BLUE_STOUT_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get()),
                new GiantTrunkPlacer(13, 5, 5),
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.leaves.get()),
                new MegaPineFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0), UniformInt.of(7, 10)),
                new TwoLayersFeatureSize(1, 1, 2)).decorators(List.of(new AlterGroundDecorator(blueGround())))
                .ignoreVines().build());
        // Stumps: a few broken, mossy trunk bases
        register(context, BLUE_STUMP_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get()),
                new GiantTrunkPlacer(1, 1, 1),
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get()),
                new BlobFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0), 0),
                new TwoLayersFeatureSize(1, 0, 1)).decorators(List.of(new AlterGroundDecorator(blueGround())))
                .ignoreVines().build());

        register(context, MEGA_BLUE_SPRUCE_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get()),
                new GiantTrunkPlacer(20, 8, 15),
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.leaves.get()),
                new MegaPineFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0), UniformInt.of(13, 17)),
                new TwoLayersFeatureSize(1, 1, 2)).decorators(List.of(new AlterGroundDecorator(blueGround())))
                .ignoreVines().build());

        // Spires: tall, narrow blue spruces that break up the skyline
        register(context, BLUE_SPIRE_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get()),
                new StraightTrunkPlacer(12, 4, 2),
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.leaves.get()),
                new SpruceFoliagePlacer(UniformInt.of(1, 2), UniformInt.of(0, 1), UniformInt.of(1, 2)),
                new TwoLayersFeatureSize(1, 0, 1)).decorators(List.of(new AlterGroundDecorator(blueGround())))
                .ignoreVines().build());
        // Snags: dead, leafless trunks (a bare top log instead of foliage)
        register(context, BLUE_SNAG_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get()),
                new StraightTrunkPlacer(5, 3, 2),
                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get()),
                new BlobFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0), 0),
                new TwoLayersFeatureSize(1, 0, 1)).ignoreVines().build());

        register(context, MEGA_BLUE_SELECTOR_KEY, Feature.SIMPLE_RANDOM_SELECTOR, new SimpleRandomFeatureConfiguration(HolderSet.direct(
                PlacementUtils.inlinePlaced(configured.getOrThrow(MEGA_BLUE_SPRUCE_KEY)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(MEGA_BLUE_SPRUCE_KEY)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(MEGA_BLUE_SPRUCE_KEY)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(MEGA_BLUE_SPRUCE_KEY)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(MEGA_BLUE_ELDER_KEY)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(MEGA_BLUE_STOUT_KEY)))));

        register(context, BLUESPRUCE_SELECTOR_KEY, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(
                List.of(new WeightedPlacedFeature(placedFeatures.getOrThrow(NTPlacedFeatures.MEGA_BLUE_SPRUCE_PLACED_KEY), 0.2F)),
                placedFeatures.getOrThrow(NTPlacedFeatures.BLUESPRUCE_TAIGA_PLACED_KEY)));

        register(context, ORANGE_AUTUMNAL_PINE, Feature.TREE, autumnMega(Blocks.SPRUCE_LOG, NTBlocks.ORANGE_AUTUMNAL_LEAVES.get(), 26, 8));
        register(context, YELLOW_AUTUMNAL_PINE, Feature.TREE, autumnMega(Blocks.SPRUCE_LOG, NTBlocks.YELLOW_AUTUMNAL_LEAVES.get(), 23, 7));
        register(context, SMALL_ORANGE_PINE, Feature.TREE, smallPine(NTBlocks.ORANGE_AUTUMNAL_LEAVES.get()));
        register(context, SMALL_YELLOW_PINE, Feature.TREE, smallPine(NTBlocks.YELLOW_AUTUMNAL_LEAVES.get()));

        // Orange, yellow, or a vanilla spruce for variety
        register(context, AUTUMNAL_PINE_SELECTOR, Feature.SIMPLE_RANDOM_SELECTOR, new SimpleRandomFeatureConfiguration(HolderSet.direct(
                PlacementUtils.inlinePlaced(configured.getOrThrow(ORANGE_AUTUMNAL_PINE)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(YELLOW_AUTUMNAL_PINE)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(TreeFeatures.SPRUCE)))));

        // ---- Autumnal Taiga maples: broad, forking, round-crowned trees in orange or yellow ----
        register(context, ORANGE_MAPLE_TREE, Feature.TREE, maple(NTBlocks.ORANGE_AUTUMNAL_LEAVES.get()));
        register(context, YELLOW_MAPLE_TREE, Feature.TREE, maple(NTBlocks.YELLOW_AUTUMNAL_LEAVES.get()));
        register(context, RED_MAPLE_TREE, Feature.TREE, maple(NTBlocks.MAPLE.leaves.get()));
        // Every maple is ONE colour all over; the wild mix just picks which colour each tree gets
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
        register(context, TAIGA_SPRUCE_MIX, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(TreeFeatures.SPRUCE)), 0.5F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(TreeFeatures.PINE)), 0.3F),
                new WeightedPlacedFeature(PlacementUtils.inlinePlaced(configured.getOrThrow(SMALL_ORANGE_PINE)), 0.1F)),
                PlacementUtils.inlinePlaced(configured.getOrThrow(SMALL_YELLOW_PINE))));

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
                .decorators(List.of(
                        new SafeBeehiveDecorator(0.05F),
                        new AttachedToLeavesDecorator(0.04F, 2, 1,   // a few spore blossoms, not hundreds (each gives off particles)

                                BlockStateProvider.simple(Blocks.SPORE_BLOSSOM.defaultBlockState()),
                                3, List.of(Direction.DOWN))))
                .ignoreVines().build());

        // Hand-built (see worldgen/tree): umbrella paulownia, vase-shaped myrtles
        register(context, PAULOWNIA_TREE_KEY, NTFeatures.PAULOWNIA_TREE.get(),
                hand(Blocks.OAK_LOG, NTBlocks.PAULOWNIA_LEAVES.get(), 8, 3.2F, 0.08F));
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
                new TwoLayersFeatureSize(1, 0, 2)).decorators(List.of(new AlterGroundDecorator(woodlandGround())))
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
                new RandomSpreadFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), ConstantInt.of(2), 70),
                new TwoLayersFeatureSize(1, 0, 2))
                .decorators(List.of(new SafeBeehiveDecorator(0.04F)))
                .ignoreVines().build());
        register(context, PISTACHIO_TREE_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(NTBlocks.PISTACHIO.log.get()),
                new BendingTrunkPlacer(4, 1, 1, 3, ConstantInt.of(1)),
                BlockStateProvider.simple(NTBlocks.PISTACHIO.leaves.get()),
                new BlobFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), 2),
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
                new ThreeLayersFeatureSize(1, 1, 0, 1, 2, OptionalInt.empty())).decorators(List.of(new AlterGroundDecorator(woodlandGround())))
                .ignoreVines().build());
        // Dead snag: a bare, forked, grey trunk with no leaves at all
        register(context, DEAD_SNAG_TREE_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.SPRUCE_LOG),
                new ForkingTrunkPlacer(4, 2, 2),
                BlockStateProvider.simple(Blocks.AIR),
                new BlobFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0), 0),
                new TwoLayersFeatureSize(1, 0, 1)).ignoreVines().build());

        // Ozark understory: small flowering dogwood (white) and redbud (pink) under the oaks
        register(context, DOGWOOD_TREE_KEY, Feature.TREE, understory(Blocks.DARK_OAK_LOG, NTBlocks.WHITE_MYRTLE_LEAVES.get()));
        register(context, REDBUD_TREE_KEY, Feature.TREE, understory(Blocks.OAK_LOG, Blocks.CHERRY_LEAVES));

        // The cherry keeps the cherry-style shape
        register(context, CHERRY_TREE_KEY, Feature.TREE, cherry(Blocks.CHERRY_LOG, Blocks.CHERRY_LEAVES, 0.1F));

        // =====================================================================================
        //  MEDITERRANEAN: Aegean, Maquis, Coastal Chaparral
        // =====================================================================================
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
        register(context, MAQUIS_SHRUB_KEY, Feature.TREE, shrub(Blocks.OAK_LOG, Blocks.OAK_LEAVES));

        // =====================================================================================
        //  JUNGLE AND RAINFOREST: Rainforest, Caldera Grotto, Fungal Reach
        // =====================================================================================
        // Hand-built (see worldgen/tree): tall canopy trees, a volcanic banyan, a mushroom-crowned sporecap
        register(context, TEAK_TREE_KEY, NTFeatures.CANOPY_TREE.get(),
                hand(NTBlocks.TEAK.log.get(), NTBlocks.TEAK.leaves.get(), 14, 5.0F, 0F));
        register(context, BALSA_TREE_KEY, NTFeatures.CANOPY_TREE.get(),
                hand(NTBlocks.BALSA.log.get(), NTBlocks.BALSA.leaves.get(), 11, 3.2F, 0F));
        // Cloud Forest emergent giants: dark mahogany, tall enough to rise out of the mist
        register(context, CLOUD_GIANT_TREE_KEY, NTFeatures.CANOPY_TREE.get(),
                hand(NTBlocks.MAHOGANY.log.get(), NTBlocks.MAHOGANY.leaves.get(), 20, 4.6F, 0F));
        // Gallery Forest: riverside trees with wide, flat, umbrella-shaped crowns in acacia wood (not the tall jungle teak
        // and balsa of the rainforest). Leafy vines hang from them. The "fig" has a forking trunk, the "crown" a thick one.
        register(context, GALLERY_FIG_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.ACACIA_LOG),
                new ForkingTrunkPlacer(7, 3, 3),
                BlockStateProvider.simple(Blocks.ACACIA_LEAVES),
                new AcaciaFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0)),
                new TwoLayersFeatureSize(1, 0, 2))
                .decorators(List.of(new LeaveVineDecorator(0.12F))).ignoreVines().build());
        register(context, GALLERY_CROWN_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.ACACIA_LOG),
                new DarkOakTrunkPlacer(6, 2, 1),
                BlockStateProvider.simple(Blocks.ACACIA_LEAVES),
                new DarkOakFoliagePlacer(ConstantInt.of(1), ConstantInt.of(0)),
                new ThreeLayersFeatureSize(1, 1, 0, 1, 2, OptionalInt.empty()))
                .decorators(List.of(new LeaveVineDecorator(0.1F))).ignoreVines().build());
        register(context, GALLERY_SHRUB_KEY, Feature.TREE, shrub(Blocks.ACACIA_LOG, Blocks.ACACIA_LEAVES));

        register(context, MAHOGANY_SHRUB_KEY, Feature.TREE, shrub(NTBlocks.MAHOGANY.log.get(), NTBlocks.MAHOGANY.leaves.get()));
        register(context, GROTTO_TREE_KEY, NTFeatures.CALDERA_BANYAN.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, FUNGAL_CANOPY_TREE, NTFeatures.SPORECAP_TREE.get(), NoneFeatureConfiguration.INSTANCE);

        // =====================================================================================
        //  ANDEAN HILLS
        // =====================================================================================
        // Twisted azalea tree with vines and the odd beehive
        register(context, ANDEAN_TREE_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.DARK_OAK_LOG),
                new BendingTrunkPlacer(2, 1, 1, 3, ConstantInt.of(1)),
                BlockStateProvider.simple(Blocks.AZALEA_LEAVES),
                new RandomSpreadFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), ConstantInt.of(2), 50),
                new TwoLayersFeatureSize(1, 0, 1))
                .decorators(List.of(new SafeBeehiveDecorator(0.20F), new TrunkVineDecorator(), new LeaveVineDecorator(0.25F)))
                .ignoreVines().build());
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

    /** Cherry-style tree (a Y-shaped trunk with a wide crown). */
    private static TreeConfiguration cherry(Block log, Block leaves, float beehiveChance) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(log),
                new CherryTrunkPlacer(7, 1, 0, ConstantInt.of(3), ConstantInt.of(2), UniformInt.of(-2, 0), ConstantInt.of(1)),
                BlockStateProvider.simple(leaves),
                new CherryFoliagePlacer(ConstantInt.of(4), ConstantInt.of(0), ConstantInt.of(5), 0.25f, 0.5f, 0.16666667f, 0.33333334f),
                new TwoLayersFeatureSize(1, 0, 2))
                .ignoreVines()
                .decorators(List.of(new SafeBeehiveDecorator(beehiveChance)))
                .build();
    }

    /** A small, bushy flowering tree: the same Y-shaped cherry trunk, only shorter and with a tighter crown. */
    private static TreeConfiguration understory(Block log, Block leaves) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(log),
                new CherryTrunkPlacer(5, 1, 0, ConstantInt.of(2), ConstantInt.of(2), UniformInt.of(-3, -2), UniformInt.of(-1, 0)),
                BlockStateProvider.simple(leaves),
                new CherryFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), ConstantInt.of(4), 0.25f, 0.5f, 0.16666667f, 0.33333334f),
                new TwoLayersFeatureSize(1, 0, 2))
                .ignoreVines()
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
                .decorators(List.of(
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
                .decorators(List.of(new AlterGroundDecorator(rootedGround())))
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
        return new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                .add(NTBlocks.BLUE_PODZOL.get().defaultBlockState(), 6)
                .add(Blocks.COARSE_DIRT.defaultBlockState(), 2)
                .add(Blocks.ROOTED_DIRT.defaultBlockState(), 1));
    }
}
