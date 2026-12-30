package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTRockSet;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Update 151: two small built-by-code ruins for the Meadow (no template, nothing hand-placed): a tumbled dry-stone sheepfold and a
 * herdsman's cairn. Both are built from fieldstone (cobblestone, mossy cobblestone, chalk and limestone), reach under 9 blocks from where they
 * start, and give way to anything already standing there.
 */
public final class MeadowBuilds {
    private MeadowBuilds() {}

    /** Fieldstone: weighted pick. */
    private static BlockState fieldstone(RandomSource random) {
        int roll = random.nextInt(10);
        Block block = roll < 3 ? Blocks.COBBLESTONE : roll < 6 ? Blocks.MOSSY_COBBLESTONE : roll < 8 ? NTBlocks.CHALK.cobble.get() : NTBlocks.LIMESTONE.cobble.get();
        return block.defaultBlockState();
    }

    /** Sets a block on open or replaceable space, inside the chunks that may be written. */
    private static boolean put(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (!level.ensureCanWrite(pos)) return false;
        BlockState here = level.getBlockState(pos);
        if (!(here.isAir() || here.canBeReplaced())) return false;
        if (!level.getFluidState(pos).isEmpty()) return false;
        level.setBlock(pos, state, 2);
        return true;
    }

    /** The first open block above the ground in this column. */
    private static BlockPos top(WorldGenLevel level, int x, int z) {
        return new BlockPos(x, level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z), z);
    }

    private static boolean dryGround(WorldGenLevel level, BlockPos open) {
        BlockState below = level.getBlockState(open.below());
        return level.getFluidState(open).isEmpty() && (below.is(BlockTags.DIRT) || below.is(BlockTags.BASE_STONE_OVERWORLD) || below.is(Blocks.GRAVEL)
                || below.is(BlockTags.SAND));
    }

    /**
     * A ruined round sheepfold: a ring of dry-stone wall 5 to 7 blocks across, one to two blocks high, ragged and fallen in places,
     * with a wide gap for a gate, a few rubble stones inside and a hay bale or two where the shepherd left them.
     */
    public static class Sheepfold extends Feature<NoneFeatureConfiguration> {
        public Sheepfold(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();
            int radius = 5 + random.nextInt(3);
            double gate = random.nextDouble() * Math.PI * 2.0;
            int placed = 0;
            for (int dx = -radius - 1; dx <= radius + 1; dx++) {
                for (int dz = -radius - 1; dz <= radius + 1; dz++) {
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    if (Math.abs(dist - radius) > 0.65D) continue;
                    double angle = Math.atan2(dz, dx);
                    double apart = Math.abs(Math.atan2(Math.sin(angle - gate), Math.cos(angle - gate)));
                    if (apart < 0.42D) continue;                              // the gateway
                    int height = random.nextInt(5) == 0 ? 0 : random.nextInt(3) == 0 ? 2 : 1;   // fallen in places
                    BlockPos base = top(level, origin.getX() + dx, origin.getZ() + dz);
                    if (!dryGround(level, base)) continue;
                    for (int h = 0; h < height; h++) {
                        if (put(level, base.above(h), fieldstone(random))) placed++;
                    }
                }
            }
            if (placed < 8) return false;
            // rubble and hay inside
            for (int i = 0; i < 3; i++) {
                BlockPos spot = top(level, origin.getX() + random.nextInt(5) - 2, origin.getZ() + random.nextInt(5) - 2);
                if (dryGround(level, spot)) put(level, spot, i == 0 ? Blocks.HAY_BLOCK.defaultBlockState() : fieldstone(random));
            }
            return true;
        }
    }

    /** A cairn: a tapering heap of fieldstone, three to five blocks high, on a plus-shaped base, capped with a slab. */
    public static class Cairn extends Feature<NoneFeatureConfiguration> {
        public Cairn(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos base = top(level, context.origin().getX(), context.origin().getZ());
            if (!dryGround(level, base)) return false;
            int height = 3 + random.nextInt(3);
            for (int h = 0; h < height; h++) {
                put(level, base.above(h), fieldstone(random));
                if (h < 2) {
                    for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                        if (h == 0 || random.nextBoolean()) {
                            BlockPos side = top(level, base.getX() + d.getStepX(), base.getZ() + d.getStepZ());
                            if (Math.abs(side.getY() - base.getY()) <= 1 && dryGround(level, side)) put(level, side.above(h == 0 ? 0 : 1), fieldstone(random));
                        }
                    }
                }
            }
            put(level, base.above(height), NTBlocks.CHALK.cobbleSlab.get().defaultBlockState());
            return true;
        }
    }
}
