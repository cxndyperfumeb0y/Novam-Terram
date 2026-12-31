package net.candyperfumeboy.novamterram.entities.custom.songbird;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

import java.util.Locale;

/**
 * Every songbird colour and its song. To add one: add a line here and put
 * songbird_<name>.png (32x32) in assets/novamterram/textures/entity/ (and songbird_<name>_female.png if the sexes differ,
 * then list it in hasFemaleTexture). Every wild biome gets only the species listed for it in forBiome.
 */
public enum SongbirdColor {
    // voice = how high its chirps are, beat = ticks between song notes,
    // song = the tune, as note pitches (0.5 is lowest, 2.0 is highest)
    BLUE(1.00F, 4, 1.19F, 1.50F, 1.19F),
    CARDINAL(0.90F, 5, 1.78F, 1.33F, 1.78F, 1.33F),
    GOLDFINCH(1.12F, 2, 1.50F, 1.68F, 1.89F, 1.68F, 2.00F),
    ROBIN(0.95F, 4, 1.19F, 1.41F, 1.33F, 1.59F),
    CHICKADEE(1.08F, 6, 1.89F, 1.41F, 1.41F),
    SPARROW(1.02F, 3, 1.59F, 1.59F, 1.59F, 1.89F),
    ORIOLE(0.88F, 5, 1.06F, 1.33F, 1.59F, 1.33F, 1.78F),
    GREEN(0.85F, 3, 1.00F, 1.50F, 1.00F, 1.50F),
    WHITE(1.15F, 7, 1.50F, 1.78F, 2.00F),
    // added later: keep them last so birds saved by index keep their colour
    WREN(1.20F, 2, 1.89F, 2.00F, 1.89F, 2.00F, 1.68F, 1.89F),
    JUNCO(1.05F, 4, 1.33F, 1.33F, 1.59F, 1.33F),
    // update 152: more species, so each biome has its own flock
    BUNTING(1.10F, 3, 1.68F, 1.89F, 1.68F, 1.41F),
    TANAGER(0.92F, 5, 1.33F, 1.59F, 1.33F, 1.19F),
    WARBLER(1.18F, 2, 1.78F, 1.89F, 2.00F, 1.89F, 1.78F),
    THRUSH(0.90F, 6, 1.19F, 1.50F, 1.78F, 1.50F, 1.19F),
    MEADOWLARK(0.95F, 4, 1.41F, 1.68F, 1.41F, 1.19F),
    WAXWING(1.22F, 7, 2.00F, 2.00F, 1.89F),
    NUTHATCH(1.08F, 3, 1.59F, 1.59F, 1.41F, 1.59F),
    STARLING(0.98F, 2, 1.33F, 1.78F, 1.50F, 1.89F, 1.19F, 1.68F),
    HONEYCREEPER(1.14F, 3, 1.89F, 1.59F, 2.00F, 1.59F),
    PHAINOPEPLA(0.86F, 6, 1.19F, 1.00F, 1.19F),
    WEAVER(1.06F, 2, 1.68F, 1.68F, 1.89F, 1.68F, 1.50F),
    PROTHONOTARY(1.16F, 4, 1.89F, 1.89F, 1.68F, 1.89F),
    BLACKBIRD(0.84F, 5, 1.00F, 1.33F, 1.19F, 1.50F),
    ROSYFINCH(1.04F, 4, 1.50F, 1.33F, 1.68F, 1.50F),
    PLOVER(1.10F, 6, 1.78F, 1.33F, 1.78F),
    REDPOLL(1.12F, 3, 1.59F, 1.78F, 1.59F, 1.89F),
    PAINTED(1.06F, 3, 1.50F, 1.78F, 1.50F, 1.68F, 2.00F);

    private final float voice;
    private final int beat;
    private final float[] song;

    SongbirdColor(float voice, int beat, float... song) {
        this.voice = voice;
        this.beat = beat;
        this.song = song;
    }

    public float voice() {
        return this.voice;
    }

    public int beat() {
        return this.beat;
    }

    /** How a species sounds: each uses a vanilla note block instrument (PARROT = the plain vanilla parrot call). */
    public enum Timbre { FLUTE, BIT, CHIME, XYLOPHONE, BELL, PLING, PARROT }

