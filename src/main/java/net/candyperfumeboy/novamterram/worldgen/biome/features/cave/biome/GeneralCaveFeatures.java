package net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome;

import net.minecraft.world.level.block.Blocks;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.GENERAL;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.own;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.COLUMN;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.HOODOO;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.SPIKE;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ceilingAir;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.floorAir;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.form;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.mix;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.underground;

/** General: the rest of the underground: a few plain stone formations in every overworld cave (added to all overworld biomes). */
public final class GeneralCaveFeatures {
    private GeneralCaveFeatures() {}

    public static void add() {
        own(GENERAL, "spires", form(SPIKE, mix(Blocks.STONE, 5, Blocks.ANDESITE, 1, Blocks.TUFF, 1), false, 3, 7, 1, 2), underground(floorAir(3)));
        own(GENERAL, "hangers", form(SPIKE, mix(Blocks.STONE, 5, Blocks.ANDESITE, 1, Blocks.TUFF, 1), true, 3, 8, 1, 2), underground(ceilingAir(3)));
        own(GENERAL, "pillars", form(COLUMN, mix(Blocks.STONE, 5, Blocks.ANDESITE, 1), false, 7, 13, 2, 3), underground(floorAir(1)));
        own(GENERAL, "hoodoos", form(HOODOO, mix(Blocks.STONE, 4, Blocks.ANDESITE, 1), false, 4, 7, 1, 2), underground(floorAir(1)));
    }
}
