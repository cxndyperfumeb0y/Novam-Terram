package net.candyperfumeboy.novamterram.worldgen.biome.features.cave;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Underground and rock-shape features of the limestone country:
 * <ul>
 *   <li>{@link Formations}: stalactites and stalagmites rooted in limestone, travertine, chalk or calcite</li>
 *   <li>{@link Flowstone}: calcite curtains hung from cave ceilings and sheets draped down cave walls</li>
 *   <li>{@link Terraces}: cascades of travertine pools on cave floors</li>
 *   <li>{@link NaturalBridge}: a rock span over a gully, ravine or river</li>
 *   <li>{@link ContactMarble}: rock baked one step further along the metamorphism chain beside lava</li>
 *   <li>{@link Dike}: thin dark sheets of basalt or serpentinite cutting across the rock</li>
 * </ul>
 * Every feature only reads and writes inside the 3x3 chunks around the one being generated (see {@link #in}).
 */
public final class CaveFeatures {
    private CaveFeatures() {}

    // ------------------------------------------------------------------------------------------
    // Shared helpers
    // ------------------------------------------------------------------------------------------

    /** Rock a limestone cave is made of. */
    static boolean isKarstRock(BlockState state) {
        return state.is(NTBlocks.LIMESTONE.rock.get()) || state.is(NTBlocks.TRAVERTINE.rock.get())
                || state.is(NTBlocks.CHALK.rock.get()) || state.is(Blocks.CALCITE);
    }

    /** True while a column is inside the chunks a feature may touch (the chunk it started in and its eight neighbours). */
    static boolean in(BlockPos origin, int x, int z) {
        return Math.abs((x >> 4) - (origin.getX() >> 4)) <= 1 && Math.abs((z >> 4) - (origin.getZ() >> 4)) <= 1;
    }

    /** Reads a block; anything out of reach counts as solid bedrock, so a feature that runs into it just stops. */
    static BlockState get(WorldGenLevel level, BlockPos origin, BlockPos pos) {
        if (!in(origin, pos.getX(), pos.getZ()) || level.isOutsideBuildHeight(pos)) {
            return Blocks.BEDROCK.defaultBlockState();
        }
        return level.getBlockState(pos);
    }

    static boolean set(WorldGenLevel level, BlockPos origin, BlockPos pos, BlockState state) {
        if (!in(origin, pos.getX(), pos.getZ()) || level.isOutsideBuildHeight(pos)) {
            return false;
        }
        level.setBlock(pos, state, 2);
        return true;
    }

    /** The first solid block this many steps away in a direction, if only air lies in between. */
    static BlockPos scan(WorldGenLevel level, BlockPos origin, BlockPos from, Direction dir, int max) {
        BlockPos.MutableBlockPos p = from.mutable();
        for (int i = 0; i < max; i++) {
            p.move(dir);
            BlockState state = get(level, origin, p);
            if (state.isAir()) {
                continue;
            }
            return state.isFaceSturdy(level, p, dir.getOpposite()) ? p.immutable() : null;
        }
        return null;
    }

    private static BlockState drip(Direction tip, DripstoneThickness thickness) {
        return Blocks.POINTED_DRIPSTONE.defaultBlockState()
                .setValue(PointedDripstoneBlock.TIP_DIRECTION, tip)
                .setValue(PointedDripstoneBlock.THICKNESS, thickness);
    }

    /** How many air blocks lie in a row from here, up to a limit. */
    private static int freeRun(WorldGenLevel level, BlockPos origin, BlockPos from, Direction dir, int limit) {
        int n = 0;
        BlockPos.MutableBlockPos p = from.mutable();
        while (n < limit && get(level, origin, p).isAir()) {
            n++;
            p.move(dir);
        }
        return n;
    }

    /** A pointed dripstone column growing away from its base block, the same shape vanilla's builds (base, middle, frustum, tip). */
    private static void growDrip(WorldGenLevel level, BlockPos origin, BlockPos first, Direction tip, int length) {
        BlockPos.MutableBlockPos p = first.mutable();
        for (int i = 0; i < length; i++) {
            int remaining = length - i;
            DripstoneThickness thickness = remaining == 1 ? DripstoneThickness.TIP
                    : remaining == 2 ? DripstoneThickness.FRUSTUM
                    : i == 0 ? DripstoneThickness.BASE : DripstoneThickness.MIDDLE;
            set(level, origin, p, drip(tip, thickness));
            p.move(tip);
        }
    }

    private static Direction randomSide(RandomSource random) {
        return Direction.Plane.HORIZONTAL.getRandomDirection(random);
    }

    // ------------------------------------------------------------------------------------------
    // Stalactites and stalagmites
    // ------------------------------------------------------------------------------------------

    /** Clusters of stalactites hung from limestone ceilings and stalagmites grown from limestone floors. */
    public static class Formations extends Feature<NoneFeatureConfiguration> {
        public Formations(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            BlockPos origin = context.origin();
            RandomSource random = context.random();
            if (!level.getBlockState(origin).isAir()) {
                return false;
            }
            boolean placed = false;
            BlockPos ceiling = scan(level, origin, origin, Direction.UP, 16);
            if (ceiling != null && isKarstRock(level.getBlockState(ceiling))) {
                placed |= grow(level, origin, random, ceiling, Direction.DOWN, 6);
            }
            BlockPos floor = scan(level, origin, origin, Direction.DOWN, 16);
            if (floor != null && isKarstRock(level.getBlockState(floor))) {
                placed |= grow(level, origin, random, floor, Direction.UP, 4);
            }
            return placed;
        }

        /** A tall formation on {@code base}, with a few smaller ones beside it; {@code tip} says which way they point. */
        private boolean grow(WorldGenLevel level, BlockPos origin, RandomSource random, BlockPos base, Direction tip, int maxLength) {
            int tall = 2 + random.nextInt(maxLength - 1);
            boolean placed = false;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx != 0 && dz != 0) {
                        continue;                                       // a plus-shaped cluster, not a square
                    }
                    boolean centre = dx == 0 && dz == 0;
                    if (!centre && random.nextFloat() > 0.55F) {
                        continue;
                    }
                    BlockPos root = base.offset(dx, 0, dz);
                    if (!isKarstRock(get(level, origin, root))) {
                        continue;
                    }
                    BlockPos first = root.relative(tip);
                    int room = freeRun(level, origin, first, tip, maxLength);
                    int length = Math.min(room, centre ? tall : 1 + random.nextInt(Math.max(1, tall - 1)));
                    if (length < 1) {
                        continue;
                    }
                    // Limestone-coloured roots: a patch of calcite around the base instead of vanilla's brown dripstone
                    if (random.nextFloat() < 0.5F) {
                        set(level, origin, root, Blocks.CALCITE.defaultBlockState());
                    }
                    growDrip(level, origin, first, tip, length);
                    placed = true;
                }
            }
            return placed;
        }
    }

    // ------------------------------------------------------------------------------------------
    // Flowstone
    // ------------------------------------------------------------------------------------------

    /** Frozen waterfalls of calcite: curtains hanging from the ceiling and sheets draped down the walls. */
    public static class Flowstone extends Feature<NoneFeatureConfiguration> {
        public Flowstone(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            BlockPos origin = context.origin();
            RandomSource random = context.random();
            if (!level.getBlockState(origin).isAir()) {
                return false;
            }
            return random.nextBoolean() ? curtain(level, origin, random) : drape(level, origin, random);
        }

        /** A thin hanging sheet, longest in the middle, with a dripstone tip on some of its longest strands. */
        private boolean curtain(WorldGenLevel level, BlockPos origin, RandomSource random) {
            BlockPos ceiling = scan(level, origin, origin, Direction.UP, 16);
            if (ceiling == null || !isKarstRock(level.getBlockState(ceiling))) {
                return false;
            }
            Direction along = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
            int width = 3 + random.nextInt(5);
            int longest = 2 + random.nextInt(4);
            BlockPos start = ceiling.relative(along.getOpposite(), width / 2);
            boolean placed = false;
            for (int i = 0; i < width; i++) {
                BlockPos root = start.relative(along, i);
                if (!isKarstRock(get(level, origin, root)) || !get(level, origin, root.below()).isAir()) {
                    continue;
                }
                double shape = Math.sin(Math.PI * (i + 0.5) / width);
                int length = Math.max(1, (int) Math.round(longest * shape) + random.nextInt(2));
                BlockPos.MutableBlockPos p = root.below().mutable();
                int placedHere = 0;
                for (int k = 0; k < length && get(level, origin, p).isAir(); k++) {
                    boolean lime = k > 0 && random.nextFloat() < 0.25F;
                    set(level, origin, p, (lime ? NTBlocks.LIMESTONE.rock.get() : Blocks.CALCITE).defaultBlockState());
                    placedHere++;
                    p.move(Direction.DOWN);
                }
                if (placedHere >= 2 && get(level, origin, p).isAir() && random.nextFloat() < 0.5F) {
                    set(level, origin, p, drip(Direction.DOWN, DripstoneThickness.TIP));
                }
                placed |= placedHere > 0;
            }
            return placed;
        }

        /** Calcite laid over a wall in streaks, like mineral water that has run down the rock and dried. */
        private boolean drape(WorldGenLevel level, BlockPos origin, RandomSource random) {
            Direction toWall = randomSide(random);
            BlockPos front = null;
            for (int i = 1; i <= 6; i++) {
                BlockPos p = origin.relative(toWall, i);
                BlockState state = get(level, origin, p);
                if (!state.isAir()) {
                    if (isKarstRock(state)) {
                        front = origin.relative(toWall, i - 1);
                    }
                    break;
                }
            }
            if (front == null) {
                return false;
            }
            Direction across = toWall.getClockWise();
            boolean placed = false;
            for (int j = -1; j <= 1; j++) {
                BlockPos column = front.relative(across, j);
                // Climb to the top of the wall here, then lay the streak from the top down
                int top = 0;
                while (top < 6 && get(level, origin, column.above(top + 1)).isAir()
                        && isKarstRock(get(level, origin, column.above(top + 1).relative(toWall)))) {
                    top++;
                }
                int length = Math.max(1, top - (j == 0 ? 0 : 1) - random.nextInt(2));
                for (int k = 0; k <= length; k++) {
                    BlockPos p = column.above(top - k);
                    if (!get(level, origin, p).isAir() || !isKarstRock(get(level, origin, p.relative(toWall)))) {
                        continue;
                    }
                    set(level, origin, p, Blocks.CALCITE.defaultBlockState());
                    placed = true;
                }
            }
            return placed;
        }
    }

    // ------------------------------------------------------------------------------------------
    // Travertine terraces
    // ------------------------------------------------------------------------------------------

    /**
     * A staircase of shallow travertine pools on a cave floor, each a step lower than the last, like the
     * terraces mineral springs build. Each pool is ringed by a travertine lip, so the water stays put.
     */
    public static class Terraces extends Feature<NoneFeatureConfiguration> {
        public Terraces(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            BlockPos origin = context.origin();
            RandomSource random = context.random();
            if (!level.getBlockState(origin).isAir()) {
                return false;
            }
            BlockPos floor = scan(level, origin, origin, Direction.DOWN, 10);
            if (floor == null || !isKarstRock(level.getBlockState(floor))) {
                return false;
            }
            Direction dir = randomSide(random);
            int basins = 3 + random.nextInt(3);
            int x = floor.getX();
            int z = floor.getZ();
            int y = floor.getY() + 1;               // the water level of the first pool
            double previous = 0;
            int built = 0;
            for (int b = 0; b < basins; b++) {
                double r = 2.3 + random.nextDouble() * 1.7;
                if (b > 0) {
                    int step = (int) Math.round(previous + r + 2.8);
                    x += dir.getStepX() * step;
                    z += dir.getStepZ() * step;
                    y -= 1;
                }
                if (!pool(level, origin, random, x, y, z, r)) {
                    break;
                }
                previous = r;
                built++;
            }
            return built > 0;
        }

        /** One pool: a floor, water on it, and a lip all round. Returns false (and builds nothing) if the spot is no good. */
        private boolean pool(WorldGenLevel level, BlockPos origin, RandomSource random, int cx, int y, int cz, double r) {
            double reach = r + 1.2;
            int span = (int) Math.ceil(reach);
            int columns = 0;
            int bad = 0;
            // Look first: room overhead, and ground no more than a few blocks under the water level
            for (int dx = -span; dx <= span; dx++) {
                for (int dz = -span; dz <= span; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz);
                    if (d > reach) {
                        continue;
                    }
                    columns++;
                    BlockPos at = new BlockPos(cx + dx, y, cz + dz);
                    boolean inside = d <= r;
                    boolean roomAbove = get(level, origin, at.above()).isAir() && (!inside || get(level, origin, at).isAir());
                    BlockPos ground = scan(level, origin, at.above(2), Direction.DOWN, 8);
                    boolean groundOk = ground != null && ground.getY() <= y - 1 && ground.getY() >= y - 6;
                    if (!roomAbove || !groundOk) {
                        bad++;
                    }
                }
            }
            if (bad * 100 > columns * 15) {
                return false;
            }
            BlockState travertine = NTBlocks.TRAVERTINE.rock.get().defaultBlockState();
            for (int dx = -span; dx <= span; dx++) {
                for (int dz = -span; dz <= span; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz);
                    if (d > reach) {
                        continue;
                    }
                    BlockPos at = new BlockPos(cx + dx, y, cz + dz);
                    if (d <= r) {
                        set(level, origin, at, Blocks.WATER.defaultBlockState());
                        set(level, origin, at.below(), travertine);
                        support(level, origin, at.below(2), travertine);
                    } else {
                        set(level, origin, at, travertine);
                        support(level, origin, at.below(), travertine);
                        if (random.nextFloat() < 0.15F && get(level, origin, at.above()).isAir()) {
                            set(level, origin, at.above(), travertine);
                        }
                    }
                }
            }
            return true;
        }

        /** Builds travertine down through any gap until it meets solid ground. */
        private void support(WorldGenLevel level, BlockPos origin, BlockPos from, BlockState state) {
            BlockPos.MutableBlockPos p = from.mutable();
            for (int i = 0; i < 8; i++) {
                BlockState here = get(level, origin, p);
                if (!here.isAir() && !here.canBeReplaced()) {
                    return;
                }
                set(level, origin, p, state);
                p.move(Direction.DOWN);
            }
        }
    }

    // ------------------------------------------------------------------------------------------
    // Natural bridge
    // ------------------------------------------------------------------------------------------

    /**
     * A span of limestone (or travertine) across a gully, ravine or river, thick at both ends and thin in the
     * middle. It looks along a random line from the ground it stands on for a gap with solid ground on the far
     * side, and does nothing if there is none.
     */
    public static class NaturalBridge extends Feature<NoneFeatureConfiguration> {
        private static final int LOOK = 14;      // how far to look; the feature may not leave the 3x3 chunks

        public NaturalBridge(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        private static int floorY(WorldGenLevel level, BlockPos origin, int x, int z) {
            if (!in(origin, x, z)) {
                return Integer.MIN_VALUE;
            }
            return level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            BlockPos origin = context.origin();
            RandomSource random = context.random();
            int y0 = origin.getY();                  // the empty block above the ground we stand on
            Direction dir = randomSide(random);
            Direction side = dir.getClockWise();
            int x = origin.getX();
            int z = origin.getZ();

            int start = -1;
            int end = -1;
            for (int k = 1; k <= LOOK; k++) {
                int h = floorY(level, origin, x + dir.getStepX() * k, z + dir.getStepZ() * k);
                if (h == Integer.MIN_VALUE) {
                    return false;
                }
                boolean low = h <= y0 - 4;
                if (start < 0) {
                    if (low) {
                        start = k;
                    } else if (h > y0 + 2) {
                        return false;
                    }
                } else if (!low) {
                    if (h >= y0 - 2 && h <= y0 + 2) {
                        end = k;
                        break;
                    }
                    return false;
                }
            }
            if (start < 1 || end < 0) {
                return false;
            }
            int gap = end - start;
            if (gap < 5 || gap > 12) {
                return false;
            }
            // Both ends need ground on their sides too, or the bridge would stand on a pillar of nothing
            for (int k : new int[]{start - 1, end}) {
                for (int w = -1; w <= 1; w += 2) {
                    int h = floorY(level, origin, x + dir.getStepX() * k + side.getStepX() * w, z + dir.getStepZ() * k + side.getStepZ() * w);
                    if (h == Integer.MIN_VALUE || h < y0 - 3 || h > y0 + 3) {
                        return false;
                    }
                }
            }

            BlockState rock = (random.nextFloat() < 0.7F ? NTBlocks.LIMESTONE : NTBlocks.TRAVERTINE).rock.get().defaultBlockState();
            int first = start - 1;
            int span = end - first;                 // columns from one end to the other
            for (int k = first; k <= end; k++) {
                double centre = Math.abs(2.0 * (k - first) / span - 1.0);       // 0 in the middle, 1 at the ends
                int thickness = 2 + (int) Math.round(2.6 * centre * centre);
                boolean abutment = k == first || k == end;
                for (int w = -1; w <= 1; w++) {
                    if (w != 0 && abutment && random.nextFloat() < 0.25F) {
                        continue;                   // ragged corners
                    }
                    BlockPos top = new BlockPos(x + dir.getStepX() * k + side.getStepX() * w, y0 - 1,
                            z + dir.getStepZ() * k + side.getStepZ() * w);
                    for (int d = 0; d < thickness; d++) {
                        BlockPos p = top.below(d);
                        BlockState existing = get(level, origin, p);
                        if (existing.isAir() || existing.canBeReplaced() || existing.is(BlockTags.LEAVES)
                                || existing.is(BlockTags.LOGS) || existing.getFluidState().is(FluidTags.WATER)
                                || (abutment && FeatureUtil.isTerrain(existing))) {
                            set(level, origin, p, rock);
                        }
                    }
                    if (abutment) {
                        // Carry the end down to solid ground
                        BlockPos.MutableBlockPos p = top.below(thickness).mutable();
                        for (int d = 0; d < 10; d++) {
                            BlockState existing = get(level, origin, p);
                            if (!existing.isAir() && !existing.canBeReplaced() && existing.getFluidState().isEmpty()) {
                                break;
                            }
                            set(level, origin, p, rock);
                            p.move(Direction.DOWN);
                        }
                    }
                    // Clear anything growing over the deck
                    for (int up = 1; up <= 3; up++) {
                        BlockPos p = top.above(up);
                        BlockState existing = get(level, origin, p);
                        if (existing.is(BlockTags.LEAVES) || existing.is(BlockTags.LOGS) || existing.canBeReplaced()) {
                            set(level, origin, p, Blocks.AIR.defaultBlockState());
                        }
                    }
                }
            }
            return true;
        }
    }

    // ------------------------------------------------------------------------------------------
    // Contact marble
    // ------------------------------------------------------------------------------------------

    /**
     * Heat and pressure change rock: next to lava, each of our rocks becomes the next one in the
     * metamorphism chain (the same steps the furnace recipes make). The feature walks over the chunk looking
     * for lava, then changes rock within three blocks of it: always within two, half of the time at three.
     */
    public static class ContactMarble extends Feature<NoneFeatureConfiguration> {
        private static Map<Block, Block> next;

        public ContactMarble(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        private static Map<Block, Block> chain() {
            if (next == null) {
                Map<Block, Block> map = new HashMap<>();
                map.put(NTBlocks.LIMESTONE.rock.get(), NTBlocks.MARBLE.rock.get());
                map.put(NTBlocks.CHALK.rock.get(), NTBlocks.LIMESTONE.rock.get());
                map.put(NTBlocks.TRAVERTINE.rock.get(), NTBlocks.LIMESTONE.rock.get());
                map.put(NTBlocks.SHALE.rock.get(), NTBlocks.SLATE.rock.get());
                map.put(NTBlocks.SLATE.rock.get(), NTBlocks.GNEISS.rock.get());
                map.put(NTBlocks.SERPENTINITE.rock.get(), NTBlocks.SOAPSTONE.rock.get());
                next = map;
            }
            return next;
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            BlockPos origin = context.origin();           // the corner of the chunk, at the bottom of the world
            RandomSource random = context.random();
            Map<Block, Block> chain = chain();
            Set<Long> done = new HashSet<>();
            boolean changed = false;
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            int top = Math.min(level.getMaxBuildHeight() - 1, 40);
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    for (int y = level.getMinBuildHeight(); y <= top; y++) {
                        p.set(origin.getX() + x, y, origin.getZ() + z);
                        if (level.getBlockState(p).getFluidState().is(FluidTags.LAVA)) {
                            changed |= bake(level, origin, random, chain, done, p.immutable());
                        }
                    }
                }
            }
            return changed;
        }

        private boolean bake(WorldGenLevel level, BlockPos origin, RandomSource random, Map<Block, Block> chain,
                             Set<Long> done, BlockPos lava) {
            boolean changed = false;
            for (int dx = -3; dx <= 3; dx++) {
                for (int dy = -3; dy <= 3; dy++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        int d2 = dx * dx + dy * dy + dz * dz;
                        if (d2 > 9) {
                            continue;
                        }
                        BlockPos at = lava.offset(dx, dy, dz);
                        if (!in(origin, at.getX(), at.getZ()) || done.contains(at.asLong())) {
                            continue;
                        }
                        Block target = chain.get(level.getBlockState(at).getBlock());
                        if (target == null || (d2 > 5 && random.nextBoolean())) {
                            continue;
                        }
                        level.setBlock(at, target.defaultBlockState(), 2);
                        done.add(at.asLong());
                        changed = true;
                    }
                }
            }
            return changed;
        }
    }

    // ------------------------------------------------------------------------------------------
    // Dikes
    // ------------------------------------------------------------------------------------------

    /**
     * A dike: magma that filled a crack and set as a dark sheet, here smooth basalt or serpentinite. It is a
     * tall, thin, lens-shaped slab at a random angle that leans a little and wobbles, and it only replaces
     * ordinary stone, so it shows on cave walls and wherever the ground has been cut away.
     */
    public static class Dike extends Feature<BlockStateConfiguration> {
        public Dike(Codec<BlockStateConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<BlockStateConfiguration> context) {
            WorldGenLevel level = context.level();
            BlockPos origin = context.origin();
            RandomSource random = context.random();
            BlockState material = context.config().state;

            double angle = random.nextDouble() * Math.PI;
            double sx = Math.cos(angle);
            double sz = Math.sin(angle);
            double nx = -sz;
            double nz = sx;
            int length = 12 + random.nextInt(11);
            int height = 8 + random.nextInt(9);
            double lean = (random.nextDouble() - 0.5) * 0.8;
            double phase = random.nextDouble() * 6.28;
            boolean thickAlongX = Math.abs(nx) > Math.abs(nz);

            boolean placed = false;
            for (int h = -height; h <= height; h++) {
                double f = 1.0 - (double) (h * h) / (height * height);
                int half = (int) (length * Math.sqrt(Math.max(0, f)));
                for (int t = -half; t <= half; t++) {
                    double off = lean * h + 1.2 * Math.sin(t * 0.25 + h * 0.15 + phase);
                    int x = (int) Math.round(origin.getX() + sx * t + nx * off);
                    int z = (int) Math.round(origin.getZ() + sz * t + nz * off);
                    BlockPos pos = new BlockPos(x, origin.getY() + h, z);
                    placed |= cut(level, origin, pos, material);
                    placed |= cut(level, origin, thickAlongX ? pos.east() : pos.south(), material);
                }
            }
            return placed;
        }

        private static boolean cut(WorldGenLevel level, BlockPos origin, BlockPos pos, BlockState material) {
            BlockState existing = get(level, origin, pos);
            if (existing.is(BlockTags.STONE_ORE_REPLACEABLES) || existing.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES)) {
                return set(level, origin, pos, material);
            }
            return false;
        }
    }
}
