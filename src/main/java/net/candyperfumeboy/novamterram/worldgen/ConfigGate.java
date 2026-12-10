package net.candyperfumeboy.novamterram.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.candyperfumeboy.novamterram.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

/**
 * Lets a feature through only while its group is switched on in the config ("trees", "plants", "landforms",
 * "water" or "ores"). It is put at the front of every placed feature automatically (see NTPlacedFeatures.register),
 * so the config toggles work on the features themselves without touching each one.
 */
public class ConfigGate extends PlacementFilter {
    public static final MapCodec<ConfigGate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("group").forGetter(g -> g.group)
    ).apply(instance, ConfigGate::new));

    private final String group;

    private ConfigGate(String group) {
        this.group = group;
    }

    public static ConfigGate of(String group) {
        return new ConfigGate(group);
    }

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        return Config.featureEnabled(this.group);
    }

    @Override
    public PlacementModifierType<?> type() {
        return NTFeatures.CONFIG_GATE.get();
    }
}
