package net.candyperfumeboy.novamterram.worldgen.biome.features;

import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedTrees;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.core.Vec3i;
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
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;

/**
 * Overhaul of two vanilla cold biomes, added on top of everything vanilla already places:
 * <ul>
 *   <li>Stony Shore: weathered sea stacks and a rare sea arch standing in the shallows, tide pools, pebble beds,
 *       scree boulders and wind-bent spruce and birch where the shore has soil;</li>
 *   <li>Ice Spikes: tall needle spires, banded glacier pillars, clusters of ice shards, a rare ice arch, frozen tarns,
 *       powder-snow pits, frost flowers and a few frost-bitten spruce.</li>
 * </ul>
 * Every placed feature is this overhaul's own, so no feature-order cycle can come from sharing with another biome.
 */
public final class ColdCoastRevamp {
    private ColdCoastRevamp() {}

    private static ResourceKey<ConfiguredFeature<?, ?>> ckey(String n) { return NTConfiguredFeatures.registerKey("cold_coast_" + n); }
    private static ResourceKey<PlacedFeature> pkey(String n) { return NTPlacedFeatures.registerKey("cold_coast_" + n); }

    // ---- configured ----
    private static final ResourceKey<ConfiguredFeature<?, ?>> SHORE_STACK_C = ckey("shore_stack");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SHORE_TOWER_C = ckey("shore_tower");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SHORE_ARCH_C = ckey("shore_arch");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SHORE_ROCK_C = ckey("shore_rock");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SHORE_COBBLE_C = ckey("shore_cobble_rock");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SHORE_PEBBLES_C = ckey("shore_pebbles");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SHORE_POOL_C = ckey("shore_tide_pool");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ICE_NEEDLE_C = ckey("ice_needle");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ICE_PILLAR_C = ckey("ice_pillar");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ICE_SHARDS_C = ckey("ice_shards");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ICE_ARCH_C = ckey("ice_arch");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ICE_POWDER_C = ckey("powder_pit");

    private static final ResourceKey<ConfiguredFeature<?, ?>> ICE_TWINS_C = ckey("ice_twins");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ICE_SERAC_C = ckey("ice_serac");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ICE_CAIRN_C = ckey("ice_cairn");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ICE_BLUE_SPIRE_C = ckey("ice_blue_spire");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ICE_TIERS_C = ckey("ice_tiers");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ICE_CREVASSE_C = ckey("ice_crevasse");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ICE_FLORA_C = ckey("ice_flora");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ICE_RIME_C = ckey("ice_rime");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SHORE_SKERRY_C = ckey("shore_skerry");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SHORE_PLINTH_C = ckey("shore_plinth");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SHORE_NEEDLE_C = ckey("shore_needle");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SHORE_BLOWHOLE_C = ckey("shore_blowhole");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SHORE_THRIFT_C = ckey("shore_thrift");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SHORE_HEATH_C = ckey("shore_heath");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SHORE_WRACK_C = ckey("shore_wrack");

