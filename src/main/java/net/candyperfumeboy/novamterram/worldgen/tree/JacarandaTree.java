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
 * A jacaranda: a stout flared base and a graceful leaning trunk that forks into three or four sweeping limbs, each ending in a
 * round, domed cloud of lilac blossom; the clouds overlap into one wide scalloped canopy with long sprays hanging from below.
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
        int height = config.baseHeight() + random.nextInt(4);   // fork and crown sit above this
        Block log = config.logBlock();
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        for (int y = 0; y <= height + 3; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }

        // A stout, flared base (2 by 2 for the first blocks, with two surface roots), then a graceful leaning trunk
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        for (int y = 0; y < 3; y++) {
            tree.log(origin.above(y).relative(lean.getClockWise()), log, Direction.Axis.Y);
        }
        for (int i = 0; i < 2; i++) {
            Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            tree.log(origin.relative(d), log, d.getAxis());
        }
        BlockPos column = origin;
        int fork = Math.max(4, height * 3 / 5);
        for (int y = 0; y < fork; y++) {
            if (y == fork / 2) {
                tree.log(column.above(y), log, Direction.Axis.Y);
                column = column.relative(lean);
            }
            tree.log(column.above(y), log, Direction.Axis.Y);
        }
        BlockPos crotch = column.above(fork);
        tree.log(crotch, log, Direction.Axis.Y);

        // Three or four limbs sweep out and up in two bends, each ending in a round, domed cloud of blossom;
        // the clouds overlap into one wide canopy with scalloped edges and open gaps between them
        int limbs = 3 + random.nextInt(2);
        double r = Math.max(3.0, config.radius());
        double turn = random.nextDouble() * Math.PI * 2;
        List<BlockPos> cloudCentres = new ArrayList<>();
        for (int i = 0; i < limbs; i++) {
            double a = turn + i * (Math.PI * 2 / limbs) + (random.nextDouble() - 0.5) * 0.5;
            int reach = 3 + random.nextInt(3);
            BlockPos start = crotch.below(random.nextInt(2));
            BlockPos mid = start.offset((int) Math.round(Math.cos(a) * reach * 0.5), 1, (int) Math.round(Math.sin(a) * reach * 0.5));
            BlockPos end = start.offset((int) Math.round(Math.cos(a) * reach), 2 + random.nextInt(2), (int) Math.round(Math.sin(a) * reach));
            tree.line(start, mid, log);
            tree.line(mid, end, log);
            BlockPos centre = end.above();
            cloudCentres.add(centre);
            tree.blob(centre, r - 0.2, 2.0, r - 0.2, 0.93F);          // the dome
            tree.blob(centre.below(), r - 1.0, 1.2, r - 1.0, 0.85F);  // a lower skirt
        }
        // the crown over the crotch, and a guaranteed leaf cap on every log end
        tree.blob(crotch.above(2), r - 0.6, 2.2, r - 0.6, 0.95F);
        tree.leaf(crotch.above());
        for (Direction d : Direction.Plane.HORIZONTAL) tree.leaf(crotch.above().relative(d));
        for (BlockPos c : cloudCentres) tree.leaf(c);
        tree.finish();

        List<BlockPos> leaves = new ArrayList<>(tree.leafPositions());
        for (int i = 0; i < 16 && !leaves.isEmpty(); i++) {
            BlockPos anchor = leaves.get(random.nextInt(leaves.size()));
            if (!tree.hasLeaf(anchor.below())) {   // only from the underside of a cloud
                tree.hangLeaves(anchor, config.leavesBlock(), 2 + random.nextInt(3));
            }
        }
        return true;
    }
}
