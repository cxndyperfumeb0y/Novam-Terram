package net.candyperfumeboy.novamterram.worldgen.structure;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.worldgen.structure.reskin.ReskinPiece;
import net.candyperfumeboy.novamterram.worldgen.structure.reskin.ReskinStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/** The structure types and piece types of Novam Terram (so far: the re-skinned vanilla structures). */
public final class NTStructureTypes {
    private NTStructureTypes() {}

    public static final DeferredRegister<StructureType<?>> TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, NovamTerram.MOD_ID);
    public static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, NovamTerram.MOD_ID);

    /** A vanilla structure built of a biome's own materials (see ReskinStructure): mansions, temples and witch huts. */
    public static final Supplier<StructureType<ReskinStructure>> RESKIN = TYPES.register("reskin", NTStructureTypes::reskinType);
    public static final Supplier<StructurePieceType> RESKIN_PIECE = PIECES.register("reskin", NTStructureTypes::reskinPieceType);

    private static StructureType<ReskinStructure> reskinType() {
        return () -> ReskinStructure.CODEC;
    }

    private static StructurePieceType reskinPieceType() {
        return ReskinPiece::new;
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        PIECES.register(bus);
    }
}
