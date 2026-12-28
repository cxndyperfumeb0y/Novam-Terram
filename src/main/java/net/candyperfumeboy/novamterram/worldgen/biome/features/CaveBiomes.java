package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.datafixers.util.Pair;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.BiomeTags;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.CaveFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.AmbientMoodSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Update 143: ten cave biomes.
 * <ul>
 *   <li>under their own climates, as the Fungal Reach sits under the mushroom islands: the Glacial Cavern (cold country), the Rootmire
 *       (cool and humid), the Honeycomb Hollow (mild and humid), the Flooded Grotto (middling humidity), the Ossuary (dry, mild country)
 *       and the Dustvault (hot, dry country);</li>
 *   <li>deep down anywhere, told apart by warmth and by how far inland they are: the Crystal Hollows (cold, or temperate and inland),
 *       the Slate Galleries (temperate, near the coast), the Ember Caverns (hot, near the coast) and the Salt Cavern (hot, inland).</li>
 * </ul>
 * The boxes below never overlap each other, and keep clear of vanilla's lush caves (humidity above 0.7) and dripstone caves
 * (continentalness above 0.8), so every point of the underground belongs to exactly one cave biome.
 * Every placed feature belongs to one biome alone, so no feature-order cycle can come from sharing.
 */
public final class CaveBiomes {
    private CaveBiomes() {}

    // ================================================================================================
    // the features of each biome, written once: the same list builds the configured and placed features and the biome's decoration
    // ================================================================================================
    /** Registers one configured feature under the given key. */
    private interface Maker {
        void register(BootstrapContext<ConfiguredFeature<?, ?>> context, ResourceKey<ConfiguredFeature<?, ?>> key);
    }

    private record Feat(String biome, String name, Maker maker, ResourceKey<ConfiguredFeature<?, ?>> existing, List<PlacementModifier> modifiers) {}

    private static final List<Feat> FEATS = new ArrayList<>();

    private static void own(String biome, String name, Maker maker, List<PlacementModifier> modifiers) {
        FEATS.add(new Feat(biome, name, maker, null, modifiers));
    }

    private static void vanilla(String biome, String name, ResourceKey<ConfiguredFeature<?, ?>> existing, List<PlacementModifier> modifiers) {
        FEATS.add(new Feat(biome, name, null, existing, modifiers));
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> ckey(Feat f) { return NTConfiguredFeatures.registerKey("cave_" + f.biome + "_" + f.name); }
    private static ResourceKey<PlacedFeature> pkey(Feat f) { return NTPlacedFeatures.registerKey("cave_" + f.biome + "_" + f.name + "_placed"); }

    /** The decoration of one cave biome, in order (read by the biome factory). */
    public static List<ResourceKey<PlacedFeature>> featuresOf(ResourceKey<Biome> biome) {
        return featuresOf(biome.location().getPath());
    }

    private static List<ResourceKey<PlacedFeature>> featuresOf(String biome) {
        build();
        List<ResourceKey<PlacedFeature>> out = new ArrayList<>();
        for (Feat f : FEATS) {
            if (f.biome.equals(biome)) out.add(pkey(f));
        }
        return out;
    }

    // ---- placement helpers: the biome test comes before the expensive scan, so attempts in other biomes stop at once ----
    private static List<PlacementModifier> spread(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, BiomeFilter.biome());
    }

