package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import java.util.HashSet;
import java.util.Set;

/**
 * The mod's giant mushrooms. One class draws every shape (see {@link GiantMushroomConfiguration.Shape}); the mushroom
 * is first worked out as two sets of positions (stem and cap), checked against the surroundings, and only then written.
 * A mushroom that would run into rock, water or a ceiling for more than a little of its cap is simply not grown,
 * so the same shapes work on the open islands and inside the Fungal Reach's caves.
 */
public class GiantMushroom extends Feature<GiantMushroomConfiguration> {
    public GiantMushroom(Codec<GiantMushroomConfiguration> codec) {
        super(codec);
    }

    /** Positions of one mushroom, relative to the origin (the free block standing on the ground). */
    private static final class Plan {
        final Set<BlockPos> stem = new HashSet<>();
        final Set<BlockPos> cap = new HashSet<>();

        void stem(BlockPos origin, int x, int y, int z) { stem.add(origin.offset(x, y, z)); }
        void cap(BlockPos origin, int x, int y, int z) { cap.add(origin.offset(x, y, z)); }
    }

    @Override
    public boolean place(FeaturePlaceContext<GiantMushroomConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        GiantMushroomConfiguration config = context.config();

        BlockPos below = origin.below();
        if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP) || !level.getFluidState(origin).isEmpty()) {
            return false;
        }
        int height = between(random, config.minHeight(), config.maxHeight());
        int radius = between(random, config.minRadius(), config.maxRadius());

        Plan plan = new Plan();
        switch (config.shape()) {
            case DOME -> dome(plan, origin, random, 0, 0, 0, height, radius, radius >= 5);
            case PARASOL -> parasol(plan, origin, height, radius);
            case PAGODA -> pagoda(plan, origin, height, radius);
            case CROOK -> crook(plan, origin, random, height, radius);
            case CLUSTER -> cluster(plan, level, origin, random, height, radius);
            case PUFFBALL -> puffball(plan, origin, radius);
            case BELL -> bell(plan, origin, height, radius);
            case LEANER -> leaner(plan, origin, random, height, radius);
            case TOADSTOOL -> toadstool(plan, origin, random, height, radius);
        }
        plan.stem.removeAll(plan.cap);
        if (plan.cap.isEmpty()) return false;

        // Never grow into or against another giant mushroom
        for (BlockPos pos : plan.stem) {
            if (touchesMushroom(level, pos)) return false;
        }
        for (BlockPos pos : plan.cap) {
            if (touchesMushroom(level, pos)) return false;
        }
        // The stem must have room. The cap may lose a little to the surroundings, but not much.
        for (BlockPos pos : plan.stem) {
            if (!free(level, pos)) return false;
        }
        Set<BlockPos> blocked = new HashSet<>();
        for (BlockPos pos : plan.cap) {
            if (!free(level, pos)) blocked.add(pos);
        }
        if (blocked.size() * 10 > plan.cap.size() * 3) return false;
        plan.cap.removeAll(blocked);

        BlockState stemState = Blocks.MUSHROOM_STEM.defaultBlockState()
                .setValue(PipeBlock.UP, false).setValue(PipeBlock.DOWN, false);
        for (BlockPos pos : plan.stem) {
            level.setBlock(pos, stemState, 3);
        }
        BlockState capState = config.cap().defaultBlockState();
        for (BlockPos pos : plan.cap) {
            BlockState state = capState;
            for (Direction direction : Direction.values()) {
                state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), !plan.cap.contains(pos.relative(direction)));
            }
            level.setBlock(pos, state, 3);
        }
        return true;
    }

    /** True when this block or one beside it (same height) is already part of a mushroom. */
    private static boolean touchesMushroom(WorldGenLevel level, BlockPos pos) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int k = 0; k < 5; k++) {
            at.set(pos.getX() + (k == 1 ? 1 : k == 2 ? -1 : 0), pos.getY(), pos.getZ() + (k == 3 ? 1 : k == 4 ? -1 : 0));
            if (!level.ensureCanWrite(at)) continue;
            net.minecraft.world.level.block.Block block = level.getBlockState(at).getBlock();
            if (block instanceof net.minecraft.world.level.block.HugeMushroomBlock) return true;
        }
        return false;
    }

    private static int between(RandomSource random, int min, int max) {
        return max <= min ? min : min + random.nextInt(max - min + 1);
    }

    /** Free for mushroom: air, leaves, plants (including small mushrooms), never water. */
    private static boolean free(WorldGenLevel level, BlockPos pos) {
        if (!level.ensureCanWrite(pos)) return false;
        BlockState state = level.getBlockState(pos);
        if (!level.getFluidState(pos).isEmpty()) return false;
        return state.isAir() || state.canBeReplaced() || state.getBlock() instanceof BushBlock
                || state.is(net.minecraft.tags.BlockTags.LEAVES);
    }

    // ---- shapes ------------------------------------------------------------------------------

    /**
     * A hollow dome. The stem rises to {@code baseY + stemHeight} and the cap starts there; {@code thick} gives a
     * two-by-two stem (and puts the middle of the dome in the middle of it).
     */
    private static void dome(Plan plan, BlockPos origin, RandomSource random, int ox, int baseY, int oz,
                             int stemHeight, int r, boolean thick) {
        double c = thick ? 0.5 : 0.0;
        double capHeight = Math.max(2.1, r * (0.7 + 0.3 * random.nextDouble()));
        for (int y = 0; y <= stemHeight; y++) {
            plan.stem(origin, ox, baseY + y, oz);
            if (thick) {
                plan.stem(origin, ox + 1, baseY + y, oz);
                plan.stem(origin, ox, baseY + y, oz + 1);
                plan.stem(origin, ox + 1, baseY + y, oz + 1);
            }
        }
        double inner = Math.max(0.6, r - 1.3), innerHeight = Math.max(0.6, capHeight - 1.3);
        int reach = r + 1;
        for (int dx = -reach; dx <= reach + (thick ? 1 : 0); dx++) {
            for (int dz = -reach; dz <= reach + (thick ? 1 : 0); dz++) {
                double d2 = (dx - c) * (dx - c) + (dz - c) * (dz - c);
                for (int dy = 0; dy <= (int) Math.ceil(capHeight); dy++) {
                    double outer = d2 / (r * r) + (dy * dy) / (capHeight * capHeight);
                    if (outer > 1.0) continue;
                    double in = d2 / (inner * inner) + (dy * dy) / (innerHeight * innerHeight);
                    if (in < 1.0) continue;
                    plan.cap(origin, ox + dx, baseY + stemHeight + dy, oz + dz);
                }
            }
        }
    }

    /** A flat, wide parasol on a tall thin stem, with a drooping rim and a small knob on top. */
    private static void parasol(Plan plan, BlockPos origin, int h, int r) {
        for (int y = 0; y < h; y++) plan.stem(origin, 0, y, 0);
        disc(plan, origin, 0, h, 0, r, true);
        disc(plan, origin, 0, h + 1, 0, Math.max(2, r - 2), false);
        disc(plan, origin, 0, h + 2, 0, 1, false);
        ring(plan, origin, 0, h - 1, 0, r, 1.4);
    }

    /** Three or four tiers of shrinking caps up a tall stalk, topped by a single finial. */
    private static void pagoda(Plan plan, BlockPos origin, int h, int r) {
        int tiers = h >= 13 ? 4 : 3;
        for (int y = 0; y <= h; y++) plan.stem(origin, 0, y, 0);
        for (int t = 0; t < tiers; t++) {
            int y = 3 + t * (h - 3) / (tiers - 1);
            int tierRadius = Math.max(2, r - t * (r - 2) / (tiers - 1));
            disc(plan, origin, 0, y, 0, tierRadius, true);
            if (tierRadius >= 3) ring(plan, origin, 0, y - 1, 0, tierRadius, 1.2);
        }
        plan.cap(origin, 0, h + 1, 0);
    }

    /** A pale hollow ball with a hole in the top. */
    private static void puffball(Plan plan, BlockPos origin, int r) {
        int centre = r - 1;
        double inner = Math.max(0.5, r - 1.25);
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dy = 0; dy <= centre + r; dy++) {
                    double ry = dy - centre;
                    double d2 = dx * dx + dz * dz + ry * ry;
                    if (d2 > r * r + 0.3 || d2 < inner * inner) continue;
                    if (dy >= centre + r - 1 && dx * dx + dz * dz <= 1) continue;   // the hole
                    plan.cap(origin, dx, dy, dz);
                }
            }
        }
    }

    /**
     * Rises, bends over in a half circle and lets a bell hang from the tip. The bell is a small upright dome
     * whose top is the end of the stem, so it hangs clear of the ground.
     */
    private static void crook(Plan plan, BlockPos origin, RandomSource random, int h, int r) {
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int dxs = lean.getStepX(), dzs = lean.getStepZ();
        int bend = Math.max(2, Math.min(4, r));
        for (int y = 0; y <= h; y++) plan.stem(origin, 0, y, 0);
        int tipOffset = 0, tipY = h;
        for (int deg = 5; deg <= 180; deg += 5) {
            double t = Math.toRadians(deg);
            int along = (int) Math.round(bend * (1 - Math.cos(t)));
            int up = (int) Math.round(bend * Math.sin(t));
            plan.stem(origin, dxs * along, h + up, dzs * along);
            tipOffset = along;
            tipY = h + up;
        }
        int bellRadius = Math.max(2, Math.min(3, r - 1));
        int bellHeight = bellRadius;
        int baseY = tipY - 1 - bellHeight;
        double inner = Math.max(0.6, bellRadius - 1.2);
        for (int dx = -bellRadius; dx <= bellRadius; dx++) {
            for (int dz = -bellRadius; dz <= bellRadius; dz++) {
                for (int dy = 0; dy <= bellHeight; dy++) {
                    double d2 = dx * dx + dz * dz;
                    double outer = d2 / (bellRadius * bellRadius + 0.4) + (double) (dy * dy) / (bellHeight * bellHeight);
                    if (outer > 1.0) continue;
                    double in = d2 / (inner * inner) + (double) (dy * dy) / (Math.max(0.6, bellHeight - 1.2) * Math.max(0.6, bellHeight - 1.2));
                    if (in < 1.0 && dy < bellHeight) continue;
                    plan.cap(origin, dxs * tipOffset + dx, baseY + dy, dzs * tipOffset + dz);
                }
            }
        }
    }

    /** A tall stem and a bell-shaped cap: a one-block crown, widening downwards to a hollow rim of {@code r}. */
    private static void bell(Plan plan, BlockPos origin, int h, int r) {
        int layers = Math.max(3, r);
        for (int y = 0; y <= h + layers - 1; y++) plan.stem(origin, 0, y, 0);
        for (int i = 0; i < layers; i++) {
            int y = h + layers - i;
            int rad = Math.max(1, 1 + i * (r - 1) / Math.max(1, layers - 1));
            if (i == 0) disc(plan, origin, 0, y, 0, 1, false);
            else ring(plan, origin, 0, y, 0, rad, 1.3);
        }
    }

    /** A stem that leans one block sideways for every three it rises, and a dome on its tip. */
    private static void leaner(Plan plan, BlockPos origin, RandomSource random, int h, int r) {
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int ox = 0, oz = 0;
        for (int y = 0; y <= h; y++) {
            ox = lean.getStepX() * (y / 3);
            oz = lean.getStepZ() * (y / 3);
            plan.stem(origin, ox, y, oz);
            if (y > 0 && y % 3 == 0) {
                plan.stem(origin, ox - lean.getStepX(), y, oz - lean.getStepZ());   // keeps the bend joined
            }
        }
        dome(plan, origin, random, ox, h, oz, 0, r, false);
    }

    /** A bulb-footed stem under a wide, low cap with a thick rim. */
    private static void toadstool(Plan plan, BlockPos origin, RandomSource random, int h, int r) {
        for (int y = 0; y < h; y++) {
            int foot = y < 2 ? 1 : 0;
            for (int dx = -foot; dx <= foot; dx++) {
                for (int dz = -foot; dz <= foot; dz++) {
                    if (dx * dx + dz * dz <= foot * foot + (foot > 0 ? 0 : 0)) plan.stem(origin, dx, y, dz);
                }
            }
        }
        plan.stem(origin, 0, h, 0);
        disc(plan, origin, 0, h + 1, 0, r, true);
        disc(plan, origin, 0, h + 2, 0, Math.max(2, r - 1), true);
        disc(plan, origin, 0, h + 3, 0, Math.max(1, r - 3), false);
        ring(plan, origin, 0, h, 0, r, 1.3);
    }

    /** Three to five small domes of different heights, close together. */
    private static void cluster(Plan plan, WorldGenLevel level, BlockPos origin, RandomSource random, int h, int r) {
        int count = 3 + random.nextInt(3);
        for (int i = 0; i < count; i++) {
            int ox = i == 0 ? 0 : (int) Math.round(Math.cos(i * 2.4) * (2.4 + random.nextDouble() * 1.6));
            int oz = i == 0 ? 0 : (int) Math.round(Math.sin(i * 2.4) * (2.4 + random.nextDouble() * 1.6));
            // find the ground under this one (up to two blocks up or down from the first)
            int baseY = Integer.MIN_VALUE;
            for (int dy = 2; dy >= -3; dy--) {
                BlockPos at = origin.offset(ox, dy, oz);
                BlockPos under = at.below();
                if (free(level, at) && level.getBlockState(under).isFaceSturdy(level, under, Direction.UP)) {
                    baseY = dy;
                    break;
                }
            }
            if (baseY == Integer.MIN_VALUE) continue;
            int smallRadius = i == 0 ? Math.max(3, r) : 2;
            int stemHeight = i == 0 ? h : 1 + random.nextInt(Math.max(1, h));
            dome(plan, origin, random, ox, baseY, oz, stemHeight, smallRadius, false);
        }
    }

    // ---- small shape helpers -----------------------------------------------------------------

    /** A filled disc, optionally with the corners trimmed. */
    private static void disc(Plan plan, BlockPos origin, int ox, int y, int oz, int r, boolean round) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (dx * dx + dz * dz <= r * r + (round ? 1 : 0)) {
                    plan.cap(origin, ox + dx, y, oz + dz);
                }
            }
        }
    }

    /** The outer {@code thickness} blocks of a disc. */
    private static void ring(Plan plan, BlockPos origin, int ox, int y, int oz, int r, double thickness) {
        double inner = Math.max(0.0, r - thickness);
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double d2 = dx * dx + dz * dz;
                if (d2 <= r * r + 1 && d2 >= inner * inner) {
                    plan.cap(origin, ox + dx, y, oz + dz);
                }
            }
        }
    }
}
