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
 * songbird_<name>.png (32x32) in assets/novamterram/textures/entity/.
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
    JUNCO(1.05F, 4, 1.33F, 1.33F, 1.59F, 1.33F);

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

    public int songLength() {
        return this.song.length;
    }

    public float note(int index) {
        return this.song[index];
    }

    private final String id = this.name().toLowerCase(Locale.ROOT);
    private final ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(
            NovamTerram.MOD_ID, "textures/entity/songbird_" + this.id + ".png");

    public String id() {
        return this.id;
    }

    public ResourceLocation texture() {
        return this.texture;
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

    /** The colours that suit a biome, for birds that spawn in the wild. */
    public static SongbirdColor forBiome(Holder<Biome> biome, BlockPos pos, RandomSource random) {
        // --- Novam Terram biomes: each has its own birds ---
        if (biome.is(NTBiomes.BLUE_GROVE) || biome.is(NTBiomes.MIRROR_MIRE)) return pick(random, CHICKADEE, CHICKADEE, BLUE, WHITE);
        if (biome.is(NTBiomes.AUTUMNAL_TAIGA)) return pick(random, ROBIN, ROBIN, ORIOLE, CARDINAL);
        if (biome.is(NTBiomes.ROYAL_FOREST)) return pick(random, BLUE, BLUE, CARDINAL, ROBIN, GOLDFINCH);
        if (biome.is(NTBiomes.BLUEBELL_WOODS)) return pick(random, BLUE, GOLDFINCH, GOLDFINCH, ROBIN, CHICKADEE);
        if (biome.is(NTBiomes.OZARK_FOREST)) return pick(random, CARDINAL, CARDINAL, BLUE, SPARROW, ROBIN);
        if (biome.is(NTBiomes.MYRTLE_FIELDS)) return pick(random, GOLDFINCH, ORIOLE, SPARROW);
        if (biome.is(NTBiomes.SAFFRON_GROVE) || biome.is(NTBiomes.MAQUIS) || biome.is(NTBiomes.AEGEAN)) return pick(random, SPARROW, GOLDFINCH, ORIOLE);
        if (biome.is(NTBiomes.HEATH)) return pick(random, SPARROW, SPARROW, GOLDFINCH, CHICKADEE);
        if (biome.is(NTBiomes.RAINFOREST) || biome.is(NTBiomes.CLOUD_FOREST) || biome.is(NTBiomes.CALDERA_GROTTO)) return pick(random, GREEN, GREEN, ORIOLE);
        if (biome.is(NTBiomes.RIVERINE_OASIS)) return pick(random, GREEN, ORIOLE, GOLDFINCH);
        if (biome.is(NTBiomes.CYPRESS_FEN)) return pick(random, ORIOLE, GREEN, SPARROW, ROBIN);
        if (biome.is(NTBiomes.ANDEAN_HILLS)) return pick(random, BLUE, GOLDFINCH, GREEN, SPARROW);
        if (biome.is(NTBiomes.THAW_MEADOWS)) return pick(random, ROBIN, SPARROW, GOLDFINCH, BLUE, WHITE);
        if (biome.is(NTBiomes.SILVERBIRCH_TAIGA)) return pick(random, CHICKADEE, CHICKADEE, WHITE, CARDINAL, BLUE);
        if (biome.is(NTBiomes.BLACKWOOD_FOREST)) return pick(random, CHICKADEE, CHICKADEE, ROBIN, SPARROW, BLUE);
        if (biome.is(NTBiomes.LARCH_MUSKEG)) return pick(random, SPARROW, CHICKADEE, ROBIN, WHITE);
        if (biome.is(NTBiomes.COASTAL_CHAPARRAL)) return pick(random, BLUE, SPARROW, GOLDFINCH);
        if (biome.is(NTBiomes.KARST_JUNGLE)) return pick(random, GREEN, GREEN, ORIOLE, BLUE);
        if (biome.is(NTBiomes.FJORD_COAST)) return pick(random, WHITE, JUNCO, BLUE, CHICKADEE, WREN);
        if (biome.is(NTBiomes.MELTWATER_BASIN)) return pick(random, WHITE, JUNCO, JUNCO, BLUE, ROBIN);
        if (biome.is(NTBiomes.JOSHUA_TREE_MESA)) return pick(random, WREN, WREN, SPARROW, ORIOLE);
        if (biome.is(NTBiomes.CRANBERRY_BOG)) return pick(random, ROBIN, WREN, JUNCO, CHICKADEE, ORIOLE);

        if (biome.is(NTBiomes.MATORRAL_HILLS)) return pick(random, SPARROW, WREN, GOLDFINCH);
        if (biome.is(NTBiomes.PRAIRIE_SCRUB)) return pick(random, SPARROW, GOLDFINCH, WREN);
        if (biome.is(NTBiomes.MIOMBO_WOODLAND)) return pick(random, GREEN, ORIOLE, GOLDFINCH, WREN);
        if (biome.is(NTBiomes.SAHEL)) return pick(random, WREN, SPARROW, ORIOLE);
        if (biome.is(NTBiomes.AMBER_SANDS)) return pick(random, WREN, SPARROW);
        if (biome.is(NTBiomes.FUNGAL_REACH)) return pick(random, JUNCO, CHICKADEE, WHITE);
        if (biome.is(NTBiomes.APPALACHIAN_HIGHLANDS)) return pick(random, CARDINAL, BLUE, ROBIN, JUNCO);
        if (biome.is(NTBiomes.ADIRONDACK_HIGHLANDS)) return pick(random, JUNCO, CHICKADEE, WHITE, BLUE);
        if (biome.is(NTBiomes.MONSOON_FOREST)) return pick(random, GREEN, ORIOLE, CARDINAL);
        if (biome.is(NTBiomes.MORAINE_HILLS)) return pick(random, JUNCO, ROBIN, CHICKADEE);
        if (biome.is(NTBiomes.PIEDMONT)) return pick(random, CARDINAL, ROBIN, BLUE, GOLDFINCH);
        if (biome.is(NTBiomes.COASTAL_DUNES)) return pick(random, SPARROW, WREN, WHITE);
        if (biome.is(NTBiomes.TIDAL_FLATS)) return pick(random, WHITE, SPARROW, JUNCO);
        if (biome.is(NTBiomes.WILLOW_BOTTOMLAND)) return pick(random, ORIOLE, ROBIN, WREN, GREEN);
        if (biome.is(NTBiomes.ALDER_CARR)) return pick(random, WREN, CHICKADEE, ROBIN, JUNCO);
        if (biome.is(NTBiomes.SEAGRASS_SHELF)) return pick(random, WHITE, SPARROW);

        // --- Vanilla biomes ---
        if (biome.value().coldEnoughToSnow(pos)) return pick(random, CARDINAL, CHICKADEE, WHITE);
        if (biome.is(BiomeTags.IS_TAIGA)) return pick(random, CHICKADEE, BLUE, ROBIN);
        if (biome.is(BiomeTags.IS_JUNGLE)) return pick(random, GREEN, ORIOLE);
        if (biome.is(Biomes.FLOWER_FOREST) || biome.is(Biomes.MEADOW) || biome.is(Biomes.CHERRY_GROVE)) {
            return pick(random, GOLDFINCH, BLUE, ORIOLE, ROBIN);
        }
        if (biome.is(Biomes.PLAINS) || biome.is(Biomes.SUNFLOWER_PLAINS)) {
            return pick(random, SPARROW, GOLDFINCH, ROBIN);
        }
        if (biome.is(BiomeTags.IS_BADLANDS)) return pick(random, SPARROW, WREN, ORIOLE);
        if (biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP)) return pick(random, WREN, ORIOLE, GREEN);
        if (biome.is(BiomeTags.IS_BEACH) || biome.is(Biomes.STONY_SHORE)) return pick(random, WHITE, SPARROW, JUNCO);
        if (biome.is(BiomeTags.IS_MOUNTAIN) || biome.is(Biomes.WINDSWEPT_HILLS) || biome.is(Biomes.WINDSWEPT_FOREST)) return pick(random, JUNCO, CHICKADEE, BLUE);
        if (biome.is(BiomeTags.IS_SAVANNA) || biome.is(Biomes.DESERT)) return pick(random, SPARROW, WREN, ORIOLE);
        return random(random); // everywhere else, including most Novam Terram forests
    }

    private static SongbirdColor pick(RandomSource random, SongbirdColor... options) {
        return options[random.nextInt(options.length)];
    }
}
