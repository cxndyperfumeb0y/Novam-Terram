package net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome;

import net.minecraft.data.worldgen.features.CaveFeatures;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.FLOODED;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.early;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.own;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.vanilla;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ARCH;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.BRIDGE;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.COLUMN;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.CURTAIN;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.SPIKE;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.basin;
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

/** Flooded Grotto: a deep lake grotto. Clay shores, flowstone curtains, stalagmites and columns beside the water. */
public final class FloodedGrottoFeatures {
    private FloodedGrottoFeatures() {}

    public static void add() {
        BlockState water = Blocks.WATER.defaultBlockState();
        early(FLOODED, "lake_hall", chamber(3, 6, 9, 6, 9, mix(Blocks.CLAY, 5, Blocks.GRAVEL, 2, Blocks.MOSS_BLOCK, 1),
                mix(Blocks.DRIPSTONE_BLOCK, 3, Blocks.CALCITE, 2, Blocks.MOSS_BLOCK, 1), mix(Blocks.DRIPSTONE_BLOCK, 3, Blocks.CALCITE, 2, Blocks.CLAY, 1, Blocks.MOSS_BLOCK, 1),
                0.4F, water, 5, null), grand(4, -12, 40));
        early(FLOODED, "chasm", chamber(2, 3, 4, 11, 13, mix(Blocks.CLAY, 5, Blocks.GRAVEL, 2, Blocks.MOSS_BLOCK, 1),
                mix(Blocks.DRIPSTONE_BLOCK, 3, Blocks.CALCITE, 2, Blocks.MOSS_BLOCK, 1), mix(Blocks.DRIPSTONE_BLOCK, 3, Blocks.CALCITE, 2, Blocks.CLAY, 1, Blocks.MOSS_BLOCK, 1),
                0.4F, water, 5, null), grand(6, -12, 40));
        early(FLOODED, "dome", chamber(1, 9, 11, 8, 10, mix(Blocks.CLAY, 5, Blocks.GRAVEL, 2, Blocks.MOSS_BLOCK, 1),
                mix(Blocks.DRIPSTONE_BLOCK, 3, Blocks.CALCITE, 2, Blocks.MOSS_BLOCK, 1), mix(Blocks.DRIPSTONE_BLOCK, 3, Blocks.CALCITE, 2, Blocks.CLAY, 1, Blocks.MOSS_BLOCK, 1),
                0.4F, water, 5, null), grand(7, -12, 40));
        own(FLOODED, "basin", basin(mix(Blocks.CLAY, 6, Blocks.GRAVEL, 2), 4, 7), floorAir(10));
        own(FLOODED, "pool", pool(water, 3, 5), floorBlock(4));
        own(FLOODED, "moss", patch(CaveSurface.CEILING, mix(Blocks.MOSS_BLOCK, 1), mix(Blocks.HANGING_ROOTS, 1), 3, 5, 0.15F), ceilingAir(7));
        own(FLOODED, "stalagmites", form(SPIKE, mix(Blocks.DRIPSTONE_BLOCK, 4, Blocks.CALCITE, 2), false, 3, 9, 1, 2), floorAir(7));
        own(FLOODED, "stalactites", form(SPIKE, mix(Blocks.DRIPSTONE_BLOCK, 4, Blocks.CALCITE, 2), true, 4, 12, 1, 2), ceilingAir(9));
        own(FLOODED, "columns", form(COLUMN, mix(Blocks.DRIPSTONE_BLOCK, 4, Blocks.CALCITE, 2), false, 8, 14, 2, 3), floorAir(3));
        own(FLOODED, "flowstone", form(CURTAIN, mix(Blocks.CALCITE, 3, Blocks.DRIPSTONE_BLOCK, 2), true, 4, 9, 1, 1), ceilingAir(3));
        vanilla(FLOODED, "dripstone", CaveFeatures.DRIPSTONE_CLUSTER, spread(8));
        vanilla(FLOODED, "lichen", CaveFeatures.GLOW_LICHEN, spread(14));
        own(FLOODED, "waterfalls", spring(water), springs(12, -12, 40));
        own(FLOODED, "arches", form(ARCH, mix(Blocks.DRIPSTONE_BLOCK, 4, Blocks.CALCITE, 2), false, 8, 14, 1, 2), floorAir(1));
        own(FLOODED, "bridges", form(BRIDGE, mix(Blocks.DRIPSTONE_BLOCK, 4, Blocks.CALCITE, 2), false, 8, 14, 1, 1), floorAir(1));
        own(FLOODED, "copper", vein(Blocks.COPPER_ORE.defaultBlockState(), Blocks.DEEPSLATE_COPPER_ORE.defaultBlockState(), 10), ore(3));
    }
}
