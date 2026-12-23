package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.biome.features.BluebellWoods;
import net.candyperfumeboy.novamterram.worldgen.biome.features.NTTransitional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.*;

import java.util.ArrayList;
import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.*;

/** Where trees and shrubs grow. The keys are listed in NTPlacedFeatures. */
public final class NTPlacedTrees {

    /** The same rules plus the Bluebell Woods glade/density map. */
    private static List<PlacementModifier> withDensity(List<PlacementModifier> rules) {
        List<PlacementModifier> all = new ArrayList<>(rules);
        all.add(BluebellWoods.DensityFilter.INSTANCE);
        return all;
    }

    /** Dry ground, with trees kept apart: same as onDryGround plus the spacing rule. */
    public static List<PlacementModifier> spacedDryGround(PlacementModifier howOften) {
        List<PlacementModifier> all = new ArrayList<>(onDryGround(howOften));
        all.add(all.size() - 1, spaced());   // before the biome filter
        return all;
    }

    /**
     * Keeps new trees from sprouting right beside existing ones: skips a spot if a trunk is within
     * two blocks, or if another tree's leaves hang close above it.
     */
    public static PlacementModifier spaced() {
        return BlockPredicateFilter.forPredicate(BlockPredicate.not(BlockPredicate.anyOf(
                nearby(BlockTags.LOGS, 2, 0), nearby(BlockTags.LOGS, -2, 0), nearby(BlockTags.LOGS, 0, 2), nearby(BlockTags.LOGS, 0, -2),
                nearby(BlockTags.LOGS, 1, 1), nearby(BlockTags.LOGS, -1, -1), nearby(BlockTags.LOGS, 1, -1), nearby(BlockTags.LOGS, -1, 1),
                nearby(BlockTags.LEAVES, 0, 0, 4), nearby(BlockTags.LEAVES, 2, 0, 4), nearby(BlockTags.LEAVES, -2, 0, 4),
                nearby(BlockTags.LEAVES, 0, 2, 4), nearby(BlockTags.LEAVES, 0, -2, 4))));
    }

    /** For tall trees: also skips a spot if another tree's leaves sit anywhere up the height the new trunk would pass through. */
    static PlacementModifier clearOfCanopy() {
        return BlockPredicateFilter.forPredicate(BlockPredicate.not(BlockPredicate.anyOf(
                nearby(BlockTags.LEAVES, 0, 0, 3), nearby(BlockTags.LEAVES, 0, 0, 5), nearby(BlockTags.LEAVES, 0, 0, 7),
                nearby(BlockTags.LEAVES, 0, 0, 9), nearby(BlockTags.LEAVES, 0, 0, 11),
                nearby(BlockTags.LEAVES, 3, 0, 6), nearby(BlockTags.LEAVES, -3, 0, 6),
                nearby(BlockTags.LEAVES, 0, 3, 6), nearby(BlockTags.LEAVES, 0, -3, 6),
                nearby(BlockTags.LEAVES, 3, 0, 9), nearby(BlockTags.LEAVES, -3, 0, 9),
                nearby(BlockTags.LEAVES, 0, 3, 9), nearby(BlockTags.LEAVES, 0, -3, 9))));
    }

    /** For broad-crowned trees (almond, pistachio, cypress groves): keeps well clear of other trunks and wide canopies. */
    static PlacementModifier spacedWide() {
        List<BlockPredicate> blocked = new ArrayList<>();
        int[][] ring = {{3,0},{-3,0},{0,3},{0,-3},{3,3},{-3,-3},{3,-3},{-3,3},{2,2},{-2,-2},{2,-2},{-2,2},{4,0},{-4,0},{0,4},{0,-4}};
        for (int[] r : ring) {
            blocked.add(nearby(BlockTags.LOGS, r[0], r[1]));
            blocked.add(nearby(BlockTags.LEAVES, r[0], r[1], 3));
            blocked.add(nearby(BlockTags.LEAVES, r[0], r[1], 5));
        }
        blocked.add(nearby(BlockTags.LEAVES, 0, 0, 3));
        blocked.add(nearby(BlockTags.LEAVES, 0, 0, 5));
        return BlockPredicateFilter.forPredicate(BlockPredicate.not(BlockPredicate.anyOf(blocked)));
    }

    private static List<PlacementModifier> wideSpacedDryGround(PlacementModifier howOften) {
        List<PlacementModifier> all = new ArrayList<>(onDryGround(howOften));
        all.add(all.size() - 1, spacedWide());   // before the biome filter
        return all;
    }

    private static BlockPredicate nearby(net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> tag, int dx, int dz) {
        return nearby(tag, dx, dz, 1);
    }

