package net.candyperfumeboy.novamterram.worldgen.tree;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.*;

/**
 * Shared tools for the hand-built trees. Logs go straight into the world; leaves are collected and written
 * last, each with its correct "distance from a log", so cutting the trunk down makes them decay like vanilla leaves.
 */
public final class TreeBuilder {
    final WorldGenLevel level;
    final RandomSource random;
    private final Map<BlockPos, BlockState> leaves = new HashMap<>();
    private final Set<BlockPos> logs = new HashSet<>();
    private final BlockState leafA;
    private final BlockState leafB;
    private final float leafBChance;

    TreeBuilder(WorldGenLevel level, RandomSource random, Block leafA, Block leafB, float leafBChance) {
        this.level = level;
        this.random = random;
        this.leafA = leafA.defaultBlockState();
        this.leafB = leafB.defaultBlockState();
        this.leafBChance = leafBChance;
    }

    /** Air, leaves, grass and other things a tree may grow through. */
    boolean canHold(BlockPos p) {
        BlockState s = level.getBlockState(p);
        return s.isAir() || s.is(BlockTags.REPLACEABLE_BY_TREES) || (wet && s.is(Blocks.WATER));
    }

    private boolean wet;

    /** For trees standing in shallow water: logs may replace the water they stand in. */
    TreeBuilder wet() {
        this.wet = true;
        return this;
    }