    // ---- placed ----
    private static final ResourceKey<PlacedFeature> ICE_TWINS = pkey("ice_twins");
    private static final ResourceKey<PlacedFeature> ICE_SERAC = pkey("ice_serac");
    private static final ResourceKey<PlacedFeature> ICE_CAIRN = pkey("ice_cairn");
    private static final ResourceKey<PlacedFeature> ICE_BLUE_SPIRE = pkey("ice_blue_spire");
    private static final ResourceKey<PlacedFeature> ICE_TIERS = pkey("ice_tiers");
    private static final ResourceKey<PlacedFeature> ICE_CREVASSE = pkey("ice_crevasse");
    private static final ResourceKey<PlacedFeature> ICE_MORAINE = pkey("moraine_boulder");
    private static final ResourceKey<PlacedFeature> ICE_MORAINE_COBBLE = pkey("moraine_cobble");
    private static final ResourceKey<PlacedFeature> ICE_FLORA = pkey("ice_flora");
    private static final ResourceKey<PlacedFeature> ICE_FERNS = pkey("ice_ferns");
    private static final ResourceKey<PlacedFeature> ICE_RIME = pkey("ice_rime");
    private static final ResourceKey<PlacedFeature> ICE_BURROW = pkey("hare_burrow");
    private static final ResourceKey<PlacedFeature> SHORE_SKERRY = pkey("shore_skerry");
    private static final ResourceKey<PlacedFeature> SHORE_PLINTH = pkey("shore_plinth");
    private static final ResourceKey<PlacedFeature> SHORE_NEEDLE = pkey("shore_needle");
    private static final ResourceKey<PlacedFeature> SHORE_BLOWHOLE = pkey("shore_blowhole");
    private static final ResourceKey<PlacedFeature> SHORE_DRIFTWOOD = pkey("shore_driftwood");
    private static final ResourceKey<PlacedFeature> SHORE_THRIFT = pkey("shore_thrift");
    private static final ResourceKey<PlacedFeature> SHORE_HEATH = pkey("shore_heath");
    private static final ResourceKey<PlacedFeature> SHORE_WRACK = pkey("shore_wrack");
    private static final ResourceKey<BiomeModifier> ADD_ICE_HARES = NTBiomeModifiers.registerKey("cold_coast_ice_hares");
    private static final ResourceKey<PlacedFeature> SHORE_STACK = pkey("shore_stack");
    private static final ResourceKey<PlacedFeature> SHORE_TOWER = pkey("shore_tower");
    private static final ResourceKey<PlacedFeature> SHORE_ARCH = pkey("shore_arch");
    private static final ResourceKey<PlacedFeature> SHORE_ROCK = pkey("shore_rock");
    private static final ResourceKey<PlacedFeature> SHORE_COBBLE = pkey("shore_cobble_rock");
    private static final ResourceKey<PlacedFeature> SHORE_PEBBLES = pkey("shore_pebbles");
    private static final ResourceKey<PlacedFeature> SHORE_POOL = pkey("shore_tide_pool");
    private static final ResourceKey<PlacedFeature> SHORE_MOSS = pkey("shore_moss");
    private static final ResourceKey<PlacedFeature> SHORE_SPRUCE = pkey("shore_spruce");
    private static final ResourceKey<PlacedFeature> SHORE_KRUMMHOLZ = pkey("shore_krummholz");
    private static final ResourceKey<PlacedFeature> ICE_NEEDLE = pkey("ice_needle");
    private static final ResourceKey<PlacedFeature> ICE_PILLAR = pkey("ice_pillar");
    private static final ResourceKey<PlacedFeature> ICE_SHARDS = pkey("ice_shards");
    private static final ResourceKey<PlacedFeature> ICE_ARCH = pkey("ice_arch");
    private static final ResourceKey<PlacedFeature> ICE_TARN = pkey("ice_tarn");
    private static final ResourceKey<PlacedFeature> ICE_POWDER = pkey("powder_pit");
    private static final ResourceKey<PlacedFeature> ICE_BLOOMS = pkey("frost_blooms");
    private static final ResourceKey<PlacedFeature> ICE_SPRUCE = pkey("frost_spruce");
    private static final ResourceKey<PlacedFeature> ICE_SNOWY_SPRUCE = pkey("snowy_spruce");

    private static final ResourceKey<BiomeModifier> ADD_SHORE_ROCKS = NTBiomeModifiers.registerKey("cold_coast_shore_rocks");
    private static final ResourceKey<BiomeModifier> ADD_SHORE_WATER = NTBiomeModifiers.registerKey("cold_coast_shore_water");
    private static final ResourceKey<BiomeModifier> ADD_SHORE_PLANTS = NTBiomeModifiers.registerKey("cold_coast_shore_plants");
    private static final ResourceKey<BiomeModifier> ADD_ICE_ROCKS = NTBiomeModifiers.registerKey("cold_coast_ice_rocks");
    private static final ResourceKey<BiomeModifier> ADD_ICE_WATER = NTBiomeModifiers.registerKey("cold_coast_ice_water");
    private static final ResourceKey<BiomeModifier> ADD_ICE_PLANTS = NTBiomeModifiers.registerKey("cold_coast_ice_plants");

