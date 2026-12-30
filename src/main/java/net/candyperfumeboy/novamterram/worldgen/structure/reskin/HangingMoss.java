package net.candyperfumeboy.novamterram.worldgen.structure.reskin;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.block.custom.SpanishMossBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** The "hanging_moss" decoration: Spanish moss strands from the outer edge of a roof of one of our woods. */
final class HangingMoss {
    private HangingMoss() {}

    static void hang(WorldGenLevel level, RandomSource random, NTWoodSet set, BoundingBox clip, BoundingBox piece) {
        BlockState moss = NTBlocks.SPANISH_MOSS.get().defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minX = Math.max(clip.minX(), piece.minX()), maxX = Math.min(clip.maxX(), piece.maxX());
        int minZ = Math.max(clip.minZ(), piece.minZ()), maxZ = Math.min(clip.maxZ(), piece.maxZ());
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                boolean rim = x == piece.minX() || x == piece.maxX() || z == piece.minZ() || z == piece.maxZ();
                if (!rim) {
                    continue;
                }
                for (int y = piece.minY() + 3; y <= piece.maxY(); y++) {
                    cursor.set(x, y, z);
                    BlockState state = level.getBlockState(cursor);
                    boolean roof = state.is(set.stairs.get()) || state.is(set.slab.get()) || state.is(set.planks.get());
                    if (roof && level.isEmptyBlock(cursor.below()) && random.nextInt(3) == 0) {
                        int length = 1 + random.nextInt(3);
                        int open = 0;
                        while (open < length && level.isEmptyBlock(cursor.below(open + 1))) {
                            open++;
                        }
                        for (int i = 0; i < open; i++) {
                            level.setBlock(cursor.below(i + 1), moss.setValue(SpanishMossBlock.TIP, i == open - 1), 2);
                        }
                    }
                }
            }
        }
    }
}
