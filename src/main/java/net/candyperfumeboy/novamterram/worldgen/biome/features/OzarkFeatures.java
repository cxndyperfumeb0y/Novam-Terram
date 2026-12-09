package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.Fluids;

/**
 * The limestone country of the Ozarks: sinkholes, rock outcrops and clear springs.
 * Everything here stays inside a small area around where it is placed, and only touches natural ground.
 */
public final class OzarkFeatures {
    private OzarkFeatures() {}

    private static BlockState limestone(RandomSource random, boolean mossyAllowed) {
        float roll = random.nextFloat();
        Block block = roll < 0.62F ? NTBlocks.LIMESTONE.rock.get()
                : roll < 0.78F ? NTBlocks.LIMESTONE.cobble.get()
                : roll < 0.92F || !mossyAllowed ? NTBlocks.LIMESTONE.mossyCobble.get()
                : Blocks.MOSS_BLOCK;
        return block.defaultBlockState();
    }

    private static boolean put(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (!level.ensureCanWrite(pos)) return false;
        return FeatureUtil.setGrounded(level, pos, state, 2);
    }

    /**
     * Removes plants (grass, flowers, tall plants, snow) standing from {@code from} upwards, so that nothing is left
     * floating or half a tall plant left hanging when the block under it has been dug away or turned to rock.
     */
    private static void clearPlantsFrom(WorldGenLevel level, BlockPos from) {
        BlockPos.MutableBlockPos p = from.mutable();
        for (int i = 0; i < 4; i++) {
            BlockState state = level.getBlockState(p);
            if (state.isAir() || !state.getFluidState().isEmpty()) break;
            if (state.getBlock() instanceof BushBlock || state.canBeReplaced()) {
                put(level, p, Blocks.AIR.defaultBlockState());
                p.move(Direction.UP);
            } else {
                break;
            }
        }
    }

    /** The ground block under {@code x, z} (not the air above it), or null if it is not natural ground. */
    private static BlockPos ground(WorldGenLevel level, int x, int z) {
        BlockPos pos = new BlockPos(x, FeatureUtil.groundY(level, x, z) - 1, z);
        BlockState state = level.getBlockState(pos);
        return FeatureUtil.isTerrain(state) ? pos : null;
    }

