package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BambooLeaves;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.*;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BushFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.NoiseProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures.*;

/** Grass, flowers, mushrooms and other plant patches. The keys are listed in NTConfiguredFeatures. */
final class NTConfiguredPlants {
    static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {

        // A single stalk, 7 to 11 tall, with leaves at the top
        register(context, TALL_HIGHLAND_BAMBOO, Feature.BLOCK_COLUMN, new BlockColumnConfiguration(
                List.of(
                        BlockColumnConfiguration.layer(UniformInt.of(4, 8), bamboo(BambooLeaves.NONE)),
                        BlockColumnConfiguration.layer(ConstantInt.of(1), bamboo(BambooLeaves.SMALL)),
                        BlockColumnConfiguration.layer(ConstantInt.of(2), bamboo(BambooLeaves.LARGE))),
                Direction.UP,
                BlockPredicate.ONLY_IN_AIR_PREDICATE,
                true)); // if there isn't room, keep the leafy tip

        // Silver Undergrowth (White Flowers)
        register(context, SILVER_FOREST_FLOWERS_KEY, Feature.FLOWER,
                patch(32, 7, 3, mix()
                        .add(Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), 2)
                        .add(Blocks.WHITE_TULIP.defaultBlockState(), 1)));



        register(context, MYRTLE_GRASS_CONFIG, Feature.RANDOM_PATCH,
                patch(32, 7, 3, BlockStateProvider.simple(Blocks.SHORT_GRASS)));

        register(context, HEATH_GRASS, Feature.RANDOM_PATCH,
                patch(96, 7, 3, BlockStateProvider.simple(Blocks.SHORT_GRASS)));

        register(context, BLUE_GROVE_GRASS, Feature.RANDOM_PATCH,
                patch(48, 7, 3, mix()
                        .add(Blocks.SHORT_GRASS.defaultBlockState(), 80)
                        .add(Blocks.FERN.defaultBlockState(), 20)));


        // Revamped savanna: long grass with dry tufts and a scatter of warm flowers
        // Andean Hills: alpine flowers and cushion plants, and the rare tall puya
        register(context, ANDEAN_FLOWERS_KEY, Feature.RANDOM_PATCH,
                patch(32, 6, 2, mix()
                        .add(NTBlocks.ALPINE_GENTIAN.get().defaultBlockState(), 6)
                        .add(NTBlocks.YARETA.get().defaultBlockState(), 5)
                        .add(Blocks.CORNFLOWER.defaultBlockState(), 2)
                        .add(Blocks.AZURE_BLUET.defaultBlockState(), 2)));
        // Matorral Hills: golden broom, wild lavender and rosemary between the bushes; pampas grass and puya stand tall above them
        register(context, MATORRAL_FLOWERS_KEY, Feature.RANDOM_PATCH,
                patch(36, 6, 2, mix()
                        .add(NTBlocks.GOLDEN_BROOM.get().defaultBlockState(), 6)
                        .add(NTBlocks.WILD_LAVENDER.get().defaultBlockState(), 8)
                        .add(NTBlocks.ROSEMARY.get().defaultBlockState(), 6)
                        .add(NTBlocks.AGAVE.get().defaultBlockState(), 3)
                        .add(Blocks.SHORT_GRASS.defaultBlockState(), 8)))
        ;
        register(context, MATORRAL_TALL_KEY, Feature.RANDOM_PATCH,
                patch(36, 6, 2, mix()
                        .add(NTBlocks.PAMPAS_GRASS.get().defaultBlockState(), 8)
                        .add(NTBlocks.PUYA.get().defaultBlockState(), 2)));
        register(context, ANDEAN_PUYA_KEY, Feature.RANDOM_PATCH,
                patch(14, 4, 2, BlockStateProvider.simple(NTBlocks.PUYA.get().defaultBlockState())));
        register(context, SAVANNA_GRASS_KEY, Feature.RANDOM_PATCH,
                patch(64, 7, 3, mix()
                        .add(Blocks.SHORT_GRASS.defaultBlockState(), 80)
                        .add(Blocks.FERN.defaultBlockState(), 6)
                        .add(Blocks.DEAD_BUSH.defaultBlockState(), 3)));
        register(context, SAVANNA_FLOWERS_KEY, Feature.RANDOM_PATCH,
                patch(20, 6, 2, mix()
                        .add(Blocks.DANDELION.defaultBlockState(), 5)
                        .add(Blocks.ORANGE_TULIP.defaultBlockState(), 3)
                        .add(Blocks.OXEYE_DAISY.defaultBlockState(), 3)
                        .add(Blocks.POPPY.defaultBlockState(), 2)
                        .add(NTBlocks.PROTEA.get().defaultBlockState(), 5)
                        .add(NTBlocks.RED_ALOE.get().defaultBlockState(), 4)));
        // Sahel: thin dry grass, dead bushes and the odd red aloe
        // Miombo: dry leaf-litter ground of short grass and ferns, and torch lilies, proteas and aloes in the clearings
        // Riverine Oasis: cattail beds along the banks
        register(context, RIVERINE_REEDS_KEY, Feature.RANDOM_PATCH,
                patch(36, 5, 2, mix()
                        .add(NTBlocks.CATTAIL.get().defaultBlockState(), 1)))
        ;
        register(context, MIOMBO_GROUND_KEY, Feature.RANDOM_PATCH,
                patch(48, 7, 3, mix()
                        .add(Blocks.SHORT_GRASS.defaultBlockState(), 60)
                        .add(Blocks.FERN.defaultBlockState(), 14)
                        .add(Blocks.TALL_GRASS.defaultBlockState(), 6)
                        .add(Blocks.DEAD_BUSH.defaultBlockState(), 4)))
        ;
        register(context, MIOMBO_FLOWERS_KEY, Feature.RANDOM_PATCH,
                patch(24, 6, 2, mix()
                        .add(NTBlocks.TORCH_LILY.get().defaultBlockState(), 6)
                        .add(NTBlocks.PROTEA.get().defaultBlockState(), 4)
                        .add(NTBlocks.RED_ALOE.get().defaultBlockState(), 3)
                        .add(Blocks.OXEYE_DAISY.defaultBlockState(), 2)));
        // Prairie Scrub: short grass and tall grass, with sagebrush, blanket flowers and yucca between
        register(context, PRAIRIE_GRASS_KEY, Feature.RANDOM_PATCH,
                patch(64, 7, 3, mix()
                        .add(Blocks.SHORT_GRASS.defaultBlockState(), 80)
                        .add(Blocks.TALL_GRASS.defaultBlockState(), 14)))
        ;
        register(context, PRAIRIE_FLOWERS_KEY, Feature.RANDOM_PATCH,
                patch(28, 6, 2, mix()
                        .add(NTBlocks.PURPLE_CONEFLOWER.get().defaultBlockState(), 8)
                        .add(NTBlocks.PRAIRIE_CLOVER.get().defaultBlockState(), 7)
                        .add(NTBlocks.BLANKET_FLOWER.get().defaultBlockState(), 6)
                        .add(NTBlocks.SAGEBRUSH.get().defaultBlockState(), 3)
                        .add(Blocks.DANDELION.defaultBlockState(), 3)))
        ;
        // Desert: marigolds and prickly pears among the dead bushes
        register(context, DESERT_FLOWERS_KEY, Feature.RANDOM_PATCH,
                patch(20, 6, 2, mix()
                        .add(NTBlocks.DESERT_MARIGOLD.get().defaultBlockState(), 6)
                        .add(NTBlocks.PRICKLY_PEAR.get().defaultBlockState(), 5)
                        .add(Blocks.DEAD_BUSH.defaultBlockState(), 5)))
        ;
        register(context, SAHEL_GRASS_KEY, Feature.RANDOM_PATCH,
                patch(40, 7, 3, mix()
                        .add(Blocks.SHORT_GRASS.defaultBlockState(), 75)
                        .add(Blocks.DEAD_BUSH.defaultBlockState(), 12)
                        .add(NTBlocks.RED_ALOE.get().defaultBlockState(), 2)));
        register(context, SAVANNA_TALL_KEY, Feature.RANDOM_PATCH,
                patch(40, 6, 2, mix()
                        .add(NTBlocks.ELEPHANT_GRASS.get().defaultBlockState(), 7)
                        .add(NTBlocks.TORCH_LILY.get().defaultBlockState(), 2)));

