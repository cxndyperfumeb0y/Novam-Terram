package net.candyperfumeboy.novamterram.worldgen.structure;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.worldgen.structure.reskin.ReskinStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/** The structure types of Novam Terram (so far: the re-skinned vanilla structures). */
public final class NTStructureTypes {
    private NTStructureTypes() {}

    public static final DeferredRegister<StructureType<?>> TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, NovamTerram.MOD_ID);

    /** A vanilla structure built of a biome's own materials (see ReskinStructure): mansions, temples and witch huts. */
    public static final Supplier<StructureType<ReskinStructure>> RESKIN = TYPES.register("reskin", NTStructureTypes::reskinType);

    private static StructureType<ReskinStructure> reskinType() {
        return () -> ReskinStructure.CODEC;
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
    }
}