    // =========================================================================================
    /** A round, funnel-shaped sinkhole with limestone walls, sometimes holding a pool at the bottom. */
    public static class Sinkhole extends Feature<NoneFeatureConfiguration> {
        public Sinkhole(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();
            BlockPos centre = ground(level, origin.getX(), origin.getZ());
            if (centre == null || !level.getFluidState(centre.above()).isEmpty()) return false;

            int radius = 4 + random.nextInt(4);          // 4 to 7
            int depth = 5 + random.nextInt(5);           // 5 to 9
            boolean pool = random.nextFloat() < 0.5F;
            int poolRadius = Math.max(1, radius / 2 - 1);
            boolean any = false;

            // Leave trees alone: no sinkhole where a trunk stands in or beside the hole (it would be left floating)
            for (int dx = -radius - 2; dx <= radius + 2; dx++) {
                for (int dz = -radius - 2; dz <= radius + 2; dz++) {
                    int gy = FeatureUtil.groundY(level, centre.getX() + dx, centre.getZ() + dz);
                    for (int y = gy; y <= gy + 14; y++) {
                        if (level.getBlockState(new BlockPos(centre.getX() + dx, y, centre.getZ() + dz)).is(BlockTags.LOGS)) {
                            return false;
                        }
                    }
                }
            }

            for (int dx = -radius - 1; dx <= radius + 1; dx++) {
                for (int dz = -radius - 1; dz <= radius + 1; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz) + (random.nextDouble() - 0.5) * 0.8;
                    BlockPos top = ground(level, centre.getX() + dx, centre.getZ() + dz);
                    if (top == null) continue;
                    if (d > radius + 0.5) continue;
                    if (level.getBlockState(top.above()).is(BlockTags.LOGS)) continue;   // never undermine a tree

                    double t = Math.min(1.0, d / radius);
                    int dug = (int) Math.round(depth * (1.0 - t * t));
                    int bottomY = top.getY() - dug;
                    if (dug <= 0) {
                        // the rim: a little bare rock showing through the grass
                        if (random.nextFloat() < 0.35F) {
                            put(level, top, limestone(random, false));
                            clearPlantsFrom(level, top.above());
                        }
                        continue;
                    }
                    for (int y = top.getY(); y > bottomY; y--) {
                        put(level, new BlockPos(top.getX(), y, top.getZ()), Blocks.AIR.defaultBlockState());
                    }
                    clearPlantsFrom(level, top.above());
                    // the floor of this column, and the face that shows to the side
                    BlockPos floor = new BlockPos(top.getX(), bottomY, top.getZ());
                    boolean wet = pool && d <= poolRadius;
                    put(level, floor, wet ? Blocks.GRAVEL.defaultBlockState() : limestone(random, true));
                    if (wet) {
                        BlockPos water = floor.above();
                        put(level, water, Blocks.WATER.defaultBlockState());
                        level.scheduleTick(water, Fluids.WATER, 0);
                    } else if (random.nextFloat() < 0.25F) {
                        put(level, floor.above(), random.nextBoolean() ? Blocks.MOSS_CARPET.defaultBlockState() : Blocks.FERN.defaultBlockState());
                    }
                    any = true;
                }
            }
            return any;
        }
    }

    // =========================================================================================
    /** A bluff of limestone: a tapering stack of rock with moss on top, standing out of the woods. */
    public static class Outcrop extends Feature<NoneFeatureConfiguration> {
        public Outcrop(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();
            BlockPos ground = ground(level, origin.getX(), origin.getZ());
            if (ground == null || !level.getFluidState(ground.above()).isEmpty()) return false;

            boolean falls = random.nextFloat() < 0.35F;   // some bluffs have a spring on top: a waterfall
            int height = 3 + random.nextInt(5) + (falls ? 4 : 0);   // 3 to 7, or 7 to 11 with a waterfall
            double base = 2.2 + random.nextDouble() * 2.3;
            BlockPos topRock = null;
            double lean = (random.nextDouble() - 0.5) * 0.6;
            boolean any = false;

            for (int y = -2; y < height; y++) {
                double r = y < 0 ? base : base * (1.0 - (double) y / (height + 1.5)) + 0.4;
                int reach = (int) Math.ceil(r) + 1;
                int shift = (int) Math.round(lean * Math.max(0, y));
                for (int dx = -reach; dx <= reach; dx++) {
                    for (int dz = -reach; dz <= reach; dz++) {
                        double d = Math.sqrt(dx * dx + dz * dz) + (random.nextDouble() - 0.5) * 0.9;
                        if (d > r) continue;
                        BlockPos pos = ground.offset(dx + shift, y + 1, dz);
                        BlockState here = level.getBlockState(pos);
                        if (!here.isAir() && !here.canBeReplaced() && !FeatureUtil.isTerrain(here)) continue;
                        if (!level.getFluidState(pos).isEmpty()) continue;
                        if (put(level, pos, limestone(random, y > 0))) {
                            any = true;
                            clearPlantsFrom(level, pos.above());
                            if (y == height - 1 && dx == 0 && dz == 0) topRock = pos;
                            // moss and ferns on anything open to the sky
                            BlockPos above = pos.above();
                            if (!(falls && y >= height - 2) && level.isEmptyBlock(above) && random.nextFloat() < 0.4F) {
                                put(level, above, random.nextInt(3) == 0 ? Blocks.FERN.defaultBlockState()
                                        : Blocks.MOSS_CARPET.defaultBlockState());
                            }
                        }
                    }
                }
            }
            // The waterfall: a small basin of two spring blocks on the top of the bluff, walled in with rock except on
            // one side, where the water spills over the edge and runs down the face into a pool at the foot.
            if (falls && topRock != null) {
                Direction spill = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                BlockPos basin = topRock.above();
                BlockPos back = basin.relative(spill.getOpposite());
                BlockPos lip = basin.relative(spill);
                boolean twoCells = !level.getBlockState(back.below()).isAir();
                BlockPos[] water = twoCells ? new BlockPos[] {basin, back} : new BlockPos[] {basin};

                // the rim round the basin (every open side but the spill side), and the two sides of the lip
                for (BlockPos w : water) {
                    for (Direction d : Direction.Plane.HORIZONTAL) {
                        BlockPos n = w.relative(d);
                        if (n.equals(lip) || n.equals(basin) || n.equals(back)) continue;
                        clearPlantsFrom(level, n);
                        put(level, n, limestone(random, false));
                    }
                }
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    if (d.getAxis() == spill.getAxis()) continue;
                    clearPlantsFrom(level, lip.relative(d));
                    put(level, lip.relative(d), limestone(random, false));
                }
                clearPlantsFrom(level, lip);
                for (BlockPos w : water) {
                    clearPlantsFrom(level, w);
                    put(level, w, Blocks.WATER.defaultBlockState());
                    level.scheduleTick(w, Fluids.WATER, 0);
                }

                // the pool where the water lands: two blocks sunk into the ground in front of the bluff
                int out = (int) Math.ceil(base) + 2;
                BlockPos land = ground(level, topRock.getX() + spill.getStepX() * out, topRock.getZ() + spill.getStepZ() * out);
                if (land != null && level.getFluidState(land.above()).isEmpty()) {
                    for (BlockPos pool : new BlockPos[] {land, land.relative(spill.getClockWise())}) {
                        BlockPos g = ground(level, pool.getX(), pool.getZ());
                        if (g == null || Math.abs(g.getY() - land.getY()) > 0) continue;
                        clearPlantsFrom(level, g.above());
                        put(level, g, Blocks.WATER.defaultBlockState());
                        level.scheduleTick(g, Fluids.WATER, 0);
                    }
                }
            }
            return any;
        }
    }

    // =========================================================================================
    /** A small clear spring pool ringed with limestone and gravel, with a few water plants. */
    public static class Spring extends Feature<NoneFeatureConfiguration> {
        public Spring(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();
            BlockPos centre = ground(level, origin.getX(), origin.getZ());
            if (centre == null) return false;

            int radius = 2 + random.nextInt(2);          // pool radius 2 to 3
            int y = centre.getY();

            // The pool must sit on level, dry ground, or the water would run off the side
            for (int dx = -radius - 1; dx <= radius + 1; dx++) {
                for (int dz = -radius - 1; dz <= radius + 1; dz++) {
                    BlockPos g = ground(level, centre.getX() + dx, centre.getZ() + dz);
                    if (g == null || Math.abs(g.getY() - y) > 0 || !level.getFluidState(g.above()).isEmpty()) return false;
                }
            }
            for (int dx = -radius - 1; dx <= radius + 1; dx++) {
                for (int dz = -radius - 1; dz <= radius + 1; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz) + (random.nextDouble() - 0.5) * 0.6;
                    BlockPos p = centre.offset(dx, 0, dz);
                    if (d <= radius) {
                        put(level, p.below(), Blocks.GRAVEL.defaultBlockState());
                        put(level, p, Blocks.WATER.defaultBlockState());
                        level.scheduleTick(p, Fluids.WATER, 0);
                        if (random.nextFloat() < 0.35F && level.isEmptyBlock(p.above())) {
                            put(level, p.above(), Blocks.LILY_PAD.defaultBlockState());
                        }
                    } else if (d <= radius + 1.3) {
                        put(level, p, limestone(random, false));   // the rim, level with the water
                    }
                }
            }
            return true;
        }
    }
}
