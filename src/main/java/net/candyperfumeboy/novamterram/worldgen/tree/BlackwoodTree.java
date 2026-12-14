package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * The conifers of the Blackwood Forest.
 * <ul>
 *   <li>RED_SPRUCE: a tall, dense, dark cone. Each tier of needles ends in a drooping skirt, so the outline is
 *       shaggy and layered, and the crown is narrow for its height.</li>
 *   <li>GREAT: a giant red spruce on a 2x2 trunk with root flares, the same shape on a grand scale (also what four saplings grow).</li>
 *   <li>PINE: a black pine: a tall straight bare trunk topped by a few irregular clumps of needles on short limbs.</li>
 *   <li>SNAG: a dead red spruce: a grey trunk with broken limb stubs.</li>
 *   <li>SHRUB: a tiny dark oak stem under a small tuft of red leaves, on a little patch of red podzol.</li>
 * </ul>
 */
public class BlackwoodTree extends Feature<HandTreeConfiguration> {
    public enum Kind { RED_SPRUCE, GREAT, PINE, SNAG, SHRUB }

    private final Kind kind;

    public BlackwoodTree(Codec<HandTreeConfiguration> codec, Kind kind) {
        super(codec);
        this.kind = kind;
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();
        BlockPos origin = context.origin();

        if (!isSoil(level, origin.below())) {
            return false;
        }
        boolean big = kind == Kind.GREAT;
        if (big && (!isSoil(level, origin.below().east()) || !isSoil(level, origin.below().south()) || !isSoil(level, origin.below().east().south()))) {
            return false;
        }
        // every crown is red spruce needles only; no plain spruce is mixed in
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        int height = config.baseHeight() + random.nextInt(big ? 9 : kind == Kind.SNAG ? 5 : kind == Kind.SHRUB ? 2 : 7);
        for (int y = 0; y <= height + 1; y++) {
            if (!tree.canHold(origin.above(y)) || (big && !(tree.canHold(origin.above(y).east()) && tree.canHold(origin.above(y).south())
                    && tree.canHold(origin.above(y).east().south())))) {
                return false;
            }
        }
        switch (kind) {
            case RED_SPRUCE -> spruce(tree, config, origin, height, random);
            case GREAT -> great(tree, config, origin, height, random);
            case PINE -> pine(tree, config, origin, height, random);
            case SNAG -> snag(tree, config, origin, height, random);
            case SHRUB -> shrub(level, tree, config, origin, height, random);
        }
        tree.finish();
        return true;
    }

    private static boolean isSoil(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(BlockTags.DIRT) || level.getBlockState(pos).is(Blocks.MOSS_BLOCK);
    }

