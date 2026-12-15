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

import java.util.ArrayList;
import java.util.List;

/**
 * A jacaranda: a graceful, slightly leaning trunk that forks into three or four spreading limbs, each carrying a
 * wide, flat-topped cloud of lilac blossom with a few green leaves among it, and hanging sprays below the crown.
 */
public class JacarandaTree extends Feature<HandTreeConfiguration> {
    public JacarandaTree(Codec<HandTreeConfiguration> codec) {
        super(codec);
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
        int height = config.baseHeight() + random.nextInt(4);
        Block log = config.logBlock();
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        for (int y = 0; y <= height + 3; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }

        // trunk: a gentle lean with one kink
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        for (int y = 0; y < height; y++) {
            if (y == height / 3 || y == height * 2 / 3) {
                tree.log(column.above(y), log, Direction.Axis.Y);
                column = column.relative(lean);
            }
            tree.log(column.above(y), log, Direction.Axis.Y);
        }
        BlockPos top = column.above(height);

        // spreading limbs, each with its own flat cloud of blossom
        int limbs = 3 + random.nextInt(2);
        double r = Math.max(2.6, config.radius());
        for (int i = 0; i < limbs; i++) {
            Direction d = Direction.from2DDataValue((i + random.nextInt(2)) % 4);
            BlockPos start = top.below(random.nextInt(3));
            BlockPos end = start.relative(d, 2 + random.nextInt(3)).relative(d.getClockWise(), random.nextInt(3) - 1).above(1 + random.nextInt(2));
            tree.line(start, end, log);
            tree.disc(end.above(), r, 0.0, 0.95F);
            tree.disc(end, r - 1.0, 0.0, 0.9F);
            tree.disc(end.below(), r - 2.0, 0.0, 0.8F);
        }
        tree.disc(top.above(), r - 0.4, 0.0, 0.95F);
        tree.disc(top, r, 0.0, 0.92F);
        tree.finish();

        List<BlockPos> leaves = new ArrayList<>(tree.leafPositions());
        for (int i = 0; i < 9 && !leaves.isEmpty(); i++) {
            tree.hangLeaves(leaves.get(random.nextInt(leaves.size())), config.leavesBlock(), 1 + random.nextInt(2));
        }
        return true;
    }
}
