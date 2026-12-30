package net.candyperfumeboy.novamterram.worldgen.biome.features.shape;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;

/**
 * A shallow pond dug into level ground (update 132), replacing vanilla's deprecated LakeFeature. An irregular oval one or two
 * blocks deep, ringed by the block given in the configuration (mud for the swamps, moss for the Karst Jungle). It only digs
 * where the ground is flat, dirt or sand, and solid below, so it never opens into a cave or cuts through a tree.
 */
public class SurfacePool extends Feature<SimpleBlockConfiguration> {
    public SurfacePool(Codec<SimpleBlockConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<SimpleBlockConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        BlockState rim = context.config().toPlace().getState(random, origin);
        int ground = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, origin.getX(), origin.getZ()) - 1;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        if (!diggable(level, cursor.set(origin.getX(), ground, origin.getZ()))
                || level.getBlockState(cursor.set(origin.getX(), ground - 2, origin.getZ())).isAir()) {
            return false;
        }
        double radius = 2.5 + random.nextDouble() * 2.5;
        double stretch = 0.75 + random.nextDouble() * 0.6;
        double angle = random.nextDouble() * Math.PI;
        int reach = (int) Math.ceil(radius * 1.6);
        boolean dug = false;
        java.util.List<BlockPos> water = new java.util.ArrayList<>();
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double u = dx * Math.cos(angle) + dz * Math.sin(angle);
                double v = -dx * Math.sin(angle) + dz * Math.cos(angle);
                double d = Math.sqrt((u * u) / (stretch * stretch * 1.6) + v * v) / radius;
                d += (random.nextDouble() - 0.5) * 0.22;
                if (d > 1.15) {
                    continue;
                }
                int x = origin.getX() + dx, z = origin.getZ() + dz;
                if (level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1 != ground || !diggable(level, cursor.set(x, ground, z))) {
                    continue;   // only flat, open ground
                }
                if (d > 0.95) {
                    level.setBlock(cursor, rim, 2);   // the rim
                    continue;
                }
                if (!level.getBlockState(cursor.set(x, ground - 1, z)).isAir()) {
                    level.setBlock(cursor.set(x, ground, z), Blocks.WATER.defaultBlockState(), 2);
                    water.add(new BlockPos(x, ground, z));
                    if (d < 0.6 && !level.getBlockState(cursor.set(x, ground - 2, z)).isAir()) {
                        level.setBlock(cursor.set(x, ground - 1, z), Blocks.WATER.defaultBlockState(), 2);
                        water.add(new BlockPos(x, ground - 1, z));
                    } else {
                        level.setBlock(cursor.set(x, ground - 1, z), rim, 2);   // a muddy shelf at the edge
                    }
                    // clear plants that stood on the dug ground
                    BlockState above = level.getBlockState(cursor.set(x, ground + 1, z));
                    if (above.is(BlockTags.REPLACEABLE) && !above.isAir()) {
                        level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                    }
                    dug = true;
                }
            }
        }
        if (dug) {
            FeatureUtil.sealWater(level, water, rim);   // a pool never runs off: every open side gets a wall, any hole is plugged
        }
        return dug;
    }

    /** Dirt or sand under open air (or small plants): the only ground a pool may be dug from. */
    private static boolean diggable(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        BlockState above = level.getBlockState(pos.above());
        return (state.is(BlockTags.DIRT) || state.is(BlockTags.SAND)) && (above.isAir() || above.is(BlockTags.REPLACEABLE));
    }
}
