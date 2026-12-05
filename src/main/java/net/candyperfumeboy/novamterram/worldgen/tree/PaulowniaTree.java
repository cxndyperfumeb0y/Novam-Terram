package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import java.util.ArrayList;
import java.util.List;

/**
 * A paulownia: a clean trunk that spreads at the top into a wide, flat-topped crown of separate
 * leaf clouds, each trailing short hanging clusters of blossom.
 */
public class PaulowniaTree extends Feature<HandTreeConfiguration> {
    public PaulowniaTree(Codec<HandTreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();
        BlockPos origin = context.origin();

        int height = config.baseHeight() + random.nextInt(3);
        double radius = config.radius();
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);

        for (int y = 0; y <= height; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }

        // 1. Trunk with one lazy sideways step halfway up
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        for (int y = 0; y < height; y++) {
            if (y == height / 2 && random.nextFloat() < 0.6F) {
                tree.log(column.above(y), config.logBlock(), Direction.Axis.Y);
                column = column.relative(lean);
            }
            tree.log(column.above(y), config.logBlock(), Direction.Axis.Y);
        }
        BlockPos top = column.above(height);

        // 2. Four or five limbs, like a candelabra
        List<BlockPos> ends = new ArrayList<>();
        int limbs = 4 + random.nextInt(2);
        double startAngle = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < limbs; i++) {
            double angle = startAngle + i * (Math.PI * 2 / limbs) + (random.nextDouble() - 0.5) * 0.5;
            int reach = 3 + random.nextInt(2);
            BlockPos from = column.above(height - 2 - random.nextInt(2));
            BlockPos to = from.offset((int) Math.round(Math.cos(angle) * reach), 1 + random.nextInt(2),
                    (int) Math.round(Math.sin(angle) * reach));
            tree.line(from, to, config.logBlock());
            ends.add(to);
        }

        // 3. A flat cloud on each limb and one over the trunk
        tree.blob(top.above(), radius, radius * 0.55, radius, 1F);
        for (BlockPos end : ends) {
            tree.blob(end.above(), radius * 0.8, radius * 0.5, radius * 0.8, 0.95F);
        }
        tree.finish();

        // 4. Hanging blossom clusters under the edges of the clouds
        List<BlockPos> centres = new ArrayList<>(ends);
        centres.add(top);
        for (BlockPos centre : centres) {
            for (int i = 0; i < 5; i++) {
                double a = random.nextDouble() * Math.PI * 2;
                double r = radius * (0.5 + random.nextDouble() * 0.4);
                BlockPos rim = centre.offset((int) Math.round(Math.cos(a) * r), 0, (int) Math.round(Math.sin(a) * r));
                if (tree.hasLeaf(rim.above()) || tree.hasLeaf(rim)) {
                    tree.hangLeaves(tree.hasLeaf(rim) ? rim : rim.above(), config.leavesBlock(), 1 + random.nextInt(3));
                }
            }
        }

        // 5. The odd bee nest
        if (random.nextFloat() < config.beeChance()) {
            tree.beeNest(column.above(3 + random.nextInt(Math.max(1, height - 5))), Direction.Plane.HORIZONTAL.getRandomDirection(random));
        }
        return true;
    }
}
