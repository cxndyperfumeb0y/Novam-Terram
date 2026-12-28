package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.worldgen.biome.features.NTTransitional;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.*;

import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.*;

/** Where ores, boulders, logs, water features, spires and dens appear. The keys are listed in NTPlacedFeatures. */
final class NTPlacedTerrain {
    private static void villageTree(BootstrapContext<PlacedFeature> context, HolderGetter<ConfiguredFeature<?, ?>> configured, String name,
                                    net.minecraft.resources.ResourceKey<ConfiguredFeature<?, ?>> tree, net.candyperfumeboy.novamterram.block.NTWoodSet wood) {
        context.register(VILLAGE_TREES.get(name), new PlacedFeature(configured.getOrThrow(tree),
                List.of(PlacementUtils.filteredByBlockSurvival(wood.sapling.get()))));
    }

    static void bootstrap(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        // Thaw Meadows: meltwater ponds with ice at the edge, and old snow still lying in the hollows
        register(context, THAW_TARN_PLACED, configured.getOrThrow(NTConfiguredFeatures.BOREAL_TARN),
                onGround(RarityFilter.onAverageOnceEvery(4)));
        register(context, THAW_SNOW_PLACED, configured.getOrThrow(NTConfiguredFeatures.THAW_SNOW_KEY),
                List.of(CountPlacement.of(4), InSquarePlacement.spread(), BiomeFilter.biome()));
        // Silverbirch Taiga: fallen white birch logs
        register(context, SILVERBIRCH_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.FALLEN_SILVERBIRCH_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        // Larch Muskeg: frozen pools, peat hummocks, and fallen larch
        register(context, MUSKEG_TARN_PLACED, configured.getOrThrow(NTConfiguredFeatures.BOREAL_TARN),
                onGround(RarityFilter.onAverageOnceEvery(3)));
        register(context, MUSKEG_POOL_PLACED, configured.getOrThrow(NTConfiguredFeatures.MUSKEG_POOL_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(2)));
        register(context, MUSKEG_HUMMOCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.BOG_HUMMOCK_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        // Blackwood Forest: wide lakes, small pools, cattails on the banks and fallen red spruce
        register(context, BLACKWOOD_LAKE_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLACKWOOD_LAKE_KEY),
                onGround(CountPlacement.of(2)));
        register(context, BLACKWOOD_POOL_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLACKWOOD_POOL_KEY),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        register(context, BLACKWOOD_LAKE_REEDS_PLACED, configured.getOrThrow(NTConfiguredFeatures.SHORE_REEDS_KEY),
                onGround(CountPlacement.of(6)));
        register(context, ANDEAN_TARN_PLACED, configured.getOrThrow(NTConfiguredFeatures.ANDEAN_TARN_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(8)));
        register(context, ANDEAN_TALUS_PLACED, configured.getOrThrow(NTConfiguredFeatures.ANDEAN_TALUS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(5)));
        register(context, ANDEAN_STREAM_PLACED, configured.getOrThrow(NTConfiguredFeatures.FOREST_STREAM),
                onGround(RarityFilter.onAverageOnceEvery(11)));
        register(context, MATORRAL_TOR_PLACED, configured.getOrThrow(NTConfiguredFeatures.MATORRAL_TOR_KEY),
                List.of(RarityFilter.onAverageOnceEvery(28), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome()));
        register(context, MATORRAL_BOULDER_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_BOULDER_KEY),
                onGround(RarityFilter.onAverageOnceEvery(9)));
        register(context, RIVERINE_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_LOG_KEY),
                onGround(RarityFilter.onAverageOnceEvery(12)));
        register(context, RIVERINE_ROCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.DESERT_ROCK_KEY),
                onGround(RarityFilter.onAverageOnceEvery(14)));
        register(context, MIOMBO_LOG_PLACED, configured.getOrThrow(NTTransitional.MIOMBO_LOG_KEY),
                onGround(RarityFilter.onAverageOnceEvery(9)));
        register(context, MIOMBO_MOUND_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_MOUND_KEY),
                onGround(RarityFilter.onAverageOnceEvery(9)));
        register(context, PRAIRIE_BUTTE_PLACED, configured.getOrThrow(NTConfiguredFeatures.PRAIRIE_BUTTE_KEY),
                List.of(RarityFilter.onAverageOnceEvery(36), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome()));
        register(context, PRAIRIE_BOULDER_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_BOULDER_KEY),
                onGround(RarityFilter.onAverageOnceEvery(16)));
        register(context, DESERT_BUTTE_PLACED, configured.getOrThrow(NTConfiguredFeatures.DESERT_BUTTE_KEY),
                List.of(RarityFilter.onAverageOnceEvery(44), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome()));
        register(context, DESERT_ROCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.DESERT_ROCK_KEY),
                onGround(RarityFilter.onAverageOnceEvery(12)));
        register(context, CLOUD_POOL_PLACED, configured.getOrThrow(NTConfiguredFeatures.CLOUD_POOL_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(10)));
        register(context, SAHEL_BOULDER_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_BOULDER_KEY),
                onGround(RarityFilter.onAverageOnceEvery(20)));
        register(context, SAHEL_MOUND_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_MOUND_KEY),
                onGround(RarityFilter.onAverageOnceEvery(18)));
        register(context, SAHEL_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_LOG_KEY),
                onGround(RarityFilter.onAverageOnceEvery(16)));
        register(context, SAVANNA_MOUND_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_MOUND_KEY),
                onGround(RarityFilter.onAverageOnceEvery(13)));
        register(context, SAVANNA_POOL_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_POOL_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(9)));
        register(context, SAVANNA_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_LOG_KEY),
                onGround(RarityFilter.onAverageOnceEvery(10)));
        register(context, SAVANNA_BOULDER_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAVANNA_BOULDER_KEY),
                onGround(RarityFilter.onAverageOnceEvery(15)));
        register(context, BLACKWOOD_MOSS_PLACED, configured.getOrThrow(NTConfiguredFeatures.SHORE_MOSS_KEY),
                onGround(CountPlacement.of(6)));
        register(context, BLACKWOOD_STUMP_PLACED, configured.getOrThrow(NTConfiguredFeatures.HOLLOW_STUMP_KEY),
                onGround(RarityFilter.onAverageOnceEvery(5)));
        register(context, MUSKEG_SNOW_PLACED, configured.getOrThrow(NTConfiguredFeatures.MUSKEG_SNOW_PATCH),
                onGround(CountPlacement.of(4)));
        register(context, MUSKEG_ICE_PLACED, configured.getOrThrow(NTConfiguredFeatures.MUSKEG_ICE_PATCH),
                List.of(CountPlacement.of(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));
        register(context, BLACKWOOD_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.FALLEN_RED_SPRUCE_KEY),
                onGround(CountPlacement.of(1)));
        register(context, MUSKEG_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.FALLEN_LARCH_KEY),
                onGround(RarityFilter.onAverageOnceEvery(3)));

        // Vanilla Forest and Flower Forest: an occasional fallen birch log and a rare mossy boulder
        register(context, FOREST_FALLEN_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBELL_FALLEN_LOG),
                List.of(RarityFilter.onAverageOnceEvery(12), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        BiomeFilter.biome()));
        register(context, FOREST_BOULDER_PLACED, configured.getOrThrow(NTConfiguredFeatures.MOSSY_COBBLESTONE_BOULDER),
                onGround(RarityFilter.onAverageOnceEvery(24)));

        // ======================================================================
        //  GEOLOGY (the numbers are: how many bodies per chunk, and the height range they sit in)
        // ======================================================================
        register(context, MARBLE_ROCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.MARBLE_ROCK_KEY), geology(8, -32, 200));
        register(context, LIMESTONE_ROCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.LIMESTONE_ROCK_KEY), geology(8, -20, 90));
        register(context, SLATE_ROCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.SLATE_ROCK_KEY), geology(8, -40, 120));
        register(context, SERPENTINITE_ROCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.SERPENTINITE_ROCK_KEY), geology(6, -30, 100));

        // Rhyolite, gneiss and travertine
        register(context, RHYOLITE_ROCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.RHYOLITE_ROCK_KEY), geology(7, -20, 110));
        register(context, GNEISS_ROCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.GNEISS_ROCK_KEY), geology(8, -40, 160));
        register(context, TRAVERTINE_ROCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.TRAVERTINE_ROCK_KEY), geology(6, -10, 80));

        // Added SurfaceWaterDepthFilter so ice patches form near water edges, not in open water
        register(context, MIRROR_ICE_PLACED, configured.getOrThrow(NTConfiguredFeatures.MIRROR_ICE_PATCH),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(1),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));

        register(context, HEATH_POND_PLACED, configured.getOrThrow(NTConfiguredFeatures.HEATH_POND_CONFIG),
                onSurface(RarityFilter.onAverageOnceEvery(8)));

        register(context, BLUE_GROVE_SNOW_PLACED_KEY, configured.getOrThrow(NTConfiguredFeatures.BLUE_GROVE_SNOW_PATCH),
                onGround(RarityFilter.onAverageOnceEvery(4)));

        // Rarity 3 is intentional: the Peridot Spring is a defining feature of the caldera floor, not a rare landmark.
        register(context, PERIDOT_SPRING_PLACED, configured.getOrThrow(NTConfiguredFeatures.PERIDOT_SPRING_CONFIGURED),
                onSurface(RarityFilter.onAverageOnceEvery(3)));

        register(context, GEOTHERMAL_VENT_PLACED, configured.getOrThrow(NTConfiguredFeatures.GEOTHERMAL_VENT_CONFIGURED),
                onSurface(RarityFilter.onAverageOnceEvery(18)));

        register(context, CHAPARRAL_ROCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.CHAPARRAL_ROCK),
                onSurface(RarityFilter.onAverageOnceEvery(7)));
        register(context, HEATH_TOR_PLACED, configured.getOrThrow(NTConfiguredFeatures.HEATH_TOR),
                List.of(RarityFilter.onAverageOnceEvery(26), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome()));
        register(context, FEN_POOL_PLACED, configured.getOrThrow(NTConfiguredFeatures.FEN_POOL),
                onSurface(RarityFilter.onAverageOnceEvery(2)));
        register(context, FEN_KNEES_PLACED, configured.getOrThrow(NTConfiguredFeatures.FEN_KNEES),
                List.of(CountPlacement.of(6), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG),
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesTag(Direction.DOWN.getNormal(), BlockTags.DIRT)),
                        BiomeFilter.biome()));
        register(context, HEATH_BOG_POOL_PLACED, configured.getOrThrow(NTConfiguredFeatures.HEATH_BOG_POOL),
                onSurface(RarityFilter.onAverageOnceEvery(9)));
        register(context, BLUE_BOULDER_FIELD_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_BOULDER_FIELD),
                onSurface(RarityFilter.onAverageOnceEvery(14)));
        register(context, BLUE_POOL_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_POOL),
                onSurface(RarityFilter.onAverageOnceEvery(9)));
        register(context, BLUE_ERRATIC_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_ERRATIC),
                onSurface(RarityFilter.onAverageOnceEvery(8)));
        register(context, BLUE_MOSSY_ROCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.AUTUMNAL_BOULDER_CONFIG),
                onSurface(RarityFilter.onAverageOnceEvery(14)));
        register(context, FALLEN_BLUE_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.FALLEN_BLUE_LOG_KEY),
                List.of(RarityFilter.onAverageOnceEvery(6), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                                BlockPredicate.matchesTag(new Vec3i(0, -1, 0), BlockTags.DIRT),
                                BlockPredicate.matchesTag(new Vec3i(0, -1, 3), BlockTags.DIRT),
                                BlockPredicate.replaceable(new Vec3i(0, 0, 3)))),
                        BiomeFilter.biome()));

        register(context, SUNKEN_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.SUNKEN_LOG_CONFIGURED),
                List.of(RarityFilter.onAverageOnceEvery(5), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome()));

        for (String rock : NTPlacedFeatures.ROCK_BOULDERS.keySet()) {
            register(context, NTPlacedFeatures.ROCK_BOULDERS.get(rock), configured.getOrThrow(NTConfiguredFeatures.ROCK_BOULDERS.get(rock)),
                    onGround(RarityFilter.onAverageOnceEvery(16)));
        }

        register(context, CALCITE_BOULDER_PLACED, configured.getOrThrow(NTConfiguredFeatures.CALCITE_BOULDER),
                onGround(CountPlacement.of(2)));

        register(context, TUFF_BOULDER_PLACED, configured.getOrThrow(NTConfiguredFeatures.TUFF_BOULDER),
                onGround(RarityFilter.onAverageOnceEvery(6)));

        register(context, MOSSY_BOULDER_PLACED, configured.getOrThrow(NTConfiguredFeatures.MOSSY_COBBLESTONE_BOULDER),
                onGround(RarityFilter.onAverageOnceEvery(4)));

        register(context, AUTUMNAL_BOULDER_PLACED, configured.getOrThrow(NTConfiguredFeatures.AUTUMNAL_BOULDER_CONFIG),
                onSurface(RarityFilter.onAverageOnceEvery(12)));

        register(context, SAFFRON_BOULDER_PLACED, configured.getOrThrow(NTConfiguredFeatures.TUFF_BOULDER),
                onSurface(RarityFilter.onAverageOnceEvery(10)));

        register(context, DIORITE_MAGICAL_ROCK_PLACED, configured.getOrThrow(NTConfiguredFeatures.DIORITE_MAGICAL_ROCK),
                onSurface(RarityFilter.onAverageOnceEvery(12)));

        register(context, ANDEAN_SPIRE_PLACED_KEY, configured.getOrThrow(NTConfiguredFeatures.ANDEAN_SPIRE_KEY),
                List.of(RarityFilter.onAverageOnceEvery(40), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome()));

        register(context, ANDEAN_NEEDLE_PLACED_KEY, configured.getOrThrow(NTConfiguredFeatures.ANDEAN_NEEDLE_KEY),
                List.of(RarityFilter.onAverageOnceEvery(65), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome()));

        register(context, ANDEAN_STUB_PLACED_KEY, configured.getOrThrow(NTConfiguredFeatures.ANDEAN_STUB_KEY),
                List.of(RarityFilter.onAverageOnceEvery(45), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome()));

        register(context, ANDEAN_TWIN_PLACED_KEY, configured.getOrThrow(NTConfiguredFeatures.ANDEAN_TWIN_KEY),
                List.of(RarityFilter.onAverageOnceEvery(75), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome()));

        // The trees of the villages (see VillageWoodProcessor and the village template pools)
        villageTree(context, configured, "teak", NTConfiguredFeatures.TEAK_TREE_KEY, net.candyperfumeboy.novamterram.block.NTBlocks.TEAK);
        villageTree(context, configured, "balsa", NTConfiguredFeatures.BALSA_TREE_KEY, net.candyperfumeboy.novamterram.block.NTBlocks.BALSA);
        villageTree(context, configured, "mahogany", NTConfiguredFeatures.MAHOGANY_SHRUB_KEY, net.candyperfumeboy.novamterram.block.NTBlocks.MAHOGANY);
        villageTree(context, configured, "miombo", NTConfiguredFeatures.MIOMBO_TREE_KEY, net.candyperfumeboy.novamterram.block.NTBlocks.MIOMBO);
        villageTree(context, configured, "willow", NTConfiguredFeatures.WILLOW_TREE_KEY, net.candyperfumeboy.novamterram.block.NTBlocks.WILLOW);
        villageTree(context, configured, "rosewood", NTConfiguredFeatures.ROSEWOOD_TREE_KEY, net.candyperfumeboy.novamterram.block.NTBlocks.ROSEWOOD);
        villageTree(context, configured, "poplar", NTConfiguredFeatures.POPLAR_TREE_KEY, net.candyperfumeboy.novamterram.block.NTBlocks.POPLAR);
        villageTree(context, configured, "hickory", NTConfiguredFeatures.HICKORY_TREE_KEY, net.candyperfumeboy.novamterram.block.NTBlocks.HICKORY);
        villageTree(context, configured, "red_spruce", NTConfiguredFeatures.RED_SPRUCE_TREE_KEY, net.candyperfumeboy.novamterram.block.NTBlocks.RED_SPRUCE);
        villageTree(context, configured, "cypress", NTConfiguredFeatures.CYPRESS_TREE_KEY, net.candyperfumeboy.novamterram.block.NTBlocks.CYPRESS);
        villageTree(context, configured, "alder", NTConfiguredFeatures.ALDER_TREE_KEY, net.candyperfumeboy.novamterram.block.NTBlocks.ALDER);
        villageTree(context, configured, "maple", NTConfiguredFeatures.RED_MAPLE_TREE, net.candyperfumeboy.novamterram.block.NTBlocks.MAPLE);

        register(context, BURIED_FIND_LAND_PLACED_KEY, configured.getOrThrow(NTConfiguredFeatures.BURIED_FIND_LAND_KEY),
                List.of(RarityFilter.onAverageOnceEvery(6), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), BiomeFilter.biome()));
        register(context, BURIED_FIND_LAKE_PLACED_KEY, configured.getOrThrow(NTConfiguredFeatures.BURIED_FIND_LAKE_KEY),
                List.of(CountPlacement.of(6), RarityFilter.onAverageOnceEvery(2), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR), BiomeFilter.biome()));

        register(context, CLIFF_SPIKE_PLACED, configured.getOrThrow(NTConfiguredFeatures.CLIFF_SPIKE_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(34)));

        register(context, SILVER_FOX_DEN_PLACED, configured.getOrThrow(NTConfiguredFeatures.SILVER_FOX_DEN_KEY),
                List.of(RarityFilter.onAverageOnceEvery(45), InSquarePlacement.spread(),   // rare: a den is a find, not a feature of every walk
                        HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        BiomeFilter.biome()));

        register(context, ANDEAN_BEAR_CAVE_PLACED, configured.getOrThrow(NTConfiguredFeatures.ANDEAN_BEAR_DEN_KEY),
                onGround(RarityFilter.onAverageOnceEvery(10)));

        // --- Rock formations ---
        register(context, CALDERA_SPIKE_PLACED, configured.getOrThrow(NTConfiguredFeatures.CALDERA_SPIKE_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(20)));

        register(context, OBSIDIAN_COLUMN_PLACED, configured.getOrThrow(NTConfiguredFeatures.OBSIDIAN_COLUMN_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(24)));

        register(context, AMBER_HOODOO_PLACED, configured.getOrThrow(NTConfiguredFeatures.AMBER_HOODOO_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(26)));

        register(context, AMBER_ARCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.AMBER_ARCH_KEY),
                onGround(RarityFilter.onAverageOnceEvery(70)));

        // The dunes walk the whole chunk themselves, so they need no placement rules
        register(context, AMBER_DUNES_PLACED, configured.getOrThrow(NTConfiguredFeatures.AMBER_DUNES_KEY), List.of(BiomeFilter.biome()));

        register(context, GIANT_BONES_PLACED, configured.getOrThrow(NTConfiguredFeatures.GIANT_BONES_KEY),
                onGround(RarityFilter.onAverageOnceEvery(90)));

        register(context, PETRIFIED_CACTUS_PLACED, configured.getOrThrow(NTConfiguredFeatures.PETRIFIED_CACTUS_KEY),
                onSurface(CountPlacement.of(1)));
        register(context, AMBER_SCRUB_PLACED, configured.getOrThrow(NTConfiguredFeatures.AMBER_SCRUB_KEY),
                onSurface(CountPlacement.of(4)));

        register(context, CLOUD_UNDERGROWTH_PLACED, configured.getOrThrow(NTConfiguredFeatures.CLOUD_UNDERGROWTH_KEY),
                onSurface(CountPlacement.of(8)));

        register(context, RIVERINE_UNDERGROWTH_PLACED, configured.getOrThrow(NTConfiguredFeatures.RIVERINE_UNDERGROWTH_KEY),
                onSurface(CountPlacement.of(10)));

        // Ore pockets start 1 to 4 blocks under the surface so some of them show in cliffs and dune troughs
        register(context, AMBER_COPPER_PLACED, configured.getOrThrow(NTConfiguredFeatures.AMBER_COPPER_KEY),
                List.of(RarityFilter.onAverageOnceEvery(2), InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE, RandomOffsetPlacement.vertical(UniformInt.of(-4, -1)),
                        BiomeFilter.biome()));
        register(context, AMBER_GOLD_PLACED, configured.getOrThrow(NTConfiguredFeatures.AMBER_GOLD_KEY),
                List.of(RarityFilter.onAverageOnceEvery(6), InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE, RandomOffsetPlacement.vertical(UniformInt.of(-4, -1)),
                        BiomeFilter.biome()));

        register(context, AMBER_OASIS_PLACED, configured.getOrThrow(NTConfiguredFeatures.AMBER_OASIS_KEY),
                onGround(RarityFilter.onAverageOnceEvery(10)));

        register(context, ANDEAN_CAIRN_PLACED, configured.getOrThrow(NTConfiguredFeatures.ANDEAN_CAIRN_KEY),
                onGround(RarityFilter.onAverageOnceEvery(10)));

        // --- Bluebell Woods ---
        register(context, BLUEBELL_BOULDER_PLACED, configured.getOrThrow(NTConfiguredFeatures.MOSSY_COBBLESTONE_BOULDER),
                onGround(RarityFilter.onAverageOnceEvery(6)));

        register(context, BLUEBELL_FALLEN_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBELL_FALLEN_LOG),
                List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        BiomeFilter.biome()));

        // Woodland details for the vanilla forests (hollow logs, stumps, ponds, bee-keeper's meadows)
        register(context, FOREST_HOLLOW_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.FOREST_HOLLOW_LOG),
                onGround(RarityFilter.onAverageOnceEvery(24)));
        register(context, FOREST_STUMP_PLACED, configured.getOrThrow(NTConfiguredFeatures.FOREST_STUMP),
                onGround(RarityFilter.onAverageOnceEvery(7)));
        register(context, FOREST_POND_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBELL_POND),
                onGround(RarityFilter.onAverageOnceEvery(14)));
        register(context, FOREST_RING_PLACED, configured.getOrThrow(NTConfiguredFeatures.FOREST_MUSHROOM_RING),
                onGround(RarityFilter.onAverageOnceEvery(20)));
        register(context, FOREST_STREAM_PLACED, configured.getOrThrow(NTConfiguredFeatures.FOREST_STREAM),
                onGround(RarityFilter.onAverageOnceEvery(16)));
        // Ozark creeks: clear streams running down the hollows
        register(context, OZARK_STREAM_PLACED, configured.getOrThrow(NTConfiguredFeatures.FOREST_STREAM),
                onGround(RarityFilter.onAverageOnceEvery(7)));
        // Ozark limestone country: sinkholes, bluffs and springs
        register(context, OZARK_SINKHOLE_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_SINKHOLE),
                onGround(RarityFilter.onAverageOnceEvery(14)));
        register(context, OZARK_FALLEN_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_FALLEN_LOG),
                onGround(RarityFilter.onAverageOnceEvery(4)));
        register(context, OZARK_STUMP_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_STUMP),
                onGround(RarityFilter.onAverageOnceEvery(6)));
        register(context, AUTUMNAL_FALLEN_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.AUTUMNAL_FALLEN_LOG),
                onGround(RarityFilter.onAverageOnceEvery(2)));
        register(context, AUTUMNAL_STUMP_PLACED, configured.getOrThrow(NTConfiguredFeatures.AUTUMNAL_STUMP),
                onGround(RarityFilter.onAverageOnceEvery(3)));
        register(context, SAFFRON_OASIS_PLACED, configured.getOrThrow(NTConfiguredFeatures.SAFFRON_OASIS),
                onGround(RarityFilter.onAverageOnceEvery(16)));
        register(context, AUTUMNAL_TARN_PLACED, configured.getOrThrow(NTConfiguredFeatures.AUTUMNAL_TARN),
                onGround(RarityFilter.onAverageOnceEvery(9)));
        register(context, OZARK_SPRING_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_SPRING),
                onGround(RarityFilter.onAverageOnceEvery(10)));

        // Adirondack Highlands: glacial tarns, cold streams and fallen timber
        register(context, ADIRONDACK_TARN_PLACED, configured.getOrThrow(NTConfiguredFeatures.BOREAL_TARN),
                onGround(RarityFilter.onAverageOnceEvery(5)));
        // Glacial erratics: huge snow-capped boulders dropped by the ice
        register(context, ADIRONDACK_ERRATIC_PLACED, configured.getOrThrow(NTConfiguredFeatures.GLACIAL_ERRATIC),
                onGround(RarityFilter.onAverageOnceEvery(3)));
        register(context, ADIRONDACK_STREAM_PLACED, configured.getOrThrow(NTConfiguredFeatures.FOREST_STREAM),
                onGround(RarityFilter.onAverageOnceEvery(6)));
        register(context, ADIRONDACK_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_FALLEN_LOG),
                onGround(RarityFilter.onAverageOnceEvery(3)));

        // Mossy boulders scattered over the Appalachian balds
        register(context, APPALACHIAN_BALD_ROCKS_PLACED, configured.getOrThrow(NTConfiguredFeatures.MOSSY_ERRATIC),
                withHeight(onGround(RarityFilter.onAverageOnceEvery(4)), NTPlacementFilter.atOrAbove(APPALACHIAN_TREELINE)));

        // Appalachian Highlands: mountain streams, springs and fallen timber
        register(context, APPALACHIAN_STREAM_PLACED, configured.getOrThrow(NTConfiguredFeatures.FOREST_STREAM),
                onGround(RarityFilter.onAverageOnceEvery(5)));
        register(context, APPALACHIAN_SPRING_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_SPRING),
                onGround(RarityFilter.onAverageOnceEvery(12)));
        register(context, APPALACHIAN_LOG_PLACED, configured.getOrThrow(NTConfiguredFeatures.OZARK_FALLEN_LOG),
                onGround(RarityFilter.onAverageOnceEvery(3)));

        // Rainforest: streams across the forest floor, and vines hung from whatever trees are overhead
        register(context, RAINFOREST_STREAM_PLACED, configured.getOrThrow(NTConfiguredFeatures.FOREST_STREAM),
                onGround(RarityFilter.onAverageOnceEvery(5)));
        register(context, RAINFOREST_VINES_PLACED, configured.getOrThrow(NTConfiguredFeatures.CANOPY_VINES),
                List.of(CountPlacement.of(6), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome()));
        register(context, FOREST_ARCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.FOREST_ARCH),
                onGround(RarityFilter.onAverageOnceEvery(34)));
        register(context, FOREST_ARCH_RARE_PLACED, configured.getOrThrow(NTConfiguredFeatures.FOREST_ARCH),
                onGround(RarityFilter.onAverageOnceEvery(120)));
        register(context, FOREST_APIARY_PLACED, configured.getOrThrow(NTConfiguredFeatures.FOREST_APIARY),
                onGround(RarityFilter.onAverageOnceEvery(10)));
        register(context, FOREST_APIARY_RARE_PLACED, configured.getOrThrow(NTConfiguredFeatures.FOREST_APIARY),
                onGround(RarityFilter.onAverageOnceEvery(45)));

        register(context, BLUEBELL_POND_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBELL_POND),
                onGround(RarityFilter.onAverageOnceEvery(9)));

        register(context, BLUEBELL_RUIN_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBELL_RUIN),
                onGround(RarityFilter.onAverageOnceEvery(40)));

        // No placement rules on purpose: the feature itself walks over every block of the chunk
        register(context, BLUEBELL_FLOOR_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBELL_FLOOR),
                List.of(BiomeFilter.biome()));
    }

    /** Placement for rock bodies: this many attempts per chunk, anywhere between the two heights. */
    private static List<PlacementModifier> geology(int count, int minY, int maxY) {
        return NTPlacedFeatures.commonOrePlacement(count,
                HeightRangePlacement.uniform(VerticalAnchor.absolute(minY), VerticalAnchor.absolute(maxY)));
    }
}
