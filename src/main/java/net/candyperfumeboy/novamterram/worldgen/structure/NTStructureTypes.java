package net.candyperfumeboy.novamterram.worldgen.structure;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/** The structure types and piece types of Novam Terram (so far: the witch huts of the two swamps). */
public final class NTStructureTypes {
    private NTStructureTypes() {}

    public static final DeferredRegister<StructureType<?>> TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, NovamTerram.MOD_ID);
    public static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, NovamTerram.MOD_ID);

    public static final Supplier<StructureType<WoodenWitchHut>> WITCH_HUT = TYPES.register("witch_hut", NTStructureTypes::witchHutType);
    public static final Supplier<StructurePieceType> WITCH_HUT_PIECE = PIECES.register("witch_hut", NTStructureTypes::witchHutPieceType);

    private static StructureType<WoodenWitchHut> witchHutType() {
        return () -> WoodenWitchHut.CODEC;
    }

    private static StructurePieceType witchHutPieceType() {
        return (StructurePieceType.ContextlessType) WoodenWitchHutPiece::new;
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        PIECES.register(bus);
    }
}
