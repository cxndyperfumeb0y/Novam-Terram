package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.MapCodec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

import java.util.List;

/**
 * Scatters glowing mushrooms (glowcaps) on the ground around the foot of a giant tree, so the dark ground
 * under its canopy is lit and mobs do not spawn there. Used only on the Blue Grove's mega trees.
 */
public class GlowGardenDecorator extends TreeDecorator {
    public static final MapCodec<GlowGardenDecorator> CODEC = MapCodec.unit(GlowGardenDecorator::new);

    /** How many spots are tried, and how far from the trunk they reach. Only the rare elder mega tree carries this, so glowcaps stay a rare find. */
    private static final int TRIES = 5;
    private static final int REACH = 6;

    @Override
    protected TreeDecoratorType<?> type() {
        return NTTreePlacers.GLOW_GARDEN.get();
    }

    @Override
    public void place(Context context) {
        List<BlockPos> logs = context.logs();
        if (logs.isEmpty() || !(context.level() instanceof LevelReader reader)) return;
        RandomSource random = context.random();
        BlockPos base = logs.get(0);   // the logs are sorted from the lowest up
        BlockState glowcap = NTBlocks.GLOWCAP.get().defaultBlockState();

        for (int i = 0; i < TRIES; i++) {
            int x = base.getX() + random.nextInt(REACH * 2 + 1) - REACH;
            int z = base.getZ() + random.nextInt(REACH * 2 + 1) - REACH;
            // stay off the trunk itself
            if (Math.abs(x - base.getX()) < 2 && Math.abs(z - base.getZ()) < 2) continue;
            for (int y = base.getY() + 3; y >= base.getY() - 3; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                BlockPos below = pos.below();
                if (context.isAir(pos) && reader.getBlockState(below).is(NTBlocks.BLUE_PODZOL.get())   // glowcaps grow only on blue podzol
                        && reader.getBlockState(below).isFaceSturdy(reader, below, Direction.UP)) {
                    context.setBlock(pos, glowcap);
                    break;
                }
            }
        }
    }
}
