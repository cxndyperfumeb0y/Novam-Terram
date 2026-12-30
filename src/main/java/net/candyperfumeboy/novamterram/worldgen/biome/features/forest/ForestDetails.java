package net.candyperfumeboy.novamterram.worldgen.biome.features.forest;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Small details for the woodland biomes: giant hollow logs, mossy stumps, and bee-keeper's flower meadows.
 * All of them look at the ground first and only build on reasonably flat, dry soil with nothing in the way.
 */
public final class ForestDetails {
    private ForestDetails() {}

    /** Birch logs in the birch forests, dark oak in the Dark Forest, oak everywhere else. */
    private static Block logFor(WorldGenLevel level, BlockPos pos) {
        var biome = level.getBiome(pos);
        if (biome.is(Biomes.DARK_FOREST)) return Blocks.DARK_OAK_LOG;
        return biome.is(Biomes.BIRCH_FOREST) || biome.is(Biomes.OLD_GROWTH_BIRCH_FOREST) ? Blocks.BIRCH_LOG : Blocks.OAK_LOG;
    }

    /** Podzol, except in the Dark Forest (update 154), which has none: coarse dirt takes its place there. */
    private static Block podzolFor(WorldGenLevel level, BlockPos pos) {
        return level.getBiome(pos).is(Biomes.DARK_FOREST) ? Blocks.COARSE_DIRT : Blocks.PODZOL;
    }

    private static boolean dryDirt(WorldGenLevel level, int x, int groundY, int z) {
        return level.getBlockState(new BlockPos(x, groundY - 1, z)).is(BlockTags.DIRT)
                && level.getFluidState(new BlockPos(x, groundY, z)).isEmpty();
    }

