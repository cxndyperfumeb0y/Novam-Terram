package net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.DUSTVAULT;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.early;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.own;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ARCH;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.BRIDGE;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.COLUMN;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.CURTAIN;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.HOODOO;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.SPIKE;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ceilingAir;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.chamber;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.floorAir;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.form;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.grand;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.mix;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ore;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.vein;

/** Dustvault: a buried desert. Dunes with cacti, banded sandstone walls, hoodoos and ragged cliffs. */
public final class DustvaultFeatures {
    private DustvaultFeatures() {}

    public static void add() {
        early(DUSTVAULT, "dune_hall", chamber(3, 7, 10, 5, 8, mix(Blocks.SAND, 6, Blocks.SANDSTONE, 2, Blocks.SMOOTH_SANDSTONE, 1),
                mix(Blocks.SANDSTONE, 4, Blocks.CUT_SANDSTONE, 2, Blocks.ORANGE_TERRACOTTA, 1),
                mix(Blocks.SANDSTONE, 4, Blocks.RED_SANDSTONE, 2, Blocks.ORANGE_TERRACOTTA, 2, Blocks.YELLOW_TERRACOTTA, 1, Blocks.WHITE_TERRACOTTA, 1, Blocks.TERRACOTTA, 1),
                0.7F, null, 0, null), grand(4, -12, 40));
        early(DUSTVAULT, "chasm", chamber(2, 3, 4, 11, 13, mix(Blocks.SAND, 6, Blocks.SANDSTONE, 2, Blocks.SMOOTH_SANDSTONE, 1),
                mix(Blocks.SANDSTONE, 4, Blocks.CUT_SANDSTONE, 2, Blocks.ORANGE_TERRACOTTA, 1),
                mix(Blocks.SANDSTONE, 4, Blocks.RED_SANDSTONE, 2, Blocks.ORANGE_TERRACOTTA, 2, Blocks.YELLOW_TERRACOTTA, 1, Blocks.WHITE_TERRACOTTA, 1, Blocks.TERRACOTTA, 1),
                0.7F, null, 0, null), grand(6, -12, 40));
        early(DUSTVAULT, "dome", chamber(1, 9, 11, 8, 10, mix(Blocks.SAND, 6, Blocks.SANDSTONE, 2, Blocks.SMOOTH_SANDSTONE, 1),
                mix(Blocks.SANDSTONE, 4, Blocks.CUT_SANDSTONE, 2, Blocks.ORANGE_TERRACOTTA, 1),
                mix(Blocks.SANDSTONE, 4, Blocks.RED_SANDSTONE, 2, Blocks.ORANGE_TERRACOTTA, 2, Blocks.YELLOW_TERRACOTTA, 1, Blocks.WHITE_TERRACOTTA, 1, Blocks.TERRACOTTA, 1),
                0.7F, null, 0, null), grand(7, -12, 40));
        own(DUSTVAULT, "floor", patch(CaveSurface.FLOOR, mix(Blocks.SAND, 6, Blocks.SANDSTONE, 2, Blocks.SMOOTH_SANDSTONE, 1),
                mix(Blocks.DEAD_BUSH, 2, Blocks.CACTUS, 1), 3, 6, 0.1F), floorAir(10));
        own(DUSTVAULT, "red_floor", patch(CaveSurface.FLOOR, mix(Blocks.RED_SAND, 5, Blocks.RED_SANDSTONE, 2), mix(Blocks.DEAD_BUSH, 1), 2, 4, 0.06F), floorAir(4));
        own(DUSTVAULT, "hoodoos", form(HOODOO, mix(Blocks.SANDSTONE, 5, Blocks.CUT_SANDSTONE, 1), false, 7, 11, 2, 3), floorAir(5));
        own(DUSTVAULT, "red_hoodoos", form(HOODOO, mix(Blocks.RED_SANDSTONE, 4, Blocks.ORANGE_TERRACOTTA, 2), false, 5, 8, 2, 3), floorAir(3));
        own(DUSTVAULT, "pillars", form(COLUMN, mix(Blocks.SANDSTONE, 4, Blocks.CUT_SANDSTONE, 1), false, 8, 14, 3, 4), floorAir(3));
        own(DUSTVAULT, "spires", form(SPIKE, mix(Blocks.SANDSTONE, 5, Blocks.SMOOTH_SANDSTONE, 1), false, 4, 8, 2, 3), floorAir(5));
        own(DUSTVAULT, "hangers", form(SPIKE, mix(Blocks.SANDSTONE, 5, Blocks.CUT_SANDSTONE, 1), true, 4, 9, 2, 3), ceilingAir(6));
        own(DUSTVAULT, "cliffs", form(CURTAIN, mix(Blocks.SANDSTONE, 4, Blocks.RED_SANDSTONE, 1), true, 4, 8, 1, 1), ceilingAir(3));
        own(DUSTVAULT, "bands", vein(Blocks.ORANGE_TERRACOTTA.defaultBlockState(), Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 14), ore(6));
        own(DUSTVAULT, "arches", form(ARCH, mix(Blocks.SANDSTONE, 4, Blocks.RED_SANDSTONE, 2, Blocks.CUT_SANDSTONE, 1), false, 8, 14, 1, 2), floorAir(1));
        own(DUSTVAULT, "bridges", form(BRIDGE, mix(Blocks.SANDSTONE, 5, Blocks.CUT_SANDSTONE, 1), false, 8, 14, 1, 1), floorAir(1));
        own(DUSTVAULT, "gold", vein(Blocks.GOLD_ORE.defaultBlockState(), Blocks.DEEPSLATE_GOLD_ORE.defaultBlockState(), 8), ore(3));
        own(DUSTVAULT, "copper", vein(Blocks.COPPER_ORE.defaultBlockState(), Blocks.DEEPSLATE_COPPER_ORE.defaultBlockState(), 10), ore(3));
    }
}