    private void spruce(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random) {
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), config.logBlock(), Direction.Axis.Y);
        }
        int widest = Math.max(2, Math.round(config.radius()));
        int r = 1;
        int tierMax = 2;
        for (int y = height - 1; y >= 4; y--) {
            tree.disc(origin.above(y), r + 0.4, 0.0, 1.0F);
            if (r == tierMax && y > 5 && y % 2 == 0) {
                // the drooping skirt at the foot of a tier
                tree.disc(origin.above(y - 1), r + 0.6, r - 0.6, 0.9F);
            }
            if (++r > tierMax) {
                r = 1;
                tierMax = Math.min(widest, tierMax + 1);
            }
        }
        tree.leaf(origin.above(height));
        tree.leaf(origin.above(height + 1));
        tree.leaf(origin.above(height + 2));
        tree.disc(origin.above(height), 1.0, 0.0, 0.95F);
    }

    private void great(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random) {
        for (int y = 0; y < height; y++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    // the four logs of the trunk thin to one near the top
                    if (y < height - 9 || (dx == 0 && dz == 0)) {
                        tree.log(origin.offset(dx, y, dz), config.logBlock(), Direction.Axis.Y);
                    }
                }
            }
        }
        // root flares, one block high, on some sides
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.75F) {
                BlockPos root = origin.offset(d.getStepX() < 0 ? -1 : d.getStepX() > 0 ? 2 : random.nextInt(2),
                        0, d.getStepZ() < 0 ? -1 : d.getStepZ() > 0 ? 2 : random.nextInt(2));
                tree.log(root, config.logBlock(), Direction.Axis.Y);
                if (random.nextFloat() < 0.4F) {
                    tree.log(root.above(), config.logBlock(), Direction.Axis.Y);
                }
            }
        }
        int widest = Math.max(3, Math.round(config.radius()));
        int r = 1;
        int tierMax = 3;
        for (int y = height - 1; y >= 9; y--) {
            double radius = r + 0.6;
            tree.disc(origin.above(y), radius, 0.0, 0.96F);
            tree.disc(origin.above(y).offset(1, 0, 1), radius, 0.0, 0.96F);
            if (r == tierMax) {
                tree.disc(origin.above(y - 1), r + 1.2, r - 1.0, 0.65F);
                tree.disc(origin.above(y - 1).offset(1, 0, 1), r + 1.2, r - 1.0, 0.65F);
            }
            if (++r > tierMax) {
                r = 1;
                tierMax = Math.min(widest, tierMax + 1);
            }
        }
        for (int i = 0; i < 3; i++) {
            tree.leaf(origin.above(height + i));
        }
        tree.disc(origin.above(height), 1.3, 0.0, 0.95F);
    }

    private void pine(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random) {
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), config.logBlock(), Direction.Axis.Y);
        }
        // a few short limbs under the crown, each ending in a clump of needles
        int firstLimb = Math.max(6, height * 3 / 5);
        for (int y = firstLimb; y < height - 2; y += 3 + random.nextInt(2)) {
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            int len = 2 + random.nextInt(2);
            BlockPos at = origin.above(y);
            for (int i = 1; i <= len; i++) {
                at = at.relative(side);
                if (i == len) {
                    at = at.above();
                }
                tree.log(at, config.logBlock(), side.getAxis());
            }
            tree.blob(at.above(), 2.4, 1.2, 2.4, 0.9F);
        }
        // the crown: a loose rounded plume
        double plume = Math.max(2.0, config.radius());
        tree.blob(origin.above(height), plume, 2.2, plume, 0.92F);
        tree.blob(origin.above(height + 2), plume * 0.6, 1.4, plume * 0.6, 0.95F);
    }

    private void shrub(WorldGenLevel level, TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random) {
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), config.logBlock(), Direction.Axis.Y);
        }
        // a small tuft, about three blocks across
        tree.blob(origin.above(height), 1.6, 1.0, 1.6, 0.9F);
        tree.leaf(origin.above(height + 1));
        // red podzol round the foot of the shrub
        BlockState podzol = NTBlocks.RED_PODZOL.get().defaultBlockState();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if ((dx != 0 || dz != 0) && dx * dx + dz * dz <= 5 && random.nextFloat() < 0.85F) {
                    BlockPos ground = origin.offset(dx, -1, dz);
                    BlockState above = level.getBlockState(ground.above());
                    if (isSoil(level, ground) && (above.isAir() || above.canBeReplaced())) {
                        level.setBlock(ground, podzol, 2);
                    }
                }
            }
        }
    }

    private void snag(TreeBuilder tree, HandTreeConfiguration config, BlockPos origin, int height, RandomSource random) {
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), config.logBlock(), Direction.Axis.Y);
        }
        for (int y = 3; y < height - 1; y += 2) {
            if (random.nextFloat() < 0.7F) {
                Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                BlockPos stub = origin.above(y).relative(side);
                tree.log(stub, config.logBlock(), side.getAxis());
                if (random.nextFloat() < 0.4F) {
                    tree.log(stub.relative(side).above(), config.logBlock(), Direction.Axis.Y);
                }
            }
        }
    }
}
