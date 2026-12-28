package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.*;
import net.minecraft.world.level.material.Fluids;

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

        // Thaw Meadows: short fresh grass, wide flower drifts and tight crocus drifts
        register(context, THAW_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_GRASS),
                onSurface(CountPlacement.of(8)));
        register(context, THAW_TALL_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                onSurface(RarityFilter.onAverageOnceEvery(2)));
        register(context, THAW_FERN_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                onSurface(RarityFilter.onAverageOnceEvery(5)));
        register(context, THAW_FROST_BLOOM_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_FROST_MEADOW),
                withHeight(onGround(CountPlacement.of(2)), NTPlacementFilter.thawFrozen()));
        register(context, THAW_BLOOMS_PLACED, configured.getOrThrow(VegetationFeatures.FLOWER_PLAIN),
                onSurface(CountPlacement.of(2)));
        register(context, THAW_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.THAW_FLOWERS_KEY),
                onGround(CountPlacement.of(4)));
        register(context, THAW_CROCUS_PLACED, configured.getOrThrow(NTConfiguredFeatures.THAW_CROCUS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));

        register(context, THAW_SQUILL_PLACED, configured.getOrThrow(NTConfiguredFeatures.THAW_SQUILL_KEY),
                onGround(RarityFilter.onAverageOnceEvery(3)));
        register(context, SILVERBIRCH_RED_PLACED, configured.getOrThrow(NTConfiguredFeatures.SILVERBIRCH_RED_KEY),
                underCanopy(CountPlacement.of(2)));
        // Silverbirch Taiga floor: ferns, grass, white flowers, frost plants and bunchberry, all under the canopy
        register(context, SILVERBIRCH_FERN_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                underCanopy(CountPlacement.of(3)));
        register(context, SILVERBIRCH_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_GRASS),
                underCanopy(CountPlacement.of(4)));
        register(context, SILVERBIRCH_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.SILVERBIRCH_FLOWERS_KEY),
                underCanopy(CountPlacement.of(1)));
        register(context, SILVERBIRCH_SNOWBELLS_PLACED, configured.getOrThrow(NTConfiguredFeatures.SILVERBIRCH_SNOWBELLS_KEY),
                underCanopy(RarityFilter.onAverageOnceEvery(6)));
        // The glades: open ground away from any canopy gets flower drifts and tall grass
        register(context, SILVERBIRCH_GLADE_PLACED, configured.getOrThrow(NTConfiguredFeatures.SILVERBIRCH_FLOWERS_KEY),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), SurfaceWaterDepthFilter.forMaxDepth(0),
                        PlacementUtils.HEIGHTMAP_TOP_SOLID, NTPlacedTrees.clearOfCanopy(), BiomeFilter.biome()));
        register(context, SILVERBIRCH_MEADOW_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), SurfaceWaterDepthFilter.forMaxDepth(0),
                        PlacementUtils.HEIGHTMAP_TOP_SOLID, NTPlacedTrees.clearOfCanopy(), BiomeFilter.biome()));

        // Larch Muskeg: bog plants, bog blueberries and coarse sedge grass
        register(context, MUSKEG_PLANTS_PLACED, configured.getOrThrow(NTConfiguredFeatures.BOG_PLANTS_KEY),
                onGround(CountPlacement.of(2)));
        register(context, MUSKEG_BERRIES_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBERRY_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(4)));
        // Blackwood Forest: floor plants, mushrooms, huckleberries, ferns, and lilies on the lakes
        register(context, ANDEAN_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.ANDEAN_FLOWERS_KEY),
                onGround(CountPlacement.of(2)));
        register(context, ANDEAN_PUYA_PLACED, configured.getOrThrow(NTConfiguredFeatures.ANDEAN_PUYA_KEY),
                onGround(RarityFilter.onAverageOnceEvery(4)));
        register(context, MATORRAL_GRASS_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_GRASS_KEY),
                onSurface(CountPlacement.of(4)));
        register(context, MATORRAL_TALL_PLACED, configured.getOrThrow(NTConfiguredFeatures.MATORRAL_TALL_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(3)));
        register(context, MATORRAL_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.MATORRAL_FLOWERS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        register(context, RIVERINE_REEDS_PLACED, configured.getOrThrow(NTConfiguredFeatures.RIVERINE_REEDS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        register(context, MIOMBO_GROUND_PLACED, configured.getOrThrow(NTConfiguredFeatures.MIOMBO_GROUND_KEY),
                onSurface(CountPlacement.of(6)));
        register(context, MIOMBO_TALL_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_TALL_KEY),
                onGround(RarityFilter.onAverageOnceEvery(3)));
        register(context, MIOMBO_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.MIOMBO_FLOWERS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(3)));
        register(context, PRAIRIE_GRASS_PLACED, configured.getOrThrow(NTConfiguredFeatures.PRAIRIE_GRASS_KEY),
                onSurface(CountPlacement.of(7)));
        register(context, PRAIRIE_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.PRAIRIE_FLOWERS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        register(context, DESERT_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.DESERT_FLOWERS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(3)));
        register(context, SAHEL_GRASS_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAHEL_GRASS_KEY),
                onSurface(CountPlacement.of(4)));
        register(context, SAHEL_TALL_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_TALL_KEY),
                onGround(RarityFilter.onAverageOnceEvery(4)));
        register(context, SAVANNA_GRASS_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_GRASS_KEY),
                onSurface(CountPlacement.of(3)));
        register(context, SAVANNA_TALL_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_TALL_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(2)));
        register(context, SAVANNA_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_FLOWERS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(3)));
        register(context, BLACKWOOD_FLOOR_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLACKWOOD_FLOOR_KEY),
                underCanopy(CountPlacement.of(2)));
        register(context, BLACKWOOD_MUSHROOMS_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLACKWOOD_MUSHROOMS_KEY),
                underCanopy(CountPlacement.of(2)));
        register(context, BLACKWOOD_HUCKLEBERRY_PLACED, configured.getOrThrow(NTConfiguredFeatures.HUCKLEBERRY_PATCH),
                underCanopy(RarityFilter.onAverageOnceEvery(2)));
        register(context, BLACKWOOD_FERN_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                underCanopy(CountPlacement.of(2)));
        register(context, BLACKWOOD_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_GRASS),
                underCanopy(CountPlacement.of(2)));
        register(context, BLACKWOOD_LAKE_LILIES_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_WATERLILY),
                List.of(CountPlacement.of(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));
        register(context, MUSKEG_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_GRASS),
                onSurface(CountPlacement.of(2)));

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
                onSurface(NoiseBasedCountPlacement.of(-2, 160.0D, 0.15D)));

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

        // Low acacia shrubs scattered through the Riverine Oasis
        register(context, RIVERINE_SHRUB_PLACED, configured.getOrThrow(NTConfiguredFeatures.RIVERINE_SHRUB_KEY),
                onDryGround(PlacementUtils.countExtra(3, 0.1f, 2)));

        register(context, MYRTLE_MELON, configured.getOrThrow(VegetationFeatures.PATCH_MELON),
                onSurface(RarityFilter.onAverageOnceEvery(64)));

        register(context, ROYAL_TALL_GRASS, configured.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 5, 0)));

        register(context, BLUE_GROVE_LARGE_FERN, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                onSurface(RarityFilter.onAverageOnceEvery(8)));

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
                onSurface(RarityFilter.onAverageOnceEvery(2)));

        // Adirondack Highlands floor: grass, ferns and wild blueberries
        register(context, ADIRONDACK_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_GRASS),
                onSurface(CountPlacement.of(1)));
        register(context, ADIRONDACK_FERN_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                onSurface(RarityFilter.onAverageOnceEvery(3)));
        register(context, APPALACHIAN_COVE_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.COVE_WILDFLOWER_PATCH),
                withHeight(onGround(RarityFilter.onAverageOnceEvery(2)), NTPlacementFilter.below(APPALACHIAN_FIR_LINE + 10)));
        register(context, ADIRONDACK_BERRY_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBERRY_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(8)));

        // Appalachian Highlands floor: thick ferns, grass, woodland flowers and berries
        register(context, APPALACHIAN_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_GRASS),
                onSurface(CountPlacement.of(2)));
        register(context, APPALACHIAN_FERN_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                onSurface(RarityFilter.onAverageOnceEvery(2)));
        register(context, APPALACHIAN_FLOWER_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_FLOWER_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(5)));
        register(context, APPALACHIAN_BERRY_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_BERRY_BUSH),
                onSurface(RarityFilter.onAverageOnceEvery(24)));

        // Heath balds above the tree line: a wildflower meadow studded with azalea and blueberry thickets
        register(context, APPALACHIAN_BALD_SHRUBS_PLACED, configured.getOrThrow(NTConfiguredFeatures.APPALACHIAN_BALD_SHRUBS),
                withHeight(onGround(RarityFilter.onAverageOnceEvery(1)), NTPlacementFilter.atOrAbove(APPALACHIAN_TREELINE)));
        register(context, APPALACHIAN_BALD_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                withHeight(onSurface(CountPlacement.of(5)), NTPlacementFilter.atOrAbove(APPALACHIAN_TREELINE)));
        register(context, APPALACHIAN_BALD_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_FLOWER_PATCH),
                withHeight(onGround(CountPlacement.of(2)), NTPlacementFilter.atOrAbove(APPALACHIAN_TREELINE)));
        register(context, APPALACHIAN_BALD_BERRY_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBERRY_PATCH),
                withHeight(onSurface(RarityFilter.onAverageOnceEvery(2)), NTPlacementFilter.atOrAbove(APPALACHIAN_TREELINE)));

        // Ozark Forest floor: grass and ferns, redbud blossom drifts, wild berries
        register(context, OZARK_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_GRASS),
                onSurface(CountPlacement.of(2)));
        register(context, OZARK_FERN_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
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
                onSurface(CountPlacement.of(2)));

        // Sugar cane only grows next to water, so this puts reeds along the river banks
        register(context, RAINFOREST_SUGAR_CANE, configured.getOrThrow(VegetationFeatures.PATCH_SUGAR_CANE),
                onSurface(CountPlacement.of(2)));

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

        register(context, HUGE_MUSHROOM_COMMON_PLACED, configured.getOrThrow(TreeFeatures.HUGE_RED_MUSHROOM),
                onSurface(RarityFilter.onAverageOnceEvery(2)));

        register(context, MYRTLE_GRASS_PLACED, configured.getOrThrow(NTConfiguredFeatures.MYRTLE_GRASS_CONFIG),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 10, 3)));

        register(context, MYRTLE_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.MYRTLE_FLOWERS_CONFIG),
                onSurface(RarityFilter.onAverageOnceEvery(2)));

        register(context, MUSHROOM_PATCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.AUTUMNAL_MUSHROOM_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(4)));

        // Taiga grass and ferns (vanilla patches under our own keys, so they can't clash with other biomes' feature order)

        register(context, AUTUMNAL_PUMPKIN_PLACED, configured.getOrThrow(NTConfiguredFeatures.AUTUMNAL_PUMPKIN_PATCH_CONFIG),
                onSurface(RarityFilter.onAverageOnceEvery(4)));

        register(context, AUTUMNAL_VEGETATION_PLACED, configured.getOrThrow(NTConfiguredFeatures.AUTUMNAL_VEGETATION_CONFIG),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 15, 4)));

        register(context, AUTUMNAL_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.AUTUMNAL_FLOWERS_CONFIG),
                onSurface(RarityFilter.onAverageOnceEvery(6)));

        register(context, FROSTED_REEDS_PLACED, configured.getOrThrow(NTConfiguredFeatures.FROSTED_REEDS_CONFIGURED),
                onSurface(CountPlacement.of(5)));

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
                onGround(RarityFilter.onAverageOnceEvery(3)));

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

        register(context, BLUE_FERN_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                onSurface(RarityFilter.onAverageOnceEvery(2)));
        register(context, BLUE_GROVE_GRASS_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_GROVE_GRASS),
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 4, 7)));   // grass is the ground cover now

        register(context, CYPRESS_LILY_PLACED, configured.getOrThrow(NTConfiguredFeatures.CYPRESS_LILY_PATCH),
                List.of(CountPlacement.of(4), InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(Direction.DOWN.getNormal(), Blocks.WATER)),
                        BiomeFilter.biome()));

        // Fen-only copies of the vanilla swamp plants. Sharing the vanilla placed features with other biomes
        // causes "feature order cycle" crashes, so the fen gets its own.
        register(context, FEN_TALL_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                onSurface(CountPlacement.of(2)));
        register(context, FEN_FERN_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                onSurface(CountPlacement.of(1)));
        register(context, FEN_FLOWERS_PLACED, configured.getOrThrow(VegetationFeatures.FLOWER_SWAMP),
                onSurface(CountPlacement.of(1)));
        register(context, FEN_CANE_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_SUGAR_CANE),
                onSurface(CountPlacement.of(4)));
        register(context, FEN_REEDS_PLACED, configured.getOrThrow(NTConfiguredFeatures.FROSTED_REEDS_CONFIGURED),
                onSurface(CountPlacement.of(4)));

        register(context, FEN_MOSS_PLACED, configured.getOrThrow(NTConfiguredFeatures.FEN_MOSS),
                onSurface(CountPlacement.of(4)));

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
                onSurface(NoiseThresholdCountPlacement.of(-0.8D, 3, 5)));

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
                underLeaves(8, NTBlocks.YELLOW_AUTUMNAL_LEAVES.get(), NTBlocks.MAPLE.leaves.get()));

        // Each carpet only appears under leaves of its own colour
        register(context, MYRTLE_LEAF_PILE_PLACED, configured.getOrThrow(NTConfiguredFeatures.MYRTLE_LEAF_PILE_KEY),
                underLeaves(48, NTBlocks.WHITE_MYRTLE_LEAVES.get()));
        register(context, RED_MYRTLE_LEAF_PILE_PLACED, configured.getOrThrow(NTConfiguredFeatures.RED_MYRTLE_LEAF_PILE_KEY),
                underLeaves(48, NTBlocks.RED_MYRTLE_LEAVES.get()));
        register(context, PURPLE_MYRTLE_LEAF_PILE_PLACED, configured.getOrThrow(NTConfiguredFeatures.PURPLE_MYRTLE_LEAF_PILE_KEY),
                underLeaves(48, NTBlocks.PURPLE_MYRTLE_LEAVES.get()));

        register(context, PAULOWNIA_LEAF_PILE_PLACED, configured.getOrThrow(NTConfiguredFeatures.PAULOWNIA_LEAF_PILE_KEY),
                underLeaves(6, NTBlocks.PAULOWNIA_LEAVES.get()));

        // ---- Rivers, Myrtle Fields and Royal Forest (vanilla plants, placed by Novam Terram's own rules) ----
        placeRiversAndMeadows(context, configured);
    }

    private static Holder<ConfiguredFeature<?, ?>> vanilla(HolderGetter<ConfiguredFeature<?, ?>> configured, String name) {
        return configured.getOrThrow(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.withDefaultNamespace(name)));
    }

    /** Water at this offset from the spot being checked. */
    private static BlockPredicate waterAt(int x, int y, int z) {
        return BlockPredicate.matchesFluids(new Vec3i(x, y, z), List.of(Fluids.WATER));
    }

    /** Dry ground that has water within two blocks of it (a riverbank). */
    private static PlacementModifier riverbank() {
        return BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                BlockPredicate.not(waterAt(0, -1, 0)),
                BlockPredicate.anyOf(waterAt(1, -1, 0), waterAt(-1, -1, 0), waterAt(0, -1, 1), waterAt(0, -1, -1),
                        waterAt(2, -1, 0), waterAt(-2, -1, 0), waterAt(0, -1, 2), waterAt(0, -1, -2))));
    }

    /** Flat, solid ground in a ring {@code r} blocks out (so a pond placed here has dry, level banks all round). */
    private static PlacementModifier flatGround(int r) {
        int[][] spots = {{r, 0}, {-r, 0}, {0, r}, {0, -r}, {r, r}, {-r, -r}, {r, -r}, {-r, r}};
        java.util.List<BlockPredicate> checks = new java.util.ArrayList<>();
        for (int[] s : spots) {
            checks.add(BlockPredicate.solid(new Vec3i(s[0], -1, s[1])));
            checks.add(BlockPredicate.replaceable(new Vec3i(s[0], 0, s[1])));
        }
        return BlockPredicateFilter.forPredicate(BlockPredicate.allOf(checks));
    }

    private static PlacementModifier heightmap(Heightmap.Types type) {
        return HeightmapPlacement.onHeightmap(type);
    }

    private static PlacementModifier wouldSurvive(Block sapling) {
        return BlockPredicateFilter.forPredicate(BlockPredicate.wouldSurvive(sapling.defaultBlockState(), BlockPos.ZERO));
    }

    private static void placeRiversAndMeadows(BootstrapContext<PlacedFeature> context, HolderGetter<ConfiguredFeature<?, ?>> configured) {
        PlacementModifier square = InSquarePlacement.spread();
        PlacementModifier biome = BiomeFilter.biome();
        PlacementModifier surface = heightmap(Heightmap.Types.WORLD_SURFACE_WG);

        // -- Rivers --
        register(context, RIVER_KELP_POOLS, vanilla(configured, "kelp"),
                List.of(CountPlacement.of(10), square, heightmap(Heightmap.Types.OCEAN_FLOOR_WG),
                        BlockPredicateFilter.forPredicate(waterAt(0, 3, 0)), biome));
        register(context, RIVER_LILY_PADS, vanilla(configured, "patch_waterlily"),
                List.of(RarityFilter.onAverageOnceEvery(2), square, surface, biome));
        List<PlacementModifier> bankCane = List.of(CountPlacement.of(10), square, surface, riverbank(),
                RarityFilter.onAverageOnceEvery(3), biome);
        register(context, RIVER_BANK_CANE, vanilla(configured, "patch_sugar_cane"), bankCane);
        register(context, RIVER_BANK_REEDS, vanilla(configured, "patch_sugar_cane"), bankCane);
        register(context, RIVER_BANK_FERNS, vanilla(configured, "patch_large_fern"),
                List.of(CountPlacement.of(10), square, surface, riverbank(), RarityFilter.onAverageOnceEvery(3), biome));

        // -- Myrtle Fields --
        // Ponds only where the ground is flat all around, so the water never runs downhill
        register(context, MYRTLE_POND_PLACED, configured.getOrThrow(NTConfiguredFeatures.MYRTLE_POND_CONFIG),
                List.of(RarityFilter.onAverageOnceEvery(3), square, surface, flatGround(5),
                        RandomOffsetPlacement.vertical(ConstantInt.of(-1)), biome));
        // Groves of myrtle trees, shrubs, mossy stones and dry-grass patches
        register(context, MYRTLE_GROVES, configured.getOrThrow(NTConfiguredFeatures.MYRTLE_TREES_SELECTOR),
                List.of(RarityFilter.onAverageOnceEvery(7), square, CountPlacement.of(UniformInt.of(5, 9)),
                        RandomOffsetPlacement.horizontal(UniformInt.of(-5, 5)),
                        heightmap(Heightmap.Types.OCEAN_FLOOR), SurfaceWaterDepthFilter.forMaxDepth(0),
                        wouldSurvive(Blocks.OAK_SAPLING), biome));
        register(context, MYRTLE_SHRUBS, configured.getOrThrow(NTConfiguredFeatures.MYRTLE_SHRUB_CONFIG),
                List.of(RarityFilter.onAverageOnceEvery(5), square, CountPlacement.of(UniformInt.of(1, 2)),
                        RandomOffsetPlacement.horizontal(UniformInt.of(-3, 3)),
                        heightmap(Heightmap.Types.OCEAN_FLOOR), SurfaceWaterDepthFilter.forMaxDepth(0),
                        wouldSurvive(Blocks.OAK_SAPLING), biome));
        register(context, RED_MYRTLE_SHRUBS, configured.getOrThrow(NTConfiguredFeatures.RED_MYRTLE_SHRUB_CONFIG),
                List.of(RarityFilter.onAverageOnceEvery(7), square, CountPlacement.of(UniformInt.of(1, 2)),
                        RandomOffsetPlacement.horizontal(UniformInt.of(-3, 3)),
                        heightmap(Heightmap.Types.OCEAN_FLOOR), SurfaceWaterDepthFilter.forMaxDepth(0),
                        wouldSurvive(Blocks.OAK_SAPLING), biome));
        register(context, PURPLE_MYRTLE_SHRUBS, configured.getOrThrow(NTConfiguredFeatures.PURPLE_MYRTLE_SHRUB_CONFIG),
                List.of(RarityFilter.onAverageOnceEvery(7), square, CountPlacement.of(UniformInt.of(1, 2)),
                        RandomOffsetPlacement.horizontal(UniformInt.of(-3, 3)),
                        heightmap(Heightmap.Types.OCEAN_FLOOR), SurfaceWaterDepthFilter.forMaxDepth(0),
                        wouldSurvive(Blocks.OAK_SAPLING), biome));
        register(context, MYRTLE_BOULDERS, vanilla(configured, "forest_rock"),
                List.of(RarityFilter.onAverageOnceEvery(14), square, surface, biome));
        register(context, MYRTLE_DRY_PATCHES, configured.getOrThrow(NTConfiguredFeatures.MYRTLE_DRY_GRASS),
                List.of(RarityFilter.onAverageOnceEvery(4), square, surface, biome));
        register(context, MYRTLE_POND_LILIES, vanilla(configured, "patch_waterlily"),
                List.of(RarityFilter.onAverageOnceEvery(3), square, surface, biome));
        // Hedges: a few bushes bunched together
        register(context, MYRTLE_HEDGE_PLACED, configured.getOrThrow(NTConfiguredFeatures.MYRTLE_HEDGE_CONFIG),
                List.of(RarityFilter.onAverageOnceEvery(3), square, CountPlacement.of(UniformInt.of(3, 5)),
                        RandomOffsetPlacement.horizontal(UniformInt.of(-3, 3)),
                        heightmap(Heightmap.Types.OCEAN_FLOOR), SurfaceWaterDepthFilter.forMaxDepth(0),
                        wouldSurvive(Blocks.OAK_SAPLING), biome));
        register(context, MYRTLE_SWEET_BERRIES, vanilla(configured, "patch_berry_bush"),
                List.of(RarityFilter.onAverageOnceEvery(8), square, surface, biome));
        register(context, MYRTLE_BLUEBERRIES, configured.getOrThrow(NTConfiguredFeatures.BLUEBERRY_PATCH),
                List.of(RarityFilter.onAverageOnceEvery(10), square, surface, biome));
        register(context, MYRTLE_DRIFTS, configured.getOrThrow(NTConfiguredFeatures.MYRTLE_DRIFT_FLOWERS),
                List.of(CountPlacement.of(2), square, surface, biome));
        register(context, MYRTLE_BEE_TREES, configured.getOrThrow(NTConfiguredFeatures.MYRTLE_BEE_OAK),
                List.of(RarityFilter.onAverageOnceEvery(14), square, heightmap(Heightmap.Types.OCEAN_FLOOR),
                        SurfaceWaterDepthFilter.forMaxDepth(0), wouldSurvive(Blocks.OAK_SAPLING), biome));

        // -- Royal Forest --
        register(context, ROYAL_BOULDERS, vanilla(configured, "forest_rock"),
                List.of(RarityFilter.onAverageOnceEvery(5), square, surface, biome));
        register(context, ROYAL_GLADES, configured.getOrThrow(NTConfiguredFeatures.ROYAL_GLADE_FLOWERS),
                List.of(RarityFilter.onAverageOnceEvery(3), square, surface, biome));
        register(context, ROYAL_BROWN_MUSHROOMS, vanilla(configured, "patch_brown_mushroom"),
                List.of(RarityFilter.onAverageOnceEvery(7), square, heightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), biome));
        register(context, ROYAL_RED_MUSHROOMS, vanilla(configured, "patch_red_mushroom"),
                List.of(RarityFilter.onAverageOnceEvery(9), square, heightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), biome));
        register(context, ROYAL_CANOPY_TREES, configured.getOrThrow(NTConfiguredFeatures.ROYAL_TREES_SELECTOR),
                List.of(CountPlacement.of(2), square, SurfaceWaterDepthFilter.forMaxDepth(0),
                        heightmap(Heightmap.Types.OCEAN_FLOOR), wouldSurvive(Blocks.OAK_SAPLING), biome));
        register(context, ROYAL_VINES, vanilla(configured, "vines"),
                List.of(CountPlacement.of(60), square,
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(64), VerticalAnchor.absolute(110)), biome));
        register(context, ROYAL_PETAL_GROUND, configured.getOrThrow(NTConfiguredFeatures.PAULOWNIA_LEAF_PILE_KEY),
                List.of(CountPlacement.of(3), square, heightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), biome));
        register(context, ROYAL_GROVES, configured.getOrThrow(NTConfiguredFeatures.ROYAL_TREES_SELECTOR),
                List.of(RarityFilter.onAverageOnceEvery(8), square, CountPlacement.of(UniformInt.of(4, 7)),
                        RandomOffsetPlacement.horizontal(UniformInt.of(-5, 5)),
                        heightmap(Heightmap.Types.OCEAN_FLOOR), SurfaceWaterDepthFilter.forMaxDepth(0),
                        wouldSurvive(Blocks.OAK_SAPLING), biome));
        register(context, ROYAL_WISTERIA, configured.getOrThrow(NTConfiguredFeatures.WISTERIA_TREE_KEY),
                List.of(RarityFilter.onAverageOnceEvery(5), square, SurfaceWaterDepthFilter.forMaxDepth(0),
                        heightmap(Heightmap.Types.OCEAN_FLOOR), wouldSurvive(Blocks.OAK_SAPLING), biome));
        register(context, ROYAL_GRAND_TREES, configured.getOrThrow(NTConfiguredFeatures.PAULOWNIA_GRAND_TREE_KEY),
                List.of(RarityFilter.onAverageOnceEvery(9), square, SurfaceWaterDepthFilter.forMaxDepth(0),
                        heightmap(Heightmap.Types.OCEAN_FLOOR), wouldSurvive(Blocks.OAK_SAPLING), biome));
        register(context, ROYAL_LOGS_X, configured.getOrThrow(NTConfiguredFeatures.ROYAL_LOG_X_CONFIG),
                List.of(RarityFilter.onAverageOnceEvery(6), square, heightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        flatGround(2), biome));
        register(context, ROYAL_LOGS_Z, configured.getOrThrow(NTConfiguredFeatures.ROYAL_LOG_Z_CONFIG),
                List.of(RarityFilter.onAverageOnceEvery(6), square, heightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        flatGround(2), biome));
        register(context, ROYAL_MOSS, configured.getOrThrow(NTConfiguredFeatures.ROYAL_MOSS_CONFIG),
                List.of(CountPlacement.of(2), square, heightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), biome));
        register(context, ROYAL_BLUEBERRIES, configured.getOrThrow(NTConfiguredFeatures.BLUEBERRY_PATCH),
                List.of(RarityFilter.onAverageOnceEvery(7), square, surface, biome));
        register(context, ROYAL_AZALEAS, vanilla(configured, "azalea_tree"),
                List.of(RarityFilter.onAverageOnceEvery(10), square, SurfaceWaterDepthFilter.forMaxDepth(0),
                        heightmap(Heightmap.Types.OCEAN_FLOOR), wouldSurvive(Blocks.OAK_SAPLING), biome));
        register(context, ROYAL_GARDENS, configured.getOrThrow(NTConfiguredFeatures.ROYAL_GARDEN_FLOWERS),
                List.of(RarityFilter.onAverageOnceEvery(4), square, surface, biome));
        register(context, ROYAL_HUGE_RED, vanilla(configured, "huge_red_mushroom"),
                List.of(RarityFilter.onAverageOnceEvery(22), square, heightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        wouldSurvive(Blocks.RED_MUSHROOM), biome));
        register(context, ROYAL_HUGE_BROWN, vanilla(configured, "huge_brown_mushroom"),
                List.of(RarityFilter.onAverageOnceEvery(26), square, heightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        wouldSurvive(Blocks.BROWN_MUSHROOM), biome));
        register(context, ROYAL_ROOTS, configured.getOrThrow(NTConfiguredFeatures.ROYAL_ROOTS_CONFIG),
                List.of(CountPlacement.of(40), square,
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(60), VerticalAnchor.absolute(130)),
                        EnvironmentScanPlacement.scanningFor(Direction.UP, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12),
                        RandomOffsetPlacement.vertical(ConstantInt.of(-1)),
                        BlockPredicateFilter.forPredicate(BlockPredicate.wouldSurvive(Blocks.HANGING_ROOTS.defaultBlockState(), BlockPos.ZERO)),
                        biome));
        register(context, ROYAL_POND_PLACED, configured.getOrThrow(NTConfiguredFeatures.ROYAL_POND_CONFIG),
                List.of(RarityFilter.onAverageOnceEvery(4), square, surface, flatGround(4),
                        RandomOffsetPlacement.vertical(ConstantInt.of(-1)), biome));
        // -- Plains (vanilla-plus: the usual plains, with copses, lone oaks, flower drifts, ponds and berries) --
        register(context, PLAINS_COPSES, configured.getOrThrow(NTConfiguredFeatures.PLAINS_TREES_SELECTOR),
                List.of(RarityFilter.onAverageOnceEvery(12), square, CountPlacement.of(UniformInt.of(3, 5)),
                        RandomOffsetPlacement.horizontal(UniformInt.of(-3, 3)),
                        heightmap(Heightmap.Types.OCEAN_FLOOR), SurfaceWaterDepthFilter.forMaxDepth(0),
                        wouldSurvive(Blocks.OAK_SAPLING), biome));
        register(context, PLAINS_LONE_TREES, configured.getOrThrow(NTConfiguredFeatures.PLAINS_TREES_SELECTOR),
                List.of(RarityFilter.onAverageOnceEvery(5), square, SurfaceWaterDepthFilter.forMaxDepth(0),
                        heightmap(Heightmap.Types.OCEAN_FLOOR), wouldSurvive(Blocks.OAK_SAPLING), biome));
        register(context, PLAINS_WILDFLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.PLAINS_WILDFLOWERS),
                List.of(NoiseBasedCountPlacement.of(4, 120.0D, -0.1D), square, surface, biome));
        register(context, PLAINS_TALL_GRASS, vanilla(configured, "patch_tall_grass"),
                List.of(RarityFilter.onAverageOnceEvery(4), square, surface, biome));
        register(context, PLAINS_BERRIES, vanilla(configured, "patch_berry_bush"),
                List.of(RarityFilter.onAverageOnceEvery(24), square, surface, biome));
        register(context, PLAINS_POND_PLACED, configured.getOrThrow(NTConfiguredFeatures.MYRTLE_POND_CONFIG),
                List.of(RarityFilter.onAverageOnceEvery(10), square, surface, flatGround(5),
                        RandomOffsetPlacement.vertical(ConstantInt.of(-1)), biome));
        register(context, PLAINS_BOULDERS, vanilla(configured, "forest_rock"),
                List.of(RarityFilter.onAverageOnceEvery(18), square, surface, biome));
        register(context, ROYAL_SPRINGS, vanilla(configured, "spring_water"),
                List.of(CountPlacement.of(20), square,
                        HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(192)), biome));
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