        register(context, RAINFOREST_GRASS, Feature.RANDOM_PATCH,
                patch(40, 6, 2, mix()
                        .add(Blocks.SHORT_GRASS.defaultBlockState(), 70)
                        .add(Blocks.FERN.defaultBlockState(), 30)));

        register(context, ANDEAN_GRASS, Feature.RANDOM_PATCH,
                patch(24, 5, 2, BlockStateProvider.simple(Blocks.SHORT_GRASS)));

        register(context, MEDITERRANEAN_GRASS, Feature.RANDOM_PATCH,
                patch(48, 7, 3, BlockStateProvider.simple(Blocks.SHORT_GRASS)));

        register(context, AUTUMNAL_VEGETATION_CONFIG, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(32, 7, 3,
                        PlacementUtils.filtered(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(new WeightedStateProvider(
                                        SimpleWeightedRandomList.<BlockState>builder()
                                                .add(Blocks.SHORT_GRASS.defaultBlockState(), 6)
                                                .add(Blocks.FERN.defaultBlockState(), 2)
                                                .add(NTBlocks.BRACKEN.get().defaultBlockState(), 5)
                                                .add(Blocks.LARGE_FERN.defaultBlockState(), 1)
                                                .add(Blocks.TALL_GRASS.defaultBlockState(), 2)
                                                .add(Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 3), 1))),
                                BlockPredicate.ONLY_IN_AIR_PREDICATE)));

        // Moss carpet will happily sit on top of grass and flowers (and look like it's floating),
        // so every plant in this mix has to have a solid block under it.
        register(context, ANDEAN_VEGETATION_PATCH, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(64, 8, 3,
                        PlacementUtils.filtered(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(new WeightedStateProvider(mix()
                                        .add(Blocks.SHORT_GRASS.defaultBlockState(), 40)
                                        .add(Blocks.DEAD_BUSH.defaultBlockState(), 30)
                                        .add(NTBlocks.BROMELIAD.get().defaultBlockState(), 7)
                                        .add(Blocks.CORNFLOWER.defaultBlockState(), 5)
                                        .add(Blocks.MOSS_CARPET.defaultBlockState(), 15))),
                                BlockPredicate.allOf(
                                        BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                        BlockPredicate.hasSturdyFace(new Vec3i(0, -1, 0), Direction.UP)))));

        // Dry steppe ground cover: short and tall grass with the odd dead bush (no ferns: this is not a wet forest)
        register(context, SAFFRON_VEGETATION, Feature.RANDOM_PATCH,
                patch(64, 7, 3, mix()
                        .add(Blocks.SHORT_GRASS.defaultBlockState(), 70)
                        .add(Blocks.TALL_GRASS.defaultBlockState(), 14)
                        .add(Blocks.DEAD_BUSH.defaultBlockState(), 6)));

        // The saffron fields themselves: dense sheets of violet crocus in the flat, open ground
        register(context, SAFFRON_CROCUS_FIELD, Feature.RANDOM_PATCH,
                patch(72, 5, 1, mix()
                        .add(NTBlocks.SAFFRON_CROCUS.get().defaultBlockState(), 9)
                        .add(Blocks.SHORT_GRASS.defaultBlockState(), 2)));

        // Steppe wildflowers: wild tulips, poppies and cornflowers with the hardy herbs
        register(context, SAFFRON_FLOWERS_PATCH, Feature.FLOWER,
                patch(40, 6, 2, mix()
                        .add(Blocks.RED_TULIP.defaultBlockState(), 3)
                        .add(Blocks.ORANGE_TULIP.defaultBlockState(), 2)
                        .add(Blocks.POPPY.defaultBlockState(), 3)
                        .add(Blocks.CORNFLOWER.defaultBlockState(), 1)
                        .add(NTBlocks.LAVENDER.get().defaultBlockState(), 2)
                        .add(NTBlocks.SILVER_SAGE.get().defaultBlockState(), 2)
                        .add(NTBlocks.THISTLE.get().defaultBlockState(), 1)));

        register(context, AMBER_SANDS_VEGETATION, Feature.RANDOM_PATCH,
                patch(32, 7, 3, mix()
                        .add(Blocks.DEAD_BUSH.defaultBlockState(), 50)
                        .add(Blocks.FERN.defaultBlockState(), 20)));

        register(context, FUNGAL_REACH_VEGETATION, Feature.RANDOM_PATCH,
                patch(80, 7, 3, mix()
                        .add(Blocks.FERN.defaultBlockState(), 40)
                        .add(Blocks.RED_MUSHROOM.defaultBlockState(), 20)
                        .add(Blocks.BROWN_MUSHROOM.defaultBlockState(), 20)
                        .add(Blocks.SHORT_GRASS.defaultBlockState(), 20)));

        register(context, GROTTO_VEGETATION, Feature.RANDOM_PATCH,
                patch(96, 10, 3, mix()
                        .add(Blocks.SHORT_GRASS.defaultBlockState(), 50)
                        .add(Blocks.FERN.defaultBlockState(), 30)
                        .add(Blocks.LARGE_FERN.defaultBlockState(), 10)
                        .add(Blocks.PINK_PETALS.defaultBlockState().setValue(PinkPetalsBlock.AMOUNT, 3), 10)
                        .add(Blocks.BLUE_ORCHID.defaultBlockState(), 5)
                        .add(Blocks.SPORE_BLOSSOM.defaultBlockState(), 2)));

        // so the two placed variants actually differ visually
        register(context, AUTUMNAL_MUSHROOM_PATCH, Feature.RANDOM_PATCH,
                patch(32, 7, 3, mix()
                        .add(Blocks.BROWN_MUSHROOM.defaultBlockState(), 2)
                        .add(Blocks.RED_MUSHROOM.defaultBlockState(), 1)));

        // Cypress Fen: moss carpeting the mud banks
        register(context, FEN_MOSS, Feature.RANDOM_PATCH,
                groundedPatch(48, 6, 2, BlockStateProvider.simple(Blocks.MOSS_CARPET)));

        register(context, FEN_MUSHROOM_PATCH, Feature.RANDOM_PATCH,
                patch(16, 4, 2, mix()
                        .add(Blocks.BROWN_MUSHROOM.defaultBlockState(), 2)
                        .add(Blocks.RED_MUSHROOM.defaultBlockState(), 1)));

        register(context, MYRTLE_FLOWERS_CONFIG, Feature.FLOWER,
                patch(64, 6, 2, mix()
                        .add(Blocks.BLUE_ORCHID.defaultBlockState(), 2)
                        .add(Blocks.ALLIUM.defaultBlockState(), 1)
                        .add(Blocks.OXEYE_DAISY.defaultBlockState(), 1)));

        // Pomegranate shrubs: ripe or nearly ripe, in small clumps
        register(context, POMEGRANATE_PATCH, Feature.RANDOM_PATCH,
                patch(6, 3, 1, new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                        .add(NTBlocks.POMEGRANATE_SHRUB.get().defaultBlockState()
                                .setValue(net.candyperfumeboy.novamterram.block.custom.FruitBushBlock.AGE, 3), 3)
                        .add(NTBlocks.POMEGRANATE_SHRUB.get().defaultBlockState()
                                .setValue(net.candyperfumeboy.novamterram.block.custom.FruitBushBlock.AGE, 2), 2))));

        // Chanterelles: small golden clusters on the shaded forest floor
        register(context, CHANTERELLE_PATCH, Feature.RANDOM_PATCH,
                patch(10, 4, 1, BlockStateProvider.simple(NTBlocks.CHANTERELLE.get())));

        register(context, AUTUMNAL_FLOWERS_CONFIG, Feature.FLOWER,
                patch(64, 6, 2, mix()
                        .add(NTBlocks.GOLDENROD.get().defaultBlockState(), 4)
                        .add(NTBlocks.AUTUMN_CROCUS.get().defaultBlockState(), 3)
                        .add(Blocks.ORANGE_TULIP.defaultBlockState(), 1)));

        register(context, ROYAL_FLOWER_PATCH_KEY, Feature.FLOWER,
                patch(48, 6, 2, mix()
                        .add(Blocks.POPPY.defaultBlockState(), 2)
                        .add(Blocks.DANDELION.defaultBlockState(), 1)));

        register(context, BLUE_GROVE_FLOWER_PATCH, Feature.FLOWER,
                patch(48, 6, 2, mix()
                        .add(NTBlocks.ASTER.get().defaultBlockState(), 4)
                        .add(NTBlocks.TRILLIUM.get().defaultBlockState(), 3)
                        .add(NTBlocks.THISTLE.get().defaultBlockState(), 1)));

        // A varied cold meadow for the grove floor: blue and white flowers among the asters
        register(context, BLUE_GROVE_MEADOW, Feature.FLOWER,
                patch(40, 6, 2, mix()
                        .add(Blocks.CORNFLOWER.defaultBlockState(), 4)
                        .add(Blocks.AZURE_BLUET.defaultBlockState(), 3)
                        .add(Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), 2)
                        .add(NTBlocks.SILVER_SAGE.get().defaultBlockState(), 3)
                        .add(NTBlocks.WILD_COLUMBINE.get().defaultBlockState(), 2)
                        .add(NTBlocks.BLEEDING_HEART.get().defaultBlockState(), 1)));

        // Chaparral wildflowers: poppies, lavender, sage, goldenrod and thistle among the scrub
        register(context, CHAPARRAL_FLOWERS, Feature.FLOWER,
                patch(40, 7, 2, mix()
                        .add(Blocks.POPPY.defaultBlockState(), 5)
                        .add(NTBlocks.LAVENDER.get().defaultBlockState(), 4)
                        .add(NTBlocks.SILVER_SAGE.get().defaultBlockState(), 4)
                        .add(NTBlocks.GOLDENROD.get().defaultBlockState(), 3)
                        .add(NTBlocks.THISTLE.get().defaultBlockState(), 2)));
        // Heath scrub: gorse, bracken and ferns among the grass
        register(context, HEATH_SCRUB_PATCH, Feature.RANDOM_PATCH,
                patch(44, 6, 2, new WeightedStateProvider(mix()
                        .add(NTBlocks.GORSE.get().defaultBlockState(), 5)
                        .add(NTBlocks.BRACKEN.get().defaultBlockState(), 5)
                        .add(Blocks.FERN.defaultBlockState(), 2)
                        .add(NTBlocks.THISTLE.get().defaultBlockState(), 1))));
        register(context, CHAPARRAL_POPPY_FIELD, Feature.RANDOM_PATCH,
                patch(60, 7, 2, BlockStateProvider.simple(NTBlocks.CALIFORNIA_POPPY.get().defaultBlockState())));
        register(context, CHAPARRAL_SCRUB_PATCH, Feature.RANDOM_PATCH,
                patch(48, 6, 2, new WeightedStateProvider(mix()
                        .add(NTBlocks.SAGEBRUSH.get().defaultBlockState(), 5)
                        .add(NTBlocks.DRY_GRASS.get().defaultBlockState(), 5)
                        .add(NTBlocks.AGAVE.get().defaultBlockState(), 1))));
        // Plains wildflowers: the bright, common flowers of open grassland, in loose drifts
        register(context, PLAINS_WILDFLOWERS, Feature.FLOWER,
                patch(48, 7, 2, mix()
                        .add(Blocks.DANDELION.defaultBlockState(), 4)
                        .add(Blocks.POPPY.defaultBlockState(), 3)
                        .add(Blocks.CORNFLOWER.defaultBlockState(), 3)
                        .add(Blocks.OXEYE_DAISY.defaultBlockState(), 4)
                        .add(Blocks.AZURE_BLUET.defaultBlockState(), 2)
                        .add(Blocks.RED_TULIP.defaultBlockState(), 1)
                        .add(Blocks.WHITE_TULIP.defaultBlockState(), 1)
                        .add(Blocks.PINK_TULIP.defaultBlockState(), 1)));
        // Heath wildflowers: the pale and blue flowers of open moorland, beside the heather
        register(context, HEATH_WILDFLOWERS, Feature.FLOWER,
                patch(40, 7, 2, mix()
                        .add(Blocks.CORNFLOWER.defaultBlockState(), 4)
                        .add(Blocks.OXEYE_DAISY.defaultBlockState(), 4)
                        .add(Blocks.AZURE_BLUET.defaultBlockState(), 3)
                        .add(Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), 1)));
        register(context, BLUE_MUSHROOM_PATCH, Feature.RANDOM_PATCH,
                patch(24, 4, 2, new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                        .add(Blocks.BROWN_MUSHROOM.defaultBlockState(), 3)
                        .add(Blocks.RED_MUSHROOM.defaultBlockState(), 1))));
        // Blue Grove flora: cold-loving flowers, tall lupines, blueberry thickets and lichen mats
        register(context, BLUE_FROST_MEADOW, Feature.FLOWER,
                patch(36, 6, 2, mix()
                        .add(NTBlocks.GLACIER_LILY.get().defaultBlockState(), 4)
                        .add(NTBlocks.FROSTBELL.get().defaultBlockState(), 4)
                        .add(NTBlocks.FROST_FERN.get().defaultBlockState(), 3)));
        register(context, BLUE_LUPINE_PATCH, Feature.RANDOM_PATCH,
                patch(40, 5, 2, BlockStateProvider.simple(NTBlocks.FROST_LUPINE.get().defaultBlockState())));
        // Thaw Meadows: snowdrops, crocuses and pasqueflowers coming up through the melt
        register(context, THAW_FLOWERS_KEY, Feature.FLOWER,
                patch(48, 7, 2, mix()
                        .add(NTBlocks.SNOWDROP.get().defaultBlockState(), 5)
                        .add(NTBlocks.VIOLET_CROCUS.get().defaultBlockState(), 5)
                        .add(NTBlocks.GOLDEN_CROCUS.get().defaultBlockState(), 4)
                        .add(NTBlocks.PASQUEFLOWER.get().defaultBlockState(), 3)
                        .add(NTBlocks.COLTSFOOT.get().defaultBlockState(), 3)
                        .add(NTBlocks.SIBERIAN_SQUILL.get().defaultBlockState(), 3)));
        // ...blue squill carpets, the way they cover old meadows...
        register(context, THAW_SQUILL_KEY, Feature.RANDOM_PATCH,
                patch(90, 4, 1, mix()
                        .add(NTBlocks.SIBERIAN_SQUILL.get().defaultBlockState(), 5)
                        .add(NTBlocks.SNOWDROP.get().defaultBlockState(), 1)));
        // ...and the crocus drifts: tight clusters of a few dozen, the way they come up in old turf
        register(context, THAW_CROCUS_KEY, Feature.RANDOM_PATCH,
                patch(64, 3, 1, mix()
                        .add(NTBlocks.VIOLET_CROCUS.get().defaultBlockState(), 3)
                        .add(NTBlocks.GOLDEN_CROCUS.get().defaultBlockState(), 1)));
        // Larch Muskeg: cotton grass and sundews on the moss and peat
        register(context, BOG_PLANTS_KEY, Feature.RANDOM_PATCH,
                patch(34, 5, 2, mix()
                        .add(NTBlocks.COTTON_GRASS.get().defaultBlockState(), 6)
                        .add(NTBlocks.SUNDEW.get().defaultBlockState(), 3)
                        .add(Blocks.FERN.defaultBlockState(), 1)));
        // ...and Labrador tea, the low evergreen bog shrub with white flower heads
        register(context, BOG_TEA_KEY, Feature.RANDOM_PATCH,
                patch(40, 5, 2, mix()
                        .add(NTBlocks.LABRADOR_TEA.get().defaultBlockState(), 6)
                        .add(Blocks.FERN.defaultBlockState(), 1)));
        // Silverbirch Taiga floor: white spring flowers, and the frost plants of the shaded snow
        register(context, SILVERBIRCH_FLOWERS_KEY, Feature.FLOWER,
                patch(30, 6, 2, mix()
                        .add(Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), 3)
                        .add(Blocks.WHITE_TULIP.defaultBlockState(), 2)
                        .add(Blocks.AZURE_BLUET.defaultBlockState(), 2)
                        .add(NTBlocks.SNOWDROP.get().defaultBlockState(), 3)));
        // The red of the forest floor, against the white trunks: cardinal flowers, poppies, red tulips, baneberry, lingonberry
        register(context, SILVERBIRCH_RED_KEY, Feature.FLOWER,
                patch(42, 6, 3, mix()
                        .add(NTBlocks.CARDINAL_FLOWER.get().defaultBlockState(), 4)
                        .add(Blocks.POPPY.defaultBlockState(), 3)
                        .add(Blocks.RED_TULIP.defaultBlockState(), 2)
                        .add(NTBlocks.RED_BANEBERRY.get().defaultBlockState(), 4)
                        .add(NTBlocks.LINGONBERRY.get().defaultBlockState(), 3)));
        register(context, SILVERBIRCH_SNOWBELLS_KEY, Feature.FLOWER,
                patch(24, 5, 2, mix()
                        .add(NTBlocks.FROSTBELL.get().defaultBlockState(), 3)
                        .add(NTBlocks.GLACIER_LILY.get().defaultBlockState(), 3)
                        .add(NTBlocks.FROST_FERN.get().defaultBlockState(), 3)));
        // Heath balds: scattered azalea shrubs (the mountain laurel and rhododendron of the Appalachian balds)
        register(context, APPALACHIAN_BALD_SHRUBS, Feature.RANDOM_PATCH,
                patch(30, 6, 2, mix()
                        .add(Blocks.FLOWERING_AZALEA.defaultBlockState(), 4)
                        .add(Blocks.AZALEA.defaultBlockState(), 2)
                        .add(NTBlocks.FLAME_AZALEA.get().defaultBlockState(), 4)
                        .add(Blocks.ROSE_BUSH.defaultBlockState(), 1)
                        .add(Blocks.LILAC.defaultBlockState(), 1)));
        // Adirondack floor: bunchberry carpets and lingonberry mats under the spruce
        register(context, BUNCHBERRY_PATCH, Feature.FLOWER,
                patch(40, 5, 2, BlockStateProvider.simple(NTBlocks.BUNCHBERRY.get().defaultBlockState())));
        register(context, LINGONBERRY_PATCH, Feature.RANDOM_PATCH,
                patch(26, 4, 2, BlockStateProvider.simple(NTBlocks.LINGONBERRY.get().defaultBlockState())));
        // Appalachian coves: trillium, bleeding heart and columbine under flame azalea, with bracken
        register(context, COVE_WILDFLOWER_PATCH, Feature.FLOWER,
                patch(36, 6, 2, mix()
                        .add(NTBlocks.TRILLIUM.get().defaultBlockState(), 4)
                        .add(NTBlocks.BLEEDING_HEART.get().defaultBlockState(), 2)
                        .add(NTBlocks.WILD_COLUMBINE.get().defaultBlockState(), 2)
                        .add(NTBlocks.FLAME_AZALEA.get().defaultBlockState(), 3)
                        .add(NTBlocks.BRACKEN.get().defaultBlockState(), 3)));
        register(context, BLUEBERRY_PATCH, Feature.RANDOM_PATCH,
                patch(8, 3, 1, new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                        .add(NTBlocks.BLUEBERRY_BUSH.get().defaultBlockState()
                                .setValue(net.candyperfumeboy.novamterram.block.custom.FruitBushBlock.AGE, 3), 3)
                        .add(NTBlocks.BLUEBERRY_BUSH.get().defaultBlockState()
                                .setValue(net.candyperfumeboy.novamterram.block.custom.FruitBushBlock.AGE, 2), 2))));
        // Cranberry Bog: red-berried cranberry mats, sphagnum; Joshua Tree Mesa: yucca clumps
        register(context, CRANBERRY_PATCH, Feature.RANDOM_PATCH,
                patch(14, 3, 1, new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                        .add(NTBlocks.CRANBERRY_BUSH.get().defaultBlockState()
                                .setValue(net.candyperfumeboy.novamterram.block.custom.FruitBushBlock.AGE, 3), 3)
                        .add(NTBlocks.CRANBERRY_BUSH.get().defaultBlockState()
                                .setValue(net.candyperfumeboy.novamterram.block.custom.FruitBushBlock.AGE, 2), 2))));
        register(context, SPHAGNUM_PATCH, Feature.RANDOM_PATCH,
                patch(20, 4, 2, BlockStateProvider.simple(NTBlocks.SPHAGNUM.get().defaultBlockState())));
        register(context, YUCCA_PATCH, Feature.FLOWER,
                patch(8, 4, 2, BlockStateProvider.simple(NTBlocks.YUCCA.get().defaultBlockState())));
        register(context, HUCKLEBERRY_PATCH, Feature.RANDOM_PATCH,
                patch(10, 3, 1, new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                        .add(NTBlocks.HUCKLEBERRY_BUSH.get().defaultBlockState()
                                .setValue(net.candyperfumeboy.novamterram.block.custom.FruitBushBlock.AGE, 3), 3)
                        .add(NTBlocks.HUCKLEBERRY_BUSH.get().defaultBlockState()
                                .setValue(net.candyperfumeboy.novamterram.block.custom.FruitBushBlock.AGE, 2), 2))));
        // Blackwood Forest floor: twinflower and wintergreen in the needle litter, with lingonberry, bunchberry and ferns
        register(context, BLACKWOOD_FLOOR_KEY, Feature.RANDOM_PATCH,
                patch(40, 6, 2, mix()
                        .add(NTBlocks.TWINFLOWER.get().defaultBlockState(), 4)
                        .add(NTBlocks.WINTERGREEN.get().defaultBlockState(), 5)
                        .add(NTBlocks.LINGONBERRY.get().defaultBlockState(), 2)
                        .add(NTBlocks.BUNCHBERRY.get().defaultBlockState(), 2)
                        .add(Blocks.FERN.defaultBlockState(), 3)));
        // ...and the mushrooms of a dark wood: porcini and chanterelle, with the common brown and red caps
        register(context, BLACKWOOD_MUSHROOMS_KEY, Feature.RANDOM_PATCH,
                patch(26, 5, 2, mix()
                        .add(NTBlocks.PORCINI.get().defaultBlockState(), 6)
                        .add(NTBlocks.CHANTERELLE.get().defaultBlockState(), 3)
                        .add(Blocks.BROWN_MUSHROOM.defaultBlockState(), 3)
                        .add(Blocks.RED_MUSHROOM.defaultBlockState(), 2)));
        register(context, BLUE_LICHEN_PATCH, Feature.RANDOM_PATCH,
                carpetPatch(32, 5, leafCarpet(NTBlocks.BLUE_LICHEN.get())));
        // a single snow layer on top of the spruce boughs
        register(context, BLUE_SNOW_BOUGH, Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.SNOW.defaultBlockState())));

        register(context, OZARK_FLOWER_PATCH, Feature.FLOWER,
                patch(40, 6, 2, mix()
                        .add(NTBlocks.PURPLE_CONEFLOWER.get().defaultBlockState(), 4)
                        .add(NTBlocks.WILD_COLUMBINE.get().defaultBlockState(), 3)
                        .add(NTBlocks.CARDINAL_FLOWER.get().defaultBlockState(), 2)));

        register(context, SILVER_SAGE_PATCH, Feature.RANDOM_PATCH,
                FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK,
                        new SimpleBlockConfiguration(BlockStateProvider.simple(NTBlocks.SILVER_SAGE.get()))));

        register(context, BLEEDING_HEART_PATCH, Feature.RANDOM_PATCH,
                patch(32, 5, 2, BlockStateProvider.simple(NTBlocks.BLEEDING_HEART.get())));

        register(context, IRIS_PATCH, Feature.RANDOM_PATCH,
                patch(64, 6, 2, BlockStateProvider.simple(NTBlocks.IRIS.get().defaultBlockState())));

        register(context, FLORAL_FAIRY_RING, Feature.RANDOM_PATCH,
                patch(48, 8, 3, BlockStateProvider.simple(Blocks.PINK_PETALS.defaultBlockState().setValue(PinkPetalsBlock.AMOUNT, 4))));

        register(context, ALLIUM_PATCH, Feature.RANDOM_PATCH,
                patch(64, 5, 3, BlockStateProvider.simple(Blocks.ALLIUM)));

        register(context, OXEYE_DAISY_PATCH, Feature.RANDOM_PATCH,
                patch(32, 7, 3, BlockStateProvider.simple(Blocks.OXEYE_DAISY)));

        register(context, CYPRESS_LILY_PATCH, Feature.RANDOM_PATCH,
                patch(20, 7, 3, BlockStateProvider.simple(Blocks.LILY_PAD)));

        register(context, HEATHER_PATCH, Feature.RANDOM_PATCH,
                patch(64, 6, 2, BlockStateProvider.simple(NTBlocks.HEATHER.get())));

        register(context, HEATHER_PETALS_PATCH, Feature.FLOWER,
                patch(64, 6, 2, petals(NTBlocks.HEATHER_PETALS.get())));

        register(context, LAVENDER_PATCH, Feature.RANDOM_PATCH,
                patch(64, 6, 2, BlockStateProvider.simple(NTBlocks.LAVENDER.get())));


        register(context, LAVENDER_PETALS_PATCH, Feature.FLOWER,
                patch(64, 6, 2, petals(NTBlocks.LAVENDER_PETALS.get())));

        register(context, ASTER_PETALS_PATCH, Feature.FLOWER,
                patch(64, 7, 3, petals(NTBlocks.ASTER_PETALS.get())));

        register(context, AUTUMNAL_PUMPKIN_PATCH_CONFIG, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(20, 5, 2,
                        PlacementUtils.filtered(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(new WeightedStateProvider(
                                        SimpleWeightedRandomList.<BlockState>builder()
                                                .add(Blocks.PUMPKIN.defaultBlockState(), 6)
                                                .add(NTBlocks.WHITE_PUMPKIN.get().defaultBlockState(), 2)
                                                .add(NTBlocks.STRIPED_SQUASH.get().defaultBlockState(), 3)
                                                .add(Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(CarvedPumpkinBlock.FACING, Direction.NORTH), 1)
                                                .build())),
                                BlockPredicate.allOf(
                                        BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                        BlockPredicate.matchesTag(new Vec3i(0, -1, 0), BlockTags.DIRT)))));

        // Fallen leaf carpets. Where they appear is set in NTPlacedPlants (only under their own trees).
        register(context, AUTUMNAL_LEAF_PILE_KEY, Feature.RANDOM_PATCH,
                carpetPatch(24, 4, leafCarpet(NTBlocks.ORANGE_AUTUMNAL_LEAF_CARPET.get(),
                        NTBlocks.YELLOW_AUTUMNAL_LEAF_CARPET.get(),
                        NTBlocks.MAPLE_LEAF_CARPET.get())));

        // Golden birch stands: only yellow carpets under the yellow leaves
        register(context, GOLDEN_LEAF_PILE_KEY, Feature.RANDOM_PATCH,
                carpetPatch(24, 4, leafCarpet(NTBlocks.YELLOW_AUTUMNAL_LEAF_CARPET.get())));

        // Brambles: low sweet berry thickets among the leaf litter
        register(context, AUTUMNAL_BRAMBLES, Feature.RANDOM_PATCH,
                patch(20, 4, 2, BlockStateProvider.simple(Blocks.SWEET_BERRY_BUSH.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.SweetBerryBushBlock.AGE, 3))));

        // One carpet per tree colour, kept in a tight patch so it stays under its own trees
        register(context, MYRTLE_LEAF_PILE_KEY, Feature.RANDOM_PATCH,
                carpetPatch(24, 2, leafCarpet(NTBlocks.MYRTLE_LEAF_CARPET.get())));
        register(context, RED_MYRTLE_LEAF_PILE_KEY, Feature.RANDOM_PATCH,
                carpetPatch(24, 2, leafCarpet(NTBlocks.RED_MYRTLE_LEAF_CARPET.get())));
        register(context, PURPLE_MYRTLE_LEAF_PILE_KEY, Feature.RANDOM_PATCH,
                carpetPatch(24, 2, leafCarpet(NTBlocks.PURPLE_MYRTLE_LEAF_CARPET.get())));

        register(context, PAULOWNIA_LEAF_PILE_KEY, Feature.RANDOM_PATCH,
                carpetPatch(24, 4, leafCarpet(NTBlocks.PAULOWNIA_LEAF_CARPET.get())));

        // ---- Myrtle Fields: ponds, hedges and wildflower drifts ----
        register(context, MYRTLE_POND_CONFIG, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.WATER.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.PODZOL, Blocks.ROOTED_DIRT),
                UniformInt.of(2, 4), 1));

        // A low, leafy hedge: one oak log wrapped in a bush of oak leaves (they take the meadow's grass colour)
        register(context, MYRTLE_HEDGE_CONFIG, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_LOG),
                new StraightTrunkPlacer(1, 0, 0),
                BlockStateProvider.simple(Blocks.OAK_LEAVES.defaultBlockState()),
                new BushFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 2),
                new net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize(0, 0, 0))
                .ignoreVines()
                .build());

        // Wildflowers in big drifts: a slow noise decides which flower grows where, so each colour forms a patch
        register(context, MYRTLE_DRIFT_FLOWERS, Feature.FLOWER,
                patch(96, 7, 3, new NoiseProvider(7311L, new NormalNoise.NoiseParameters(-5, 1.0), 1.0F, List.of(
                        Blocks.DANDELION.defaultBlockState(), Blocks.POPPY.defaultBlockState(),
                        Blocks.AZURE_BLUET.defaultBlockState(), Blocks.CORNFLOWER.defaultBlockState(),
                        Blocks.OXEYE_DAISY.defaultBlockState(), Blocks.ALLIUM.defaultBlockState(),
                        Blocks.RED_TULIP.defaultBlockState(), Blocks.PINK_TULIP.defaultBlockState(),
                        NTBlocks.LAVENDER.get().defaultBlockState(), NTBlocks.ASTER.get().defaultBlockState(),
                        NTBlocks.BLUEBELL.get().defaultBlockState(), NTBlocks.GOLDENROD.get().defaultBlockState()))));

        // Small shrubs, one colour each (white, red or purple myrtle leaves, never mixed)
        register(context, MYRTLE_SHRUB_CONFIG, Feature.TREE, myrtleShrub(NTBlocks.WHITE_MYRTLE_LEAVES.get()));
        register(context, RED_MYRTLE_SHRUB_CONFIG, Feature.TREE, myrtleShrub(NTBlocks.RED_MYRTLE_LEAVES.get()));
        register(context, PURPLE_MYRTLE_SHRUB_CONFIG, Feature.TREE, myrtleShrub(NTBlocks.PURPLE_MYRTLE_LEAVES.get()));

        // Patches of dry, straw-coloured grass among the green
        register(context, MYRTLE_DRY_GRASS, Feature.RANDOM_PATCH,
                patch(40, 6, 2, new WeightedStateProvider(mix()
                        .add(NTBlocks.DRY_GRASS.get().defaultBlockState(), 3)
                        .add(Blocks.SHORT_GRASS.defaultBlockState(), 1))));

        // ---- Royal Forest: ponds and flower glades ----
        register(context, ROYAL_POND_CONFIG, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.WATER.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.PODZOL, Blocks.ROOTED_DIRT),
                UniformInt.of(2, 3), 1));

        // Fallen logs lying along the forest floor (2 to 4 long, one per axis) and patches of moss
        register(context, ROYAL_LOG_X_CONFIG, Feature.BLOCK_COLUMN, new BlockColumnConfiguration(
                List.of(BlockColumnConfiguration.layer(UniformInt.of(2, 4), BlockStateProvider.simple(
                        Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X)))),
                Direction.EAST, BlockPredicate.ONLY_IN_AIR_PREDICATE, false));
        register(context, ROYAL_LOG_Z_CONFIG, Feature.BLOCK_COLUMN, new BlockColumnConfiguration(
                List.of(BlockColumnConfiguration.layer(UniformInt.of(2, 4), BlockStateProvider.simple(
                        Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z)))),
                Direction.SOUTH, BlockPredicate.ONLY_IN_AIR_PREDICATE, false));
        register(context, ROYAL_MOSS_CONFIG, Feature.RANDOM_PATCH,
                groundedPatch(40, 5, 2, BlockStateProvider.simple(Blocks.MOSS_CARPET)));

        // Tall garden flowers (they place as two-block plants) and hanging roots
        register(context, ROYAL_GARDEN_FLOWERS, Feature.FLOWER,
                patch(32, 6, 2, new NoiseProvider(4417L, new NormalNoise.NoiseParameters(-3, 1.0), 1.0F, List.of(
                        Blocks.LILAC.defaultBlockState(), Blocks.PEONY.defaultBlockState(),
                        Blocks.ROSE_BUSH.defaultBlockState(), Blocks.LILAC.defaultBlockState()))));
        register(context, ROYAL_ROOTS_CONFIG, Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.HANGING_ROOTS)));

        register(context, ROYAL_GLADE_FLOWERS, Feature.FLOWER,
                patch(96, 7, 3, new NoiseProvider(9923L, new NormalNoise.NoiseParameters(-5, 1.0), 1.0F, List.of(
                        NTBlocks.BLEEDING_HEART.get().defaultBlockState(), NTBlocks.SILVER_SAGE.get().defaultBlockState(),
                        NTBlocks.LAVENDER.get().defaultBlockState(), Blocks.ALLIUM.defaultBlockState(),
                        Blocks.CORNFLOWER.defaultBlockState(), NTBlocks.ASTER.get().defaultBlockState()))));
    }

    // ----------------------------------------------------------------------------------------
    // Helpers: patch(tries, sideways spread, up/down spread, what to place)
    // ----------------------------------------------------------------------------------------


    private static TreeConfiguration myrtleShrub(Block leaves) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_LOG),
                new StraightTrunkPlacer(1, 0, 0),
                BlockStateProvider.simple(leaves.defaultBlockState()),
                new BushFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 2),
                new net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize(0, 0, 0))
                .ignoreVines()
                .build();
    }

    private static RandomPatchConfiguration patch(int tries, int xzSpread, int ySpread, BlockStateProvider blocks) {
        return new RandomPatchConfiguration(tries, xzSpread, ySpread,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(blocks)));
    }

    /**
     * Leaf carpets: only on top of a solid block (never on another carpet, a flower or a leaf), and only at ground level,
     * so they lie flat instead of stacking up in the air.
     */
    private static RandomPatchConfiguration carpetPatch(int tries, int xzSpread, SimpleWeightedRandomList.Builder<BlockState> mix) {
        return new RandomPatchConfiguration(tries, xzSpread, 1,
                PlacementUtils.filtered(Feature.SIMPLE_BLOCK,
                        new SimpleBlockConfiguration(new WeightedStateProvider(mix)),
                        BlockPredicate.allOf(
                                BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                BlockPredicate.hasSturdyFace(new Vec3i(0, -1, 0), net.minecraft.core.Direction.UP))));
    }

    /** A patch of a single carpet-like block that only lands on solid ground, never on another carpet or in the air. */
    private static RandomPatchConfiguration groundedPatch(int tries, int xzSpread, int ySpread, BlockStateProvider blocks) {
        return new RandomPatchConfiguration(tries, xzSpread, ySpread,
                PlacementUtils.filtered(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(blocks),
                        BlockPredicate.allOf(
                                BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                BlockPredicate.hasSturdyFace(new Vec3i(0, -1, 0), net.minecraft.core.Direction.UP))));
    }

    /** Same as above for a weighted mix of blocks. */
    private static RandomPatchConfiguration patch(int tries, int xzSpread, int ySpread,
                                                  SimpleWeightedRandomList.Builder<BlockState> mix) {
        return patch(tries, xzSpread, ySpread, new WeightedStateProvider(mix));
    }

    private static BlockStateProvider bamboo(BambooLeaves leaves) {
        return BlockStateProvider.simple(Blocks.BAMBOO.defaultBlockState()
                .setValue(BambooStalkBlock.LEAVES, leaves)
                .setValue(BambooStalkBlock.AGE, 1));
    }

    private static SimpleWeightedRandomList.Builder<BlockState> mix() {
        return SimpleWeightedRandomList.builder();
    }

    /** Petal blocks with 1 to 4 flowers; fewer flowers is more common. */
    private static SimpleWeightedRandomList.Builder<BlockState> petals(Block block) {
        SimpleWeightedRandomList.Builder<BlockState> mix = mix();
        for (int amount = 1; amount <= 4; amount++) {
            mix.add(block.defaultBlockState().setValue(PinkPetalsBlock.AMOUNT, amount), 5 - amount);
        }
        return mix;
    }

    /** A mix of these leaf carpets (each is one flat layer, like moss carpet). */
    private static SimpleWeightedRandomList.Builder<BlockState> leafCarpet(Block... carpets) {
        SimpleWeightedRandomList.Builder<BlockState> mix = mix();
        for (Block carpet : carpets) {
            mix.add(carpet.defaultBlockState(), 1);
        }
        return mix;
    }
}
