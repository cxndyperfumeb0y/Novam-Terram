package net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.EMBER;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.early;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.own;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ARCH;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.BRIDGE;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.CLUSTER;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.COLUMN;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.HOODOO;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.NOTHING;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.SPIKE;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ceilingAir;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.chamber;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.column;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.floorAir;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.floorBlock;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.form;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.grand;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.mix;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ore;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.pool;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.spring;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.springs;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.vein;

/** Ember Caverns: a lava hall. Lava lakes, basalt spires laced with glowing emberstone, glowstone in the roof. */
public final class EmberCavernsFeatures {
    private EmberCavernsFeatures() {}

    public static void add() {
        Block ember = NTBlocks.EMBERSTONE.get();
        BlockState lava = Blocks.LAVA.defaultBlockState();
        early(EMBER, "furnace", chamber(3, 6, 9, 5, 8, mix(Blocks.BASALT, 5, Blocks.BLACKSTONE, 2, ember, 2, Blocks.MAGMA_BLOCK, 1),
                mix(Blocks.SMOOTH_BASALT, 3, Blocks.BLACKSTONE, 2, ember, 1), mix(Blocks.BASALT, 3, Blocks.BLACKSTONE, 2, ember, 2, Blocks.MAGMA_BLOCK, 1),
                0.55F, lava, 3, null), grand(4, -58, -6));
        early(EMBER, "chasm", chamber(2, 3, 4, 11, 13, mix(Blocks.BASALT, 5, Blocks.BLACKSTONE, 2, ember, 2, Blocks.MAGMA_BLOCK, 1),
                mix(Blocks.SMOOTH_BASALT, 3, Blocks.BLACKSTONE, 2, ember, 1), mix(Blocks.BASALT, 3, Blocks.BLACKSTONE, 2, ember, 2, Blocks.MAGMA_BLOCK, 1),
                0.55F, lava, 3, null), grand(6, -58, -6));
        early(EMBER, "dome", chamber(1, 9, 11, 8, 10, mix(Blocks.BASALT, 5, Blocks.BLACKSTONE, 2, ember, 2, Blocks.MAGMA_BLOCK, 1),
                mix(Blocks.SMOOTH_BASALT, 3, Blocks.BLACKSTONE, 2, ember, 1), mix(Blocks.BASALT, 3, Blocks.BLACKSTONE, 2, ember, 2, Blocks.MAGMA_BLOCK, 1),
                0.55F, lava, 3, null), grand(7, -58, -6));
        own(EMBER, "lava", pool(lava, 2, 3), floorBlock(3));
        own(EMBER, "magma", vein(Blocks.MAGMA_BLOCK.defaultBlockState(), Blocks.MAGMA_BLOCK.defaultBlockState(), 10), ore(8));
        own(EMBER, "embers", vein(ember.defaultBlockState(), ember.defaultBlockState(), 12), ore(8));
        own(EMBER, "floor", patch(CaveSurface.FLOOR, mix(Blocks.BASALT, 5, Blocks.BLACKSTONE, 2, Blocks.MAGMA_BLOCK, 1, ember, 2), NOTHING, 3, 6, 0.0F), floorAir(10));
        own(EMBER, "spires", form(SPIKE, mix(Blocks.BASALT, 6, ember, 2, Blocks.BLACKSTONE, 1), false, 7, 15, 2, 4), floorAir(6));
        own(EMBER, "pillars", form(COLUMN, mix(Blocks.BASALT, 5, ember, 2), false, 8, 14, 3, 4), floorAir(3));
        own(EMBER, "hangers", form(SPIKE, mix(Blocks.BASALT, 6, ember, 2), true, 5, 12, 2, 3), ceilingAir(6));
        own(EMBER, "clusters", form(CLUSTER, mix(Blocks.BLACKSTONE, 3, Blocks.BASALT, 3, ember, 2), false, 3, 7, 2, 3), floorAir(2));
        own(EMBER, "balanced", form(HOODOO, mix(Blocks.BLACKSTONE, 4, Blocks.BASALT, 2), false, 6, 9, 2, 3), floorAir(2));
        own(EMBER, "glow", column(Blocks.GLOWSTONE, Direction.DOWN, 1, 3), ceilingAir(5));
        own(EMBER, "arches", form(ARCH, mix(Blocks.BASALT, 5, ember, 1, Blocks.BLACKSTONE, 2), false, 8, 14, 1, 2), floorAir(1));
        own(EMBER, "bridges", form(BRIDGE, mix(Blocks.BASALT, 5, Blocks.BLACKSTONE, 2), false, 8, 14, 1, 1), floorAir(1));
        own(EMBER, "lavafalls", spring(lava), springs(8, -58, -6));
        own(EMBER, "coal", vein(Blocks.COAL_ORE.defaultBlockState(), Blocks.DEEPSLATE_COAL_ORE.defaultBlockState(), 14), ore(8));
        own(EMBER, "gold", vein(Blocks.GOLD_ORE.defaultBlockState(), Blocks.DEEPSLATE_GOLD_ORE.defaultBlockState(), 8), ore(3));
    }
}
