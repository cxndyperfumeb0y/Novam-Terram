package net.candyperfumeboy.novamterram.worldgen.biome.features.larchmuskeg;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.gate;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/**
 * Ground shapes of the Larch Muskeg: the peat hummocks that stand out of its flat, wet floor.
 * (Its trees are LarchTree; its fallen logs are SilverbirchTaigaFeatures.FallenLog with a larch log.)
 */
public final class LarchMuskegFeatures {
    private LarchMuskegFeatures() {}

    public static final ResourceKey<PlacedFeature> MUSKEG_BLACK_PLACED = NTPlacedFeatures.registerKey("muskeg_black_spruce_placed");

    /**
     * A bog hummock: a low round mound of peat under a skin of moss, about 4 to 7 blocks across and one block high (the bog stays walkable),
     * sometimes with cotton grass or a sundew on top. The Muskeg is flat and wet, so the mounds are its relief.
     */
    public static class Hummock extends Feature<NoneFeatureConfiguration> {
        public Hummock(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();

            double radius = 1.8 + random.nextDouble() * 1.6;
            int rise = 1;   // never more than one block high, so a hummock is a step, not a wall
            int reach = (int) Math.ceil(radius) + 1;
            BlockState peat = NTBlocks.PEAT.get().defaultBlockState();
            BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
            int placed = 0;

            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    double wobble = 1.0 + 0.2 * Math.sin((origin.getX() + dx) * 1.1 + (origin.getZ() + dz) * 0.7);
                    double d = Math.sqrt(dx * dx + dz * dz) / (radius * wobble);
                    if (d > 1.0) {
                        continue;
                    }
                    int x = origin.getX() + dx;
                    int z = origin.getZ() + dz;
                    int ground = FeatureUtil.groundY(level, x, z) - 1;
                    BlockPos groundPos = new BlockPos(x, ground, z);
                    if (!FeatureUtil.isTerrain(level.getBlockState(groundPos)) && !level.getBlockState(groundPos).is(NTBlocks.PEAT.get())) {
                        continue;
                    }
                    if (!level.getFluidState(groundPos.above()).isEmpty()) {
                        continue;
                    }
                    int height = (int) Math.round((1.0 - d * d) * rise + random.nextDouble() * 0.4);
                    level.setBlock(groundPos, height == 0 ? moss : peat, 2);
                    for (int h = 1; h <= height; h++) {
                        level.setBlock(groundPos.above(h), h == height ? moss : peat, 2);
                    }
                    BlockPos top = groundPos.above(height + 1);
                    if (level.getBlockState(top).canBeReplaced() && level.getFluidState(top).isEmpty()) {
                        level.setBlock(top, Blocks.AIR.defaultBlockState(), 2);
                        float roll = random.nextFloat();
                        if (roll < 0.22F) {
                            level.setBlock(top, NTBlocks.COTTON_GRASS.get().defaultBlockState(), 2);
                        } else if (roll < 0.34F) {
                            level.setBlock(top, NTBlocks.SUNDEW.get().defaultBlockState(), 2);
                        }
                    }
                    placed++;
                }
            }
            return placed > 0;
        }
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        // Larch Muskeg: a few stunted black spruces among the larches
        gate("trees", context, MUSKEG_BLACK_PLACED, configured.getOrThrow(NTConfiguredFeatures.BLACK_SPRUCE_KEY),
                spaced(RarityFilter.onAverageOnceEvery(12)));
    }
}
