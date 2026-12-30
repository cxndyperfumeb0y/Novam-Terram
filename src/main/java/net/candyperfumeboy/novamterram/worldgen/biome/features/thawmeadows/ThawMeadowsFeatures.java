package net.candyperfumeboy.novamterram.worldgen.biome.features.thawmeadows;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onGround;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onSurface;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/**
 * Ground shapes of the Thaw Meadows: the melting patchwork of snow and turf.
 */
public final class ThawMeadowsFeatures {
    private ThawMeadowsFeatures() {}

    public static final ResourceKey<PlacedFeature> M_SPRUCE_PLACED = NTPlacedFeatures.registerKey("newbiome_m_spruce");
    public static final ResourceKey<PlacedFeature> M_BIRCH_PLACED = NTPlacedFeatures.registerKey("newbiome_m_birch");
    public static final ResourceKey<PlacedFeature> M_GRASS_PLACED = NTPlacedFeatures.registerKey("newbiome_m_grass");
    public static final ResourceKey<PlacedFeature> M_FLOWERS_PLACED = NTPlacedFeatures.registerKey("newbiome_m_flowers");
    public static final ResourceKey<PlacedFeature> M_CROCUS_PLACED = NTPlacedFeatures.registerKey("newbiome_m_crocus");
    public static final ResourceKey<PlacedFeature> M_REEDS_PLACED = NTPlacedFeatures.registerKey("newbiome_m_reeds");
    public static final ResourceKey<PlacedFeature> M_POOL_PLACED = NTPlacedFeatures.registerKey("newbiome_m_pool");
    public static final ResourceKey<PlacedFeature> M_TARN_PLACED = NTPlacedFeatures.registerKey("newbiome_m_tarn");
    public static final ResourceKey<PlacedFeature> M_ERRATIC_PLACED = NTPlacedFeatures.registerKey("newbiome_m_erratic");
    public static final ResourceKey<PlacedFeature> M_ICE_PLACED = NTPlacedFeatures.registerKey("newbiome_m_ice");
    public static final ResourceKey<PlacedFeature> M_SNOW_PLACED = NTPlacedFeatures.registerKey("newbiome_m_snow");

    /** Below this the ground is still frozen (snow, spruce); above OPEN_ABOVE it has thawed (birch, bloom); between is the melting edge. */
    public static final double FROZEN_BELOW = -0.55;
    public static final double OPEN_ABOVE = -0.15;

    /** The slow map of frozen and thawed ground, smooth over world coordinates so it lines up across chunks. */
    public static double wave(int x, int z) {
        return Math.sin(x * 0.105 + 1.3) + Math.sin(z * 0.087 + 0.4) + Math.sin((x + z) * 0.063)
                + 0.7 * Math.sin((x - 2 * z) * 0.121);
    }

    /**
     * Drifts of old snow lying in the hollows of the Thaw Meadows while the rest of the ground has melted out.
     * It is made from smooth waves over the world coordinates, so the patches line up across chunk borders,
     * deep in the middle of a drift and thin at its edge. Flowers and shrubs are never covered.
     */
    public static class Snow extends Feature<NoneFeatureConfiguration> {
        public Snow(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            ChunkPos chunk = new ChunkPos(context.origin());
            boolean any = false;

            for (int dx = 0; dx < 16; dx++) {
                for (int dz = 0; dz < 16; dz++) {
                    int x = chunk.getMinBlockX() + dx;
                    int z = chunk.getMinBlockZ() + dz;
                    double wave = wave(x, z);
                    if (wave > -0.55) {
                        continue;   // melted out: most of the meadow is bare turf
                    }
                    // old snow lies one layer deep, never stacked; the fringe of a drift is broken up
                    if (wave > -0.95 && random.nextFloat() > 0.7F) {
                        continue;
                    }
                    int layers = 1;
                    BlockPos ground = new BlockPos(x, FeatureUtil.groundY(level, x, z) - 1, z);
                    BlockPos at = ground.above();
                    if (!level.getBiome(at).is(NTBiomes.THAW_MEADOWS)) {
                        continue;
                    }
                    BlockState below = level.getBlockState(ground);
                    if (!below.is(Blocks.GRASS_BLOCK) && !below.is(Blocks.DIRT) && !below.is(Blocks.COARSE_DIRT)) {
                        continue;
                    }
                    if (!level.isEmptyBlock(at)) {
                        continue;   // a flower or shrub stands here: leave it uncovered
                    }
                    level.setBlock(at, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, layers), 2);
                    if (below.hasProperty(BlockStateProperties.SNOWY)) {
                        level.setBlock(ground, below.setValue(BlockStateProperties.SNOWY, true), 2);
                    }
                    any = true;
                }
            }
            return any;
        }
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        gate("trees", context, M_SPRUCE_PLACED, configured.getOrThrow(TreeFeatures.SPRUCE), spaced(RarityFilter.onAverageOnceEvery(3)));
        gate("trees", context, M_BIRCH_PLACED, configured.getOrThrow(NTConfiguredFeatures.KRUMMHOLZ_BIRCH_KEY), spaced(RarityFilter.onAverageOnceEvery(5)));
        gate("plants", context, M_GRASS_PLACED, configured.getOrThrow(VegetationFeatures.PATCH_GRASS), onSurface(CountPlacement.of(2)));
        gate("plants", context, M_FLOWERS_PLACED, configured.getOrThrow(NTConfiguredFeatures.THAW_FLOWERS_KEY), onGround(RarityFilter.onAverageOnceEvery(2)));
        gate("plants", context, M_CROCUS_PLACED, configured.getOrThrow(NTConfiguredFeatures.THAW_CROCUS_KEY), onGround(RarityFilter.onAverageOnceEvery(3)));
        gate("plants", context, M_REEDS_PLACED, configured.getOrThrow(NTConfiguredFeatures.FROSTED_REEDS_CONFIGURED), onSurface(RarityFilter.onAverageOnceEvery(2)));
        gate("terrain", context, M_POOL_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUE_POOL), onGround(RarityFilter.onAverageOnceEvery(4)));
        gate("terrain", context, M_TARN_PLACED, configured.getOrThrow(NTConfiguredFeatures.BOREAL_TARN), onGround(RarityFilter.onAverageOnceEvery(6)));
        gate("terrain", context, M_ERRATIC_PLACED, configured.getOrThrow(NTConfiguredFeatures.GLACIAL_ERRATIC), onGround(RarityFilter.onAverageOnceEvery(5)));
        gate("terrain", context, M_ICE_PLACED, configured.getOrThrow(NTConfiguredFeatures.MUSKEG_ICE_PATCH), onSurface(CountPlacement.of(2)));
        gate("terrain", context, M_SNOW_PLACED, configured.getOrThrow(NTConfiguredFeatures.MUSKEG_SNOW_PATCH), onGround(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.gate(null);
    }
}
