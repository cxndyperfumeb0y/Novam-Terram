package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import java.util.ArrayList;
import java.util.List;

/**
 * An olive: a short, gnarled trunk that kinks as it climbs, splitting into a few twisted boughs
 * under wide, sparse, silvery clouds of leaves, with fruit hanging underneath.
 */
public class OliveTree extends Feature<HandTreeConfiguration> {
    public OliveTree(Codec<HandTreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();
        BlockPos origin = context.origin();

        int height = config.baseHeight() + random.nextInt(2);
        double radius = config.radius();
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);

        for (int y = 0; y <= height; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }

        // 1. A trunk that wanders: now and then it steps sideways
        BlockPos column = origin;
        for (int y = 0; y < height; y++) {
            tree.log(column.above(y), config.logBlock(), Direction.Axis.Y);
            if (y >= 1 && y <= height - 2 && random.nextFloat() < 0.45F) {
                column = column.relative(Direction.Plane.HORIZONTAL.getRandomDirection(random));
                tree.log(column.above(y), config.logBlock(), Direction.Axis.Y);
            }
        }
        BlockPos top = column.above(height - 1);

        // 2. Two or three boughs
        List<BlockPos> ends = new ArrayList<>();
        int boughs = 2 + random.nextInt(2);
        double startAngle = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < boughs; i++) {
            double angle = startAngle + i * (Math.PI * 2 / boughs) + (random.nextDouble() - 0.5) * 0.6;
            int reach = 3 + random.nextInt(2);
            BlockPos to = top.offset((int) Math.round(Math.cos(angle) * reach), 1 + random.nextInt(2),
                    (int) Math.round(Math.sin(angle) * reach));
            tree.line(top, to, config.logBlock());
            ends.add(to);
        }

        // 3. Wide, sparse clouds so the sky shows through
        tree.blob(top.above(), radius * 0.9, radius * 0.5, radius * 0.9, 0.85F);
        for (BlockPos end : ends) {
            tree.blob(end.above(), radius, radius * 0.55, radius, 0.85F);
        }
        tree.finish();

        // 4. Fruit under the lower leaves
        for (BlockPos leaf : tree.leafPositions()) {
            BlockPos under = leaf.below();
            if (level.isEmptyBlock(under) && random.nextFloat() < 0.14F) {
                level.setBlock(under, NTBlocks.OLIVE_HANGING.get().defaultBlockState(), 2);
            }
        }
        return true;
    }
}
