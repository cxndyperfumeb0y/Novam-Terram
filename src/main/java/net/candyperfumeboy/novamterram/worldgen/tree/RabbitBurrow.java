package net.candyperfumeboy.novamterram.worldgen.tree;

import net.candyperfumeboy.novamterram.util.Ground;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A rabbit burrow: a hole in the ground ringed with coarse dirt, with a short tunnel running east to a small chamber.
 * The layout is fixed (the rabbits in NTRabbitEvents rely on it): with G the ground block, the hole is G itself,
 * the tunnel is G-1 and G-1 plus one east, and the chamber is G-1 plus two east.
 */
public class RabbitBurrow extends Feature<NoneFeatureConfiguration> {
    public RabbitBurrow(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    /** The chamber a rabbit hides in, for a hole at the given ground position. */
    public static BlockPos chamber(BlockPos ground) {
        return ground.below().east(2);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos g = context.origin().below();
        if (!level.isEmptyBlock(context.origin()) || !level.getBlockState(g).is(BlockTags.DIRT) && !level.getBlockState(g).is(BlockTags.SAND)) {
            return false;
        }
        // the whole burrow must lie in solid, dry ground
        BlockPos[] solid = {g.east(), g.east(2), g.east(3), g.below().east(3), g.below(2), g.below(2).east(), g.below(2).east(2),
                g.below().west(), g.below().north(), g.below().south(), g.below().east().north(), g.below().east().south(),
                g.below().east(2).north(), g.below().east(2).south()};
        for (BlockPos p : solid) {
            if (!Ground.solid(level, p) || !level.getFluidState(p).isEmpty()) return false;
        }
        BlockPos[] ring = {g.north(), g.south(), g.west(), g.east()};
        for (BlockPos p : ring) {
            if (!level.getBlockState(p).is(BlockTags.DIRT) && !level.getBlockState(p).is(BlockTags.SAND)) return false;
            if (!level.isEmptyBlock(p.above()) && !level.getBlockState(p.above()).canBeReplaced()) return false;
        }
        for (BlockPos p : ring) {
            this.setBlock(level, p, Blocks.COARSE_DIRT.defaultBlockState());
        }
        this.setBlock(level, g, Blocks.AIR.defaultBlockState());
        this.setBlock(level, g.below(), Blocks.AIR.defaultBlockState());
        this.setBlock(level, g.below().east(), Blocks.AIR.defaultBlockState());
        this.setBlock(level, chamber(g), Blocks.AIR.defaultBlockState());
        return true;
    }
}
