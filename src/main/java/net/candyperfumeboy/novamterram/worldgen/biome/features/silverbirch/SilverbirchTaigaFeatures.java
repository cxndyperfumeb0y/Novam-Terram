package net.candyperfumeboy.novamterram.worldgen.biome.features.silverbirch;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onGround;
import static net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures.onSurface;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/**
 * Ground shapes of the Silverbirch Taiga: fallen logs lying in the snow. (The silver birches themselves are
 * SilverbirchTree.) The Larch Muskeg uses the same log with larch wood.
 */
public final class SilverbirchTaigaFeatures {
    private SilverbirchTaigaFeatures() {}

    public static final ResourceKey<PlacedFeature> SB_BLACK_PLACED = NTPlacedFeatures.registerKey("sb_black_spruce_placed");
    public static final ResourceKey<PlacedFeature> SB_SNAG_PLACED = NTPlacedFeatures.registerKey("sb_snag_placed");
    public static final ResourceKey<PlacedFeature> SB_BERRY_PLACED = NTPlacedFeatures.registerKey("sb_berry_placed");
    public static final ResourceKey<PlacedFeature> SB_CHANTERELLE_PLACED = NTPlacedFeatures.registerKey("sb_chanterelle_placed");
    public static final ResourceKey<PlacedFeature> SB_HUCKLEBERRY_PLACED = NTPlacedFeatures.registerKey("sb_huckleberry_placed");
    public static final ResourceKey<PlacedFeature> SB_MUSHROOM_PLACED = NTPlacedFeatures.registerKey("sb_mushroom_placed");
    public static final ResourceKey<PlacedFeature> SB_MOSS_PLACED = NTPlacedFeatures.registerKey("sb_moss_placed");
    public static final ResourceKey<PlacedFeature> SB_STUMP_PLACED = NTPlacedFeatures.registerKey("sb_stump_placed");
    public static final ResourceKey<PlacedFeature> SB_ERRATIC_PLACED = NTPlacedFeatures.registerKey("sb_erratic_placed");

    /**
     * A fallen trunk lying along the ground (3 to 7 blocks), in whatever log the config names, with a skin of old
     * snow on top of some of it. Used for the white birch logs of the Silverbirch Taiga and the larch logs of the Muskeg.
     */
    public static class FallenLog extends Feature<BlockStateConfiguration> {
        private final boolean snow;

        public FallenLog(Codec<BlockStateConfiguration> codec) {
            this(codec, true);
        }

        /** snow = false gives a bare log (for warm biomes). */
        public FallenLog(Codec<BlockStateConfiguration> codec, boolean snow) {
            super(codec);
            this.snow = snow;
        }

        @Override
        public boolean place(FeaturePlaceContext<BlockStateConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();
            Direction dir = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
            BlockState log = context.config().state.setValue(RotatedPillarBlock.AXIS, dir.getAxis());
            int length = 3 + random.nextInt(5);

            BlockPos[] spots = new BlockPos[length];
            int count = 0;
            int lastY = Integer.MIN_VALUE;
            for (int i = 0; i < length; i++) {
                int x = origin.getX() + dir.getStepX() * i;
                int z = origin.getZ() + dir.getStepZ() * i;
                int gy = FeatureUtil.groundY(level, x, z);
                BlockPos ground = new BlockPos(x, gy - 1, z);
                if (!FeatureUtil.isTerrain(level.getBlockState(ground)) && !level.getBlockState(ground).is(NTBlocks.PEAT.get())) break;
                if (!level.getFluidState(ground.above()).isEmpty()) break;
                if (lastY != Integer.MIN_VALUE && Math.abs(gy - lastY) > 1) break;
                BlockPos spot = new BlockPos(x, gy, z);
                if (!FeatureUtil.canReplace(level.getBlockState(spot))) break;
                spots[count++] = spot;
                lastY = gy;
            }
            if (count < 3) {
                return false;
            }
            for (int i = 0; i < count; i++) {
                level.setBlock(spots[i], log, 2);
                BlockPos top = spots[i].above();
                if (snow && random.nextFloat() < 0.4F && level.isEmptyBlock(top)) {
                    level.setBlock(top, Blocks.SNOW.defaultBlockState(), 2);
                }
            }
            return true;
        }
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        gate("trees", context, SB_BLACK_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLACK_SPRUCE_KEY),
                spaced(NoiseBasedCountPlacement.of(2, 45.0D, 0.5D)));   // small stands of black spruce among the birches
        gate("trees", context, SB_SNAG_PLACED, configured.getOrThrow(NTConfiguredFeatures.TAIGA_SNAG_KEY),
                spaced(RarityFilter.onAverageOnceEvery(8)));
        gate("plants", context, SB_BERRY_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLUEBERRY_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(3)));
        gate("plants", context, SB_CHANTERELLE_PLACED, configured.getOrThrow(NTConfiguredFeatures.CHANTERELLE_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(5)));
        gate("plants", context, SB_HUCKLEBERRY_PLACED, configured.getOrThrow(NTConfiguredFeatures.HUCKLEBERRY_PATCH),
                onSurface(RarityFilter.onAverageOnceEvery(4)));
        gate("plants", context, SB_MUSHROOM_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLACKWOOD_MUSHROOMS_KEY),
                onSurface(RarityFilter.onAverageOnceEvery(4)));
        gate("landforms", context, SB_MOSS_PLACED, configured.getOrThrow(NTConfiguredFeatures.SHORE_MOSS_KEY),
                onGround(CountPlacement.of(3)));
        gate("landforms", context, SB_STUMP_PLACED, configured.getOrThrow(NTConfiguredFeatures.HOLLOW_STUMP_KEY),
                onGround(RarityFilter.onAverageOnceEvery(9)));
        gate("landforms", context, SB_ERRATIC_PLACED, configured.getOrThrow(NTConfiguredFeatures.MOSSY_ERRATIC),
                onGround(RarityFilter.onAverageOnceEvery(20)));
    }
}
