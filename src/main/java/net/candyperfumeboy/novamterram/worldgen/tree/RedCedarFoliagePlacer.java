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
 * Red cedar crown: a dense, narrow cone that starts at a single leaf on top and widens steadily
 * to the full radius, with a ragged outer edge. Different from a spruce: it is solid and column-like,
 * with no gaps between the layers.
 */
public class RedCedarFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<RedCedarFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
            instance -> foliagePlacerParts(instance)
                    .and(IntProvider.codec(2, 16).fieldOf("foliage_height").forGetter(fp -> fp.foliageHeight))
                    .apply(instance, RedCedarFoliagePlacer::new));

    protected final IntProvider foliageHeight;

    public RedCedarFoliagePlacer(IntProvider radius, IntProvider offset, IntProvider foliageHeight) {
        super(radius, offset);
        this.foliageHeight = foliageHeight;
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return NTTreePlacers.RED_CEDAR_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter blockSetter, RandomSource random, TreeConfiguration config,
                                 int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        for (int k = 0; k <= foliageHeight; k++) {
            int radius = k == 0 ? 0 : Math.min(foliageRadius, (k + 1) / 2);
            if (k == foliageHeight) radius = Math.max(1, radius - 1);          // tidy skirt at the bottom
            this.placeLeavesRow(level, blockSetter, random, config, attachment.pos(), radius, offset - k, attachment.doubleTrunk());
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return this.foliageHeight.sample(random);
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean doubleTrunk) {
        if (range == 0) return false;
        if (localX == range && localZ == range) return true;
        return range >= 2 && (localX == range || localZ == range) && random.nextFloat() < 0.12F;
    }
}
