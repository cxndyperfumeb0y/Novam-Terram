package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * The Caldera Grotto's signature tree: a volcanic banyan. A leaning trunk on buttress roots, spreading
 * limbs that carry wide, flat, umbrella-shaped canopies, aerial roots dropping to the ground and curtains of
 * glow berries hanging from the leaf edges.
 */
public class CalderaBanyan extends Feature<NoneFeatureConfiguration> {
    public CalderaBanyan(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        int height = 9 + random.nextInt(4);
        TreeBuilder tree = new TreeBuilder(level, random, Blocks.JUNGLE_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES, 0.06F);

        // Room for the trunk
        for (int y = 0; y <= height; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }

        // 1. Trunk: leans a little, stepping sideways now and then
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos column = origin;
        for (int y = 0; y < height; y++) {
            if (y >= 3 && y % 3 == 0 && random.nextFloat() < 0.7F) {
                tree.log(column.above(y), Blocks.JUNGLE_LOG, Direction.Axis.Y);
                column = column.relative(lean);
            }
            tree.log(column.above(y), Blocks.JUNGLE_LOG, Direction.Axis.Y);
        }
        BlockPos top = column.above(height);

        // 2. Buttress roots flaring out around the base
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.75F) {
                tree.log(origin.relative(side).above(), Blocks.JUNGLE_LOG, side.getAxis());
                tree.log(origin.relative(side, 2), Blocks.JUNGLE_LOG, side.getAxis());
                if (random.nextFloat() < 0.4F) {
                    tree.log(origin.relative(side, 3), Blocks.JUNGLE_LOG, side.getAxis());
                }
            }
        }

        // 3. Limbs, each ending in an umbrella canopy
        List<BlockPos> ends = new ArrayList<>();
        int limbs = 3 + random.nextInt(2);
        double startAngle = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < limbs; i++) {
            double angle = startAngle + i * (Math.PI * 2 / limbs) + (random.nextDouble() - 0.5) * 0.6;
            int reach = 4 + random.nextInt(2);
            int startY = height - 4 - random.nextInt(2);
            BlockPos from = column.above(startY);
            BlockPos to = from.offset((int) Math.round(Math.cos(angle) * reach), 2 + random.nextInt(2),
                    (int) Math.round(Math.sin(angle) * reach));
            tree.line(from, to, Blocks.JUNGLE_LOG);
            ends.add(to);
        }

        // 4. Canopies
        umbrella(tree, top.above(), 4.2);
        for (BlockPos end : ends) {
            umbrella(tree, end.above(), 3.4 + random.nextDouble());
        }
        tree.finish();

        // 5. Hanging things, added after the leaves exist
        for (BlockPos end : ends) {
            for (int i = 0; i < 6; i++) {
                double a = random.nextDouble() * Math.PI * 2;
                double r = 2.5 + random.nextDouble() * 1.5;
                BlockPos rim = end.offset((int) Math.round(Math.cos(a) * r), 0, (int) Math.round(Math.sin(a) * r));
                if (tree.hasLeaf(rim) || level.getBlockState(rim).is(net.minecraft.tags.BlockTags.LEAVES)) {
                    if (random.nextFloat() < 0.6F) {
                        tree.hangGlowVine(rim, 2 + random.nextInt(4));
                    } else {
                        tree.hangVine(rim, Direction.Plane.HORIZONTAL.getRandomDirection(random), 2 + random.nextInt(3));
                    }
                }
            }
            if (random.nextFloat() < 0.7F) {
                tree.aerialRoot(end.below(), 16, true);
            }
        }
        return true;
    }

    /** A wide, flat canopy: thick on top, with a hollow underside whose rim droops. */
    private static void umbrella(net.candyperfumeboy.novamterram.worldgen.biome.features.TreeBuilder tree, BlockPos centre, double radius) {
        tree.disc(centre.above(), radius - 1.2, 0, 0.95F);
        tree.disc(centre, radius, 0, 1.0F);
        tree.disc(centre.below(), radius, radius - 1.6, 0.6F);
        tree.disc(centre.below(2), radius, radius - 0.8, 0.25F);
    }
}
