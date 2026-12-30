package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import java.util.HashSet;
import java.util.Set;

/**
 * Update 145: a grand cavern for the cave biomes. A few rounded chambers with a flat floor are cut out of solid rock, then the floor,
 * roof and walls are dressed with the biome's rocks and a lake may fill the bottom. It gives the cave biomes room to show off.
 * It is skipped if it would cut into water or lava, so it never makes a floating pool.
 */
public class CaveChamber extends Feature<CaveChamberConfiguration> {
    /** Nothing is cut or changed further than this from the origin (a feature may only touch the chunks beside its own). */
    private static final int REACH = 15;

    public CaveChamber(Codec<CaveChamberConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<CaveChamberConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        CaveChamberConfiguration config = context.config();

        // the heart of the cavern must be in rock, so these form inside the ground and not in an open cave
        if (!level.getBlockState(origin).is(BlockTags.BASE_STONE_OVERWORLD)) return false;

        int lobes = Math.max(1, Math.min(4, config.lobes()));
        int[] cx = new int[lobes], cz = new int[lobes], cy = new int[lobes];
        double[] rx = new double[lobes], ry = new double[lobes];
        for (int i = 0; i < lobes; i++) {
            rx[i] = between(random, config.minRadius(), config.maxRadius());
            ry[i] = between(random, config.minHeight(), config.maxHeight());
            int spread = (int) Math.max(0, REACH - 1 - rx[i]);
            int vertical = (int) Math.max(0, Math.min(3, REACH - 1 - ry[i]));
            cx[i] = i == 0 ? 0 : random.nextInt(spread * 2 + 1) - spread;
            cz[i] = i == 0 ? 0 : random.nextInt(spread * 2 + 1) - spread;
            cy[i] = i == 0 ? 0 : random.nextInt(vertical * 2 + 1) - vertical;
        }

        // 1. work out what to cut
        Set<BlockPos> cut = new HashSet<>();
        int minY = Integer.MAX_VALUE;
        for (int i = 0; i < lobes; i++) {
            int reachX = (int) Math.ceil(rx[i] * 1.15);
            int reachY = (int) Math.ceil(ry[i] * 1.15);
            for (int dx = -reachX; dx <= reachX; dx++) {
                for (int dz = -reachX; dz <= reachX; dz++) {
                    // a rough edge: the radius wobbles a little from column to column
                    double wobble = 1.0 + 0.12 * Math.sin((origin.getX() + cx[i] + dx) * 0.9 + (origin.getZ() + cz[i] + dz) * 0.7 + i)
                            + 0.08 * Math.cos((origin.getZ() + cz[i] + dz) * 1.3 - (origin.getX() + cx[i] + dx) * 0.5);
                    double flat = (dx * dx + dz * dz) / (rx[i] * rx[i] * wobble * wobble);
                    if (flat >= 1.0) continue;
                    double up = ry[i] * Math.sqrt(1.0 - flat);
                    double down = up * 0.45;   // the floor is flatter than the roof
                    int top = (int) Math.floor(up);
                    int bottom = -(int) Math.floor(down);
                    for (int dy = bottom; dy <= top; dy++) {
                        int x = origin.getX() + cx[i] + dx, y = origin.getY() + cy[i] + dy, z = origin.getZ() + cz[i] + dz;
                        if (Math.abs(x - origin.getX()) > REACH || Math.abs(z - origin.getZ()) > REACH || Math.abs(y - origin.getY()) > REACH) continue;
                        cut.add(new BlockPos(x, y, z));
                        if (y < minY) minY = y;
                    }
                }
            }
        }
        if (cut.size() < 200) return false;

        // 2. check: nothing it cuts through may be liquid or something we must not touch
        for (BlockPos pos : cut) {
            if (!level.ensureCanWrite(pos)) return false;
            BlockState state = level.getBlockState(pos);
            if (!state.getFluidState().isEmpty() || state.is(Blocks.BEDROCK) || state.hasBlockEntity()) return false;
        }

        // 3. cut
        BlockState air = Blocks.AIR.defaultBlockState();
        for (BlockPos pos : cut) {
            level.setBlock(pos, air, 2);
        }

        // 4. dress: the floor, roof and walls
        int fluidTop = config.fluid().isPresent() ? minY + Math.max(1, config.fluidDepth()) - 1 : Integer.MIN_VALUE;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        Set<BlockPos> shell = new HashSet<>();
        for (BlockPos pos : cut) {
            for (Direction dir : Direction.values()) {
                at.setWithOffset(pos, dir);
                if (cut.contains(at)) continue;
                BlockPos outside = at.immutable();
                if (!level.ensureCanWrite(outside)) continue;
                BlockState state = level.getBlockState(outside);
                if (!state.is(BlockTags.OVERWORLD_CARVER_REPLACEABLES)) continue;
                if (dir == Direction.DOWN && config.floor().isPresent()) {
                    level.setBlock(outside, config.floor().get().getState(random, outside), 2);
                } else if (dir == Direction.UP && config.ceiling().isPresent()) {
                    level.setBlock(outside, config.ceiling().get().getState(random, outside), 2);
                } else if (config.wall().isPresent() && random.nextFloat() < config.wallChance()) {
                    level.setBlock(outside, config.wall().get().getState(random, outside), 2);
                }
                shell.add(outside);
            }
        }

        // 5. the lake (only where it is held in by the cavern's own rock, so it cannot leak into some other cave)
        if (config.fluid().isPresent()) {
            BlockState fluid = config.fluid().get();
            for (BlockPos pos : cut) {
                if (pos.getY() > fluidTop) continue;
                if (leaks(level, cut, pos)) continue;
                level.setBlock(pos, fluid, 2);
                level.scheduleTick(pos, fluid.getFluidState().getType(), 0);
                if (pos.getY() == fluidTop && config.surface().isPresent() && cut.contains(pos.above()) && random.nextFloat() < 0.85F) {
                    level.setBlock(pos, config.surface().get(), 2);
                }
            }
        }
        return true;
    }

    /** True if this block touches an open block of some other cave on the sides or below (water there would run away). */
    private static boolean leaks(WorldGenLevel level, Set<BlockPos> cut, BlockPos pos) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (Direction dir : Direction.values()) {
            if (dir == Direction.UP) continue;
            at.setWithOffset(pos, dir);
            if (cut.contains(at)) continue;
            if (!level.ensureCanWrite(at) || level.getBlockState(at).isAir()) return true;
        }
        return false;
    }

    private static int between(RandomSource random, int min, int max) {
        return max <= min ? min : min + random.nextInt(max - min + 1);
    }
}