    public Timbre timbre() {
        return switch (this) {
            case CARDINAL, ROBIN, CHICKADEE, ORIOLE, TANAGER, THRUSH, MEADOWLARK, PHAINOPEPLA, PLOVER -> Timbre.FLUTE;
            case BLUE, SPARROW, WREN, JUNCO, NUTHATCH -> Timbre.BIT;
            case GOLDFINCH, WHITE, BUNTING, WARBLER, PROTHONOTARY, ROSYFINCH, REDPOLL -> Timbre.CHIME;
            case BLACKBIRD -> Timbre.XYLOPHONE;
            case WAXWING, HONEYCREEPER, PAINTED -> Timbre.BELL;
            case STARLING, WEAVER -> Timbre.PLING;
            case GREEN -> Timbre.PARROT;
        };
    }

    /** The short call, played now and then between songs: a two-note whistle, or a quick trill for the chirpy species. */
    public float[] call() {
        float a = this.song[0];
        float b = this.song[Math.min(1, this.song.length - 1)];
        return switch (this.timbre()) {
            case FLUTE -> new float[]{a, b};
            case XYLOPHONE -> new float[]{a * 0.75F, b};
            case PARROT -> new float[]{a};
            default -> new float[]{a, b, a, b};
        };
    }

    /** Ticks between the notes of a call: trills are quick, whistles take their time. */
    public int callBeat() {
        return switch (this.timbre()) {
            case FLUTE, XYLOPHONE -> Math.max(3, this.beat);
            default -> 1 + this.beat / 4;
        };
    }

    public int songLength() {
        return this.song.length;
    }

    public float note(int index) {
        return this.song[index];
    }

    private final String id = this.name().toLowerCase(Locale.ROOT);
    private final ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(
            NovamTerram.MOD_ID, "textures/entity/songbird_" + this.id + ".png");

    private final ResourceLocation femaleTexture = ResourceLocation.fromNamespaceAndPath(
            NovamTerram.MOD_ID, "textures/entity/songbird_" + this.id + "_female.png");

    public String id() {
        return this.id;
    }

    public ResourceLocation texture() {
        return this.texture;
    }

    /** Species whose females look different (songbird_<name>_female.png); all others use the same texture for both. */
    public boolean hasFemaleTexture() {
        return switch (this) {
            case CARDINAL, GOLDFINCH, ORIOLE, BUNTING, TANAGER, WEAVER, BLACKBIRD, PHAINOPEPLA, REDPOLL, PAINTED -> true;
            default -> false;
        };
    }

    public ResourceLocation texture(boolean female) {
        return female && this.hasFemaleTexture() ? this.femaleTexture : this.texture;
    }

    /** Unknown or missing names (such as birds saved before colours existed) become blue. */
    public static SongbirdColor byId(String id) {
        for (SongbirdColor color : values()) {
            if (color.id.equals(id)) return color;
        }
        return BLUE;
    }

    public static SongbirdColor byIndex(int index) {
        return index >= 0 && index < values().length ? values()[index] : BLUE;
    }

    public static SongbirdColor random(RandomSource random) {
        return values()[random.nextInt(values().length)];
    }

