package net.candyperfumeboy.novamterram.worldgen.tree;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * A maple: a fairly short single trunk that forks near the top into three or four limbs that climb outwards.
 * Each limb ends in a round leaf clump and one more clump sits on top, so the tree reads as a wide, rounded dome.
 * The clumps are placed by {@link AutumnMegaFoliagePlacer} (radius 3).
 */
public class MapleTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<MapleTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
            instance -> trunkPlacerParts(instance).apply(instance, MapleTrunkPlacer::new));

    private static final int[][] DIRS = {{0, -1}, {1, -1}, {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}};

    public MapleTrunkPlacer(int baseHeight, int heightRandA, int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return NTTreePlacers.MAPLE_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter,
                                                            RandomSource random, int height, BlockPos origin, TreeConfiguration config) {
        setDirtAt(level, setter, random, origin.below(), config);
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();

        for (int y = 0; y < height; y++) {
            m.setWithOffset(origin, 0, y, 0);
            this.placeLogIfFree(level, setter, random, m, config);
        }

        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        int forkY = Math.max(2, height - 3);
        int limbs = 3 + random.nextInt(2);
        int dir = random.nextInt(8);
        int step = 8 / limbs;
        for (int i = 0; i < limbs; i++) {
            int[] d = DIRS[(dir + i * step) & 7];
            int length = 3 + random.nextInt(2);
            BlockPos end = origin.above(forkY);
            for (int k = 1; k <= length; k++) {
                int yy = forkY + (k + 1) / 2;
                int x = d[0] * k;
                int z = d[1] * k;
                Direction.Axis axis = d[0] != 0 && (d[1] == 0 || (k & 1) == 0) ? Direction.Axis.X : Direction.Axis.Z;
                if (d[0] != 0 && d[1] != 0) {          // a diagonal step: add the block beside it so the limb stays joined
                    m.setWithOffset(origin, x, yy, z - d[1]);
                    this.placeLog(level, setter, random, m, config, s -> s.trySetValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
                }
                m.setWithOffset(origin, x, yy, z);
                this.placeLog(level, setter, random, m, config, s -> s.trySetValue(RotatedPillarBlock.AXIS, axis));
                end = origin.offset(x, yy, z);
            }
            attachments.add(new FoliagePlacer.FoliageAttachment(end.above(), 3, false));
        }
        attachments.add(new FoliagePlacer.FoliageAttachment(origin.above(height), 3, false));
        return ImmutableList.copyOf(attachments);
    }
}
