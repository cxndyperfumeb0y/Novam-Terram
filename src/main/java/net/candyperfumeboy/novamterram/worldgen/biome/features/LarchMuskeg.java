package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Ground shapes of the Larch Muskeg: the peat hummocks that stand out of its flat, wet floor.
 * (Its trees are LarchTree; its fallen logs are SilverbirchTaiga.FallenLog with a larch log.)
 */
public final class LarchMuskeg {
    private LarchMuskeg() {}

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
}
