package net.candyperfumeboy.novamterram.worldgen.biome.features.landmark;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.SpireConfiguration;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import java.util.ArrayList;
import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.landmark.LandmarkGround.surface;

/**
 * A narrow winding crack in the ground, deepest in the middle. Min and max height are its depth. It checks the whole
 * path first and gives up if it would touch water, lava or a cave, so it never floods or leaks.
 */
public class Cleft extends Feature<SpireConfiguration> {
    public Cleft(Codec<SpireConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<SpireConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        SpireConfiguration config = context.config();
        BlockPos origin = context.origin();

        int baseY = surface(level, origin.getX(), origin.getZ());
        if (baseY == Integer.MIN_VALUE) {
            return false;
        }
        boolean alongX = random.nextBoolean();
        int half = 7 + random.nextInt(6);
        int depthMax = FeatureUtil.between(random, config.minHeight(), config.maxHeight());
        double phase = random.nextDouble() * 6.28;
        double widthPhase = random.nextDouble() * 6.28;

        List<BlockPos> cells = new ArrayList<>();
        List<Integer> depths = new ArrayList<>();
        for (int u = -half; u <= half; u++) {
            double t = Math.abs(u) / (double) half;
            int depth = Math.max(2, (int) Math.round(depthMax * (1.0 - Math.pow(t, 1.6))));
            int sideways = (int) Math.round(3.0 * Math.sin(u * 0.25 + phase));
            int width = Math.sin(u * 0.5 + widthPhase) > 0.4 ? 3 : 2;
            for (int w = 0; w < width; w++) {
                int x = origin.getX() + (alongX ? u : sideways + w);
                int z = origin.getZ() + (alongX ? sideways + w : u);
                int ground = surface(level, x, z);
                if (ground == Integer.MIN_VALUE || Math.abs(ground - baseY) > 3) {
                    return false;
                }
                cells.add(new BlockPos(x, ground, z));
                depths.add(depth);
            }
        }

        // Look before cutting: nothing wet or hollow beside or under the path
        for (int i = 0; i < cells.size(); i++) {
            BlockPos cell = cells.get(i);
            int depth = depths.get(i);
            for (int k = 1; k <= depth + 1; k++) {
                BlockPos probe = cell.below(k);
                if (!level.getBlockState(probe).getFluidState().isEmpty() || level.getBlockState(probe).isAir()) {
                    return false;
                }
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    BlockPos side = probe.relative(d);
                    if (!level.getBlockState(side).getFluidState().isEmpty()) {
                        return false;
                    }
                }
            }
        }

        for (int i = 0; i < cells.size(); i++) {
            BlockPos cell = cells.get(i);
            int depth = depths.get(i);
            for (int k = 0; k < depth; k++) {
                level.setBlock(cell.below(k), Blocks.AIR.defaultBlockState(), 2);
            }
            BlockPos floor = cell.below(depth);
            level.setBlock(floor, config.body().getState(random, floor), 2);
            // no plant left hanging over the edge
            BlockPos above = cell.above();
            if (!level.getBlockState(above).isAir() && level.getBlockState(above).canBeReplaced()) {
                level.setBlock(above, Blocks.AIR.defaultBlockState(), 2);
            }
        }
        return true;
    }
}
