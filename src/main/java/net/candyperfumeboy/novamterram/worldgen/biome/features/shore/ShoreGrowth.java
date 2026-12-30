package net.candyperfumeboy.novamterram.worldgen.biome.features.shore;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.custom.CattailBlock;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.List;

/**
 * Update 148: more shoreline vegetation.
 * Water reeds: cattails standing in one block of shallow water, so a biome can have them in the water as well as on the bank
 * (the bank stands are the ShoreReeds feature). Each biome gets its own mix: thick in swamps, sparse along rivers.
 * Beach grass: a rare tuft of dune grass on beach sand.
 */
public final class ShoreGrowth {
    private ShoreGrowth() {}

    /** Cattails in water one block deep: tries a couple of dozen spots round the origin and plants where open water over a soft floor has air above. */
    public static class WaterReeds extends Feature<NoneFeatureConfiguration> {
        public WaterReeds() {
            super(NoneFeatureConfiguration.CODEC);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();
            BlockState reed = NTBlocks.CATTAIL.get().defaultBlockState().setValue(CattailBlock.WATERLOGGED, true);
            int planted = 0;
            for (int i = 0; i < 24; i++) {
                int x = origin.getX() + random.nextInt(9) - 4;
                int z = origin.getZ() + random.nextInt(9) - 4;
                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1;   // the top water block
                BlockPos water = new BlockPos(x, top, z);
                if (!level.getBlockState(water).is(Blocks.WATER) || !level.getBlockState(water.above()).isAir()
                        || !level.getBlockState(water.above(2)).isAir()) {
                    continue;
                }
                BlockState floor = level.getBlockState(water.below());
                if (!(floor.is(BlockTags.DIRT) || floor.is(BlockTags.SAND) || floor.is(Blocks.GRAVEL) || floor.is(Blocks.CLAY) || floor.is(Blocks.MUD))) {
                    continue;
                }
                if (!level.getFluidState(water).isSource()) {
                    continue;
                }
                DoublePlantBlock.placeAt(level, reed, water, 2);
                planted++;
            }
            return planted > 0;
        }
    }

    /** The in-water cattail feature, for biomes that want it beside their own placement. */
    public static ResourceKey<ConfiguredFeature<?, ?>> waterReedsKey() {
        return reedConfigured();
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> reedConfigured() {
        return NTConfiguredFeatures.registerKey("water_reeds");
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> grassConfigured() {
        return NTConfiguredFeatures.registerKey("beach_grass");
    }

    private static ResourceKey<PlacedFeature> reedPlaced(String biome) {
        return NTPlacedFeatures.registerKey("water_reeds_" + biome + "_placed");
    }

    private static ResourceKey<PlacedFeature> grassPlaced() {
        return NTPlacedFeatures.registerKey("beach_grass_placed");
    }

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        NTConfiguredFeatures.register(context, reedConfigured(), NTFeatures.WATER_REEDS.get(), NoneFeatureConfiguration.INSTANCE);
        BlockState grass = NTBlocks.BEACH_GRASS.get().defaultBlockState();
        NTConfiguredFeatures.register(context, grassConfigured(), Feature.RANDOM_PATCH, FeatureUtils.simpleRandomPatchConfiguration(7,
                PlacementUtils.filtered(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(grass)),
                        BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE, BlockPredicate.wouldSurvive(grass, BlockPos.ZERO)))));
    }

    private static final String[] REED_BIOMES = {"swamp", "mangrove_swamp", "river"};
    private static final int[] REED_RARITY = {2, 3, 5};

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("plants");
        for (int i = 0; i < REED_BIOMES.length; i++) {
            NTPlacedFeatures.register(context, reedPlaced(REED_BIOMES[i]), c.getOrThrow(reedConfigured()), List.<PlacementModifier>of(
                    RarityFilter.onAverageOnceEvery(REED_RARITY[i]), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));
        }
        // rare: one tuft patch every few chunks of beach
        NTPlacedFeatures.register(context, grassPlaced(), c.getOrThrow(grassConfigured()), List.<PlacementModifier>of(
                RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));
        NTPlacedFeatures.gate(null);
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> b = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> f = context.lookup(Registries.PLACED_FEATURE);
        List<ResourceKey<Biome>> biomes = List.of(Biomes.SWAMP, Biomes.MANGROVE_SWAMP, Biomes.RIVER);
        for (int i = 0; i < REED_BIOMES.length; i++) {
            context.register(NTBiomeModifiers.registerKey("water_reeds_" + REED_BIOMES[i]), new BiomeModifiers.AddFeaturesBiomeModifier(
                    HolderSet.direct(b.getOrThrow(biomes.get(i))), HolderSet.direct(f.getOrThrow(reedPlaced(REED_BIOMES[i]))),
                    GenerationStep.Decoration.VEGETAL_DECORATION));
        }
        context.register(NTBiomeModifiers.registerKey("beach_grass"), new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(b.getOrThrow(Biomes.BEACH)), HolderSet.direct(f.getOrThrow(grassPlaced())),
                GenerationStep.Decoration.VEGETAL_DECORATION));
    }
}
