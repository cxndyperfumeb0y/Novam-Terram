package net.candyperfumeboy.novamterram.worldgen.biome.features.icespikes;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.SpireConfiguration;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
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
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.ground;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/**
 * Overhaul of the vanilla Ice Spikes biome, added on top of everything vanilla already places: tall needle spires,
 * banded glacier pillars, clusters of ice shards, twin needles, seracs, ice cairns, deep-blue spires, tiered pillars,
 * crevasses, a rare ice arch, frozen tarns, powder-snow pits, frost flowers, a rime of snow, hardy plants, snow hares
 * and a few frost-bitten spruce. Every key is this biome's own (prefix {@code ice_spikes_}).
 */
public final class IceSpikesFeatures {
    private IceSpikesFeatures() {}

    private static ResourceKey<ConfiguredFeature<?, ?>> ckey(String n) { return NTConfiguredFeatures.registerKey("ice_spikes_" + n); }
    private static ResourceKey<PlacedFeature> pkey(String n) { return NTPlacedFeatures.registerKey("ice_spikes_" + n); }

    // ---- configured ----
    private static final ResourceKey<ConfiguredFeature<?, ?>> NEEDLE_C = ckey("needle");
    private static final ResourceKey<ConfiguredFeature<?, ?>> PILLAR_C = ckey("pillar");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SHARDS_C = ckey("shards");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ARCH_C = ckey("arch");
    private static final ResourceKey<ConfiguredFeature<?, ?>> POWDER_C = ckey("powder_pit");
    private static final ResourceKey<ConfiguredFeature<?, ?>> TWINS_C = ckey("twins");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SERAC_C = ckey("serac");
    private static final ResourceKey<ConfiguredFeature<?, ?>> CAIRN_C = ckey("cairn");
    private static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_SPIRE_C = ckey("blue_spire");
    private static final ResourceKey<ConfiguredFeature<?, ?>> TIERS_C = ckey("tiers");
    private static final ResourceKey<ConfiguredFeature<?, ?>> CREVASSE_C = ckey("crevasse");
    private static final ResourceKey<ConfiguredFeature<?, ?>> FLORA_C = ckey("flora");
    private static final ResourceKey<ConfiguredFeature<?, ?>> RIME_C = ckey("rime");
    private static final ResourceKey<ConfiguredFeature<?, ?>> MORAINE_ROCK_C = ckey("moraine_rock");
    private static final ResourceKey<ConfiguredFeature<?, ?>> MORAINE_COBBLE_C = ckey("moraine_cobble_rock");

    // ---- placed ----
    private static final ResourceKey<PlacedFeature> NEEDLE = pkey("needle");
    private static final ResourceKey<PlacedFeature> PILLAR = pkey("pillar");
    private static final ResourceKey<PlacedFeature> SHARDS = pkey("shards");
    private static final ResourceKey<PlacedFeature> ARCH = pkey("arch");
    private static final ResourceKey<PlacedFeature> TARN = pkey("tarn");
    private static final ResourceKey<PlacedFeature> POWDER = pkey("powder_pit");
    private static final ResourceKey<PlacedFeature> TWINS = pkey("twins");
    private static final ResourceKey<PlacedFeature> SERAC = pkey("serac");
    private static final ResourceKey<PlacedFeature> CAIRN = pkey("cairn");
    private static final ResourceKey<PlacedFeature> BLUE_SPIRE = pkey("blue_spire");
    private static final ResourceKey<PlacedFeature> TIERS = pkey("tiers");
    private static final ResourceKey<PlacedFeature> CREVASSE = pkey("crevasse");
    private static final ResourceKey<PlacedFeature> MORAINE = pkey("moraine_boulder");
    private static final ResourceKey<PlacedFeature> MORAINE_COBBLE = pkey("moraine_cobble");
    private static final ResourceKey<PlacedFeature> FLORA = pkey("flora");
    private static final ResourceKey<PlacedFeature> FERNS = pkey("ferns");
    private static final ResourceKey<PlacedFeature> RIME = pkey("rime");
    private static final ResourceKey<PlacedFeature> BURROW = pkey("hare_burrow");
    private static final ResourceKey<PlacedFeature> BLOOMS = pkey("frost_blooms");
    private static final ResourceKey<PlacedFeature> SPRUCE = pkey("frost_spruce");
    private static final ResourceKey<PlacedFeature> SNOWY_SPRUCE = pkey("snowy_spruce");

