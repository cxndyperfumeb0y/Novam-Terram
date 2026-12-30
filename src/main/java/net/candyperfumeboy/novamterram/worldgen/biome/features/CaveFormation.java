package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import java.util.HashSet;
import java.util.Set;

/**
 * Update 144: rock formations for the cave biomes, in the way dripstone makes stalagmites and stalactites: spikes, leaning spires,
 * columns from floor to ceiling, ragged curtains, balanced hoodoos and clusters. The origin is the free block next to the floor
 * (or ceiling); a formation is placed only if it is anchored on solid rock and has room.
 */
public class CaveFormation extends Feature<CaveFormationConfiguration> {
    public CaveFormation(Codec<CaveFormationConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<CaveFormationConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        CaveFormationConfiguration config = context.config();

        Direction grow = config.hanging() ? Direction.DOWN : Direction.UP;
        if (!free(level, origin) || !anchored(level, origin, grow)) return false;

        int length = between(random, config.minLength(), config.maxLength());
        double radius = between(random, config.minRadius(), config.maxRadius());
        int sign = grow.getStepY();

        Set<BlockPos> blocks = new HashSet<>();
        switch (config.shape()) {
            case SPIKE -> spike(blocks, origin, sign, length, radius, 0, 0);
            case LEAN -> {
                Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                int shift = Math.max(1, length / 3 + random.nextInt(2));
                spike(blocks, origin, sign, length, radius, lean.getStepX() * shift, lean.getStepZ() * shift);
            }
            case COLUMN -> {
                if (!column(level, blocks, origin, grow, length, radius, random)) return false;
            }
            case CLUSTER -> cluster(level, blocks, origin, grow, sign, length, radius, random);
            case CURTAIN -> curtain(level, blocks, origin, grow, sign, length, random);
            case HOODOO -> hoodoo(blocks, origin, sign, length, radius, random);
            case ARCH -> {
                if (config.hanging() || !arch(level, blocks, origin, length, (int) radius, Math.max(4, length / 2), random)) return false;
            }
            case BRIDGE -> {
                if (config.hanging() || !arch(level, blocks, origin, length, (int) radius, 2, random)) return false;
            }
        }
        if (blocks.isEmpty()) return false;

        // a formation may lose a little to what is already there, but not much
        Set<BlockPos> blocked = new HashSet<>();
        for (BlockPos pos : blocks) {
            if (!free(level, pos)) blocked.add(pos);
        }
        if (blocked.size() * 4 > blocks.size()) return false;
        blocks.removeAll(blocked);
        for (BlockPos pos : blocks) {
            BlockState state = config.blocks().getState(random, pos);
            level.setBlock(pos, state, 2);
        }
        return true;
    }

    private static int between(RandomSource random, int min, int max) {
        return max <= min ? min : min + random.nextInt(max - min + 1);
    }

    /** Free for rock: air or water or a small plant, never anything solid. */
    private static boolean free(WorldGenLevel level, BlockPos pos) {
        if (!level.ensureCanWrite(pos)) return false;
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.is(Blocks.WATER) || state.canBeReplaced();
    }

    /** True when the block behind {@code pos} (opposite to the way the formation grows) is solid rock to stand on or hang from. */
    private static boolean anchored(WorldGenLevel level, BlockPos pos, Direction grow) {
        BlockPos behind = pos.relative(grow.getOpposite());
        return level.getBlockState(behind).isFaceSturdy(level, behind, grow);
    }

    // ---- shapes ----------------------------------------------------------------------------------

