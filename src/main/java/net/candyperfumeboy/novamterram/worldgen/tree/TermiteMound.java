package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** A tall rough mound of baked earth, like the termite towers of the savanna: a ragged cone of coarse dirt and packed mud. */
public class TermiteMound extends Feature<NoneFeatureConfiguration> {
    public TermiteMound(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!level.getBlockState(origin.below()).is(BlockTags.DIRT)) {
            return false;
        }
        int height = 3 + random.nextInt(4);
        double base = 1.6 + height * 0.35;
        for (int y = 0; y < height; y++) {
            double r = base * (1.0 - (double) y / (height + 1)) + (random.nextDouble() - 0.5) * 0.6;
            int m = (int) Math.ceil(r);
            for (int dx = -m; dx <= m; dx++) {
                for (int dz = -m; dz <= m; dz++) {
                    if (dx * dx + dz * dz > r * r) {
                        continue;
                    }
                    BlockPos p = origin.offset(dx, y, dz);
                    if (y == 0 || level.isEmptyBlock(p) || level.getBlockState(p).canBeReplaced()) {
                        if (!level.getBlockState(p.below()).isAir() || y == 0) {
                            level.setBlock(p, random.nextInt(3) == 0 ? Blocks.PACKED_MUD.defaultBlockState()
                                    : Blocks.COARSE_DIRT.defaultBlockState(), 2);
                        }
                    }
                }
            }
        }
        return true;
    }
}
