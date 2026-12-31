package net.candyperfumeboy.novamterram.worldgen.biome.features.volcanic;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A small scoria cone: a mound of basalt, tuff and blackstone, five to nine blocks high, with a crater in the top whose floor
 * is warm magma. The kind of cone that grows on the flank or floor of a bigger volcano. Placed before the trees, on dry ground only.
 */
public class ScoriaCone extends Feature<NoneFeatureConfiguration> {
    public ScoriaCone(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int radius = 5 + random.nextInt(4);
        int height = 5 + random.nextInt(4);
        int baseY = FeatureUtil.groundY(level, origin.getX(), origin.getZ());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        pos.set(origin.getX(), baseY - 1, origin.getZ());
        if (!level.getFluidState(pos.above()).isEmpty() || !FeatureUtil.isTerrain(level.getBlockState(pos))) {
            return false;
        }
        double craterRadius = Math.max(2.0D, radius * 0.3D);
        double craterTop = height * (1.0D - craterRadius / radius);
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz) + random.nextDouble() * 0.9D - 0.45D;
                if (d > radius) continue;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                double top = d <= craterRadius ? craterTop - 2.2D + d * 0.4D : height * Math.pow(1.0D - d / radius, 1.2D);
                int topY = baseY + (int) Math.round(top);
                int groundHere = FeatureUtil.groundY(level, x, z);
                if (!level.getFluidState(pos.set(x, groundHere, z)).isEmpty()) continue;
                for (int y = Math.min(groundHere - 1, topY); y <= topY; y++) {
                    BlockState state = d <= craterRadius * 0.55D && y == topY ? crater(random) : rock(random);
                    level.setBlock(pos.set(x, y, z), state, 2);
                }
                // clear what grew in the way (grass, flowers) above the mound
                for (int y = topY + 1; y <= topY + 2; y++) {
                    pos.set(x, y, z);
                    if (!level.getBlockState(pos).isAir() && FeatureUtil.canReplace(level.getBlockState(pos))) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
        return true;
    }

    private static BlockState rock(RandomSource random) {
        int roll = random.nextInt(20);
        if (roll < 9) return Blocks.BASALT.defaultBlockState();
        if (roll < 14) return Blocks.TUFF.defaultBlockState();
        if (roll < 18) return Blocks.BLACKSTONE.defaultBlockState();
        return Blocks.SMOOTH_BASALT.defaultBlockState();
    }

    private static BlockState crater(RandomSource random) {
        return random.nextInt(3) == 0 ? Blocks.MAGMA_BLOCK.defaultBlockState() : Blocks.BLACKSTONE.defaultBlockState();
    }
}
