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
    private static final String LANDMARK = "landmark";
    private static final String SITE = "site";
    private static final String ENTRANCE = "entrance";
    /** A landmark cell is this many chunks wide (update 155: 16, so landmarks are very far apart); each cell holds at most one landmark, in one of its inner chunks. */
    private static final int CELL = 16;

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

    /**
     * Spaces landmarks out: the world is cut into cells of {@link #CELL} chunks, each cell picks (by a hash of the seed and its
     * position) one chunk away from its edges and one landmark kind out of {@code count}; only that kind, in that chunk, may place.
     * So no two landmarks of any kind land in the same cell, and never closer than two chunks.
     */
    public static NTPlacementFilter landmark(int index, int count) { return new NTPlacementFilter(LANDMARK, Integer.toString(count), index); }

    /** Like {@link #landmark}, but on its own, wider grid (8-chunk cells, a different hash) so cave mouths never share a cell with a landmark. */
    public static NTPlacementFilter entrance() { return new NTPlacementFilter(ENTRANCE, "1", 0); }

    /** True for the site filter and the landmark grid filter (used to tell finished landmark placements from old ones). */
    public boolean isSiteOrGrid() { return SITE.equals(this.mode) || LANDMARK.equals(this.mode); }

    /** Only on dry, fairly level ground, with the same biome all around (not by the sea, a river or another biome's edge). Put it after the heightmap. */
    public static NTPlacementFilter site() { return new NTPlacementFilter(SITE, "", 0); }

    /** Only where the ground is below y. */
    public static NTPlacementFilter below(int y) { return new NTPlacementFilter(BELOW, "", y); }

    /** Only where the ground is at y or higher. */
    public static NTPlacementFilter atOrAbove(int y) { return new NTPlacementFilter(AT_OR_ABOVE, "", y); }

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        return switch (this.mode) {
            case THAW_FROZEN -> net.candyperfumeboy.novamterram.worldgen.biome.features.thawmeadows.ThawMeadowsFeatures.wave(pos.getX(), pos.getZ()) <= net.candyperfumeboy.novamterram.worldgen.biome.features.thawmeadows.ThawMeadowsFeatures.FROZEN_BELOW;
            case THAW_OPEN -> net.candyperfumeboy.novamterram.worldgen.biome.features.thawmeadows.ThawMeadowsFeatures.wave(pos.getX(), pos.getZ()) > net.candyperfumeboy.novamterram.worldgen.biome.features.thawmeadows.ThawMeadowsFeatures.OPEN_ABOVE;
            case LANDMARK -> landmarkChunk(context, pos, CELL, 0L);
            case ENTRANCE -> landmarkChunk(context, pos, 8, 0x5DEECE66DL);
            case SITE -> goodSite(context, pos);
            case BELOW -> pos.getY() < this.y;
            case AT_OR_ABOVE -> pos.getY() >= this.y;
            case VANILLA -> context.getLevel().getBiome(pos).unwrapKey().map(Config::additionsEnabledIn).orElse(true);
            default -> Config.featureEnabled(this.group);
        };
    }

    private boolean landmarkChunk(PlacementContext context, BlockPos pos, int cell, long salt) {
        int cx = pos.getX() >> 4;
        int cz = pos.getZ() >> 4;
        int cellX = Math.floorDiv(cx, cell);
        int cellZ = Math.floorDiv(cz, cell);
        long h = context.getLevel().getSeed() ^ salt ^ (cellX * 341873128712L) ^ (cellZ * 132897987541L);
        h ^= h >>> 33;
        h *= 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        h *= 0xc4ceb9fe1a85ec53L;
        h ^= h >>> 33;
        int inner = cell - 2;   // the chosen chunk is never on the cell's edge, so two landmarks are never closer than two chunks
        if (cx != cellX * cell + 1 + (int) Math.floorMod(h >>> 8, (long) inner) || cz != cellZ * cell + 1 + (int) Math.floorMod(h >>> 16, (long) inner)) return false;
        if (((h >>> 24) & 255) >= (cell == CELL ? 70 : 200)) return false;   // some cells stay empty
        int count = Math.max(1, Integer.parseInt(this.group));
        return Math.floorMod(h >>> 32, (long) count) == this.y;
    }

    private static boolean goodSite(PlacementContext context, BlockPos pos) {
        net.minecraft.world.level.WorldGenLevel level = context.getLevel();
        int sea = context.generator().getSeaLevel();
        if (pos.getY() <= sea + 2) return false;
        net.minecraft.world.level.biome.Biome here = level.getBiome(pos).value();
        if (!dryOpenGround(level, pos.getX(), pos.getZ(), sea)) return false;
        for (int ring = 0; ring < 3; ring++) {
            int r = ring == 0 ? 4 : ring == 1 ? 9 : 14;
            for (int k = 0; k < 8; k++) {
                double angle = k * Math.PI / 4.0 + ring * 0.4;
                int x = pos.getX() + (int) Math.round(Math.cos(angle) * r);
                int z = pos.getZ() + (int) Math.round(Math.sin(angle) * r);
                if (!dryOpenGround(level, x, z, sea)) return false;
                int floor = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR, x, z);
                if (Math.abs(floor - pos.getY()) > 10) return false;
                if (level.getBiome(new BlockPos(x, floor, z)).value() != here) return false;
            }
        }
        return true;
    }

    /** One column: above the sea, no water over it, no leaves over it and no trunk standing on it (so a landmark never grows through a tree or out of the sea). */
    private static boolean dryOpenGround(net.minecraft.world.level.WorldGenLevel level, int x, int z, int sea) {
        int floor = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR, x, z);
        if (floor <= sea + 1) return false;
        if (level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) != floor) return false;   // water
        if (level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z) != floor) return false;              // leaves
        net.minecraft.world.level.block.state.BlockState top = level.getBlockState(new BlockPos(x, floor - 1, z));
        return !top.is(net.minecraft.tags.BlockTags.LOGS) && !top.is(net.minecraft.tags.BlockTags.LEAVES);
    }

    @Override
    public PlacementModifierType<?> type() {
        return NTFeatures.PLACEMENT_FILTER.get();
    }
}
