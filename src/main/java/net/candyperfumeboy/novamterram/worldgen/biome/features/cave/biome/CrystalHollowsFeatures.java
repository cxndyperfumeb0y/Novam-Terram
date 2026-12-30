package net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome;

import net.minecraft.core.Direction;
import net.minecraft.data.worldgen.features.CaveFeatures;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.CRYSTAL;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.early;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.own;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.vanilla;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ARCH;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.BRIDGE;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.CLUSTER;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.COLUMN;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.CURTAIN;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.LEAN;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.SPIKE;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ceilingAir;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.chamber;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.cluster;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.floorAir;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.form;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.grand;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.mix;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.ore;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.rare;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.spread;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.vein;

/** Crystal Hollows: a cathedral of amethyst. Walls of budding amethyst grow clusters, spears and chandeliers of crystal fill the hall. */
public final class CrystalHollowsFeatures {
    private CrystalHollowsFeatures() {}

    public static void add() {
        early(CRYSTAL, "cathedral", chamber(3, 6, 9, 5, 8, mix(Blocks.CALCITE, 5, Blocks.SMOOTH_BASALT, 2, Blocks.TUFF, 2),
                mix(Blocks.CALCITE, 4, Blocks.AMETHYST_BLOCK, 2), mix(Blocks.AMETHYST_BLOCK, 4, Blocks.CALCITE, 3, Blocks.BUDDING_AMETHYST, 1, Blocks.SMOOTH_BASALT, 1),
                0.5F, null, 0, null), grand(4, -58, -6));
        early(CRYSTAL, "chasm", chamber(2, 3, 4, 11, 13, mix(Blocks.CALCITE, 5, Blocks.SMOOTH_BASALT, 2, Blocks.TUFF, 2),
                mix(Blocks.CALCITE, 4, Blocks.AMETHYST_BLOCK, 2), mix(Blocks.AMETHYST_BLOCK, 4, Blocks.CALCITE, 3, Blocks.BUDDING_AMETHYST, 1, Blocks.SMOOTH_BASALT, 1),
                0.5F, null, 0, null), grand(6, -58, -6));
        early(CRYSTAL, "dome", chamber(1, 9, 11, 8, 10, mix(Blocks.CALCITE, 5, Blocks.SMOOTH_BASALT, 2, Blocks.TUFF, 2),
                mix(Blocks.CALCITE, 4, Blocks.AMETHYST_BLOCK, 2), mix(Blocks.AMETHYST_BLOCK, 4, Blocks.CALCITE, 3, Blocks.BUDDING_AMETHYST, 1, Blocks.SMOOTH_BASALT, 1),
                0.5F, null, 0, null), grand(7, -58, -6));
        vanilla(CRYSTAL, "geode", CaveFeatures.AMETHYST_GEODE, rare(3));
        own(CRYSTAL, "floor", patch(CaveSurface.FLOOR, mix(Blocks.CALCITE, 5, Blocks.SMOOTH_BASALT, 2, Blocks.TUFF, 2),
                mix(cluster(Blocks.AMETHYST_CLUSTER, Direction.UP), 3, cluster(Blocks.LARGE_AMETHYST_BUD, Direction.UP), 3,
                        cluster(Blocks.MEDIUM_AMETHYST_BUD, Direction.UP), 4, cluster(Blocks.SMALL_AMETHYST_BUD, Direction.UP), 4), 3, 5, 0.25F), floorAir(8));
        own(CRYSTAL, "ceiling", patch(CaveSurface.CEILING, mix(Blocks.CALCITE, 4, Blocks.AMETHYST_BLOCK, 2),
                mix(cluster(Blocks.AMETHYST_CLUSTER, Direction.DOWN), 3, cluster(Blocks.LARGE_AMETHYST_BUD, Direction.DOWN), 3,
                        cluster(Blocks.MEDIUM_AMETHYST_BUD, Direction.DOWN), 4, cluster(Blocks.SMALL_AMETHYST_BUD, Direction.DOWN), 4), 3, 5, 0.2F), ceilingAir(7));
        own(CRYSTAL, "spears", form(SPIKE, mix(Blocks.AMETHYST_BLOCK, 5, Blocks.CALCITE, 2), false, 12, 20, 3, 4), floorAir(2));
        own(CRYSTAL, "spires", form(SPIKE, mix(Blocks.CALCITE, 7, Blocks.AMETHYST_BLOCK, 1), false, 5, 11, 2, 3), floorAir(5));
        own(CRYSTAL, "leaners", form(LEAN, mix(Blocks.CALCITE, 5, Blocks.SMOOTH_QUARTZ, 2), false, 6, 10, 2, 2), floorAir(3));
        own(CRYSTAL, "obelisks", form(COLUMN, mix(Blocks.CALCITE, 6, Blocks.AMETHYST_BLOCK, 1), false, 8, 14, 3, 4), floorAir(3));
        own(CRYSTAL, "chandeliers", form(SPIKE, mix(Blocks.AMETHYST_BLOCK, 4, Blocks.CALCITE, 2), true, 8, 14, 3, 3), ceilingAir(3));
        own(CRYSTAL, "hangers", form(SPIKE, mix(Blocks.CALCITE, 7, Blocks.AMETHYST_BLOCK, 1), true, 5, 10, 2, 3), ceilingAir(6));
        own(CRYSTAL, "curtains", form(CURTAIN, mix(Blocks.CALCITE, 5, Blocks.TUFF, 1), true, 5, 9, 1, 1), ceilingAir(2));
        own(CRYSTAL, "clusters", form(CLUSTER, mix(Blocks.AMETHYST_BLOCK, 2, Blocks.CALCITE, 3), false, 3, 6, 2, 2), floorAir(2));
        vanilla(CRYSTAL, "lichen", CaveFeatures.GLOW_LICHEN, spread(16));
        own(CRYSTAL, "arches", form(ARCH, mix(Blocks.CALCITE, 6, Blocks.AMETHYST_BLOCK, 1), false, 8, 14, 1, 2), floorAir(1));
        own(CRYSTAL, "bridges", form(BRIDGE, mix(Blocks.CALCITE, 5, Blocks.SMOOTH_BASALT, 1), false, 8, 14, 1, 1), floorAir(1));
        own(CRYSTAL, "copper", vein(Blocks.COPPER_ORE.defaultBlockState(), Blocks.DEEPSLATE_COPPER_ORE.defaultBlockState(), 10), ore(4));
        own(CRYSTAL, "lapis", vein(Blocks.LAPIS_ORE.defaultBlockState(), Blocks.DEEPSLATE_LAPIS_ORE.defaultBlockState(), 6), ore(3));
    }
}
