package net.candyperfumeboy.novamterram.worldgen.biome.features.volcanic;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A pool of lava that cannot start a forest fire. Lava sets fire to flammable blocks up to about three blocks away, so the pool is
 * sealed in basalt, sits in an apron of bare volcanic rock six blocks wide with everything flammable cleared from above it, and
 * is never made at all when a tree or leaves stand anywhere near the site. Placed before the trees (decoration step
 * LOCAL_MODIFICATIONS); no tree grows on the apron (it is not soil), so nothing flammable ever comes within the lava's reach.
 */
public class LavaPool extends Feature<NoneFeatureConfiguration> {
    private static final int APRON = 6;

    public LavaPool(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        double radius = 2.5D + random.nextInt(3) + random.nextDouble();
        double rim = radius + 1.6D;
        double apron = rim + APRON;
        int reach = (int) Math.ceil(apron);
        int surface = FeatureUtil.groundY(level, origin.getX(), origin.getZ()) - 1;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        pos.set(origin.getX(), surface, origin.getZ());
        if (!FeatureUtil.isTerrain(level.getBlockState(pos)) || !level.getFluidState(pos.above()).isEmpty()) {
            return false;
        }
        // nothing flammable standing anywhere near: no trunks, no leaves
        for (int dx = -reach - 3; dx <= reach + 3; dx++) {
            for (int dz = -reach - 3; dz <= reach + 3; dz++) {
                for (int dy = 1; dy <= 8; dy++) {
                    BlockState state = level.getBlockState(pos.set(origin.getX() + dx, surface + dy, origin.getZ() + dz));
                    if (state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES)) {
                        return false;
                    }
                }
            }
        }
        // level ground under the pool itself
        for (int dx = -(int) rim - 1; dx <= (int) rim + 1; dx++) {
            for (int dz = -(int) rim - 1; dz <= (int) rim + 1; dz++) {
                if (Math.sqrt(dx * dx + dz * dz) > rim + 0.5D) continue;
                int g = FeatureUtil.groundY(level, origin.getX() + dx, origin.getZ() + dz) - 1;
                if (Math.abs(g - surface) > 1 || !level.getFluidState(pos.set(origin.getX() + dx, g + 1, origin.getZ() + dz)).isEmpty()) {
                    return false;
                }
            }
        }

        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > apron) continue;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                if (d <= rim) {
                    boolean lava = d <= radius;
                    // the pool: three blocks of lava on a basalt floor; the rim: basalt all the way down so it cannot leak
                    for (int y = surface - 3; y <= surface; y++) {
                        level.setBlock(pos.set(x, y, z), lava && y > surface - 3 ? Blocks.LAVA.defaultBlockState() : rock(random), 2);
                    }
                    clearAbove(level, pos, x, surface + 1, z, 5);
                } else {
                    int g = FeatureUtil.groundY(level, x, z) - 1;
                    if (Math.abs(g - surface) > 4 || !level.getFluidState(pos.set(x, g + 1, z)).isEmpty()) continue;
                    // the apron thins out towards its edge, so it blends into the ground
                    // (solid for the first three blocks past the rim, where lava could reach a flammable block)
                    double edge = (apron - d) / APRON;
                    if (d > rim + 3.0D && random.nextDouble() > 0.35D + edge) continue;
                    level.setBlock(pos.set(x, g, z), rock(random), 2);
                    clearAbove(level, pos, x, g + 1, z, 5);
                }
            }
        }
        return true;
    }

    /** Takes away whatever stands above the rock (grass, flowers, snow, bushes): all of it burns. */
    private static void clearAbove(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int fromY, int z, int height) {
        for (int y = fromY; y < fromY + height; y++) {
            pos.set(x, y, z);
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && state.getFluidState().isEmpty() && (FeatureUtil.canReplace(state) || state.ignitedByLava())) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            }
        }
    }

    private static BlockState rock(RandomSource random) {
        int roll = random.nextInt(10);
        if (roll < 4) return Blocks.BASALT.defaultBlockState();
        if (roll < 6) return Blocks.BLACKSTONE.defaultBlockState();
        if (roll < 8) return Blocks.TUFF.defaultBlockState();
        if (roll < 9) return Blocks.SMOOTH_BASALT.defaultBlockState();
        return Blocks.MAGMA_BLOCK.defaultBlockState();
    }
}
