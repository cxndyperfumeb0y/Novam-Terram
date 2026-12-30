package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.worldgen.structure.village.BlueSpruceVillageProcessor;
import net.candyperfumeboy.novamterram.worldgen.structure.village.VillageWoodProcessor;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class NTProcessors {
    public static final DeferredRegister<StructureProcessorType<?>> PROCESSORS =
            DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, NovamTerram.MOD_ID);

    public static final Supplier<StructureProcessorType<BlueSpruceVillageProcessor>> BLUE_SPRUCE_PROCESSOR_TYPE =
            PROCESSORS.register("blue_spruce_village", () -> () -> BlueSpruceVillageProcessor.CODEC);

    /** Swaps the vanilla woods of a village piece for one of our wood sets (see VillageWoodProcessor). */
    public static final Supplier<StructureProcessorType<VillageWoodProcessor>> VILLAGE_WOOD_PROCESSOR_TYPE =
            PROCESSORS.register("village_wood", () -> () -> VillageWoodProcessor.CODEC);
}