    boolean log(BlockPos p, Block block, Direction.Axis axis) {
        if (!canHold(p)) {
            return false;
        }
        BlockPos at = p.immutable();
        level.setBlock(at, block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis), 2);
        logs.add(at);
        leaves.remove(at);
        return true;
    }

    /** A straight run of logs from a to b. */
    void line(BlockPos a, BlockPos b, Block block) {
        int dx = b.getX() - a.getX(), dy = b.getY() - a.getY(), dz = b.getZ() - a.getZ();
        int n = Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz)));
        Direction.Axis axis = Math.abs(dy) >= Math.abs(dx) && Math.abs(dy) >= Math.abs(dz) ? Direction.Axis.Y
                : Math.abs(dx) >= Math.abs(dz) ? Direction.Axis.X : Direction.Axis.Z;
        for (int i = 0; i <= n; i++) {
            double t = n == 0 ? 0 : (double) i / n;
            log(a.offset((int) Math.round(dx * t), (int) Math.round(dy * t), (int) Math.round(dz * t)), block, axis);
        }
    }

    void leaf(BlockPos p) {
        if (canHold(p) && !logs.contains(p)) {
            leaves.putIfAbsent(p.immutable(), random.nextFloat() < leafBChance ? leafB : leafA);
        }
    }

    boolean hasLeaf(BlockPos p) {
        return leaves.containsKey(p);
    }

    /**
     * A flat, rounded layer of leaves. Cells closer than {@code inner} to the centre are skipped (for hollow
     * undersides), and {@code chance} thins the layer out.
     */
    void disc(BlockPos centre, double radius, double inner, float chance) {
        int r = (int) Math.ceil(radius + 0.5);
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > radius + (random.nextDouble() - 0.5) * 0.8 || d < inner) {
                    continue;
                }
                if (random.nextFloat() < chance) {
                    leaf(centre.offset(dx, 0, dz));
                }
            }
        }
    }


    /** An egg-shaped clump of leaves. rx/ry/rz are the radii in blocks. */
    void blob(BlockPos centre, double rx, double ry, double rz, float chance) {
        int mx = (int) Math.ceil(rx + 1), my = (int) Math.ceil(ry + 1), mz = (int) Math.ceil(rz + 1);
        for (int dx = -mx; dx <= mx; dx++) {
            for (int dy = -my; dy <= my; dy++) {
                for (int dz = -mz; dz <= mz; dz++) {
                    double d = (dx * dx) / (rx * rx) + (dy * dy) / (ry * ry) + (dz * dz) / (rz * rz);
                    if (d <= 1.0 + (random.nextDouble() - 0.5) * 0.4 && random.nextFloat() < chance) {
                        leaf(centre.offset(dx, dy, dz));
                    }
                }
            }
        }
    }

    /** Where leaves have been planned (for placing fruit and the like after finish()). */
    Set<BlockPos> leafPositions() {
        return leaves.keySet();
    }

    /** A bee nest on the side of the trunk, with a few bees at home. */
    void beeNest(BlockPos trunk, Direction side) {
        BlockPos p = trunk.relative(side);
        if (!level.isEmptyBlock(p)) {
            return;
        }
        level.setBlock(p, Blocks.BEE_NEST.defaultBlockState().setValue(BeehiveBlock.FACING, side), 2);
        if (level.getBlockEntity(p) instanceof BeehiveBlockEntity hive) {
            for (int i = 2 + random.nextInt(2); i > 0; i--) {
                hive.storeBee(BeehiveBlockEntity.Occupant.create(random.nextInt(599)));
            }
        }
    }

    /** Short hanging clusters of the tree's own leaves (flower panicles, fruit-heavy twigs). */
    void hangLeaves(BlockPos leaf, Block block, int length) {
        for (int i = 0; i < length; i++) {
            BlockPos p = leaf.below(i + 1);
            if (!level.isEmptyBlock(p)) {
                return;
            }
            BlockState s = block.defaultBlockState();
            if (s.hasProperty(LeavesBlock.DISTANCE) && s.hasProperty(LeavesBlock.PERSISTENT)) {
                s = s.setValue(LeavesBlock.DISTANCE, Math.min(7, i + 2)).setValue(LeavesBlock.PERSISTENT, true);
            }
            level.setBlock(p, s, 2);
        }
    }

    /** Longest stretch a trunk or root is carried down to reach the ground on a slope. */
    private static final int MAX_ANCHOR = 10;

    /**
     * Carries the lowest logs of the tree (trunk base, buttresses, roots at the lowest level) straight down until they meet solid ground,
     * so nothing hangs in the air on a slope, a ledge or beside a drop. Does nothing where there is no ground close by.
     */
    private void anchorToGround() {
        if (logs.isEmpty()) return;
        int minY = Integer.MAX_VALUE;
        for (BlockPos p : logs) minY = Math.min(minY, p.getY());
        List<BlockPos> added = new ArrayList<>();
        for (BlockPos log : logs) {
            if (log.getY() > minY) continue;
            BlockState state = level.getBlockState(log);
            if (!state.hasProperty(RotatedPillarBlock.AXIS)) continue;
            BlockState pillar = state.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
            int depth = 0;
            BlockPos.MutableBlockPos q = log.below().mutable();
            while (depth < MAX_ANCHOR && canHold(q) && !logs.contains(q)) {
                q.move(Direction.DOWN);
                depth++;
            }
            if (depth == 0 || depth >= MAX_ANCHOR) continue;   // already grounded, or no ground close enough
            BlockPos.MutableBlockPos w = log.below().mutable();
            for (int i = 0; i < depth; i++) {
                BlockPos at = w.immutable();
                level.setBlock(at, pillar, 2);
                added.add(at);
                w.move(Direction.DOWN);
            }
        }
        logs.addAll(added);
    }

    /** Writes the leaves, working out how far each one is from a log. */
    void finish() {
        finish(7);
    }

    /**
     * Joins every separate clump of planned leaves to the mass that is connected to the wood, with a short run of leaves,
     * so a crown made of plates or clouds never has a floating piece (a piece too far away to join is dropped).
     */
    void bridge() {
        Set<BlockPos> reached = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>(logs);
        reached.addAll(logs);
        flood(reached, queue);
        for (BlockPos start : new ArrayList<>(leaves.keySet())) {
            if (reached.contains(start)) {
                continue;
            }
            Set<BlockPos> clump = new HashSet<>();
            clump.add(start);
            Deque<BlockPos> q = new ArrayDeque<>();
            q.add(start);
            while (!q.isEmpty()) {
                BlockPos p = q.poll();
                for (Direction dir : Direction.values()) {
                    BlockPos n = p.relative(dir);
                    if (leaves.containsKey(n) && !reached.contains(n) && clump.add(n)) {
                        q.add(n);
                    }
                }
            }
            BlockPos bestFrom = null, bestTo = null;
            int best = Integer.MAX_VALUE;
            for (BlockPos u : clump) {
                for (BlockPos r : reached) {
                    int d = Math.abs(u.getX() - r.getX()) + Math.abs(u.getY() - r.getY()) + Math.abs(u.getZ() - r.getZ());
                    if (d < best) {
                        best = d;
                        bestFrom = u;
                        bestTo = r;
                    }
                }
            }
            if (bestFrom == null || best > 12) {
                // too far from the tree to be joined to it by a short run of leaves: a loose piece, so it is not grown at all
                leaves.keySet().removeAll(clump);
                continue;
            }
            reached.addAll(clump);
            BlockPos at = bestFrom;
            while (!at.equals(bestTo)) {
                int dx = Integer.signum(bestTo.getX() - at.getX());
                int dy = Integer.signum(bestTo.getY() - at.getY());
                int dz = Integer.signum(bestTo.getZ() - at.getZ());
                at = dy != 0 ? at.offset(0, dy, 0) : dx != 0 ? at.offset(dx, 0, 0) : at.offset(0, 0, dz);
                if (!at.equals(bestTo)) {
                    leaf(at);
                }
            }
        }
    }

    private void flood(Set<BlockPos> reached, Deque<BlockPos> queue) {
        while (!queue.isEmpty()) {
            BlockPos p = queue.poll();
            for (Direction dir : Direction.values()) {
                BlockPos n = p.relative(dir);
                if (leaves.containsKey(n) && reached.add(n)) {
                    queue.add(n);
                }
            }
        }
    }

    /**
     * As finish(), but any leaf further than {@code maxDistance} steps (through other leaves) from a log is thrown away, so no leaf
     * can hang loose in the air: every leaf that is written is chained to the wood by at most that many leaves.
     */
    void finish(int maxDistance) {
        anchorToGround();
        Map<BlockPos, Integer> distance = new HashMap<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        for (BlockPos log : logs) {
            distance.put(log, 0);
            queue.add(log);
        }
        while (!queue.isEmpty()) {
            BlockPos p = queue.poll();
            int d = distance.get(p);
            if (d >= 6) {
                continue;
            }
            for (Direction dir : Direction.values()) {
                BlockPos n = p.relative(dir);
                if (leaves.containsKey(n) && !distance.containsKey(n)) {
                    distance.put(n, d + 1);
                    queue.add(n);
                }
            }
        }
        for (Map.Entry<BlockPos, BlockState> e : leaves.entrySet()) {
            int d = distance.getOrDefault(e.getKey(), 7);
            if (d > maxDistance) continue;
            BlockState s = e.getValue();
            if (s.hasProperty(LeavesBlock.DISTANCE) && s.hasProperty(LeavesBlock.PERSISTENT)) {
                s = s.setValue(LeavesBlock.DISTANCE, Math.min(d, 7)).setValue(LeavesBlock.PERSISTENT, d > 6);
            }
            level.setBlock(e.getKey(), s, 2);
        }
        TrunkBase.bark(level, logs, (p, st) -> level.setBlock(p, st, 2));
    }

    // ---- Hanging decoration (call after finish) ----

    /** A short curtain of ordinary vines hanging off the side of a leaf. */
    void hangVine(BlockPos leaf, Direction side, int length) {
        BlockPos start = leaf.relative(side);
        BlockState vine = Blocks.VINE.defaultBlockState().setValue(VineBlock.getPropertyForFace(side.getOpposite()), true);
        for (int i = 0; i < length; i++) {
            BlockPos p = start.below(i);
            if (!level.isEmptyBlock(p)) {
                return;
            }
            level.setBlock(p, vine, 2);
        }
    }

    /** Spanish moss let down from under a leaf (the bayou cypress). */
    void hangMoss(BlockPos leaf, int length) {
        int open = 0;
        while (open < length && level.isEmptyBlock(leaf.below(open + 1))) {
            open++;
        }
        BlockState moss = net.candyperfumeboy.novamterram.block.NTBlocks.SPANISH_MOSS.get().defaultBlockState();
        for (int i = 0; i < open; i++) {
            level.setBlock(leaf.below(i + 1),
                    moss.setValue(net.candyperfumeboy.novamterram.block.custom.SpanishMossBlock.TIP, i == open - 1), 2);
        }
    }

    /** Glow berry vines hanging from a leaf. */
    void hangGlowVine(BlockPos leaf, int length) {
        for (int i = 0; i < length; i++) {
            BlockPos p = leaf.below(i + 1);
            if (!level.isEmptyBlock(p)) {
                return;
            }
            boolean last = i == length - 1;
            boolean berries = random.nextFloat() < (last ? 0.6F : 0.3F);
            level.setBlock(p, last
                    ? Blocks.CAVE_VINES.defaultBlockState().setValue(BlockStateProperties.AGE_25, 25).setValue(BlockStateProperties.BERRIES, berries)
                    : Blocks.CAVE_VINES_PLANT.defaultBlockState().setValue(BlockStateProperties.BERRIES, berries), 2);
        }
    }

    /** A hanging root that grows down from a branch until it meets the ground (or gives up). */
    void aerialRoot(BlockPos start, int maxLength, boolean mustReachGround) {
        BlockPos.MutableBlockPos p = start.mutable();
        int placed = 0;
        for (int i = 0; i < maxLength; i++) {
            if (!level.isEmptyBlock(p) && !level.getBlockState(p).is(BlockTags.REPLACEABLE_BY_TREES)) {
                return;
            }
            level.setBlock(p, Blocks.MANGROVE_ROOTS.defaultBlockState(), 2);
            placed++;
            p.move(Direction.DOWN);
            if (!mustReachGround && placed > 3 && random.nextFloat() < 0.25F) {
                return;
            }
        }
    }
}
