package net.candyperfumeboy.novamterram.worldgen.biome.features.cave;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/**
 * One rock formation of a cave: its shape, what it is made of, whether it grows up from the floor or down from the ceiling,
 * and how long and how wide it gets.
 *
 * @param shape     what it looks like (see {@link Shape})
 * @param blocks    the blocks it is made of
 * @param hanging   true: grows down from the ceiling; false: grows up from the floor
 * @param minLength shortest
 * @param maxLength longest
 * @param minRadius thinnest base
 * @param maxRadius widest base
 */
public record CaveFormationConfiguration(Shape shape, BlockStateProvider blocks, boolean hanging, int minLength, int maxLength,
                                         int minRadius, int maxRadius) implements FeatureConfiguration {

    public enum Shape implements StringRepresentable {
        /** A tapering cone, like a dripstone spike but thicker. */
        SPIKE("spike"),
        /** A spike that leans sideways as it rises. */
        LEAN("lean"),
        /** A pillar from floor to ceiling, thin in the middle and flared at both ends. */
        COLUMN("column"),
        /** Several spikes of different sizes standing together. */
        CLUSTER("cluster"),
        /** A thin wall with a ragged, wavy lower edge, hanging from the ceiling (or rising from the floor as a ridge). */
        CURTAIN("curtain"),
        /** A slim stem under a wide, flat, balanced cap. */
        HOODOO("hoodoo"),
        /** A tall natural arch: two feet on the floor and a curved span between them (length = how far apart, radius = half the width). */
        ARCH("arch"),
        /** A low rock bridge across the cave: like an arch, but flat. */
        BRIDGE("bridge");

        public static final Codec<Shape> CODEC = StringRepresentable.fromEnum(Shape::values);
        private final String name;

        Shape(String name) { this.name = name; }

        @Override
        public String getSerializedName() { return name; }
    }

    public static final Codec<CaveFormationConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Shape.CODEC.fieldOf("shape").forGetter(CaveFormationConfiguration::shape),
            BlockStateProvider.CODEC.fieldOf("blocks").forGetter(CaveFormationConfiguration::blocks),
            Codec.BOOL.fieldOf("hanging").forGetter(CaveFormationConfiguration::hanging),
            Codec.INT.fieldOf("min_length").forGetter(CaveFormationConfiguration::minLength),
            Codec.INT.fieldOf("max_length").forGetter(CaveFormationConfiguration::maxLength),
            Codec.INT.fieldOf("min_radius").forGetter(CaveFormationConfiguration::minRadius),
            Codec.INT.fieldOf("max_radius").forGetter(CaveFormationConfiguration::maxRadius)
    ).apply(instance, CaveFormationConfiguration::new));
}
