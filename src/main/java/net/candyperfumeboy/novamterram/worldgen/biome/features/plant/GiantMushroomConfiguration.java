package net.candyperfumeboy.novamterram.worldgen.biome.features.plant;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * One giant mushroom: its shape, the cap block, and how tall and wide it grows.
 *
 * @param shape     what it looks like (see {@link Shape})
 * @param cap       the cap block (a huge-mushroom block)
 * @param minHeight shortest stem
 * @param maxHeight tallest stem
 * @param minRadius narrowest cap
 * @param maxRadius widest cap
 */
public record GiantMushroomConfiguration(Shape shape, Block cap, int minHeight, int maxHeight,
                                         int minRadius, int maxRadius) implements FeatureConfiguration {

    public enum Shape implements StringRepresentable {
        /** A round, hollow dome on a short stem (a bigger cousin of the vanilla brown and red giants). */
        DOME("dome"),
        /** A tall thin stalk with a wide, flat parasol and a drooping rim. */
        PARASOL("parasol"),
        /** A tall stalk with several tiers of shrinking caps, like a pagoda. */
        PAGODA("pagoda"),
        /** A stalk that rises, bends over and lets a hanging bell down, like a fiddlehead. */
        CROOK("crook"),
        /** Three to five small domes growing together. */
        CLUSTER("cluster"),
        /** A pale hollow ball sitting on the ground with a hole in the top. */
        PUFFBALL("puffball"),
        /** A tall stem that flares into a bell: a small crown with the cap widening towards a hollow rim (update 142). */
        BELL("bell"),
        /** A stem that leans over to one side with a round cap on top, like a mushroom bent by the wind (update 142). */
        LEANER("leaner"),
        /** A swollen, bulb-footed stem under a very wide, low cap, like the toadstools of picture books (update 142). */
        TOADSTOOL("toadstool");

        public static final Codec<Shape> CODEC = StringRepresentable.fromEnum(Shape::values);
        private final String name;

        Shape(String name) { this.name = name; }

        @Override
        public String getSerializedName() { return name; }
    }

    public static final Codec<GiantMushroomConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Shape.CODEC.fieldOf("shape").forGetter(GiantMushroomConfiguration::shape),
            BuiltInRegistries.BLOCK.byNameCodec().fieldOf("cap").forGetter(GiantMushroomConfiguration::cap),
            Codec.INT.fieldOf("min_height").forGetter(GiantMushroomConfiguration::minHeight),
            Codec.INT.fieldOf("max_height").forGetter(GiantMushroomConfiguration::maxHeight),
            Codec.INT.fieldOf("min_radius").forGetter(GiantMushroomConfiguration::minRadius),
            Codec.INT.fieldOf("max_radius").forGetter(GiantMushroomConfiguration::maxRadius)
    ).apply(instance, GiantMushroomConfiguration::new));
}
