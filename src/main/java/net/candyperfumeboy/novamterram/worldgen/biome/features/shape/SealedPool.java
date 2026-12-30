package net.candyperfumeboy.novamterram.worldgen.biome.features.shape;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.DeltaFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * A small shallow pool sunk into level ground, in place of the vanilla delta feature (which can leave water
 * running down slopes). It is only dug where the ground is flat all round and dry, the floor and banks use
 * the config's rim block, and every open side is walled in afterwards, so no water can ever escape.
 * Uses {@link DeltaFeatureConfiguration}: contents = the fluid, rim = floor/bank block, size = radius.
 */
public class SealedPool extends Feature<DeltaFeatureConfiguration> {
    public SealedPool(Codec<DeltaFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<DeltaFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        DeltaFeatureConfiguration config = context.config();
        BlockPos origin = context.origin();

        double radiusX = Math.max(2, config.size().sample(random)) + random.nextDouble();
        double radiusZ = Math.max(2, config.size().sample(random)) + random.nextDouble();
        int reach = (int) Math.ceil(Math.max(radiusX, radiusZ)) + 2;

        // The water level is the top of the ground at the centre, and the ground round the pool must match it
        int surface = FeatureUtil.groundY(level, origin.getX(), origin.getZ()) - 1;
        BlockPos centre = new BlockPos(origin.getX(), surface, origin.getZ());
        if (!FeatureUtil.isTerrain(level.getBlockState(centre)) || !level.getFluidState(centre.above()).isEmpty()) return false;

        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double dist = Math.sqrt(FeatureUtil.sq(dx / (radiusX + 1.5)) + FeatureUtil.sq(dz / (radiusZ + 1.5)));
                if (dist > 1.0) continue;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int gy = FeatureUtil.groundY(level, x, z) - 1;
                if (Math.abs(gy - surface) > 1) return false;
                BlockPos ground = new BlockPos(x, gy, z);
                if (!FeatureUtil.isTerrain(level.getBlockState(ground))) return false;
                if (!level.getFluidState(ground.above()).isEmpty()) return false;
                if (!FeatureUtil.isTerrain(level.getBlockState(new BlockPos(x, surface - 3, z)))) return false;
            }
        }

        BlockState water = config.contents();
        BlockState rim = config.rim();
        BlockState air = Blocks.AIR.defaultBlockState();
        List<BlockPos> wet = new ArrayList<>();

        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double wobble = 1.0 + 0.15 * Math.sin((origin.getX() + dx) * 0.9 + (origin.getZ() + dz) * 0.7);
                double dist = Math.sqrt(FeatureUtil.sq(dx / radiusX) + FeatureUtil.sq(dz / radiusZ)) * wobble;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int gy = FeatureUtil.groundY(level, x, z) - 1;
                if (dist <= 1.0) {
                    if (gy != surface && gy != surface - 1) continue;
                    int floorY = surface - (dist < 0.5 ? 2 : 1);
                    for (int y = surface + 3; y > surface; y--) {
                        BlockPos up = new BlockPos(x, y, z);
                        BlockState st = level.getBlockState(up);
                        if (FeatureUtil.canReplace(st) && st.getFluidState().isEmpty()) level.setBlock(up, air, 2);
                    }
                    for (int y = surface; y > floorY; y--) {
                        BlockPos w = new BlockPos(x, y, z);
                        level.setBlock(w, water, 2);
                        wet.add(w);
                    }
                    level.setBlock(new BlockPos(x, floorY, z), rim, 2);
                } else if (dist <= 1.35 && gy == surface && FeatureUtil.isTerrain(level.getBlockState(new BlockPos(x, gy, z)))) {
                    level.setBlock(new BlockPos(x, gy, z), rim, 2);   // a bank of the rim block
                }
            }
        }
        FeatureUtil.sealWater(level, wet, rim);
        return wet.size() >= 6;
    }

}
