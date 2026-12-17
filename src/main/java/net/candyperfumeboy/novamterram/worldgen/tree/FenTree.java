package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import java.util.ArrayList;
import java.util.List;

/**
 * More shapes for the Cypress Fen, so it is not one tree repeated:
 * <ul>
 *   <li>TUPELO: a swollen-footed, leaning tree with a few heavy limbs and a broad, drooping crown;</li>
 *   <li>POND: a slim pond cypress, a narrow flame of short feathery tiers with no wide foot;</li>
 *   <li>BUTTONBUSH: a low, wide thicket of flowering shrub standing in the shallows;</li>
 *   <li>CLUMP: a multi-stemmed alder, three or four slender trunks leaning apart from one stool, each with its own small crown.</li>
 * </ul>
 */
public class FenTree extends Feature<HandTreeConfiguration> {
    public enum Style { TUPELO, POND, BUTTONBUSH, CLUMP }

    private final Style style;

    public FenTree(Codec<HandTreeConfiguration> codec, Style style) {
        super(codec);
        this.style = style;
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();

        BlockPos base = context.origin();
        for (int i = 0; i < 4 && (level.getBlockState(base.below()).is(Blocks.WATER) || level.getBlockState(base.below()).isAir()); i++) {
            base = base.below();
        }
        if (!level.getBlockState(base.below()).is(BlockTags.DIRT)) {
            return false;
        }
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F).wet();
        int height = config.baseHeight() + random.nextInt(style == Style.BUTTONBUSH ? 2 : 5);
        for (int y = 0; y <= height + 2; y++) {
            if (!tree.canHold(base.above(y))) {
                return false;
            }
        }
        switch (style) {
            case TUPELO -> tupelo(tree, config, base, height, random);
            case POND -> pond(tree, config, base, height, random);
            case BUTTONBUSH -> bush(tree, config, base, height, random);
            case CLUMP -> clump(tree, config, base, height, random);
        }
        tree.finish();
        return true;
    }

    private void tupelo(TreeBuilder tree, HandTreeConfiguration config, BlockPos base, int height, RandomSource random) {
        // swollen foot: a ring of logs round the base, one block high, on some sides
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.7F) {
                tree.log(base.relative(d), config.logBlock(), Direction.Axis.Y);
            }
        }
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos at = base;
        int kink = height / 2 + random.nextInt(2);
        BlockPos[] column = new BlockPos[height + 1];
        for (int y = 0; y < height; y++) {
            if (y == kink) {
                at = at.relative(lean);
            }
            column[y] = at.above(y);
            tree.log(column[y], config.logBlock(), Direction.Axis.Y);
        }
        column[height] = at.above(height);
        int limbs = 3 + random.nextInt(2);
        double turn = random.nextDouble() * Math.PI * 2;
        List<BlockPos> tips = new ArrayList<>();
        for (int i = 0; i < limbs; i++) {
            double angle = turn + i * (Math.PI * 2 / limbs) + (random.nextDouble() - 0.5) * 0.5;
            int len = 3 + random.nextInt(3);
            BlockPos from = column[Math.max(2, height - 3 - random.nextInt(3))];
            BlockPos tip = from.offset((int) Math.round(Math.cos(angle) * len), 1 + random.nextInt(2), (int) Math.round(Math.sin(angle) * len));
            tree.line(from, tip, config.logBlock());
            tree.blob(tip, 2.4, 1.5, 2.4, 0.85F);
            tips.add(tip);
        }
        tree.blob(column[height], 2.6, 1.8, 2.6, 0.9F);
        // drooping curtains from the rim of the crown
        for (BlockPos tip : tips) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
                if (random.nextFloat() < 0.5F) {
                    tree.hangLeaves(tip.relative(d, 2).below(), config.leavesBlock(), 1 + random.nextInt(3));
                }
            }
        }
    }

    private void pond(TreeBuilder tree, HandTreeConfiguration config, BlockPos base, int height, RandomSource random) {
        for (int y = 0; y < height; y++) {
            tree.log(base.above(y), config.logBlock(), Direction.Axis.Y);
        }
        int start = Math.max(4, height / 2);
        for (int y = start; y < height; y += 2) {
            double t = (double) (y - start) / Math.max(1, height - start);
            double r = 2.3 - 1.4 * t;
            tree.disc(base.above(y), r, 0.0, 0.8F);
            tree.disc(base.above(y + 1), Math.max(0.8, r - 1.0), 0.0, 0.7F);
        }
        tree.leaf(base.above(height));
        tree.leaf(base.above(height + 1));
    }

    private void clump(TreeBuilder tree, HandTreeConfiguration config, BlockPos base, int height, RandomSource random) {
        int stems = 3 + random.nextInt(2);
        double turn = random.nextDouble() * Math.PI * 2;
        tree.log(base, config.logBlock(), Direction.Axis.Y);
        for (int i = 0; i < stems; i++) {
            Direction out = Direction.fromYRot(Math.toDegrees(turn + i * (Math.PI * 2 / stems)));
            int h = height - 2 + random.nextInt(4);
            BlockPos at = base;
            for (int y = 0; y < h; y++) {
                if (y > 0 && y % 3 == 0) {
                    at = at.relative(out);
                }
                tree.log(at.above(y), config.logBlock(), Direction.Axis.Y);
            }
            BlockPos top = at.above(h);
            tree.log(top, config.logBlock(), Direction.Axis.Y);
            tree.blob(top.above(), 2.0, 2.2, 2.0, 0.9F);
            tree.leaf(top.above(3));
        }
    }

    private void bush(TreeBuilder tree, HandTreeConfiguration config, BlockPos base, int height, RandomSource random) {
        tree.log(base, config.logBlock(), Direction.Axis.Y);
        tree.log(base.above(), config.logBlock(), Direction.Axis.Y);
        for (int i = 0; i < 3; i++) {
            BlockPos c = base.offset(random.nextInt(5) - 2, 1 + random.nextInt(2), random.nextInt(5) - 2);
            tree.blob(c, 1.8, 1.2, 1.8, 0.85F);
        }
        tree.blob(base.above(2), 2.2, 1.3, 2.2, 0.9F);
    }
}
