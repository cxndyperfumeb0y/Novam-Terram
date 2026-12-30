package net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome;

import net.minecraft.data.worldgen.features.CaveFeatures;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.GLACIAL;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.early;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.own;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.vanilla;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ARCH;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.BRIDGE;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.COLUMN;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.CURTAIN;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.LEAN;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.NOTHING;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.SPIKE;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ceilingAir;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.chamber;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.floorAir;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.floorBlock;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.form;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.grand;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.mix;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ore;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.pool;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.spread;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.spring;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.springs;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.vein;

/** Glacial Cavern: a frozen hall. A lake under ice, ice spires and icicles, powder snow pits. */
public final class GlacialCavernFeatures {
    private GlacialCavernFeatures() {}

    public static void add() {
        BlockState water = Blocks.WATER.defaultBlockState();
        early(GLACIAL, "ice_hall", chamber(3, 6, 10, 5, 8, mix(Blocks.PACKED_ICE, 4, Blocks.SNOW_BLOCK, 3, Blocks.BLUE_ICE, 1),
                mix(Blocks.PACKED_ICE, 3, Blocks.BLUE_ICE, 2, Blocks.SNOW_BLOCK, 1), mix(Blocks.PACKED_ICE, 3, Blocks.BLUE_ICE, 2, Blocks.SNOW_BLOCK, 2),
                0.55F, water, 4, Blocks.ICE.defaultBlockState()), grand(4, -12, 40));
        early(GLACIAL, "chasm", chamber(2, 3, 4, 11, 13, mix(Blocks.PACKED_ICE, 4, Blocks.SNOW_BLOCK, 3, Blocks.BLUE_ICE, 1),
                mix(Blocks.PACKED_ICE, 3, Blocks.BLUE_ICE, 2, Blocks.SNOW_BLOCK, 1), mix(Blocks.PACKED_ICE, 3, Blocks.BLUE_ICE, 2, Blocks.SNOW_BLOCK, 2),
                0.55F, water, 4, Blocks.ICE.defaultBlockState()), grand(6, -12, 40));
        early(GLACIAL, "dome", chamber(1, 9, 11, 8, 10, mix(Blocks.PACKED_ICE, 4, Blocks.SNOW_BLOCK, 3, Blocks.BLUE_ICE, 1),
                mix(Blocks.PACKED_ICE, 3, Blocks.BLUE_ICE, 2, Blocks.SNOW_BLOCK, 1), mix(Blocks.PACKED_ICE, 3, Blocks.BLUE_ICE, 2, Blocks.SNOW_BLOCK, 2),
                0.55F, water, 4, Blocks.ICE.defaultBlockState()), grand(7, -12, 40));
        own(GLACIAL, "floor", patch(CaveSurface.FLOOR, mix(Blocks.SNOW_BLOCK, 5, Blocks.PACKED_ICE, 3, Blocks.BLUE_ICE, 1), NOTHING, 3, 6, 0.0F), floorAir(9));
        own(GLACIAL, "ceiling", patch(CaveSurface.CEILING, mix(Blocks.PACKED_ICE, 3, Blocks.BLUE_ICE, 1), NOTHING, 3, 5, 0.0F), ceilingAir(7));
        own(GLACIAL, "spires", form(SPIKE, mix(Blocks.PACKED_ICE, 4, Blocks.BLUE_ICE, 2), false, 6, 14, 2, 3), floorAir(6));
        own(GLACIAL, "leaners", form(LEAN, mix(Blocks.PACKED_ICE, 4, Blocks.BLUE_ICE, 1), false, 6, 10, 2, 2), floorAir(3));
        own(GLACIAL, "icicles", form(SPIKE, mix(Blocks.PACKED_ICE, 4, Blocks.BLUE_ICE, 1), true, 5, 14, 2, 3), ceilingAir(9));
        own(GLACIAL, "pillars", form(COLUMN, mix(Blocks.PACKED_ICE, 4, Blocks.BLUE_ICE, 2), false, 8, 14, 2, 3), floorAir(3));
        own(GLACIAL, "falls", form(CURTAIN, mix(Blocks.PACKED_ICE, 3, Blocks.BLUE_ICE, 1), true, 5, 11, 1, 1), ceilingAir(3));
        own(GLACIAL, "powder", pool(Blocks.POWDER_SNOW.defaultBlockState(), 2, 3), floorBlock(2));
        vanilla(GLACIAL, "lichen", CaveFeatures.GLOW_LICHEN, spread(8));
        own(GLACIAL, "meltwater", spring(water), springs(6, -12, 40));
        own(GLACIAL, "arches", form(ARCH, mix(Blocks.PACKED_ICE, 4, Blocks.BLUE_ICE, 2), false, 8, 14, 1, 2), floorAir(1));
        own(GLACIAL, "bridges", form(BRIDGE, mix(Blocks.PACKED_ICE, 4, Blocks.BLUE_ICE, 1), false, 8, 14, 1, 1), floorAir(1));
        own(GLACIAL, "lapis", vein(Blocks.LAPIS_ORE.defaultBlockState(), Blocks.DEEPSLATE_LAPIS_ORE.defaultBlockState(), 6), ore(3));
        own(GLACIAL, "iron", vein(Blocks.IRON_ORE.defaultBlockState(), Blocks.DEEPSLATE_IRON_ORE.defaultBlockState(), 10), ore(4));
    }
}