    private static BlockPredicate nearby(net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> tag, int dx, int dz, int dy) {
        return BlockPredicate.matchesTag(new BlockPos(dx, dy, dz), tag);
    }
    /** Shared tree rules for Forest and Flower Forest: dry dirt only, kept apart by spaced(). */
    private static List<PlacementModifier> forestTrees(PlacementModifier howMany) {
        return List.of(
                howMany,
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                SurfaceWaterDepthFilter.forMaxDepth(0),
                BlockPredicateFilter.forPredicate(BlockPredicate.matchesTag(Direction.DOWN.getNormal(), BlockTags.DIRT)),
                spaced(),
                BiomeFilter.biome());
    }

    static void bootstrap(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        // Silverbirch Taiga: a good stand of white birches in three outlines (a rare ghost birch is among them)
        register(context, SILVERBIRCH_TREES_PLACED, configured.getOrThrow(NTConfiguredFeatures.SILVERBIRCH_TREES_SELECTOR),
                spacedDryGround(NoiseBasedCountPlacement.of(3, 90.0D, -0.1D)));   // a thin scatter of birches between the groves
        // Dense groves: tight stands about 30 blocks across, so the forest is a patchwork of thick birch woods and open glades
        register(context, SILVERBIRCH_GROVE_PLACED, configured.getOrThrow(NTConfiguredFeatures.SILVERBIRCH_TREES_SELECTOR),
                spacedDryGround(NoiseBasedCountPlacement.of(9, 28.0D, 0.25D)));
        // Larch Muskeg: lacy larches well apart, with drowned snags between them and low willow-free open bog
        register(context, LARCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.LARCH_TREE_KEY),
                spacedDryGround(NoiseBasedCountPlacement.of(3, 90.0D, 0.0D)));   // loose stands and open bog
        // Blackwood Forest: a dense stand of red spruce with black pines among them, the odd giant, and dead snags
        register(context, BLACKWOOD_SPRUCE_PLACED, configured.getOrThrow(NTConfiguredFeatures.RED_SPRUCE_TREE_KEY),
                spacedDryGround(NoiseBasedCountPlacement.of(7, 120.0D, 0.3D)));   // fuller stands with the odd glade
        register(context, BLACKWOOD_GREAT_PLACED, configured.getOrThrow(NTConfiguredFeatures.GREAT_RED_SPRUCE_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(4)));
        register(context, BLACKWOOD_PINE_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLACK_PINE_KEY),
                spacedDryGround(CountPlacement.of(1)));
        // Jacarandas in the Sparse Jungle
        // Revamped savannas: rare giant baobabs, tall umbrella trees and low thorn scrub
        // Andean Hills: queñua groves in sheltered pockets, and low wind-bent krummholz
        register(context, ANDEAN_QUENUA_PLACED, configured.getOrThrow(NTConfiguredFeatures.ANDEAN_QUENUA_KEY),
                spacedDryGround(NoiseBasedCountPlacement.of(2, 90.0D, 0.0D)));
        register(context, ANDEAN_KRUMMHOLZ_PLACED, configured.getOrThrow(NTConfiguredFeatures.ANDEAN_KRUMMHOLZ_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(2)));
        // Matorral Hills: dense low shrubs, a few stunted olives and thorn scrub
        // (the olive shrubs and olives are gone: the hills now have three sparse, well-shaped trees)
        register(context, MATORRAL_DOME_PLACED, configured.getOrThrow(NTConfiguredFeatures.MATORRAL_DOME_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(14)));
        register(context, MATORRAL_UMBRELLA_PLACED, configured.getOrThrow(NTConfiguredFeatures.MATORRAL_UMBRELLA_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(18)));
        register(context, MATORRAL_COLUMN_PLACED, configured.getOrThrow(NTConfiguredFeatures.MATORRAL_COLUMN_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(24)));
        register(context, MATORRAL_SHRUB_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_SCRUB_KEY),
                spacedDryGround(CountPlacement.of(net.minecraft.util.valueproviders.UniformInt.of(2, 4))));
        register(context, MATORRAL_SCRUB_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_SCRUB_KEY),
                spacedDryGround(CountPlacement.of(1)));
        // Sahel: scattered umbrella acacias and thorn scrub, a baobab now and then
        // Miombo Woodland: a real woodland of broad flat-crowned trees with thorn scrub below
        // (a dense stand, but the slow noise thins it out into open clearings: those are the dambos)
        register(context, MIOMBO_TREE_PLACED, configured.getOrThrow(NTConfiguredFeatures.MIOMBO_TREE_KEY),
                spacedDryGround(NoiseThresholdCountPlacement.of(-0.15D, 0, 3)));   // thinner again: open glades between the stands
        register(context, MIOMBO_SCRUB_PLACED, configured.getOrThrow(NTTransitional.MIOMBO_THICKET_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(2)));
        // Prairie Scrub: scattered low sage bushes
        register(context, PRAIRIE_SHRUB_PLACED, configured.getOrThrow(NTConfiguredFeatures.PRAIRIE_SHRUB_KEY),
                spacedDryGround(CountPlacement.of(net.minecraft.util.valueproviders.UniformInt.of(1, 2))));
        register(context, SAHEL_BAOBAB_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_BAOBAB_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(30)));
        register(context, SAHEL_UMBRELLA_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_UMBRELLA_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(4)));
        register(context, SAHEL_SCRUB_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_SCRUB_KEY),
                spacedDryGround(CountPlacement.of(net.minecraft.util.valueproviders.UniformInt.of(1, 2))));
        register(context, SAVANNA_BAOBAB_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_BAOBAB_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(11)));
        register(context, SAVANNA_UMBRELLA_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_UMBRELLA_KEY),
                spacedDryGround(CountPlacement.of(2)));
        register(context, SAVANNA_SCRUB_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_SCRUB_KEY),
                spacedDryGround(CountPlacement.of(net.minecraft.util.valueproviders.UniformInt.of(2, 3))));
        register(context, JUNGLE_JACARANDA_PLACED, configured.getOrThrow(NTConfiguredFeatures.JACARANDA_TREE_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(2)));
        register(context, BLACKWOOD_SNAG_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLACKWOOD_SNAG_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(3)));
        register(context, BLACKWOOD_SHRUB_PLACED, configured.getOrThrow(NTConfiguredFeatures.RED_SHRUB_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(3)));
        register(context, BOG_SNAG_PLACED, configured.getOrThrow(NTConfiguredFeatures.BOG_SNAG_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(2)));
        // Silverbirch Taiga: low birch thickets and saplings between the trees
        register(context, SILVERBIRCH_SHRUB_PLACED, configured.getOrThrow(NTConfiguredFeatures.SILVERBIRCH_SHRUB_KEY),
                onDryGround(RarityFilter.onAverageOnceEvery(2)));

        // Birch Forest: lighter stands and open glades. Old Growth Birch: thicker, taller stands.
        // Both use the same slow noise as the Forest, so tree density, ferns and clearings line up.
        register(context, BIRCH_FOREST_TREES_PLACED, configured.getOrThrow(NTConfiguredFeatures.BIRCH_FOREST_SELECTOR),
                forestTrees(NoiseBasedCountPlacement.of(10, 160.0D, 0.5D)));
        register(context, OLD_BIRCH_TREES_PLACED, configured.getOrThrow(NTConfiguredFeatures.OLD_BIRCH_SELECTOR),
                forestTrees(NoiseBasedCountPlacement.of(9, 160.0D, 0.55D)));

        // Golden birch stands (about 50 blocks across): a few in Birch Forest, plenty in Old Growth
        register(context, GOLDEN_BIRCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.GOLDEN_BIRCH_KEY),
                forestTrees(NoiseBasedCountPlacement.of(5, 110.0D, -0.45D)));
        register(context, GOLDEN_BIRCH_OLD_PLACED, configured.getOrThrow(NTConfiguredFeatures.GOLDEN_BIRCH_KEY),
                forestTrees(NoiseBasedCountPlacement.of(8, 110.0D, -0.3D)));

        // Birch Shrubs (Understory) - No longer aquatic!
        register(context, BIRCH_SHRUBS_PLACED, configured.getOrThrow(NTConfiguredFeatures.BIRCH_SHRUB_KEY),
                onDryGround(PlacementUtils.countExtra(1, 0.05f, 1)));

        // Forest: thick stands and open clearings, about 9 trees a chunk on average
        register(context, REVAMPED_FOREST_TREES_PLACED, configured.getOrThrow(NTConfiguredFeatures.FOREST_TREE_SELECTOR),
                forestTrees(NoiseBasedCountPlacement.of(11, 160.0D, 0.65D)));

        // Flower Forest: fewer trees, so the same noise leaves wide open meadows (none at all in the deepest clearings)
        register(context, FLOWER_FOREST_TREES_PLACED, configured.getOrThrow(NTConfiguredFeatures.FLOWER_FOREST_TREE_SELECTOR),
                forestTrees(NoiseBasedCountPlacement.of(6, 160.0D, 0.25D)));

        // The rare frosted-tip spruce, among the blue firs
        register(context, BLUE_FROST_SPRUCE_PLACED, configured.getOrThrow(NTConfiguredFeatures.FROST_SPRUCE_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(7)));
        // Flowering thickets for colour
        register(context, BLUE_RHODODENDRON_PLACED, configured.getOrThrow(NTConfiguredFeatures.RHODODENDRON_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(3)));

        List<PlacementModifier> blueTaiga = new ArrayList<>(VegetationPlacements.treePlacement(
                CountPlacement.of(11), NTBlocks.BLUE_SPRUCE.sapling.get()));   // a full, even stand: no glades
        blueTaiga.add(blueTaiga.size() - 1, spaced());                                                // no trees inside each other
        register(context, BLUESPRUCE_TAIGA_PLACED_KEY, configured.getOrThrow(NTConfiguredFeatures.BLUE_FIR_SELECTOR_KEY), blueTaiga);

        // The Blue Grove's own aspens, in stands among the firs
        register(context, BLUE_ASPEN_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_ASPEN_KEY),
                List.of(NoiseBasedCountPlacement.of(5, 80.0D, -0.3D), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0), PlacementUtils.HEIGHTMAP_TOP_SOLID,
                        spaced(), clearOfCanopy(), BiomeFilter.biome()));
        // The old-growth giants, a couple per chunk, never inside another tree
        register(context, MEGA_BLUE_SPRUCE_PLACED_KEY, configured.getOrThrow(NTConfiguredFeatures.MEGA_BLUE_SELECTOR_KEY),
                spacedDryGround(PlacementUtils.countExtra(1, 0.1f, 1)));   // a little thinner than before
        // The elder: super rare, about one in sixty chunks
        register(context, MEGA_BLUE_ELDER_PLACED_KEY, configured.getOrThrow(NTConfiguredFeatures.MEGA_BLUE_ELDER_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(60)));
        // Small spruce shrubs, now and then
        register(context, BLUE_SPRUCE_SHRUB_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_SPRUCE_SHRUB_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(3)));

        // Aspens grow in their own stands (noise-driven, about 40 blocks across) instead of scattered through the spruces,
        // and never where another tree's trunk or canopy is in the way.
        register(context, SILVER_ASPEN_PLACED_KEY, configured.getOrThrow(NTConfiguredFeatures.SILVER_ASPEN_KEY),
                List.of(NoiseBasedCountPlacement.of(4, 80.0D, -0.3D), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0), PlacementUtils.HEIGHTMAP_TOP_SOLID,
                        spaced(), clearOfCanopy(), BiomeFilter.biome()));

        // Saffron Grove's golden aspens use the same stand-style placement.

        // Golden aspens scattered through vanilla birch forests (added by a biome modifier): loose stands, not carpets
        register(context, GOLDEN_ASPEN_BIRCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.GOLDEN_ASPEN_KEY),
                List.of(NoiseBasedCountPlacement.of(2, 80.0D, -0.1D), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0), PlacementUtils.HEIGHTMAP_TOP_SOLID,
                        spaced(), clearOfCanopy(), BiomeFilter.biome()));

        // Blue Grove: spires and snags among the ordinary spruces
        register(context, BLUE_STUMP_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_STUMP_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(5)));
        register(context, BLUE_SNAG_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_SNAG_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(4)));

        // Saffron Grove groves: slim cypress columns and old olives, in loose stands rather than scattered singly
        register(context, SAFFRON_CYPRESS_PLACED, configured.getOrThrow(NTConfiguredFeatures.CYPRESS_TREE_CONFIGURED),
                wideSpacedDryGround(NoiseThresholdCountPlacement.of(0.4D, 0, 1)));

        register(context, SAFFRON_ALMOND_PLACED, configured.getOrThrow(NTConfiguredFeatures.ALMOND_TREE_KEY),
                wideSpacedDryGround(NoiseThresholdCountPlacement.of(0.1D, 0, 2)));
        register(context, SAFFRON_PISTACHIO_PLACED, configured.getOrThrow(NTConfiguredFeatures.PISTACHIO_TREE_KEY),
                wideSpacedDryGround(NoiseThresholdCountPlacement.of(-0.1D, 0, 1)));

        register(context, MIRROR_MIRE_TREES, configured.getOrThrow(NTConfiguredFeatures.MIRROR_MIRE_TREE_SELECTOR),
                List.of(RarityFilter.onAverageOnceEvery(8), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(2), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));

        // A few mangroves standing in the bayou channels
        register(context, FEN_MANGROVE_PLACED, configured.getOrThrow(TreeFeatures.MANGROVE),
                List.of(RarityFilter.onAverageOnceEvery(4), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(4), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome()));

        // The fen is open and varied rather than a wall of cypress: fewer bald cypresses, with tupelos, slim pond cypresses
        // and flowering buttonbush thickets between them
        register(context, FEN_GHOST_TREES_PLACED, configured.getOrThrow(NTConfiguredFeatures.FEN_GHOST_CYPRESS_KEY),
                List.of(RarityFilter.onAverageOnceEvery(5), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(2), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, spaced(), BiomeFilter.biome()));

        register(context, CYPRESS_TREE_PLACED, configured.getOrThrow(NTConfiguredFeatures.FEN_CYPRESS_KEY),
                List.of(PlacementUtils.countExtra(2, 0.2f, 1), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(2), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, spaced(), BiomeFilter.biome()));
        register(context, FEN_TUPELO_PLACED, configured.getOrThrow(NTConfiguredFeatures.FEN_TUPELO_KEY),
                List.of(PlacementUtils.countExtra(1, 0.25f, 1), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(2), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, spaced(), BiomeFilter.biome()));
        register(context, FEN_POND_CYPRESS_PLACED, configured.getOrThrow(NTConfiguredFeatures.FEN_POND_CYPRESS_KEY),
                List.of(PlacementUtils.countExtra(1, 0.25f, 1), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(2), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, spaced(), BiomeFilter.biome()));
        register(context, FEN_BUTTONBUSH_PLACED, configured.getOrThrow(NTConfiguredFeatures.FEN_BUTTONBUSH_KEY),
                List.of(RarityFilter.onAverageOnceEvery(2), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(1), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));

        // Sapling survival checks for bonemeal compatibility



        // Maples are the main canopy now; the old pines are thinned out to a minority
        register(context, MAPLE_PLACED, configured.getOrThrow(NTConfiguredFeatures.MAPLE_SELECTOR),
                spacedDryGround(PlacementUtils.countExtra(3, 0.2f, 1)));
        // The giant red tree: roughly one every 40 chunks
        register(context, RED_MEGA_PLACED, configured.getOrThrow(NTConfiguredFeatures.RED_MEGA_TREE),
                spacedDryGround(RarityFilter.onAverageOnceEvery(40)));

        // Ordinary taiga conifers carry the biome; the maples are an accent among them

        register(context, SMALL_PINE_PLACED, configured.getOrThrow(NTConfiguredFeatures.SMALL_PINE_SELECTOR),
                List.of(
                        // Use a fixed count or Noise to prevent "clumping"
                        // 8 trees per chunk is usually the sweet spot for a dense 'Nature Spirit' feel
                        CountPlacement.of(2),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        // Ensure there is at least a 2-block gap around the trunk
                        // This prevents the "merging" of different colored trees
                        SurfaceWaterDepthFilter.forMaxDepth(0),
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesTag(Direction.DOWN.getNormal(), BlockTags.DIRT)),
                        spaced(),
                        BiomeFilter.biome()
                ));

        register(context, RARE_ANCIENT_OAK_PLACED, configured.getOrThrow(NTConfiguredFeatures.ANCIENT_OAK),
                List.of(RarityFilter.onAverageOnceEvery(10), InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                                BlockPredicate.matchesTag(new BlockPos(0, -1, 0), BlockTags.DIRT),
                                BlockPredicate.not(BlockPredicate.hasSturdyFace(Direction.UP)),
                                BlockPredicate.not(BlockPredicate.matchesTag(new BlockPos(0, 5, 0), BlockTags.LEAVES)),
                                BlockPredicate.not(BlockPredicate.matchesTag(new BlockPos(0, 5, 0), BlockTags.LOGS)))),
                        BiomeFilter.biome()));

        // We use a simple 1-count for sapling growth logic
        // Use CountPlacement.of(1) to avoid the "Chance data" exception



        register(context, MYRTLE_TREES_PLACED, configured.getOrThrow(NTConfiguredFeatures.MYRTLE_TREES_SELECTOR),
                List.of(
                        // 1. RARITY: Only attempt to place a tree in 1 out of every 4 chunks.
                        // Increase '4' to '8' or '10' if you want them even rarer.
                        RarityFilter.onAverageOnceEvery(4),
                        InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0),
                        PlacementUtils.HEIGHTMAP_TOP_SOLID,
                        // 2. THE ANTI-CLUMPING FILTER (Horizontal Radius check):
                        // Instead of just checking head height, we check for logs
                        // in the immediate area to prevent canopy overlap.
                        BlockPredicateFilter.forPredicate(
                                BlockPredicate.not(
                                        BlockPredicate.anyOf(
                                                BlockPredicate.matchesTag(new Vec3i(2, 2, 2), BlockTags.LOGS),
                                                BlockPredicate.matchesTag(new Vec3i(-2, 2, -2), BlockTags.LOGS),
                                                BlockPredicate.matchesTag(new Vec3i(0, 2, 0), BlockTags.LOGS)
                                        )
                                )
                        ),
                        // 3. Survival Check
                        BlockPredicateFilter.forPredicate(
                                BlockPredicate.wouldSurvive(
                                        NTBlocks.WHITE_MYRTLE_SAPLING.get().defaultBlockState(),
                                        BlockPos.ZERO
                                )
                        ),
                        BiomeFilter.biome()
                ));

        register(context, PAULOWNIA_TREE_PLACED, configured.getOrThrow(NTConfiguredFeatures.PAULOWNIA_TREE_KEY),
                List.of(PlacementUtils.countExtra(5, 0.1f, 1), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                                BlockPredicate.matchesTag(Direction.DOWN.getNormal(), BlockTags.DIRT),
                                BlockPredicate.matchesBlocks(Blocks.AIR))),
                        spaced(),
                        BiomeFilter.biome()));


        register(context, OLIVE_TREE_PLACED_KEY, configured.getOrThrow(NTConfiguredFeatures.OLIVE_TREE_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(6)));

        // Chaparral: dense scrub in patches with open ground between, and a few lone oaks
        register(context, CHAPARRAL_SHRUB_PLACED, configured.getOrThrow(NTConfiguredFeatures.CHAPARRAL_SHRUB_KEY),
                onDryGround(NoiseBasedCountPlacement.of(14, 80.0D, 0.15D)));
        register(context, MANZANITA_PLACED, configured.getOrThrow(NTConfiguredFeatures.MANZANITA_TREE_KEY),
                spacedDryGround(PlacementUtils.countExtra(0, 0.25f, 1)));
        register(context, CHAPARRAL_OAK_PLACED, configured.getOrThrow(TreeFeatures.OAK),
                spacedDryGround(PlacementUtils.countExtra(0, 0.1f, 1)));
        register(context, MAQUIS_SHRUB_PLACED_KEY, configured.getOrThrow(NTConfiguredFeatures.MAQUIS_SHRUB_KEY),
                onDryGround(PlacementUtils.countExtra(6, 0.1f, 1)));

        // Rainforest: a dense canopy of teak and balsa, with a few huge mahogany giants rising out of it
        register(context, TEAK_PLACED_KEY, configured.getOrThrow(NTConfiguredFeatures.TEAK_TREE_KEY),
                spacedDryGround(PlacementUtils.countExtra(1, 0.25f, 1)));

        register(context, BALSA_PLACED_KEY, configured.getOrThrow(NTConfiguredFeatures.BALSA_TREE_KEY),
                spacedDryGround(PlacementUtils.countExtra(4, 0.1f, 1)));

        register(context, RAINFOREST_GIANT_PLACED, configured.getOrThrow(NTConfiguredFeatures.CLOUD_GIANT_TREE_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(4)));

        // Ozark Forest: oak and hickory woods with shortleaf pine on the drier ridges
        register(context, OZARK_OAK_PLACED, configured.getOrThrow(NTConfiguredFeatures.POST_OAK_TREE_KEY),
                spacedDryGround(PlacementUtils.countExtra(2, 0.1f, 1)));
        register(context, OZARK_GREAT_OAK_PLACED, configured.getOrThrow(NTConfiguredFeatures.GREAT_OAK_TREE_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(14)));
        register(context, OZARK_SNAG_PLACED, configured.getOrThrow(NTConfiguredFeatures.DEAD_SNAG_TREE_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(6)));
        register(context, OZARK_HICKORY_PLACED, configured.getOrThrow(NTConfiguredFeatures.HICKORY_TREE_KEY),
                spacedDryGround(PlacementUtils.countExtra(1, 0.25f, 1)));
        register(context, OZARK_CEDAR_PLACED, configured.getOrThrow(NTConfiguredFeatures.RED_CEDAR_TREE_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(4)));
        register(context, OZARK_PINE_PLACED, configured.getOrThrow(TreeFeatures.PINE),
                spacedDryGround(RarityFilter.onAverageOnceEvery(4)));

        // Appalachian Highlands: three belts by height. Low coves and slopes hold the hardwoods (maple, oak, hickory, birch),
        // with thickets of flowering rhododendron-style azalea trees; above them a dark spruce-fir belt; then the open balds.
        register(context, APPALACHIAN_MAPLE_PLACED, configured.getOrThrow(NTConfiguredFeatures.MAPLE_SELECTOR),
                withHeight(spacedDryGround(PlacementUtils.countExtra(2, 0.2f, 1)), NTPlacementFilter.below(APPALACHIAN_FIR_LINE)));
        register(context, APPALACHIAN_OAK_PLACED, configured.getOrThrow(NTConfiguredFeatures.POST_OAK_TREE_KEY),
                withHeight(spacedDryGround(PlacementUtils.countExtra(1, 0.2f, 1)), NTPlacementFilter.below(APPALACHIAN_FIR_LINE)));
        register(context, APPALACHIAN_HICKORY_PLACED, configured.getOrThrow(NTConfiguredFeatures.HICKORY_TREE_KEY),
                withHeight(spacedDryGround(PlacementUtils.countExtra(0, 0.5f, 1)), NTPlacementFilter.below(APPALACHIAN_FIR_LINE)));
        register(context, APPALACHIAN_BIRCH_PLACED, configured.getOrThrow(TreeFeatures.BIRCH),
                withHeight(spacedDryGround(RarityFilter.onAverageOnceEvery(3)), NTPlacementFilter.below(APPALACHIAN_FIR_LINE + 10)));
        register(context, APPALACHIAN_SPRUCE_PLACED, configured.getOrThrow(TreeFeatures.SPRUCE),
                withHeight(spacedDryGround(RarityFilter.onAverageOnceEvery(4)), NTPlacementFilter.below(APPALACHIAN_FIR_LINE)));
        // The spruce-fir belt: dense dark conifers on the upper slopes, up to the tree line
        register(context, APPALACHIAN_FIR_PLACED, configured.getOrThrow(NTConfiguredFeatures.FRASER_FIR_KEY),
                withHeight(withHeight(spacedDryGround(PlacementUtils.countExtra(5, 0.25f, 1)),
                        NTPlacementFilter.atOrAbove(APPALACHIAN_FIR_LINE)), NTPlacementFilter.below(APPALACHIAN_TREELINE)));
        // Laurel and rhododendron thickets: pink-flowering azalea trees in noise-driven clumps on the lower slopes
        register(context, APPALACHIAN_LAUREL_PLACED, configured.getOrThrow(TreeFeatures.AZALEA_TREE),
                List.of(NoiseBasedCountPlacement.of(3, 60.0D, -0.1D), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0), PlacementUtils.HEIGHTMAP_TOP_SOLID,
                        spaced(), NTPlacementFilter.below(APPALACHIAN_FIR_LINE + 8), BiomeFilter.biome()));
        // Rhododendron slicks: dense blossoming thickets in noise-driven clumps through the mid slopes
        register(context, APPALACHIAN_RHODODENDRON_PLACED, configured.getOrThrow(NTConfiguredFeatures.RHODODENDRON_KEY),
                List.of(NoiseBasedCountPlacement.of(2, 50.0D, -0.2D), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0), PlacementUtils.HEIGHTMAP_TOP_SOLID,
                        spaced(), NTPlacementFilter.below(APPALACHIAN_FIR_LINE + 14), BiomeFilter.biome()));
        // A few lone, gnarled oaks standing in the open on the balds
        register(context, APPALACHIAN_BALD_OAK_PLACED, configured.getOrThrow(NTConfiguredFeatures.POST_OAK_TREE_KEY),
                withHeight(spacedDryGround(RarityFilter.onAverageOnceEvery(3)), NTPlacementFilter.atOrAbove(APPALACHIAN_TREELINE)));

        // Adirondack Highlands: boreal spruce and pine with birch, and stands of aspen. Nothing grows on the granite domes.
        // The frosted red spruce is the main tree here; plain spruce is only the occasional neighbour
        register(context, ADIRONDACK_FROST_SPRUCE_PLACED, configured.getOrThrow(NTConfiguredFeatures.FROST_SPRUCE_KEY),
                withHeight(spacedDryGround(PlacementUtils.countExtra(4, 0.2f, 1)), NTPlacementFilter.below(ADIRONDACK_TREELINE)));
        register(context, ADIRONDACK_KRUMMHOLZ_PLACED, configured.getOrThrow(NTConfiguredFeatures.KRUMMHOLZ_BIRCH_KEY),
                withHeight(withHeight(spacedDryGround(PlacementUtils.countExtra(0, 0.5f, 1)),
                        NTPlacementFilter.atOrAbove(ADIRONDACK_TREELINE - 28)), NTPlacementFilter.below(ADIRONDACK_TREELINE + 30)));
        register(context, ADIRONDACK_SPRUCE_PLACED, configured.getOrThrow(TreeFeatures.SPRUCE),
                withHeight(spacedDryGround(RarityFilter.onAverageOnceEvery(3)), NTPlacementFilter.below(ADIRONDACK_TREELINE)));
        register(context, ADIRONDACK_PINE_PLACED, configured.getOrThrow(TreeFeatures.PINE),
                withHeight(spacedDryGround(RarityFilter.onAverageOnceEvery(4)), NTPlacementFilter.below(ADIRONDACK_TREELINE)));
        register(context, ADIRONDACK_BIRCH_PLACED, configured.getOrThrow(TreeFeatures.BIRCH),
                withHeight(spacedDryGround(RarityFilter.onAverageOnceEvery(3)), NTPlacementFilter.below(ADIRONDACK_TREELINE - 15)));
        register(context, ADIRONDACK_ASPEN_PLACED, configured.getOrThrow(NTConfiguredFeatures.SILVER_ASPEN_KEY),
                List.of(NoiseBasedCountPlacement.of(3, 80.0D, -0.3D), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0), PlacementUtils.HEIGHTMAP_TOP_SOLID,
                        spaced(), clearOfCanopy(), NTPlacementFilter.below(ADIRONDACK_TREELINE - 25), BiomeFilter.biome()));

        // Ozark understory: dogwood and redbud in the gaps between the oaks

        // Riverine Oasis: wide umbrella-crowned trees along the river, with open sunny gaps between them
        // Riverine Oasis: almond and pistachio groves beside the river
        register(context, RIVERINE_ALMOND_PLACED, configured.getOrThrow(NTConfiguredFeatures.ALMOND_TREE_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(5)));
        register(context, RIVERINE_PISTACHIO_PLACED, configured.getOrThrow(NTConfiguredFeatures.PISTACHIO_TREE_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(6)));
        register(context, RIVERINE_FIG_PLACED, configured.getOrThrow(NTConfiguredFeatures.RIVERINE_FIG_KEY),
                spacedDryGround(PlacementUtils.countExtra(2, 0.1f, 1)));
        register(context, RIVERINE_CROWN_PLACED, configured.getOrThrow(NTConfiguredFeatures.RIVERINE_CROWN_KEY),
                spacedDryGround(RarityFilter.onAverageOnceEvery(2)));

        // Cloud Forest: a few huge mahogany giants, with slim balsa trees filling in beneath them
        register(context, CLOUD_GIANT_PLACED, configured.getOrThrow(NTConfiguredFeatures.CLOUD_GIANT_TREE_KEY),
                spacedDryGround(PlacementUtils.countExtra(1, 0.2f, 1)));
        register(context, CLOUD_TREE_PLACED, configured.getOrThrow(NTConfiguredFeatures.BALSA_TREE_KEY),
                spacedDryGround(PlacementUtils.countExtra(3, 0.1f, 1)));   // fewer slim balsas now that the elfin trees fill the gaps
        register(context, CLOUD_ELFIN_PLACED, configured.getOrThrow(NTConfiguredFeatures.CLOUD_ELFIN_KEY),
                spacedDryGround(PlacementUtils.countExtra(3, 0.1f, 1)));
        register(context, CLOUD_TREE_FERN_PLACED, configured.getOrThrow(NTConfiguredFeatures.CLOUD_TREE_FERN_KEY),
                spacedDryGround(CountPlacement.of(net.minecraft.util.valueproviders.UniformInt.of(4, 7))));

        register(context, MAHOGANY_SHRUB_PLACED_KEY, configured.getOrThrow(NTConfiguredFeatures.MAHOGANY_SHRUB_KEY),
                onDryGround(PlacementUtils.countExtra(4, 0.1f, 2)));   // shrubs: fewer than before, they were very dense


        register(context, GROTTO_TREE_PLACED, configured.getOrThrow(NTConfiguredFeatures.GROTTO_TREE_KEY),
                List.of(
                        PlacementUtils.countExtra(3, 0.2f, 1),   // big trees, so fewer of them
                        InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG),
                        BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                                BlockPredicate.matchesTag(new BlockPos(0, -1, 0), BlockTags.DIRT),
                                BlockPredicate.hasSturdyFace(new BlockPos(0, -1, 0), Direction.UP),
                                BlockPredicate.matchesBlocks(new BlockPos(0, 4, 0), Blocks.AIR),
                                BlockPredicate.matchesBlocks(new BlockPos(0, 6, 0), Blocks.AIR))),
                        spaced(),
                        BiomeFilter.biome()));

        register(context, FUNGAL_CANOPY_TREE_PLACED, configured.getOrThrow(NTConfiguredFeatures.FUNGAL_CANOPY_TREE),
                List.of(
                        CountPlacement.of(5),
                        InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG),
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesTag(
                                new BlockPos(0, -1, 0), BlockTags.DIRT)),
                        BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                                BlockPredicate.matchesBlocks(new BlockPos(0, 5, 0), Blocks.AIR),
                                BlockPredicate.matchesBlocks(new BlockPos(0, 10, 0), Blocks.AIR))),
                        spaced(),
                        BiomeFilter.biome()));

        // --- Bluebell Woods ---
        register(context, GREAT_OAK_RING_PLACED, configured.getOrThrow(NTConfiguredFeatures.GREAT_OAK_RING),
                List.of(RarityFilter.onAverageOnceEvery(24), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        PlacementUtils.filteredByBlockSurvival(Blocks.OAK_SAPLING),
                        BiomeFilter.biome()));

        register(context, BLUEBELL_TREES_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBELL_TREES),
                List.of(PlacementUtils.countExtra(9, 0.1f, 1), InSquarePlacement.spread(),
                        BluebellWoods.DensityFilter.INSTANCE, // glades and open stretches: see BluebellWoods.Zones
                        SurfaceWaterDepthFilter.forMaxDepth(0), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        PlacementUtils.filteredByBlockSurvival(Blocks.OAK_SAPLING),
                        spaced(),
                        BiomeFilter.biome()));

        register(context, BLUEBELL_SHRUBS_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBELL_SHRUB),
                withDensity(onDryGround(RarityFilter.onAverageOnceEvery(2))));
    }
}
