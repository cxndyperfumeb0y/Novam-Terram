package net.candyperfumeboy.novamterram.worldgen.biome.features.ambersands;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * Everything the Amber Sands adds to the land: the {@link Dunes} that shape the desert and its {@link Oasis}.
 */
public final class AmberSandsFeatures {
    private AmberSandsFeatures() {}

    /**
     * Long, rolling ridges of amber sand across Amber Sands. Dunes come in fields with wide flat
     * stretches between them, and those flat stretches are where oases and formations fit best.
     * The shape comes from world-position noise, so it lines up across chunk borders.
     */
    public static class Dunes extends Feature<NoneFeatureConfiguration> {
        // ---- Numbers you can play with ----
        private static final double RIDGE_SPACING = 42;   // distance between dune crests (bigger = wider dunes)
        private static final double RIDGE_LENGTH = 110;   // how far a crest runs before it fades (bigger = longer dunes)
        private static final double FIELD_SIZE = 150;     // size of the dune fields and the flats between them
        private static final double FIELD_CUTOFF = -0.2;  // raise for more flats (and room for oases), lower for more dunes
        private static final int MAX_HEIGHT = 7;          // tallest dune, in blocks
        private static final double ANGLE = 0.45;         // direction the dunes run, in radians

        private record Noises(long seed, SimplexNoise ridges, SimplexNoise fields) {}
        private static volatile Noises cache;

        private static Noises noises(long seed) {
            Noises n = cache;
            if (n == null || n.seed != seed) {
                n = new Noises(seed, new SimplexNoise(RandomSource.create(seed + 808)),
                        new SimplexNoise(RandomSource.create(seed + 909)));
                cache = n;
            }
            return n;
        }

        public Dunes(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        /** How tall the dune is at this spot (0 = flat ground). */
        public static int duneHeight(long seed, int x, int z) {
            Noises n = noises(seed);
            double field = n.fields.getValue(x / FIELD_SIZE, z / FIELD_SIZE);
            double strength = smooth((field - FIELD_CUTOFF) / 0.4);
            if (strength <= 0) {
                return 0;
            }
            double across = x * Math.cos(ANGLE) + z * Math.sin(ANGLE);
            double along = -x * Math.sin(ANGLE) + z * Math.cos(ANGLE);
            double crest = 1.0 - Math.abs(n.ridges.getValue(across / RIDGE_SPACING, along / RIDGE_LENGTH));
            return (int) Math.round(strength * Math.pow(Math.max(crest, 0.0), 1.8) * MAX_HEIGHT);
        }

        private static double smooth(double t) {
            t = Math.max(0.0, Math.min(1.0, t));
            return t * t * (3 - 2 * t);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            BlockPos corner = context.origin();
            long seed = level.getSeed();
            BlockState sand = NTBlocks.AMBER_SAND.get().defaultBlockState();

            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            // Biomes are stored in 4x4 blocks, so ask once per 4x4 square. 0 = not asked yet, 1 = Amber Sands, 2 = other.
            byte[] inAmber = new byte[16];
            boolean placed = false;
            for (int dx = 0; dx < 16; dx++) {
                for (int dz = 0; dz < 16; dz++) {
                    int x = corner.getX() + dx;
                    int z = corner.getZ() + dz;
                    int height = duneHeight(seed, x, z);
                    if (height <= 0) {
                        continue;
                    }
                    int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                    pos.set(x, top - 1, z);
                    // Only on sand (not rock, water or trees), and only inside Amber Sands
                    if (!level.getBlockState(pos).is(BlockTags.SAND)) {
                        continue;
                    }
                    int square = (dx >> 2) * 4 + (dz >> 2);
                    if (inAmber[square] == 0) {
                        inAmber[square] = (byte) (level.getBiome(pos).is(NTBiomes.AMBER_SANDS) ? 1 : 2);
                    }
                    if (inAmber[square] != 1) {
                        continue;
                    }
                    for (int i = 0; i < height; i++) {
                        pos.set(x, top + i, z);
                        if (!level.isEmptyBlock(pos)) {
                            break;
                        }
                        level.setBlock(pos, sand, 2);
                        placed = true;
                    }
                }
            }
            return placed;
        }
    }

    /**
     * A small desert oasis: a pool with a grassy rim, sugar cane at the water and a few leaning palms.
     * The ground is levelled first so the water cannot run off, so it works on gently rolling sand.
     */
    public static class Oasis extends Feature<NoneFeatureConfiguration> {
        public Oasis(Codec<NoneFeatureConfiguration> codec) {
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
}
