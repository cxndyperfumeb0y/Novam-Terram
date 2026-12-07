package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

/**
 * Hickory crown: a tall oval, widest in the middle and rounded off top and bottom,
 * with a few leaves missing around the edge so the outline is ragged rather than smooth.
 */
public class HickoryFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<HickoryFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
            instance -> foliagePlacerParts(instance)
                    .and(IntProvider.codec(1, 16).fieldOf("foliage_height").forGetter(fp -> fp.foliageHeight))
                    .apply(instance, HickoryFoliagePlacer::new));

    protected final IntProvider foliageHeight;

    public HickoryFoliagePlacer(IntProvider radius, IntProvider offset, IntProvider foliageHeight) {
        super(radius, offset);
        this.foliageHeight = foliageHeight;
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return NTTreePlacers.HICKORY_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter blockSetter, RandomSource random, TreeConfiguration config,
                                 int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        double half = foliageHeight / 2.0;
        for (int k = 0; k <= foliageHeight; k++) {
            double d = (k - half) / half;                       // -1 at the top, 0 in the middle, +1 at the bottom
            int radius = (int) Math.round(foliageRadius - d * d * foliageRadius * 0.9);
            this.placeLeavesRow(level, blockSetter, random, config, attachment.pos(), Math.max(0, radius), offset - k, attachment.doubleTrunk());
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return this.foliageHeight.sample(random);
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean doubleTrunk) {
        if (range == 0) return false;
        if (localX == range && localZ == range) return true;                       // no square corners
        return range >= 2 && (localX == range || localZ == range) && random.nextFloat() < 0.15F;
    }
}
