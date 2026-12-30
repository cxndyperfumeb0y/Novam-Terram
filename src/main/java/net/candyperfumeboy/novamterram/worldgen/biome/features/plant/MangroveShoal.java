package net.candyperfumeboy.novamterram.worldgen.biome.features.plant;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A mud shoal in the mangrove swamp (update 124): a low, rounded bank of mud that rises from the bed to the water's
 * surface, with a small dry mound in the middle. Shoals are what let you cross the swamp on foot: the vanilla mangrove
 * swamp is a wall of roots over deep water, and these give it stepping stones.
 */
public class MangroveShoal extends Feature<NoneFeatureConfiguration> {
    public MangroveShoal(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, origin.getX(), origin.getZ());   // first air above the water
        int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, origin.getX(), origin.getZ());
        if (!level.getBlockState(new BlockPos(origin.getX(), surface - 1, origin.getZ())).is(Blocks.WATER) || surface - floor < 2 || surface - floor > 6) {
            return false;
        }
        int waterTop = surface - 1;
        BlockState mud = Blocks.MUD.defaultBlockState();
        double radius = 3.5 + random.nextDouble() * 2.5;
        double stretch = 0.7 + random.nextDouble() * 0.6;      // a long bank rather than a perfect circle
        double angle = random.nextDouble() * Math.PI;
        int reach = (int) Math.ceil(radius * 1.4);
        boolean placed = false;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double u = dx * Math.cos(angle) + dz * Math.sin(angle);
                double v = -dx * Math.sin(angle) + dz * Math.cos(angle);
                double d = Math.sqrt((u * u) / (stretch * stretch * 1.8) + v * v) / radius;
                d += (random.nextDouble() - 0.5) * 0.25;
                if (d > 1.0) {
                    continue;
                }
                int x = origin.getX() + dx, z = origin.getZ() + dz;
                int columnFloor = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
                int columnSurface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                if (columnSurface - columnFloor > 8 || !level.getBlockState(cursor.set(x, columnSurface - 1, z)).is(Blocks.WATER)) {
                    continue;   // only build in the swamp's own water, never on land or in deep pools
                }
                int top = d < 0.3 ? waterTop : waterTop - 1;   // shallow mud always under the surface; only the crown just reaches it
                for (int y = columnFloor; y <= top; y++) {
                    BlockState here = level.getBlockState(cursor.set(x, y, z));
                    if (here.is(Blocks.WATER) || here.isAir() || y >= columnFloor) {
                        if (here.is(Blocks.WATER) || here.isAir()) {
                            level.setBlock(cursor, mud, 2);
                            placed = true;
                        }
                    }
                }
            }
        }
        return placed;
    }
}
