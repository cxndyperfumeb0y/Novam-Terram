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
 * Larch trees of the Muskeg.
 * <ul>
 *   <li>LARCH: a slim, open cone. Short whorls of branches sag a little and end in tufts of needles, so the crown
 *       is lacy with gaps in it, not a solid pyramid.</li>
 *   <li>SNAG: a stunted, drowned tree: a short grey trunk with a few bare, crooked limbs and, sometimes, a last tuft at the top.</li>
 * </ul>
 */
public class LarchTree extends Feature<HandTreeConfiguration> {
    public enum Kind { LARCH, SNAG }

    private final Kind kind;

    public LarchTree(Codec<HandTreeConfiguration> codec, Kind kind) {
        super(codec);
        this.kind = kind;
    }

    @Override
    public boolean place(FeaturePlaceContext<HandTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        HandTreeConfiguration config = context.config();
        BlockPos origin = context.origin();

        BlockPos under = origin.below();
        if (!level.getBlockState(under).is(BlockTags.DIRT) && !level.getBlockState(under).is(net.minecraft.world.level.block.Blocks.MOSS_BLOCK)
                && !level.getBlockState(under).is(net.candyperfumeboy.novamterram.block.NTBlocks.PEAT.get())) {
            return false;
        }
        TreeBuilder tree = new TreeBuilder(level, random, config.leavesBlock(), config.leavesBlock(), 0F);
        int height = config.baseHeight() + random.nextInt(kind == Kind.SNAG ? 4 : 7);
        for (int y = 0; y <= height + 1; y++) {
            if (!tree.canHold(origin.above(y))) {
                return false;
            }
        }
        for (int y = 0; y < height; y++) {
            tree.log(origin.above(y), config.logBlock(), Direction.Axis.Y);
        }

        if (kind == Kind.SNAG) {
            // A few bare limbs, each a short crooked line
            int limbs = 2 + random.nextInt(3);
            for (int i = 0; i < limbs; i++) {
                Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                BlockPos from = origin.above(2 + random.nextInt(Math.max(1, height - 3)));
                BlockPos mid = from.relative(side);
                tree.log(mid, config.logBlock(), side.getAxis());
                if (random.nextBoolean()) {
                    tree.log(mid.relative(side).above(), config.logBlock(), Direction.Axis.Y);
                }
            }
            if (random.nextFloat() < 0.4F) {
                tree.blob(origin.above(height), 1.2, 1.0, 1.2, 0.8F);
            }
            tree.finish();
            return true;
        }

        // Stacked discs of needles over a bare lower trunk, in tiers that widen towards the base (like a Minecraft spruce)
        int widest = Math.max(2, Math.round(config.radius()));
        int r = 1;
        int tierMax = 2;
        for (int y = height - 1; y >= 3; y--) {
            tree.disc(origin.above(y), r + 0.3, 0.0, 0.93F);
            if (++r > tierMax) {
                r = 1;
                tierMax = Math.min(widest, tierMax + 1);
            }
        }
        tree.leaf(origin.above(height));
        tree.disc(origin.above(height), 1.0, 0.0, 0.9F);
        tree.leaf(origin.above(height + 1));
        tree.finish();
        return true;
    }
}
