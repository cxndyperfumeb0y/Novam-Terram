package net.candyperfumeboy.novamterram.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

/** Small block checks shared by the animal behaviours and world generation. */
public final class Ground {
    private Ground() {}

    /**
     * True when the block at the position has collision, so an animal can stand on it or a burrow wall can hold
     * (what the deprecated BlockState.isSolid / blocksMotion used to answer).
     */
    public static boolean solid(BlockGetter level, BlockPos pos) {
        return !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }
}
