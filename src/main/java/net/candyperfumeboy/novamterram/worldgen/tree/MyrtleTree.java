package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * A myrtle: a small, vase-shaped tree with two or three slim stems rising from one base,
 * each carrying a rounded puff of blossom, with a few low puffs round the middle.
 */
public class MyrtleTree extends Feature<HandTreeConfiguration> {
    public MyrtleTree(Codec<HandTreeConfiguration> codec) {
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

        for (int y = 0; y <= 2; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }

        // The short shared base
        tree.log(origin, config.logBlock(), Direction.Axis.Y);
        tree.log(origin.above(), config.logBlock(), Direction.Axis.Y);

        // Stems leaning outwards, each ending in a puff
        int stems = 2 + random.nextInt(2);
        double startAngle = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < stems; i++) {
            double angle = startAngle + i * (Math.PI * 2 / stems) + (random.nextDouble() - 0.5) * 0.5;
            int lean = 2 + random.nextInt(2);
            int stemHeight = height - random.nextInt(2);
            BlockPos end = origin.offset((int) Math.round(Math.cos(angle) * lean), stemHeight, (int) Math.round(Math.sin(angle) * lean));
            tree.line(origin.above(), end, config.logBlock());
            tree.blob(end.above(), radius, radius * 0.8, radius, 1F);
            // A smaller puff part-way up the stem, on the outside
            BlockPos mid = origin.offset((int) Math.round(Math.cos(angle) * (lean + 1)), stemHeight - 2, (int) Math.round(Math.sin(angle) * (lean + 1)));
            if (random.nextFloat() < 0.7F) {
                tree.blob(mid, radius * 0.6, radius * 0.5, radius * 0.6, 0.9F);
            }
        }
        // Fill the gap in the middle so the crown looks whole
        tree.blob(origin.above(height - 1), radius * 0.8, radius * 0.6, radius * 0.8, 0.9F);
        tree.finish();

        if (random.nextFloat() < config.beeChance()) {
            tree.beeNest(origin.above(2), Direction.Plane.HORIZONTAL.getRandomDirection(random));
        }
        return true;
    }
}
