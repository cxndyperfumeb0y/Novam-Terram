package net.candyperfumeboy.novamterram.worldgen.biome.features.autumnaltaiga;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Extra scenery for the Autumnal Taiga. */
public final class AutumnalTaigaFeatures {
    private AutumnalTaigaFeatures() {}

    /**
     * A small still pond (a "tarn"): an irregular oval of water, one or two blocks deep, ringed with coarse dirt
     * and drifts of fallen leaves. Only placed on fairly level, natural ground.
     */
    public static class Tarn extends Feature<NoneFeatureConfiguration> {
        /** Boreal tarns (Adirondacks): bigger, gravel and stone banks, shore ice and no fallen leaves. */
        private final boolean boreal;

        public Tarn(Codec<NoneFeatureConfiguration> codec) {
            this(codec, false);
        }

        public Tarn(Codec<NoneFeatureConfiguration> codec, boolean boreal) {
            super(codec);
            this.boreal = boreal;
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();

            double radiusX = (boreal ? 4.5 : 3.0) + random.nextDouble() * (boreal ? 4.5 : 2.5);
            double radiusZ = (boreal ? 4.5 : 3.0) + random.nextDouble() * (boreal ? 4.5 : 2.5);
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
            BlockState gravel = Blocks.GRAVEL.defaultBlockState();
            BlockState stone = Blocks.STONE.defaultBlockState();
            BlockState ice = Blocks.ICE.defaultBlockState();
            int placed = 0;
            java.util.List<BlockPos> wet = new java.util.ArrayList<>();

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
                            // boreal tarns freeze over at the edges and stay open water in the middle
                            level.setBlock(new BlockPos(x, y, z), boreal && y == surface && dist > 0.72 ? ice : water, 2);
                            wet.add(new BlockPos(x, y, z));
                        }
                        if (boreal) {
                            level.setBlock(floor, dist < 0.55 ? gravel : (random.nextInt(3) == 0 ? stone : gravel), 2);
                        } else {
                            level.setBlock(floor, dist < 0.55 ? mud : coarse, 2);
                        }
                        placed++;
                    } else if (dist <= (boreal ? 1.6 : 1.45)) {
                        // bank: coarse dirt, then fallen leaves on top of most of it
                        BlockPos ground = new BlockPos(x, gy, z);
                        if (!FeatureUtil.isTerrain(level.getBlockState(ground))) continue;
                        if (Math.abs(gy - surface) > 1) continue;
                        if (!level.getFluidState(ground.above()).isEmpty()) continue;
                        if (boreal) {
                            // a bare rim of cobble, gravel and stone, with a dusting of snow
                            float pick = random.nextFloat();
                            level.setBlock(ground, pick < 0.45F ? gravel : (pick < 0.75F ? stone : Blocks.MOSSY_COBBLESTONE.defaultBlockState()), 2);
                            BlockPos top = ground.above();
                            if (level.isEmptyBlock(top) && random.nextFloat() < 0.35F) level.setBlock(top, Blocks.SNOW.defaultBlockState(), 2);
                            continue;
                        }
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
            // Wall in the water so it can never run off a lower bank
            FeatureUtil.sealWater(level, wet, boreal ? stone : coarse);
            return placed > 8;
        }
    }
}
