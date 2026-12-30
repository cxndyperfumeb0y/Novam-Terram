package net.candyperfumeboy.novamterram.worldgen.biome.features.forest;

import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifierTypes;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedTrees;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.SurfaceWaterDepthFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;

import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onDryGround;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onGround;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onSurface;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.addFeatures;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.biomeSet;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.featureSet;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.underCanopy;

/**
 * Vanilla Forest and Flower Forest: the vanilla trees are removed and replaced by our own stands, and everything
 * else (clearings, ferns, shrubs, meadows, logs, boulders, the Flower Forest's enchanted extras) is added on top.
 * The slow noise (scale 160) that sets the tree count is the same one the clearing grass, ferns, mushrooms and
 * meadow flowers read, so they line up with the stands and the gaps between them.
 *
 * Hollow logs, stumps, ponds, rings, streams, arches and apiaries are shared with the birch forests: see WoodlandFeatures.
 * The birch forests have their own class: BirchForestFeatures.
 */
public final class ForestFeatures {
    private ForestFeatures() {}

    // ---- placed features (shared ones are public: the birch forests use them too) ----
    public static final ResourceKey<PlacedFeature> TREES = NTPlacedFeatures.registerKey("revamped_forest_trees_placed");
    public static final ResourceKey<PlacedFeature> FLOWER_TREES = NTPlacedFeatures.registerKey("flower_forest_trees_placed");
    public static final ResourceKey<PlacedFeature> SHRUBS = NTPlacedFeatures.registerKey("forest_shrubs_placed");
    public static final ResourceKey<PlacedFeature> CLEARING_GRASS = NTPlacedFeatures.registerKey("forest_clearing_grass_placed");
    public static final ResourceKey<PlacedFeature> FERNS = NTPlacedFeatures.registerKey("forest_ferns_placed");
    public static final ResourceKey<PlacedFeature> BERRIES = NTPlacedFeatures.registerKey("forest_berries_placed");
    public static final ResourceKey<PlacedFeature> MUSHROOMS = NTPlacedFeatures.registerKey("forest_mushrooms_placed");
    public static final ResourceKey<PlacedFeature> MEADOW = NTPlacedFeatures.registerKey("flower_meadow_placed");
    public static final ResourceKey<PlacedFeature> MEADOW_TALL = NTPlacedFeatures.registerKey("flower_meadow_tall_placed");
    public static final ResourceKey<PlacedFeature> FALLEN_LOG = NTPlacedFeatures.registerKey("forest_fallen_log_placed");
    public static final ResourceKey<PlacedFeature> BOULDER = NTPlacedFeatures.registerKey("forest_boulder_placed");

    // ---- biome modifiers (the names are kept: modifiers run in name order, and the cleanup must come first) ----
    private static final ResourceKey<BiomeModifier> CLEANUP = NTBiomeModifiers.registerKey("00_forest_vision_cleanup");
    private static final ResourceKey<BiomeModifier> ADD_TREES = NTBiomeModifiers.registerKey("01_apply_forest_vision");
    private static final ResourceKey<BiomeModifier> ADD_FLOWER_TREES = NTBiomeModifiers.registerKey("apply_flower_forest_vision");
    private static final ResourceKey<BiomeModifier> ADD_CLEARINGS = NTBiomeModifiers.registerKey("add_forest_clearings");
    private static final ResourceKey<BiomeModifier> ADD_UNDERGROWTH = NTBiomeModifiers.registerKey("add_forest_undergrowth");
    private static final ResourceKey<BiomeModifier> ADD_MEADOWS = NTBiomeModifiers.registerKey("add_flower_meadows");
    private static final ResourceKey<BiomeModifier> ADD_SHRUBS = NTBiomeModifiers.registerKey("add_forest_shrubs");
    private static final ResourceKey<BiomeModifier> ADD_GRASS = NTBiomeModifiers.registerKey("add_silver_grass");
    private static final ResourceKey<BiomeModifier> ADD_LOGS = NTBiomeModifiers.registerKey("add_forest_logs");
    private static final ResourceKey<BiomeModifier> ADD_BOULDERS = NTBiomeModifiers.registerKey("add_forest_boulders");
    private static final ResourceKey<BiomeModifier> ADD_ANCIENT_OAKS = NTBiomeModifiers.registerKey("add_ancient_oak_flower_forest");
    private static final ResourceKey<BiomeModifier> ADD_ENCHANTED_FLORA = NTBiomeModifiers.registerKey("add_enchanted_flora_features");
    private static final ResourceKey<BiomeModifier> ADD_MAGICAL_GEOLOGY = NTBiomeModifiers.registerKey("add_magical_geology");