    private static void clearAndSet(WorldGenLevel level, BlockPos pos, BlockState state) {
        BlockState there = level.getBlockState(pos);
        if (FeatureUtil.canReplace(there) || there.is(BlockTags.LEAVES)) {
            level.setBlock(pos, state, 2);
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    /**
     * A giant fallen log, three blocks wide and three high, with a tunnel through it that can be walked into.
     * Moss and mushrooms grow on top, and its ends are broken and crumbling.
     */
    public static class HollowLog extends Feature<NoneFeatureConfiguration> {
        public HollowLog(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();

            Direction along = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
            Direction side = along.getClockWise();
            int length = 6 + random.nextInt(4);
            int start = -length / 2;
            int baseY = FeatureUtil.groundY(level, origin.getX(), origin.getZ());

            // Look first: flat dry soil under the whole log, and no tree trunks where it would lie
            for (int i = 0; i < length; i++) {
                for (int s = -1; s <= 1; s++) {
                    BlockPos col = origin.relative(along, start + i).relative(side, s);
                    int g = FeatureUtil.groundY(level, col.getX(), col.getZ());
                    if (Math.abs(g - baseY) > 1 || !dryDirt(level, col.getX(), g, col.getZ())) {
                        return false;
                    }
                    for (int up = 0; up <= 3; up++) {
                        if (level.getBlockState(new BlockPos(col.getX(), baseY + up, col.getZ())).is(BlockTags.LOGS)) {
                            return false;
                        }
                    }
                }
            }

            BlockState log = logFor(level, origin).defaultBlockState().setValue(RotatedPillarBlock.AXIS, along.getAxis());
            for (int i = 0; i < length; i++) {
                boolean end = i == 0 || i == length - 1;
                boolean nearEnd = i == 1 || i == length - 2;
                for (int s = -1; s <= 1; s++) {
                    BlockPos base = new BlockPos(origin.getX(), baseY, origin.getZ()).relative(along, start + i).relative(side, s);
                    if (FeatureUtil.canReplace(level.getBlockState(base.below()))) {
                        level.setBlock(base.below(), Blocks.DIRT.defaultBlockState(), 2);
                    }
                    for (int up = 0; up <= 2; up++) {
                        BlockPos p = base.above(up);
                        boolean tunnel = s == 0 && up < 2;
                        if (tunnel) {
                            clearAndSet(level, p, Blocks.AIR.defaultBlockState());
                            continue;
                        }
                        // The ends are broken: some of the wall is missing
                        if ((end && random.nextFloat() < 0.35F) || (nearEnd && random.nextFloat() < 0.08F)) {
                            continue;
                        }
                        clearAndSet(level, p, log);
                    }
                    if (s == 0) {   // the floor inside: damp earth and moss
                        float roll = random.nextFloat();
                        level.setBlock(base.below(), (roll < 0.4F ? Blocks.MOSS_BLOCK : roll < 0.7F ? podzolFor(level, base) : Blocks.ROOTED_DIRT).defaultBlockState(), 2);
                    }
                    // Moss and the odd mushroom on the roof
                    BlockPos top = base.above(3);
                    if (level.isEmptyBlock(top)) {
                        float roll = random.nextFloat();
                        if (roll < 0.35F) {
                            FeatureUtil.setGrounded(level, top, Blocks.MOSS_CARPET.defaultBlockState(), 2);
                        } else if (roll < 0.45F) {
                            level.setBlock(top, (random.nextBoolean() ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM).defaultBlockState(), 2);
                        }
                    }
                }
            }
            return true;
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    /** A tree stump one or two blocks high, with moss and mushrooms on top and roots and podzol around its foot. */
    public static class Stump extends Feature<NoneFeatureConfiguration> {
        public Stump(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();

            int r = random.nextInt(3) == 0 ? 2 : 1;
            int limit = r * r + (r == 2 ? 1 : 0);
            int baseY = FeatureUtil.groundY(level, origin.getX(), origin.getZ());

            for (int dx = -r - 1; dx <= r + 1; dx++) {
                for (int dz = -r - 1; dz <= r + 1; dz++) {
                    int x = origin.getX() + dx;
                    int z = origin.getZ() + dz;
                    int g = FeatureUtil.groundY(level, x, z);
                    int d2 = dx * dx + dz * dz;
                    if (d2 <= limit && (Math.abs(g - baseY) > 1 || !dryDirt(level, x, g, z)
                            || level.getBlockState(new BlockPos(x, baseY, z)).is(BlockTags.LOGS))) {
                        return false;
                    }
                }
            }

            BlockState log = logFor(level, origin).defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
            for (int dx = -r - 1; dx <= r + 1; dx++) {
                for (int dz = -r - 1; dz <= r + 1; dz++) {
                    int d2 = dx * dx + dz * dz;
                    BlockPos base = new BlockPos(origin.getX() + dx, baseY, origin.getZ() + dz);
                    if (d2 <= limit) {
                        int height = d2 <= 1 && random.nextBoolean() ? 2 : 1;
                        for (int up = 0; up < height; up++) {
                            clearAndSet(level, base.above(up), log);
                        }
                        BlockPos top = base.above(height);
                        float roll = random.nextFloat();
                        if (roll < 0.4F && level.isEmptyBlock(top)) {
                            FeatureUtil.setGrounded(level, top, Blocks.MOSS_CARPET.defaultBlockState(), 2);
                        } else if (roll < 0.55F && level.isEmptyBlock(top)) {
                            level.setBlock(top, (random.nextBoolean() ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM).defaultBlockState(), 2);
                        }
                    } else if (random.nextFloat() < 0.65F && level.getBlockState(base.below()).is(BlockTags.DIRT)) {
                        // roots and podzol at its foot
                        float roll = random.nextFloat();
                        level.setBlock(base.below(), (roll < 0.4F ? podzolFor(level, base) : roll < 0.7F ? Blocks.ROOTED_DIRT : Blocks.COARSE_DIRT).defaultBlockState(), 2);
                    }
                }
            }
            return true;
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    private static final Block[] MEADOW_FLOWERS = {
            Blocks.DANDELION, Blocks.POPPY, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.AZURE_BLUET, Blocks.ALLIUM,
            Blocks.LILY_OF_THE_VALLEY, Blocks.RED_TULIP, Blocks.PINK_TULIP, Blocks.ORANGE_TULIP, Blocks.WHITE_TULIP,
            Blocks.SHORT_GRASS};
    private static final Block[] TALL_FLOWERS = {Blocks.LILAC, Blocks.PEONY, Blocks.ROSE_BUSH, Blocks.SUNFLOWER};

    /**
     * A bee-keeper's meadow: a dense circle of wildflowers with three or four beehives on fence posts around a tall
     * flower in the middle, each hive already holding a few bees.
     */
    public static class Apiary extends Feature<NoneFeatureConfiguration> {
        public Apiary(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();
            int baseY = FeatureUtil.groundY(level, origin.getX(), origin.getZ());

            // Look first: flat dry soil, and no trunks in the way
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    if (dx * dx + dz * dz > 18) continue;
                    int x = origin.getX() + dx;
                    int z = origin.getZ() + dz;
                    int g = FeatureUtil.groundY(level, x, z);
                    if (Math.abs(g - baseY) > 1 || !dryDirt(level, x, g, z)
                            || level.getBlockState(new BlockPos(x, baseY, z)).is(BlockTags.LOGS)
                            || level.getBlockState(new BlockPos(x, baseY + 1, z)).is(BlockTags.LOGS)) {
                        return false;
                    }
                }
            }

            // The flowers: thick near the middle, thinning out
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    int d2 = dx * dx + dz * dz;
                    if (d2 > 17 || random.nextFloat() > 0.8F - d2 * 0.03F) continue;
                    int x = origin.getX() + dx;
                    int z = origin.getZ() + dz;
                    BlockPos pos = new BlockPos(x, FeatureUtil.groundY(level, x, z), z);
                    if (!level.isEmptyBlock(pos) && !level.getBlockState(pos).canBeReplaced()) continue;
                    if (random.nextFloat() < 0.12F && level.isEmptyBlock(pos.above())) {
                        DoublePlantBlock.placeAt(level, TALL_FLOWERS[random.nextInt(TALL_FLOWERS.length)].defaultBlockState(), pos, 2);
                    } else {
                        level.setBlock(pos, MEADOW_FLOWERS[random.nextInt(MEADOW_FLOWERS.length)].defaultBlockState(), 2);
                    }
                }
            }

            // A sunflower in the middle
            BlockPos centre = new BlockPos(origin.getX(), baseY, origin.getZ());
            if (level.isEmptyBlock(centre.above()) || level.getBlockState(centre).canBeReplaced()) {
                DoublePlantBlock.placeAt(level, Blocks.SUNFLOWER.defaultBlockState(), centre, 2);
            }

            // The hives, evenly spaced round the middle, each on a fence post and facing in
            int hives = 3 + random.nextInt(2);
            double twist = random.nextDouble() * Math.PI * 2;
            for (int k = 0; k < hives; k++) {
                double angle = twist + k * (Math.PI * 2 / hives);
                int dx = (int) Math.round(Math.cos(angle) * 3);
                int dz = (int) Math.round(Math.sin(angle) * 3);
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                BlockPos post = new BlockPos(x, FeatureUtil.groundY(level, x, z), z);
                if (!level.isEmptyBlock(post) && !level.getBlockState(post).canBeReplaced()) continue;
                level.setBlock(post, Blocks.OAK_FENCE.defaultBlockState(), 2);
                BlockPos hive = post.above();
                Direction facing = Direction.getNearest(-dx, 0, -dz);
                clearAndSet(level, hive, Blocks.BEEHIVE.defaultBlockState().setValue(BeehiveBlock.FACING, facing));
                level.getBlockEntity(hive, BlockEntityType.BEEHIVE).ifPresent(entity -> {
                    int bees = 2 + random.nextInt(2);
                    for (int b = 0; b < bees; b++) {
                        entity.storeBee(BeehiveBlockEntity.Occupant.create(random.nextInt(599)));
                    }
                });
            }
            return true;
        }
    }

    /** Features may only touch about 8 blocks past the edge of the chunk they start in. */
    private static boolean within(BlockPos origin, int x, int z, int margin) {
        int minX = (origin.getX() >> 4) << 4;
        int minZ = (origin.getZ() >> 4) << 4;
        return x >= minX - margin && x <= minX + 15 + margin && z >= minZ - margin && z <= minZ + 15 + margin;
    }

    // ------------------------------------------------------------------------------------------------------------
    /**
     * A fairy ring: a circle of red and brown toadstools round a patch of podzol, with a little mossy stump in the
     * middle. A circle only goes where the ground is mostly flat, dry soil.
     */
    public static class MushroomRing extends Feature<NoneFeatureConfiguration> {
        public MushroomRing(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();
            int r = 3 + random.nextInt(2);
            int baseY = FeatureUtil.groundY(level, origin.getX(), origin.getZ());

            int good = 0;
            int total = 0;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dz * dz > r * r) continue;
                    total++;
                    int x = origin.getX() + dx;
                    int z = origin.getZ() + dz;
                    int g = FeatureUtil.groundY(level, x, z);
                    if (Math.abs(g - baseY) <= 1 && dryDirt(level, x, g, z)) good++;
                }
            }
            if (good < total * 0.8) {
                return false;
            }

            // Podzol floor
            for (int dx = -r + 1; dx <= r - 1; dx++) {
                for (int dz = -r + 1; dz <= r - 1; dz++) {
                    if (dx * dx + dz * dz > (r - 1) * (r - 1) || random.nextFloat() > 0.6F) continue;
                    int x = origin.getX() + dx;
                    int z = origin.getZ() + dz;
                    BlockPos ground = new BlockPos(x, FeatureUtil.groundY(level, x, z) - 1, z);
                    if (level.getBlockState(ground).is(BlockTags.DIRT)) {
                        level.setBlock(ground, podzolFor(level, ground).defaultBlockState(), 2);
                    }
                }
            }
            // The ring itself
            int points = r * 8;
            for (int k = 0; k < points; k++) {
                if (random.nextFloat() < 0.12F) continue;
                double angle = k * Math.PI * 2 / points;
                int x = origin.getX() + (int) Math.round(Math.cos(angle) * r);
                int z = origin.getZ() + (int) Math.round(Math.sin(angle) * r);
                BlockPos pos = new BlockPos(x, FeatureUtil.groundY(level, x, z), z);
                if (level.isEmptyBlock(pos) || level.getBlockState(pos).canBeReplaced()) {
                    level.setBlock(pos, (random.nextFloat() < 0.65F ? Blocks.RED_MUSHROOM : Blocks.BROWN_MUSHROOM).defaultBlockState(), 2);
                }
            }
            // A mossy stump in the middle
            BlockPos centre = new BlockPos(origin.getX(), baseY, origin.getZ());
            clearAndSet(level, centre, logFor(level, centre).defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
            if (level.isEmptyBlock(centre.above())) {
                FeatureUtil.setGrounded(level, centre.above(), random.nextBoolean() ? Blocks.MOSS_CARPET.defaultBlockState() : Blocks.BROWN_MUSHROOM.defaultBlockState(), 2);
            }
            return true;
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    /**
     * A little winding stream, one or two blocks wide and a few blocks deep, sunk into level ground, with a clay
     * bed and the odd reed on the bank. It ends wherever the ground rises, falls or turns to something other than soil,
     * so the water can never run off.
     */
    public static class Stream extends Feature<NoneFeatureConfiguration> {
        public Stream(Codec<NoneFeatureConfiguration> codec) {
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

    // ------------------------------------------------------------------------------------------------------------
    /**
     * A flower arch: two stripped birch posts joined by a stepped lintel, covered in leaves and flowering azalea
     * blossom, with wildflowers round its feet.
     */
    public static class Arch extends Feature<NoneFeatureConfiguration> {
        public Arch(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        private static BlockState leaf(RandomSource random) {
            Block block = random.nextFloat() < 0.55F ? Blocks.OAK_LEAVES : Blocks.FLOWERING_AZALEA_LEAVES;
            return block.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();
            Direction span = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;   // the direction the arch is wide in
            Direction thick = span.getClockWise();
            int baseY = FeatureUtil.groundY(level, origin.getX(), origin.getZ());

            for (int s = -3; s <= 3; s++) {
                for (int a = -1; a <= 1; a++) {
                    BlockPos col = origin.relative(span, s).relative(thick, a);
                    int g = FeatureUtil.groundY(level, col.getX(), col.getZ());
                    if (Math.abs(g - baseY) > 1 || !dryDirt(level, col.getX(), g, col.getZ())) {
                        return false;
                    }
                    for (int up = 0; up <= 5; up++) {
                        if (level.getBlockState(new BlockPos(col.getX(), baseY + up, col.getZ())).is(BlockTags.LOGS)) {
                            return false;
                        }
                    }
                }
            }

            BlockPos base = new BlockPos(origin.getX(), baseY, origin.getZ());
            BlockState post = Blocks.STRIPPED_BIRCH_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
            BlockState beam = Blocks.STRIPPED_BIRCH_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, span.getAxis());
            for (int s = -2; s <= 2; s += 4) {
                for (int up = 0; up <= 2; up++) {
                    clearAndSet(level, base.relative(span, s).above(up), post);
                }
            }
            for (int s = -2; s <= 2; s++) {
                clearAndSet(level, base.relative(span, s).above(3), beam);
            }
            clearAndSet(level, base.above(4), beam);

            // Leaves and blossom draped over the top and sides
            for (int s = -2; s <= 2; s++) {
                for (int a = -1; a <= 1; a += 2) {
                    if (random.nextFloat() < 0.65F) clearAndSet(level, base.relative(span, s).relative(thick, a).above(3), leaf(random));
                }
            }
            for (int s = -1; s <= 1; s += 2) {
                if (random.nextFloat() < 0.9F) clearAndSet(level, base.relative(span, s).above(4), leaf(random));
                for (int a = -1; a <= 1; a += 2) {
                    if (random.nextFloat() < 0.4F) clearAndSet(level, base.relative(span, s).relative(thick, a).above(4), leaf(random));
                }
            }
            for (int a = -1; a <= 1; a += 2) {
                if (random.nextFloat() < 0.55F) clearAndSet(level, base.relative(thick, a).above(4), leaf(random));
            }
            if (random.nextFloat() < 0.9F) clearAndSet(level, base.above(5), leaf(random));
            for (int s = -2; s <= 2; s += 4) {
                for (int a = -1; a <= 1; a += 2) {
                    if (random.nextFloat() < 0.5F) clearAndSet(level, base.relative(span, s).relative(thick, a).above(2), leaf(random));
                }
            }

            // Wildflowers round the feet
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (dx * dx + dz * dz > 10 || random.nextFloat() > 0.45F) continue;
                    int x = origin.getX() + dx;
                    int z = origin.getZ() + dz;
                    BlockPos pos = new BlockPos(x, FeatureUtil.groundY(level, x, z), z);
                    if (level.isEmptyBlock(pos) || level.getBlockState(pos).canBeReplaced()) {
                        level.setBlock(pos, MEADOW_FLOWERS[random.nextInt(MEADOW_FLOWERS.length - 1)].defaultBlockState(), 2);
                    }
                }
            }
            return true;
        }
    }
}
