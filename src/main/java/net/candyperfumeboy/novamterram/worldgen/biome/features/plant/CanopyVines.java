package net.candyperfumeboy.novamterram.worldgen.biome.features.plant;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Vines hanging from the side of the leaves and trunks of whatever trees stand here. Any trees, so the
 * custom trees (which have no vines of their own) get them too. It looks down the column above the
 * ground, finds the canopy and hangs one or two strands off it.
 */
public class CanopyVines extends Feature<NoneFeatureConfiguration> {
    private static final int SCAN_HEIGHT = 32;   // how far above the ground to start looking

    public CanopyVines(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos.MutableBlockPos pos = context.origin().above(SCAN_HEIGHT).mutable();
        int floor = context.origin().getY() - 1;
        int strands = 0;

        while (pos.getY() > floor && strands < 3) {
            pos.move(Direction.DOWN);
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) continue;
            if (!state.is(BlockTags.LEAVES) && !state.is(BlockTags.LOGS)) break;   // the ground, water: done

            if (random.nextInt(3) == 0) {
                Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                BlockPos hang = pos.relative(side);
                if (level.isEmptyBlock(hang) && hang(level, hang, side.getOpposite(), 2 + random.nextInt(7))) {
                    strands++;
                }
            }
        }
        return strands > 0;
    }

    /** One strand: a vine stuck to {@code face} (the side of the leaf or log), reaching down {@code length} blocks. */
    private static boolean hang(WorldGenLevel level, BlockPos start, Direction face, int length) {
        BlockState vine = Blocks.VINE.defaultBlockState().setValue(VineBlock.getPropertyForFace(face), true);
        BlockPos.MutableBlockPos at = start.mutable();
        int placed = 0;
        for (int i = 0; i < length && level.isEmptyBlock(at) && level.ensureCanWrite(at); i++) {
            level.setBlock(at, vine, 2);
            placed++;
            at.move(Direction.DOWN);
        }
        return placed > 0;
    }
}
