package net.candyperfumeboy.novamterram.worldgen.biome.features.shape;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A boiling hot spring: a round pool level with the ground, an olivine sand and basalt rim, a floor of
 * magma and basalt with the odd bubble column, and lava sealed away underneath.
 * <p>
 * It checks the ground all the way round first, so it is never dug half into a hillside or left
 * hanging over a drop, and the rim is built down to solid ground.
 */
public class PeridotSpring extends Feature<NoneFeatureConfiguration> {
    private static final int DEPTH = 4;

    public PeridotSpring(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    /** The pool is a rounded blob, not a perfect circle. */
    private static double radiusAt(double angle, double base, float phaseA, float phaseB) {
        return base * (1.0 + 0.12 * Math.sin(3 * angle + phaseA) + 0.08 * Math.sin(5 * angle + phaseB));
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos pos = context.origin();
        RandomSource random = context.random();

        BlockState below = level.getBlockState(pos.below());
        if (!FeatureUtil.isTerrain(below)) {
            return false;
        }

        double baseRadius = 5 + random.nextInt(3);
        float phaseA = random.nextFloat() * Mth.TWO_PI;
        float phaseB = random.nextFloat() * Mth.TWO_PI;
        int surface = pos.getY() - 1;   // the pool is level with the ground it sits in

        // 1. Look all the way round the rim: no big drops or climbs, no water
        for (int i = 0; i < 16; i++) {
            double angle = Mth.TWO_PI * i / 16;
            double r = radiusAt(angle, baseRadius, phaseA, phaseB) + 1;
            int x = pos.getX() + (int) Math.round(Math.cos(angle) * r);
            int z = pos.getZ() + (int) Math.round(Math.sin(angle) * r);
            int ground = FeatureUtil.groundY(level, x, z);
            if (Math.abs(ground - pos.getY()) > 3 || !level.getFluidState(new BlockPos(x, ground - 1, z)).isEmpty()) {
                return false;
            }
        }

        // 2. Build
        int reach = (int) Math.ceil(baseRadius * 1.3) + 2;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                double radius = radiusAt(Math.atan2(dz, dx), baseRadius, phaseA, phaseB);
                if (dist > radius + 0.5) {
                    continue;
                }
                int x = pos.getX() + dx;
                int z = pos.getZ() + dz;

                if (dist < radius - 2) {
                    buildPool(level, random, new BlockPos(x, surface, z), dist < radius - 3.5);
                } else {
                    buildRim(level, random, new BlockPos(x, surface, z));
                }
            }
        }
        return true;
    }

    /** Water on a magma floor, lava underneath, and open air above (so a hillside never covers the pool). */
    private void buildPool(WorldGenLevel level, RandomSource random, BlockPos top, boolean core) {
        for (int h = 1; h <= 4; h++) {
            BlockPos above = top.above(h);
            BlockState existing = level.getBlockState(above);
            if (FeatureUtil.isTerrain(existing) || FeatureUtil.canReplace(existing)) {
                level.setBlock(above, Blocks.AIR.defaultBlockState(), 2);
            }
        }

        BlockPos floor = top.below(DEPTH);
        float roll = random.nextFloat();
        boolean magma = roll < 0.55F;
        level.setBlock(floor, (magma ? Blocks.MAGMA_BLOCK : roll < 0.85F ? Blocks.SMOOTH_BASALT : Blocks.TUFF).defaultBlockState(), 2);
        level.setBlock(floor.below(), Blocks.LAVA.defaultBlockState(), 2);
        level.setBlock(floor.below(2), Blocks.TUFF.defaultBlockState(), 2);   // seals the lava in

        boolean bubbles = core && magma && random.nextFloat() < 0.2F;
        for (int h = 0; h < DEPTH; h++) {
            BlockState fill = bubbles && h < DEPTH - 1
                    ? Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BubbleColumnBlock.DRAG_DOWN, true)
                    : Blocks.WATER.defaultBlockState();
            level.setBlock(top.below(h), fill, 2);
        }
    }

    /** Olivine sand and basalt at the surface, tuff built down to solid ground. */
    private void buildRim(WorldGenLevel level, RandomSource random, BlockPos top) {
        level.setBlock(top, (random.nextFloat() < 0.7F ? NTBlocks.OLIVINE_SAND.get() : Blocks.BASALT).defaultBlockState(), 2);
        for (int d = 1; d <= 10; d++) {
            BlockPos under = top.below(d);
            if (!FeatureUtil.canReplace(level.getBlockState(under)) && !level.getBlockState(under).is(BlockTags.DIRT)) {
                break;
            }
            level.setBlock(under, Blocks.TUFF.defaultBlockState(), 2);
        }
    }
}
