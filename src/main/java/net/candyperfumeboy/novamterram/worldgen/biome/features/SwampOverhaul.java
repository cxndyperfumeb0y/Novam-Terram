package net.candyperfumeboy.novamterram.worldgen.biome.features;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedTrees;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;

/**
 * The shared plants of the two swamps (update 116): Spanish moss let down from the trees, the inkcap and deathcap
 * mushrooms (small and giant), and the extras that make the cool vanilla Swamp its own place: alders, mud flats.
 * The Cypress Bayou (warm, cypress and moss) uses the BAYOU_ keys from its biome; the vanilla Swamp (cool, alder and inkcap)
 * gets the SWAMP_ ones through biome modifiers. Every placed feature has its own name per biome, so no feature order can clash.
 */
public final class SwampOverhaul {
    private SwampOverhaul() {}

    // ---- configured ----
    private static ResourceKey<ConfiguredFeature<?, ?>> ckey(String name) { return NTConfiguredFeatures.registerKey(name); }
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOSS_HEAVY = ckey("spanish_moss_heavy");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOSS_LIGHT = ckey("spanish_moss_light");
    public static final ResourceKey<ConfiguredFeature<?, ?>> INKCAP_PATCH = ckey("inkcap_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DEATHCAP_PATCH = ckey("deathcap_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIG_INKCAP = ckey("big_inkcap");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIG_DEATHCAP = ckey("big_deathcap");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SWAMP_MUD_DISK = ckey("swamp_mud_disk");

    // ---- placed: the Cypress Bayou ----
    private static ResourceKey<PlacedFeature> pkey(String name) { return NTPlacedFeatures.registerKey(name); }
    public static final ResourceKey<PlacedFeature> BAYOU_MOSS = pkey("bayou_spanish_moss");
    public static final ResourceKey<PlacedFeature> BAYOU_DEATHCAPS = pkey("bayou_deathcaps");
    public static final ResourceKey<PlacedFeature> BAYOU_INKCAPS = pkey("bayou_inkcaps");
    public static final ResourceKey<PlacedFeature> BAYOU_BIG_DEATHCAP = pkey("bayou_big_deathcap");

    // ---- placed: the vanilla Swamp ----
    public static final ResourceKey<PlacedFeature> SWAMP_ALDER = pkey("swamp_alder");
    public static final ResourceKey<PlacedFeature> SWAMP_BIG_INKCAP = pkey("swamp_big_inkcap");
    public static final ResourceKey<PlacedFeature> SWAMP_BIG_DEATHCAP = pkey("swamp_big_deathcap");
    public static final ResourceKey<PlacedFeature> SWAMP_BIG_RED = pkey("swamp_big_red_mushroom");
    public static final ResourceKey<PlacedFeature> SWAMP_BIG_BROWN = pkey("swamp_big_brown_mushroom");
    public static final ResourceKey<PlacedFeature> SWAMP_INKCAPS = pkey("swamp_inkcaps");
    public static final ResourceKey<PlacedFeature> SWAMP_DEATHCAPS = pkey("swamp_deathcaps");
    public static final ResourceKey<PlacedFeature> SWAMP_SPANISH_MOSS = pkey("swamp_spanish_moss");
    public static final ResourceKey<PlacedFeature> SWAMP_MUD = pkey("swamp_mud_flats");

    private static final ResourceKey<BiomeModifier> ADD_SWAMP = NTBiomeModifiers.registerKey("swamp_overhaul");
    private static final ResourceKey<BiomeModifier> ADD_SWAMP_FLATS = NTBiomeModifiers.registerKey("swamp_overhaul_flats");

    private static RandomPatchConfiguration patch(int tries, int xz, int y, BlockStateProvider blocks) {
        return new RandomPatchConfiguration(tries, xz, y,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(blocks)));
    }

    private static BlockState cap(net.minecraft.world.level.block.Block block, boolean top) {
        return block.defaultBlockState().setValue(HugeMushroomBlock.DOWN, false).setValue(HugeMushroomBlock.UP, top);
    }

