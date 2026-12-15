package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * The hardy trees of the high Andes.
 * <ul>
 *   <li>QUENUA: a polylepis, a gnarled, leaning tree with two or three twisted stems and a dense, flat, wind-pruned crown.</li>
 *   <li>KRUMMHOLZ: a low, wind-bent mat of branches hugging the ground.</li>
 * </ul>
 */
public class AndeanTree extends Feature<HandTreeConfiguration> {
    public enum Kind { QUENUA, KRUMMHOLZ }

    private final Kind kind;

    public AndeanTree(Codec<HandTreeConfiguration> codec, Kind kind) {
        super(codec);
        this.kind = kind;
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();
        BlockPos origin = context.origin();

        if (!level.getBlockState(origin.below()).is(BlockTags.DIRT)) {
            return false;
        }
        Block log = config.logBlock();
        int height = config.baseHeight() + random.nextInt(kind == Kind.QUENUA ? 3 : 2);
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);   // one kind of leaf per tree
        for (int y = 0; y <= height + 1; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }
        double r = Math.max(1.8, config.radius());
        if (kind == Kind.QUENUA) {
            Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            int stems = 2 + random.nextInt(2);
            for (int s = 0; s < stems; s++) {
                Direction d = s == 0 ? lean : Direction.Plane.HORIZONTAL.getRandomDirection(random);
                int h = s == 0 ? height : height - 1 - random.nextInt(2);
                BlockPos column = origin;
                for (int y = 0; y < h; y++) {
                    tree.log(column.above(y), log, Direction.Axis.Y);
                    if (y == 1 || y == h / 2 + 1) {
                        column = column.relative(d);
                    }
                }
                BlockPos top = column.above(h);
                tree.disc(top, r, 0.0, 0.95F);
                tree.disc(top.above(), r - 1.2, 0.0, 0.92F);
                tree.disc(top.below(), r - 0.8, 1.0, 0.8F);
            }
        } else {
            BlockPos base = origin;
            for (int y = 0; y < height; y++) {
                tree.log(base.above(y), log, Direction.Axis.Y);
            }
            BlockPos top = base.above(height - 1);
            for (int i = 0; i < 3; i++) {
                Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                BlockPos end = top.relative(d, 2).below(random.nextInt(2));
                tree.line(top, end, log);
                tree.disc(end.above(), 1.8, 0.0, 0.9F);
            }
            tree.disc(top.above(), r, 0.0, 0.92F);
        }
        tree.finish();
        return true;
    }
}
