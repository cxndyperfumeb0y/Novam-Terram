package net.candyperfumeboy.novamterram.worldgen.tree;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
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
 * The mega autumn tree: a very tall 2x2 trunk with stepped, spreading root buttresses, a thin tapering top, and
 * big limbs that spiral up the upper trunk. Each limb reaches out and rises a little, with a leaf cluster on its end
 * (and a smaller one halfway along). The limbs are longest low down and shorter towards the top, so the whole tree
 * has a broad, tiered, conical crown. The leaf clusters are placed by {@link AutumnMegaFoliagePlacer}.
 */
public class AutumnMegaTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<AutumnMegaTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
            instance -> trunkPlacerParts(instance).apply(instance, AutumnMegaTrunkPlacer::new));

    /** The eight directions a limb can leave in: N, NE, E, SE, S, SW, W, NW (as x, z steps). */
    private static final int[][] DIRS = {{0, -1}, {1, -1}, {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}};

    public AutumnMegaTrunkPlacer(int baseHeight, int heightRandA, int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return NTTreePlacers.AUTUMN_MEGA_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter,
                                                            RandomSource random, int height, BlockPos origin, TreeConfiguration config) {
        // dirt under the whole footprint, so the roots never hang in the air
        for (int x = -1; x <= 2; x++) {
            for (int z = -1; z <= 2; z++) {
                setDirtAt(level, setter, random, origin.offset(x, -1, z), config);
            }
        }

        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();

        // ---- the trunk: 2x2, thinning to a single column for the last four blocks ----
        for (int y = 0; y < height; y++) {
            this.log(level, setter, random, m, config, origin, 0, y, 0);
            if (y < height - 4) {
                this.log(level, setter, random, m, config, origin, 1, y, 0);
                this.log(level, setter, random, m, config, origin, 0, y, 1);
                this.log(level, setter, random, m, config, origin, 1, y, 1);
            }
        }

        // ---- root buttresses: stepped ridges running out from each face of the trunk ----
        for (int side = 0; side < 4; side++) {
            for (int col = 0; col < 2; col++) {
                int rootLen = random.nextInt(4);            // 0 to 3 blocks out
                for (int k = 1; k <= rootLen; k++) {
                    for (int y = -1; y < rootLen - k + 1; y++) {
                        int x, z;
                        switch (side) {
                            case 0 -> { x = 1 + k; z = col; }
                            case 1 -> { x = -k;    z = col; }
                            case 2 -> { x = col;   z = 1 + k; }
                            default -> { x = col;  z = -k; }
                        }
                        this.log(level, setter, random, m, config, origin, x, y, z);
                    }
                }
            }
        }

        // ---- limbs, spiralling up the upper trunk; two opposite limbs per level ----
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        int dirIndex = random.nextInt(8);
        int y = Math.max(7, (int) (height * 0.30F));
        while (y < height - 3) {
            int length = Mth.clamp(2 + (height - y) / 3, 3, 9);
            // a leaf cluster hugging the trunk at every level, so the crown is full right in to the middle
            attachments.add(new FoliagePlacer.FoliageAttachment(origin.above(y + 1), 3, false));
            for (int pair = 0; pair < 2; pair++) {
                int[] d = DIRS[(dirIndex + pair * 4) & 7];
                this.limb(level, setter, random, m, config, origin, y, d[0], d[1], length + random.nextInt(2) - pair, attachments);
            }
            dirIndex = (dirIndex + 3) & 7;                  // turn about 135 degrees for the next level
            y += 2 + random.nextInt(2);
        }

        // ---- the crown on top ----
        attachments.add(new FoliagePlacer.FoliageAttachment(origin.above(height), 4, false));
        return ImmutableList.copyOf(attachments);
    }

    /** One limb: out from the trunk edge along (sx, sz), rising a block every second step, with leaf clusters. */
    private void limb(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, RandomSource random,
                      BlockPos.MutableBlockPos m, TreeConfiguration config, BlockPos origin, int y, int sx, int sz, int length,
                      List<FoliagePlacer.FoliageAttachment> attachments) {
        int baseX = sx > 0 ? 1 : 0;
        int baseZ = sz > 0 ? 1 : 0;
        Direction.Axis axis = (sx != 0 && (sz == 0 || random.nextBoolean())) ? Direction.Axis.X : Direction.Axis.Z;
        BlockPos end = origin;
        for (int k = 1; k <= length; k++) {
            int x = baseX + sx * k;
            int z = baseZ + sz * k;
            int yy = y + k / 2;
            m.setWithOffset(origin, x, yy, z);
            this.placeLog(level, setter, random, m, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, axis));
            end = origin.offset(x, yy, z);
            if (k == length / 2 && length >= 4) {
                attachments.add(new FoliagePlacer.FoliageAttachment(end, Math.min(3, 1 + length / 3), false));
            }
        }
        attachments.add(new FoliagePlacer.FoliageAttachment(end, Math.min(4, 1 + length / 2), false));
    }

    private void log(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, RandomSource random,
                     BlockPos.MutableBlockPos m, TreeConfiguration config, BlockPos origin, int x, int y, int z) {
        m.setWithOffset(origin, x, y, z);
        this.placeLogIfFree(level, setter, random, m, config);
    }
}