    private static BlockStateProvider stem() {
        return BlockStateProvider.simple(Blocks.MUSHROOM_STEM.defaultBlockState()
                .setValue(HugeMushroomBlock.UP, false).setValue(HugeMushroomBlock.DOWN, false));
    }

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        // Spanish moss: a lot of it in the bayou, a little in the swamp
        NTConfiguredFeatures.register(context, MOSS_HEAVY, NTFeatures.SPANISH_MOSS.get(), new SpanishMossFeature.Config(12, 6, 2, 4, 0.12F));
        NTConfiguredFeatures.register(context, MOSS_LIGHT, NTFeatures.SPANISH_MOSS.get(), new SpanishMossFeature.Config(6, 5, 1, 3, 0.08F));
        NTConfiguredFeatures.register(context, INKCAP_PATCH, Feature.RANDOM_PATCH, patch(16, 4, 2, BlockStateProvider.simple(NTBlocks.INKCAP.get())));
        NTConfiguredFeatures.register(context, DEATHCAP_PATCH, Feature.RANDOM_PATCH, patch(14, 4, 2, BlockStateProvider.simple(NTBlocks.DEATHCAP.get())));
        // The giant ones use the vanilla huge-mushroom shapes: a flat spreading cap (inkcap) and a dome (deathcap)
        NTConfiguredFeatures.register(context, BIG_INKCAP, Feature.HUGE_BROWN_MUSHROOM,
                new HugeMushroomFeatureConfiguration(BlockStateProvider.simple(cap(NTBlocks.INKCAP_BLOCK.get(), true)), stem(), 3));
        NTConfiguredFeatures.register(context, BIG_DEATHCAP, Feature.HUGE_RED_MUSHROOM,
                new HugeMushroomFeatureConfiguration(BlockStateProvider.simple(cap(NTBlocks.DEATHCAP_BLOCK.get(), true)), stem(), 2));
        // Mud flats: dark wet mud where the cool swamp's ground is lowest
        NTConfiguredFeatures.register(context, SWAMP_MUD_DISK, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.MUD.defaultBlockState()), List.of()),
                BlockPredicate.matchesBlocks(List.of(Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.COARSE_DIRT)),
                UniformInt.of(2, 4), 1));
    }

    private static List<PlacementModifier> trees(PlacementModifier howMany) {
        List<PlacementModifier> all = new ArrayList<>(NTPlacedFeatures.onDryGround(howMany));
        all.add(all.size() - 1, NTPlacedTrees.spaced());   // before the biome filter
        return all;
    }

    /** Spanish moss starts from the ground the trees stand on (the world-gen surface), because it looks up for the leaves. */
    private static List<PlacementModifier> mossAt(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome());
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("trees");
        NTPlacedFeatures.register(context, BAYOU_BIG_DEATHCAP, c.getOrThrow(BIG_DEATHCAP), trees(RarityFilter.onAverageOnceEvery(9)));
        NTPlacedFeatures.register(context, SWAMP_ALDER, c.getOrThrow(NTConfiguredFeatures.SWAMP_ALDER_KEY), trees(PlacementUtils.countExtra(1, 0.25F, 1)));
        NTPlacedFeatures.register(context, SWAMP_BIG_INKCAP, c.getOrThrow(BIG_INKCAP), trees(RarityFilter.onAverageOnceEvery(9)));
        NTPlacedFeatures.register(context, SWAMP_BIG_DEATHCAP, c.getOrThrow(BIG_DEATHCAP), trees(RarityFilter.onAverageOnceEvery(34)));
        // the vanilla huge red and brown mushrooms, back in the Swamp
        NTPlacedFeatures.register(context, SWAMP_BIG_RED, c.getOrThrow(net.minecraft.data.worldgen.features.TreeFeatures.HUGE_RED_MUSHROOM), trees(RarityFilter.onAverageOnceEvery(14)));
        NTPlacedFeatures.register(context, SWAMP_BIG_BROWN, c.getOrThrow(net.minecraft.data.worldgen.features.TreeFeatures.HUGE_BROWN_MUSHROOM), trees(RarityFilter.onAverageOnceEvery(10)));
        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, BAYOU_MOSS, c.getOrThrow(MOSS_HEAVY), mossAt(2));
        NTPlacedFeatures.register(context, SWAMP_SPANISH_MOSS, c.getOrThrow(MOSS_LIGHT), mossAt(1));
        NTPlacedFeatures.register(context, BAYOU_DEATHCAPS, c.getOrThrow(DEATHCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, BAYOU_INKCAPS, c.getOrThrow(INKCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(7)));
        NTPlacedFeatures.register(context, SWAMP_INKCAPS, c.getOrThrow(INKCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, SWAMP_DEATHCAPS, c.getOrThrow(DEATHCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(8)));
        NTPlacedFeatures.gate("terrain");
        NTPlacedFeatures.register(context, SWAMP_MUD, c.getOrThrow(SWAMP_MUD_DISK),
                List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID,
                        RandomOffsetPlacement.vertical(ConstantInt.of(-1)), BiomeFilter.biome()));
        NTPlacedFeatures.gate(null);
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        // The mud goes down first (local modifications), the rest with the plants; the moss is last so the trees are there to hold it
        context.register(ADD_SWAMP_FLATS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.SWAMP)), HolderSet.direct(features.getOrThrow(SWAMP_MUD)),
                GenerationStep.Decoration.LOCAL_MODIFICATIONS));
        List<Holder<PlacedFeature>> holders = new ArrayList<>();
        for (ResourceKey<PlacedFeature> k : List.of(SWAMP_ALDER, SWAMP_BIG_INKCAP, SWAMP_BIG_DEATHCAP, SWAMP_BIG_RED, SWAMP_BIG_BROWN,
                SWAMP_INKCAPS, SWAMP_DEATHCAPS, SWAMP_SPANISH_MOSS)) {
            holders.add(features.getOrThrow(k));
        }
        context.register(ADD_SWAMP, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.SWAMP)), HolderSet.direct(holders), GenerationStep.Decoration.VEGETAL_DECORATION));
    }
}
