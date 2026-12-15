package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * A joshua tree: a short, thick trunk that forks into a few crooked, stubby arms, each ending in a tight, spiky
 * tuft of leaves, with a ragged skirt of dead leaves hanging from some of the arms.
 */
public class JoshuaTree extends Feature<HandTreeConfiguration> {
    public JoshuaTree(Codec<HandTreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();
        BlockPos origin = context.origin();

        if (!level.getBlockState(origin.below()).is(BlockTags.SAND) && !level.getBlockState(origin.below()).is(BlockTags.DIRT)) {
            return false;
        }
        int height = config.baseHeight() + random.nextInt(3);
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        for (int y = 0; y <= height + 4; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }
        Block log = config.logBlock();
        int trunk = Math.max(2, height / 2);
        for (int y = 0; y < trunk; y++) {
            tree.log(origin.above(y), log, Direction.Axis.Y);
        }
        BlockPos fork = origin.above(trunk);
        tree.log(fork, log, Direction.Axis.Y);

        // two to four crooked arms, each bending once on the way up and ending in a tuft
        int arms = 2 + random.nextInt(3);
        double turn = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < arms; i++) {
            double a = turn + i * (Math.PI * 2 / arms) + (random.nextDouble() - 0.5) * 0.6;
            int reach = 1 + random.nextInt(2);
            BlockPos mid = fork.offset((int) Math.round(Math.cos(a) * reach), 1 + random.nextInt(2), (int) Math.round(Math.sin(a) * reach));
            int rise = 1 + random.nextInt(3);
            BlockPos end = mid.offset((int) Math.round(Math.cos(a + 0.7) * (random.nextInt(2))), rise, (int) Math.round(Math.sin(a + 0.7) * (random.nextInt(2))));
            tree.line(fork, mid, log);
            tree.line(mid, end, log);
            tree.blob(end.above(), config.radius(), config.radius() * 0.8, config.radius(), 0.85F);
            tree.leaf(end.above(2));
            if (random.nextFloat() < 0.5F) {
                tree.hangLeaves(end.below(), config.leavesBlock(), 1 + random.nextInt(2));
            }
        }
        tree.finish();
        return true;
    }
}
