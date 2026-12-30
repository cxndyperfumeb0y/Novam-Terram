package net.candyperfumeboy.novamterram.worldgen.biome.features.forest;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.clearAndSet;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.dryDirt;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.within;

/**
 * A little winding stream, one or two blocks wide and a few blocks deep, sunk into level ground, with a clay
 * bed and the odd reed on the bank. It ends wherever the ground rises, falls or turns to something other than soil,
 * so the water can never run off.
 */
public class ForestStream extends Feature<NoneFeatureConfiguration> {
    public ForestStream(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int y0 = FeatureUtil.groundY(level, origin.getX(), origin.getZ());   // ground level; the water sits one block lower

        double angle = random.nextDouble() * Math.PI * 2;
        double fx = origin.getX() + 0.5;
        double fz = origin.getZ() + 0.5;
        boolean wide = false;
        Set<BlockPos> water = new HashSet<>();
        List<BlockPos> order = new ArrayList<>();

        int steps = 16 + random.nextInt(14);
        for (int i = 0; i < steps; i++) {
            angle += (random.nextDouble() - 0.5) * 0.7;
            fx += Math.cos(angle);
            fz += Math.sin(angle);
            if (random.nextInt(6) == 0) wide = !wide;
            int x = (int) Math.floor(fx);
            int z = (int) Math.floor(fz);
            List<int[]> here = new ArrayList<>();
            here.add(new int[]{x, z});
            if (wide) {
                here.add(new int[]{x + (int) Math.round(-Math.sin(angle)), z + (int) Math.round(Math.cos(angle))});
            }
            boolean ok = true;
            for (int[] c : here) {
                if (!within(origin, c[0], c[1], 6)) { ok = false; break; }
                int g = FeatureUtil.groundY(level, c[0], c[1]);
                BlockState bed = level.getBlockState(new BlockPos(c[0], y0 - 2, c[1]));
                if (g != y0 || !dryDirt(level, c[0], g, c[1]) || !FeatureUtil.isTerrain(bed)) { ok = false; break; }
            }
            if (!ok) break;
            for (int[] c : here) {
                BlockPos p = new BlockPos(c[0], y0 - 1, c[1]);
                if (water.add(p)) order.add(p);
            }
        }
        if (order.size() < 10) {
            return false;
        }

        // The banks must be as high as the water all round, or it would run off
        for (BlockPos p : order) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos n = p.relative(d);
                if (water.contains(n)) continue;
                if (!within(origin, n.getX(), n.getZ(), 7) || FeatureUtil.groundY(level, n.getX(), n.getZ()) < y0) {
                    return false;
                }
            }
        }

        for (BlockPos p : order) {
            level.setBlock(p, Blocks.WATER.defaultBlockState(), 2);
            level.setBlock(p.below(), Blocks.CLAY.defaultBlockState(), 2);
            clearAndSet(level, p.above(), Blocks.AIR.defaultBlockState());
        }
        FeatureUtil.sealWater(level, order, Blocks.DIRT.defaultBlockState());
        // A few reeds on the bank
        for (BlockPos p : order) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos bank = p.relative(d).above();   // the block above the bank's ground, beside the water
                if (water.contains(p.relative(d)) || random.nextFloat() > 0.08F) continue;
                if (level.getBlockState(bank.below()).is(BlockTags.DIRT) && level.isEmptyBlock(bank)) {
                    level.setBlock(bank, Blocks.SUGAR_CANE.defaultBlockState(), 2);
                    if (random.nextBoolean() && level.isEmptyBlock(bank.above())) {
                        level.setBlock(bank.above(), Blocks.SUGAR_CANE.defaultBlockState(), 2);
                    }
                }
            }
        }
        return true;
    }
}
