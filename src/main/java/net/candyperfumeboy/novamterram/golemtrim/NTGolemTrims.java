package net.candyperfumeboy.novamterram.golemtrim;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * This mod's entity attachments (the iron golem trim system that gave this class its name has been removed):
 * the pumpkin/squash a snow golem wears, the bell on a goat and the biome coat of vanilla mobs.
 */
public class NTGolemTrims {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, NovamTerram.MOD_ID);

    /** Which pumpkin or squash block a snow golem wears (the block's id path). Vanilla golems have none. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> GOURD_HEAD = ATTACHMENTS.register("gourd_head",
            () -> AttachmentType.builder((Supplier<String>) () -> null)
                    .serialize(com.mojang.serialization.Codec.STRING)
                    .sync(net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8)
                    .build());

    /** The player (UUID text) who hung a bell on this goat. Synced so the client can draw the bell. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> GOAT_BELL = ATTACHMENTS.register("goat_bell",
            () -> AttachmentType.builder((Supplier<String>) () -> null)
                    .serialize(com.mojang.serialization.Codec.STRING)
                    .sync(net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8)
                    .build());

    /** Biome coat of a turtle or wolf (see MobCoats): -1 not rolled, 0 vanilla. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MOB_COAT = ATTACHMENTS.register("mob_coat",
            () -> AttachmentType.builder((Supplier<Integer>) () -> -1)
                    .serialize(com.mojang.serialization.Codec.INT)
                    .sync(net.minecraft.network.codec.ByteBufCodecs.VAR_INT)
                    .build());

    public static void register(IEventBus bus) {
        ATTACHMENTS.register(bus);
    }
}
