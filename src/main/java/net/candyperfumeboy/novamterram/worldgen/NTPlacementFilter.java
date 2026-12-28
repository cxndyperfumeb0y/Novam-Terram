package net.candyperfumeboy.novamterram.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.candyperfumeboy.novamterram.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

/**
 * Our one placement filter. It has three modes, made with the factories below:
 * <ul>
 *   <li>{@link #config(String)}: lets a feature through only while its group is switched on in the config
 *       ("trees", "plants", "landforms" or "water"). It is put at the front of every placed feature
 *       automatically (see NTPlacedFeatures.register), so the config toggles work without touching each one.</li>
 *   <li>{@link #below(int)}: only where the ground is below a height.</li>
 *   <li>{@link #atOrAbove(int)}: only where the ground is at that height or higher. Put the two height modes
 *       after the heightmap rule so they look at the ground height. Used for tree lines: no trees above the line,
 *       the heath-bald plants only above it.</li>
 * </ul>
 */
public class NTPlacementFilter extends PlacementFilter {
    private static final String CONFIG = "config";
    private static final String BELOW = "below";
    private static final String AT_OR_ABOVE = "at_or_above";
    private static final String VANILLA = "vanilla";
    private static final String THAW_FROZEN = "thaw_frozen";
    private static final String THAW_OPEN = "thaw_open";

    public static final MapCodec<NTPlacementFilter> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.optionalFieldOf("mode", CONFIG).forGetter(f -> f.mode),
            Codec.STRING.optionalFieldOf("group", "").forGetter(f -> f.group),
            Codec.INT.optionalFieldOf("y", 0).forGetter(f -> f.y)
    ).apply(instance, NTPlacementFilter::new));

    private final String mode;
    private final String group;
    private final int y;

    private NTPlacementFilter(String mode, String group, int y) {
        this.mode = mode;
        this.group = group;
        this.y = y;
    }

    /** Only while this group of features is switched on in the config. */
    public static NTPlacementFilter config(String group) { return new NTPlacementFilter(CONFIG, group, 0); }

    /** Only where this biome's family of additions is switched on (our own biomes always pass). */
    public static NTPlacementFilter vanilla() { return new NTPlacementFilter(VANILLA, "", 0); }

    /** Only in the Thaw Meadows\' still-frozen drifts (the same map the old snow uses). */
    public static NTPlacementFilter thawFrozen() { return new NTPlacementFilter(THAW_FROZEN, "", 0); }

    /** Only in the Thaw Meadows\' thawed, open stretches. */
    public static NTPlacementFilter thawOpen() { return new NTPlacementFilter(THAW_OPEN, "", 0); }

    /** Only where the ground is below y. */
    public static NTPlacementFilter below(int y) { return new NTPlacementFilter(BELOW, "", y); }

    /** Only where the ground is at y or higher. */
    public static NTPlacementFilter atOrAbove(int y) { return new NTPlacementFilter(AT_OR_ABOVE, "", y); }

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        return switch (this.mode) {
            case THAW_FROZEN -> net.candyperfumeboy.novamterram.worldgen.biome.features.ThawMeadows.wave(pos.getX(), pos.getZ()) <= net.candyperfumeboy.novamterram.worldgen.biome.features.ThawMeadows.FROZEN_BELOW;
            case THAW_OPEN -> net.candyperfumeboy.novamterram.worldgen.biome.features.ThawMeadows.wave(pos.getX(), pos.getZ()) > net.candyperfumeboy.novamterram.worldgen.biome.features.ThawMeadows.OPEN_ABOVE;
            case BELOW -> pos.getY() < this.y;
            case AT_OR_ABOVE -> pos.getY() >= this.y;
            case VANILLA -> context.getLevel().getBiome(pos).unwrapKey().map(Config::additionsEnabledIn).orElse(true);
            default -> Config.featureEnabled(this.group);
        };
    }

    @Override
    public PlacementModifierType<?> type() {
        return NTFeatures.PLACEMENT_FILTER.get();
    }
}