    /** Shared tree rules for Forest, Flower Forest and the birch forests: dry dirt only, kept apart by spaced(). */
    public static List<PlacementModifier> trees(PlacementModifier howMany) {
        return List.of(
                howMany,
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                SurfaceWaterDepthFilter.forMaxDepth(0),
                BlockPredicateFilter.forPredicate(BlockPredicate.matchesTag(Direction.DOWN.getNormal(), BlockTags.DIRT)),
                NTPlacedTrees.spaced(),
                BiomeFilter.biome());
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        // Forest: thick stands and open clearings, about 9 trees a chunk on average
        gate("trees", context, TREES, configured.getOrThrow(NTConfiguredFeatures.FOREST_TREE_SELECTOR),
                trees(NoiseBasedCountPlacement.of(11, 160.0D, 0.65D)));
        // Flower Forest: fewer trees, so the same noise leaves wide open meadows (none at all in the deepest clearings)
        gate("trees", context, FLOWER_TREES, configured.getOrThrow(NTConfiguredFeatures.FLOWER_FOREST_TREE_SELECTOR),
                trees(NoiseBasedCountPlacement.of(8, 160.0D, 0.25D)));

        // Low leafy oak shrubs for the understory
        gate("plants", context, SHRUBS, configured.getOrThrow(NTConfiguredFeatures.BLUEBELL_SHRUB),
                onDryGround(PlacementUtils.countExtra(3, 0.1f, 1)));

        // Positive counts mean "where the trees are dense", negative counts mean "where the trees thin out".
        gate("plants", context, CLEARING_GRASS, configured.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                onSurface(NoiseBasedCountPlacement.of(-2, 160.0D, 0.15D)));
        gate("plants", context, FERNS, configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                underCanopy(NoiseBasedCountPlacement.of(5, 160.0D, -0.15D)));
        gate("plants", context, BERRIES, configured.getOrThrow(VegetationFeatures.PATCH_BERRY_BUSH),
                underCanopy(RarityFilter.onAverageOnceEvery(12)));
        gate("plants", context, MUSHROOMS, configured.getOrThrow(VegetationFeatures.PATCH_BROWN_MUSHROOM),
                underCanopy(NoiseBasedCountPlacement.of(4, 160.0D, -0.25D)));

        // Flower Forest meadows: wherever the trees thin out, wildflowers fill the gap
        gate("plants", context, MEADOW, configured.getOrThrow(VegetationFeatures.FLOWER_FLOWER_FOREST),
                onSurface(NoiseBasedCountPlacement.of(-10, 160.0D, 0.05D)));
        gate("plants", context, MEADOW_TALL, configured.getOrThrow(VegetationFeatures.FOREST_FLOWERS),
                onSurface(NoiseBasedCountPlacement.of(-4, 160.0D, 0.0D)));

        // An occasional fallen birch log and a rare mossy boulder
        gate("terrain", context, FALLEN_LOG, configured.getOrThrow(NTConfiguredFeatures.BLUEBELL_FALLEN_LOG),
                List.of(RarityFilter.onAverageOnceEvery(12), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        BiomeFilter.biome()));
        gate("terrain", context, BOULDER, configured.getOrThrow(NTConfiguredFeatures.MOSSY_COBBLESTONE_BOULDER),
                onGround(RarityFilter.onAverageOnceEvery(24)));
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        HolderSet<Biome> forest = biomeSet(biomes, Biomes.FOREST);
        HolderSet<Biome> flower = biomeSet(biomes, Biomes.FLOWER_FOREST);
        HolderSet<Biome> both = biomeSet(biomes, Biomes.FOREST, Biomes.FLOWER_FOREST);
        GenerationStep.Decoration plants = GenerationStep.Decoration.VEGETAL_DECORATION;

        // The vanilla trees go (Forest keeps its own mix of birch and oak, Flower Forest its own, both are replaced)
        context.register(CLEANUP, new NTBiomeModifierTypes.GatedRemove(both,
                HolderSet.direct(
                        features.getOrThrow(VegetationPlacements.TREES_BIRCH_AND_OAK),
                        features.getOrThrow(VegetationPlacements.TREES_FLOWER_FOREST)),
                plants, "forest"));

        addFeatures(context, ADD_TREES, forest, plants, featureSet(features, TREES));
        addFeatures(context, ADD_FLOWER_TREES, flower, plants, featureSet(features, FLOWER_TREES));

        // Grassy spots where the trees thin out, shrubs and grass: both biomes
        addFeatures(context, ADD_CLEARINGS, both, plants, featureSet(features, CLEARING_GRASS));
        addFeatures(context, ADD_SHRUBS, both, plants, featureSet(features, SHRUBS));
        addFeatures(context, ADD_GRASS, both, plants, featureSet(features, NTPlacedFeatures.BLUE_GROVE_GRASS_PLACED));

        // Forest only: ferns, berry bushes and mushrooms under the canopy, fallen logs and boulders
        addFeatures(context, ADD_UNDERGROWTH, forest, plants, featureSet(features, FERNS, BERRIES, MUSHROOMS));
        addFeatures(context, ADD_LOGS, forest, plants, featureSet(features, FALLEN_LOG));
        addFeatures(context, ADD_BOULDERS, forest, GenerationStep.Decoration.LOCAL_MODIFICATIONS, featureSet(features, BOULDER));

        // Flower Forest only: wildflower meadows in the open, doubled ancient oaks, fairy rings, magical rocks
        addFeatures(context, ADD_MEADOWS, flower, plants, featureSet(features, MEADOW, MEADOW_TALL));
        addFeatures(context, ADD_ANCIENT_OAKS, flower, plants, featureSet(features, NTPlacedFeatures.RARE_ANCIENT_OAK_PLACED));
        addFeatures(context, ADD_ENCHANTED_FLORA, flower, plants, featureSet(features, NTPlacedFeatures.FLORAL_FAIRY_RING_PLACED));
        addFeatures(context, ADD_MAGICAL_GEOLOGY, flower, GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                featureSet(features, NTPlacedFeatures.DIORITE_MAGICAL_ROCK_PLACED, NTPlacedFeatures.MOSSY_BOULDER_PLACED));
    }
}
