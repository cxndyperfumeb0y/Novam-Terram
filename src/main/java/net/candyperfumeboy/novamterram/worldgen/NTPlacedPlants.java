package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.*;
import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.*;

/** Where grass, flowers, mushrooms and other plants grow. The keys are listed in NTPlacedFeatures. */
final class NTPlacedPlants {
    /** Ground cover that should sit under the leaves, so it looks at the ground, not the treetops. */
    private static List<PlacementModifier> underCanopy(PlacementModifier howOften) {
        return List.of(howOften, InSquarePlacement.spread(), SurfaceWaterDepthFilter.forMaxDepth(0),
                HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), BiomeFilter.biome());
    }

    static void bootstrap(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        register(context, TALL_HIGHLAND_BAMBOO_PLACED, configured.getOrThrow(NTConfiguredFeatures.TALL_HIGHLAND_BAMBOO),
                List.of(
                        PlacementUtils.countExtra(1, 0.2f, 1),            // groves per chunk
                        InSquarePlacement.spread(),
                        CountPlacement.of(UniformInt.of(4, 7)),           // stalks per grove
                        RandomOffsetPlacement.horizontal(UniformInt.of(-3, 3)), // spread them out
                        SurfaceWaterDepthFilter.forMaxDepth(0),
                        PlacementUtils.HEIGHTMAP_TOP_SOLID,
                        BlockPredicateFilter.forPredicate(
                                BlockPredicate.wouldSurvive(Blocks.BAMBOO.defaultBlockState(), BlockPos.ZERO)),
                        BiomeFilter.biome()));

        // Silver Forest Flowers (Lily of the Valley & White Tulips)
        register(context, SILVER_FOREST_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.SILVER_FOREST_FLOWERS_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(4)));

        register(context, AUTUMNAL_LARGE_FERN, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 5, 0)));

        register(context, AUTUMNAL_DEAD_BUSH, configured.getOrThrow(VegetationFeatures.PATCH_DEAD_BUSH),
                onSurface(CountPlacement.of(4)));

        register(context, MYRTLE_TALL_GRASS, configured.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                onSurface(RarityFilter.onAverageOnceEvery(32)));

        // Low leafy oak shrubs for the forest understory (this used to be a single dead bush per chunk)
        register(context, FOREST_SHRUBS_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBELL_SHRUB),
                onDryGround(PlacementUtils.countExtra(3, 0.1f, 1)));

        // ---- Forest and Flower Forest ground cover ----------------------------------------------------
        // All of these read the same slow noise as the tree count (the "160" below matches it), so they line up:
        // positive counts mean "where the trees are dense", negative counts mean "where the trees thin out".

        // Light grass and tall grass in the open spots between stands of trees
        register(context, FOREST_CLEARING_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                onSurface(NoiseBasedCountPlacement.of(-8, 160.0D, 0.15D)));

        // Ferns under the thickest trees
        register(context, FOREST_FERNS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                underCanopy(NoiseBasedCountPlacement.of(5, 160.0D, -0.15D)));

        // Sweet berry bushes, scattered thinly
        register(context, FOREST_BERRIES_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_BERRY_BUSH),
                underCanopy(RarityFilter.onAverageOnceEvery(12)));

        // Mushroom clumps in the deepest shade
        register(context, FOREST_MUSHROOMS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_BROWN_MUSHROOM),
                underCanopy(NoiseBasedCountPlacement.of(4, 160.0D, -0.25D)));

        // Flower Forest meadows: wherever the trees thin out, wildflowers fill the gap
        register(context, FLOWER_MEADOW_PLACED, configured.getOrThrow(VegetationFeatures.FLOWER_FLOWER_FOREST),
                onSurface(NoiseBasedCountPlacement.of(-10, 160.0D, 0.05D)));
        register(context, FLOWER_MEADOW_TALL_PLACED, configured.getOrThrow(VegetationFeatures.FOREST_FLOWERS),
                onSurface(NoiseBasedCountPlacement.of(-4, 160.0D, 0.0D)));

        // Low acacia shrubs scattered through the Gallery Forest
        register(context, GALLERY_SHRUB_PLACED, configured.getOrThrow(NTConfiguredFeatures.GALLERY_SHRUB_KEY),
                onDryGround(PlacementUtils.countExtra(3, 0.1f, 2)));

        register(context, MYRTLE_MELON, configured.getOrThrow(VegetationFeatures.PATCH_MELON),
                onSurface(RarityFilter.onAverageOnceEvery(64)));

        register(context, ROYAL_TALL_GRASS, configured.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 5, 0)));

        register(context, BLUE_GROVE_LARGE_FERN, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                onSurface(RarityFilter.onAverageOnceEvery(8)));

        register(context, HEATH_DEAD_BUSH, configured.getOrThrow(VegetationFeatures.PATCH_DEAD_BUSH),
                onSurface(CountPlacement.of(4)));

        register(context, HEATH_PUMPKIN, configured.getOrThrow(VegetationFeatures.PATCH_PUMPKIN),
                onSurface(RarityFilter.onAverageOnceEvery(10)));

        register(context, HEATH_WATERLILY, configured.getOrThrow(VegetationFeatures.PATCH_WATERLILY),
                onSurface(CountPlacement.of(4)));

        register(context, HEATH_GRASS_PLAIN, configured.getOrThrow(VegetationFeatures.PATCH_GRASS),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 5, 10)));

        register(context, AEGEAN_SUNFLOWER, configured.getOrThrow(VegetationFeatures.PATCH_SUNFLOWER),
                onSurface(RarityFilter.onAverageOnceEvery(2)));

        register(context, AEGEAN_SUGAR_CANE, configured.getOrThrow(VegetationFeatures.PATCH_SUGAR_CANE),
                onSurface(CountPlacement.of(10)));

        register(context, HEATH_SCRUB_PLACED, configured.getOrThrow(NTConfiguredFeatures.HEATH_SCRUB_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        register(context, CHAPARRAL_POPPY_FIELD_PLACED, configured.getOrThrow(NTConfiguredFeatures.CHAPARRAL_POPPY_FIELD),
                onGround(RarityFilter.onAverageOnceEvery(7)));
        register(context, CHAPARRAL_SCRUB_PLACED, configured.getOrThrow(NTConfiguredFeatures.CHAPARRAL_SCRUB_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        register(context, CHAPARRAL_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.CHAPARRAL_FLOWERS),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        register(context, MAQUIS_SUNFLOWER, configured.getOrThrow(VegetationFeatures.PATCH_SUNFLOWER),
                onSurface(RarityFilter.onAverageOnceEvery(8)));

        register(context, MAQUIS_SUGAR_CANE, configured.getOrThrow(VegetationFeatures.PATCH_SUGAR_CANE),
                onSurface(CountPlacement.of(8)));

        register(context, RAINFOREST_MELON, configured.getOrThrow(VegetationFeatures.PATCH_MELON),
                onSurface(CountPlacement.of(2)));

        // Ozark Forest floor: grass and ferns, redbud blossom drifts, wild berries
        register(context, OZARK_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_GRASS),
                onSurface(CountPlacement.of(2)));
        register(context, OZARK_FERN_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                onSurface(RarityFilter.onAverageOnceEvery(4)));
        register(context, OZARK_REDBUD_PLACED, configured.getOrThrow(VegetationFeatures.FLOWER_CHERRY),
                onSurface(RarityFilter.onAverageOnceEvery(4)));
        register(context, OZARK_WILDFLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_GROVE_FLOWER_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(6)));
        register(context, OZARK_SAGE_PLACED, configured.getOrThrow(NTConfiguredFeatures.SILVER_SAGE_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(9)));
        register(context, OZARK_BLEEDING_HEART_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLEEDING_HEART_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(10)));
        register(context, OZARK_IRIS_PLACED, configured.getOrThrow(NTConfiguredFeatures.IRIS_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(12)));
        register(context, OZARK_BERRY_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_BERRY_BUSH),
                onSurface(RarityFilter.onAverageOnceEvery(10)));

        register(context, RAINFOREST_WATERLILY, configured.getOrThrow(VegetationFeatures.PATCH_WATERLILY),
                onSurface(CountPlacement.of(4)));

        // Sugar cane only grows next to water, so this puts reeds along the river banks
        register(context, RAINFOREST_SUGAR_CANE, configured.getOrThrow(VegetationFeatures.PATCH_SUGAR_CANE),
                onSurface(CountPlacement.of(3)));

        register(context, CYPRESS_WATERLILY, configured.getOrThrow(VegetationFeatures.PATCH_WATERLILY),
                onSurface(CountPlacement.of(10)));

        // Borrows HEATH_GRASS configured feature — slightly reduced density (10→7) vs Heath
        register(context, CYPRESS_GRASS_PLACED, configured.getOrThrow(NTConfiguredFeatures.HEATH_GRASS),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 5, 7)));

        // Added SurfaceWaterDepthFilter so lily pads place near water edges, not in open water
        register(context, MIRROR_WATERLILY, configured.getOrThrow(VegetationFeatures.PATCH_WATERLILY),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(1),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));

        register(context, MIRROR_DEAD_BUSH, configured.getOrThrow(VegetationFeatures.PATCH_DEAD_BUSH),
                onSurface(CountPlacement.of(1)));

        register(context, HUGE_MUSHROOM_RARE_PLACED, configured.getOrThrow(TreeFeatures.HUGE_BROWN_MUSHROOM),
                onSurface(RarityFilter.onAverageOnceEvery(20)));

        register(context, HUGE_MUSHROOM_COMMON_PLACED, configured.getOrThrow(TreeFeatures.HUGE_RED_MUSHROOM),
                onSurface(RarityFilter.onAverageOnceEvery(2)));

        register(context, MYRTLE_GRASS_PLACED, configured.getOrThrow(NTConfiguredFeatures.MYRTLE_GRASS_CONFIG),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 10, 3)));

        register(context, MYRTLE_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.MYRTLE_FLOWERS_CONFIG),
                onSurface(RarityFilter.onAverageOnceEvery(2)));

        register(context, MUSHROOM_PATCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.AUTUMNAL_MUSHROOM_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(4)));

        // Taiga grass and ferns (vanilla patches under our own keys, so they can't clash with other biomes' feature order)
        register(context, AUTUMNAL_TAIGA_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_TAIGA_GRASS),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));
        register(context, AUTUMNAL_FERN_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));

        register(context, AUTUMNAL_PUMPKIN_PLACED, configured.getOrThrow(NTConfiguredFeatures.AUTUMNAL_PUMPKIN_PATCH_CONFIG),
                onSurface(RarityFilter.onAverageOnceEvery(4)));

        register(context, AUTUMNAL_VEGETATION_PLACED, configured.getOrThrow(NTConfiguredFeatures.AUTUMNAL_VEGETATION_CONFIG),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 15, 4)));

        register(context, AUTUMNAL_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.AUTUMNAL_FLOWERS_CONFIG),
                onSurface(RarityFilter.onAverageOnceEvery(6)));

        register(context, FROSTED_REEDS_PLACED, configured.getOrThrow(NTConfiguredFeatures.FROSTED_REEDS_CONFIGURED),
                onSurface(CountPlacement.of(5)));

        register(context, AEGEAN_CORAL_PLACED, configured.getOrThrow(NTConfiguredFeatures.AEGEAN_CORAL),
                List.of(CountPlacement.of(20), InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome()));

        register(context, ROYAL_FLOWER_PATCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.ROYAL_FLOWER_PATCH_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));

        register(context, ALLIUM_PATCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.ALLIUM_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(8)));

        register(context, HEATH_WILDFLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.HEATH_WILDFLOWERS),
                onGround(RarityFilter.onAverageOnceEvery(3)));

        register(context, HEATHER_PATCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.HEATHER_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(4)));

        register(context, HEATHER_PETALS_PLACED, configured.getOrThrow(NTConfiguredFeatures.HEATHER_PETALS_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(2)));

        register(context, OXEYE_DAISY_PLACED, configured.getOrThrow(NTConfiguredFeatures.OXEYE_DAISY_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(14)));

        register(context, LAVENDER_PATCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.LAVENDER_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(4)));

        register(context, LAVENDER_PETALS_PLACED, configured.getOrThrow(NTConfiguredFeatures.LAVENDER_PETALS_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(2)));

        register(context, BLUE_GROVE_FLOWER_PATCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_GROVE_FLOWER_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(4)));

        register(context, BLUE_GROVE_MEADOW_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_GROVE_MEADOW),
                onGround(RarityFilter.onAverageOnceEvery(3)));
        register(context, BLUE_GROVE_BERRIES_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBERRY_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(10)));
        register(context, BLUE_MUSHROOM_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_MUSHROOM_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(6)));
        register(context, BLUE_FROST_MEADOW_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_FROST_MEADOW),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        register(context, BLUE_LUPINE_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_LUPINE_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(5)));
        register(context, BLUE_LICHEN_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_LICHEN_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        register(context, BLUE_SNOW_BOUGHS_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_SNOW_BOUGH),
                List.of(NoiseBasedCountPlacement.of(60, 80.0D, 0.3D), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING),
                        BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                                BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                BlockPredicate.matchesTag(new Vec3i(0, -1, 0), BlockTags.LEAVES))),
                        BiomeFilter.biome()));

        register(context, OZARK_FLOWER_PATCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_FLOWER_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(4)));

        register(context, ASTER_PETALS_PLACED, configured.getOrThrow(NTConfiguredFeatures.ASTER_PETALS_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(2)));

        register(context, BLUE_GROVE_GRASS_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_GROVE_GRASS),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 2, 5)));

        register(context, CYPRESS_LILY_PLACED, configured.getOrThrow(NTConfiguredFeatures.CYPRESS_LILY_PATCH),
                List.of(CountPlacement.of(4), InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(Direction.DOWN.getNormal(), Blocks.WATER)),
                        BiomeFilter.biome()));

        register(context, FEN_MUSHROOM_PLACED, configured.getOrThrow(NTConfiguredFeatures.FEN_MUSHROOM_PATCH),
                onSurface(CountPlacement.of(2)));

        register(context, FLORAL_FAIRY_RING_PLACED, configured.getOrThrow(NTConfiguredFeatures.FLORAL_FAIRY_RING),
                List.of(
                        // 10% chance per chunk to try and place a ring.
                        // This is much more reliable than once every 22 chunks.
                        PlacementUtils.countExtra(0, 0.1f, 1),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        // Ensure it only lands on dirt/grass (prevents rings on trees)
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesTag(Direction.DOWN.getNormal(), BlockTags.DIRT)),
                        BiomeFilter.biome()
                ));

        register(context, SILVER_SAGE_PLACED, configured.getOrThrow(NTConfiguredFeatures.SILVER_SAGE_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(2)));

        register(context, BLEEDING_HEART_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLEEDING_HEART_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(4)));

        register(context, IRIS_PLACED, configured.getOrThrow(NTConfiguredFeatures.IRIS_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(8)));

        register(context, HEATH_GRASS_PLACED, configured.getOrThrow(NTConfiguredFeatures.HEATH_GRASS),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 5, 10)));

        register(context, RAINFOREST_GRASS_PLACED, configured.getOrThrow(NTConfiguredFeatures.RAINFOREST_GRASS),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 5, 8)));

        register(context, ANDEAN_GRASS_PLACED, configured.getOrThrow(NTConfiguredFeatures.ANDEAN_GRASS),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 2, 4)));

        register(context, ANDEAN_VEGETATION_PLACED, configured.getOrThrow(NTConfiguredFeatures.ANDEAN_VEGETATION_PATCH),
                List.of(CountPlacement.of(8), InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome()));

        register(context, MEDITERRANEAN_GRASS_PLACED, configured.getOrThrow(NTConfiguredFeatures.MEDITERRANEAN_GRASS),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 4, 8)));

        register(context, SAFFRON_VEGETATION_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAFFRON_VEGETATION),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 8, 5)));

        // Crocus fields appear in broad areas (where the noise is high), a couple of dense patches per chunk there
        register(context, SAFFRON_CROCUS_FIELD_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAFFRON_CROCUS_FIELD),
                onSurface(NoiseThresholdCountPlacement.of(0.15D, 0, 2)));
        register(context, SAFFRON_POMEGRANATE_PLACED, configured.getOrThrow(NTConfiguredFeatures.POMEGRANATE_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(5)));
        register(context, SAFFRON_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAFFRON_FLOWERS_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(3)));

        register(context, AMBER_SANDS_VEGETATION_PLACED, configured.getOrThrow(NTConfiguredFeatures.AMBER_SANDS_VEGETATION),
                onSurface(CountPlacement.of(4)));

        register(context, FUNGAL_REACH_VEGETATION_PLACED, configured.getOrThrow(NTConfiguredFeatures.FUNGAL_REACH_VEGETATION),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 12, 5)));

        register(context, GROTTO_VEGETATION_PLACED, configured.getOrThrow(NTConfiguredFeatures.GROTTO_VEGETATION),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 15, 10)));

        // Leaf carpets. The number is how many random spots are tried per chunk;
        // only spots that are underneath the right leaves get a patch. Raise it for more carpet.
        register(context, CHANTERELLE_PLACED, configured.getOrThrow(NTConfiguredFeatures.CHANTERELLE_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(6)));
        register(context, AUTUMNAL_BRAMBLES_PLACED, configured.getOrThrow(NTConfiguredFeatures.AUTUMNAL_BRAMBLES),
                onSurface(RarityFilter.onAverageOnceEvery(14)));
        register(context, AUTUMNAL_LEAF_PILE_PLACED, configured.getOrThrow(NTConfiguredFeatures.AUTUMNAL_LEAF_PILE_KEY),
                underLeaves(8, NTBlocks.ORANGE_AUTUMNAL_LEAVES.get(), NTBlocks.YELLOW_AUTUMNAL_LEAVES.get(), NTBlocks.MAPLE.leaves.get()));

        register(context, GOLDEN_LEAF_PILE_PLACED, configured.getOrThrow(NTConfiguredFeatures.GOLDEN_LEAF_PILE_KEY),
                underLeaves(10, NTBlocks.YELLOW_AUTUMNAL_LEAVES.get()));

        register(context, MYRTLE_LEAF_PILE_PLACED, configured.getOrThrow(NTConfiguredFeatures.MYRTLE_LEAF_PILE_KEY),
                underLeaves(48, NTBlocks.WHITE_MYRTLE_LEAVES.get(), NTBlocks.RED_MYRTLE_LEAVES.get(),
                        NTBlocks.PURPLE_MYRTLE_LEAVES.get()));

        register(context, PAULOWNIA_LEAF_PILE_PLACED, configured.getOrThrow(NTConfiguredFeatures.PAULOWNIA_LEAF_PILE_KEY),
                underLeaves(6, NTBlocks.PAULOWNIA_LEAVES.get()));
    }

    /** Picks spots on the ground that have one of these leaf blocks somewhere overhead. */
    private static List<PlacementModifier> underLeaves(int tries, Block... leaves) {
        PlacementModifier toGround = HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES);
        return List.of(
                CountPlacement.of(tries),
                InSquarePlacement.spread(),
                toGround,
                // Look straight up for the leaves (this only passes if it finds them)...
                EnvironmentScanPlacement.scanningFor(Direction.UP, BlockPredicate.matchesBlocks(leaves),
                        BlockPredicate.replaceable(), 20),
                // ...then drop back down to the ground.
                toGround,
                BiomeFilter.biome());
    }
}
