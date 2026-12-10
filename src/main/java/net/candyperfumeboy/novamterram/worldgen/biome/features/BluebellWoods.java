package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * Everything that makes up Bluebell Woods' look, in one place. Each part is a nested class:
 * <ul>
 *   <li>{@link Zones}: the noise map of glades, thick/open forest, moss and flower pools</li>
 *   <li>{@link DensityFilter}: lets trees through according to that map</li>
 *   <li>{@link Floor}: paints bluebells, paths, moss and ferns over the whole ground</li>
 *   <li>{@link Pond}: small shallow woodland ponds</li>
 *   <li>{@link Ruin}: the rare ring of mossy pillars</li>
 * </ul>
 */
public final class BluebellWoods {
    private BluebellWoods() {}

    /** The empty block just above the real ground, looking through any tree standing there. */
    static int groundY(WorldGenLevel level, int x, int z) {
        return FeatureUtil.groundY(level, x, z);
    }

    /**
     * The big-picture map of Bluebell Woods: where the sunny glades are, how thick the trees are,
     * where moss and flower pools gather. Everything is noise from the world seed, so the trees,
     * the floor and the pond all agree with each other and flow across chunk borders.
     */
    public static final class Zones {
        // ---- Numbers you can play with ----
        public static final double GLADE_CUTOFF = 0.4;   // lower = more and bigger glades
        private static final double GLADE_SIZE = 34;     // bigger = bigger glades, further apart
        private static final double ZONE_SIZE = 90;      // size of the thick and open stretches of forest

        private record Noises(long seed, SimplexNoise glade, SimplexNoise zone, SimplexNoise moss, SimplexNoise pools,
                              SimplexNoise paths, SimplexNoise drifts, SimplexNoise purples) {}

        private static volatile Noises cache;

        private static Noises noises(long seed) {
            Noises n = cache;
            if (n == null || n.seed != seed) {
                n = new Noises(seed,
                        new SimplexNoise(RandomSource.create(seed + 404)),
                        new SimplexNoise(RandomSource.create(seed + 505)),
                        new SimplexNoise(RandomSource.create(seed + 606)),
                        new SimplexNoise(RandomSource.create(seed + 707)),
                        new SimplexNoise(RandomSource.create(seed + 101)),
                        new SimplexNoise(RandomSource.create(seed + 202)),
                        new SimplexNoise(RandomSource.create(seed + 303)));
                cache = n;
            }
            return n;
        }

        private Zones() {}

        /** The noise maps the floor feature reads (cached, so a chunk does not rebuild them). */
        public static SimplexNoise paths(long seed) { return noises(seed).paths; }
        public static SimplexNoise drifts(long seed) { return noises(seed).drifts; }
        public static SimplexNoise purples(long seed) { return noises(seed).purples; }

        /** Above GLADE_CUTOFF you are standing in a glade. */
        public static double glade(long seed, int x, int z) {
            SimplexNoise noise = noises(seed).glade;
            return noise.getValue(x / GLADE_SIZE, z / GLADE_SIZE) + 0.35 * noise.getValue(x / 8.0, z / 8.0);
        }

        /** Mossy ground patches, above about 0.5. */
        public static double moss(long seed, int x, int z) {
            return noises(seed).moss.getValue(x / 11.0, z / 11.0);
        }

        /** Pools of lily of the valley and trillium, above about 0.5. */
        public static double pools(long seed, int x, int z) {
            return noises(seed).pools.getValue(x / 13.0, z / 13.0);
        }

        /** 0 to 1: how likely a tree is to be accepted here. Zero in glades, thin around them. */
        public static double treeChance(long seed, int x, int z) {
            double glade = glade(seed, x, z);
            if (glade > GLADE_CUTOFF) {
                return 0;
            }
            // Thick stretches near 1, open stretches near 0.15
            double chance = Mth.clamp(0.7 + 0.9 * noises(seed).zone.getValue(x / ZONE_SIZE, z / ZONE_SIZE), 0.15, 1.0);
            // Trees thin out toward the edge of a glade
            return glade > GLADE_CUTOFF - 0.15 ? chance * 0.35 : chance;
        }
    }

