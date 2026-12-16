package net.candyperfumeboy.novamterram.entities.custom.faun;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

import java.util.Locale;

/** The faun's coat colours. */
public enum FaunCoat {
    // New coats go at the END: the coat is synced by position.
    FOREST("faun"), AUTUMN("faun_autumn"), SNOW("faun_snow"), WHITE("faun_white"),
    DARK("faun_dark"), DUN("faun_dun"), SPOTTED("faun_spotted"), ASH("faun_ash");

    /** Edit data/novamterram/tags/worldgen/biome/autumn_faun_biomes.json to change where autumn coats appear. */
    private static final TagKey<Biome> AUTUMN_BIOMES = TagKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "autumn_faun_biomes"));

    private final ResourceLocation texture;
    private final ResourceLocation babyTexture;

    FaunCoat(String file) {
        this.texture = path(file);
        this.babyTexture = path(file + "_baby");
    }

    private static ResourceLocation path(String file) {
        return ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/" + file + ".png");
    }

    public ResourceLocation texture(boolean baby) {
        return baby ? this.babyTexture : this.texture;
    }

    public String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    /** Unknown or missing names (fauns from before coats existed) are forest brown. */
    public static FaunCoat byId(String id) {
        for (FaunCoat coat : values()) {
            if (coat.id().equals(id)) return coat;
        }
        return FOREST;
    }

    public static FaunCoat byIndex(int index) {
        return index >= 0 && index < values().length ? values()[index] : FOREST;
    }

    /** White is not tied to a biome; it is rolled separately as a rare spawn. */
    public static FaunCoat forBiome(Holder<Biome> biome, BlockPos pos) {
        return forBiome(biome, pos, RandomSource.create(pos.asLong()));
    }

    /** Dark coats in gloomy woods, dun in dry country, and the rest mix the forest brown with spotted and ash-grey coats. */
    public static FaunCoat forBiome(Holder<Biome> biome, BlockPos pos, RandomSource random) {
        if (biome.is(AUTUMN_BIOMES)) return random.nextInt(5) == 0 ? SPOTTED : AUTUMN;
        if (biome.value().coldEnoughToSnow(pos)) return random.nextInt(4) == 0 ? ASH : SNOW;
        if (biome.is(Biomes.DARK_FOREST) || biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP) || biome.is(Biomes.OLD_GROWTH_SPRUCE_TAIGA)
                || biome.is(Biomes.OLD_GROWTH_PINE_TAIGA)) {
            return random.nextInt(3) == 0 ? FOREST : DARK;
        }
        if (biome.is(BiomeTags.IS_SAVANNA) || biome.is(BiomeTags.IS_BADLANDS) || biome.is(Biomes.DESERT) || biome.is(Biomes.WINDSWEPT_SAVANNA)) {
            return random.nextInt(4) == 0 ? FOREST : DUN;
        }
        int roll = random.nextInt(10);
        return roll < 2 ? SPOTTED : roll < 3 ? ASH : roll < 4 ? DARK : FOREST;
    }
}
