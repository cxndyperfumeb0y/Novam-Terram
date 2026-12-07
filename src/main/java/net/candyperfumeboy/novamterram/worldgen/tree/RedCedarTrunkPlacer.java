package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * Red cedar trunk: slim and straight, one block wide. About one tree in three has its leader shifted
 * one block sideways about two thirds of the way up, as cedars often have a slightly crooked top.
 */
public class RedCedarTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<RedCedarTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
            instance -> trunkPlacerParts(instance).apply(instance, RedCedarTrunkPlacer::new));

    public RedCedarTrunkPlacer(int baseHeight, int heightRandA, int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return NTTreePlacers.RED_CEDAR_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter,
                                                            RandomSource random, int freeTreeHeight, BlockPos pos, TreeConfiguration config) {
        setDirtAt(level, blockSetter, random, pos.below(), config);

        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int leanAt = random.nextInt(3) == 0 ? freeTreeHeight * 2 / 3 : -1;

        BlockPos column = pos;
        for (int i = 0; i < freeTreeHeight; i++) {
            if (i == leanAt) {
                placeLog(level, blockSetter, random, column.above(i), config);   // keeps the two columns joined
                column = column.relative(lean);
            }
            placeLog(level, blockSetter, random, column.above(i), config);
        }
        return List.of(new FoliagePlacer.FoliageAttachment(column.above(freeTreeHeight), 0, false));
    }
}
