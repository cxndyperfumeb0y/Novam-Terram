package net.candyperfumeboy.novamterram.worldgen.biome.features.cave;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveChamberConfiguration;
import net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFormationConfiguration;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.util.valueproviders.WeightedListInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SpringConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RandomizedIntStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.SurfaceRelativeThresholdFilter;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The builders every cave biome's feature list is written with: placement shapes (floor, ceiling, spread, ore, grand caverns), block mixes and
 * the makers for formations, chambers, pools, veins, patches and springs. Each cave biome class pulls in only the ones it uses.
 */
public final class CaveFeatureKit {
    private CaveFeatureKit() {}

    /** Registers one configured feature under the given key. */
    public interface Maker {
        void register(BootstrapContext<ConfiguredFeature<?, ?>> context, ResourceKey<ConfiguredFeature<?, ?>> key);
    }


    // ---- placement helpers: the biome test comes before the expensive scan, so attempts in other biomes stop at once ----
    public static List<PlacementModifier> spread(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, BiomeFilter.biome());
    }

    /** The free block just above a cave floor. */
    public static List<PlacementModifier> floorAir(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, BiomeFilter.biome(),
                EnvironmentScanPlacement.scanningFor(Direction.DOWN, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12),
                RandomOffsetPlacement.vertical(ConstantInt.of(1)));
    }

    /** The floor block itself. */
    public static List<PlacementModifier> floorBlock(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, BiomeFilter.biome(),
                EnvironmentScanPlacement.scanningFor(Direction.DOWN, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12));
    }

    /**
     * Keeps a placement well below the ground (update 154). The "general" formations are added to every overworld biome and the
     * height range reaches the top of the world, so without this they stood on the surface of deserts and badlands as grey totems.
     */
    public static List<PlacementModifier> underground(List<PlacementModifier> placement) {
        List<PlacementModifier> out = new ArrayList<>(placement);
        out.add(3, SurfaceRelativeThresholdFilter.of(Heightmap.Types.OCEAN_FLOOR_WG, Integer.MIN_VALUE, -16));
        return out;
    }

    /** The free block just below a cave ceiling. */
    public static List<PlacementModifier> ceilingAir(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, BiomeFilter.biome(),
                EnvironmentScanPlacement.scanningFor(Direction.UP, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12),
                RandomOffsetPlacement.vertical(ConstantInt.of(-1)));
    }

    /** One grand cavern roughly every {@code onceEvery} chunks, between two heights (the biome test comes last, at the cavern's own height). */
    public static List<PlacementModifier> grand(int onceEvery, int minY, int maxY) {
        return List.of(RarityFilter.onAverageOnceEvery(onceEvery), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(minY), VerticalAnchor.absolute(maxY)), BiomeFilter.biome());
    }

    public static List<PlacementModifier> ore(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-56), VerticalAnchor.absolute(48)), BiomeFilter.biome());
    }

    public static List<PlacementModifier> rare(int onceEvery) {
        return List.of(RarityFilter.onAverageOnceEvery(onceEvery), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-48), VerticalAnchor.absolute(30)), BiomeFilter.biome());
    }

    // ---- configured helpers ----
    public static BlockStateProvider mix(Object... pairs) {
        SimpleWeightedRandomList.Builder<BlockState> b = SimpleWeightedRandomList.builder();
        for (int i = 0; i < pairs.length; i += 2) {
            BlockState state = pairs[i] instanceof BlockState s ? s : ((Block) pairs[i]).defaultBlockState();
            b.add(state, (Integer) pairs[i + 1]);
        }
        return new WeightedStateProvider(b);
    }

    public static BlockState cluster(Block block, Direction facing) {
        return block.defaultBlockState().setValue(BlockStateProperties.FACING, facing);
    }

    public static final BlockStateProvider NOTHING = null;

    /** A patch of ground with something growing on it: {@code plants} null for bare ground. */
    public static Maker patch(CaveSurface surface, BlockStateProvider ground, BlockStateProvider plants, int radiusMin, int radiusMax, float plantChance) {
        return (context, key) -> NTConfiguredFeatures.register(context, key, Feature.VEGETATION_PATCH, new VegetationPatchConfiguration(
                BlockTags.MOSS_REPLACEABLE, ground,
                plants == null ? PlacementUtils.inlinePlaced(Feature.NO_OP, NoneFeatureConfiguration.INSTANCE)
                        : PlacementUtils.inlinePlaced(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(plants)),
                surface, ConstantInt.of(1), 0.0F, 5, plantChance, UniformInt.of(radiusMin, radiusMax), 0.3F));
    }

    /** A column of one block, rising from the floor or hanging from the ceiling. */
    public static Maker column(Block block, Direction direction, int min, int max) {
        return (context, key) -> NTConfiguredFeatures.register(context, key, Feature.BLOCK_COLUMN, new BlockColumnConfiguration(
                List.of(BlockColumnConfiguration.layer(UniformInt.of(min, max), BlockStateProvider.simple(block))),
                direction, BlockPredicate.ONLY_IN_AIR_PREDICATE, true));
    }

    /** Cave vines hanging from the roof, some with glow berries: the same shape as vanilla's lush-cave vines. */
    public static Maker glowVines() {
        return (context, key) -> {
            SimpleWeightedRandomList.Builder<IntProvider> lengths = SimpleWeightedRandomList.builder();
            lengths.add(UniformInt.of(0, 19), 2).add(UniformInt.of(0, 2), 3).add(UniformInt.of(0, 6), 10);
            BlockState plant = Blocks.CAVE_VINES_PLANT.defaultBlockState();
            BlockState head = Blocks.CAVE_VINES.defaultBlockState();
            NTConfiguredFeatures.register(context, key, Feature.BLOCK_COLUMN, new BlockColumnConfiguration(List.of(
                    BlockColumnConfiguration.layer(new WeightedListInt(lengths.build()), new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                            .add(plant, 4).add(plant.setValue(BlockStateProperties.BERRIES, true), 1))),
                    BlockColumnConfiguration.layer(ConstantInt.of(1), new RandomizedIntStateProvider(new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                            .add(head, 4).add(head.setValue(BlockStateProperties.BERRIES, true), 1)), BlockStateProperties.AGE_25, UniformInt.of(23, 25)))),
                    Direction.DOWN, BlockPredicate.ONLY_IN_AIR_PREDICATE, true));
        };
    }

    /** A round pool of a fluid let into the cave floor. */
    public static Maker pool(BlockState fluid, int radiusMin, int radiusMax) {
        return (context, key) -> NTConfiguredFeatures.register(context, key, Feature.DISK, new DiskConfiguration(
                new RuleBasedBlockStateProvider(BlockStateProvider.simple(fluid), List.of()),
                BlockPredicate.anyOf(BlockPredicate.matchesTag(BlockTags.BASE_STONE_OVERWORLD),
                        BlockPredicate.matchesBlocks(List.of(Blocks.BASALT, Blocks.SMOOTH_BASALT, Blocks.BLACKSTONE, Blocks.CALCITE, Blocks.CLAY,
                                Blocks.GRAVEL, Blocks.SAND, Blocks.SANDSTONE, Blocks.SNOW_BLOCK, Blocks.PACKED_ICE, Blocks.MUD, Blocks.MAGMA_BLOCK))),
                UniformInt.of(radiusMin, radiusMax), 1));
    }

    public static Maker vein(BlockState stone, BlockState deepslate, int size) {
        return (context, key) -> NTConfiguredFeatures.register(context, key, Feature.ORE, new OreConfiguration(List.of(
                OreConfiguration.target(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), stone),
                OreConfiguration.target(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), deepslate)), size));
    }

    /** A flooded clay basin with seagrass in it, like vanilla's lush-cave pools. */
    public static Maker basin(BlockStateProvider ground, int radiusMin, int radiusMax) {
        return (context, key) -> NTConfiguredFeatures.register(context, key, Feature.WATERLOGGED_VEGETATION_PATCH, new VegetationPatchConfiguration(
                BlockTags.MOSS_REPLACEABLE, ground,
                PlacementUtils.inlinePlaced(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.SEAGRASS))),
                CaveSurface.FLOOR, ConstantInt.of(3), 0.8F, 5, 0.1F, UniformInt.of(radiusMin, radiusMax), 0.7F));
    }

    /** A spring in a cavern wall: it flows out into the cavern as a waterfall or lavafall. */
    public static Maker spring(BlockState fluid) {
        Block[] rocks = {Blocks.STONE, Blocks.DEEPSLATE, Blocks.TUFF, Blocks.CALCITE, Blocks.DRIPSTONE_BLOCK, Blocks.PACKED_ICE, Blocks.BLUE_ICE, Blocks.SNOW_BLOCK,
                Blocks.BASALT, Blocks.BLACKSTONE, Blocks.SANDSTONE, Blocks.RED_SANDSTONE, Blocks.MUD, Blocks.ROOTED_DIRT,
                Blocks.MOSS_BLOCK, Blocks.CLAY, Blocks.AMETHYST_BLOCK, Blocks.BONE_BLOCK, NTBlocks.EMBERSTONE.get(), NTBlocks.SLATE.rock.get(), NTBlocks.GNEISS.rock.get()};
        return (context, key) -> NTConfiguredFeatures.register(context, key, Feature.SPRING, new SpringConfiguration(
                fluid.getFluidState(), true, 4, 1, HolderSet.direct(BuiltInRegistries.BLOCK::wrapAsHolder, rocks)));
    }

    public static List<PlacementModifier> springs(int count, int minY, int maxY) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(minY), VerticalAnchor.absolute(maxY)), BiomeFilter.biome());
    }

    public static Maker scatter(int tries, int xz, BlockStateProvider blocks) {
        return (context, key) -> NTConfiguredFeatures.register(context, key, Feature.RANDOM_PATCH, new RandomPatchConfiguration(tries, xz, 2,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(blocks))));
    }

    /** The formation feature: shape, blocks, up from the floor or down from the ceiling, length and base radius. */
    public static Maker form(CaveFormationConfiguration.Shape shape, BlockStateProvider blocks, boolean hanging, int minLen, int maxLen, int minRad, int maxRad) {
        return (context, key) -> NTConfiguredFeatures.register(context, key, NTFeatures.CAVE_FORMATION.get(),
                new CaveFormationConfiguration(shape, blocks, hanging, minLen, maxLen, minRad, maxRad));
    }

    /** The grand cavern feature: chambers, floor, roof and wall blocks, and a lake (fluid null for a dry cavern). */
    public static Maker chamber(int lobes, int rMin, int rMax, int hMin, int hMax, BlockStateProvider floor, BlockStateProvider ceiling,
                                 BlockStateProvider wall, float wallChance, BlockState fluid, int fluidDepth, BlockState surface) {
        return (context, key) -> NTConfiguredFeatures.register(context, key, NTFeatures.CAVE_CHAMBER.get(), new CaveChamberConfiguration(
                lobes, rMin, rMax, hMin, hMax, Optional.ofNullable(floor), Optional.ofNullable(ceiling), Optional.ofNullable(wall), wallChance,
                Optional.ofNullable(fluid), fluidDepth, Optional.ofNullable(surface)));
    }

    public static final CaveFormationConfiguration.Shape SPIKE = CaveFormationConfiguration.Shape.SPIKE, LEAN = CaveFormationConfiguration.Shape.LEAN,
            COLUMN = CaveFormationConfiguration.Shape.COLUMN, ARCH = CaveFormationConfiguration.Shape.ARCH, BRIDGE = CaveFormationConfiguration.Shape.BRIDGE, CLUSTER = CaveFormationConfiguration.Shape.CLUSTER,
            CURTAIN = CaveFormationConfiguration.Shape.CURTAIN, HOODOO = CaveFormationConfiguration.Shape.HOODOO;

}
