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
 * Leaf clusters for the mega autumn tree. Every attachment carries its own size (its "radius offset"):
 * a small 1 to 3 block cluster for a limb, a big 4 block dome for the crown. A cluster is a ragged, slightly
 * drooping disc: a thin cap, the widest layers in the middle, then a tucked-in hanging skirt underneath.
 */
public class AutumnMegaFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<AutumnMegaFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
            instance -> foliagePlacerParts(instance)
                    .and(IntProvider.codec(0, 24).fieldOf("crown_height").forGetter(fp -> fp.crownHeight))
                    .apply(instance, AutumnMegaFoliagePlacer::new));

    private final IntProvider crownHeight;

    public AutumnMegaFoliagePlacer(IntProvider radius, IntProvider offset, IntProvider crownHeight) {
        super(radius, offset);
        this.crownHeight = crownHeight;
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return NTTreePlacers.AUTUMN_MEGA_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config,
                                 int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        int size = Math.max(1, attachment.radiusOffset());     // this cluster's own radius
        int top = size >= 3 ? 2 : 1;
        int bottom = size >= 4 ? -3 : size >= 3 ? -2 : -1;
        for (int ly = top; ly >= bottom; ly--) {
            int r;
            if (ly == top) {
                r = size >= 3 ? 1 : Math.max(0, size - 2);          // the cap
            } else if (ly == top - 1 && size >= 3) {
                r = size - 1;                                       // shoulder of the dome
            } else if (ly >= -1) {
                r = size;                                           // the widest layers
            } else {
                r = size - (ly == -2 ? 1 : 2);                      // the drooping skirt
            }
            this.placeLeavesRow(level, setter, random, config, attachment.pos(), Math.max(0, r), ly, false);
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return this.crownHeight.sample(random);
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        int x = Math.abs(localX);
        int z = Math.abs(localZ);
        if (range > 0 && x == range && z == range) return true;                    // round off the square corners
        if (x * x + z * z > range * range + range) return true;                    // a rounded disc
        return range >= 2 && (x == range || z == range) && random.nextFloat() < 0.18F;   // ragged edge
    }
}
