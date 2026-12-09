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
 * A wisteria: a short, twisting trunk under a broad, low canopy of purple blossom, with long
 * curtains of flowers hanging from the underside of the crown.
 */
public class WisteriaTree extends Feature<HandTreeConfiguration> {
    public WisteriaTree(Codec<HandTreeConfiguration> codec) {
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

        // 1. A twisting trunk that wanders one block sideways every few steps
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        for (int y = 0; y < height; y++) {
            tree.log(column.above(y), config.logBlock(), Direction.Axis.Y);
            if (y > 1 && y < height - 1 && random.nextFloat() < 0.35F) {
                column = column.relative(lean);
                tree.log(column.above(y), config.logBlock(), Direction.Axis.Y);
                if (random.nextBoolean()) {
                    lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                }
            }
        }
        BlockPos top = column.above(height);

        // 2. Three or four low limbs reaching outwards
        List<BlockPos> ends = new ArrayList<>();
        int limbs = 3 + random.nextInt(2);
        double startAngle = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < limbs; i++) {
            double angle = startAngle + i * (Math.PI * 2 / limbs) + (random.nextDouble() - 0.5) * 0.6;
            int reach = 3 + random.nextInt(2);
            BlockPos from = column.above(height - 1);
            BlockPos to = from.offset((int) Math.round(Math.cos(angle) * reach), random.nextInt(2),
                    (int) Math.round(Math.sin(angle) * reach));
            tree.line(from, to, config.logBlock());
            ends.add(to);
        }

        // 3. A broad, shallow canopy over the trunk and each limb
        tree.blob(top.above(), radius, radius * 0.4, radius, 0.95F);
        for (BlockPos end : ends) {
            tree.blob(end.above(), radius * 0.75, radius * 0.4, radius * 0.75, 0.95F);
        }
        tree.finish();

        // 4. Long curtains of blossom hanging from anywhere the canopy has open air beneath it
        List<BlockPos> canopy = new ArrayList<>(tree.leafPositions());
        for (BlockPos leaf : canopy) {
            if (level.isEmptyBlock(leaf.below()) && random.nextFloat() < 0.32F) {
                tree.hangLeaves(leaf, config.leavesBlock(), 2 + random.nextInt(4));
            }
        }

        if (random.nextFloat() < config.beeChance()) {
            tree.beeNest(column.above(2 + random.nextInt(Math.max(1, height - 3))), Direction.Plane.HORIZONTAL.getRandomDirection(random));
        }
        return true;
    }
}