    /** Lets trees and shrubs through more or less often depending on the glades and thick/open stretches. */
    public static class DensityFilter extends PlacementFilter {
        public static final DensityFilter INSTANCE = new DensityFilter();
        public static final MapCodec<DensityFilter> CODEC = MapCodec.unit(INSTANCE);

        private DensityFilter() {}

        @Override
        protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
            return random.nextDouble() < Zones.treeChance(context.getLevel().getSeed(), pos.getX(), pos.getZ());
        }

        @Override
        public PlacementModifierType<?> type() {
            return NTFeatures.BLUEBELL_DENSITY.get();
        }
    }

    /**
     * Paints the whole floor of a chunk in one pass: big drifts of bluebells, winding grassy paths
     * and ferny gaps between them. Each ground block is looked at exactly once.
     * <p>
     * The shapes come from noise based on the world seed, so they flow smoothly across chunk borders.
     */
    public static class Floor extends Feature<NoneFeatureConfiguration> {
        // ---- Numbers you can play with ----
        private static final double PATH_SIZE = 48;     // bigger = longer, lazier paths
        private static final double PATH_WIDTH = 0.07;  // bigger = wider paths
        private static final double DRIFT_SIZE = 16;    // bigger = bigger bluebell drifts
        private static final double DRIFT_CUTOFF = 0.15; // lower = more of the woods covered in bluebells
        private static final double PURPLE_SIZE = 18;
        private static final double PURPLE_CUTOFF = 0.65; // lower = more purple pockets
        private static final double MOSS_CUTOFF = 0.5;   // lower = more mossy patches
        private static final double POOL_CUTOFF = 0.5;   // lower = more lily of the valley / trillium pools

        public Floor(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos corner = context.origin();
            long seed = level.getSeed();

            SimplexNoise paths = Zones.paths(seed);
            SimplexNoise drifts = Zones.drifts(seed);
            SimplexNoise purples = Zones.purples(seed);

            // Biomes are stored in 4x4 blocks, so ask once per 4x4 square instead of once per block.
            // 0 = not asked yet, 1 = Bluebell Woods, 2 = something else.
            byte[] woods = new byte[16];

            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            BlockPos.MutableBlockPos side = new BlockPos.MutableBlockPos();
            for (int dx = 0; dx < 16; dx++) {
                for (int dz = 0; dz < 16; dz++) {
                    int x = corner.getX() + dx;
                    int z = corner.getZ() + dz;
                    pos.set(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);

                    // Cheap checks first: an empty spot on soil
                    if (!level.isEmptyBlock(pos) || !level.getBlockState(pos.below()).is(BlockTags.DIRT)) {
                        continue;
                    }
                    int square = (dx >> 2) * 4 + (dz >> 2);
                    if (woods[square] == 0) {
                        woods[square] = (byte) (level.getBiome(pos).is(NTBiomes.BLUEBELL_WOODS) ? 1 : 2);
                    }
                    if (woods[square] != 1) {
                        continue;
                    }

                    if (besideLogOrStone(level, random, pos, side)) {
                        continue;
                    }

                    // Noise is only sampled for the layers that are actually reached
                    double glade = Zones.glade(seed, x, z);
                    if (glade > Zones.GLADE_CUTOFF) {
                        // Sunny clearing: a thick carpet of bluebells, with more purple pockets
                        double purpleness = purples.getValue(x / PURPLE_SIZE, z / PURPLE_SIZE);
                        bluebells(level, random, pos, glade - Zones.GLADE_CUTOFF, purpleness > PURPLE_CUTOFF - 0.2, true);
                        continue;
                    }
                    if (Math.abs(paths.getValue(x / PATH_SIZE, z / PATH_SIZE)) < PATH_WIDTH) {
                        pathPlant(level, random, pos);
                        continue;
                    }
                    // The second, small noise gives the drifts ragged edges
                    double drift = drifts.getValue(x / DRIFT_SIZE, z / DRIFT_SIZE)
                            + 0.3 * drifts.getValue(x / 5.0, z / 5.0);
                    if (drift > DRIFT_CUTOFF) {
                        double purpleness = purples.getValue(x / PURPLE_SIZE, z / PURPLE_SIZE);
                        bluebells(level, random, pos, drift - DRIFT_CUTOFF, purpleness > PURPLE_CUTOFF, false);
                        continue;
                    }
                    double moss = Zones.moss(seed, x, z);
                    if (moss > MOSS_CUTOFF) {
                        mossPatch(level, random, pos, moss - MOSS_CUTOFF);
                    } else {
                        gapPlant(level, random, pos, Zones.pools(seed, x, z) > POOL_CUTOFF);
                    }
                }
            }
            return true;
        }

        /**
         * @param depth how far inside the drift (or glade) we are; edges are thinner than the middle
         * @param glade true in the clearings, which are much fuller than the ordinary drifts
         */
        private void bluebells(WorldGenLevel level, RandomSource random, BlockPos pos, double depth, boolean purple, boolean glade) {
            float roll = random.nextFloat();
            boolean edge = depth < (glade ? 0.1 : 0.15);
            float clusterChance = glade ? (edge ? 0.3F : 0.6F) : (edge ? 0.2F : 0.45F);

            if (roll < clusterChance) {
                Block cluster = purple ? NTBlocks.PURPLE_BLUEBELL_CLUSTER.get() : NTBlocks.BLUEBELL_CLUSTER.get();
                int amount = edge ? 1 : (glade ? 2 + random.nextInt(3) : 1 + random.nextInt(3));
                level.setBlock(pos, cluster.defaultBlockState()
                        .setValue(PinkPetalsBlock.AMOUNT, amount)
                        .setValue(PinkPetalsBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random)), 2);
            } else if (roll < clusterChance + 0.12F) {
                Block flower = purple ? NTBlocks.PURPLE_BLUEBELL.get() : NTBlocks.BLUEBELL.get();
                level.setBlock(pos, flower.defaultBlockState(), 2);
            } else if (roll < clusterChance + 0.17F) {
                level.setBlock(pos, (glade ? Blocks.LILY_OF_THE_VALLEY : Blocks.SHORT_GRASS).defaultBlockState(), 2);
            } else if (roll < clusterChance + 0.2F) {
                level.setBlock(pos, Blocks.SHORT_GRASS.defaultBlockState(), 2);
            }
        }

        /** Damp, mossy ground: moss carpet, with real moss blocks in the heart of the patch. */
        private void mossPatch(WorldGenLevel level, RandomSource random, BlockPos pos, double depth) {
            if (depth > 0.15 && random.nextFloat() < 0.6F) {
                level.setBlock(pos.below(), Blocks.MOSS_BLOCK.defaultBlockState(), 2);
            }
            float roll = random.nextFloat();
            if (roll < 0.6F) {
                FeatureUtil.setGrounded(level, pos, Blocks.MOSS_CARPET.defaultBlockState(), 2);
            } else if (roll < 0.72F) {
                level.setBlock(pos, Blocks.FERN.defaultBlockState(), 2);
            }
        }

        private void pathPlant(WorldGenLevel level, RandomSource random, BlockPos pos) {
            float roll = random.nextFloat();
            if (roll < 0.12F) {
                level.setBlock(pos, Blocks.SHORT_GRASS.defaultBlockState(), 2);
            } else if (roll < 0.14F) {
                level.setBlock(pos, Blocks.FERN.defaultBlockState(), 2);
            }
        }

        private void gapPlant(WorldGenLevel level, RandomSource random, BlockPos pos, boolean pool) {
            float roll = random.nextFloat();
            BlockState plant = null;
            if (pool) {
                // A pool of white lily of the valley and trillium between the bluebells
                if (roll < 0.32F) plant = Blocks.LILY_OF_THE_VALLEY.defaultBlockState();
                else if (roll < 0.46F) plant = NTBlocks.TRILLIUM.get().defaultBlockState();
                else if (roll < 0.56F) plant = Blocks.SHORT_GRASS.defaultBlockState();
                if (plant != null) {
                    level.setBlock(pos, plant, 2);
                }
                return;
            }
            if (roll < 0.25F) plant = Blocks.SHORT_GRASS.defaultBlockState();
            else if (roll < 0.37F) plant = Blocks.FERN.defaultBlockState();
            else if (roll < 0.395F) plant = Blocks.LILY_OF_THE_VALLEY.defaultBlockState();
            else if (roll < 0.41F) plant = NTBlocks.TRILLIUM.get().defaultBlockState();
            else if (roll < 0.425F && level.isEmptyBlock(pos.above())) {
                DoublePlantBlock.placeAt(level, Blocks.LARGE_FERN.defaultBlockState(), pos, 2);
            }

            if (plant != null) {
                level.setBlock(pos, plant, 2);
            }
        }

        /**
         * Looks at the four neighbours once. Fallen birch logs get a few mushrooms (on podzol so they
         * survive daylight), and moss creeps up around boulders and logs. True if this spot was used.
         */
        private boolean besideLogOrStone(WorldGenLevel level, RandomSource random, BlockPos pos, BlockPos.MutableBlockPos side) {
            boolean birchLog = false;
            boolean mossy = false;
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockState next = level.getBlockState(side.setWithOffset(pos, direction));
                if (next.is(Blocks.BIRCH_LOG) && next.getValue(RotatedPillarBlock.AXIS).isHorizontal()) {
                    birchLog = true;
                }
                if (next.is(Blocks.MOSSY_COBBLESTONE) || next.is(BlockTags.LOGS)) {
                    mossy = true;
                }
            }
            if (!birchLog && !mossy) {
                return false;
            }
            if (birchLog && random.nextFloat() < 0.2F) {
                level.setBlock(pos.below(), Blocks.PODZOL.defaultBlockState(), 2);
                level.setBlock(pos, (random.nextInt(3) == 0 ? Blocks.RED_MUSHROOM : Blocks.BROWN_MUSHROOM).defaultBlockState(), 2);
                return true;
            }
            if (mossy && random.nextFloat() < 0.4F) {
                level.setBlock(pos.below(), Blocks.MOSS_BLOCK.defaultBlockState(), 2);
                FeatureUtil.setGrounded(level, pos, Blocks.MOSS_CARPET.defaultBlockState(), 2);
                return true;
            }
            return false;
        }
    }

    /**
     * A small, shallow woodland pond with a clay bottom and a few lily pads.
     * It only digs where the ground is level all around, so the water can never run off.
     */
    public static class Pond extends Feature<NoneFeatureConfiguration> {
        public Pond(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        private static boolean solid(WorldGenLevel level, int x, int y, int z) {
            BlockPos pos = new BlockPos(x, y, z);
            return !level.isEmptyBlock(pos) && level.getFluidState(pos).isEmpty();
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            int cx = context.origin().getX();
            int cz = context.origin().getZ();
            int cy = groundY(level, cx, cz);

            var biome = level.getBiome(new BlockPos(cx, cy, cz));
            if (!(biome.is(NTBiomes.BLUEBELL_WOODS) || biome.is(BiomeTags.IS_FOREST))   // Bluebell Woods and the vanilla forests
                    || !level.getBlockState(new BlockPos(cx, cy - 1, cz)).is(BlockTags.DIRT)) {
                return false;
            }

            int rx = 2 + random.nextInt(3);
            int rz = 2 + random.nextInt(3);

            // 1. Look first: level ground all around, solid underneath, no water or trees in the way
            for (int dx = -rx - 2; dx <= rx + 2; dx++) {
                for (int dz = -rz - 2; dz <= rz + 2; dz++) {
                    double reach = sq(dx / (rx + 1.5)) + sq(dz / (rz + 1.5));
                    if (reach > 1) {
                        continue;
                    }
                    int x = cx + dx;
                    int z = cz + dz;
                    int gy = groundY(level, x, z);
                    if (gy < cy || gy > cy + 1 || !level.getBlockState(new BlockPos(x, gy - 1, z)).is(BlockTags.DIRT)) {
                        return false;
                    }
                    if (reach <= 0.8 && (!solid(level, x, cy - 2, z) || !solid(level, x, cy - 3, z))) {
                        return false;
                    }
                }
            }

            // 2. Dig
            java.util.List<BlockPos> wet = new java.util.ArrayList<>();
            for (int dx = -rx; dx <= rx; dx++) {
                for (int dz = -rz; dz <= rz; dz++) {
                    double reach = sq(dx / (double) rx) + sq(dz / (double) rz) + (random.nextDouble() - 0.5) * 0.3;
                    int x = cx + dx;
                    int z = cz + dz;
                    if (reach > 1 || groundY(level, x, z) != cy) {
                        continue;
                    }
                    boolean deep = reach < 0.35;
                    BlockPos top = new BlockPos(x, cy - 1, z);
                    level.setBlock(top, Blocks.WATER.defaultBlockState(), 2);
                    wet.add(top);
                    if (deep) {
                        level.setBlock(top.below(), Blocks.WATER.defaultBlockState(), 2);
                        wet.add(top.below());
                        level.setBlock(top.below(2), Blocks.CLAY.defaultBlockState(), 2);
                    } else {
                        level.setBlock(top.below(), Blocks.CLAY.defaultBlockState(), 2);
                    }
                    if (random.nextFloat() < 0.12F) {
                        level.setBlock(top.above(), Blocks.LILY_PAD.defaultBlockState(), 2);
                    }
                }
            }
            FeatureUtil.sealWater(level, wet, Blocks.DIRT.defaultBlockState());
            return true;
        }

        private static double sq(double v) {
            return v * v;
        }
    }

    /**
     * A rare, crumbling ring of mossy stone pillars around a little altar with a blue flower on it.
     * Only built on level ground.
     */
    public static class Ruin extends Feature<NoneFeatureConfiguration> {
        // The eight pillar spots around the middle
        private static final int[][] PILLARS = {{4, 0}, {3, 3}, {0, 4}, {-3, 3}, {-4, 0}, {-3, -3}, {0, -4}, {3, -3}};

        public Ruin(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            int cx = context.origin().getX();
            int cz = context.origin().getZ();
            int cy = groundY(level, cx, cz);

            if (!level.getBiome(new BlockPos(cx, cy, cz)).is(NTBiomes.BLUEBELL_WOODS)) {
                return false;
            }

            // Only on level, dry, grassy ground
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    if (dx * dx + dz * dz > 30) {
                        continue;
                    }
                    int gy = groundY(level, cx + dx, cz + dz);
                    if (gy < cy - 1 || gy > cy + 1
                            || !level.getBlockState(new BlockPos(cx + dx, gy - 1, cz + dz)).is(BlockTags.DIRT)) {
                        return false;
                    }
                }
            }

            // Cracked mossy floor in the middle
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos floor = new BlockPos(cx + dx, cy - 1, cz + dz);
                    level.setBlock(floor, (random.nextInt(3) == 0 ? Blocks.CRACKED_STONE_BRICKS : Blocks.MOSSY_STONE_BRICKS).defaultBlockState(), 2);
                    clearAbove(level, floor.above());
                    if ((dx != 0 || dz != 0) && random.nextBoolean()) {
                        FeatureUtil.setGrounded(level, floor.above(), Blocks.MOSS_CARPET.defaultBlockState(), 2);
                    }
                }
            }

            // The altar
            level.setBlock(new BlockPos(cx, cy, cz), Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 2);
            level.setBlock(new BlockPos(cx, cy + 1, cz), Blocks.POTTED_CORNFLOWER.defaultBlockState(), 2);

            // The pillars, some of them broken
            for (int[] spot : PILLARS) {
                int height = random.nextFloat() < 0.25F ? 1 : 2 + random.nextInt(3);
                int x = cx + spot[0];
                int z = cz + spot[1];
                int base = groundY(level, x, z);
                for (int y = 0; y < height; y++) {
                    BlockPos pos = new BlockPos(x, base + y, z);
                    BlockState there = level.getBlockState(pos);
                    if (there.isAir() || there.canBeReplaced()) {
                        level.setBlock(pos, pillarBlock(random).defaultBlockState(), 2);
                    }
                }
                if (height >= 3 && random.nextBoolean()) {
                    BlockPos cap = new BlockPos(x, base + height, z);
                    if (level.isEmptyBlock(cap)) {
                        level.setBlock(cap, Blocks.MOSSY_STONE_BRICK_SLAB.defaultBlockState(), 2);
                    }
                }
            }
            return true;
        }

        private static void clearAbove(WorldGenLevel level, BlockPos pos) {
            if (level.getBlockState(pos).canBeReplaced()) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            }
        }

        private static Block pillarBlock(RandomSource random) {
            int roll = random.nextInt(20);
            if (roll < 10) return Blocks.MOSSY_STONE_BRICKS;
            if (roll < 15) return Blocks.STONE_BRICKS;
            if (roll < 18) return Blocks.CRACKED_STONE_BRICKS;
            return Blocks.MOSSY_COBBLESTONE;
        }
    }
}
