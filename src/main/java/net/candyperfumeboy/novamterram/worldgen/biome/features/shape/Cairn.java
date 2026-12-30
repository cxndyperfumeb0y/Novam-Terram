package net.candyperfumeboy.novamterram.worldgen.biome.features.shape;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** A small stack of stones, the kind hikers leave to mark a trail: wide at the bottom, one stone on top. */
public class Cairn extends Feature<NoneFeatureConfiguration> {
    public Cairn(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos ground = FeatureUtil.groundBelow(level, context.origin());
        if (ground == null || !level.getFluidState(ground.above()).isEmpty()) {
            return false;
        }
        BlockPos base = ground.above();
        if (!level.isEmptyBlock(base)) {
            return false;
        }

        // Layer 1: a plus shape, with a random arm missing
        place(level, random, base);
        Direction missing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (side != missing) {
                place(level, random, base.relative(side));
            }
        }

        // Layer 2: the middle and one arm
        place(level, random, base.above());
        if (random.nextBoolean()) {
            place(level, random, base.above().relative(missing.getOpposite()));
        }

        // The tower on top, ending in a slab
        int tower = 1 + random.nextInt(3);
        BlockPos top = base.above(2);
        for (int i = 0; i < tower; i++) {
            place(level, random, top.above(i));
        }
        FeatureUtil.setIfReplaceable(level, top.above(tower), Blocks.ANDESITE_SLAB.defaultBlockState());
        return true;
    }

    private void place(WorldGenLevel level, RandomSource random, BlockPos pos) {
        int roll = random.nextInt(10);
        BlockState stone = roll < 4 ? Blocks.ANDESITE.defaultBlockState()
                : roll < 7 ? Blocks.COBBLESTONE.defaultBlockState()
                : roll < 9 ? Blocks.STONE.defaultBlockState()
                : Blocks.TUFF.defaultBlockState();
        FeatureUtil.setIfReplaceable(level, pos, stone);
    }
}
