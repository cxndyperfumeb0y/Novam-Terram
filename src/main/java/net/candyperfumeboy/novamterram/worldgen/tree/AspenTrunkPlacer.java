package net.candyperfumeboy.novamterram.worldgen.tree;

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
 * Aspen trunk: tall, slim, one block wide. About one tree in three has a single gentle
 * one-block lean partway up, and trees taller than ten blocks sprout up to two short shoots near the top
 * (a sideways log, then an upright one) that each carry a small leaf tuft and break up the crown outline.
 */
public class AspenTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<AspenTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
            instance -> trunkPlacerParts(instance).apply(instance, AspenTrunkPlacer::new));

    public AspenTrunkPlacer(int baseHeight, int heightRandA, int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return NTTreePlacers.ASPEN_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter,
                                                            RandomSource random, int freeTreeHeight, BlockPos pos, TreeConfiguration config) {
        setDirtAt(level, blockSetter, random, pos.below(), config);

        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int leanAt = (freeTreeHeight >= 10 && random.nextInt(3) == 0) ? freeTreeHeight * 45 / 100 : -1;

        BlockPos column = pos;
        for (int i = 0; i < freeTreeHeight; i++) {
            if (i == leanAt) {
                // the old column gets a log at this height too, so the two columns stay joined
                placeLog(level, blockSetter, random, column.above(i), config);
                column = column.relative(lean);
            }
            placeLog(level, blockSetter, random, column.above(i), config);
        }

        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        attachments.add(new FoliagePlacer.FoliageAttachment(column.above(freeTreeHeight), 0, false));

        if (freeTreeHeight > 10) {
            int shoots = random.nextInt(3);
            for (int s = 0; s < shoots; s++) {
                int y = freeTreeHeight - 3 - random.nextInt(4);
                Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                Direction.Axis axis = dir.getAxis();
                BlockPos stem = column.above(y);
                placeLog(level, blockSetter, random, stem.relative(dir), config,
                        state -> state.trySetValue(RotatedPillarBlock.AXIS, axis));
                BlockPos tip = stem.relative(dir, 2);
                placeLog(level, blockSetter, random, tip, config);
                attachments.add(new FoliagePlacer.FoliageAttachment(tip.above(), -1, false));
            }
        }
        return attachments;
    }
}
