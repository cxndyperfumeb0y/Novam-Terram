package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTRockSet;
import net.candyperfumeboy.novamterram.worldgen.biome.features.SpireConfiguration;
import net.minecraft.core.*;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.BiasedToBottomInt;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.*;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.ArrayList;
import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures.*;

/** Ores, boulders, logs, water features, spires and dens. The keys are listed in NTConfiguredFeatures. */
final class NTConfiguredTerrain {
    static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        // Thaw Meadows, Silverbirch Taiga and Larch Muskeg ground features
        register(context, FALLEN_SILVERBIRCH_KEY, NTFeatures.COLD_FALLEN_LOG.get(),
                new net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration(Blocks.BIRCH_LOG.defaultBlockState()));
        register(context, FALLEN_LARCH_KEY, NTFeatures.COLD_FALLEN_LOG.get(),
                new net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration(NTBlocks.LARCH.log.get().defaultBlockState()));
        // Blackwood Forest: wide gravel-floored lakes, small mud pools, fallen red spruce and cattails on the banks
        register(context, BLACKWOOD_LAKE_KEY, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(Blocks.WATER.defaultBlockState(), Blocks.GRAVEL.defaultBlockState(),
                        UniformInt.of(6, 11), UniformInt.of(1, 2)));
        register(context, BLACKWOOD_POOL_KEY, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(Blocks.WATER.defaultBlockState(), Blocks.MUD.defaultBlockState(),
                        UniformInt.of(3, 5), UniformInt.of(1, 2)));
        register(context, FALLEN_SPRUCE_KEY, NTFeatures.COLD_FALLEN_LOG.get(),
                new net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration(Blocks.SPRUCE_LOG.defaultBlockState()));
        register(context, FALLEN_RED_SPRUCE_KEY, NTFeatures.COLD_FALLEN_LOG.get(),
                new net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration(NTBlocks.RED_SPRUCE.log.get().defaultBlockState()));
        // Matorral tors: weathered granite stacks banded with ochre terracotta
        register(context, MATORRAL_TOR_KEY, NTFeatures.SPIRE.get(), SpireConfiguration.builder(rockMix(
                        Blocks.GRANITE, 55, Blocks.ORANGE_TERRACOTTA, 20, Blocks.YELLOW_TERRACOTTA, 15, Blocks.TERRACOTTA, 10))
                .height(5, 11).radius(0.3F).taper(0.45F).lean(1).foundation(3).satellites(3)
                .build());
        register(context, ANDEAN_TARN_KEY, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(Blocks.WATER.defaultBlockState(), Blocks.GRAVEL.defaultBlockState(),
                        UniformInt.of(4, 7), UniformInt.of(1, 2)));
        register(context, ANDEAN_TALUS_KEY, Feature.FOREST_ROCK,
                new net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration(Blocks.ANDESITE.defaultBlockState()));
        // Prairie buttes: squat sandstone and terracotta knobs; desert buttes are taller sandstone pillars
        register(context, PRAIRIE_BUTTE_KEY, NTFeatures.SPIRE.get(), SpireConfiguration.builder(rockMix(
                        Blocks.SANDSTONE, 45, Blocks.TERRACOTTA, 30, Blocks.ORANGE_TERRACOTTA, 15, Blocks.YELLOW_TERRACOTTA, 10))
                .height(3, 7).radius(0.35F).taper(0.3F).lean(1).foundation(2).satellites(2)
                .build());
        register(context, DESERT_BUTTE_KEY, NTFeatures.SPIRE.get(), SpireConfiguration.builder(rockMix(
                        Blocks.SANDSTONE, 50, Blocks.CUT_SANDSTONE, 20, Blocks.SMOOTH_SANDSTONE, 15, Blocks.CHISELED_SANDSTONE, 5))
                .height(5, 12).radius(0.3F).taper(0.4F).lean(1).foundation(3).satellites(3)
                .build());
        register(context, DESERT_ROCK_KEY, Feature.FOREST_ROCK,
                new net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration(Blocks.SANDSTONE.defaultBlockState()));
        // Cloud Forest: little mossy pools where the mist collects
        register(context, CLOUD_POOL_KEY, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(Blocks.WATER.defaultBlockState(), Blocks.MOSS_BLOCK.defaultBlockState(),
                        UniformInt.of(3, 5), UniformInt.of(1, 2)));
        register(context, SAVANNA_POOL_KEY, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(Blocks.WATER.defaultBlockState(), Blocks.COARSE_DIRT.defaultBlockState(),
                        UniformInt.of(4, 7), UniformInt.of(1, 2)));
        register(context, SAVANNA_LOG_KEY, NTFeatures.DRY_FALLEN_LOG.get(),
                new net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration(Blocks.ACACIA_LOG.defaultBlockState()));
        register(context, SAVANNA_BOULDER_KEY, Feature.FOREST_ROCK,
                new net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration(Blocks.GRANITE.defaultBlockState()));
        register(context, SAVANNA_MOUND_KEY, NTFeatures.TERMITE_MOUND.get(),
                net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE);
        register(context, SHORE_MOSS_KEY, NTFeatures.SHORE_MOSS.get(),
                net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE);
        register(context, HOLLOW_STUMP_KEY, NTFeatures.HOLLOW_STUMP.get(),
                net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE);
        // Larch Muskeg: scattered snow in patches, and thin ice on part of the water, instead of freezing everything
        register(context, MUSKEG_SNOW_PATCH, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(40, 6, 2,
                        PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.SNOW.defaultBlockState())))));
        register(context, MUSKEG_ICE_PATCH, Feature.DISK,
                new DiskConfiguration(
                        new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.ICE.defaultBlockState()), List.of()),
                        BlockPredicate.matchesBlocks(List.of(Blocks.WATER)),
                        UniformInt.of(2, 4), 1));
        register(context, SHORE_REEDS_KEY, NTFeatures.SHORE_REEDS.get(),
                net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE);
        register(context, BOG_HUMMOCK_KEY, NTFeatures.BOG_HUMMOCK.get(),
                net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE);
        register(context, THAW_SNOW_KEY, NTFeatures.THAW_SNOW.get(),
                net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE);

        RuleTest stone = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslate = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);


        register(context, BLUE_GROVE_SNOW_PATCH, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(32, 7, 3,
                        PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.SNOW.defaultBlockState())))));

        // Mirror Mire: Blue ice disk patches forming frozen pools
        register(context, MIRROR_ICE_PATCH, Feature.DISK,
                new DiskConfiguration(
                        new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.BLUE_ICE.defaultBlockState()), List.of()),
                        BlockPredicate.matchesBlocks(List.of(Blocks.WATER, Blocks.DIRT, Blocks.MUD)),
                        UniformInt.of(3, 6), 2));

        // Heath / Royal Forest: Small delta-style mud ponds
        register(context, HEATH_POND_CONFIG, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(Blocks.WATER.defaultBlockState(), Blocks.MUD.defaultBlockState(),
                        UniformInt.of(3, 7), UniformInt.of(0, 2)));

        // Caldera Grotto custom features
        register(context, PERIDOT_SPRING_CONFIGURED, NTFeatures.PERIDOT_SPRING.get(), NoneFeatureConfiguration.INSTANCE);

        register(context, GEOTHERMAL_VENT_CONFIGURED, NTFeatures.GEOTHERMAL_VENT.get(), NoneFeatureConfiguration.INSTANCE);

        // Boulders made of each of our rocks, so each biome's loose stones match the rock under it
        for (NTRockSet rock : NTBlocks.ROCK_SETS) {
            register(context, ROCK_BOULDERS.get(rock.name), Feature.FOREST_ROCK, new BlockStateConfiguration(rock.rock.get().defaultBlockState()));
        }

        register(context, CALCITE_BOULDER,          Feature.FOREST_ROCK, new BlockStateConfiguration(NTBlocks.MARBLE.rock.get().defaultBlockState()));

        register(context, TUFF_BOULDER,             Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.TUFF.defaultBlockState()));

        register(context, AUTUMNAL_BOULDER_CONFIG,  Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.MOSSY_COBBLESTONE.defaultBlockState()));


        register(context, MOSSY_COBBLESTONE_BOULDER, Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.MOSSY_COBBLESTONE.defaultBlockState()));

        // Both diorite variants use Blocks.DIORITE — DIORITE_ROCK_B is a second scatter variant
        // so placement can be tuned independently (e.g. different rarity/heightmap in PlacedFeatures)
        register(context, DIORITE_MAGICAL_ROCK,     Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.DIORITE.defaultBlockState()));

        register(context, DIORITE_ROCK_B,           Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.DIORITE.defaultBlockState()));

        // Cypress Fen: Muddy mangrove root knees growing from wet ground

        // Mirror Mire: Frosted sugar cane reeds along frozen banks
        register(context, FROSTED_REEDS_CONFIGURED, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(20, 4, 0,
                        PlacementUtils.inlinePlaced(Feature.BLOCK_COLUMN,
                                BlockColumnConfiguration.simple(UniformInt.of(2, 3),
                                        BlockStateProvider.simple(Blocks.SUGAR_CANE)),
                                // only where sugar cane could really grow (soil beside water)
                                BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                                        BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                        BlockPredicate.wouldSurvive(Blocks.SUGAR_CANE.defaultBlockState(), BlockPos.ZERO))))));

        // Cypress Fen / Mirror Mire: a rotting log resting on the bed, half under the water (see CypressFen.SunkenLog)
        register(context, SUNKEN_LOG_CONFIGURED, NTFeatures.SUNKEN_LOG.get(), NoneFeatureConfiguration.INSTANCE);

        // Blue Grove: Fallen aspen log lying on the forest floor
        register(context, FALLEN_ASPEN_LOG_KEY, Feature.BLOCK_COLUMN,
                new BlockColumnConfiguration(List.of(
                        BlockColumnConfiguration.layer(ConstantInt.of(3),
                                BlockStateProvider.simple(NTBlocks.ASPEN.log.get().defaultBlockState()
                                        .setValue(RotatedPillarBlock.AXIS, Direction.Axis.X)))),
                        Direction.EAST, BlockPredicate.replaceable(), true));

        // Blue Grove: a fallen blue spruce log, and glacial boulders (erratics) left on the slopes
        register(context, FALLEN_BLUE_LOG_KEY, Feature.BLOCK_COLUMN,
                new BlockColumnConfiguration(List.of(
                        BlockColumnConfiguration.layer(ConstantInt.of(4),
                                BlockStateProvider.simple(NTBlocks.BLUE_SPRUCE.log.get().defaultBlockState()
                                        .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z)))),
                        Direction.SOUTH, BlockPredicate.replaceable(), true));
        register(context, BLUE_ERRATIC, Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.STONE.defaultBlockState()));
        // Chaparral outcrops: weathered granite and sandstone
        register(context, CHAPARRAL_ROCK, Feature.SIMPLE_RANDOM_SELECTOR, new SimpleRandomFeatureConfiguration(HolderSet.direct(
                PlacementUtils.inlinePlaced(Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.GRANITE.defaultBlockState())),
                PlacementUtils.inlinePlaced(Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.GRANITE.defaultBlockState())),
                PlacementUtils.inlinePlaced(Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.SANDSTONE.defaultBlockState())))));
        // Heath tors: low, weathered granite outcrops standing out of the moor, with a few boulders round the foot
        register(context, HEATH_TOR, NTFeatures.SPIRE.get(), SpireConfiguration.builder(rockMix(
                        Blocks.GRANITE, 60, Blocks.ANDESITE, 20, Blocks.COBBLESTONE, 12, Blocks.MOSSY_COBBLESTONE, 8))
                .height(4, 9).radius(0.32F).taper(0.35F).lean(1).foundation(3).satellites(3)
                .build());
        // Cypress Fen: wide, shallow black-water pools ringed with mud
        register(context, FEN_POOL, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(Blocks.WATER.defaultBlockState(), Blocks.MUD.defaultBlockState(),
                        UniformInt.of(4, 9), UniformInt.of(1, 3)));
        // Cypress Fen: muddy mangrove root knees poking up out of the water
        register(context, FEN_KNEES, Feature.BLOCK_COLUMN,
                new BlockColumnConfiguration(List.of(
                        BlockColumnConfiguration.layer(UniformInt.of(1, 2),
                                BlockStateProvider.simple(Blocks.MUDDY_MANGROVE_ROOTS))),
                        Direction.UP,
                        BlockPredicate.matchesBlocks(List.of(Blocks.AIR, Blocks.WATER)),
                        true));
        // Larch Muskeg: dark bog pools ringed with peat
        register(context, MUSKEG_POOL_KEY, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(Blocks.WATER.defaultBlockState(), net.candyperfumeboy.novamterram.block.NTBlocks.PEAT.get().defaultBlockState(),
                        UniformInt.of(3, 6), UniformInt.of(1, 2)));
        // Bog pools: dark peaty pools ringed with mud
        // (delta feature, not Feature.LAKE: the lake feature reads biomes far past the chunk edge and can crash worldgen)
        register(context, HEATH_BOG_POOL, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(Blocks.WATER.defaultBlockState(), Blocks.MUD.defaultBlockState(),
                        UniformInt.of(2, 5), UniformInt.of(1, 2)));
        // Boulder fields: a loose scatter of stone and mossy boulders in one spot
        register(context, BLUE_BOULDER_FIELD, Feature.RANDOM_PATCH, new RandomPatchConfiguration(9, 8, 3,
                PlacementUtils.inlinePlaced(Feature.SIMPLE_RANDOM_SELECTOR, new SimpleRandomFeatureConfiguration(HolderSet.direct(
                        PlacementUtils.inlinePlaced(Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.STONE.defaultBlockState())),
                        PlacementUtils.inlinePlaced(Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.STONE.defaultBlockState())),
                        PlacementUtils.inlinePlaced(Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.MOSSY_COBBLESTONE.defaultBlockState())),
                        PlacementUtils.inlinePlaced(Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.ANDESITE.defaultBlockState())))))));
        // Pools: small clear spring-fed ponds with mossy banks
        register(context, BLUE_POOL, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(Blocks.WATER.defaultBlockState(), NTBlocks.BLUE_MOSS_BLOCK.get().defaultBlockState(),
                        UniformInt.of(2, 5), UniformInt.of(1, 2)));
        // Lichen strands, 1 to 4 long, hanging down
        register(context, HANGING_BLUE_LICHEN_COLUMN, Feature.BLOCK_COLUMN, new BlockColumnConfiguration(
                List.of(BlockColumnConfiguration.layer(UniformInt.of(0, 3), BlockStateProvider.simple(NTBlocks.HANGING_BLUE_LICHEN.get().defaultBlockState()
                                .setValue(net.candyperfumeboy.novamterram.block.custom.HangingBlueLichenBlock.TIP, false))),
                        BlockColumnConfiguration.layer(ConstantInt.of(1), BlockStateProvider.simple(NTBlocks.HANGING_BLUE_LICHEN.get().defaultBlockState()))),
                Direction.DOWN, BlockPredicate.ONLY_IN_AIR_PREDICATE, false));

        // --- Rock formations: one Spire/Arch feature, a different SpireConfiguration for each look ---
        // Andean spires: tall, narrowing, slightly leaning, with smaller spires gathered round and a bromeliad on top
        register(context, ANDEAN_SPIRE_KEY, NTFeatures.SPIRE.get(), SpireConfiguration.builder(rockMix(
                        Blocks.STONE, 450, Blocks.ANDESITE, 350, Blocks.TUFF, 150, NTBlocks.OPAL.ores.get("stone").get(), 3))
                .height(15, 29).radius(0.2F).taper(1.0F).lean(3).foundation(8).satellites(2)
                .crown(Blocks.DIRT.defaultBlockState(), NTBlocks.BROMELIAD.get().defaultBlockState())
                .build());

        // Red peaks (not placed in a biome yet): tall red rock with terracotta

        // Amber Sands: striped pillars, hoodoos with a wide cap, and arches
        register(context, CLIFF_SPIKE_KEY, NTFeatures.SPIRE.get(), SpireConfiguration.builder(amberMix())
                .height(12, 20).radius(0.12F).taper(0.25F).lean(1).foundation(10)
                .build());

        register(context, AMBER_HOODOO_KEY, NTFeatures.SPIRE.get(), SpireConfiguration.builder(amberMix())
                .height(8, 13).radius(0.18F).neck(0.35F).cap(2).lean(1).foundation(10)
                .build());

        // The newest biomes' rock: limestone arches and pinnacles in the karst, gneiss sea stacks in the fjord,
        // sandstone arches and hoodoos on the mesas
        register(context, KARST_ARCH_KEY, NTFeatures.NATURAL_ARCH.get(), SpireConfiguration.builder(rockMix(
                        NTBlocks.LIMESTONE.rock.get(), 7, Blocks.CALCITE, 2, Blocks.TUFF, 1, Blocks.MOSS_BLOCK, 1))
                .height(10, 16).radius(0.22F).foundation(10)
                .build());
        register(context, KARST_PINNACLE_KEY, NTFeatures.SPIRE.get(), SpireConfiguration.builder(rockMix(
                        NTBlocks.LIMESTONE.rock.get(), 7, Blocks.CALCITE, 2, Blocks.TUFF, 1, Blocks.MOSS_BLOCK, 1))
                .height(12, 22).radius(0.16F).taper(0.5F).lean(1).foundation(8)
                .build());
        register(context, FJORD_STACK_KEY, NTFeatures.SPIRE.get(), SpireConfiguration.builder(rockMix(
                        NTBlocks.GNEISS.rock.get(), 6, Blocks.ANDESITE, 3, Blocks.STONE, 3, Blocks.MOSS_BLOCK, 1))
                .height(6, 13).radius(0.22F).taper(0.6F).lean(1).foundation(8)
                .build());
        register(context, JOSHUA_ARCH_KEY, NTFeatures.NATURAL_ARCH.get(), SpireConfiguration.builder(rockMix(
                        Blocks.SANDSTONE, 6, Blocks.SMOOTH_SANDSTONE, 2, NTBlocks.TRAVERTINE.rock.get(), 2, Blocks.CUT_SANDSTONE, 1))
                .height(8, 13).radius(0.22F).foundation(10)
                .build());
        register(context, JOSHUA_HOODOO_KEY, NTFeatures.SPIRE.get(), SpireConfiguration.builder(rockMix(
                        Blocks.SANDSTONE, 6, Blocks.SMOOTH_SANDSTONE, 2, NTBlocks.TRAVERTINE.rock.get(), 2, Blocks.CUT_SANDSTONE, 1))
                .height(6, 11).radius(0.18F).neck(0.35F).cap(2).lean(1).foundation(8)
                .build());
        register(context, AMBER_ARCH_KEY, NTFeatures.NATURAL_ARCH.get(), SpireConfiguration.builder(amberMix())
                .height(9, 14).radius(0.22F).foundation(10)
                .build());

        register(context, AMBER_OASIS_KEY, NTFeatures.AMBER_OASIS.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, AMBER_DUNES_KEY, NTFeatures.AMBER_DUNES.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, GIANT_BONES_KEY, NTFeatures.GIANT_BONES.get(), NoneFeatureConfiguration.INSTANCE);

        // Cacti, 1 to 3 tall, only where one could really stand
        register(context, AMBER_CACTUS_KEY, Feature.RANDOM_PATCH, new RandomPatchConfiguration(10, 7, 3,
                PlacementUtils.filtered(Feature.BLOCK_COLUMN,
                        BlockColumnConfiguration.simple(BiasedToBottomInt.of(1, 3), BlockStateProvider.simple(Blocks.CACTUS)),
                        BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                BlockPredicate.wouldSurvive(Blocks.CACTUS.defaultBlockState(), BlockPos.ZERO)))));

        // Petrified cacti: stone-grey cacti that stand on the sand just like the green ones
        register(context, PETRIFIED_CACTUS_KEY, Feature.RANDOM_PATCH, new RandomPatchConfiguration(8, 7, 3,
                PlacementUtils.filtered(Feature.BLOCK_COLUMN,
                        BlockColumnConfiguration.simple(BiasedToBottomInt.of(1, 3), BlockStateProvider.simple(NTBlocks.PETRIFIED_CACTUS.get())),
                        BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                BlockPredicate.wouldSurvive(NTBlocks.PETRIFIED_CACTUS.get().defaultBlockState(), BlockPos.ZERO)))));

        // Dry scrub on the patches of coarse dirt (ferns and grass cannot grow on sand)
        register(context, AMBER_SCRUB_KEY, Feature.RANDOM_PATCH, new RandomPatchConfiguration(48, 7, 3,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(
                        SimpleWeightedRandomList.<BlockState>builder()
                                .add(Blocks.SHORT_GRASS.defaultBlockState(), 40)
                                .add(Blocks.FERN.defaultBlockState(), 30)
                                .add(Blocks.DEAD_BUSH.defaultBlockState(), 30))))));

        // Cloud Forest floor: thick ferns and tall ferns, a little grass, and the odd orchid
        register(context, CLOUD_UNDERGROWTH_KEY, Feature.RANDOM_PATCH, new RandomPatchConfiguration(64, 7, 3,
                PlacementUtils.filtered(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(
                                SimpleWeightedRandomList.<BlockState>builder()
                                        .add(Blocks.FERN.defaultBlockState(), 40)
                                        .add(Blocks.LARGE_FERN.defaultBlockState(), 22)
                                        .add(Blocks.SHORT_GRASS.defaultBlockState(), 8)
                                        .add(Blocks.MOSS_CARPET.defaultBlockState(), 12)
                                        .add(NTBlocks.BROMELIAD.get().defaultBlockState(), 9)
                                        .add(Blocks.BLUE_ORCHID.defaultBlockState(), 4)
                                        .add(Blocks.RED_MUSHROOM.defaultBlockState(), 3))),
                        net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate.allOf(
                                net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate.hasSturdyFace(
                                        new net.minecraft.core.Vec3i(0, -1, 0), net.minecraft.core.Direction.UP)))));

        // Riverine Oasis floor: lush tall grass and ferns on the damp river banks, with a few wildflowers
        register(context, RIVERINE_UNDERGROWTH_KEY, Feature.RANDOM_PATCH, new RandomPatchConfiguration(64, 7, 3,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(
                        SimpleWeightedRandomList.<BlockState>builder()
                                .add(Blocks.SHORT_GRASS.defaultBlockState(), 50)
                                .add(Blocks.TALL_GRASS.defaultBlockState(), 34)
                                .add(NTBlocks.OLEANDER.get().defaultBlockState(), 9)
                                .add(Blocks.AZURE_BLUET.defaultBlockState(), 4))))));

        // Copper and gold showing in the sandstone, cliffs and bands
        RuleTest warmRock = new BlockMatchTest(NTBlocks.AMBER_SANDSTONE.get());
        RuleTest redRock = new BlockMatchTest(Blocks.RED_SANDSTONE);
        RuleTest clay = new BlockMatchTest(Blocks.TERRACOTTA);
        register(context, AMBER_COPPER_KEY, Feature.ORE, new OreConfiguration(List.of(
                OreConfiguration.target(warmRock, Blocks.COPPER_ORE.defaultBlockState()),
                OreConfiguration.target(redRock, Blocks.COPPER_ORE.defaultBlockState()),
                OreConfiguration.target(clay, Blocks.COPPER_ORE.defaultBlockState())), 6, 0.0F));
        register(context, AMBER_GOLD_KEY, Feature.ORE, new OreConfiguration(List.of(
                OreConfiguration.target(warmRock, Blocks.GOLD_ORE.defaultBlockState()),
                OreConfiguration.target(redRock, Blocks.GOLD_ORE.defaultBlockState()),
                OreConfiguration.target(clay, Blocks.GOLD_ORE.defaultBlockState())), 3, 0.0F));

        // Caldera Grotto: basalt spikes and shorter obsidian columns
        register(context, CALDERA_SPIKE_KEY, NTFeatures.SPIRE.get(), SpireConfiguration.builder(
                        BlockStateProvider.simple(Blocks.BASALT))
                .band(Blocks.SMOOTH_BASALT.defaultBlockState(), 6, 3)
                .height(12, 20).radius(0.12F).taper(0.2F).foundation(10)
                .build());

        register(context, OBSIDIAN_COLUMN_KEY, NTFeatures.SPIRE.get(), SpireConfiguration.builder(rockMix(
                        Blocks.OBSIDIAN, 60, Blocks.BASALT, 30, Blocks.MAGMA_BLOCK, 10, Blocks.OBSIDIAN, 0))
                .height(5, 10).radius(0.2F).taper(0.5F).foundation(4)
                .build());

        // Andean Hills: a little trail-marker stack of stones
        register(context, ANDEAN_CAIRN_KEY, NTFeatures.CAIRN.get(), NoneFeatureConfiguration.INSTANCE);

        register(context, SILVER_FOX_DEN_KEY,  NTFeatures.SILVER_FOX_DEN.get(), NoneFeatureConfiguration.INSTANCE);

        register(context, ANDEAN_BEAR_DEN_KEY, NTFeatures.BEAR_DEN.get(), NoneFeatureConfiguration.INSTANCE);

        register(context, OVERWORLD_LIGNITE_ORE_KEY, Feature.ORE,
                new OreConfiguration(List.of(
                        OreConfiguration.target(stone,     NTBlocks.LIGNITE_ORE.get().defaultBlockState()),
                        OreConfiguration.target(deepslate, NTBlocks.DEEPSLATE_LIGNITE_ORE.get().defaultBlockState())), 9));

        register(context, NETHER_LIGNITE_ORE_KEY, Feature.ORE,
                new OreConfiguration(new BlockMatchTest(Blocks.NETHERRACK),
                        NTBlocks.LIGNITE_NETHER_ORE.get().defaultBlockState(), 9));

        register(context, END_LIGNITE_ORE_KEY, Feature.ORE,
                new OreConfiguration(new BlockMatchTest(Blocks.END_STONE),
                        NTBlocks.LIGNITE_END_ORE.get().defaultBlockState(), 9));

        // ======================================================================
        //  GEOLOGY
        //  Bodies of marble, limestone, slate and serpentinite replace the plain stone and deepslate
        //  (the biomes each one forms in are set by the has_<rock> biome tags).
        // ======================================================================
        register(context, MARBLE_ROCK_KEY, Feature.ORE, rockBody(stone, deepslate, NTBlocks.MARBLE));
        register(context, LIMESTONE_ROCK_KEY, Feature.ORE, rockBody(stone, deepslate, NTBlocks.LIMESTONE));
        register(context, SLATE_ROCK_KEY, Feature.ORE, rockBody(stone, deepslate, NTBlocks.SLATE));
        register(context, SERPENTINITE_ROCK_KEY, Feature.ORE, rockBody(stone, deepslate, NTBlocks.SERPENTINITE));

        // Rhyolite, gneiss and travertine, and the gems that form in them
        register(context, RHYOLITE_ROCK_KEY, Feature.ORE, rockBody(stone, deepslate, NTBlocks.RHYOLITE));
        register(context, GNEISS_ROCK_KEY, Feature.ORE, rockBody(stone, deepslate, NTBlocks.GNEISS));
        register(context, TRAVERTINE_ROCK_KEY, Feature.ORE, rockBody(stone, deepslate, NTBlocks.TRAVERTINE));

        // Bluebell Woods: fallen birch logs, lying either way
        register(context, BLUEBELL_FALLEN_LOG, Feature.SIMPLE_RANDOM_SELECTOR, new SimpleRandomFeatureConfiguration(
                HolderSet.direct(fallenBirch(Direction.EAST), fallenBirch(Direction.SOUTH))));

        // Bluebell Woods: the flower floor and the ancient oak with its fairy ring (see biome/features)
        register(context, BLUEBELL_FLOOR, NTFeatures.BLUEBELL_FLOOR.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, GREAT_OAK_RING, NTFeatures.GREAT_OAK_RING.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, FOREST_HOLLOW_LOG, NTFeatures.FOREST_HOLLOW_LOG.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, FOREST_STUMP, NTFeatures.FOREST_STUMP.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, FOREST_MUSHROOM_RING, NTFeatures.FOREST_MUSHROOM_RING.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, FOREST_STREAM, NTFeatures.FOREST_STREAM.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, CANOPY_VINES, NTFeatures.CANOPY_VINES.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, OZARK_SINKHOLE, NTFeatures.OZARK_SINKHOLE.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, OZARK_OUTCROP, NTFeatures.OZARK_OUTCROP.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, OZARK_SPRING, NTFeatures.OZARK_SPRING.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, OZARK_FALLEN_LOG, NTFeatures.OZARK_FALLEN_LOG.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, OZARK_STUMP, NTFeatures.OZARK_STUMP.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, AUTUMNAL_FALLEN_LOG, NTFeatures.AUTUMNAL_FALLEN_LOG.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, AUTUMNAL_STUMP, NTFeatures.AUTUMNAL_STUMP.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, SAFFRON_OASIS, NTFeatures.SAFFRON_OASIS.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, AUTUMNAL_TARN, NTFeatures.AUTUMNAL_TARN.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, BOREAL_TARN, NTFeatures.BOREAL_TARN.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, GLACIAL_ERRATIC, NTFeatures.GLACIAL_ERRATIC.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, MOSSY_ERRATIC, NTFeatures.MOSSY_ERRATIC.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, FOREST_ARCH, NTFeatures.FOREST_ARCH.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, FOREST_APIARY, NTFeatures.FOREST_APIARY.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, BLUEBELL_POND, NTFeatures.BLUEBELL_POND.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, BLUEBELL_RUIN, NTFeatures.BLUEBELL_RUIN.get(), NoneFeatureConfiguration.INSTANCE);
    }

    /** A weighted mix of up to four blocks (a weight of 0 means unused). */
    /** Warm desert rock: mostly amber sandstone, with red sandstone and orange terracotta streaks. */
    private static BlockStateProvider amberMix() {
        return new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                .add(NTBlocks.AMBER_SANDSTONE.get().defaultBlockState(), 460)
                .add(Blocks.RED_SANDSTONE.defaultBlockState(), 200)
                .add(Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 130)
                .add(Blocks.TERRACOTTA.defaultBlockState(), 130)
                .add(Blocks.COPPER_ORE.defaultBlockState(), 3)      // the odd vein showing in the rock (0.3%)
                .add(Blocks.GOLD_ORE.defaultBlockState(), 1));      // very rare (0.1%)
    }

    private static BlockStateProvider rockMix(Block a, int wa, Block b, int wb, Block c, int wc, Block d, int wd) {
        SimpleWeightedRandomList.Builder<BlockState> mix = SimpleWeightedRandomList.builder();
        if (wa > 0) mix.add(a.defaultBlockState(), wa);
        if (wb > 0) mix.add(b.defaultBlockState(), wb);
        if (wc > 0) mix.add(c.defaultBlockState(), wc);
        if (wd > 0) mix.add(d.defaultBlockState(), wd);
        return new WeightedStateProvider(mix);
    }

    /** A 3 block birch log lying in this direction, only where all of it has soil underneath. */
    private static Holder<PlacedFeature> fallenBirch(Direction way) {
        List<BlockPredicate> checks = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Vec3i along = new Vec3i(way.getStepX() * i, 0, way.getStepZ() * i);
            checks.add(BlockPredicate.replaceable(along));
            checks.add(BlockPredicate.matchesTag(along.below(), BlockTags.DIRT));
        }
        return PlacementUtils.inlinePlaced(Feature.BLOCK_COLUMN,
                new BlockColumnConfiguration(List.of(
                        BlockColumnConfiguration.layer(ConstantInt.of(3),
                                BlockStateProvider.simple(Blocks.BIRCH_LOG.defaultBlockState()
                                        .setValue(RotatedPillarBlock.AXIS, way.getAxis())))),
                        way, BlockPredicate.replaceable(), true),
                BlockPredicateFilter.forPredicate(BlockPredicate.allOf(checks)));
    }

    /**
     * A body of rock. It only replaces plain stone and deepslate. The tag-based tests would also match the other
     * rocks (they are in STONE_ORE_REPLACEABLES so ores can generate in them), and one rock would overwrite another.
     */
    private static OreConfiguration rockBody(RuleTest stone, RuleTest deepslate, NTRockSet rock) {
        return new OreConfiguration(List.of(
                OreConfiguration.target(new BlockMatchTest(Blocks.STONE), rock.rock.get().defaultBlockState()),
                OreConfiguration.target(new BlockMatchTest(Blocks.DEEPSLATE), rock.rock.get().defaultBlockState())), 64);
    }
}
