package net.candyperfumeboy.novamterram.golemtrim;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** The trim on one iron golem: the pattern name and the material name (both are short ids, e.g. "chevron" and "opal"). */
public record GolemTrim(String pattern, String material) {
    public static final Codec<GolemTrim> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("pattern").forGetter(GolemTrim::pattern),
            Codec.STRING.fieldOf("material").forGetter(GolemTrim::material)).apply(i, GolemTrim::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, GolemTrim> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, GolemTrim::pattern,
            ByteBufCodecs.STRING_UTF8, GolemTrim::material,
            GolemTrim::new);
}
