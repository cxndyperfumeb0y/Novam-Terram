package net.candyperfumeboy.novamterram.worldgen.structure.reskin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.worldgen.structure.NTStructureTypes;
import net.candyperfumeboy.novamterram.worldgen.structure.palette.StructurePalette;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A vanilla structure built of a biome's own materials. The vanilla structure decides where and how it is built (rooms,
 * loot, mobs and traps all stay vanilla, and its pieces are the vanilla pieces themselves, so nothing in them can go
 * wrong); once all its pieces have been placed in a chunk ({@link #afterPlace}) this class
 * <ol>
 *   <li>builds a foundation under the lowest floor (vanilla's mansion does the same) in the palette's own stone, so a
 *       building on a slope or a spire stands on something and does not float;</li>
 *   <li>swaps every block the {@link StructurePalette} names for the biome's own, over the whole structure and the
 *       foundation (and below it, where a vanilla piece fills a column down to the ground);</li>
 *   <li>optionally drapes decoration ({@code decor}).</li>
 * </ol>
 * JSON:
 * <pre>{"type": "novamterram:reskin", "base": "woodland_mansion", "palette": {"from": ["dark_oak"], "to": "blue_spruce"}, "max_slope": 12}</pre>
 * {@code max_slope} (optional) is the largest height difference, in blocks, across the structure's footprint that it will
 * accept; on steeper ground it does not generate there, so it cannot be cut into a hillside or hang over a drop.
 * {@code decor} (optional): {@code "hanging_moss"} drapes Spanish moss from the eaves (the bayou witch hut).
 */
public class ReskinStructure extends Structure {
    public static final MapCodec<ReskinStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            ReskinBase.CODEC.fieldOf("base").forGetter(s -> s.base),
            StructurePalette.CODEC.codec().fieldOf("palette").forGetter(s -> s.palette),
            Codec.STRING.optionalFieldOf("decor", "none").forGetter(s -> s.decor),
            Codec.INT.optionalFieldOf("max_slope", -1).forGetter(s -> s.maxSlope)
    ).apply(instance, ReskinStructure::new));

    /** How far down a foundation column is built at most. */
    private static final int FOUNDATION_DEPTH = 32;

    private final StructureSettings ownSettings;
    private final ReskinBase base;
    private final StructurePalette palette;
    private final String decor;
    private final int maxSlope;
    private volatile Structure vanilla;

    public ReskinStructure(StructureSettings settings, ReskinBase base, StructurePalette palette, String decor, int maxSlope) {
        super(settings);
        this.ownSettings = settings;
        this.base = base;
        this.palette = palette;
        this.decor = decor;
        this.maxSlope = maxSlope;
    }

    /** The vanilla structure that does the building, made once from the same settings. */
    private Structure vanilla() {
        Structure made = this.vanilla;
        if (made == null) {
            made = this.base.create(this.ownSettings);
            this.vanilla = made;
        }
        return made;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        StructureStart start = vanilla().generate(context.registryAccess(), context.chunkGenerator(), context.biomeSource(),
                context.randomState(), context.structureTemplateManager(), context.seed(), context.chunkPos(), 0,
                context.heightAccessor(), context.validBiome());
        if (!start.isValid() || start.getPieces().isEmpty()) {
            return Optional.empty();
        }
        if (this.maxSlope >= 0 && slope(context, start.getBoundingBox()) > this.maxSlope) {
            return Optional.empty();
        }
        List<StructurePiece> pieces = start.getPieces();
        BlockPos where = pieces.get(0).getBoundingBox().getCenter();
        return Optional.of(new GenerationStub(where, builder -> {
            for (StructurePiece piece : pieces) {
                builder.addPiece(piece);
            }
        }));
    }

    /** The height difference over the structure's footprint: its corners, edge middles and middle. */
    private static int slope(GenerationContext context, BoundingBox box) {
        int[] xs = {box.minX(), (box.minX() + box.maxX()) / 2, box.maxX()};
        int[] zs = {box.minZ(), (box.minZ() + box.maxZ()) / 2, box.maxZ()};
        int low = Integer.MAX_VALUE;
        int high = Integer.MIN_VALUE;
        for (int x : xs) {
            for (int z : zs) {
                int y = context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                        context.heightAccessor(), context.randomState());
                low = Math.min(low, y);
                high = Math.max(high, y);
            }
        }
        return high - low;
    }

    @Override
    public void afterPlace(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                           BoundingBox box, ChunkPos chunkPos, PiecesContainer pieces) {
        BoundingBox whole = pieces.calculateBoundingBox();
        int minX = Math.max(box.minX(), whole.minX()), maxX = Math.min(box.maxX(), whole.maxX());
        int minZ = Math.max(box.minZ(), whole.minZ()), maxZ = Math.min(box.maxZ(), whole.maxZ());
        if (minX > maxX || minZ > maxZ) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int floor = whole.minY();
        if (this.base.foundation() != null) {
            buildFoundation(level, pieces, cursor, minX, maxX, minZ, maxZ);
        }
        if (!this.palette.isEmpty()) {
            int minY = Math.max(level.getMinBuildHeight(), floor - this.base.reachBelow());
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    for (int y = minY; y <= whole.maxY(); y++) {   // bottom to top, so a gravity block can see what is under it
                        cursor.set(x, y, z);
                        BlockState old = level.getBlockState(cursor);
                        if (old.isAir()) {
                            continue;
                        }
                        BlockState next = this.palette.apply(level, cursor, old);
                        if (next != old) {
                            level.setBlock(cursor, next, 2);
                        }
                    }
                }
            }
        }
        NTWoodSet wood = this.palette.body();
        if ("hanging_moss".equals(this.decor) && wood != null) {
            HangingMoss.hang(level, random, wood, box, whole);
        }
    }

    /**
     * A solid column from the lowest floor down to the ground under every spot of the lowest pieces, in the palette's own stone
     * or sandstone (already swapped, weathered by position).
     */
    private void buildFoundation(WorldGenLevel level, PiecesContainer pieces, BlockPos.MutableBlockPos cursor,
                                 int minX, int maxX, int minZ, int maxZ) {
        int floor = Integer.MAX_VALUE;
        for (StructurePiece piece : pieces.pieces()) {
            floor = Math.min(floor, piece.getBoundingBox().minY());
        }
        List<BoundingBox> lowest = new ArrayList<>();
        for (StructurePiece piece : pieces.pieces()) {
            if (piece.getBoundingBox().minY() <= floor + 1) {
                lowest.add(piece.getBoundingBox());
            }
        }
        BlockState vanillaBlock = this.base.foundation().defaultBlockState();
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                if (!insideAny(lowest, x, z)) {
                    continue;
                }
                cursor.set(x, floor, z);
                if (level.getBlockState(cursor).isAir()) {
                    cursor.set(x, floor + 1, z);   // a floor one block up (a stepped base) still needs its support
                    if (level.getBlockState(cursor).isAir()) {
                        continue;
                    }
                    cursor.set(x, floor, z);
                }
                for (int y = floor - 1; y > floor - FOUNDATION_DEPTH && y > level.getMinBuildHeight(); y--) {
                    cursor.set(x, y, z);
                    BlockState below = level.getBlockState(cursor);
                    boolean open = below.isAir() || !below.getFluidState().isEmpty() || below.canBeReplaced();
                    if (!open) {
                        break;
                    }
                    BlockState next = this.palette.apply(level, cursor, vanillaBlock);
                    level.setBlock(cursor, next, 2);
                }
            }
        }
    }

    private static boolean insideAny(List<BoundingBox> boxes, int x, int z) {
        for (BoundingBox b : boxes) {
            if (x >= b.minX() && x <= b.maxX() && z >= b.minZ() && z <= b.maxZ()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public StructureType<?> type() {
        return NTStructureTypes.RESKIN.get();
    }
}