    /** A cone: the radius shrinks to nothing at the tip; {@code shiftX/shiftZ} is how far the tip is out of line with the base. */
    private static void spike(Set<BlockPos> out, BlockPos base, int sign, int length, double radius, int shiftX, int shiftZ) {
        int reach = (int) Math.ceil(radius);
        for (int i = 0; i < length; i++) {
            double ri = radius * (1.0 - (double) i / length);
            int lx = Math.round((float) shiftX * i / length);
            int lz = Math.round((float) shiftZ * i / length);
            out.add(base.offset(lx, sign * i, lz));
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    if (dx * dx + dz * dz <= ri * ri + 0.25) {
                        out.add(base.offset(lx + dx, sign * i, lz + dz));
                    }
                }
            }
        }
    }

    /** Floor to ceiling, thin in the middle and flared at both ends. Needs solid rock at the far end within reach. */
    private static boolean column(WorldGenLevel level, Set<BlockPos> out, BlockPos origin, Direction grow, int maxLength, double radius, RandomSource random) {
        int reach = Math.max(maxLength, 6);
        int span = -1;
        for (int i = 1; i <= reach + 6; i++) {
            BlockPos at = origin.relative(grow, i);
            BlockState state = level.getBlockState(at);
            if (state.isFaceSturdy(level, at, grow.getOpposite())) {
                span = i;
                break;
            }
            if (!free(level, at)) return false;
        }
        if (span < 3 || span > reach + 6) return false;
        double thin = Math.max(0.5, radius - 1.4 - random.nextDouble());
        int wide = (int) Math.ceil(radius);
        for (int i = 0; i < span; i++) {
            double t = (i + 0.5) / span;
            double flare = Math.abs(2 * t - 1);
            double ri = thin + (radius - thin) * flare * flare;
            out.add(origin.relative(grow, i));
            for (int dx = -wide; dx <= wide; dx++) {
                for (int dz = -wide; dz <= wide; dz++) {
                    if (dx * dx + dz * dz <= ri * ri + 0.25) {
                        out.add(origin.relative(grow, i).offset(dx, 0, dz));
                    }
                }
            }
        }
        return true;
    }

    /** Three to five spikes of different sizes, each standing on whatever ground it finds close by. */
    private static void cluster(WorldGenLevel level, Set<BlockPos> out, BlockPos origin, Direction grow, int sign, int length, double radius, RandomSource random) {
        int count = 3 + random.nextInt(3);
        for (int k = 0; k < count; k++) {
            int ox = k == 0 ? 0 : (int) Math.round(Math.cos(k * 2.4) * (1.8 + random.nextDouble() * 1.8));
            int oz = k == 0 ? 0 : (int) Math.round(Math.sin(k * 2.4) * (1.8 + random.nextDouble() * 1.8));
            BlockPos start = null;
            for (int dy = 2; dy >= -3; dy--) {
                BlockPos at = origin.offset(ox, dy, oz);
                if (free(level, at) && anchored(level, at, grow)) {
                    start = at;
                    break;
                }
            }
            if (start == null) continue;
            int len = k == 0 ? length : Math.max(2, (int) (length * (0.3 + random.nextDouble() * 0.5)));
            double r = k == 0 ? radius : Math.max(1.0, radius - 1.0 - random.nextInt(2));
            spike(out, start, sign, len, r, 0, 0);
        }
    }

    /** A thin wall along x or z; its free edge is a wave, deepest in the middle, where it is longest. */
    private static void curtain(WorldGenLevel level, Set<BlockPos> out, BlockPos origin, Direction grow, int sign, int length, RandomSource random) {
        boolean alongX = random.nextBoolean();
        int width = 5 + random.nextInt(5);
        int half = width / 2;
        double phase = random.nextDouble() * Math.PI * 2;
        for (int k = -half; k <= half; k++) {
            double edge = 1.0 - Math.pow(Math.abs(k) / (half + 0.5), 2);
            double ripple = 0.65 + 0.35 * Math.sin(k * 1.3 + phase);
            int depth = Math.max(1, (int) Math.round(length * edge * ripple));
            BlockPos column = origin.offset(alongX ? k : 0, 0, alongX ? 0 : k);
            if (!anchored(level, column, grow)) continue;   // only where there is rock to hang from
            for (int d = 0; d < depth; d++) {
                BlockPos at = column.offset(0, sign * d, 0);
                if (!free(level, at)) break;
                out.add(at);
                if (d < depth - 1 && random.nextInt(5) == 0) {
                    out.add(at.offset(alongX ? 0 : 1, 0, alongX ? 1 : 0));   // a thicker patch now and then
                }
            }
        }
    }

    /**
     * A span from the floor here to the floor {@code length} blocks away, rising {@code rise} blocks in the middle. Both feet must stand on
     * solid ground, and the columns at the feet are filled down to it. Returns false if the far side has no floor.
     */
    private static boolean arch(WorldGenLevel level, Set<BlockPos> out, BlockPos origin, int length, int halfWidth, int rise, RandomSource random) {
        Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction side = dir.getClockWise();
        BlockPos far = origin.relative(dir, length);
        int farY = Integer.MIN_VALUE;
        for (int dy = 3; dy >= -4; dy--) {
            BlockPos at = far.offset(0, dy, 0);
            if (free(level, at) && anchored(level, at, Direction.UP)) {
                farY = at.getY();
                break;
            }
        }
        if (farY == Integer.MIN_VALUE) return false;
        for (int i = 0; i <= length; i++) {
            double t = (double) i / length;
            int baseY = origin.getY() + (int) Math.round((farY - origin.getY()) * t);
            int archY = baseY + (int) Math.round(Math.sin(Math.PI * t) * rise);
            boolean foot = i <= 1 || i >= length - 1;
            for (int w = -halfWidth; w <= halfWidth; w++) {
                BlockPos column = origin.relative(dir, i).relative(side, w);
                int bottom = foot ? baseY : archY;
                for (int y = bottom; y <= archY + 1; y++) {
                    out.add(new BlockPos(column.getX(), y, column.getZ()));
                }
            }
        }
        return true;
    }

    /** A slim stem and a wide, flat, balanced cap with a lip. */
    private static void hoodoo(Set<BlockPos> out, BlockPos origin, int sign, int length, double radius, RandomSource random) {
        int stem = Math.max(3, length - 2);
        double stemRadius = radius >= 3 ? 1.5 : 1.0;
        for (int i = 0; i < stem; i++) {
            double ri = i < 2 ? stemRadius + 0.7 : stemRadius;   // a wider foot
            disc(out, origin, sign * i, ri);
        }
        int cap = (int) Math.max(2, Math.round(radius + 1));
        disc(out, origin, sign * stem, cap - 0.4);
        disc(out, origin, sign * (stem + 1), cap);
        disc(out, origin, sign * (stem + 2), Math.max(1, cap - 1.5));
        if (random.nextBoolean()) out.add(origin.offset(0, sign * (stem + 3), 0));
    }

    private static void disc(Set<BlockPos> out, BlockPos origin, int dy, double radius) {
        int reach = (int) Math.ceil(radius);
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                if (dx * dx + dz * dz <= radius * radius + 0.4) {
                    out.add(origin.offset(dx, dy, dz));
                }
            }
        }
    }
}
