package net.candyperfumeboy.novamterram.worldgen.biome.features.shape;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

import java.util.Optional;

/**
 * Everything that makes one rock formation look different from another. The Spire, Arch and
 * hoodoo features all read this, so a new rock type is just a new configuration, not a new class.
 *
 * @param body          the main blocks (a weighted mix is fine)
 * @param band          optional stripe block, placed on every {@code bandPeriod} blocks of height
 * @param bandPeriod    how tall one repeat of the stripes is
 * @param bandThickness how many blocks of each repeat are the stripe
 * @param minHeight     shortest formation
 * @param maxHeight     tallest formation
 * @param radiusRatio   base width as a fraction of height
 * @param taper         0 = straight sides, 1 = narrows to a point
 * @param neck          0 = none, higher = pinched in the middle (hoodoos)
 * @param cap           extra width of a cap on top (hoodoos), 0 = none
 * @param lean          how far the top can lean away from the base, in blocks
 * @param foundation    how many blocks it is built down, so nothing floats over a ledge
 * @param crown         block that replaces the very tip
 * @param crownPlant    plant that grows on that tip
 * @param satellites    up to this many smaller spires gather around the main one
 */
public record SpireConfiguration(BlockStateProvider body, Optional<BlockState> band, int bandPeriod, int bandThickness,
                                 int minHeight, int maxHeight, float radiusRatio, float taper, float neck, int cap,
                                 int lean, int foundation, Optional<BlockState> crown, Optional<BlockState> crownPlant,
                                 int satellites) implements FeatureConfiguration {

    public static final Codec<SpireConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockStateProvider.CODEC.fieldOf("body").forGetter(SpireConfiguration::body),
            BlockState.CODEC.optionalFieldOf("band").forGetter(SpireConfiguration::band),
            Codec.INT.optionalFieldOf("band_period", 6).forGetter(SpireConfiguration::bandPeriod),
            Codec.INT.optionalFieldOf("band_thickness", 3).forGetter(SpireConfiguration::bandThickness),
            Codec.INT.fieldOf("min_height").forGetter(SpireConfiguration::minHeight),
            Codec.INT.fieldOf("max_height").forGetter(SpireConfiguration::maxHeight),
            Codec.FLOAT.optionalFieldOf("radius_ratio", 0.15F).forGetter(SpireConfiguration::radiusRatio),
            Codec.FLOAT.optionalFieldOf("taper", 0.0F).forGetter(SpireConfiguration::taper),
            Codec.FLOAT.optionalFieldOf("neck", 0.0F).forGetter(SpireConfiguration::neck),
            Codec.INT.optionalFieldOf("cap", 0).forGetter(SpireConfiguration::cap),
            Codec.INT.optionalFieldOf("lean", 0).forGetter(SpireConfiguration::lean),
            Codec.INT.optionalFieldOf("foundation", 8).forGetter(SpireConfiguration::foundation),
            BlockState.CODEC.optionalFieldOf("crown").forGetter(SpireConfiguration::crown),
            BlockState.CODEC.optionalFieldOf("crown_plant").forGetter(SpireConfiguration::crownPlant),
            Codec.INT.optionalFieldOf("satellites", 0).forGetter(SpireConfiguration::satellites)
    ).apply(instance, SpireConfiguration::new));

    public static Builder builder(BlockStateProvider body) {
        return new Builder(body);
    }

    /** Fill in only what you need; everything else has a sensible default. */
    public static final class Builder {
        private final BlockStateProvider body;
        private Optional<BlockState> band = Optional.empty();
        private int bandPeriod = 6;
        private int bandThickness = 3;
        private int minHeight = 12;
        private int maxHeight = 20;
        private float radiusRatio = 0.15F;
        private float taper = 0.0F;
        private float neck = 0.0F;
        private int cap = 0;
        private int lean = 0;
        private int foundation = 8;
        private Optional<BlockState> crown = Optional.empty();
        private Optional<BlockState> crownPlant = Optional.empty();
        private int satellites = 0;

        private Builder(BlockStateProvider body) {
            this.body = body;
        }

        public Builder band(BlockState state, int period, int thickness) {
            this.band = Optional.of(state);
            this.bandPeriod = period;
            this.bandThickness = thickness;
            return this;
        }

        public Builder height(int min, int max) { this.minHeight = min; this.maxHeight = max; return this; }
        public Builder radius(float ratio) { this.radiusRatio = ratio; return this; }
        public Builder taper(float taper) { this.taper = taper; return this; }
        public Builder neck(float neck) { this.neck = neck; return this; }
        public Builder cap(int cap) { this.cap = cap; return this; }
        public Builder lean(int lean) { this.lean = lean; return this; }
        public Builder foundation(int depth) { this.foundation = depth; return this; }
        public Builder satellites(int count) { this.satellites = count; return this; }

        public Builder crown(BlockState tip, BlockState plant) {
            this.crown = Optional.of(tip);
            this.crownPlant = Optional.ofNullable(plant);
            return this;
        }

        public SpireConfiguration build() {
            return new SpireConfiguration(body, band, bandPeriod, bandThickness, minHeight, maxHeight, radiusRatio,
                    taper, neck, cap, lean, foundation, crown, crownPlant, satellites);
        }
    }
}