    /** Strict, per-biome flocks: a wild songbird is always one of the species listed for its biome (or its climate, for biomes not listed). */
    public static SongbirdColor forBiome(Holder<Biome> biome, BlockPos pos, RandomSource random) {
        // --- Novam Terram biomes ---
        if (biome.is(NTBiomes.BLUE_GROVE)) return pick(random, CHICKADEE, NUTHATCH, BLUE, WAXWING);
        if (biome.is(NTBiomes.MIRROR_MIRE)) return pick(random, PROTHONOTARY, BLACKBIRD, WREN, CHICKADEE);
        if (biome.is(NTBiomes.AUTUMNAL_TAIGA)) return pick(random, ROBIN, THRUSH, ORIOLE, CARDINAL, WAXWING);
        if (biome.is(NTBiomes.ROYAL_FOREST)) return pick(random, BLUE, CARDINAL, ROBIN, NUTHATCH, TANAGER);
        if (biome.is(NTBiomes.BLUEBELL_WOODS)) return pick(random, BLUE, THRUSH, ROBIN, CHICKADEE, NUTHATCH);
        if (biome.is(NTBiomes.OZARK_FOREST)) return pick(random, CARDINAL, BUNTING, THRUSH, NUTHATCH, TANAGER);
        if (biome.is(NTBiomes.MYRTLE_FIELDS)) return pick(random, GOLDFINCH, MEADOWLARK, STARLING, SPARROW);
        if (biome.is(NTBiomes.SAFFRON_GROVE) || biome.is(NTBiomes.MAQUIS) || biome.is(NTBiomes.AEGEAN)) return pick(random, SPARROW, GOLDFINCH, STARLING, WREN);
        if (biome.is(NTBiomes.HEATH)) return pick(random, MEADOWLARK, SPARROW, REDPOLL, WREN);
        if (biome.is(NTBiomes.RAINFOREST) || biome.is(NTBiomes.CLOUD_FOREST) || biome.is(NTBiomes.VOLCANIC_JUNGLE)) return pick(random, GREEN, HONEYCREEPER, TANAGER, STARLING);
        if (biome.is(NTBiomes.CALDERA_GROTTO)) return pick(random, ROSYFINCH, HONEYCREEPER, GREEN);
        if (biome.is(NTBiomes.RIVERINE_OASIS)) return pick(random, GREEN, WEAVER, HONEYCREEPER, STARLING);
        if (biome.is(NTBiomes.CYPRESS_FEN)) return pick(random, PROTHONOTARY, BLACKBIRD, WARBLER, WREN);
        if (biome.is(NTBiomes.ANDEAN_HILLS)) return pick(random, ROSYFINCH, TANAGER, HONEYCREEPER, SPARROW);
        if (biome.is(NTBiomes.THAW_MEADOWS)) return pick(random, ROBIN, REDPOLL, BUNTING, WHITE, MEADOWLARK);
        if (biome.is(NTBiomes.SILVERBIRCH_TAIGA)) return pick(random, CHICKADEE, REDPOLL, WAXWING, WARBLER);
        if (biome.is(NTBiomes.BLACKWOOD_FOREST)) return pick(random, CHICKADEE, THRUSH, NUTHATCH, JUNCO);
        if (biome.is(NTBiomes.LARCH_MUSKEG)) return pick(random, REDPOLL, CHICKADEE, WAXWING, WHITE);
        if (biome.is(NTBiomes.COASTAL_CHAPARRAL)) return pick(random, SPARROW, GOLDFINCH, WREN, BUNTING);
        if (biome.is(NTBiomes.KARST_JUNGLE)) return pick(random, GREEN, HONEYCREEPER, TANAGER);
        if (biome.is(NTBiomes.FJORD_COAST)) return pick(random, WHITE, PLOVER, JUNCO, WREN);
        if (biome.is(NTBiomes.JOSHUA_TREE_MESA)) return pick(random, PHAINOPEPLA, WREN, SPARROW);
        if (biome.is(NTBiomes.CRANBERRY_BOG)) return pick(random, ROBIN, WARBLER, JUNCO, BLACKBIRD);
        if (biome.is(NTBiomes.MATORRAL_HILLS)) return pick(random, SPARROW, WREN, GOLDFINCH, STARLING);
        if (biome.is(NTBiomes.PRAIRIE_SCRUB)) return pick(random, MEADOWLARK, SPARROW, BUNTING, GOLDFINCH);
        if (biome.is(NTBiomes.MIOMBO_WOODLAND)) return pick(random, WEAVER, STARLING, GREEN);
        if (biome.is(NTBiomes.SAHEL)) return pick(random, WEAVER, STARLING, SPARROW);
        if (biome.is(NTBiomes.AMBER_SANDS)) return pick(random, PHAINOPEPLA, WREN, SPARROW);
        if (biome.is(NTBiomes.FUNGAL_REACH)) return pick(random, JUNCO, CHICKADEE, NUTHATCH);
        if (biome.is(NTBiomes.APPALACHIAN_HIGHLANDS)) return pick(random, CARDINAL, TANAGER, THRUSH, JUNCO, NUTHATCH);
        if (biome.is(NTBiomes.ADIRONDACK_HIGHLANDS)) return pick(random, JUNCO, CHICKADEE, REDPOLL, WARBLER);
        if (biome.is(NTBiomes.MONSOON_FOREST)) return pick(random, GREEN, HONEYCREEPER, STARLING);
        if (biome.is(NTBiomes.MORAINE_HILLS)) return pick(random, ROSYFINCH, JUNCO, WHITE);
        if (biome.is(NTBiomes.PIEDMONT)) return pick(random, CARDINAL, BUNTING, ROBIN, MEADOWLARK, BLUE);
        if (biome.is(NTBiomes.WILLOW_BOTTOMLAND)) return pick(random, ORIOLE, PROTHONOTARY, BLACKBIRD, WARBLER);
        if (biome.is(NTBiomes.ALDER_CARR)) return pick(random, WREN, WARBLER, BLACKBIRD, CHICKADEE);

        // --- Vanilla biomes ---
        if (biome.is(Biomes.DARK_FOREST)) return pick(random, THRUSH, NUTHATCH, BLACKBIRD, WAXWING);
        if (biome.is(Biomes.FLOWER_FOREST)) return pick(random, PAINTED, GOLDFINCH, BUNTING, BLUE);
        if (biome.is(Biomes.CHERRY_GROVE)) return pick(random, PAINTED, ROSYFINCH, BUNTING, WAXWING);
        if (biome.is(Biomes.MEADOW)) return pick(random, MEADOWLARK, GOLDFINCH, BUNTING, ROSYFINCH);
        if (biome.is(Biomes.PLAINS) || biome.is(Biomes.SUNFLOWER_PLAINS)) return pick(random, SPARROW, MEADOWLARK, GOLDFINCH, BUNTING);
        if (biome.is(Biomes.BIRCH_FOREST) || biome.is(Biomes.OLD_GROWTH_BIRCH_FOREST)) return pick(random, WARBLER, CHICKADEE, NUTHATCH, GOLDFINCH);
        if (biome.is(Biomes.FOREST)) return pick(random, ROBIN, CARDINAL, BLUE, THRUSH, NUTHATCH);
        if (biome.is(Biomes.SWAMP)) return pick(random, PROTHONOTARY, BLACKBIRD, WREN, WARBLER);
        if (biome.is(Biomes.MANGROVE_SWAMP)) return pick(random, HONEYCREEPER, PROTHONOTARY, GREEN);
        if (biome.is(BiomeTags.IS_JUNGLE)) return pick(random, GREEN, HONEYCREEPER, TANAGER);
        if (biome.is(BiomeTags.IS_BADLANDS)) return pick(random, PHAINOPEPLA, WREN, SPARROW);
        if (biome.is(Biomes.DESERT)) return pick(random, PHAINOPEPLA, WREN, SPARROW);
        if (biome.is(BiomeTags.IS_SAVANNA)) return pick(random, WEAVER, STARLING, SPARROW);
        if (biome.is(BiomeTags.IS_BEACH) || biome.is(Biomes.STONY_SHORE)) return pick(random, PLOVER, WHITE, SPARROW);
        if (biome.is(BiomeTags.IS_TAIGA)) {
            return biome.value().coldEnoughToSnow(pos) ? pick(random, CHICKADEE, REDPOLL, WAXWING, WHITE) : pick(random, CHICKADEE, THRUSH, ROBIN, WAXWING);
        }
        if (biome.is(BiomeTags.IS_MOUNTAIN) || biome.is(Biomes.WINDSWEPT_HILLS) || biome.is(Biomes.WINDSWEPT_FOREST)) return pick(random, ROSYFINCH, JUNCO, NUTHATCH);
        if (biome.value().coldEnoughToSnow(pos)) return pick(random, WHITE, REDPOLL, CHICKADEE, JUNCO);

        // --- Anything else: by climate, never the whole palette ---
        float temp = biome.value().getBaseTemperature();
        if (temp >= 1.0F) return pick(random, STARLING, WEAVER, SPARROW, GREEN);
        if (temp <= 0.3F) return pick(random, JUNCO, CHICKADEE, REDPOLL, WHITE);
        return pick(random, ROBIN, SPARROW, CARDINAL, BLUE, GOLDFINCH, THRUSH);
    }

    private static SongbirdColor pick(RandomSource random, SongbirdColor... options) {
        return options[random.nextInt(options.length)];
    }
}
