package net.candyperfumeboy.novamterram.worldgen.biome.surface;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

/**
 * Lets a feature through only below, or only at and above, a height. Put it after the heightmap rule so it
 * looks at the ground height. Used for tree lines: no trees above the line, the heath-bald plants only above it.
 */
public class HeightFilter extends PlacementFilter {
    public static final MapCodec<HeightFilter> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("y").forGetter(f -> f.y),
            Codec.BOOL.fieldOf("at_or_above").forGetter(f -> f.atOrAbove)
    ).apply(instance, HeightFilter::new));

    private final int y;
    private final boolean atOrAbove;

    private HeightFilter(int y, boolean atOrAbove) {
        this.y = y;
        this.atOrAbove = atOrAbove;
    }

    /** Only where the ground is below y. */
    public static HeightFilter below(int y) { return new HeightFilter(y, false); }

    /** Only where the ground is at y or higher. */
    public static HeightFilter atOrAbove(int y) { return new HeightFilter(y, true); }

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        return this.atOrAbove ? pos.getY() >= this.y : pos.getY() < this.y;
    }

    @Override
    public PlacementModifierType<?> type() {
        return NTFeatures.HEIGHT_FILTER.get();
    }
}
