package net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome;

import net.minecraft.core.Direction;
import net.minecraft.data.worldgen.features.CaveFeatures;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.ROOTMIRE;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.early;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.own;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.vanilla;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ARCH;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.COLUMN;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.CURTAIN;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.HOODOO;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.SPIKE;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ceilingAir;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.chamber;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.column;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.floorAir;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.form;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.grand;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.mix;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ore;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.vein;

/** Rootmire: a drowned root cave. A shallow mud pond, huge roots, hanging roots, azaleas and glow berries. */
public final class RootmireFeatures {
    private RootmireFeatures() {}

    public static void add() {
        BlockState water = Blocks.WATER.defaultBlockState();
        early(ROOTMIRE, "mire_hall", chamber(3, 6, 9, 5, 8, mix(Blocks.MUD, 5, Blocks.ROOTED_DIRT, 2, Blocks.PODZOL, 1),
                mix(Blocks.ROOTED_DIRT, 3, Blocks.MOSS_BLOCK, 2, Blocks.MUD, 1), mix(Blocks.MUD, 3, Blocks.ROOTED_DIRT, 2, Blocks.MUDDY_MANGROVE_ROOTS, 2),
                0.5F, water, 2, null), grand(4, -12, 40));
        early(ROOTMIRE, "chasm", chamber(2, 3, 4, 11, 13, mix(Blocks.MUD, 5, Blocks.ROOTED_DIRT, 2, Blocks.PODZOL, 1),
                mix(Blocks.ROOTED_DIRT, 3, Blocks.MOSS_BLOCK, 2, Blocks.MUD, 1), mix(Blocks.MUD, 3, Blocks.ROOTED_DIRT, 2, Blocks.MUDDY_MANGROVE_ROOTS, 2),
                0.5F, water, 2, null), grand(6, -12, 40));
        early(ROOTMIRE, "dome", chamber(1, 9, 11, 8, 10, mix(Blocks.MUD, 5, Blocks.ROOTED_DIRT, 2, Blocks.PODZOL, 1),
                mix(Blocks.ROOTED_DIRT, 3, Blocks.MOSS_BLOCK, 2, Blocks.MUD, 1), mix(Blocks.MUD, 3, Blocks.ROOTED_DIRT, 2, Blocks.MUDDY_MANGROVE_ROOTS, 2),
                0.5F, water, 2, null), grand(7, -12, 40));
        own(ROOTMIRE, "floor", patch(CaveSurface.FLOOR, mix(Blocks.MUD, 6, Blocks.ROOTED_DIRT, 3, Blocks.PODZOL, 2),
                mix(Blocks.BROWN_MUSHROOM, 3, Blocks.FERN, 2, Blocks.MOSS_CARPET, 2), 3, 6, 0.2F), floorAir(10));
        own(ROOTMIRE, "stilts", column(Blocks.MUDDY_MANGROVE_ROOTS, Direction.UP, 1, 3), floorAir(7));
        own(ROOTMIRE, "trunks", form(COLUMN, mix(Blocks.MUDDY_MANGROVE_ROOTS, 3, Blocks.MANGROVE_LOG, 2), false, 8, 14, 2, 3), floorAir(3));
        own(ROOTMIRE, "mounds", form(HOODOO, mix(Blocks.MUD, 4, Blocks.ROOTED_DIRT, 2), false, 4, 7, 2, 3), floorAir(3));
        own(ROOTMIRE, "taproots", form(SPIKE, mix(Blocks.ROOTED_DIRT, 4, Blocks.MUDDY_MANGROVE_ROOTS, 2), true, 5, 11, 1, 2), ceilingAir(8));
        own(ROOTMIRE, "mats", form(CURTAIN, mix(Blocks.ROOTED_DIRT, 3, Blocks.MOSS_BLOCK, 2), true, 4, 8, 1, 1), ceilingAir(3));
        own(ROOTMIRE, "roots", patch(CaveSurface.CEILING, mix(Blocks.ROOTED_DIRT, 3, Blocks.MOSS_BLOCK, 2), mix(Blocks.HANGING_ROOTS, 1), 3, 6, 0.3F), ceilingAir(12));
        vanilla(ROOTMIRE, "azalea", CaveFeatures.ROOTED_AZALEA_TREE, ceilingAir(3));
        vanilla(ROOTMIRE, "vines", CaveFeatures.CAVE_VINE, ceilingAir(8));
        own(ROOTMIRE, "fungus", patch(CaveSurface.FLOOR, mix(Blocks.PODZOL, 4, Blocks.MUD, 2), mix(Blocks.BROWN_MUSHROOM, 3, Blocks.RED_MUSHROOM, 3), 2, 4, 0.35F), floorAir(5));
        own(ROOTMIRE, "arches", form(ARCH, mix(Blocks.MUDDY_MANGROVE_ROOTS, 3, Blocks.MANGROVE_LOG, 2, Blocks.MUD, 1), false, 8, 14, 1, 1), floorAir(1));
        own(ROOTMIRE, "coal", vein(Blocks.COAL_ORE.defaultBlockState(), Blocks.DEEPSLATE_COAL_ORE.defaultBlockState(), 12), ore(4));
    }
}
