package net.candyperfumeboy.novamterram.worldgen.biome.features;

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
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * The Fungal Reach's signature tree: a tall, slim "sporecap" with a wide mushroom-shaped crown. Shelf fungi
 * grow up the trunk, spore blossoms hang under the cap, and the ground around the roots turns to podzol.
 */
public class SporecapTree extends Feature<NoneFeatureConfiguration> {
    public SporecapTree(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        int height = 14 + random.nextInt(5);
        net.candyperfumeboy.novamterram.worldgen.biome.features.TreeBuilder tree = new net.candyperfumeboy.novamterram.worldgen.biome.features.TreeBuilder(level, random, Blocks.JUNGLE_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES, 0.08F);

        for (int y = 0; y <= height; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }

        // 1. Slim trunk with a gentle S-bend
        Direction bend = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        for (int y = 0; y < height; y++) {
            if (y == height / 3 || y == 2 * height / 3) {
                tree.log(column.above(y), Blocks.JUNGLE_LOG, Direction.Axis.Y);
                column = column.relative(y == height / 3 ? bend : bend.getOpposite());
            }
            tree.log(column.above(y), Blocks.JUNGLE_LOG, Direction.Axis.Y);
        }
        BlockPos top = column.above(height);

        // 2. Root nubs and a ring of podzol with the odd mushroom
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.7F) {
                tree.log(origin.relative(side), Blocks.JUNGLE_LOG, side.getAxis());
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz > 9 + random.nextInt(3)) {
                    continue;
                }
                BlockPos ground = origin.offset(dx, -1, dz);
                BlockPos above = ground.above();
                if (level.getBlockState(ground).is(BlockTags.DIRT)
                        && !level.getBlockState(ground).is(Blocks.PODZOL) && random.nextFloat() < 0.75F) {
                    level.setBlock(ground, Blocks.PODZOL.defaultBlockState(), 2);
                    if (level.isEmptyBlock(above) && random.nextFloat() < 0.12F) {
                        level.setBlock(above, (random.nextBoolean() ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM).defaultBlockState(), 2);
                    }
                }
            }
        }

        // 3. Shelf fungi up the trunk
        int shelves = 2 + random.nextInt(3);
        for (int i = 0; i < shelves; i++) {
            int y = 3 + random.nextInt(Math.max(1, height - 8));
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            shelf(level, random, columnAt(origin, column, bend, height, y).above(y), side,
                    random.nextBoolean() ? Blocks.BROWN_MUSHROOM_BLOCK : Blocks.RED_MUSHROOM_BLOCK);
        }

        // 4. Side arms with small caps, then the great cap
        List<BlockPos> caps = new ArrayList<>();
        int arms = 2 + random.nextInt(2);
        double startAngle = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < arms; i++) {
            double angle = startAngle + i * (Math.PI * 2 / arms) + (random.nextDouble() - 0.5) * 0.7;
            int reach = 3 + random.nextInt(2);
            BlockPos from = column.above(height - 5 - random.nextInt(3));
            BlockPos to = from.offset((int) Math.round(Math.cos(angle) * reach), 2 + random.nextInt(2),
                    (int) Math.round(Math.sin(angle) * reach));
            tree.line(from, to, Blocks.JUNGLE_LOG);
            caps.add(to);
        }

        cap(tree, top.above(), 5.0);
        for (BlockPos end : caps) {
            cap(tree, end.above(), 2.8 + random.nextDouble());
        }
        tree.finish();

        // 5. Spore blossoms under the big cap, vines dripping from its rim
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                BlockPos under = top.offset(dx, 0, dz);
                if (dx * dx + dz * dz <= 9 && tree.hasLeaf(under.above()) && level.isEmptyBlock(under)
                        && random.nextFloat() < 0.14F) {
                    level.setBlock(under, Blocks.SPORE_BLOSSOM.defaultBlockState(), 2);
                }
            }
        }
        for (int i = 0; i < 14; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            double r = 3.5 + random.nextDouble() * 1.5;
            BlockPos rim = top.offset((int) Math.round(Math.cos(a) * r), 1, (int) Math.round(Math.sin(a) * r));
            if (tree.hasLeaf(rim) || level.getBlockState(rim).is(BlockTags.LEAVES)) {
                tree.hangVine(rim, Direction.Plane.HORIZONTAL.getRandomDirection(random), 2 + random.nextInt(4));
            }
        }
        return true;
    }

    /** The trunk column at a given height (the trunk bends at a third and two thirds of the way up). */
    private static BlockPos columnAt(BlockPos origin, BlockPos topColumn, Direction bend, int height, int y) {
        if (y < height / 3) {
            return origin;
        }
        if (y < 2 * height / 3) {
            return origin.relative(bend);
        }
        return topColumn;
    }

    /** A half-moon bracket fungus stuck to the side of the trunk. */
    private static void shelf(WorldGenLevel level, RandomSource random, BlockPos trunk, Direction side, Block block) {
        BlockPos base = trunk.relative(side);
        Direction across = side.getClockWise();
        BlockPos[] cells = {base, base.relative(across), base.relative(across.getOpposite()),
                base.relative(side), base.above()};
        for (int i = 0; i < cells.length; i++) {
            if ((i < 3 || random.nextFloat() < 0.6F) && level.isEmptyBlock(cells[i])) {
                level.setBlock(cells[i], block.defaultBlockState(), 2);
            }
        }
    }

    /** A mushroom-shaped crown: domed top, wide rim, hollow underside. */
    private static void cap(net.candyperfumeboy.novamterram.worldgen.biome.features.TreeBuilder tree, BlockPos centre, double radius) {
        tree.disc(centre.above(2), radius - 3.4, 0, 1.0F);
        tree.disc(centre.above(), radius - 1.6, 0, 1.0F);
        tree.disc(centre, radius, 0, 1.0F);
        tree.disc(centre.below(), radius, radius - 1.6, 0.65F);
        tree.disc(centre.below(2), radius, radius - 0.8, 0.22F);
    }
}
