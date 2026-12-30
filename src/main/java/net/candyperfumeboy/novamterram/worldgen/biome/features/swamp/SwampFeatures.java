package net.candyperfumeboy.novamterram.worldgen.biome.features.swamp;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/**
 * The cool vanilla Swamp (update 116 and after): alders, a rare wisteria, dead alder snags, the witch's garden and flowers,
 * inkcaps and deathcaps (small and giant), a little Spanish moss, shallow pools, mud flats and owl nests. Vanilla's own
 * trees stay. The shared shapes come from WetlandKit; every placed feature here has its own name.
 */
public final class SwampFeatures {
    private SwampFeatures() {}

    private static ResourceKey<ConfiguredFeature<?, ?>> ckey(String name) { return NTConfiguredFeatures.registerKey(name); }
    private static ResourceKey<PlacedFeature> pkey(String name) { return NTPlacedFeatures.registerKey(name); }

    public static final ResourceKey<PlacedFeature> SWAMP_WISTERIA = pkey("swamp_wisteria");
    public static final ResourceKey<PlacedFeature> SWAMP_ALDER_SNAG = pkey("swamp_alder_snag");
    public static final ResourceKey<PlacedFeature> SWAMP_NIGHTSHADE = pkey("swamp_nightshade");
    public static final ResourceKey<PlacedFeature> SWAMP_BELLADONNA = pkey("swamp_belladonna");
    public static final ResourceKey<PlacedFeature> SWAMP_WITCH_GARDEN = pkey("swamp_witch_garden");
    public static final ResourceKey<PlacedFeature> SWAMP_GLOWCAPS = pkey("swamp_glowcaps");
    public static final ResourceKey<PlacedFeature> SWAMP_ALDER = pkey("swamp_alder");
    public static final ResourceKey<PlacedFeature> SWAMP_BIG_INKCAP = pkey("swamp_big_inkcap");
    public static final ResourceKey<PlacedFeature> SWAMP_BIG_DEATHCAP = pkey("swamp_big_deathcap");
    public static final ResourceKey<PlacedFeature> SWAMP_BIG_RED = pkey("swamp_big_red_mushroom");
    public static final ResourceKey<PlacedFeature> SWAMP_BIG_BROWN = pkey("swamp_big_brown_mushroom");
    public static final ResourceKey<PlacedFeature> SWAMP_INKCAPS = pkey("swamp_inkcaps");
    public static final ResourceKey<PlacedFeature> SWAMP_DEATHCAPS = pkey("swamp_deathcaps");
    public static final ResourceKey<PlacedFeature> SWAMP_SPANISH_MOSS = pkey("swamp_spanish_moss");
    public static final ResourceKey<PlacedFeature> SWAMP_MUD = pkey("swamp_mud_flats");
    public static final ResourceKey<PlacedFeature> SWAMP_POOLS = pkey("swamp_pools");
    public static final ResourceKey<PlacedFeature> SWAMP_NESTS = pkey("swamp_owl_nests");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SWAMP_SNAG_CONFIGURED = ckey("swamp_alder_snag");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WITCH_GARDEN = ckey("swamp_witch_garden");
    private static final ResourceKey<BiomeModifier> ADD_NESTS = NTBiomeModifiers.registerKey("owl_nests");
    private static final ResourceKey<BiomeModifier> ADD_POOLS = NTBiomeModifiers.registerKey("swamp_pools");
    private static final ResourceKey<BiomeModifier> SWAMP_COLOURS = NTBiomeModifiers.registerKey("swamp_colours");
    private static final ResourceKey<BiomeModifier> ADD_SWAMP = NTBiomeModifiers.registerKey("swamp_overhaul");
    private static final ResourceKey<BiomeModifier> ADD_SWAMP_FLATS = NTBiomeModifiers.registerKey("swamp_overhaul_flats");

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        // A dead alder standing in the water, in place of the larch snag the Swamp had
        NTConfiguredFeatures.register(context, SWAMP_SNAG_CONFIGURED, NTFeatures.BOG_SNAG.get(),
                net.candyperfumeboy.novamterram.worldgen.tree.HandTreeConfiguration.of(NTBlocks.ALDER.log.get(), NTBlocks.ALDER.leaves.get(), 5, 1.6F, 0F));
        // a witch's garden: a mixed bed of nightshade and belladonna among alliums, blue orchids and lilacs
        NTConfiguredFeatures.register(context, WITCH_GARDEN, Feature.FLOWER, patch(40, 5, 2,
                new net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider(
                        net.minecraft.util.random.SimpleWeightedRandomList.<BlockState>builder()
                                .add(NTBlocks.NIGHTSHADE.get().defaultBlockState(), 5)
                                .add(NTBlocks.BELLADONNA.get().defaultBlockState(), 3)
                                .add(Blocks.ALLIUM.defaultBlockState(), 3)
                                .add(Blocks.BLUE_ORCHID.defaultBlockState(), 3)
                                .add(Blocks.LILAC.defaultBlockState(), 1)
                                .add(Blocks.BROWN_MUSHROOM.defaultBlockState(), 1))));
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("trees");
        NTPlacedFeatures.register(context, SWAMP_ALDER, c.getOrThrow(NTConfiguredFeatures.SWAMP_ALDER_KEY), spaced(PlacementUtils.countExtra(1, 0.25F, 1)));
        NTPlacedFeatures.register(context, SWAMP_BIG_INKCAP, c.getOrThrow(WetlandKit.BIG_INKCAP), spaced(RarityFilter.onAverageOnceEvery(9)));
        NTPlacedFeatures.register(context, SWAMP_BIG_DEATHCAP, c.getOrThrow(WetlandKit.BIG_DEATHCAP), spaced(RarityFilter.onAverageOnceEvery(34)));
        // the vanilla huge red and brown mushrooms, back in the Swamp
        NTPlacedFeatures.register(context, SWAMP_BIG_RED, c.getOrThrow(net.minecraft.data.worldgen.features.TreeFeatures.HUGE_RED_MUSHROOM), spaced(RarityFilter.onAverageOnceEvery(14)));
        NTPlacedFeatures.register(context, SWAMP_BIG_BROWN, c.getOrThrow(net.minecraft.data.worldgen.features.TreeFeatures.HUGE_BROWN_MUSHROOM), spaced(RarityFilter.onAverageOnceEvery(10)));
        // a very rare wisteria, and a dead alder snag where the larch snag used to stand
        NTPlacedFeatures.register(context, SWAMP_WISTERIA, c.getOrThrow(NTConfiguredFeatures.WISTERIA_TREE_KEY), spaced(RarityFilter.onAverageOnceEvery(70)));
        NTPlacedFeatures.register(context, SWAMP_ALDER_SNAG, c.getOrThrow(SWAMP_SNAG_CONFIGURED), spaced(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, SWAMP_NIGHTSHADE, c.getOrThrow(WetlandKit.NIGHTSHADE_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, SWAMP_BELLADONNA, c.getOrThrow(WetlandKit.BELLADONNA_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(5)));
        NTPlacedFeatures.register(context, SWAMP_WITCH_GARDEN, c.getOrThrow(WITCH_GARDEN), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.register(context, SWAMP_GLOWCAPS, c.getOrThrow(WetlandKit.GLOWCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.register(context, SWAMP_SPANISH_MOSS, c.getOrThrow(WetlandKit.MOSS_LIGHT), WetlandKit.mossAt(1));
        NTPlacedFeatures.register(context, SWAMP_INKCAPS, c.getOrThrow(WetlandKit.INKCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, SWAMP_DEATHCAPS, c.getOrThrow(WetlandKit.DEATHCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(8)));
        NTPlacedFeatures.gate("terrain");
        WetlandKit.registerNest(context, c, SWAMP_NESTS, 14);
        NTPlacedFeatures.register(context, SWAMP_POOLS, c.getOrThrow(WetlandKit.SWAMP_POOL),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));
        NTPlacedFeatures.register(context, SWAMP_MUD, c.getOrThrow(WetlandKit.SWAMP_MUD_DISK),
                List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID,
                        RandomOffsetPlacement.vertical(ConstantInt.of(-1)), BiomeFilter.biome()));
        NTPlacedFeatures.gate(null);
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        HolderSet<Biome> swamp = HolderSet.direct(biomes.getOrThrow(Biomes.SWAMP));
        // nests last of all, so the tree crowns are there to carry them
        context.register(ADD_NESTS, new BiomeModifiers.AddFeaturesBiomeModifier(swamp,
                HolderSet.direct(features.getOrThrow(SWAMP_NESTS)), GenerationStep.Decoration.TOP_LAYER_MODIFICATION));
        context.register(ADD_POOLS, new BiomeModifiers.AddFeaturesBiomeModifier(swamp,
                HolderSet.direct(features.getOrThrow(SWAMP_POOLS)), GenerationStep.Decoration.LAKES));
        context.register(ADD_SWAMP_FLATS, new BiomeModifiers.AddFeaturesBiomeModifier(swamp,
                HolderSet.direct(features.getOrThrow(SWAMP_MUD)), GenerationStep.Decoration.LOCAL_MODIFICATIONS));
        List<Holder<PlacedFeature>> holders = new ArrayList<>();
        for (ResourceKey<PlacedFeature> k : List.of(SWAMP_ALDER, SWAMP_BIG_INKCAP, SWAMP_BIG_DEATHCAP, SWAMP_BIG_RED, SWAMP_BIG_BROWN,
                SWAMP_WISTERIA, SWAMP_ALDER_SNAG, SWAMP_WITCH_GARDEN, SWAMP_NIGHTSHADE, SWAMP_BELLADONNA, SWAMP_GLOWCAPS,
                SWAMP_INKCAPS, SWAMP_DEATHCAPS, SWAMP_SPANISH_MOSS)) {
            holders.add(features.getOrThrow(k));
        }
        context.register(ADD_SWAMP, new BiomeModifiers.AddFeaturesBiomeModifier(swamp, HolderSet.direct(holders),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        // the Swamp's own colours: teal-green water, livelier foliage and grass
        context.register(SWAMP_COLOURS, new net.candyperfumeboy.novamterram.worldgen.NTBiomeModifierTypes.SwampLook(
                swamp, 0x3F7F76, 0x1A3836, 0x638036, 0x6A8639));
    }
}
