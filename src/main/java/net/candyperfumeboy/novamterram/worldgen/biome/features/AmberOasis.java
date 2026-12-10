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
 * The ground is levelled first so the water cannot run off, so it works on gently rolling sand.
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

        // 1. Look first: sand that is not too steep, solid underneath, no water or trees.
        //    The ground is then levelled for the pool, so ordinary rolling dunes are fine.
        int reach = radius + 3;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                if (Math.sqrt(dx * dx + dz * dz) > reach) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;
                int gy = FeatureUtil.groundY(level, x, z);
                if (gy < cy - 3 || gy > cy + 3 || !FeatureUtil.isTerrain(level.getBlockState(new BlockPos(x, gy - 1, z)))) {
                    return false;
                }
            }
        }

        // 2. Level the site, then build the pool, a grassy rim and plants
        BlockPos.MutableBlockPos cell = new BlockPos.MutableBlockPos();
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                if (Math.sqrt(dx * dx + dz * dz) > reach) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;
                int gy = FeatureUtil.groundY(level, x, z);
                for (int y = gy; y < cy; y++) {                       // low spots are filled with sand
                    level.setBlock(cell.set(x, y, z), Blocks.SAND.defaultBlockState(), 2);
                }
                for (int y = cy; y < gy + 2; y++) {                   // high spots are cut down, plants on top go too
                    level.setBlock(cell.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        java.util.List<BlockPos> wet = new java.util.ArrayList<>();
        for (int dx = -radius - 2; dx <= radius + 2; dx++) {
            for (int dz = -radius - 2; dz <= radius + 2; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz) + (random.nextDouble() - 0.5) * 0.5;
                BlockPos ground = new BlockPos(cx + dx, cy - 1, cz + dz);
                if (dist <= radius) {
                    level.setBlock(ground, Blocks.WATER.defaultBlockState(), 2);
                    wet.add(ground);
                    level.setBlock(ground.below(), dist < radius - 1.5 ? Blocks.WATER.defaultBlockState() : Blocks.SAND.defaultBlockState(), 2);
                    if (dist < radius - 1.5) {
                        wet.add(ground.below());
                        level.setBlock(ground.below(2), Blocks.CLAY.defaultBlockState(), 2);
                    }
                    if (random.nextFloat() < 0.1F) {
                        level.setBlock(ground.above(), Blocks.LILY_PAD.defaultBlockState(), 2);
                    }
                } else if (dist <= radius + 1.8) {
                    level.setBlock(ground, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                    BlockPos above = ground.above();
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

        FeatureUtil.sealWater(level, wet, Blocks.SAND.defaultBlockState());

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
