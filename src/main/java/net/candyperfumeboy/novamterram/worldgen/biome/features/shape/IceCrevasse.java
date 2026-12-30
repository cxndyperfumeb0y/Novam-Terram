package net.candyperfumeboy.novamterram.worldgen.biome.features.shape;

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
 * A crack in the ice field: a winding, one-or-two-block-wide cleft that is deepest in the middle, with blue ice walls and
 * floor, and an occasional snow bridge across the top.
 */
public class IceCrevasse extends Feature<NoneFeatureConfiguration> {
    public IceCrevasse(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        boolean alongX = random.nextBoolean();
        int half = 6 + random.nextInt(4);
        double phase = random.nextDouble() * Math.PI * 2;
        int depthMax = 6 + random.nextInt(4);
        boolean any = false;
        int bridge = random.nextInt(2 * half + 1) - half;
        for (int i = -half; i <= half; i++) {
            int wiggle = (int) Math.round(Math.sin(i * 0.45 + phase) * 1.6);
            int width = Math.abs(i) < half / 2 ? 2 : 1;
            int depth = Math.max(2, depthMax - Math.abs(i) / 2);
            for (int w = 0; w < width; w++) {
                int x = origin.getX() + (alongX ? i : wiggle + w);
                int z = origin.getZ() + (alongX ? wiggle + w : i);
                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
                BlockPos surface = new BlockPos(x, top, z);
                if (!level.getFluidState(surface).isEmpty() || level.getBlockState(surface).isAir()) {
                    continue;
                }
                for (int d = 0; d < depth; d++) {
                    BlockPos p = surface.below(d);
                    if (level.getBlockState(p).is(Blocks.BEDROCK)) {
                        break;
                    }
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                }
                level.setBlock(surface.below(depth), random.nextInt(3) == 0 ? Blocks.PACKED_ICE.defaultBlockState() : Blocks.BLUE_ICE.defaultBlockState(), 2);
                // the walls on both sides
                for (int side = -1; side <= 1; side += 2) {
                    BlockPos wallBase = alongX ? new BlockPos(x, top, z + side) : new BlockPos(x + side, top, z);
                    for (int d = 0; d < depth; d++) {
                        BlockPos p = wallBase.below(d);
                        BlockState s = level.getBlockState(p);
                        if (!s.isAir() && s.getFluidState().isEmpty() && random.nextFloat() < 0.55F) {
                            level.setBlock(p, Blocks.BLUE_ICE.defaultBlockState(), 2);
                        }
                    }
                }
                if (i == bridge) {
                    level.setBlock(surface, Blocks.SNOW_BLOCK.defaultBlockState(), 2);
                }
                any = true;
            }
        }
        return any;
    }
}