    // ---- biome modifiers ----
    private static final ResourceKey<BiomeModifier> ADD_ROCKS = NTBiomeModifiers.registerKey("ice_spikes_rocks");
    private static final ResourceKey<BiomeModifier> ADD_WATER = NTBiomeModifiers.registerKey("ice_spikes_water");
    private static final ResourceKey<BiomeModifier> ADD_PLANTS = NTBiomeModifiers.registerKey("ice_spikes_plants");
    private static final ResourceKey<BiomeModifier> ADD_HARES = NTBiomeModifiers.registerKey("ice_spikes_hares");

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        // needles, banded glacier pillars, shard clusters and an ice arch
        BlockStateProvider needle = mix(Blocks.PACKED_ICE, 50, Blocks.ICE, 25, Blocks.BLUE_ICE, 10, Blocks.SNOW_BLOCK, 15);
        NTConfiguredFeatures.register(context, NEEDLE_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(needle)
                .height(12, 26).radius(0.2F).taper(0.9F).lean(2).foundation(3).satellites(2).build());
        NTConfiguredFeatures.register(context, PILLAR_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(
                        mix(Blocks.PACKED_ICE, 45, Blocks.SNOW_BLOCK, 25, Blocks.ICE, 15, Blocks.BLUE_ICE, 15))
                .band(Blocks.BLUE_ICE.defaultBlockState(), 7, 2)
                .height(8, 16).radius(0.34F).taper(0.35F).neck(0.25F).lean(1).foundation(3).satellites(1).build());
        NTConfiguredFeatures.register(context, SHARDS_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(needle)
                .height(4, 8).radius(0.3F).taper(0.8F).lean(3).foundation(2).satellites(3).build());
        NTConfiguredFeatures.register(context, ARCH_C, NTFeatures.NATURAL_ARCH.get(), SpireConfiguration.builder(
                        mix(Blocks.PACKED_ICE, 60, Blocks.BLUE_ICE, 15, Blocks.ICE, 25))
                .height(9, 13).radius(0.25F).foundation(3).build());
        NTConfiguredFeatures.register(context, POWDER_C, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.POWDER_SNOW.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.SNOW_BLOCK, Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.PACKED_ICE)),
                UniformInt.of(2, 3), 1));

        // twin needles that lean together, a serac that is wider at the top, small ice cairns, deep-blue spires and banded tiers
        BlockStateProvider ice = needle;
        NTConfiguredFeatures.register(context, TWINS_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(ice)
                .height(10, 18).radius(0.18F).taper(0.8F).lean(5).foundation(3).satellites(1).build());
        NTConfiguredFeatures.register(context, SERAC_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(
                        mix(Blocks.PACKED_ICE, 50, Blocks.SNOW_BLOCK, 30, Blocks.ICE, 20))
                .height(7, 12).radius(0.22F).taper(0.1F).neck(0.6F).cap(2).lean(1).foundation(3).build());
        NTConfiguredFeatures.register(context, CAIRN_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(
                        mix(Blocks.SNOW_BLOCK, 50, Blocks.PACKED_ICE, 50))
                .height(3, 5).radius(0.45F).neck(0.5F).cap(1).foundation(1).satellites(2).build());
        NTConfiguredFeatures.register(context, BLUE_SPIRE_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(
                        mix(Blocks.BLUE_ICE, 55, Blocks.PACKED_ICE, 30, Blocks.ICE, 15))
                .height(14, 30).radius(0.16F).taper(1.0F).lean(3).foundation(3).satellites(1).build());
        NTConfiguredFeatures.register(context, TIERS_C, NTFeatures.SPIRE.get(), SpireConfiguration.builder(
                        mix(Blocks.PACKED_ICE, 80, Blocks.ICE, 20))
                .band(Blocks.SNOW_BLOCK.defaultBlockState(), 4, 1)
                .height(8, 14).radius(0.3F).taper(0.2F).lean(1).foundation(3).satellites(1).build());
        NTConfiguredFeatures.register(context, CREVASSE_C, NTFeatures.ICE_CREVASSE.get(), NoneFeatureConfiguration.INSTANCE);
        // loose moraine stones on the ice, hardy cold-ground plants, and a thin rime of snow between the spikes
        NTConfiguredFeatures.register(context, MORAINE_ROCK_C, Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.ANDESITE.defaultBlockState()));
        NTConfiguredFeatures.register(context, MORAINE_COBBLE_C, Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.COBBLESTONE.defaultBlockState()));
        NTConfiguredFeatures.register(context, FLORA_C, Feature.RANDOM_PATCH, patch(34, 5, 2, states(
                NTBlocks.FROST_LUPINE.get().defaultBlockState(), 3, NTBlocks.FROSTBELL.get().defaultBlockState(), 4,
                NTBlocks.GLACIER_LILY.get().defaultBlockState(), 3, NTBlocks.COTTON_GRASS.get().defaultBlockState(), 2,
                NTBlocks.SNOWDROP.get().defaultBlockState(), 2, Blocks.FERN.defaultBlockState(), 3)));
        NTConfiguredFeatures.register(context, RIME_C, Feature.RANDOM_PATCH, groundPatch(40, 6,
                BlockStateProvider.simple(Blocks.SNOW.defaultBlockState())));
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("terrain");
        ground(context, c, NEEDLE_C, NEEDLE, RarityFilter.onAverageOnceEvery(7));
        ground(context, c, PILLAR_C, PILLAR, RarityFilter.onAverageOnceEvery(16));
        ground(context, c, SHARDS_C, SHARDS, RarityFilter.onAverageOnceEvery(5));
        ground(context, c, ARCH_C, ARCH, RarityFilter.onAverageOnceEvery(45));
        ground(context, c, NTConfiguredFeatures.BOREAL_TARN, TARN, RarityFilter.onAverageOnceEvery(10));
        ground(context, c, POWDER_C, POWDER, RarityFilter.onAverageOnceEvery(7));
        NTPlacedFeatures.gate("trees");
        NTPlacedFeatures.register(context, SPRUCE, c.getOrThrow(NTConfiguredFeatures.FROST_SPRUCE_KEY), spaced(RarityFilter.onAverageOnceEvery(7)));
        NTPlacedFeatures.register(context, SNOWY_SPRUCE, c.getOrThrow(NTConfiguredFeatures.SNOWY_SPRUCE_KEY), spaced(RarityFilter.onAverageOnceEvery(9)));
        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, BLOOMS, c.getOrThrow(NTConfiguredFeatures.BLUE_FROST_MEADOW),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(3)));
        // the biome's own formations: each is rare and only stands on level, dry ground inside the biome
        NTPlacedFeatures.gate("terrain");
        spot(context, c, TWINS_C, TWINS, 0, 8);
        spot(context, c, SERAC_C, SERAC, 1, 8);
        spot(context, c, CAIRN_C, CAIRN, 2, 8);
        spot(context, c, BLUE_SPIRE_C, BLUE_SPIRE, 3, 8);
        spot(context, c, TIERS_C, TIERS, 4, 8);
        spot(context, c, CREVASSE_C, CREVASSE, 5, 8);
        spot(context, c, MORAINE_ROCK_C, MORAINE, 6, 8);
        spot(context, c, MORAINE_COBBLE_C, MORAINE_COBBLE, 7, 8);
        NTPlacedFeatures.gate("plants");
        ground(context, c, FLORA_C, FLORA, RarityFilter.onAverageOnceEvery(2));
        NTPlacedFeatures.register(context, FERNS, c.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(6)));
        ground(context, c, RIME_C, RIME, CountPlacement.of(1));
        NTPlacedFeatures.gate("trees");
        List<PlacementModifier> burrow = new ArrayList<>(NTPlacedFeatures.onDryGround(RarityFilter.onAverageOnceEvery(7)));
        NTPlacedFeatures.register(context, BURROW, c.getOrThrow(NTConfiguredFeatures.RABBIT_BURROW_KEY), burrow);
        NTPlacedFeatures.gate(null);
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        addFeatures(context, biomes, features, ADD_ROCKS, GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                NEEDLE, PILLAR, SHARDS, ARCH, POWDER, TWINS, SERAC, CAIRN, BLUE_SPIRE, TIERS, CREVASSE, MORAINE, MORAINE_COBBLE);
        addFeatures(context, biomes, features, ADD_WATER, GenerationStep.Decoration.LAKES, TARN);
        addFeatures(context, biomes, features, ADD_PLANTS, GenerationStep.Decoration.VEGETAL_DECORATION,
                BLOOMS, SPRUCE, SNOWY_SPRUCE, FLORA, FERNS, RIME, BURROW);
        // snow hares: more rabbits (they come out white on the snow) than the vanilla ice plains
        context.register(ADD_HARES, new BiomeModifiers.AddSpawnsBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.ICE_SPIKES)),
                List.of(new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 14, 2, 4))));
    }

    @SafeVarargs
    private static void addFeatures(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features,
                                    ResourceKey<BiomeModifier> modifier, GenerationStep.Decoration step, ResourceKey<PlacedFeature>... list) {
        List<Holder<PlacedFeature>> holders = new ArrayList<>();
        for (ResourceKey<PlacedFeature> k : list) {
            holders.add(features.getOrThrow(k));
        }
        context.register(modifier, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.ICE_SPIKES)), HolderSet.direct(holders), step));
    }

    /** One of the biome's formations: rare, and only on level, dry ground. */
    private static void spot(BootstrapContext<PlacedFeature> context, HolderGetter<ConfiguredFeature<?, ?>> c,
                             ResourceKey<ConfiguredFeature<?, ?>> feature, ResourceKey<PlacedFeature> key, int index, int count) {
        NTPlacedFeatures.register(context, key, c.getOrThrow(feature), NTPlacedFeatures.formationSpot(RarityFilter.onAverageOnceEvery(40)));
    }

    /** A single block set only on top of something solid, so it never floats. */
    private static RandomPatchConfiguration groundPatch(int tries, int xz, BlockStateProvider blocks) {
        return new RandomPatchConfiguration(tries, xz, 1, PlacementUtils.filtered(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(blocks),
                BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE,
                        BlockPredicate.hasSturdyFace(new Vec3i(0, -1, 0), Direction.UP))));
    }

    private static BlockStateProvider mix(Object... pairs) {
        SimpleWeightedRandomList.Builder<BlockState> b = SimpleWeightedRandomList.builder();
        for (int i = 0; i < pairs.length; i += 2) {
            b.add(((Block) pairs[i]).defaultBlockState(), (Integer) pairs[i + 1]);
        }
        return new WeightedStateProvider(b);
    }

    private static BlockStateProvider states(Object... pairs) {
        SimpleWeightedRandomList.Builder<BlockState> b = SimpleWeightedRandomList.builder();
        for (int i = 0; i < pairs.length; i += 2) {
            b.add((BlockState) pairs[i], (Integer) pairs[i + 1]);
        }
        return new WeightedStateProvider(b);
    }
}
