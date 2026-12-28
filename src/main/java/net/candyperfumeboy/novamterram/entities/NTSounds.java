package net.candyperfumeboy.novamterram.entities;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The mod's own sound events (update 124: the owl's calls). The ogg files are in assets/novamterram/sounds/entity/owl. */
public class NTSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, NovamTerram.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> OWL_AMBIENT = register("entity.owl.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> OWL_TRILL = register("entity.owl.trill");
    public static final DeferredHolder<SoundEvent, SoundEvent> OWL_HURT = register("entity.owl.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> OWL_DEATH = register("entity.owl.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> OWL_FLAP = register("entity.owl.flap");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, name)));
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
