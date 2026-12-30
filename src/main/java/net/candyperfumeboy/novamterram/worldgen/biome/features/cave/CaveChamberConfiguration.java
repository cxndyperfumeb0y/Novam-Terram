package net.candyperfumeboy.novamterram.worldgen.biome.features.cave;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

import java.util.Optional;

/**
 * A grand cavern: several overlapping rounded chambers with a flat floor, cut out of solid rock and dressed in the biome's own rocks.
 *
 * @param lobes        how many overlapping chambers (1 to 4)
 * @param minRadius    smallest horizontal radius of a chamber
 * @param maxRadius    largest horizontal radius of a chamber
 * @param minHeight    smallest half-height of a chamber (the floor sits lower than the middle, so a chamber is about 1.5 times this tall)
 * @param maxHeight    largest half-height
 * @param floor        the top layer of the floor
 * @param ceiling      the layer of the roof
 * @param wall         blocks that replace part of the surrounding rock (for ore-rich or coloured walls)
 * @param wallChance   how much of the surrounding rock is replaced by {@code wall}
 * @param fluid        a lake that fills the bottom of the cavern
 * @param fluidDepth   how deep the lake is
 * @param surface      a layer on top of the lake (ice, say)
 */
public record CaveChamberConfiguration(int lobes, int minRadius, int maxRadius, int minHeight, int maxHeight,
                                       Optional<BlockStateProvider> floor, Optional<BlockStateProvider> ceiling,
                                       Optional<BlockStateProvider> wall, float wallChance,
                                       Optional<BlockState> fluid, int fluidDepth, Optional<BlockState> surface) implements FeatureConfiguration {

    public static final Codec<CaveChamberConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("lobes").forGetter(CaveChamberConfiguration::lobes),
            Codec.INT.fieldOf("min_radius").forGetter(CaveChamberConfiguration::minRadius),
            Codec.INT.fieldOf("max_radius").forGetter(CaveChamberConfiguration::maxRadius),
            Codec.INT.fieldOf("min_height").forGetter(CaveChamberConfiguration::minHeight),
            Codec.INT.fieldOf("max_height").forGetter(CaveChamberConfiguration::maxHeight),
            BlockStateProvider.CODEC.optionalFieldOf("floor").forGetter(CaveChamberConfiguration::floor),
            BlockStateProvider.CODEC.optionalFieldOf("ceiling").forGetter(CaveChamberConfiguration::ceiling),
            BlockStateProvider.CODEC.optionalFieldOf("wall").forGetter(CaveChamberConfiguration::wall),
            Codec.FLOAT.optionalFieldOf("wall_chance", 0.0F).forGetter(CaveChamberConfiguration::wallChance),
            BlockState.CODEC.optionalFieldOf("fluid").forGetter(CaveChamberConfiguration::fluid),
            Codec.INT.optionalFieldOf("fluid_depth", 0).forGetter(CaveChamberConfiguration::fluidDepth),
            BlockState.CODEC.optionalFieldOf("surface").forGetter(CaveChamberConfiguration::surface)
    ).apply(instance, CaveChamberConfiguration::new));
}
