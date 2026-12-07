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
 * Hickory trunk: a tall, straight, bare trunk with two to four upswept limbs in its upper half.
 * Each limb leaves the trunk sideways (a horizontal log), steps out once more, then climbs one or two blocks
 * and carries its own small leaf crown, so the whole tree reads as a tall oval with a lumpy outline.
 */
public class HickoryTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<HickoryTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
            instance -> trunkPlacerParts(instance).apply(instance, HickoryTrunkPlacer::new));

    public HickoryTrunkPlacer(int baseHeight, int heightRandA, int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return NTTreePlacers.HICKORY_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter,
                                                            RandomSource random, int freeTreeHeight, BlockPos pos, TreeConfiguration config) {
        setDirtAt(level, blockSetter, random, pos.below(), config);
        for (int i = 0; i < freeTreeHeight; i++) {
            placeLog(level, blockSetter, random, pos.above(i), config);
        }

        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        attachments.add(new FoliagePlacer.FoliageAttachment(pos.above(freeTreeHeight), 0, false));

        int limbs = 2 + random.nextInt(3);
        int firstSide = random.nextInt(4);
        int lowest = freeTreeHeight / 2 + 1;
        int span = Math.max(1, freeTreeHeight - 3 - lowest);
        for (int l = 0; l < limbs; l++) {
            Direction dir = Direction.from2DDataValue((firstSide + l) % 4);
            Direction.Axis axis = dir.getAxis();
            int y = lowest + random.nextInt(span);
            BlockPos p = pos.above(y).relative(dir);
            placeLog(level, blockSetter, random, p, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, axis));
            p = p.relative(dir);
            placeLog(level, blockSetter, random, p, config);
            int rise = 1 + random.nextInt(2);
            for (int r = 0; r < rise; r++) {
                p = p.above();
                placeLog(level, blockSetter, random, p, config);
            }
            attachments.add(new FoliagePlacer.FoliageAttachment(p.above(), -1, false));
        }
        return attachments;
    }
}
