package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A small desert oasis: a pool with a grassy rim, sugar cane at the water and a few leaning palms.
 * Only built where the sand is level, so the water cannot run off.
 */
public class AmberOasis extends Feature<NoneFeatureConfiguration> {
    public AmberOasis(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int cx = context.origin().getX();
        int cz = context.origin().getZ();
        int cy = FeatureUtil.groundY(level, cx, cz);

        if (!level.getBlockState(new BlockPos(cx, cy - 1, cz)).is(BlockTags.SAND)) {
            return false;
        }
        int radius = 3 + random.nextInt(2);

        // 1. Look first: level sand, solid underneath, no water or trees
        for (int dx = -radius - 3; dx <= radius + 3; dx++) {
            for (int dz = -radius - 3; dz <= radius + 3; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > radius + 3) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;
                int gy = FeatureUtil.groundY(level, x, z);
                int lowest = dist <= radius + 2 ? cy : cy - 1;   // around the water the ground may not dip, or the pool would leak
                if (gy < lowest || gy > cy + 1 || !FeatureUtil.isTerrain(level.getBlockState(new BlockPos(x, gy - 1, z)))) {
                    return false;
                }
                if (dist <= radius && !FeatureUtil.isTerrain(level.getBlockState(new BlockPos(x, cy - 3, z)))) {
                    return false;
                }
            }
        }

        // 2. The pool, a grassy rim and plants
        for (int dx = -radius - 2; dx <= radius + 2; dx++) {
            for (int dz = -radius - 2; dz <= radius + 2; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz) + (random.nextDouble() - 0.5) * 0.5;
                BlockPos ground = new BlockPos(cx + dx, cy - 1, cz + dz);
                if (FeatureUtil.groundY(level, ground.getX(), ground.getZ()) != cy) {
                    continue;
                }
                if (dist <= radius) {
                    level.setBlock(ground, Blocks.WATER.defaultBlockState(), 2);
                    level.setBlock(ground.below(), dist < radius - 1.5 ? Blocks.WATER.defaultBlockState() : Blocks.SAND.defaultBlockState(), 2);
                    if (dist < radius - 1.5) {
                        level.setBlock(ground.below(2), Blocks.CLAY.defaultBlockState(), 2);
                    }
                    if (random.nextFloat() < 0.1F) {
                        level.setBlock(ground.above(), Blocks.LILY_PAD.defaultBlockState(), 2);
                    }
                } else if (dist <= radius + 1.8) {
                    level.setBlock(ground, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                    BlockPos above = ground.above();
                    if (!level.isEmptyBlock(above)) {
                        continue;
                    }
                    if (touchesWater(level, ground) && random.nextFloat() < 0.35F) {
                        int canes = 1 + random.nextInt(3);
                        for (int i = 0; i < canes && level.isEmptyBlock(above.above(i)); i++) {
                            level.setBlock(above.above(i), Blocks.SUGAR_CANE.defaultBlockState(), 2);
                        }
                    } else if (random.nextFloat() < 0.4F) {
                        level.setBlock(above, Blocks.SHORT_GRASS.defaultBlockState(), 2);
                    }
                }
            }
        }

        // 3. Palms on the rim
        for (int i = 1 + random.nextInt(3); i > 0; i--) {
            double angle = random.nextDouble() * Math.PI * 2;
            double distance = radius + 1 + random.nextInt(2);
            BlockPos at = new BlockPos(cx + (int) Math.round(Math.cos(angle) * distance), cy, cz + (int) Math.round(Math.sin(angle) * distance));
            if (level.getBlockState(at.below()).is(Blocks.GRASS_BLOCK) && level.isEmptyBlock(at)) {
                palm(level, random, at);
            }
        }
        return true;
    }

    private static boolean touchesWater(WorldGenLevel level, BlockPos ground) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(ground.relative(side)).is(Blocks.WATER)) {
                return true;
            }
        }
        return false;
    }

    /** A slim, curved trunk with a crown of drooping fronds. */
    private static void palm(WorldGenLevel level, RandomSource random, BlockPos base) {
        BlockState log = Blocks.JUNGLE_LOG.defaultBlockState();
        BlockState leaves = Blocks.JUNGLE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int height = 5 + random.nextInt(3);

        BlockPos.MutableBlockPos top = base.mutable();
        for (int i = 0; i < height; i++) {
            if (!FeatureUtil.setIfReplaceable(level, top, log)) {
                return;
            }
            if (i >= 2 && i % 2 == 0) {
                top.move(lean);   // a gentle curve
            }
            top.move(Direction.UP);
        }

        // Crown: a hub, four long fronds and four short diagonal ones, drooping at the tips
        BlockPos hub = top.immutable();
        FeatureUtil.setIfReplaceable(level, hub, leaves);
        FeatureUtil.setIfReplaceable(level, hub.above(), leaves);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            FeatureUtil.setIfReplaceable(level, hub.relative(side), leaves);
            FeatureUtil.setIfReplaceable(level, hub.relative(side, 2), leaves);
            FeatureUtil.setIfReplaceable(level, hub.relative(side, 3).below(), leaves);
            BlockPos diagonal = hub.relative(side).relative(side.getClockWise());
            FeatureUtil.setIfReplaceable(level, diagonal, leaves);
            FeatureUtil.setIfReplaceable(level, diagonal.relative(side).below(), leaves);
        }
    }
}
