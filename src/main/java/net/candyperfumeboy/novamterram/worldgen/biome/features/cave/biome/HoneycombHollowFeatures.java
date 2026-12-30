package net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome;

import net.minecraft.data.worldgen.features.CaveFeatures;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.HONEYCOMB;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.early;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.own;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.vanilla;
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
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.patch;

/** Honeycomb Hollow: a meadow cave. Grass and flowers underfoot, honeycomb hives and honey drips overhead. */
public final class HoneycombHollowFeatures {
    private HoneycombHollowFeatures() {}

    public static void add() {
        early(HONEYCOMB, "meadow_hall", chamber(3, 7, 10, 5, 8, mix(Blocks.GRASS_BLOCK, 6, Blocks.MOSS_BLOCK, 2),
                mix(Blocks.HONEYCOMB_BLOCK, 3, Blocks.MOSS_BLOCK, 2), mix(Blocks.HONEYCOMB_BLOCK, 3, Blocks.MOSS_BLOCK, 2, Blocks.ROOTED_DIRT, 1),
                0.45F, null, 0, null), grand(4, -12, 40));
        early(HONEYCOMB, "chasm", chamber(2, 3, 4, 11, 13, mix(Blocks.GRASS_BLOCK, 6, Blocks.MOSS_BLOCK, 2),
                mix(Blocks.HONEYCOMB_BLOCK, 3, Blocks.MOSS_BLOCK, 2), mix(Blocks.HONEYCOMB_BLOCK, 3, Blocks.MOSS_BLOCK, 2, Blocks.ROOTED_DIRT, 1),
                0.45F, null, 0, null), grand(6, -12, 40));
        early(HONEYCOMB, "dome", chamber(1, 9, 11, 8, 10, mix(Blocks.GRASS_BLOCK, 6, Blocks.MOSS_BLOCK, 2),
                mix(Blocks.HONEYCOMB_BLOCK, 3, Blocks.MOSS_BLOCK, 2), mix(Blocks.HONEYCOMB_BLOCK, 3, Blocks.MOSS_BLOCK, 2, Blocks.ROOTED_DIRT, 1),
                0.45F, null, 0, null), grand(7, -12, 40));
        own(HONEYCOMB, "floor", patch(CaveSurface.FLOOR, mix(Blocks.GRASS_BLOCK, 5, Blocks.MOSS_BLOCK, 2),
                mix(Blocks.SHORT_GRASS, 4, Blocks.DANDELION, 2, Blocks.AZURE_BLUET, 2, Blocks.OXEYE_DAISY, 2, Blocks.ALLIUM, 1), 3, 6, 0.3F), floorAir(11));
        own(HONEYCOMB, "ceiling", patch(CaveSurface.CEILING, mix(Blocks.HONEYCOMB_BLOCK, 5, Blocks.MOSS_BLOCK, 2),
                mix(Blocks.OCHRE_FROGLIGHT, 2, Blocks.HANGING_ROOTS, 3, Blocks.BEE_NEST, 1), 3, 6, 0.1F), ceilingAir(9));
        own(HONEYCOMB, "combs", form(SPIKE, mix(Blocks.HONEYCOMB_BLOCK, 6, Blocks.HONEY_BLOCK, 1), false, 3, 8, 2, 2), floorAir(5));
        own(HONEYCOMB, "hives", form(HOODOO, mix(Blocks.HONEYCOMB_BLOCK, 4, Blocks.MOSS_BLOCK, 1), false, 4, 8, 2, 3), floorAir(3));
        own(HONEYCOMB, "pillars", form(COLUMN, mix(Blocks.HONEYCOMB_BLOCK, 4, Blocks.MOSS_BLOCK, 1), false, 8, 14, 2, 3), floorAir(3));
        own(HONEYCOMB, "drips", form(SPIKE, mix(Blocks.HONEYCOMB_BLOCK, 5, Blocks.HONEY_BLOCK, 1), true, 4, 10, 1, 2), ceilingAir(7));
        own(HONEYCOMB, "sheets", form(CURTAIN, mix(Blocks.HONEYCOMB_BLOCK, 4, Blocks.HONEY_BLOCK, 2), true, 4, 8, 1, 1), ceilingAir(3));
        vanilla(HONEYCOMB, "vines", CaveFeatures.CAVE_VINE, ceilingAir(6));
        vanilla(HONEYCOMB, "blossom", CaveFeatures.SPORE_BLOSSOM, ceilingAir(3));
        own(HONEYCOMB, "arches", form(ARCH, mix(Blocks.HONEYCOMB_BLOCK, 5, Blocks.MOSS_BLOCK, 1), false, 8, 14, 1, 2), floorAir(1));
        own(HONEYCOMB, "bridges", form(BRIDGE, mix(Blocks.HONEYCOMB_BLOCK, 5, Blocks.HONEY_BLOCK, 1), false, 8, 14, 1, 1), floorAir(1));
    }
}
