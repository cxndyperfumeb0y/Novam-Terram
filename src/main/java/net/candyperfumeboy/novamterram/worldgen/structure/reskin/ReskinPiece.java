package net.candyperfumeboy.novamterram.worldgen.structure.reskin;

import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.worldgen.structure.NTStructureTypes;
import net.candyperfumeboy.novamterram.worldgen.structure.palette.StructurePalette;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/**
 * Wraps one piece of a vanilla structure. The vanilla piece builds itself (and spawns its mobs and loot) exactly as in
 * vanilla; afterwards every block of it that the {@link StructurePalette} names is swapped for the biome's own, within the
 * part of the piece being generated. The vanilla piece is saved inside this one and shares its bounding box, so it
 * follows the piece when the piece settles on the ground.
 */
public class ReskinPiece extends StructurePiece {
    private final StructurePiece inner;
    private final StructurePalette palette;
    private final String decor;
    private final int reachBelow;

    public ReskinPiece(StructurePiece inner, StructurePalette palette, String decor, int reachBelow) {
        super(NTStructureTypes.RESKIN_PIECE.get(), inner.getGenDepth(), inner.getBoundingBox());   // the same box object
        this.inner = inner;
        this.palette = palette;
        this.decor = decor;
        this.reachBelow = reachBelow;
    }

    public ReskinPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(NTStructureTypes.RESKIN_PIECE.get(), tag);
        this.palette = StructurePalette.CODEC.codec().parse(NbtOps.INSTANCE, tag.get("Palette")).result().orElse(EMPTY);
        this.decor = tag.getString("Decor");
        this.reachBelow = tag.getInt("Below");
        CompoundTag innerTag = tag.getCompound("Inner");
        StructurePieceType type = BuiltInRegistries.STRUCTURE_PIECE.get(ResourceLocation.parse(innerTag.getString("id")));
        this.inner = type.load(context, innerTag);
        this.boundingBox = this.inner.getBoundingBox();   // share the box again
    }

    private static final StructurePalette EMPTY = new StructurePalette(java.util.List.of(), "", "", "", "", "", java.util.List.of(), java.util.List.of());

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.put("Palette", StructurePalette.CODEC.codec().encodeStart(NbtOps.INSTANCE, this.palette).result().orElseGet(CompoundTag::new));
        tag.putString("Decor", this.decor);
        tag.putInt("Below", this.reachBelow);
        tag.put("Inner", this.inner.createTag(context));
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                            BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        this.inner.postProcess(level, structures, generator, random, box, chunkPos, pivot);

        BoundingBox mine = this.inner.getBoundingBox();
        int minX = Math.max(box.minX(), mine.minX()), maxX = Math.min(box.maxX(), mine.maxX());
        int minZ = Math.max(box.minZ(), mine.minZ()), maxZ = Math.min(box.maxZ(), mine.maxZ());
        int minY = Math.max(level.getMinBuildHeight(), mine.minY() - this.reachBelow), maxY = mine.maxY();
        if (minX > maxX || minZ > maxZ) {
            return;
        }
        if (!this.palette.isEmpty()) {
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    for (int y = minY; y <= maxY; y++) {   // bottom to top, so a gravity block can see what is under it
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
            HangingMoss.hang(level, random, wood, box, mine);
        }
    }
}
