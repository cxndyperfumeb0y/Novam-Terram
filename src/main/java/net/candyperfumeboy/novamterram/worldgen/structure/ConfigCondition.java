package net.candyperfumeboy.novamterram.worldgen.structure;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.candyperfumeboy.novamterram.Config;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * A data condition: {@code {"type": "novamterram:config", "key": "jungle"}} on a data file (here the village structure sets)
 * keeps the file only while that village's switch (and the villages master switch) is on in the config.
 */
public record ConfigCondition(String key) implements ICondition {
    public static final MapCodec<ConfigCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            com.mojang.serialization.Codec.STRING.fieldOf("key").forGetter(ConfigCondition::key)
    ).apply(instance, ConfigCondition::new));

    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, NovamTerram.MOD_ID);
    public static final Supplier<MapCodec<ConfigCondition>> TYPE = CONDITIONS.register("config", () -> CODEC);

    @Override
    public boolean test(IContext context) {
        return Config.villageEnabled(this.key);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
