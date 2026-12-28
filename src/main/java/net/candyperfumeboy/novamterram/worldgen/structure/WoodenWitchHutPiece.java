package net.candyperfumeboy.novamterram.worldgen.structure;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.block.custom.SpanishMossBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.structures.SwampHutPiece;

/**
 * Wraps a vanilla {@link SwampHutPiece}: the hut is built (and the witch and cat spawned) by the vanilla piece, then every
 * spruce and oak block of it is swapped for the matching block of our wood, keeping facing, shape and so on. Hanging
 * Spanish moss is added along the eaves of a mossy (bayou) hut. The vanilla piece is saved inside this one.
 */
public class WoodenWitchHutPiece extends StructurePiece {
    private final SwampHutPiece hut;
    private final String wood;
    private final boolean moss;

    public WoodenWitchHutPiece(RandomSource random, int x, int z, String wood, boolean moss) {
        this(new SwampHutPiece(random, x, z), wood, moss);
    }

    private WoodenWitchHutPiece(SwampHutPiece hut, String wood, boolean moss) {
        super(NTStructureTypes.WITCH_HUT_PIECE.get(), 0, hut.getBoundingBox());   // the same box object, so it follows the hut when it settles on the ground
        this.hut = hut;
        this.wood = wood;
        this.moss = moss;
    }

    public WoodenWitchHutPiece(CompoundTag tag) {
        super(NTStructureTypes.WITCH_HUT_PIECE.get(), tag);
        this.wood = tag.getString("Wood");
        this.moss = tag.getBoolean("Moss");
        this.hut = new SwampHutPiece(tag.getCompound("Hut"));
        this.boundingBox = this.hut.getBoundingBox();   // share the box again: the hut moves it when it settles on the ground
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putString("Wood", this.wood);
        tag.putBoolean("Moss", this.moss);
        tag.put("Hut", this.hut.createTag(context));
    }

    private NTWoodSet woodSet() {
        for (NTWoodSet set : NTBlocks.WOOD_SETS) {
            if (set.name.equals(this.wood)) {
                return set;
            }
        }
        return NTBlocks.ALDER;
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                            BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        this.hut.postProcess(level, structures, generator, random, box, chunkPos, pivot);

        BoundingBox mine = this.hut.getBoundingBox();
        NTWoodSet set = woodSet();
        int minX = Math.max(box.minX(), mine.minX()), maxX = Math.min(box.maxX(), mine.maxX());
        int minZ = Math.max(box.minZ(), mine.minZ()), maxZ = Math.min(box.maxZ(), mine.maxZ());
        // the stilts of the hut stand below its box, so the swap reaches down to the ground
        int minY = Math.max(level.getMinBuildHeight(), mine.minY() - 24), maxY = mine.maxY();
        if (minX > maxX || minZ > maxZ) {
            return;
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = minY; y <= maxY; y++) {
                    cursor.set(x, y, z);
                    BlockState old = level.getBlockState(cursor);
                    Block replacement = swap(old.getBlock(), set);
                    if (replacement != null) {
                        level.setBlock(cursor, copyProperties(old, replacement.defaultBlockState()), 2);
                    }
                }
            }
        }

        if (this.moss) {
            hangMoss(level, random, set, minX, maxX, minZ, maxZ, mine);
        }
    }

    /** Moss strands from the outer edge of the roof (stairs and planks of our wood with open air under them). */
    private void hangMoss(WorldGenLevel level, RandomSource random, NTWoodSet set, int minX, int maxX, int minZ, int maxZ, BoundingBox mine) {
        BlockState moss = NTBlocks.SPANISH_MOSS.get().defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                boolean rim = x == mine.minX() || x == mine.maxX() || z == mine.minZ() || z == mine.maxZ();
                if (!rim) {
                    continue;
                }
                for (int y = mine.minY() + 3; y <= mine.maxY(); y++) {
                    cursor.set(x, y, z);
                    BlockState state = level.getBlockState(cursor);
                    boolean roof = state.is(set.stairs.get()) || state.is(set.slab.get()) || state.is(set.planks.get());
                    if (roof && level.isEmptyBlock(cursor.below()) && random.nextInt(3) == 0) {
                        int length = 1 + random.nextInt(3);
                        int open = 0;
                        while (open < length && level.isEmptyBlock(cursor.below(open + 1))) {
                            open++;
                        }
                        for (int i = 0; i < open; i++) {
                            level.setBlock(cursor.below(i + 1), moss.setValue(SpanishMossBlock.TIP, i == open - 1), 2);
                        }
                    }
                }
            }
        }
    }

    /** The block of our wood that takes the place of a vanilla spruce or oak block of the hut, or null to leave it alone. */
    private static Block swap(Block block, NTWoodSet set) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        if (!"minecraft".equals(id.getNamespace())) {
            return null;
        }
        String path = id.getPath();
        String kind;
        if (path.startsWith("spruce_")) {
            kind = path.substring("spruce_".length());
        } else if (path.startsWith("oak_")) {
            kind = path.substring("oak_".length());
        } else {
            return null;
        }
        return switch (kind) {
            case "planks" -> set.planks.get();
            case "log" -> set.log.get();
            case "stairs" -> set.stairs.get();
            case "slab" -> set.slab.get();
            case "fence" -> set.fence.get();
            case "fence_gate" -> set.fenceGate.get();
            case "door" -> set.door.get();
            case "trapdoor" -> set.trapdoor.get();
            default -> null;
        };
    }

    private static BlockState copyProperties(BlockState from, BlockState to) {
        for (Property<?> property : from.getProperties()) {
            to = copy(from, to, property);
        }
        return to;
    }

    private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, Property<T> property) {
        return to.hasProperty(property) ? to.setValue(property, from.getValue(property)) : to;
    }
}
