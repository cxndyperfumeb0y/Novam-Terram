package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Extra scenery for the Autumnal Taiga. */
public final class AutumnalFeatures {
    private AutumnalFeatures() {}

    /**
     * A small still pond (a "tarn"): an irregular oval of water, one or two blocks deep, ringed with coarse dirt
     * and drifts of fallen leaves. Only placed on fairly level, natural ground.
     */
    public static class Tarn extends Feature<NoneFeatureConfiguration> {
        public Tarn(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();

            double radiusX = 3.0 + random.nextDouble() * 2.5;
            double radiusZ = 3.0 + random.nextDouble() * 2.5;
            int reach = (int) Math.ceil(Math.max(radiusX, radiusZ)) + 2;

            // The water level is the ground level at the centre. The ground must be level and dry all round.
            int surface = FeatureUtil.groundY(level, origin.getX(), origin.getZ()) - 1;
            for (int dx = -reach; dx <= reach; dx += reach) {
                for (int dz = -reach; dz <= reach; dz += reach) {
                    int gy = FeatureUtil.groundY(level, origin.getX() + dx, origin.getZ() + dz) - 1;
                    if (Math.abs(gy - surface) > 2) return false;
                    if (!level.getFluidState(new BlockPos(origin.getX() + dx, gy + 1, origin.getZ() + dz)).isEmpty()) return false;
                }
            }
            if (!FeatureUtil.isTerrain(level.getBlockState(new BlockPos(origin.getX(), surface, origin.getZ())))) return false;
            if (!level.getFluidState(new BlockPos(origin.getX(), surface + 1, origin.getZ())).isEmpty()) return false;

            BlockState water = Blocks.WATER.defaultBlockState();
            BlockState air = Blocks.AIR.defaultBlockState();
            BlockState mud = Blocks.MUD.defaultBlockState();
            BlockState coarse = Blocks.COARSE_DIRT.defaultBlockState();
            int placed = 0;

            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    double nx = dx / radiusX;
                    double nz = dz / radiusZ;
                    // wobble the edge a little so the outline is not a perfect oval
                    double wobble = 1.0 + 0.18 * Math.sin((origin.getX() + dx) * 0.9 + (origin.getZ() + dz) * 0.6);
                    double dist = Math.sqrt(nx * nx + nz * nz) * wobble;
                    int x = origin.getX() + dx;
                    int z = origin.getZ() + dz;
                    int gy = FeatureUtil.groundY(level, x, z) - 1;

                    if (dist <= 1.0) {
                        // pond: carve down from the water level, clear anything above
                        BlockPos floor = new BlockPos(x, surface - (dist < 0.55 ? 2 : 1), z);
                        if (!FeatureUtil.isTerrain(level.getBlockState(new BlockPos(x, gy, z)))) continue;
                        for (int y = surface + 3; y > surface; y--) {
                            BlockPos up = new BlockPos(x, y, z);
                            if (level.isEmptyBlock(up) || FeatureUtil.canReplace(level.getBlockState(up))) {
                                level.setBlock(up, air, 2);
                            }
                        }
                        for (int y = surface; y > floor.getY(); y--) {
                            level.setBlock(new BlockPos(x, y, z), water, 2);
                        }
                        level.setBlock(floor, dist < 0.55 ? mud : coarse, 2);
                        placed++;
                    } else if (dist <= 1.45) {
                        // bank: coarse dirt, then fallen leaves on top of most of it
                        BlockPos ground = new BlockPos(x, gy, z);
                        if (!FeatureUtil.isTerrain(level.getBlockState(ground))) continue;
                        if (Math.abs(gy - surface) > 1) continue;
                        if (!level.getFluidState(ground.above()).isEmpty()) continue;
                        if (random.nextFloat() < 0.6F) level.setBlock(ground, coarse, 2);
                        BlockPos above = ground.above();
                        if (level.isEmptyBlock(above) && random.nextFloat() < 0.65F) {
                            level.setBlock(above, (random.nextInt(3) == 0
                                    ? NTBlocks.YELLOW_AUTUMNAL_LEAF_CARPET : NTBlocks.ORANGE_AUTUMNAL_LEAF_CARPET)
                                    .get().defaultBlockState(), 2);
                        }
                    }
                }
            }
            return placed > 8;
        }
    }
}
