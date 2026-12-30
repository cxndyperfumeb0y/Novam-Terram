package net.candyperfumeboy.novamterram.worldgen.biome.features.saffrongrove;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Extra scenery for the Saffron Grove. */
public final class SaffronGroveFeatures {
    private SaffronGroveFeatures() {}

    /**
     * A small oasis: a round pool, one or two blocks deep, with a sandy and clay bed, banks of saffron moss and
     * gravel, and reeds (sugar cane) at the water's edge. Only on fairly level, natural ground.
     */
    public static class Oasis extends Feature<NoneFeatureConfiguration> {
        public Oasis(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();

            double radius = 3.2 + random.nextDouble() * 2.3;
            int reach = (int) Math.ceil(radius) + 3;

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
            BlockState sand = Blocks.SAND.defaultBlockState();
            BlockState clay = Blocks.CLAY.defaultBlockState();
            BlockState moss = NTBlocks.SAFFRON_MOSS.get().defaultBlockState();
            BlockState gravel = Blocks.GRAVEL.defaultBlockState();
            int placed = 0;
            java.util.List<BlockPos> wet = new java.util.ArrayList<>();

            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    double wobble = 1.0 + 0.15 * Math.sin((origin.getX() + dx) * 0.8 + (origin.getZ() + dz) * 0.7);
                    double dist = Math.sqrt(dx * dx + dz * dz) / radius * wobble;
                    int x = origin.getX() + dx;
                    int z = origin.getZ() + dz;
                    int gy = FeatureUtil.groundY(level, x, z) - 1;

                    if (dist <= 1.0) {
                        BlockPos floor = new BlockPos(x, surface - (dist < 0.6 ? 2 : 1), z);
                        if (!FeatureUtil.isTerrain(level.getBlockState(new BlockPos(x, gy, z)))) continue;
                        for (int y = surface + 4; y > surface; y--) {
                            BlockPos up = new BlockPos(x, y, z);
                            if (level.isEmptyBlock(up) || FeatureUtil.canReplace(level.getBlockState(up))) {
                                level.setBlock(up, air, 2);
                            }
                        }
                        for (int y = surface; y > floor.getY(); y--) {
                            level.setBlock(new BlockPos(x, y, z), water, 2);
                            wet.add(new BlockPos(x, y, z));
                        }
                        level.setBlock(floor, dist < 0.6 ? clay : sand, 2);
                        placed++;
                    } else if (dist <= 1.5) {
                        BlockPos ground = new BlockPos(x, gy, z);
                        if (!FeatureUtil.isTerrain(level.getBlockState(ground))) continue;
                        if (Math.abs(gy - surface) > 1) continue;
                        if (!level.getFluidState(ground.above()).isEmpty()) continue;
                        float roll = random.nextFloat();
                        if (roll < 0.5F) level.setBlock(ground, moss, 2);
                        else if (roll < 0.7F) level.setBlock(ground, gravel, 2);
                    }
                }
            }
            if (placed <= 8) return false;
            FeatureUtil.sealWater(level, wet, sand);   // no water can run off a lower bank

            // reeds along the edge: only where the cane can stand beside water
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    if (random.nextFloat() > 0.22F) continue;
                    BlockPos ground = new BlockPos(origin.getX() + dx, FeatureUtil.groundY(level, origin.getX() + dx, origin.getZ() + dz) - 1, origin.getZ() + dz);
                    BlockState below = level.getBlockState(ground);
                    if (!below.is(Blocks.SAND) && !below.is(NTBlocks.SAFFRON_MOSS.get()) && !below.is(Blocks.GRAVEL) && !below.is(Blocks.GRASS_BLOCK)) continue;
                    boolean nextToWater = false;
                    for (Direction d : Direction.Plane.HORIZONTAL) {
                        if (level.getFluidState(ground.relative(d)).is(net.minecraft.tags.FluidTags.WATER)) nextToWater = true;
                    }
                    if (!nextToWater) continue;
                    int height = 1 + random.nextInt(3);
                    for (int h = 1; h <= height; h++) {
                        BlockPos cane = ground.above(h);
                        if (!level.isEmptyBlock(cane)) break;
                        level.setBlock(cane, Blocks.SUGAR_CANE.defaultBlockState(), 2);
                    }
                }
            }
            return true;
        }
    }
}
