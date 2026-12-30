package net.candyperfumeboy.novamterram.worldgen.biome.features.birch;

import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifierTypes;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.SurfaceWaterDepthFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;

import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onDryGround;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onSurface;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.addFeatures;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.biomeSet;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.featureSet;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;

/**
 * Birch Forest and Old Growth Birch Forest. The vanilla birches are removed and replaced by our tall birches
 * (lighter stands and open glades in the Birch Forest, thicker and taller ones in the Old Growth), with silver
 * undergrowth, birch shrubs and golden aspens added on top. The Old Growth also gets ferns, mushrooms, highland
 * bamboo and mossy boulders in its shade. Both read the same slow noise as the Forest (see ForestFeatures), so tree
 * density, ferns and clearings line up. Hollow logs, stumps, ponds, rings, streams, arches and apiaries are shared
 * with the Forest: see WoodlandFeatures.
 */
public final class BirchForestFeatures {
    private BirchForestFeatures() {}

    public static final ResourceKey<PlacedFeature> TREES = NTPlacedFeatures.registerKey("birch_forest_trees_placed");
    public static final ResourceKey<PlacedFeature> OLD_TREES = NTPlacedFeatures.registerKey("old_birch_trees_placed");
    public static final ResourceKey<PlacedFeature> SHRUBS = NTPlacedFeatures.registerKey("birch_shrubs_placed");
    public static final ResourceKey<PlacedFeature> FLOWERS = NTPlacedFeatures.registerKey("silver_forest_flowers_placed");
    public static final ResourceKey<PlacedFeature> BAMBOO = NTPlacedFeatures.registerKey("tall_highland_bamboo_placed");

    private static final ResourceKey<BiomeModifier> CLEANUP = NTBiomeModifiers.registerKey("birch_forest_cleanup");
    private static final ResourceKey<BiomeModifier> ADD_TREES = NTBiomeModifiers.registerKey("apply_birch_vision");
    private static final ResourceKey<BiomeModifier> ADD_OLD_TREES = NTBiomeModifiers.registerKey("apply_old_birch_vision");
    private static final ResourceKey<BiomeModifier> ADD_ASPENS = NTBiomeModifiers.registerKey("add_golden_aspen_birch");
    private static final ResourceKey<BiomeModifier> ADD_VARIETY = NTBiomeModifiers.registerKey("add_birch_variety");
    private static final ResourceKey<BiomeModifier> ADD_SHRUBS = NTBiomeModifiers.registerKey("add_birch_shrubs");
    private static final ResourceKey<BiomeModifier> ADD_UNDERGROWTH = NTBiomeModifiers.registerKey("add_silver_undergrowth");
    private static final ResourceKey<BiomeModifier> ADD_OLD_UNDERGROWTH = NTBiomeModifiers.registerKey("add_old_birch_undergrowth");
    private static final ResourceKey<BiomeModifier> ADD_BAMBOO = NTBiomeModifiers.registerKey("add_birch_bamboo");
    private static final ResourceKey<BiomeModifier> ADD_GEOLOGY = NTBiomeModifiers.registerKey("add_birch_geology");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        gate("trees", context, TREES, configured.getOrThrow(NTConfiguredFeatures.BIRCH_FOREST_SELECTOR),
                ForestFeatures.trees(NoiseBasedCountPlacement.of(13, 160.0D, 0.5D)));
        gate("trees", context, OLD_TREES, configured.getOrThrow(NTConfiguredFeatures.OLD_BIRCH_SELECTOR),
                ForestFeatures.trees(NoiseBasedCountPlacement.of(9, 160.0D, 0.55D)));

        // Low birch shrubs in the understory
        gate("trees", context, SHRUBS, configured.getOrThrow(NTConfiguredFeatures.BIRCH_SHRUB_KEY),
                onDryGround(PlacementUtils.countExtra(1, 0.05f, 1)));

        // Lily of the valley and white tulips
        gate("plants", context, FLOWERS, configured.getOrThrow(NTConfiguredFeatures.SILVER_FOREST_FLOWERS_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(4)));

        // Old Growth only: groves of tall highland bamboo, a few stalks to a grove
        gate("plants", context, BAMBOO, configured.getOrThrow(NTConfiguredFeatures.TALL_HIGHLAND_BAMBOO),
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
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        HolderSet<Biome> birch = biomeSet(biomes, Biomes.BIRCH_FOREST);
        HolderSet<Biome> old = biomeSet(biomes, Biomes.OLD_GROWTH_BIRCH_FOREST);
        HolderSet<Biome> both = biomeSet(biomes, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST);
        GenerationStep.Decoration plants = GenerationStep.Decoration.VEGETAL_DECORATION;

        // The vanilla birches go (the tall variants belong to the Old Growth)
        context.register(CLEANUP, new NTBiomeModifierTypes.GatedRemove(both,
                HolderSet.direct(
                        features.getOrThrow(VegetationPlacements.TREES_BIRCH),
                        features.getOrThrow(VegetationPlacements.BIRCH_TALL)),
                plants, "birch_forest"));

        addFeatures(context, ADD_TREES, birch, plants, featureSet(features, TREES));
        addFeatures(context, ADD_OLD_TREES, old, plants, featureSet(features, OLD_TREES));
        // Golden aspens grow in loose stands among the birches
        addFeatures(context, ADD_ASPENS, both, plants, featureSet(features, NTPlacedFeatures.GOLDEN_ASPEN_BIRCH_PLACED));

        // Both: grassy glades where the trees thin out, the odd fallen log, shrubs, flowers and silver sage
        addFeatures(context, ADD_VARIETY, both, plants, featureSet(features, ForestFeatures.CLEARING_GRASS, ForestFeatures.FALLEN_LOG));
        addFeatures(context, ADD_SHRUBS, both, plants, featureSet(features, SHRUBS));
        addFeatures(context, ADD_UNDERGROWTH, both, plants,
                featureSet(features, FLOWERS, NTPlacedFeatures.BLUE_GROVE_GRASS_PLACED, NTPlacedFeatures.SILVER_SAGE_PLACED));

        // Old Growth only: ferns and mushrooms in the deep shade, bamboo, mossy boulders
        addFeatures(context, ADD_OLD_UNDERGROWTH, old, plants, featureSet(features, ForestFeatures.FERNS, ForestFeatures.MUSHROOMS));
        addFeatures(context, ADD_BAMBOO, old, plants, featureSet(features, BAMBOO));
        addFeatures(context, ADD_GEOLOGY, old, GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                featureSet(features, NTPlacedFeatures.MOSSY_BOULDER_PLACED));
    }
}
