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
 * A tall rainforest tree: a straight trunk on small buttress roots, rising to a broad, layered crown
 * with vines hanging from its edge. The radius sets how wide the crown is (teak is broad, balsa is slim).
 */
public class CanopyTree extends Feature<HandTreeConfiguration> {
    public CanopyTree(Codec<HandTreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();
        BlockPos origin = context.origin();

        int height = config.baseHeight() + random.nextInt(5);
        double radius = config.radius();
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);

        for (int y = 0; y <= height; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }

        // 1. Straight trunk with one small step sideways
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        for (int y = 0; y < height; y++) {
            if (y == height / 2 && random.nextFloat() < 0.5F) {
                tree.log(column.above(y), config.logBlock(), Direction.Axis.Y);
                column = column.relative(lean);
            }
            tree.log(column.above(y), config.logBlock(), Direction.Axis.Y);
        }
        BlockPos top = column.above(height);

        // 2. Buttress roots
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.7F) {
                tree.log(origin.relative(side).above(), config.logBlock(), side.getAxis());
                tree.log(origin.relative(side), config.logBlock(), side.getAxis());
                if (radius > 4 && random.nextBoolean()) {
                    tree.log(origin.relative(side, 2), config.logBlock(), side.getAxis());
                }
            }
        }

        // 3. Three limbs below the crown, each with a small cap
        List<BlockPos> ends = new ArrayList<>();
        double startAngle = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 3; i++) {
            double angle = startAngle + i * (Math.PI * 2 / 3) + (random.nextDouble() - 0.5) * 0.6;
            int reach = (int) Math.round(radius * 0.7);
            BlockPos from = column.above(height - 4 - random.nextInt(2));
            BlockPos to = from.offset((int) Math.round(Math.cos(angle) * reach), 1 + random.nextInt(2),
                    (int) Math.round(Math.sin(angle) * reach));
            tree.line(from, to, config.logBlock());
            ends.add(to);
        }

        // 4. Layered crown: thick on top, hollow and ragged underneath
        tree.disc(top.above(2), radius - 1.8, 0, 1F);
        tree.disc(top.above(), radius - 0.4, 0, 1F);
        tree.disc(top, radius, 0, 1F);
        tree.disc(top.below(), radius, radius - 1.8, 0.5F);
        for (BlockPos end : ends) {
            tree.blob(end.above(), radius * 0.55, 1.4, radius * 0.55, 1F);
        }
        tree.bridge();
        tree.finish();

        // 5. Vines from the rim
        for (int i = 0; i < 9; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            double r = radius * (0.7 + random.nextDouble() * 0.3);
            BlockPos rim = top.offset((int) Math.round(Math.cos(a) * r), 0, (int) Math.round(Math.sin(a) * r));
            if (tree.hasLeaf(rim)) {
                tree.hangVine(rim, Direction.Plane.HORIZONTAL.getRandomDirection(random), 2 + random.nextInt(4));
            }
        }
        return true;
    }
}
