package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * The black spruce of the vanilla Taiga and Snowy Taiga, in vanilla spruce blocks: a thin, slightly crooked trunk that is
 * ragged and nearly bare in its lower half (short drooping twigs only), with a dense, narrow "club" of needles at the top
 * and a spiky leader. It looks nothing like the neat vanilla cone, so it reads as a different tree between them.
 */
public class BlackSpruceTree extends Feature<HandTreeConfiguration> {
    public BlackSpruceTree(Codec<HandTreeConfiguration> codec) {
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
        int height = config.baseHeight() + random.nextInt(6);
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        for (int y = 0; y <= height + 2; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }
        // a trunk that wanders one block sideways once or twice
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int kink1 = height / 3 + random.nextInt(3);
        int kink2 = height * 2 / 3 + random.nextInt(2);
        BlockPos at = origin;
        BlockPos[] column = new BlockPos[height + 1];
        for (int y = 0; y < height; y++) {
            if ((y == kink1 || (y == kink2 && random.nextBoolean())) && tree.canHold(at.relative(lean).above(y))) {
                at = at.relative(lean);
            }
            column[y] = at.above(y);
            tree.log(column[y], config.logBlock(), Direction.Axis.Y);
        }
        column[height] = at.above(height);

        int clubStart = Math.round(height * 0.52F);
        for (int y = 2; y < clubStart; y++) {
            // ragged lower trunk: a short drooping twig now and then, never a full tier
            if (random.nextFloat() < 0.22F) {
                BlockPos twig = column[y].relative(Direction.Plane.HORIZONTAL.getRandomDirection(random));
                tree.leaf(twig);
                if (random.nextFloat() < 0.4F) {
                    tree.leaf(twig.below());
                }
            }
        }
        double widest = Math.max(1.6, config.radius());
        for (int y = clubStart; y < height; y++) {
            double t = (double) (y - clubStart) / Math.max(1, height - clubStart);
            // fullest a third of the way up the club, then tapering to the leader
            double r = widest * (t < 0.35 ? 0.65 + t : 1.0 - (t - 0.35) * 1.15) + 0.2;
            if ((y - clubStart) % 2 == 0) {
                tree.disc(column[y], Math.max(1.0, r), 0.0, 0.88F);
                tree.disc(column[y].below(), Math.max(1.0, r - 0.4), Math.max(0.0, r - 1.6), 0.55F);   // drooping skirt
            } else {
                tree.disc(column[y], Math.max(0.9, r - 1.0), 0.0, 0.8F);
            }
        }
        BlockPos top = column[height];
        tree.leaf(top);
        tree.leaf(top.above());
        tree.leaf(top.above(2));
        tree.finish();
        return true;
    }
}
