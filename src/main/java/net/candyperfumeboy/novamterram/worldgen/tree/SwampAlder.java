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
 * The alder of the cool Swamp (update 116): a short, leaning tree with a slightly flared foot, a trunk that forks into
 * two or three crooked leaders, and a wide, lumpy, rounded crown with a low side branch that droops towards the water.
 * It is nothing like the conical alder of the carr: broad and gnarled, a swamp tree.
 */
public class SwampAlder extends Feature<HandTreeConfiguration> {
    public SwampAlder(Codec<HandTreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();
        BlockPos base = context.origin();
        for (int i = 0; i < 3 && level.getBlockState(base.below()).isAir(); i++) {
            base = base.below();
        }
        if (!level.getBlockState(base.below()).is(BlockTags.DIRT)) {
            return false;
        }
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F).wet();
        int height = config.baseHeight() + random.nextInt(3);
        for (int y = 0; y <= height + 2; y++) {
            if (!tree.canHold(base.above(y))) {
                return false;
            }
        }

        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        // the foot: one root buttress on the side the tree leans away from
        tree.log(base, config.logBlock(), Direction.Axis.Y);
        tree.log(base.relative(lean.getOpposite()), config.logBlock(), Direction.Axis.Y);

        // the main trunk climbs with a slow lean, then forks
        int fork = Math.max(3, height * 11 / 20);
        BlockPos at = base;
        for (int y = 1; y <= fork; y++) {
            if (y % 3 == 0) {
                at = at.relative(lean);
            }
            tree.log(at.above(y), config.logBlock(), Direction.Axis.Y);
        }
        BlockPos forkAt = at.above(fork);

        // two or three leaders, each crooked, each carrying a rounded clump
        int leaders = 2 + (random.nextInt(3) == 0 ? 1 : 0);
        double turn = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < leaders; i++) {
            double angle = turn + i * (Math.PI * 2 / leaders) + (random.nextDouble() - 0.5) * 0.5;
            int rise = Math.max(2, height - fork + random.nextInt(2) - i);
            int out = 2 + random.nextInt(2);
            BlockPos tip = forkAt.offset((int) Math.round(Math.cos(angle) * out), rise, (int) Math.round(Math.sin(angle) * out));
            BlockPos kink = forkAt.offset((int) Math.round(Math.cos(angle) * Math.max(1, out - 1)), Math.max(1, rise / 2), (int) Math.round(Math.sin(angle) * Math.max(1, out - 1)));
            tree.line(forkAt, kink, config.logBlock());
            tree.line(kink, tip, config.logBlock());
            tree.blob(tip, 3.2, 2.3, 3.2, 0.92F);
            tree.blob(tip.above(), 2.0, 1.4, 2.0, 0.9F);
        }
        tree.blob(forkAt.above(2), 3.0, 2.0, 3.0, 0.85F);

        // a low side bough with a drooping skirt of leaves
        Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos low = at.above(Math.max(2, fork - 1));
        BlockPos lowTip = low.relative(side, 3).above();
        tree.line(low, lowTip, config.logBlock());
        tree.blob(lowTip, 2.2, 1.4, 2.2, 0.85F);
        tree.finish();
        return true;
    }
}
