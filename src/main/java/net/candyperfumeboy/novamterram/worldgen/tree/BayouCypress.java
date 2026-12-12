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
 * The bald cypress of the Cypress Fen. It stands in the shallows with a flared, fluted foot, a tall straight trunk,
 * and a flat-topped crown of wide horizontal boughs, each carrying a thin plate of feathery foliage and curtains of
 * hanging moss (vines). The ghost kind is the same tree long dead: a grey spar with a snapped top and a few broken limbs.
 */
public class BayouCypress extends Feature<HandTreeConfiguration> {
    public enum Kind { LIVE, GHOST }

    private final Kind kind;

    public BayouCypress(Codec<HandTreeConfiguration> codec, Kind kind) {
        super(codec);
        this.kind = kind;
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();

        // Find the bed: the tree may be started on the water's surface, so go down through up to 3 blocks of water
        BlockPos base = context.origin();
        for (int i = 0; i < 4 && (level.getBlockState(base.below()).is(Blocks.WATER) || level.getBlockState(base.below()).isAir()); i++) {
            base = base.below();
        }
        if (!level.getBlockState(base.below()).is(BlockTags.DIRT)) {
            return false;
        }
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F).wet();
        boolean live = kind == Kind.LIVE;
        int height = config.baseHeight() + random.nextInt(live ? 7 : 5);
        for (int y = 0; y <= height + 2; y++) {
            if (!tree.canHold(base.above(y))) {
                return false;
            }
        }

        // The flared, fluted foot: wide at the bed, drawn in to the trunk over three blocks
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                BlockPos foot = base.offset(dx, 0, dz);
                boolean flute = (Math.abs(dx) == Math.abs(dz) || dx == 0 || dz == 0) && d <= 2.0;   // lobes on the diagonals and axes
                if (d <= 1.3 || (flute && d > 1.3 && random.nextFloat() < 0.7F)) {
                    if (level.getBlockState(foot.below()).is(BlockTags.DIRT) || d <= 1.0) {
                        tree.log(foot, config.logBlock(), Direction.Axis.Y);
                    }
                }
                if (d <= 1.0 || (d <= 1.5 && random.nextBoolean())) {
                    tree.log(foot.above(), config.logBlock(), Direction.Axis.Y);
                }
            }
        }
        for (int y = 2; y < height; y++) {
            tree.log(base.above(y), config.logBlock(), Direction.Axis.Y);
        }
        tree.log(base.above(2).north(), config.logBlock(), Direction.Axis.Y);   // the trunk is a touch thicker low down

        if (!live) {
            // Broken limbs and a snapped crown
            int limbs = 3 + random.nextInt(3);
            for (int i = 0; i < limbs; i++) {
                Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                BlockPos from = base.above(height / 2 + random.nextInt(Math.max(1, height / 2 - 1)));
                int len = 1 + random.nextInt(3);
                for (int k = 1; k <= len; k++) {
                    tree.log(from.relative(side, k).above(k / 2), config.logBlock(), side.getAxis());
                }
            }
            tree.finish();
            return true;
        }

        // The crown: tiers of wide, level boughs, shortest at the top
        int crownStart = Math.max(5, (int) (height * 0.55));
        double reachMax = config.radius();
        double turn = random.nextDouble() * Math.PI * 2;
        int tier = 0;
        for (int y = crownStart; y < height - 1; y += 3, tier++) {
            double t = (double) (y - crownStart) / Math.max(1, height - crownStart);
            double reach = reachMax * (1.0 - 0.65 * t);
            int boughs = 3 + random.nextInt(2);
            for (int b = 0; b < boughs; b++) {
                double angle = turn + tier * 0.9 + b * (Math.PI * 2 / boughs) + (random.nextDouble() - 0.5) * 0.6;
                int len = Math.max(2, (int) Math.round(reach * (0.75 + random.nextDouble() * 0.4)));
                BlockPos from = base.above(y);
                BlockPos tip = from.offset((int) Math.round(Math.cos(angle) * len), random.nextInt(3) == 0 ? 1 : 0, (int) Math.round(Math.sin(angle) * len));
                tree.line(from, tip, config.logBlock());
                // a thin, level plate of foliage on the bough, thicker at its tip
                tree.disc(tip, 2.3, 0.0, 0.85F);
                tree.disc(tip.above(), 1.5, 0.0, 0.8F);
                BlockPos mid = from.offset((tip.getX() - from.getX()) / 2, 0, (tip.getZ() - from.getZ()) / 2);
                tree.disc(mid.above(), 1.5, 0.0, 0.6F);
            }
            tree.disc(base.above(y + 1), 1.8, 0.0, 0.75F);
        }
        tree.disc(base.above(height - 1), 2.2, 0.0, 0.9F);
        tree.disc(base.above(height), 1.5, 0.0, 0.9F);
        tree.leaf(base.above(height + 1));
        tree.finish();

        // Hanging moss (vines) from the rim of the crown
        List<BlockPos> rim = new ArrayList<>(tree.leafPositions());
        for (BlockPos leaf : rim) {
            if (random.nextFloat() < 0.14F) {
                tree.hangVine(leaf, Direction.Plane.HORIZONTAL.getRandomDirection(random), 2 + random.nextInt(4));
            }
        }
        return true;
    }
}