    private static BlockStateProvider mix(Object... pairs) {
        SimpleWeightedRandomList.Builder<BlockState> b = SimpleWeightedRandomList.builder();
        for (int i = 0; i < pairs.length; i += 2) {
            b.add(((Block) pairs[i]).defaultBlockState(), (Integer) pairs[i + 1]);
        }
        return new WeightedStateProvider(b);
    }

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        moreConfigured(context);
        // Stony Shore: wave-worn stacks of stone, andesite and tuff, banded with the shore's pale chalk
        BlockStateProvider shoreRock = mix(Blocks.STONE, 45, Blocks.ANDESITE, 25, Blocks.COBBLESTONE, 10, Blocks.TUFF, 12, Blocks.MOSSY_COBBLESTONE, 8);
        NTConfiguredFeatures.register(context, SHORE_STACK_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(shoreRock)
                .height(5, 12).radius(0.3F).taper(0.5F).lean(1).foundation(5).satellites(2).build());
        NTConfiguredFeatures.register(context, SHORE_TOWER_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(shoreRock)
                .band(Blocks.CALCITE.defaultBlockState(), 7, 2)
                .height(13, 22).radius(0.22F).taper(0.55F).lean(2).foundation(6).satellites(1).build());
        NTConfiguredFeatures.register(context, SHORE_ARCH_C, NTFeatures.NATURAL_ARCH.get(), SpireConfiguration.builder(shoreRock)
                .height(9, 13).radius(0.25F).foundation(6).build());
        NTConfiguredFeatures.register(context, SHORE_ROCK_C, Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.ANDESITE.defaultBlockState()));
        NTConfiguredFeatures.register(context, SHORE_COBBLE_C, Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.COBBLESTONE.defaultBlockState()));
        NTConfiguredFeatures.register(context, SHORE_PEBBLES_C, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.GRAVEL.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.STONE, Blocks.GRAVEL, Blocks.SAND, Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.ANDESITE, Blocks.COBBLESTONE)),
                UniformInt.of(3, 5), 1));
        NTConfiguredFeatures.register(context, SHORE_POOL_C, NTFeatures.SEALED_POOL.get(),
                new DeltaFeatureConfiguration(Blocks.WATER.defaultBlockState(), Blocks.ANDESITE.defaultBlockState(), UniformInt.of(3, 5), UniformInt.of(1, 2)));

        // Ice Spikes: needles, banded glacier pillars, shard clusters and an ice arch
        BlockStateProvider needle = mix(Blocks.PACKED_ICE, 50, Blocks.ICE, 25, Blocks.BLUE_ICE, 10, Blocks.SNOW_BLOCK, 15);
        NTConfiguredFeatures.register(context, ICE_NEEDLE_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(needle)
                .height(12, 26).radius(0.2F).taper(0.9F).lean(2).foundation(3).satellites(2).build());
        NTConfiguredFeatures.register(context, ICE_PILLAR_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(
                        mix(Blocks.PACKED_ICE, 45, Blocks.SNOW_BLOCK, 25, Blocks.ICE, 15, Blocks.BLUE_ICE, 15))
                .band(Blocks.BLUE_ICE.defaultBlockState(), 7, 2)
                .height(8, 16).radius(0.34F).taper(0.35F).neck(0.25F).lean(1).foundation(3).satellites(1).build());
        NTConfiguredFeatures.register(context, ICE_SHARDS_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(needle)
                .height(4, 8).radius(0.3F).taper(0.8F).lean(3).foundation(2).satellites(3).build());
        NTConfiguredFeatures.register(context, ICE_ARCH_C, NTFeatures.NATURAL_ARCH.get(), SpireConfiguration.builder(
                        mix(Blocks.PACKED_ICE, 60, Blocks.BLUE_ICE, 15, Blocks.ICE, 25))
                .height(9, 13).radius(0.25F).foundation(3).build());
        NTConfiguredFeatures.register(context, ICE_POWDER_C, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.POWDER_SNOW.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.SNOW_BLOCK, Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.PACKED_ICE)),
                UniformInt.of(2, 3), 1));
    }

    private static RandomPatchConfiguration patch(int tries, int xz, int y, BlockStateProvider blocks) {
        return new RandomPatchConfiguration(tries, xz, y, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(blocks)));
    }

    /** A single block set only on top of something solid, so it never floats. */
    private static RandomPatchConfiguration groundPatch(int tries, int xz, BlockStateProvider blocks) {
        return new RandomPatchConfiguration(tries, xz, 1, PlacementUtils.filtered(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(blocks),
                BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE,
                        BlockPredicate.hasSturdyFace(new Vec3i(0, -1, 0), net.minecraft.core.Direction.UP))));
    }

    private static BlockStateProvider states(Object... pairs) {
        SimpleWeightedRandomList.Builder<BlockState> b = SimpleWeightedRandomList.builder();
        for (int i = 0; i < pairs.length; i += 2) {
            b.add((BlockState) pairs[i], (Integer) pairs[i + 1]);
        }
        return new WeightedStateProvider(b);
    }

    private static void moreConfigured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        BlockStateProvider ice = mix(Blocks.PACKED_ICE, 50, Blocks.ICE, 25, Blocks.BLUE_ICE, 10, Blocks.SNOW_BLOCK, 15);
        // twin needles that lean together, a serac that is wider at the top, small ice cairns, deep-blue spires and banded tiers
        NTConfiguredFeatures.register(context, ICE_TWINS_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(ice)
                .height(10, 18).radius(0.18F).taper(0.8F).lean(5).foundation(3).satellites(1).build());
        NTConfiguredFeatures.register(context, ICE_SERAC_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(
                        mix(Blocks.PACKED_ICE, 50, Blocks.SNOW_BLOCK, 30, Blocks.ICE, 20))
                .height(7, 12).radius(0.22F).taper(0.1F).neck(0.6F).cap(2).lean(1).foundation(3).build());
        NTConfiguredFeatures.register(context, ICE_CAIRN_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(
                        mix(Blocks.SNOW_BLOCK, 50, Blocks.PACKED_ICE, 50))
                .height(3, 5).radius(0.45F).neck(0.5F).cap(1).foundation(1).satellites(2).build());
        NTConfiguredFeatures.register(context, ICE_BLUE_SPIRE_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(
                        mix(Blocks.BLUE_ICE, 55, Blocks.PACKED_ICE, 30, Blocks.ICE, 15))
                .height(14, 30).radius(0.16F).taper(1.0F).lean(3).foundation(3).satellites(1).build());
        NTConfiguredFeatures.register(context, ICE_TIERS_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(
                        mix(Blocks.PACKED_ICE, 80, Blocks.ICE, 20))
                .band(Blocks.SNOW_BLOCK.defaultBlockState(), 4, 1)
                .height(8, 14).radius(0.3F).taper(0.2F).lean(1).foundation(3).satellites(1).build());
        NTConfiguredFeatures.register(context, ICE_CREVASSE_C, NTFeatures.ICE_CREVASSE.get(), NoneFeatureConfiguration.INSTANCE);
        // hardy cold-ground plants, and a thin rime of snow that settles on the ground between the spikes
        NTConfiguredFeatures.register(context, ICE_FLORA_C, Feature.RANDOM_PATCH, patch(34, 5, 2, states(
                NTBlocks.FROST_LUPINE.get().defaultBlockState(), 3, NTBlocks.FROSTBELL.get().defaultBlockState(), 4,
                NTBlocks.GLACIER_LILY.get().defaultBlockState(), 3, NTBlocks.COTTON_GRASS.get().defaultBlockState(), 2,
                NTBlocks.SNOWDROP.get().defaultBlockState(), 2, Blocks.FERN.defaultBlockState(), 3)));
        NTConfiguredFeatures.register(context, ICE_RIME_C, Feature.RANDOM_PATCH, groundPatch(40, 6,
                BlockStateProvider.simple(Blocks.SNOW.defaultBlockState())));
        // Stony Shore: skerries, a wave-cut plinth with a flat cap, a banded needle, the blowhole, and the shore's own plants
        BlockStateProvider rock = mix(Blocks.STONE, 45, Blocks.ANDESITE, 25, Blocks.COBBLESTONE, 10, Blocks.TUFF, 12, Blocks.MOSSY_COBBLESTONE, 8);
        NTConfiguredFeatures.register(context, SHORE_SKERRY_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(rock)
                .height(2, 4).radius(0.55F).taper(0.4F).foundation(6).satellites(3).build());
        NTConfiguredFeatures.register(context, SHORE_PLINTH_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(rock)
                .band(Blocks.CALCITE.defaultBlockState(), 5, 1)
                .height(6, 10).radius(0.25F).neck(0.3F).cap(2).foundation(5).build());
        NTConfiguredFeatures.register(context, SHORE_NEEDLE_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(
                        mix(Blocks.TUFF, 55, Blocks.CALCITE, 20, Blocks.STONE, 25))
                .height(8, 15).radius(0.2F).taper(0.7F).lean(2).foundation(5).satellites(2).build());
        NTConfiguredFeatures.register(context, SHORE_BLOWHOLE_C, NTFeatures.SHORE_BLOWHOLE.get(), NoneFeatureConfiguration.INSTANCE);
        NTConfiguredFeatures.register(context, SHORE_THRIFT_C, Feature.RANDOM_PATCH, patch(30, 4, 2, states(
                Blocks.PINK_PETALS.defaultBlockState(), 4, Blocks.AZURE_BLUET.defaultBlockState(), 2,
                Blocks.OXEYE_DAISY.defaultBlockState(), 2, Blocks.FERN.defaultBlockState(), 2)));
        NTConfiguredFeatures.register(context, SHORE_HEATH_C, Feature.RANDOM_PATCH, patch(36, 5, 2, states(
                NTBlocks.HEATHER.get().defaultBlockState(), 6, Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 3), 2,
                Blocks.FERN.defaultBlockState(), 2)));
        NTConfiguredFeatures.register(context, SHORE_WRACK_C, Feature.RANDOM_PATCH, groundPatch(8, 3,
                BlockStateProvider.simple(Blocks.DRIED_KELP_BLOCK.defaultBlockState())));
    }

    private static void morePlaced(BootstrapContext<PlacedFeature> context, HolderGetter<ConfiguredFeature<?, ?>> c) {
        NTPlacedFeatures.gate("terrain");
        spot(context, c, ICE_TWINS_C, ICE_TWINS, 0, 8);
        spot(context, c, ICE_SERAC_C, ICE_SERAC, 1, 8);
        spot(context, c, ICE_CAIRN_C, ICE_CAIRN, 2, 8);
        spot(context, c, ICE_BLUE_SPIRE_C, ICE_BLUE_SPIRE, 3, 8);
        spot(context, c, ICE_TIERS_C, ICE_TIERS, 4, 8);
        spot(context, c, ICE_CREVASSE_C, ICE_CREVASSE, 5, 8);
        spot(context, c, SHORE_ROCK_C, ICE_MORAINE, 6, 8);
        spot(context, c, SHORE_COBBLE_C, ICE_MORAINE_COBBLE, 7, 8);
        ground(context, c, SHORE_SKERRY_C, SHORE_SKERRY, RarityFilter.onAverageOnceEvery(4));
        ground(context, c, SHORE_PLINTH_C, SHORE_PLINTH, RarityFilter.onAverageOnceEvery(16));
        ground(context, c, SHORE_NEEDLE_C, SHORE_NEEDLE, RarityFilter.onAverageOnceEvery(13));
        ground(context, c, SHORE_BLOWHOLE_C, SHORE_BLOWHOLE, RarityFilter.onAverageOnceEvery(14));
        ground(context, c, NTConfiguredFeatures.FALLEN_SPRUCE_KEY, SHORE_DRIFTWOOD, RarityFilter.onAverageOnceEvery(9));
        NTPlacedFeatures.gate("plants");
        ground(context, c, ICE_FLORA_C, ICE_FLORA, RarityFilter.onAverageOnceEvery(2));
        NTPlacedFeatures.register(context, ICE_FERNS, c.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(6)));
        ground(context, c, ICE_RIME_C, ICE_RIME, CountPlacement.of(1));
        ground(context, c, SHORE_THRIFT_C, SHORE_THRIFT, RarityFilter.onAverageOnceEvery(3));
        ground(context, c, SHORE_HEATH_C, SHORE_HEATH, RarityFilter.onAverageOnceEvery(3));
        ground(context, c, SHORE_WRACK_C, SHORE_WRACK, RarityFilter.onAverageOnceEvery(3));
        NTPlacedFeatures.gate("trees");
        List<PlacementModifier> burrow = new ArrayList<>(NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(7)));
        NTPlacedFeatures.register(context, ICE_BURROW, c.getOrThrow(NTConfiguredFeatures.RABBIT_BURROW_KEY), burrow);
        NTPlacedFeatures.gate(null);
    }

    private static List<PlacementModifier> spaced(PlacementModifier often) {
        List<PlacementModifier> all = new ArrayList<>(NTPlacedFeatures.onDryGround(often));
        all.add(all.size() - 1, NTPlacedTrees.spaced());
        return all;
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("terrain");
        // onGround looks at the sea floor, so the stacks and pools may stand in the shallows
        ground(context, c, SHORE_STACK_C, SHORE_STACK, RarityFilter.onAverageOnceEvery(4));
        ground(context, c, SHORE_TOWER_C, SHORE_TOWER, RarityFilter.onAverageOnceEvery(14));
        ground(context, c, SHORE_ARCH_C, SHORE_ARCH, RarityFilter.onAverageOnceEvery(60));
        ground(context, c, SHORE_ROCK_C, SHORE_ROCK, RarityFilter.onAverageOnceEvery(3));
        ground(context, c, SHORE_COBBLE_C, SHORE_COBBLE, RarityFilter.onAverageOnceEvery(5));
        ground(context, c, SHORE_PEBBLES_C, SHORE_PEBBLES, net.minecraft.world.level.levelgen.placement.CountPlacement.of(2));
        ground(context, c, SHORE_POOL_C, SHORE_POOL, RarityFilter.onAverageOnceEvery(9));
        ground(context, c, NTConfiguredFeatures.SHORE_MOSS_KEY, SHORE_MOSS, RarityFilter.onAverageOnceEvery(4));
        ground(context, c, ICE_NEEDLE_C, ICE_NEEDLE, RarityFilter.onAverageOnceEvery(7));
        ground(context, c, ICE_PILLAR_C, ICE_PILLAR, RarityFilter.onAverageOnceEvery(16));
        ground(context, c, ICE_SHARDS_C, ICE_SHARDS, RarityFilter.onAverageOnceEvery(5));
        ground(context, c, ICE_ARCH_C, ICE_ARCH, RarityFilter.onAverageOnceEvery(45));
        ground(context, c, NTConfiguredFeatures.BOREAL_TARN, ICE_TARN, RarityFilter.onAverageOnceEvery(10));
        ground(context, c, ICE_POWDER_C, ICE_POWDER, RarityFilter.onAverageOnceEvery(7));
        NTPlacedFeatures.gate("trees");
        NTPlacedFeatures.register(context, SHORE_SPRUCE, c.getOrThrow(NTConfiguredFeatures.FROST_SPRUCE_KEY), spaced(RarityFilter.onAverageOnceEvery(12)));
        NTPlacedFeatures.register(context, SHORE_KRUMMHOLZ, c.getOrThrow(NTConfiguredFeatures.KRUMMHOLZ_BIRCH_KEY), spaced(RarityFilter.onAverageOnceEvery(8)));
        NTPlacedFeatures.register(context, ICE_SPRUCE, c.getOrThrow(NTConfiguredFeatures.FROST_SPRUCE_KEY), spaced(RarityFilter.onAverageOnceEvery(7)));
        NTPlacedFeatures.register(context, ICE_SNOWY_SPRUCE, c.getOrThrow(NTConfiguredFeatures.SNOWY_SPRUCE_KEY), spaced(RarityFilter.onAverageOnceEvery(9)));
        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, ICE_BLOOMS, c.getOrThrow(NTConfiguredFeatures.BLUE_FROST_MEADOW),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(3)));
        morePlaced(context, c);
        NTPlacedFeatures.gate(null);
    }

    /** One of a biome's landmarks: spaced out so they never crowd or overlap (see NTPlacementFilter.landmark). */
    private static void spot(BootstrapContext<PlacedFeature> context, HolderGetter<ConfiguredFeature<?, ?>> c,
                             ResourceKey<ConfiguredFeature<?, ?>> feature, ResourceKey<PlacedFeature> key, int index, int count) {
        NTPlacedFeatures.register(context, key, c.getOrThrow(feature), NTPlacedFeatures.landmarkSpot(index, count));
    }

    private static void ground(BootstrapContext<PlacedFeature> context, HolderGetter<ConfiguredFeature<?, ?>> c,
                               ResourceKey<ConfiguredFeature<?, ?>> feature, ResourceKey<PlacedFeature> key, PlacementModifier often) {
        NTPlacedFeatures.register(context, key, c.getOrThrow(feature), NTPlacedFeatures.onGround(often));
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        add(context, biomes, features, ADD_SHORE_ROCKS, Biomes.STONY_SHORE, GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                SHORE_STACK, SHORE_TOWER, SHORE_ARCH, SHORE_ROCK, SHORE_COBBLE, SHORE_PEBBLES,
                SHORE_SKERRY, SHORE_PLINTH, SHORE_NEEDLE, SHORE_BLOWHOLE, SHORE_DRIFTWOOD);
        add(context, biomes, features, ADD_SHORE_WATER, Biomes.STONY_SHORE, GenerationStep.Decoration.LAKES, SHORE_POOL);
        add(context, biomes, features, ADD_SHORE_PLANTS, Biomes.STONY_SHORE, GenerationStep.Decoration.VEGETAL_DECORATION,
                SHORE_MOSS, SHORE_SPRUCE, SHORE_KRUMMHOLZ, SHORE_THRIFT, SHORE_HEATH, SHORE_WRACK);
        add(context, biomes, features, ADD_ICE_ROCKS, Biomes.ICE_SPIKES, GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                ICE_NEEDLE, ICE_PILLAR, ICE_SHARDS, ICE_ARCH, ICE_POWDER,
                ICE_TWINS, ICE_SERAC, ICE_CAIRN, ICE_BLUE_SPIRE, ICE_TIERS, ICE_CREVASSE, ICE_MORAINE, ICE_MORAINE_COBBLE);
        add(context, biomes, features, ADD_ICE_WATER, Biomes.ICE_SPIKES, GenerationStep.Decoration.LAKES, ICE_TARN);
        add(context, biomes, features, ADD_ICE_PLANTS, Biomes.ICE_SPIKES, GenerationStep.Decoration.VEGETAL_DECORATION,
                ICE_BLOOMS, ICE_SPRUCE, ICE_SNOWY_SPRUCE, ICE_FLORA, ICE_FERNS, ICE_RIME, ICE_BURROW);
        // snow hares: more rabbits (they come out white on the snow) than the vanilla ice plains
        context.register(ADD_ICE_HARES, new BiomeModifiers.AddSpawnsBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.ICE_SPIKES)),
                List.of(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.minecraft.world.entity.EntityType.RABBIT, 14, 2, 4))));
    }

    @SafeVarargs
    private static void add(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features,
                            ResourceKey<BiomeModifier> modifier, ResourceKey<Biome> biome, GenerationStep.Decoration step,
                            ResourceKey<PlacedFeature>... list) {
        List<Holder<PlacedFeature>> holders = new ArrayList<>();
        for (ResourceKey<PlacedFeature> k : list) {
            holders.add(features.getOrThrow(k));
        }
        context.register(modifier, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(biome)), HolderSet.direct(holders), step));
    }
}
