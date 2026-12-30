package net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.data.worldgen.features.CaveFeatures;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.SLATE;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.early;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.own;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.vanilla;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ARCH;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.BRIDGE;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.CLUSTER;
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
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.scatter;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.spread;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.vein;

/** Slate Galleries: a mine of living rock. Walls shot through with ore, slate and gneiss stacks, tuff pillars. */
public final class SlateGalleriesFeatures {
    private SlateGalleriesFeatures() {}

    public static void add() {
        Block slate = NTBlocks.SLATE.rock.get(), gneiss = NTBlocks.GNEISS.rock.get();
        early(SLATE, "gallery", chamber(3, 6, 9, 5, 8, mix(slate, 4, gneiss, 3, Blocks.TUFF, 1), mix(slate, 4, gneiss, 3),
                mix(slate, 6, gneiss, 4, Blocks.DEEPSLATE_IRON_ORE, 2, Blocks.DEEPSLATE_COPPER_ORE, 2, Blocks.DEEPSLATE_COAL_ORE, 2,
                        Blocks.DEEPSLATE_GOLD_ORE, 1, Blocks.DEEPSLATE_LAPIS_ORE, 1, Blocks.DEEPSLATE_REDSTONE_ORE, 1),
                0.2F, null, 0, null), grand(4, -58, -6));
        early(SLATE, "chasm", chamber(2, 3, 4, 11, 13, mix(slate, 4, gneiss, 3, Blocks.TUFF, 1), mix(slate, 4, gneiss, 3),
                mix(slate, 6, gneiss, 4, Blocks.DEEPSLATE_IRON_ORE, 2, Blocks.DEEPSLATE_COPPER_ORE, 2, Blocks.DEEPSLATE_COAL_ORE, 2,
                        Blocks.DEEPSLATE_GOLD_ORE, 1, Blocks.DEEPSLATE_LAPIS_ORE, 1, Blocks.DEEPSLATE_REDSTONE_ORE, 1),
                0.2F, null, 0, null), grand(6, -58, -6));
        early(SLATE, "dome", chamber(1, 9, 11, 8, 10, mix(slate, 4, gneiss, 3, Blocks.TUFF, 1), mix(slate, 4, gneiss, 3),
                mix(slate, 6, gneiss, 4, Blocks.DEEPSLATE_IRON_ORE, 2, Blocks.DEEPSLATE_COPPER_ORE, 2, Blocks.DEEPSLATE_COAL_ORE, 2,
                        Blocks.DEEPSLATE_GOLD_ORE, 1, Blocks.DEEPSLATE_LAPIS_ORE, 1, Blocks.DEEPSLATE_REDSTONE_ORE, 1),
                0.2F, null, 0, null), grand(7, -58, -6));
        own(SLATE, "iron", vein(Blocks.IRON_ORE.defaultBlockState(), Blocks.DEEPSLATE_IRON_ORE.defaultBlockState(), 14), ore(10));
        own(SLATE, "copper", vein(Blocks.COPPER_ORE.defaultBlockState(), Blocks.DEEPSLATE_COPPER_ORE.defaultBlockState(), 12), ore(8));
        own(SLATE, "lapis", vein(Blocks.LAPIS_ORE.defaultBlockState(), Blocks.DEEPSLATE_LAPIS_ORE.defaultBlockState(), 6), ore(4));
        own(SLATE, "spires", form(SPIKE, mix(slate, 5, gneiss, 2, Blocks.TUFF, 1), false, 5, 12, 2, 3), floorAir(6));
        own(SLATE, "hangers", form(SPIKE, mix(slate, 5, gneiss, 2, Blocks.TUFF, 1), true, 5, 12, 2, 3), ceilingAir(6));
        own(SLATE, "pillars", form(COLUMN, mix(slate, 4, gneiss, 3), false, 8, 14, 3, 4), floorAir(3));
        own(SLATE, "stacks", form(HOODOO, mix(gneiss, 4, slate, 3), false, 6, 10, 2, 3), floorAir(3));
        own(SLATE, "sheets", form(CURTAIN, mix(slate, 4, gneiss, 1), true, 5, 9, 1, 1), ceilingAir(3));
        own(SLATE, "heaps", form(CLUSTER, mix(slate, 3, gneiss, 3, Blocks.TUFF, 1), false, 3, 6, 2, 3), floorAir(2));
        own(SLATE, "raw", scatter(6, 6, mix(Blocks.RAW_IRON_BLOCK, 3, Blocks.RAW_COPPER_BLOCK, 3, Blocks.RAW_GOLD_BLOCK, 1)), floorAir(1));
        vanilla(SLATE, "lichen", CaveFeatures.GLOW_LICHEN, spread(12));
        own(SLATE, "arches", form(ARCH, mix(slate, 4, gneiss, 3), false, 8, 14, 1, 2), floorAir(1));
        own(SLATE, "bridges", form(BRIDGE, mix(slate, 4, gneiss, 3), false, 8, 14, 1, 1), floorAir(1));
        own(SLATE, "coal", vein(Blocks.COAL_ORE.defaultBlockState(), Blocks.DEEPSLATE_COAL_ORE.defaultBlockState(), 14), ore(6));
        own(SLATE, "gold", vein(Blocks.GOLD_ORE.defaultBlockState(), Blocks.DEEPSLATE_GOLD_ORE.defaultBlockState(), 8), ore(3));
        own(SLATE, "redstone", vein(Blocks.REDSTONE_ORE.defaultBlockState(), Blocks.DEEPSLATE_REDSTONE_ORE.defaultBlockState(), 8), ore(4));
    }
}