    /** The free block just above a cave floor. */
    private static List<PlacementModifier> floorAir(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, BiomeFilter.biome(),
                EnvironmentScanPlacement.scanningFor(Direction.DOWN, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12),
                RandomOffsetPlacement.vertical(ConstantInt.of(1)));
    }

    /** The floor block itself. */
    private static List<PlacementModifier> floorBlock(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, BiomeFilter.biome(),
                EnvironmentScanPlacement.scanningFor(Direction.DOWN, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12));
    }

    /** The free block just below a cave ceiling. */
    private static List<PlacementModifier> ceilingAir(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, BiomeFilter.biome(),
                EnvironmentScanPlacement.scanningFor(Direction.UP, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12),
                RandomOffsetPlacement.vertical(ConstantInt.of(-1)));
    }

    private static List<PlacementModifier> ore(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-56), VerticalAnchor.absolute(48)), BiomeFilter.biome());
    }

    private static List<PlacementModifier> rare(int onceEvery) {
        return List.of(RarityFilter.onAverageOnceEvery(onceEvery), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-48), VerticalAnchor.absolute(30)), BiomeFilter.biome());
    }

    // ---- configured helpers ----
    private static BlockStateProvider mix(Object... pairs) {
        SimpleWeightedRandomList.Builder<BlockState> b = SimpleWeightedRandomList.builder();
        for (int i = 0; i < pairs.length; i += 2) {
            BlockState state = pairs[i] instanceof BlockState s ? s : ((Block) pairs[i]).defaultBlockState();
            b.add(state, (Integer) pairs[i + 1]);
        }
        return new WeightedStateProvider(b);
    }

    private static BlockState cluster(Block block, Direction facing) {
        return block.defaultBlockState().setValue(BlockStateProperties.FACING, facing);
    }

    private static final BlockStateProvider NOTHING = null;

    /** A patch of ground with something growing on it: {@code plants} null for bare ground. */
    private static Maker patch(CaveSurface surface, BlockStateProvider ground, BlockStateProvider plants, int radiusMin, int radiusMax, float plantChance) {
        return (context, key) -> NTConfiguredFeatures.register(context, key, Feature.VEGETATION_PATCH, new VegetationPatchConfiguration(
                BlockTags.MOSS_REPLACEABLE, ground,
                plants == null ? PlacementUtils.inlinePlaced(Feature.NO_OP, NoneFeatureConfiguration.INSTANCE)
                        : PlacementUtils.inlinePlaced(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(plants)),
                surface, ConstantInt.of(1), 0.0F, 5, plantChance, UniformInt.of(radiusMin, radiusMax), 0.3F));
    }

    /** A column of one block, rising from the floor or hanging from the ceiling. */
    private static Maker column(Block block, Direction direction, int min, int max) {
        return (context, key) -> NTConfiguredFeatures.register(context, key, Feature.BLOCK_COLUMN, new BlockColumnConfiguration(
                List.of(BlockColumnConfiguration.layer(UniformInt.of(min, max), BlockStateProvider.simple(block))),
                direction, BlockPredicate.ONLY_IN_AIR_PREDICATE, true));
    }

    /** A round pool of a fluid let into the cave floor. */
    private static Maker pool(BlockState fluid, int radiusMin, int radiusMax) {
        return (context, key) -> NTConfiguredFeatures.register(context, key, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(fluid), List.of()),
                BlockPredicate.anyOf(BlockPredicate.matchesTag(BlockTags.BASE_STONE_OVERWORLD),
                        BlockPredicate.matchesBlocks(List.of(Blocks.BASALT, Blocks.SMOOTH_BASALT, Blocks.BLACKSTONE, Blocks.CALCITE, Blocks.CLAY,
                                Blocks.GRAVEL, Blocks.SAND, Blocks.SANDSTONE, Blocks.SNOW_BLOCK, Blocks.PACKED_ICE, Blocks.MUD, Blocks.MAGMA_BLOCK))),
                UniformInt.of(radiusMin, radiusMax), 1));
    }

    private static Maker vein(BlockState stone, BlockState deepslate, int size) {
        return (context, key) -> NTConfiguredFeatures.register(context, key, Feature.ORE, new OreConfiguration(List.of(
                OreConfiguration.target(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), stone),
                OreConfiguration.target(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), deepslate)), size));
    }

    /** A flooded clay basin with seagrass in it, like vanilla's lush-cave pools. */
    private static Maker basin(BlockStateProvider ground, int radiusMin, int radiusMax) {
        return (context, key) -> NTConfiguredFeatures.register(context, key, Feature.WATERLOGGED_VEGETATION_PATCH, new VegetationPatchConfiguration(
                BlockTags.MOSS_REPLACEABLE, ground,
                PlacementUtils.inlinePlaced(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.SEAGRASS))),
                CaveSurface.FLOOR, ConstantInt.of(3), 0.8F, 5, 0.1F, UniformInt.of(radiusMin, radiusMax), 0.7F));
    }

    private static Maker scatter(int tries, int xz, BlockStateProvider blocks) {
        return (context, key) -> NTConfiguredFeatures.register(context, key, Feature.RANDOM_PATCH, new RandomPatchConfiguration(tries, xz, 2,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(blocks))));
    }

    // ================================================================================================
    // the biomes
    // ================================================================================================
    public static final String CRYSTAL = "crystal_hollows", EMBER = "ember_caverns", DUSTVAULT = "dustvault", OSSUARY = "ossuary",
            FLOODED = "flooded_grotto", GLACIAL = "glacial_cavern", SLATE = "slate_galleries", ROOTMIRE = "rootmire",
            HONEYCOMB = "honeycomb_hollow", SALT = "salt_cavern", GENERAL = "general";

    /** The formation feature: shape, blocks, up from the floor or down from the ceiling, length and base radius. */
    private static Maker form(CaveFormationConfiguration.Shape shape, BlockStateProvider blocks, boolean hanging, int minLen, int maxLen, int minRad, int maxRad) {
        return (context, key) -> NTConfiguredFeatures.register(context, key, NTFeatures.CAVE_FORMATION.get(),
                new CaveFormationConfiguration(shape, blocks, hanging, minLen, maxLen, minRad, maxRad));
    }

    private static final CaveFormationConfiguration.Shape SPIKE = CaveFormationConfiguration.Shape.SPIKE, LEAN = CaveFormationConfiguration.Shape.LEAN,
            COLUMN = CaveFormationConfiguration.Shape.COLUMN, CLUSTER = CaveFormationConfiguration.Shape.CLUSTER,
            CURTAIN = CaveFormationConfiguration.Shape.CURTAIN, HOODOO = CaveFormationConfiguration.Shape.HOODOO;

    /** Built on first use (the mod's own blocks are looked up here, so it must not run before they exist). */
    private static void build() {
        if (!FEATS.isEmpty()) return;
        Block salt = NTBlocks.ROCK_SALT.get(), ember = NTBlocks.EMBERSTONE.get(), fossil = NTBlocks.FOSSIL_STONE.get();
        Block slate = NTBlocks.SLATE.rock.get(), gneiss = NTBlocks.GNEISS.rock.get();

        // ---- Crystal Hollows: amethyst geodes, calcite spires and obelisks, glittering clusters ----
        vanilla(CRYSTAL, "geode", CaveFeatures.AMETHYST_GEODE, rare(3));
        own(CRYSTAL, "floor", patch(CaveSurface.FLOOR, mix(Blocks.CALCITE, 5, Blocks.SMOOTH_BASALT, 2, Blocks.TUFF, 2),
                mix(cluster(Blocks.AMETHYST_CLUSTER, Direction.UP), 3, cluster(Blocks.LARGE_AMETHYST_BUD, Direction.UP), 3,
                        cluster(Blocks.MEDIUM_AMETHYST_BUD, Direction.UP), 4, cluster(Blocks.SMALL_AMETHYST_BUD, Direction.UP), 4), 3, 5, 0.25F), floorAir(10));
        own(CRYSTAL, "ceiling", patch(CaveSurface.CEILING, mix(Blocks.CALCITE, 4, Blocks.AMETHYST_BLOCK, 2),
                mix(cluster(Blocks.AMETHYST_CLUSTER, Direction.DOWN), 3, cluster(Blocks.LARGE_AMETHYST_BUD, Direction.DOWN), 3,
                        cluster(Blocks.MEDIUM_AMETHYST_BUD, Direction.DOWN), 4, cluster(Blocks.SMALL_AMETHYST_BUD, Direction.DOWN), 4), 3, 5, 0.2F), ceilingAir(8));
        own(CRYSTAL, "spires", form(SPIKE, mix(Blocks.CALCITE, 7, Blocks.AMETHYST_BLOCK, 1), false, 5, 11, 2, 3), floorAir(7));
        own(CRYSTAL, "leaners", form(LEAN, mix(Blocks.CALCITE, 5, Blocks.SMOOTH_QUARTZ, 2), false, 6, 10, 2, 2), floorAir(4));
        own(CRYSTAL, "obelisks", form(COLUMN, mix(Blocks.CALCITE, 6, Blocks.AMETHYST_BLOCK, 1), false, 8, 14, 3, 4), floorAir(4));
        own(CRYSTAL, "hangers", form(SPIKE, mix(Blocks.CALCITE, 7, Blocks.AMETHYST_BLOCK, 1), true, 5, 10, 2, 3), ceilingAir(8));
        own(CRYSTAL, "curtains", form(CURTAIN, mix(Blocks.CALCITE, 5, Blocks.TUFF, 1), true, 5, 9, 1, 1), ceilingAir(3));
        own(CRYSTAL, "clusters", form(CLUSTER, mix(Blocks.AMETHYST_BLOCK, 2, Blocks.CALCITE, 3), false, 3, 6, 2, 2), floorAir(3));
        vanilla(CRYSTAL, "lichen", CaveFeatures.GLOW_LICHEN, spread(18));

        // ---- Ember Caverns: basalt spires veined with emberstone, lava pools, glowstone on the roof ----
        own(EMBER, "lava", pool(Blocks.LAVA.defaultBlockState(), 2, 3), floorBlock(3));
        own(EMBER, "magma", vein(Blocks.MAGMA_BLOCK.defaultBlockState(), Blocks.MAGMA_BLOCK.defaultBlockState(), 10), ore(8));
        own(EMBER, "embers", vein(ember.defaultBlockState(), ember.defaultBlockState(), 12), ore(8));
        own(EMBER, "floor", patch(CaveSurface.FLOOR, mix(Blocks.BASALT, 5, Blocks.BLACKSTONE, 2, Blocks.MAGMA_BLOCK, 1), NOTHING, 3, 6, 0.0F), floorAir(12));
        own(EMBER, "spires", form(SPIKE, mix(Blocks.BASALT, 6, ember, 1, Blocks.BLACKSTONE, 1), false, 6, 13, 2, 4), floorAir(8));
        own(EMBER, "pillars", form(COLUMN, mix(Blocks.BASALT, 5, ember, 1), false, 8, 14, 3, 4), floorAir(3));
        own(EMBER, "hangers", form(SPIKE, mix(Blocks.BASALT, 6, ember, 1), true, 5, 11, 2, 3), ceilingAir(8));
        own(EMBER, "clusters", form(CLUSTER, mix(Blocks.BLACKSTONE, 3, Blocks.BASALT, 3, ember, 1), false, 3, 7, 2, 3), floorAir(3));
        own(EMBER, "balanced", form(HOODOO, mix(Blocks.BLACKSTONE, 4, Blocks.BASALT, 2), false, 6, 9, 2, 3), floorAir(3));
        own(EMBER, "glow", column(Blocks.GLOWSTONE, Direction.DOWN, 1, 2), ceilingAir(6));

        // ---- Dustvault: drifts of sand, banded hoodoos, sandstone pillars and ragged cliffs ----
        own(DUSTVAULT, "floor", patch(CaveSurface.FLOOR, mix(Blocks.SAND, 6, Blocks.SANDSTONE, 2, Blocks.SMOOTH_SANDSTONE, 1),
                mix(Blocks.DEAD_BUSH, 1), 3, 6, 0.08F), floorAir(14));
        own(DUSTVAULT, "hoodoos", form(HOODOO, mix(Blocks.SANDSTONE, 5, Blocks.CUT_SANDSTONE, 1), false, 7, 11, 2, 3), floorAir(6));
        own(DUSTVAULT, "red_hoodoos", form(HOODOO, mix(Blocks.RED_SANDSTONE, 4, Blocks.ORANGE_TERRACOTTA, 2), false, 5, 8, 2, 3), floorAir(3));
        own(DUSTVAULT, "pillars", form(COLUMN, mix(Blocks.SANDSTONE, 4, Blocks.CUT_SANDSTONE, 1), false, 8, 14, 3, 4), floorAir(4));
        own(DUSTVAULT, "spires", form(SPIKE, mix(Blocks.SANDSTONE, 5, Blocks.SMOOTH_SANDSTONE, 1), false, 4, 8, 2, 3), floorAir(7));
        own(DUSTVAULT, "hangers", form(SPIKE, mix(Blocks.SANDSTONE, 5, Blocks.CUT_SANDSTONE, 1), true, 4, 9, 2, 3), ceilingAir(8));
        own(DUSTVAULT, "cliffs", form(CURTAIN, mix(Blocks.SANDSTONE, 4, Blocks.RED_SANDSTONE, 1), true, 4, 8, 1, 1), ceilingAir(4));
        own(DUSTVAULT, "bands", vein(Blocks.ORANGE_TERRACOTTA.defaultBlockState(), Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 14), ore(6));

        // ---- Ossuary: bone spurs, rib curtains, fossil stone, gravel and cobwebs ----
        own(OSSUARY, "floor", patch(CaveSurface.FLOOR, mix(Blocks.COARSE_DIRT, 4, Blocks.GRAVEL, 2),
                mix(Blocks.DEAD_BUSH, 2, Blocks.BROWN_MUSHROOM, 1), 3, 5, 0.1F), floorAir(10));
        own(OSSUARY, "spurs", form(SPIKE, mix(Blocks.BONE_BLOCK, 5, fossil, 1), false, 3, 8, 1, 2), floorAir(9));
        own(OSSUARY, "heaps", form(CLUSTER, mix(Blocks.BONE_BLOCK, 4, fossil, 2), false, 3, 6, 2, 2), floorAir(4));
        own(OSSUARY, "ribs", form(CURTAIN, mix(Blocks.BONE_BLOCK, 5, fossil, 1), true, 3, 7, 1, 1), ceilingAir(4));
        own(OSSUARY, "pillars", form(COLUMN, mix(fossil, 4, Blocks.BONE_BLOCK, 2), false, 8, 14, 2, 3), floorAir(3));
        own(OSSUARY, "hangers", form(SPIKE, mix(fossil, 4, Blocks.BONE_BLOCK, 1), true, 4, 9, 2, 2), ceilingAir(6));
        own(OSSUARY, "stone", vein(fossil.defaultBlockState(), fossil.defaultBlockState(), 14), ore(8));
        own(OSSUARY, "webs", patch(CaveSurface.CEILING, mix(Blocks.COARSE_DIRT, 1), mix(Blocks.COBWEB, 1), 3, 5, 0.18F), ceilingAir(10));

        // ---- Flooded Grotto: clay basins and pools under a dripping, flowstone-hung roof ----
        own(FLOODED, "basin", basin(mix(Blocks.CLAY, 6, Blocks.GRAVEL, 2), 4, 7), floorAir(14));
        own(FLOODED, "pool", pool(Blocks.WATER.defaultBlockState(), 3, 5), floorBlock(4));
        own(FLOODED, "moss", patch(CaveSurface.CEILING, mix(Blocks.MOSS_BLOCK, 1), mix(Blocks.HANGING_ROOTS, 1), 3, 5, 0.15F), ceilingAir(8));
        own(FLOODED, "stalagmites", form(SPIKE, mix(Blocks.DRIPSTONE_BLOCK, 4, Blocks.CALCITE, 2), false, 3, 8, 1, 2), floorAir(8));
        own(FLOODED, "stalactites", form(SPIKE, mix(Blocks.DRIPSTONE_BLOCK, 4, Blocks.CALCITE, 2), true, 4, 10, 1, 2), ceilingAir(10));
        own(FLOODED, "columns", form(COLUMN, mix(Blocks.DRIPSTONE_BLOCK, 4, Blocks.CALCITE, 2), false, 8, 14, 2, 3), floorAir(4));
        own(FLOODED, "flowstone", form(CURTAIN, mix(Blocks.CALCITE, 3, Blocks.DRIPSTONE_BLOCK, 2), true, 4, 8, 1, 1), ceilingAir(3));
        vanilla(FLOODED, "dripstone", CaveFeatures.DRIPSTONE_CLUSTER, spread(10));
        vanilla(FLOODED, "lichen", CaveFeatures.GLOW_LICHEN, spread(16));

        // ---- Glacial Cavern: ice spires, icicles, frozen waterfalls and pits of powder snow ----
        own(GLACIAL, "floor", patch(CaveSurface.FLOOR, mix(Blocks.SNOW_BLOCK, 5, Blocks.PACKED_ICE, 3, Blocks.BLUE_ICE, 1), NOTHING, 3, 6, 0.0F), floorAir(10));
        own(GLACIAL, "ceiling", patch(CaveSurface.CEILING, mix(Blocks.PACKED_ICE, 3, Blocks.BLUE_ICE, 1), NOTHING, 3, 5, 0.0F), ceilingAir(8));
        own(GLACIAL, "spires", form(SPIKE, mix(Blocks.PACKED_ICE, 4, Blocks.BLUE_ICE, 2), false, 5, 11, 2, 3), floorAir(8));
        own(GLACIAL, "leaners", form(LEAN, mix(Blocks.PACKED_ICE, 4, Blocks.BLUE_ICE, 1), false, 6, 10, 2, 2), floorAir(3));
        own(GLACIAL, "icicles", form(SPIKE, mix(Blocks.PACKED_ICE, 4, Blocks.BLUE_ICE, 1), true, 5, 12, 2, 3), ceilingAir(12));
        own(GLACIAL, "pillars", form(COLUMN, mix(Blocks.PACKED_ICE, 4, Blocks.BLUE_ICE, 2), false, 8, 14, 2, 3), floorAir(4));
        own(GLACIAL, "falls", form(CURTAIN, mix(Blocks.PACKED_ICE, 3, Blocks.BLUE_ICE, 1), true, 5, 10, 1, 1), ceilingAir(4));
        own(GLACIAL, "powder", pool(Blocks.POWDER_SNOW.defaultBlockState(), 2, 3), floorBlock(2));
        vanilla(GLACIAL, "lichen", CaveFeatures.GLOW_LICHEN, spread(8));

        // ---- Slate Galleries: ore-rich dark rock, slate and gneiss spires, tuff pillars ----
        own(SLATE, "iron", vein(Blocks.IRON_ORE.defaultBlockState(), Blocks.DEEPSLATE_IRON_ORE.defaultBlockState(), 14), ore(10));
        own(SLATE, "copper", vein(Blocks.COPPER_ORE.defaultBlockState(), Blocks.DEEPSLATE_COPPER_ORE.defaultBlockState(), 12), ore(8));
        own(SLATE, "lapis", vein(Blocks.LAPIS_ORE.defaultBlockState(), Blocks.DEEPSLATE_LAPIS_ORE.defaultBlockState(), 6), ore(4));
        own(SLATE, "spires", form(SPIKE, mix(slate, 5, gneiss, 2, Blocks.TUFF, 1), false, 5, 11, 2, 3), floorAir(8));
        own(SLATE, "hangers", form(SPIKE, mix(slate, 5, gneiss, 2, Blocks.TUFF, 1), true, 5, 11, 2, 3), ceilingAir(8));
        own(SLATE, "pillars", form(COLUMN, mix(slate, 4, gneiss, 3), false, 8, 14, 3, 4), floorAir(4));
        own(SLATE, "stacks", form(HOODOO, mix(gneiss, 4, slate, 3), false, 6, 10, 2, 3), floorAir(3));
        own(SLATE, "sheets", form(CURTAIN, mix(slate, 4, gneiss, 1), true, 5, 9, 1, 1), ceilingAir(3));
        own(SLATE, "heaps", form(CLUSTER, mix(slate, 3, gneiss, 3, Blocks.TUFF, 1), false, 3, 6, 2, 3), floorAir(3));
        vanilla(SLATE, "lichen", CaveFeatures.GLOW_LICHEN, spread(14));

        // ---- Rootmire: mud mounds, root pillars, hanging roots, azaleas and glow berries ----
        own(ROOTMIRE, "floor", patch(CaveSurface.FLOOR, mix(Blocks.MUD, 6, Blocks.ROOTED_DIRT, 3, Blocks.PODZOL, 2),
                mix(Blocks.BROWN_MUSHROOM, 3, Blocks.FERN, 2, Blocks.MOSS_CARPET, 2), 3, 6, 0.2F), floorAir(14));
        own(ROOTMIRE, "stilts", column(Blocks.MUDDY_MANGROVE_ROOTS, Direction.UP, 1, 3), floorAir(8));
        own(ROOTMIRE, "trunks", form(COLUMN, mix(Blocks.MUDDY_MANGROVE_ROOTS, 3, Blocks.MANGROVE_LOG, 2), false, 8, 14, 2, 3), floorAir(4));
        own(ROOTMIRE, "mounds", form(HOODOO, mix(Blocks.MUD, 4, Blocks.ROOTED_DIRT, 2), false, 4, 7, 2, 3), floorAir(4));
        own(ROOTMIRE, "taproots", form(SPIKE, mix(Blocks.ROOTED_DIRT, 4, Blocks.MUDDY_MANGROVE_ROOTS, 2), true, 4, 9, 1, 2), ceilingAir(9));
        own(ROOTMIRE, "mats", form(CURTAIN, mix(Blocks.ROOTED_DIRT, 3, Blocks.MOSS_BLOCK, 2), true, 4, 8, 1, 1), ceilingAir(3));
        own(ROOTMIRE, "roots", patch(CaveSurface.CEILING, mix(Blocks.ROOTED_DIRT, 3, Blocks.MOSS_BLOCK, 2), mix(Blocks.HANGING_ROOTS, 1), 3, 6, 0.3F), ceilingAir(14));
        vanilla(ROOTMIRE, "azalea", CaveFeatures.ROOTED_AZALEA_TREE, ceilingAir(3));
        vanilla(ROOTMIRE, "vines", CaveFeatures.CAVE_VINE, ceilingAir(8));

        // ---- Honeycomb Hollow: grass and flowers underfoot, honeycomb mounds and honey drips overhead ----
        own(HONEYCOMB, "floor", patch(CaveSurface.FLOOR, mix(Blocks.GRASS_BLOCK, 5, Blocks.MOSS_BLOCK, 2),
                mix(Blocks.SHORT_GRASS, 4, Blocks.DANDELION, 2, Blocks.AZURE_BLUET, 2, Blocks.OXEYE_DAISY, 2, Blocks.ALLIUM, 1), 3, 6, 0.3F), floorAir(12));
        own(HONEYCOMB, "ceiling", patch(CaveSurface.CEILING, mix(Blocks.HONEYCOMB_BLOCK, 5, Blocks.MOSS_BLOCK, 2),
                mix(Blocks.OCHRE_FROGLIGHT, 2, Blocks.HANGING_ROOTS, 3, Blocks.BEE_NEST, 1), 3, 6, 0.1F), ceilingAir(10));
        own(HONEYCOMB, "combs", form(SPIKE, mix(Blocks.HONEYCOMB_BLOCK, 6, Blocks.HONEY_BLOCK, 1), false, 3, 7, 2, 2), floorAir(6));
        own(HONEYCOMB, "hives", form(HOODOO, mix(Blocks.HONEYCOMB_BLOCK, 4, Blocks.MOSS_BLOCK, 1), false, 4, 7, 2, 3), floorAir(3));
        own(HONEYCOMB, "pillars", form(COLUMN, mix(Blocks.HONEYCOMB_BLOCK, 4, Blocks.MOSS_BLOCK, 1), false, 8, 14, 2, 3), floorAir(3));
        own(HONEYCOMB, "drips", form(SPIKE, mix(Blocks.HONEYCOMB_BLOCK, 5, Blocks.HONEY_BLOCK, 1), true, 4, 9, 1, 2), ceilingAir(8));
        own(HONEYCOMB, "sheets", form(CURTAIN, mix(Blocks.HONEYCOMB_BLOCK, 4, Blocks.HONEY_BLOCK, 2), true, 4, 8, 1, 1), ceilingAir(3));
        vanilla(HONEYCOMB, "vines", CaveFeatures.CAVE_VINE, ceilingAir(6));

        // ---- Salt Cavern: rock salt crystals, white spires and shallow brine ----
        own(SALT, "floor", patch(CaveSurface.FLOOR, mix(salt, 4, Blocks.CALCITE, 2, Blocks.WHITE_TERRACOTTA, 1), NOTHING, 3, 6, 0.0F), floorAir(10));
        own(SALT, "ceiling", patch(CaveSurface.CEILING, mix(salt, 3, Blocks.CALCITE, 1), NOTHING, 3, 5, 0.0F), ceilingAir(8));
        own(SALT, "spires", form(SPIKE, mix(salt, 6, Blocks.CALCITE, 2), false, 4, 10, 2, 3), floorAir(9));
        own(SALT, "leaners", form(LEAN, mix(salt, 5, Blocks.CALCITE, 1), false, 6, 10, 2, 2), floorAir(3));
        own(SALT, "hangers", form(SPIKE, mix(salt, 6, Blocks.CALCITE, 2), true, 4, 10, 2, 3), ceilingAir(10));
        own(SALT, "columns", form(COLUMN, mix(salt, 5, Blocks.CALCITE, 1), false, 8, 14, 3, 4), floorAir(4));
        own(SALT, "curtains", form(CURTAIN, mix(salt, 4, Blocks.CALCITE, 1), true, 5, 9, 1, 1), ceilingAir(4));
        own(SALT, "clusters", form(CLUSTER, mix(salt, 5, Blocks.CALCITE, 2), false, 3, 6, 2, 3), floorAir(3));
        own(SALT, "veins", vein(salt.defaultBlockState(), salt.defaultBlockState(), 14), ore(8));
        own(SALT, "brine", pool(Blocks.WATER.defaultBlockState(), 3, 5), floorBlock(3));
        vanilla(SALT, "lichen", CaveFeatures.GLOW_LICHEN, spread(10));

        // ---- the rest of the underground: a few plain stone formations in every overworld cave (added to all overworld biomes) ----
        own(GENERAL, "spires", form(SPIKE, mix(Blocks.STONE, 5, Blocks.ANDESITE, 1, Blocks.TUFF, 1), false, 3, 7, 1, 2), floorAir(3));
        own(GENERAL, "hangers", form(SPIKE, mix(Blocks.STONE, 5, Blocks.ANDESITE, 1, Blocks.TUFF, 1), true, 3, 8, 1, 2), ceilingAir(3));
        own(GENERAL, "pillars", form(COLUMN, mix(Blocks.STONE, 5, Blocks.ANDESITE, 1), false, 7, 13, 2, 3), floorAir(1));
        own(GENERAL, "hoodoos", form(HOODOO, mix(Blocks.STONE, 4, Blocks.ANDESITE, 1), false, 4, 7, 1, 2), floorAir(1));
    }

    // ================================================================================================
    // datagen: configured and placed features
    // ================================================================================================
    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        build();
        for (Feat f : FEATS) {
            if (f.maker != null) f.maker.register(context, ckey(f));
        }
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        build();
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        for (Feat f : FEATS) {
            // the cave biomes are what the config switch turns off, so their features are always on with them;
            // the plain formations that go into every cave follow the landform switch instead
            NTPlacedFeatures.gate(f.biome.equals(GENERAL) ? "landforms" : null);
            Holder<ConfiguredFeature<?, ?>> holder = c.getOrThrow(f.existing != null ? f.existing : ckey(f));
            NTPlacedFeatures.register(context, pkey(f), holder, f.modifiers);
        }
        NTPlacedFeatures.gate(null);
    }

    /** The plain stone formations that every overworld cave gets, so no part of the underground is left bare. */
    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        List<Holder<PlacedFeature>> holders = new ArrayList<>();
        for (ResourceKey<PlacedFeature> key : featuresOf(GENERAL)) {
            holders.add(features.getOrThrow(key));
        }
        context.register(NTBiomeModifiers.registerKey("cave_formations_everywhere"), new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD), HolderSet.direct(holders), Decoration.UNDERGROUND_DECORATION));
    }

    // ================================================================================================
    // the biomes themselves
    // ================================================================================================
    /** One cave biome's look: water, water fog, fog, sky, grass, foliage, and its warmth and rain. */
    private record Look(int water, int waterFog, int fog, int sky, int grass, int foliage, float temperature) {}

    public static void registerBiomes(BootstrapContext<Biome> context, HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        make(context, features, carvers, NTBiomes.CRYSTAL_HOLLOWS, CRYSTAL, new Look(0x6B5BD6, 0x2A1E5A, 0x2E2150, 0x8A78D8, 0x7D6FB8, 0x6E5BA0, 0.2F), s -> {});
        make(context, features, carvers, NTBiomes.EMBER_CAVERNS, EMBER, new Look(0xD35A1B, 0x4A1A0A, 0x3A1208, 0xA14A24, 0x8A5A2A, 0x7A4A1A, 1.5F),
                s -> spawn(s, MobCategory.MONSTER, EntityType.MAGMA_CUBE, 8, 1, 2));
        make(context, features, carvers, NTBiomes.DUSTVAULT, DUSTVAULT, new Look(0x43D5EE, 0x3E2723, 0xC9A96E, 0xC9B795, 0xB59A3A, 0xA89A3A, 1.6F),
                s -> spawn(s, MobCategory.MONSTER, EntityType.HUSK, 30, 1, 3));
        make(context, features, carvers, NTBiomes.OSSUARY, OSSUARY, new Look(0x5A6B64, 0x222A28, 0x6F6A5E, 0x9A9A90, 0x8A8A5A, 0x7A7A4A, 0.7F),
                s -> spawn(s, MobCategory.MONSTER, EntityType.SKELETON, 40, 2, 4));
        make(context, features, carvers, NTBiomes.FLOODED_GROTTO, FLOODED, new Look(0x2EA6C8, 0x0B3A4A, 0x1B4A5A, 0x5FA8C8, 0x5B8F5B, 0x4B7F4B, 0.6F), s -> {
            spawn(s, MobCategory.UNDERGROUND_WATER_CREATURE, EntityType.GLOW_SQUID, 14, 3, 5);
            spawn(s, MobCategory.AXOLOTLS, EntityType.AXOLOTL, 8, 1, 3);
        });
        make(context, features, carvers, NTBiomes.GLACIAL_CAVERN, GLACIAL, new Look(0x3D9CFF, 0x0B2A5A, 0xA8D4F0, 0xB8E0FF, 0x80B497, 0x60A17B, -0.4F),
                s -> spawn(s, MobCategory.MONSTER, EntityType.STRAY, 40, 2, 4));
        make(context, features, carvers, NTBiomes.SLATE_GALLERIES, SLATE, new Look(0x3F5F78, 0x15222B, 0x2B3138, 0x6E7C88, 0x6F7F6F, 0x5F6F5F, 0.3F), s -> {});
        make(context, features, carvers, NTBiomes.ROOTMIRE, ROOTMIRE, new Look(0x4A6B3A, 0x1B2A14, 0x2F3A1F, 0x7A8F5A, 0x5A7F3A, 0x4A6F2A, 0.7F),
                s -> spawn(s, MobCategory.CREATURE, EntityType.FROG, 6, 2, 3));
        make(context, features, carvers, NTBiomes.HONEYCOMB_HOLLOW, HONEYCOMB, new Look(0xE0A93A, 0x5A3A0A, 0x6A4A1A, 0xD8B060, 0x9AB04A, 0x8AA03A, 0.8F),
                s -> spawn(s, MobCategory.CREATURE, EntityType.BEE, 10, 2, 4));
        make(context, features, carvers, NTBiomes.SALT_CAVERN, SALT, new Look(0x9FD8E0, 0x2A4A52, 0xD8D8D0, 0xE0E8E8, 0xB0B890, 0xA0A880, 0.9F), s -> {});
    }

    private static void make(BootstrapContext<Biome> context, HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers,
                             ResourceKey<Biome> key, String id, Look look, Consumer<MobSpawnSettings.Builder> extraSpawns) {
        BiomeGenerationSettings.Builder gen = new BiomeGenerationSettings.Builder(features, carvers);
        // the same defaults as the other biomes, in the same order, so the feature order stays consistent
        BiomeDefaultFeatures.addDefaultCarversAndLakes(gen);
        BiomeDefaultFeatures.addDefaultCrystalFormations(gen);
        BiomeDefaultFeatures.addDefaultMonsterRoom(gen);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(gen);
        BiomeDefaultFeatures.addDefaultOres(gen);
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        BiomeDefaultFeatures.addDefaultSprings(gen);
        for (ResourceKey<PlacedFeature> placed : featuresOf(key)) {
            gen.addFeature(Decoration.VEGETAL_DECORATION, placed);
        }

        MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.commonSpawns(spawns);
        extraSpawns.accept(spawns);

        BiomeSpecialEffects.Builder effects = new BiomeSpecialEffects.Builder()
                .waterColor(look.water).waterFogColor(look.waterFog).fogColor(look.fog).skyColor(look.sky)
                .grassColorOverride(look.grass).foliageColorOverride(look.foliage)
                .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
                .backgroundMusic(new Music(SoundEvents.MUSIC_BIOME_DRIPSTONE_CAVES, 6000, 12000, true));

        context.register(key, new Biome.BiomeBuilder()
                .hasPrecipitation(false).temperature(look.temperature).downfall(0.4F)
                .specialEffects(effects.build()).mobSpawnSettings(spawns.build()).generationSettings(gen.build()).build());
    }

    private static void spawn(MobSpawnSettings.Builder spawns, MobCategory category, EntityType<?> type, int weight, int min, int max) {
        spawns.addSpawn(category, new MobSpawnSettings.SpawnerData(type, weight, min, max));
    }

    // ================================================================================================
    // where they are: climate boxes (temperature, humidity, continentalness, erosion, depth, weirdness)
    // ================================================================================================
    private static final float SHALLOW_LO = 0.2F, SPLIT = 0.55F, DEEP_HI = 0.9F;

    private static void box(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper, ResourceKey<Biome> biome,
                            float t0, float t1, float h0, float h1, float c0, float c1, float d0, float d1) {
        Climate.Parameter any = Climate.Parameter.span(-1.0F, 1.0F);
        mapper.accept(Pair.of(Climate.parameters(Climate.Parameter.span(t0, t1), Climate.Parameter.span(h0, h1), Climate.Parameter.span(c0, c1),
                any, Climate.Parameter.span(d0, d1), any, 0.0F), biome));
    }

    /**
     * Adds every cave biome's climate points. Two layers: the shallow caves (depth {@value #SHALLOW_LO} to {@value #SPLIT}) are
     * told apart by temperature and humidity, the deep ones ({@value #SPLIT} to {@value #DEEP_HI}) by temperature and
     * how far inland they are. Humidity stops short of 0.7 (lush caves) and continentalness of 0.8 (dripstone caves) and starts
     * just above -0.99, where the Fungal Reach under the mushroom islands ends.
     */
    public static void addPoints(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        float c0 = -0.98F, h1 = 0.69F, c1 = 0.8F, lo = SHALLOW_LO, sp = SPLIT, hi = DEEP_HI;
        // shallow
        box(mapper, NTBiomes.GLACIAL_CAVERN, -1.0F, -0.45F, -1.0F, h1, c0, c1, lo, sp);
        box(mapper, NTBiomes.ROOTMIRE, -0.45F, 0.2F, 0.3F, h1, c0, c1, lo, sp);
        box(mapper, NTBiomes.HONEYCOMB_HOLLOW, 0.2F, 0.55F, 0.3F, h1, c0, c1, lo, sp);
        box(mapper, NTBiomes.FLOODED_GROTTO, -0.45F, 0.55F, -0.1F, 0.3F, c0, c1, lo, sp);
        box(mapper, NTBiomes.OSSUARY, -0.45F, 0.55F, -1.0F, -0.1F, c0, c1, lo, sp);
        box(mapper, NTBiomes.DUSTVAULT, 0.55F, 1.0F, -1.0F, 0.3F, c0, c1, lo, sp);
        // deep
        box(mapper, NTBiomes.CRYSTAL_HOLLOWS, -1.0F, -0.45F, -1.0F, h1, c0, c1, sp, hi);
        box(mapper, NTBiomes.CRYSTAL_HOLLOWS, -0.45F, 0.2F, -1.0F, h1, 0.3F, c1, sp, hi);
        box(mapper, NTBiomes.SLATE_GALLERIES, -0.45F, 0.2F, -1.0F, h1, c0, 0.3F, sp, hi);
        box(mapper, NTBiomes.EMBER_CAVERNS, 0.2F, 1.0F, -1.0F, h1, c0, 0.3F, sp, hi);
        box(mapper, NTBiomes.SALT_CAVERN, 0.2F, 1.0F, -1.0F, h1, 0.3F, c1, sp, hi);
    }
}
