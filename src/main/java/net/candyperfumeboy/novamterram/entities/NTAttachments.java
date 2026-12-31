package net.candyperfumeboy.novamterram.entities;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * This mod's entity attachments:
 * the pumpkin/squash a snow golem wears, the bell on a goat, the biome coat of vanilla mobs and the kind of a mooshroom.
 */
public class NTAttachments {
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

    /** Which of the mod's mooshroom kinds a vanilla mooshroom is (see MooshroomKinds): -1 is an ordinary red or brown one. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MOOSHROOM_KIND = ATTACHMENTS.register("mooshroom_kind",
            () -> AttachmentType.builder((Supplier<Integer>) () -> -1)
                    .serialize(com.mojang.serialization.Codec.INT)
                    .sync(net.minecraft.network.codec.ByteBufCodecs.VAR_INT)
                    .build());

    /** True for a pink river dolphin: a vanilla dolphin that was born in the rivers (or, rarely, the jungles). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> RIVER_DOLPHIN = ATTACHMENTS.register("river_dolphin",
            () -> AttachmentType.builder((Supplier<Boolean>) () -> false)
                    .serialize(com.mojang.serialization.Codec.BOOL)
                    .sync(net.minecraft.network.codec.ByteBufCodecs.BOOL)
                    .build());

    public static void register(IEventBus bus) {
        ATTACHMENTS.register(bus);
    }
}
