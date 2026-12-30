package net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.OSSUARY;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.early;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.own;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ARCH;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.CLUSTER;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.COLUMN;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.CURTAIN;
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

/** Ossuary: a charnel cave. Bone walls, rib curtains, skull heaps, cobwebs and fungus. */
public final class OssuaryFeatures {
    private OssuaryFeatures() {}

    public static void add() {
        early(OSSUARY, "charnel_hall", chamber(3, 6, 9, 5, 8, mix(Blocks.GRAVEL, 3, Blocks.COARSE_DIRT, 3, Blocks.BONE_BLOCK, 1),
                mix(Blocks.CALCITE, 3, Blocks.TUFF, 2, Blocks.BONE_BLOCK, 1), mix(Blocks.BONE_BLOCK, 3, Blocks.CALCITE, 2, Blocks.TUFF, 2, Blocks.COARSE_DIRT, 2),
                0.5F, null, 0, null), grand(4, -12, 40));
        early(OSSUARY, "chasm", chamber(2, 3, 4, 11, 13, mix(Blocks.GRAVEL, 3, Blocks.COARSE_DIRT, 3, Blocks.BONE_BLOCK, 1),
                mix(Blocks.CALCITE, 3, Blocks.TUFF, 2, Blocks.BONE_BLOCK, 1), mix(Blocks.BONE_BLOCK, 3, Blocks.CALCITE, 2, Blocks.TUFF, 2, Blocks.COARSE_DIRT, 2),
                0.5F, null, 0, null), grand(6, -12, 40));
        early(OSSUARY, "dome", chamber(1, 9, 11, 8, 10, mix(Blocks.GRAVEL, 3, Blocks.COARSE_DIRT, 3, Blocks.BONE_BLOCK, 1),
                mix(Blocks.CALCITE, 3, Blocks.TUFF, 2, Blocks.BONE_BLOCK, 1), mix(Blocks.BONE_BLOCK, 3, Blocks.CALCITE, 2, Blocks.TUFF, 2, Blocks.COARSE_DIRT, 2),
                0.5F, null, 0, null), grand(7, -12, 40));
        own(OSSUARY, "floor", patch(CaveSurface.FLOOR, mix(Blocks.COARSE_DIRT, 4, Blocks.GRAVEL, 2, Blocks.BONE_BLOCK, 1),
                mix(Blocks.SKELETON_SKULL, 1, Blocks.DEAD_BUSH, 2, Blocks.BROWN_MUSHROOM, 2, Blocks.COBWEB, 1), 3, 5, 0.12F), floorAir(9));
        own(OSSUARY, "spurs", form(SPIKE, mix(Blocks.BONE_BLOCK, 5, Blocks.CALCITE, 1), false, 4, 10, 1, 2), floorAir(7));
        own(OSSUARY, "heaps", form(CLUSTER, mix(Blocks.BONE_BLOCK, 4, Blocks.CALCITE, 2), false, 3, 6, 2, 2), floorAir(4));
        own(OSSUARY, "ribs", form(CURTAIN, mix(Blocks.BONE_BLOCK, 5, Blocks.CALCITE, 1), true, 4, 9, 1, 1), ceilingAir(4));
        own(OSSUARY, "pillars", form(COLUMN, mix(Blocks.BONE_BLOCK, 4, Blocks.CALCITE, 2, Blocks.TUFF, 1), false, 8, 14, 2, 3), floorAir(3));
        own(OSSUARY, "hangers", form(SPIKE, mix(Blocks.CALCITE, 4, Blocks.BONE_BLOCK, 2), true, 4, 10, 2, 2), ceilingAir(6));
        own(OSSUARY, "webs", patch(CaveSurface.CEILING, mix(Blocks.COARSE_DIRT, 1), mix(Blocks.COBWEB, 1), 3, 5, 0.18F), ceilingAir(9));
        own(OSSUARY, "fungus", patch(CaveSurface.FLOOR, mix(Blocks.COARSE_DIRT, 3, Blocks.PODZOL, 2), mix(Blocks.BROWN_MUSHROOM, 3, Blocks.RED_MUSHROOM, 2), 2, 4, 0.3F), floorAir(4));
        own(OSSUARY, "arches", form(ARCH, mix(Blocks.BONE_BLOCK, 4, Blocks.CALCITE, 2), false, 8, 14, 1, 1), floorAir(1));
        own(OSSUARY, "coal", vein(Blocks.COAL_ORE.defaultBlockState(), Blocks.DEEPSLATE_COAL_ORE.defaultBlockState(), 14), ore(5));
        own(OSSUARY, "iron", vein(Blocks.IRON_ORE.defaultBlockState(), Blocks.DEEPSLATE_IRON_ORE.defaultBlockState(), 10), ore(4));
    }
}
