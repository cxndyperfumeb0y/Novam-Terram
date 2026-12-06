package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

/**
 * Aspen crown: a slim, airy oval that starts high on the trunk. It comes to a single-leaf tip,
 * is about five blocks wide through the middle and narrows again at the bottom, with rounded corners
 * and a few gaps on the outer ring so light shows through. Shoots get a small plus-shaped tuft instead.
 */
public class AspenFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<AspenFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
            instance -> foliagePlacerParts(instance)
                    .and(IntProvider.codec(4, 14).fieldOf("crown_height").forGetter(fp -> fp.crownHeight))
                    .apply(instance, AspenFoliagePlacer::new));

    private final IntProvider crownHeight;

    public AspenFoliagePlacer(IntProvider radius, IntProvider offset, IntProvider crownHeight) {
        super(radius, offset);
        this.crownHeight = crownHeight;
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return NTTreePlacers.ASPEN_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter blockSetter, RandomSource random, TreeConfiguration config,
                                 int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        BlockPos top = attachment.pos();

        // Shoot tuft: a small plus shape three layers deep
        if (attachment.radiusOffset() < 0) {
            this.placeLeavesRow(level, blockSetter, random, config, top.above(), 0, 0, attachment.doubleTrunk());
            this.placeLeavesRow(level, blockSetter, random, config, top, 1, 0, attachment.doubleTrunk());
            this.placeLeavesRow(level, blockSetter, random, config, top.below(), 1, 0, attachment.doubleTrunk());
            return;
        }

        int rows = foliageHeight;
        double center = (rows - 1) * 0.42;      // the widest part sits a little above the middle
        double half = rows / 2.0 + 0.9;
        for (int t = 0; t < rows; t++) {
            double d = (t - center) / half;
            int radius = (int) Math.floor(foliageRadius * Math.sqrt(Math.max(0.0, 1.0 - d * d)) + 0.45);
            if (t == 0) radius = 0;                              // single-leaf tip
            else if (t == 1) radius = Math.min(radius, 1);
            if (rows >= 9 && t >= rows - 2) radius = Math.min(radius, 1);
            else if (t == rows - 1) radius = Math.min(radius, 1);
            this.placeLeavesRow(level, blockSetter, random, config, top.above(offset + 1 - t), radius, 0, attachment.doubleTrunk());
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        // always leave a few blocks of bare trunk under the crown
        return Math.max(4, Math.min(this.crownHeight.sample(random), height - 3));
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean doubleTrunk) {
        if (range == 0) return false;
        if (localX == range && localZ == range) return true;                  // rounded corners
        return range >= 2 && (localX == range || localZ == range) && random.nextInt(8) == 0;   // a few gaps on the outer ring
    }
}
