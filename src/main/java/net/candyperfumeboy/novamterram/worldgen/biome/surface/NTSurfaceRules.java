package net.candyperfumeboy.novamterram.worldgen.biome.surface;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules.ConditionSource;
import net.minecraft.world.level.levelgen.SurfaceRules.RuleSource;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

import java.util.ArrayList;
import java.util.List;

/**
 * What the ground is made of in each Novam Terram biome.
 * <p>
 * Every biome has the same shape: a rule for the top block ("floor") and a rule for the layers
 * just under it. Skipping the under-floor rule exposes raw stone one block down, so every biome
 * gives one. Noise names (PATCH, SURFACE, ...) are just different random maps; a higher number
 * means a smaller, rarer patch.
 */
public class NTSurfaceRules {

    // ========================================================================================
    // 1. BLOCKS
    // ========================================================================================

    private static final RuleSource GRASS        = block(Blocks.GRASS_BLOCK);
    private static final RuleSource DIRT         = block(Blocks.DIRT);
    private static final RuleSource COARSE_DIRT  = block(Blocks.COARSE_DIRT);
    private static final RuleSource ROOTED_DIRT  = block(Blocks.ROOTED_DIRT);
    private static final RuleSource PODZOL       = block(Blocks.PODZOL);
    private static final RuleSource MUD          = block(Blocks.MUD);
    private static final RuleSource MYCELIUM     = block(Blocks.MYCELIUM);
    private static final RuleSource CLAY         = block(Blocks.CLAY);
    private static final RuleSource GRAVEL       = block(Blocks.GRAVEL);
    private static final RuleSource SAND         = block(Blocks.SAND);
    private static final RuleSource STONE        = block(Blocks.STONE);
    private static final RuleSource ANDESITE     = block(Blocks.ANDESITE);
    private static final RuleSource TUFF         = block(Blocks.TUFF);
    private static final RuleSource BASALT       = block(Blocks.BASALT);
    private static final RuleSource SNOW_BLOCK   = block(Blocks.SNOW_BLOCK);
    private static final RuleSource PACKED_ICE   = block(Blocks.PACKED_ICE);
    private static final RuleSource MOSS_BLOCK   = block(Blocks.MOSS_BLOCK);
    private static final RuleSource SANDSTONE      = block(Blocks.SANDSTONE);
    private static final RuleSource RED_SAND        = block(Blocks.RED_SAND);
    private static final RuleSource RED_SANDSTONE      = block(Blocks.RED_SANDSTONE);
    private static final RuleSource ORANGE_TERRACOTTA  = block(Blocks.ORANGE_TERRACOTTA);
    private static final RuleSource BROWN_TERRACOTTA   = block(Blocks.BROWN_TERRACOTTA);
    private static final RuleSource TERRACOTTA         = block(Blocks.TERRACOTTA);

    private static final RuleSource OLIVINE_SAND     = block(NTBlocks.OLIVINE_SAND.get());
    private static final RuleSource SAFFRON_MOSS     = block(NTBlocks.SAFFRON_MOSS.get());
    private static final RuleSource AMBER_SAND       = block(NTBlocks.AMBER_SAND.get());
    private static final RuleSource AMBER_SANDSTONE  = block(NTBlocks.AMBER_SANDSTONE.get());
    private static final RuleSource BLUE_PODZOL      = block(NTBlocks.BLUE_PODZOL.get());
    private static final RuleSource RED_PODZOL       = block(NTBlocks.RED_PODZOL.get());
    private static final RuleSource WHITE_SAND       = block(NTBlocks.WHITE_SAND.get());
    private static final RuleSource PEAT             = block(NTBlocks.PEAT.get());
    private static final RuleSource WHITE_SANDSTONE  = block(NTBlocks.WHITE_SANDSTONE.get());

    /** Stripes of amber sandstone, red sandstone and terracotta for the Amber Sands cliffs. */
    private static final RuleSource AMBER_BANDS = amberBands();

    /** Marble from our own rock set, looked up when the rules are built (the registry is not ready at class load). */
    private static RuleSource marble() {
        return rock(NTBlocks.MARBLE);
    }

    /** Any of our rock sets, looked up when the rules are built. */
    private static RuleSource rock(net.candyperfumeboy.novamterram.block.NTRockSet set) {
        // a rock switched off in the config is plain stone here
        if (!net.candyperfumeboy.novamterram.Config.rockEnabled(set.name)) return block(Blocks.STONE);
        return block(set.rock.get());
    }

    private static RuleSource block(Block block) {
        return SurfaceRules.state(block.defaultBlockState());
    }

    // ========================================================================================
    // 2. SHORTHANDS (these just make the biome rules below shorter to read)
    // ========================================================================================

    /** "If this, then that." */
    private static RuleSource when(ConditionSource condition, RuleSource rule) {
        return SurfaceRules.ifTrue(condition, rule);
    }

    /** True where this noise map is at least {@code min}. */
    private static ConditionSource noise(ResourceKey<NormalNoise.NoiseParameters> noise, double min) {
        return SurfaceRules.noiseCondition(noise, min);
    }

    /** True where this noise map is between {@code min} and {@code max}. */
    private static ConditionSource noise(ResourceKey<NormalNoise.NoiseParameters> noise, double min, double max) {
        return SurfaceRules.noiseCondition(noise, min, max);
    }

    /** True at or above this height. */
    private static ConditionSource atOrAbove(int y) {
        return SurfaceRules.yBlockCheck(VerticalAnchor.absolute(y), 0);
    }

    private static RuleSource sequence(RuleSource... rules) {
        return SurfaceRules.sequence(rules);
    }

    /**
     * The shoreline: the thin band of ground right around sea level, wet or dry.
     * (A surface rule only knows about its own block, so height is the way to find a shore.)
     */
    private static RuleSource onShore(RuleSource rule) {
        return when(atOrAbove(62), when(SurfaceRules.not(atOrAbove(66)), rule));
    }

    /** The usual shape of a biome: {@code top} on the floor, {@code under} for the layers below it. */
    private static RuleSource surface(RuleSource top, RuleSource under) {
        return sequence(
                when(SurfaceRules.ON_FLOOR, top),
                when(SurfaceRules.UNDER_FLOOR, under));
    }

    /** Same, but lake and sea floors get a natural seabed instead of grass. */
    private static RuleSource landSurface(RuleSource top, RuleSource under) {
        return surface(wrapUnderwater(top), under);
    }

    /** Dry ground gets {@code aboveWater}; the floor under water gets clay pockets, gravel, sand or dirt. */
    private static RuleSource wrapUnderwater(RuleSource aboveWater) {
        return sequence(
                when(SurfaceRules.waterBlockCheck(0, 0), aboveWater),
                when(noise(Noises.SWAMP,   0.4), CLAY),
                when(noise(Noises.SURFACE, 0.0), GRAVEL),
                when(noise(Noises.PATCH,   0.0), SAND),
                DIRT);
    }

    /** Aegean version of the above: stony seabed. */
    private static RuleSource wrapUnderwaterMarble(RuleSource aboveWater) {
        return sequence(
                when(SurfaceRules.waterBlockCheck(0, 0), aboveWater),
                when(noise(Noises.PATCH,   0.3), GRAVEL),
                when(noise(Noises.SURFACE, 0.0), SAND),
                marble());
    }

    // ========================================================================================
    // 3. THE RULES
    // ========================================================================================

    public static RuleSource makeRules() {
        // Only paint the real surface, so none of this shows up in caves or the deep layers
        if (!net.candyperfumeboy.novamterram.Config.ENABLE_BIOME_ROCKS.get()) {
            return when(SurfaceRules.abovePreliminarySurface(), biomeRules());
        }
        return sequence(
                when(SurfaceRules.abovePreliminarySurface(), biomeRules()),
                // ...except the rock biomes, whose stone is their own rock all the way down to the deepslate
                deepRock());
    }

    /**
     * Each of our rocks has home biomes where it is the ground itself. Below the surface layers, stone becomes
     * that rock down to where the deepslate starts (it fades out between y=8 and y=0, the band vanilla uses).
     * Every one of our biomes has one dominant rock that is the ground everywhere (the stone biomes also have layered
     * bands of a second rock); only the Cypress Fen keeps its rock in broad blotches.
     */
    private static RuleSource deepRock() {
        ConditionSource aboveDeepslate = SurfaceRules.not(SurfaceRules.verticalGradient("novamterram_deep_rock",
                VerticalAnchor.absolute(0), VerticalAnchor.absolute(8)));
        ConditionSource blotch = noise(Noises.SURFACE, 0.0);
        return sequence(
                // marble: the white Mediterranean coast
                forBiome(NTBiomes.AEGEAN,         when(aboveDeepslate, rock(NTBlocks.MARBLE))),
                forBiome(NTBiomes.MAQUIS,         when(aboveDeepslate, rock(NTBlocks.MARBLE))),
                // limestone: karst country
                forBiome(NTBiomes.OZARK_FOREST,   when(aboveDeepslate, sequence(
                        band("nt_ozark_shale_a", 56, 58, rock(NTBlocks.SHALE)),
                        band("nt_ozark_sandstone", 63, 66, block(Blocks.SANDSTONE)),
                        band("nt_ozark_shale_b", 73, 75, rock(NTBlocks.SHALE)),
                        band("nt_ozark_travertine", 82, 85, rock(NTBlocks.TRAVERTINE)),
                        graded(NTBlocks.LIMESTONE, NTBlocks.MARBLE, "nt_ozark_marble", 18, 26)))),
                forBiome(NTBiomes.CYPRESS_FEN,    when(aboveDeepslate, when(blotch, sequence(
                        band("nt_fen_shale", 52, 54, rock(NTBlocks.SHALE)),
                        band("nt_fen_sandstone", 57, 59, block(Blocks.SANDSTONE)),
                        graded(NTBlocks.LIMESTONE, NTBlocks.MARBLE, "nt_fen_marble", 18, 26))))),
                // slate: cold, dark, shaded ground
                forBiome(NTBiomes.BLUE_GROVE,     when(aboveDeepslate, graded(NTBlocks.SLATE, NTBlocks.GNEISS, "nt_grove_gneiss", 16, 24))),
                forBiome(NTBiomes.AUTUMNAL_TAIGA, when(aboveDeepslate, graded(NTBlocks.SLATE, NTBlocks.GNEISS, "nt_taiga_gneiss", 16, 24))),
                forBiome(NTBiomes.FUNGAL_REACH,   when(aboveDeepslate, graded(NTBlocks.SLATE, NTBlocks.GNEISS, "nt_reach_gneiss", 16, 24))),
                // soapstone over slate under the silver birches; shale over slate under the bog; chalk and limestone under the meltwater meadows
                forBiome(NTBiomes.SILVERBIRCH_TAIGA, when(aboveDeepslate, graded(NTBlocks.SOAPSTONE, NTBlocks.SLATE, "nt_silverbirch_slate", 28, 36))),
                forBiome(NTBiomes.LARCH_MUSKEG,   when(aboveDeepslate, graded(NTBlocks.SHALE, NTBlocks.SLATE, "nt_muskeg_slate", 24, 32))),
                forBiome(NTBiomes.BLACKWOOD_FOREST, when(aboveDeepslate, graded(NTBlocks.SLATE, NTBlocks.GNEISS, "nt_blackwood_gneiss", 16, 24))),
                forBiome(NTBiomes.THAW_MEADOWS,   when(aboveDeepslate, graded(NTBlocks.CHALK, NTBlocks.LIMESTONE, "nt_thaw_limestone", 40, 48))),
                // serpentinite: green highland rock
                // (the Cloud Forest's volcanic basalt and tuff are surface layers only, so ores still replace this rock)
                forBiome(NTBiomes.CLOUD_FOREST,   when(aboveDeepslate, graded(NTBlocks.SERPENTINITE, NTBlocks.SOAPSTONE, "nt_cloud_soapstone", 20, 28))),
                forBiome(NTBiomes.VOLCANIC_JUNGLE, when(aboveDeepslate, rock(NTBlocks.RHYOLITE))),
                forBiome(NTBiomes.ROYAL_FOREST,   when(aboveDeepslate, graded(NTBlocks.SERPENTINITE, NTBlocks.SOAPSTONE, "nt_royal_soapstone", 20, 28))),
                // rhyolite: pink volcanic and sun-baked rock
                forBiome(NTBiomes.SAFFRON_GROVE,  when(aboveDeepslate, rock(NTBlocks.RHYOLITE))),
                forBiome(NTBiomes.CALDERA_GROTTO, when(aboveDeepslate, rock(NTBlocks.RHYOLITE))),
                // gneiss: banded grey moor and mountain rock
                forBiome(NTBiomes.HEATH,          when(aboveDeepslate, rock(NTBlocks.GNEISS))),
                forBiome(NTBiomes.ANDEAN_HILLS,   when(aboveDeepslate, rock(NTBlocks.GNEISS))),
                forBiome(NTBiomes.APPALACHIAN_HIGHLANDS, when(aboveDeepslate, rock(NTBlocks.GNEISS))),
                forBiome(NTBiomes.ADIRONDACK_HIGHLANDS, when(aboveDeepslate, rock(NTBlocks.GNEISS))),
                // travertine: pale spring and river-terrace stone
                forBiome(NTBiomes.AMBER_SANDS,    when(aboveDeepslate, rock(NTBlocks.TRAVERTINE))),
                forBiome(NTBiomes.RIVERINE_OASIS, when(aboveDeepslate, rock(NTBlocks.TRAVERTINE))),
                forBiome(NTBiomes.MYRTLE_FIELDS,  when(aboveDeepslate, rock(NTBlocks.TRAVERTINE))),
                // chalk: the pale downland under the bluebell woods
                forBiome(NTBiomes.BLUEBELL_WOODS, when(aboveDeepslate, sequence(
                        band("nt_downs_limestone_a", 60, 62, rock(NTBlocks.LIMESTONE)),
                        band("nt_downs_limestone_b", 68, 69, rock(NTBlocks.LIMESTONE)),
                        graded(NTBlocks.CHALK, NTBlocks.LIMESTONE, "nt_downs_limestone", 40, 48)))),
                // shale: dark, soft, water-laid rock under the steaming rainforest
                forBiome(NTBiomes.RAINFOREST,     when(aboveDeepslate, sequence(
                        band("nt_rain_sandstone", 62, 64, block(Blocks.SANDSTONE)),
                        band("nt_rain_limestone", 70, 72, rock(NTBlocks.LIMESTONE)),
                        graded(NTBlocks.SHALE, NTBlocks.SLATE, "nt_rain_slate", 24, 32)))),
                // soapstone: pale, soft stone under the frozen mire
                forBiome(NTBiomes.MIRROR_MIRE,    when(aboveDeepslate, rock(NTBlocks.SOAPSTONE))),
                // rhyolite: the old volcanic hills behind the California coast
                forBiome(NTBiomes.COASTAL_CHAPARRAL, when(aboveDeepslate, rock(NTBlocks.RHYOLITE))),

                // The transitional and newer biomes: each gets the rock of the ground it grows on
                forBiome(NTBiomes.MATORRAL_HILLS, when(aboveDeepslate, rock(NTBlocks.MARBLE))),
                forBiome(NTBiomes.SAHEL,          when(aboveDeepslate, rock(NTBlocks.TRAVERTINE))),
                forBiome(NTBiomes.MIOMBO_WOODLAND, when(aboveDeepslate, graded(NTBlocks.SERPENTINITE, NTBlocks.SOAPSTONE, "nt_miombo_soapstone", 20, 28))),
                forBiome(NTBiomes.KARST_JUNGLE,   when(aboveDeepslate, graded(NTBlocks.LIMESTONE, NTBlocks.MARBLE, "nt_karst_marble", 18, 26))),
                forBiome(NTBiomes.FJORD_COAST,    when(aboveDeepslate, graded(NTBlocks.GNEISS, NTBlocks.SLATE, "nt_fjord_slate", 16, 24))),
                forBiome(NTBiomes.JOSHUA_TREE_MESA, when(aboveDeepslate, graded(NTBlocks.TRAVERTINE, NTBlocks.LIMESTONE, "nt_mesa_limestone", 30, 40))),
                forBiome(NTBiomes.CRANBERRY_BOG,  when(aboveDeepslate, graded(NTBlocks.SHALE, NTBlocks.SLATE, "nt_bog_slate", 24, 32))),
                forBiome(NTBiomes.PRAIRIE_SCRUB,  when(aboveDeepslate, graded(NTBlocks.CHALK, NTBlocks.LIMESTONE, "nt_prairie_limestone", 40, 48))),
                forBiome(NTBiomes.MONSOON_FOREST, when(aboveDeepslate, graded(NTBlocks.SHALE, NTBlocks.SLATE, "nt_monsoon_slate", 24, 32))),
                forBiome(NTBiomes.MORAINE_HILLS,  when(aboveDeepslate, graded(NTBlocks.SLATE, NTBlocks.GNEISS, "nt_moraine_gneiss", 16, 24))),
                forBiome(NTBiomes.PIEDMONT,       when(aboveDeepslate, rock(NTBlocks.GNEISS))),
                forBiome(NTBiomes.WILLOW_BOTTOMLAND, when(aboveDeepslate, graded(NTBlocks.SHALE, NTBlocks.LIMESTONE, "nt_bottom_limestone", 30, 38))),
                forBiome(NTBiomes.ALDER_CARR,     when(aboveDeepslate, graded(NTBlocks.SHALE, NTBlocks.SLATE, "nt_carr_slate", 24, 32))),
                // mudstone of the flats (shale over slate)

                // Vanilla biomes get the three rocks of the everyday landscape, in broad patches. These start
                // below the surface layers, so the grass, dirt and sand on top stay as they are.
                forBiome(Biomes.PLAINS,           vanillaRock(NTBlocks.CHALK, NTBlocks.LIMESTONE, "nt_vanilla_chalk_limestone", 40, 48)),
                forBiome(Biomes.SUNFLOWER_PLAINS, vanillaRock(NTBlocks.CHALK, NTBlocks.LIMESTONE, "nt_vanilla_chalk_limestone", 40, 48)),
                forBiome(Biomes.MEADOW,           vanillaRock(NTBlocks.CHALK, NTBlocks.LIMESTONE, "nt_vanilla_chalk_limestone", 40, 48)),
                forBiome(Biomes.BEACH,            vanillaRock(NTBlocks.CHALK, NTBlocks.LIMESTONE, "nt_vanilla_chalk_limestone", 40, 48)),
                forBiome(Biomes.STONY_SHORE,      vanillaRock(NTBlocks.CHALK, NTBlocks.LIMESTONE, "nt_vanilla_chalk_limestone", 40, 48)),
                forBiome(Biomes.SWAMP,            vanillaRock(NTBlocks.SHALE, NTBlocks.SLATE, "nt_vanilla_shale_slate", 28, 36)),
                forBiome(Biomes.MANGROVE_SWAMP,   vanillaRock(NTBlocks.SHALE, NTBlocks.SLATE, "nt_vanilla_shale_slate", 28, 36)),
                forBiome(Biomes.DARK_FOREST,      vanillaRock(NTBlocks.SHALE, NTBlocks.SLATE, "nt_vanilla_shale_slate", 28, 36)),
                forBiome(Biomes.SNOWY_PLAINS,     vanillaRock(NTBlocks.SOAPSTONE)),
                forBiome(Biomes.SNOWY_TAIGA,      vanillaRock(NTBlocks.SOAPSTONE)),
                forBiome(Biomes.TAIGA,            vanillaRock(NTBlocks.SOAPSTONE)),
                forBiome(Biomes.GROVE,            vanillaRock(NTBlocks.SOAPSTONE)),
                forBiome(Biomes.ICE_SPIKES,       vanillaRock(NTBlocks.SOAPSTONE)),

                // Vanilla biomes with a strong rock identity get it everywhere below the surface layers (not in patches)
                forBiome(Biomes.STONY_PEAKS,      vanillaRockWhole(NTBlocks.GNEISS)),
                forBiome(Biomes.JAGGED_PEAKS,     vanillaRockWhole(NTBlocks.GNEISS)),
                forBiome(Biomes.FROZEN_PEAKS,     vanillaRockWhole(NTBlocks.GNEISS)),
                forBiome(Biomes.WINDSWEPT_HILLS,  vanillaRockWhole(NTBlocks.GNEISS)),
                forBiome(Biomes.WINDSWEPT_FOREST, vanillaRockWhole(NTBlocks.GNEISS)),
                forBiome(Biomes.WINDSWEPT_GRAVELLY_HILLS, vanillaRockWhole(NTBlocks.GNEISS)),
                forBiome(Biomes.JUNGLE,           vanillaRockWhole(NTBlocks.LIMESTONE, NTBlocks.MARBLE, "nt_vanilla_jungle_marble", 18, 26)),
                forBiome(Biomes.SPARSE_JUNGLE,    vanillaRockWhole(NTBlocks.LIMESTONE, NTBlocks.MARBLE, "nt_vanilla_jungle_marble", 18, 26)),
                forBiome(Biomes.BAMBOO_JUNGLE,    vanillaRockWhole(NTBlocks.LIMESTONE, NTBlocks.MARBLE, "nt_vanilla_jungle_marble", 18, 26)),
                forBiome(Biomes.SAVANNA,          vanillaRockWhole(NTBlocks.TRAVERTINE)),
                forBiome(Biomes.SAVANNA_PLATEAU,  vanillaRockWhole(NTBlocks.TRAVERTINE)),
                forBiome(Biomes.WINDSWEPT_SAVANNA, vanillaRockWhole(NTBlocks.TRAVERTINE)),
                forBiome(Biomes.CHERRY_GROVE,     vanillaRockWhole(NTBlocks.MARBLE)));
    }

    // ----------------------------------------------------------------------------------------
    // Strata: how the rock changes with height and depth
    // ----------------------------------------------------------------------------------------

    /** True at and below {@code solidBelow}, false at and above {@code clearAbove}, and ragged in between. */
    private static ConditionSource raggedBelow(String name, int solidBelow, int clearAbove) {
        return SurfaceRules.verticalGradient(name, VerticalAnchor.absolute(solidBelow), VerticalAnchor.absolute(clearAbove));
    }

    /** Heat and pressure grow with depth, so the rock is the next one in the metamorphism chain below this height. */
    private static RuleSource graded(net.candyperfumeboy.novamterram.block.NTRockSet shallow,
                                     net.candyperfumeboy.novamterram.block.NTRockSet deep, String name, int solidBelow, int clearAbove) {
        return sequence(when(raggedBelow(name, solidBelow, clearAbove), rock(deep)), rock(shallow));
    }

    /** A flat bed of another rock between two heights, ragged at both edges; layers show where the ground is cut open. */
    private static RuleSource band(String name, int bottom, int top, RuleSource rule) {
        return when(SurfaceRules.not(raggedBelow(name + "_lo", bottom - 1, bottom + 1)),
                when(raggedBelow(name + "_hi", top - 1, top + 1), rule));
    }

    /** A condition that is never true: used to switch a rule off without removing it from the list. */
    private static final ConditionSource NEVER = SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(-100000), 0));

    /** About half the ground below the surface layers (never the layers themselves), down to the deepslate. */
    private static RuleSource vanillaRock(net.candyperfumeboy.novamterram.block.NTRockSet set) {
        return vanillaRock(set, null, null, 0, 0);
    }

    /** The same, but the rock turns into {@code deep} below the given height. */
    private static RuleSource vanillaRock(net.candyperfumeboy.novamterram.block.NTRockSet set,
                                          net.candyperfumeboy.novamterram.block.NTRockSet deep, String name, int solidBelow, int clearAbove) {
        if (!net.candyperfumeboy.novamterram.Config.ENABLE_VANILLA_BIOME_ROCKS.get()) {
            return when(NEVER, rock(set));
        }
        RuleSource made = deep == null ? rock(set) : graded(set, deep, name, solidBelow, clearAbove);
        return when(SurfaceRules.not(SurfaceRules.abovePreliminarySurface()),
                when(SurfaceRules.not(SurfaceRules.verticalGradient("novamterram_deep_rock_vanilla",
                                VerticalAnchor.absolute(0), VerticalAnchor.absolute(8))),
                        when(noise(Noises.SURFACE, 0.0), made)));
    }

    /** All of the ground below the surface layers, down to the deepslate. */
    private static RuleSource vanillaRockWhole(net.candyperfumeboy.novamterram.block.NTRockSet set) {
        return vanillaRockWhole(set, null, null, 0, 0);
    }

    /** The same, but the rock turns into {@code deep} below the given height. */
    private static RuleSource vanillaRockWhole(net.candyperfumeboy.novamterram.block.NTRockSet set,
                                               net.candyperfumeboy.novamterram.block.NTRockSet deep, String name, int solidBelow, int clearAbove) {
        if (!net.candyperfumeboy.novamterram.Config.ENABLE_VANILLA_BIOME_ROCKS.get()) {
            return when(NEVER, rock(set));
        }
        RuleSource made = deep == null ? rock(set) : graded(set, deep, name, solidBelow, clearAbove);
        return when(SurfaceRules.not(SurfaceRules.abovePreliminarySurface()),
                when(SurfaceRules.not(SurfaceRules.verticalGradient("novamterram_deep_rock_vanilla_whole",
                                VerticalAnchor.absolute(0), VerticalAnchor.absolute(8))),
                        made));
    }

    private static RuleSource biomeRules() {
        // One biome test per group instead of one per rule: a block in an unlisted biome falls through both tests at once.
        return sequence(
                cliffs(),
                when(anyNovamTerramBiome(), sequence(

                    // cold -> wet -> forest -> grassland -> mediterranean -> arid / volcanic -> fungal
                    forBiome(NTBiomes.BLUE_GROVE,    blueGrove()),
                    forBiome(NTBiomes.ANDEAN_HILLS,  andeanHills()),
                    forBiome(NTBiomes.MATORRAL_HILLS, matorralHills()),
                    forBiome(NTBiomes.AUTUMNAL_TAIGA, autumnalTaiga()),
                    forBiome(NTBiomes.MIRROR_MIRE,   mirrorMire()),
                    forBiome(NTBiomes.CYPRESS_FEN,   cypressFen()),
                    forBiome(NTBiomes.RAINFOREST,    rainforest()),
                    forBiome(NTBiomes.ROYAL_FOREST,  royalForest()),
                    forBiome(NTBiomes.MYRTLE_FIELDS, myrtleFields()),
                    forBiome(NTBiomes.HEATH,         heath()),
                    forBiome(NTBiomes.AEGEAN,        aegean()),
                    forBiome(NTBiomes.MAQUIS,        maquis()),
                    forBiome(NTBiomes.COASTAL_CHAPARRAL, coastalChaparral()),
                    forBiome(NTBiomes.SAFFRON_GROVE, saffronGrove()),
                    forBiome(NTBiomes.PIEDMONT,      piedmont()),
                    forBiome(NTBiomes.AMBER_SANDS,   amberSands()),
                    forBiome(NTBiomes.CALDERA_GROTTO, calderaGrotto()),
                    forBiome(NTBiomes.WHITESAND_SHORE, whitesandShore()),
                    forBiome(NTBiomes.FUNGAL_REACH,  fungalReach()),
                    caveBiomes(),
                    forBiome(NTBiomes.BLUEBELL_WOODS, bluebellWoods()),
                    forBiome(NTBiomes.CLOUD_FOREST,  cloudForest()),
                    forBiome(NTBiomes.VOLCANIC_JUNGLE, volcanicJungle()),
                    forBiome(NTBiomes.RIVERINE_OASIS, riverineOasis()),
                    forBiome(NTBiomes.OZARK_FOREST,  ozarkForest()),
                    forBiome(NTBiomes.APPALACHIAN_HIGHLANDS, appalachianHighlands()),
                    forBiome(NTBiomes.ADIRONDACK_HIGHLANDS, adirondackHighlands()),
                    forBiome(NTBiomes.THAW_MEADOWS, thawMeadows()),
                    forBiome(NTBiomes.SILVERBIRCH_TAIGA, silverbirchTaiga()),
                    forBiome(NTBiomes.LARCH_MUSKEG, larchMuskeg()),
                    forBiome(NTBiomes.BLACKWOOD_FOREST, blackwoodForest()),

                    forBiome(NTBiomes.WILLOW_BOTTOMLAND, willowBottomland()),
                    forBiome(NTBiomes.ALDER_CARR, alderCarr()),
                    forBiome(NTBiomes.MONSOON_FOREST, monsoonForest()),
                    forBiome(NTBiomes.SAHEL, sahel()),
                    forBiome(NTBiomes.PRAIRIE_SCRUB, prairieScrub()),
                    forBiome(NTBiomes.KARST_JUNGLE, karstJungle()),
                    forBiome(NTBiomes.FJORD_COAST, fjordCoast()),
                    forBiome(NTBiomes.JOSHUA_TREE_MESA, joshuaTreeMesa()),
                    forBiome(NTBiomes.CRANBERRY_BOG, cranberryBog()),
                    forBiome(NTBiomes.MIOMBO_WOODLAND, miombo())
                )),
                // Vanilla biomes we give a floor of our own
                when(SurfaceRules.isBiome(Biomes.BIRCH_FOREST, Biomes.DESERT, Biomes.FLOWER_FOREST, Biomes.FOREST, Biomes.MUSHROOM_FIELDS, Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.RIVER, Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.TAIGA), sequence(
                    forBiome(Biomes.DESERT, desert()),
                    forBiome(Biomes.TAIGA, taiga()),
                    forBiome(Biomes.MUSHROOM_FIELDS, mushroomFields()),
                    forBiome(Biomes.RIVER,           riverBed()),
                    forBiome(Biomes.SAVANNA,         savannaFloor()),
                    forBiome(Biomes.SAVANNA_PLATEAU, savannaFloor()),
                    forBiome(Biomes.FOREST,          forestFloor()),
                    forBiome(Biomes.FLOWER_FOREST,   flowerForestFloor()),
                    forBiome(Biomes.BIRCH_FOREST,    birchFloor()),
                    forBiome(Biomes.OLD_GROWTH_BIRCH_FOREST, oldBirchFloor())
                ))
                // Biomes with no rule here keep the normal grass and dirt
        );
    }

    /** True in any Novam Terram biome. (isBiome only takes a plain list of keys, so the list is converted here.) */
    @SuppressWarnings("unchecked")
    private static SurfaceRules.ConditionSource anyNovamTerramBiome() {
        return SurfaceRules.isBiome(NTBiomes.ALL.toArray(new ResourceKey[0]));
    }

    private static RuleSource forBiome(ResourceKey<Biome> biome, RuleSource rules) {
        return when(SurfaceRules.isBiome(biome), rules);
    }

    /**
     * Steep, dry slopes show bare rock. Runs before the biome rules and applies to every
     * Novam Terram biome (the last line, plain stone, is the fallback for the ones not listed).
     */
    private static RuleSource cliffs() {
        return when(SurfaceRules.steep(),
                when(SurfaceRules.waterBlockCheck(0, 0),
                        when(SurfaceRules.stoneDepthCheck(0, true, CaveSurface.FLOOR),
                                sequence(
                                        forBiome(NTBiomes.MATORRAL_HILLS, SurfaceRules.bandlands()),   // striped ochre scarps
                                        forBiome(NTBiomes.AEGEAN, marble()),
                                        forBiome(NTBiomes.MAQUIS, marble()),
                                        forBiome(NTBiomes.ANDEAN_HILLS, sequence(when(noise(Noises.SURFACE, 0.0), rock(NTBlocks.GNEISS)), ANDESITE)),
                                        forBiome(NTBiomes.BLUE_GROVE, rock(NTBlocks.SLATE)),
                                        forBiome(NTBiomes.CLOUD_FOREST, sequence(when(noise(Noises.SURFACE, 0.15), TUFF), BASALT)),
                                        forBiome(NTBiomes.VOLCANIC_JUNGLE, sequence(when(noise(Noises.SURFACE, 0.15), TUFF), BASALT)),
                                        forBiome(NTBiomes.HEATH, rock(NTBlocks.GNEISS)),
                                        forBiome(NTBiomes.FUNGAL_REACH, rock(NTBlocks.SLATE)),
                                        forBiome(NTBiomes.CYPRESS_FEN, rock(NTBlocks.LIMESTONE)),
                                        forBiome(NTBiomes.RIVERINE_OASIS, rock(NTBlocks.TRAVERTINE)),
                                        forBiome(NTBiomes.MYRTLE_FIELDS, rock(NTBlocks.TRAVERTINE)),
                                        forBiome(NTBiomes.AMBER_SANDS, AMBER_BANDS),
                                        forBiome(NTBiomes.CALDERA_GROTTO, BASALT),
                                        forBiome(NTBiomes.ROYAL_FOREST, sequence(
                                                when(noise(Noises.PATCH, 0.25), MOSS_BLOCK),
                                                when(noise(Noises.SURFACE, 0.1), ANDESITE),
                                                rock(NTBlocks.SERPENTINITE))),
                                        forBiome(NTBiomes.OZARK_FOREST, rock(NTBlocks.LIMESTONE)),
                                        forBiome(NTBiomes.ADIRONDACK_HIGHLANDS, sequence(when(noise(Noises.SURFACE, 0.3), block(Blocks.GRANITE)), rock(NTBlocks.GNEISS))),
                                        forBiome(NTBiomes.APPALACHIAN_HIGHLANDS, sequence(when(noise(Noises.SURFACE, 0.3), ANDESITE), rock(NTBlocks.GNEISS))),
                                        forBiome(NTBiomes.SAFFRON_GROVE, sequence(
                                                when(noise(Noises.SURFACE, 0.45), ORANGE_TERRACOTTA),   // just a little warm banding
                                                when(noise(Noises.PATCH, 0.1), ANDESITE),
                                                rock(NTBlocks.RHYOLITE))),
                                        forBiome(NTBiomes.AUTUMNAL_TAIGA, sequence(when(noise(Noises.GRAVEL, 0.25), rock(NTBlocks.SLATE)), ANDESITE)),
                                        forBiome(NTBiomes.BLUEBELL_WOODS, rock(NTBlocks.CHALK)),
                                        forBiome(NTBiomes.RAINFOREST, rock(NTBlocks.SHALE)),
                                        forBiome(NTBiomes.MIRROR_MIRE, rock(NTBlocks.SOAPSTONE)),
                                        forBiome(NTBiomes.COASTAL_CHAPARRAL, rock(NTBlocks.RHYOLITE)),
                                        forBiome(NTBiomes.SILVERBIRCH_TAIGA, rock(NTBlocks.SOAPSTONE)),
                                        forBiome(NTBiomes.LARCH_MUSKEG, rock(NTBlocks.SHALE)),
                                        forBiome(NTBiomes.BLACKWOOD_FOREST, sequence(when(noise(Noises.GRAVEL, 0.25), rock(NTBlocks.SLATE)), ANDESITE)),
                                        forBiome(NTBiomes.THAW_MEADOWS, rock(NTBlocks.CHALK)),
                                        forBiome(NTBiomes.KARST_JUNGLE, sequence(when(noise(Noises.PATCH, 0.3), MOSS_BLOCK), rock(NTBlocks.LIMESTONE))),
                                        forBiome(NTBiomes.FJORD_COAST, sequence(when(noise(Noises.SURFACE, 0.3), block(Blocks.GRANITE)), rock(NTBlocks.GNEISS))),
                                        forBiome(NTBiomes.JOSHUA_TREE_MESA, sequence(
                                                band("nt_mesa_a", 76, 80, block(Blocks.SMOOTH_SANDSTONE)),
                                                band("nt_mesa_b", 88, 92, rock(NTBlocks.TRAVERTINE)),
                                                band("nt_mesa_c", 100, 104, block(Blocks.CUT_SANDSTONE)),
                                                band("nt_mesa_d", 112, 115, block(Blocks.SMOOTH_SANDSTONE)),
                                                when(noise(Noises.PATCH, 0.3), rock(NTBlocks.TRAVERTINE)), SANDSTONE)),
                                        // Every other Novam Terram biome. (This used to be a bare STONE, which also
                                        // turned steep ground in vanilla biomes to stone.)
                                        when(anyNovamTerramBiome(), STONE)))));
    }

    // ---- Rivers: gravel, sand and clay beds, pebble and sand bars on the banks, mossy stone in gorges ----
    private static RuleSource riverBed() {
        return sequence(
                when(SurfaceRules.steep(),
                        when(SurfaceRules.waterBlockCheck(0, 0),
                                when(SurfaceRules.stoneDepthCheck(0, true, CaveSurface.FLOOR),
                                        sequence(
                                                when(noise(Noises.PATCH, 0.25), MOSS_BLOCK),
                                                when(noise(Noises.SURFACE, 0.1), ANDESITE),
                                                STONE)))),
                surface(
                        sequence(
                                when(SurfaceRules.waterBlockCheck(0, 0), sequence(
                                        onShore(sequence(
                                                when(noise(Noises.SWAMP, 0.4), CLAY),
                                                when(noise(Noises.PATCH, 0.15), GRAVEL),
                                                when(noise(Noises.SURFACE, 0.2), SAND))),
                                        GRASS)),
                                when(noise(Noises.SWAMP, 0.4), CLAY),
                                when(noise(Noises.PATCH, 0.1), SAND),
                                when(noise(Noises.SURFACE, -0.2), GRAVEL),
                                DIRT),
                        DIRT));
    }

    // ---- Thaw Meadows: fresh turf, bare trampled ground and washes of meltwater gravel ----
    private static RuleSource thawMeadows() {
        return landSurface(sequence(
                when(noise(Noises.SURFACE, 0.6), COARSE_DIRT),               // bare, trampled ground
                when(noise(Noises.GRAVEL, 0.55), GRAVEL),                    // washes of gravel left by the meltwater
                GRASS), DIRT);
    }

    // ---- Silverbirch Taiga: green grass with birch-litter podzol, moss in the damp and coarse dirt (no snow) ----
    private static RuleSource silverbirchTaiga() {
        return landSurface(sequence(
                when(noise(Noises.PATCH, 0.55), PODZOL),
                when(noise(Noises.GRAVEL, 0.62), MOSS_BLOCK),
                when(noise(Noises.SURFACE, 0.55), COARSE_DIRT),
                GRASS), DIRT);
    }

    // ---- Larch Muskeg: clay and cold mud at the water; grass and dirt with patches of peat ----
    private static RuleSource larchMuskeg() {
        return landSurface(sequence(
                onShore(sequence(
                        when(noise(Noises.PATCH, 0.4), CLAY),
                        MUD)),
                when(noise(Noises.PATCH, 0.62), PEAT),          // peat only in small bare patches
                when(noise(Noises.SURFACE, 0.6), MOSS_BLOCK),   // moss in rarer ones
                when(noise(Noises.GRAVEL, 0.5), COARSE_DIRT),
                GRASS), DIRT);
    }

    // ---- Revamped vanilla savanna: dry coarse-dirt patches and baked mud at the waterholes, grass elsewhere ----
    private static RuleSource savannaFloor() {
        return landSurface(sequence(
                onShore(sequence(
                        when(noise(Noises.PATCH, 0.3), MUD),
                        COARSE_DIRT)),
                when(noise(Noises.PATCH, 0.6), COARSE_DIRT),
                GRASS), DIRT);
    }

    // ---- Karst Jungle: grass with moss and podzol; the towers are limestone (the steep-ground rule above) ----
    private static RuleSource karstJungle() {
        return landSurface(sequence(
                when(noise(Noises.PATCH, 0.55), MOSS_BLOCK),
                when(noise(Noises.SURFACE, 0.6), PODZOL),
                GRASS), DIRT);
    }

    // ---- Fjord Coast: grass with gravel shingle, moss and coarse dirt ----
    private static RuleSource fjordCoast() {
        return landSurface(sequence(
                onShore(GRAVEL),                                  // shingle beaches at the head of every inlet
                when(noise(Noises.GRAVEL, 0.45), GRAVEL),
                when(noise(Noises.PATCH, 0.5), MOSS_BLOCK),
                when(noise(Noises.SURFACE, 0.55), COARSE_DIRT),
                GRASS), DIRT);
    }

    // ---- Joshua Tree Mesa: sand with gravel pavement and coarse dirt, sandstone below ----
    private static RuleSource joshuaTreeMesa() {
        return surface(sequence(
                when(noise(Noises.GRAVEL, 0.6), GRAVEL),
                when(noise(Noises.PATCH, 0.45), COARSE_DIRT),
                SAND), SANDSTONE);
    }

    // ---- Cranberry Bog: peat and moss with pockets of mud, grass between ----
    private static RuleSource cranberryBog() {
        return landSurface(sequence(
                when(noise(Noises.SURFACE, 0.3), PEAT),
                when(noise(Noises.PATCH, 0.4), MOSS_BLOCK),
                when(noise(Noises.GRAVEL, 0.6), MUD),
                GRASS), DIRT);
    }

    // ---- Prairie Scrub: grass with patches of dry coarse dirt and a little exposed gravel ----
    private static RuleSource prairieScrub() {
        return landSurface(sequence(
                when(noise(Noises.GRAVEL, 0.65), GRAVEL),
                when(noise(Noises.PATCH, 0.5), COARSE_DIRT),
                GRASS), DIRT);
    }

    // ---- Miombo Woodland: rooted, root-knotted earth and bare coarse dirt under the trees ----
    private static RuleSource miombo() {
        return landSurface(sequence(
                when(noise(Noises.PATCH, 0.45), ROOTED_DIRT),
                when(noise(Noises.SURFACE, 0.55), COARSE_DIRT),
                GRASS), DIRT);
    }

    // ---- Desert: plain sand with gravel pavement, sandstone below ----
    private static RuleSource desert() {
        return surface(sequence(
                when(noise(Noises.GRAVEL, 0.62), GRAVEL),                    // desert pavement
                SAND), SANDSTONE);
    }

    // ---- Willow Bottomland: wet river-bank soil, mud and gravel at the water ----
    private static RuleSource willowBottomland() {
        return landSurface(sequence(
                onShore(sequence(
                        when(noise(Noises.SWAMP, 0.1), MUD),
                        when(noise(Noises.GRAVEL, 0.5), GRAVEL))),
                GRASS), DIRT);
    }

    // ---- Alder Carr: peaty, mossy banks of a cold river ----
    private static RuleSource alderCarr() {
        return landSurface(sequence(
                onShore(sequence(
                        when(noise(Noises.SWAMP, 0.0), MUD),
                        GRAVEL)),
                when(noise(Noises.PATCH, 0.4), PODZOL),
                GRASS), DIRT);
    }

    // ---- Monsoon Forest: rich red-brown forest earth with muddy wallows ----
    private static RuleSource monsoonForest() {
        return landSurface(sequence(
                onShore(when(noise(Noises.SWAMP, 0.2), MUD)),
                when(noise(Noises.PATCH, 0.4), ROOTED_DIRT),
                GRASS), DIRT);
    }

    // ---- Sahel: thin dry grass, with drifted sand and baked coarse dirt breaking it up ----
    private static RuleSource sahel() {
        return landSurface(sequence(
                when(noise(Noises.SURFACE, 0.45), SAND),                     // wind-drifted sand
                when(noise(Noises.PATCH, 0.3), COARSE_DIRT),                 // baked, bare ground
                GRASS), DIRT);
    }

    // ---- Blackwood Forest: needle-litter podzol with occasional patches of red podzol and coarse dirt ----
    private static RuleSource blackwoodForest() {
        return landSurface(sequence(
                onShore(sequence(
                        when(noise(Noises.PATCH, 0.4), MUD),
                        GRAVEL)),
                when(noise(Noises.PATCH, 0.55), RED_PODZOL),     // red podzol only now and then
                when(noise(Noises.SURFACE, 0.2), PODZOL),
                when(noise(Noises.GRAVEL, 0.55), COARSE_DIRT),
                GRASS), DIRT);
    }

    // ---- Ozark Forest: woodland floor with rocky cedar glades; the bluffs are limestone (see cliffs()) ----
    private static RuleSource ozarkForest() {
        return landSurface(sequence(
                when(noise(Noises.SURFACE, 0.35), sequence(      // glades: thin, stony ground
                        when(noise(Noises.GRAVEL, 0.3), GRAVEL),
                        COARSE_DIRT)),
                when(noise(Noises.PATCH, 0.45, 0.7), PODZOL),    // leaf-litter floor under the oaks
                GRASS), DIRT);
    }

    // ---- Adirondack Highlands: bare granite and gneiss domes, snow on the summits, mossy boreal floor below ----
    private static RuleSource adirondackHighlands() {
        return landSurface(sequence(
                when(atOrAbove(160), sequence(when(noise(Noises.POWDER_SNOW, 0.3), SNOW_BLOCK), rock(NTBlocks.GNEISS))),
                when(atOrAbove(108), when(noise(Noises.SURFACE, 0.2), sequence(      // bare, glacier-scoured granite and gravel
                        when(noise(Noises.GRAVEL, 0.25), GRAVEL),
                        when(noise(Noises.PATCH, 0.1), block(Blocks.GRANITE)),
                        rock(NTBlocks.GNEISS)))),
                when(noise(Noises.PATCH, 0.5), MOSS_BLOCK),
                when(noise(Noises.PATCH, 0.3, 0.6), PODZOL),
                GRASS),
                // under the bare part it is gneiss all the way down, not dirt (the same heights and noise as the top rules above)
                sequence(
                        when(atOrAbove(160), rock(NTBlocks.GNEISS)),
                        when(atOrAbove(108), when(noise(Noises.SURFACE, 0.2), rock(NTBlocks.GNEISS))),
                        DIRT));
    }

    // ---- Taiga: podzol, moss and coarse dirt patches in the grass, like a real boreal floor ----
    private static RuleSource taiga() {
        return landSurface(sequence(
                when(noise(Noises.PATCH, 0.7, 0.8), PODZOL),              // needle litter, rare
                when(noise(Noises.PATCH, 0.81),       MOSS_BLOCK),         // mossy hollows
                when(noise(Noises.SURFACE, 0.55),     COARSE_DIRT),        // bare, trodden earth
                GRASS), DIRT);
    }

    // ---- Appalachian Highlands: leaf-litter podzol and mossy hollows; bare gravel on the high balds ----
    private static RuleSource appalachianHighlands() {
        return landSurface(sequence(
                when(atOrAbove(140), when(noise(Noises.SURFACE, 0.3), sequence(     // grassy balds and stony crests
                        when(noise(Noises.GRAVEL, 0.3), GRAVEL),
                        COARSE_DIRT))),
                when(atOrAbove(NTPlacedFeatures.APPALACHIAN_TREELINE), sequence(       // the heath balds above the tree line: lush, mossy meadow
                        when(noise(Noises.PATCH, 0.3), MOSS_BLOCK),
                        GRASS)),
                when(atOrAbove(NTPlacedFeatures.APPALACHIAN_FIR_LINE), when(noise(Noises.PATCH, 0.0), PODZOL)),   // dark needle-litter under the spruce-fir belt
                when(noise(Noises.PATCH, 0.62), MOSS_BLOCK),                          // mossy hollows
                when(noise(Noises.PATCH, 0.3, 0.6), PODZOL),                          // leaf litter under the hardwoods
                GRASS), DIRT);
    }

    // ---- Blue Grove: mostly grass, with patches of blue podzol and a few of coarse dirt; a snow cap on the high ground ----------
    private static RuleSource blueGrove() {
        return landSurface(sequence(
                when(atOrAbove(130), sequence(
                        when(atOrAbove(160), SNOW_BLOCK),
                        when(noise(Noises.POWDER_SNOW, 0.35), SNOW_BLOCK),
                        BLUE_PODZOL)),
                when(noise(Noises.GRAVEL, 0.42), COARSE_DIRT),       // bare trodden patches here and there
                when(noise(Noises.SURFACE, 0.4), BLUE_PODZOL),       // a little blue podzol under the darker stands
                GRASS), DIRT);                                         // everything else is grass
    }

    // ---- Andean Hills: andesite peaks, patches of rooted dirt on the slopes -------------------
    private static RuleSource andeanHills() {
        // The higher the ground, the barer it gets: grassland, then scree and stony pasture, then andesite, then snow caps
        return surface(sequence(
                when(atOrAbove(215), block(Blocks.SNOW_BLOCK)),
                when(atOrAbove(175), sequence(when(noise(Noises.PATCH, 0.3), block(Blocks.TUFF)), ANDESITE)),
                when(atOrAbove(135), sequence(
                        when(noise(Noises.PATCH, 0.2), block(Blocks.GRAVEL)),
                        when(noise(Noises.PATCH, 0.5), block(Blocks.COARSE_DIRT)),
                        GRASS)),
                when(noise(Noises.GRAVEL, 0.62), GRAVEL),                    // scree on the slopes
                when(noise(Noises.PATCH, 0.7), MOSS_BLOCK),                  // damp mossy hollows
                when(noise(Noises.PATCH, 0.45), ROOTED_DIRT),
                GRASS), DIRT);
    }

    // ---- Matorral Hills: dry golden grass with patches of coarse dirt and stony scree ----
    private static RuleSource matorralHills() {
        return landSurface(sequence(
                when(noise(Noises.GRAVEL, 0.6), GRAVEL),
                when(noise(Noises.PATCH, 0.64), ORANGE_TERRACOTTA),          // baked ochre ground
                when(noise(Noises.PATCH, 0.5), COARSE_DIRT),
                GRASS), DIRT);
    }

    // ---- Autumnal Taiga: podzol and coarse dirt break up the grass ----------------------------
    private static RuleSource autumnalTaiga() {
        return landSurface(sequence(
                when(noise(Noises.NETHERRACK, 0.55), sequence(          // bare stony patches on the ridges
                        when(noise(Noises.GRAVEL, 0.2), GRAVEL),
                        ANDESITE)),
                when(noise(Noises.PATCH, 0.62), ROOTED_DIRT),         // gnarled root-knotted ground
                when(noise(Noises.SURFACE, 0.05), PODZOL),            // thick leaf-litter podzol
                when(noise(Noises.PATCH, 0.25), COARSE_DIRT),
                GRASS), DIRT);
    }

    // ---- Mirror Mire: clay and mud at the water, frozen patches and gravel on land, mud below -
    private static RuleSource mirrorMire() {
        return landSurface(sequence(
                onShore(sequence(
                        when(noise(Noises.PATCH, 0.4), CLAY),
                        MUD)),
                when(noise(Noises.SURFACE, 0.7, 1.0), PACKED_ICE),
                when(noise(Noises.PATCH,   0.5), GRAVEL),
                GRASS), MUD);
    }

    // ---- Cypress Fen: mud and sand at the water, rooted and coarse dirt inland, mud below -----
    private static RuleSource cypressFen() {
        return landSurface(sequence(
                onShore(sequence(
                        when(noise(Noises.PATCH,   0.0), MUD),
                        when(noise(Noises.SURFACE, 0.1), SAND))),
                when(noise(Noises.PATCH,      0.4),  ROOTED_DIRT),
                when(noise(Noises.PATCH,      0.1),  MUD),
                when(noise(Noises.NETHERRACK, 0.45), COARSE_DIRT),
                GRASS), MUD);
    }

    // ---- Rainforest: muddy river banks, mud and rooted dirt patches, a layer of tuff under the soil --
    private static RuleSource rainforest() {
        return surface(
                wrapUnderwater(sequence(
                        // River banks: wet mud and clay at the water's edge
                        onShore(sequence(
                                when(noise(Noises.PATCH, -0.1), MUD),
                                when(noise(Noises.SWAMP,  0.25), CLAY))),
                        // Leaf mould (podzol) under the trees, a few patches of bare red-brown earth, grass elsewhere
                        when(noise(Noises.SURFACE,    0.15, 0.6), block(Blocks.PODZOL)),
                        when(noise(Noises.NETHERRACK, 0.50, 0.5), ROOTED_DIRT),
                        GRASS)),
                // ordinary soil below (the old tuff layer showed up as grey rock in every river bank)
                DIRT);
    }

    // ---- Royal Forest: bare soil and exposed roots on the forest floor ------------------------
    private static RuleSource royalForest() {
        return landSurface(sequence(
                when(noise(Noises.SURFACE, 0.5), block(Blocks.PODZOL)),
                when(noise(Noises.PATCH,   0.3), ROOTED_DIRT),
                when(noise(Noises.POWDER_SNOW, 0.24, 0.3), block(Blocks.MOSS_BLOCK)),
                GRASS), DIRT);
    }

    // ---- Myrtle Fields: open meadow, a little coarse dirt -------------------------------------
    private static RuleSource myrtleFields() {
        // (no footpaths any more: open grass with the odd patch of coarse dirt)
        return landSurface(sequence(
                when(noise(Noises.SURFACE, 0.7), COARSE_DIRT),
                GRASS), DIRT);
    }

    // ---- Mushroom Fields (update 161): mycelium all over, never grass, with ribbons of moss, podzol, rooted and coarse dirt ----
    private static RuleSource mushroomFields() {
        return landSurface(sequence(
                // ribbons of each ground along the contours of different noises, so they run in bands like natural strata
                when(noise(Noises.SURFACE, 0.42, 1.0), MOSS_BLOCK),
                when(noise(Noises.SURFACE, 0.08, 0.2), PODZOL),
                when(noise(Noises.SURFACE_SECONDARY, 0.28, 0.42), ROOTED_DIRT),
                when(noise(Noises.PATCH, -0.04, 0.1), COARSE_DIRT),
                MYCELIUM), DIRT);
    }

    // ---- Heath: narrow mud tracks through coarse dirt and gravel moorland ---------------------
    private static RuleSource heath() {
        // Churned moorland: mud tracks (like the paths herds wear), trampled coarse dirt along their edges,
        // peaty patches and gravelly washes between the grass
        return landSurface(sequence(
                when(noise(Noises.SWAMP,   -0.07, 0.07), MUD),
                when(noise(Noises.SWAMP,   -0.15, 0.15), COARSE_DIRT),
                when(noise(Noises.PATCH,    0.5), ROOTED_DIRT),
                when(noise(Noises.SURFACE,  0.3), COARSE_DIRT),
                when(noise(Noises.GRAVEL,   0.45), GRAVEL),
                GRASS), DIRT);
    }

    // ---- Aegean: white sand beaches, bare rock on the heights, marble everywhere -------------
    private static RuleSource aegean() {
        return surface(wrapUnderwaterMarble(sequence(
                // Beach: low ground only
                when(SurfaceRules.not(atOrAbove(66)), sequence(
                        when(noise(Noises.PATCH, 0.6), GRAVEL),
                        WHITE_SAND)),
                // Rocky heights
                when(atOrAbove(84), sequence(
                        when(noise(Noises.SURFACE,  0.3), STONE),
                        when(noise(Noises.SURFACE, -0.3), marble()),
                        GRASS)),
                // Slopes: grass with marble outcrops
                when(noise(Noises.SURFACE, 0.5), marble()),
                GRASS)), marble());
    }

    // ---- Maquis: scrubby hillside with rock outcrops on the driest ground ---------------------
    private static RuleSource coastalChaparral() {
        return landSurface(sequence(
                // beach and shore: pale sand, a few pebbles
                when(SurfaceRules.not(atOrAbove(66)), sequence(
                        when(noise(Noises.PATCH, 0.6), GRAVEL),
                        SAND)),
                // high ridges: bare, dry, banded red-brown ground
                when(atOrAbove(100), sequence(
                        when(noise(Noises.SURFACE, 0.1, 0.45), TERRACOTTA),
                        when(noise(Noises.SURFACE, 0.45), ORANGE_TERRACOTTA),
                        COARSE_DIRT)),
                // slopes and flats: dry scrubland with patches of baked earth
                when(noise(Noises.SURFACE, 0.45), COARSE_DIRT),
                when(noise(Noises.PATCH, 0.55), block(Blocks.RED_SAND)),
                GRASS), DIRT);
    }
    private static RuleSource maquis() {
        return landSurface(sequence(
                when(noise(Noises.SURFACE,     0.3), COARSE_DIRT),
                when(noise(Noises.PATCH,       0.4), ROOTED_DIRT),
                when(noise(Noises.TEMPERATURE, 0.5), ANDESITE),
                GRASS), DIRT);
    }

    // ---- Saffron Grove: patches of saffron moss and podzol ------------------------------------
    // ---- Piedmont: red clay showing through the turf, leaf-litter podzol under the hardwoods ----
    private static RuleSource piedmont() {
        return landSurface(sequence(
                when(noise(Noises.PATCH,   0.45), sequence(                          // eroded red-clay patches on the slopes
                        when(noise(Noises.SURFACE, 0.1, 0.5), ORANGE_TERRACOTTA),
                        COARSE_DIRT)),
                when(noise(Noises.SURFACE, 0.35), PODZOL),                           // leaf litter
                when(noise(Noises.GRAVEL,  0.6),  GRAVEL),                           // creek gravel
                GRASS), DIRT);
    }

    private static RuleSource saffronGrove() {
        return landSurface(sequence(
                when(noise(Noises.PATCH,   0.28), SAFFRON_MOSS),     // broad golden moss meadows in the green grass
                when(noise(Noises.SURFACE, 0.15, 0.3), MOSS_BLOCK),  // cool green moss between them
                when(noise(Noises.SURFACE, 0.3),  COARSE_DIRT),      // patches of trodden earth
                when(noise(Noises.GRAVEL,  0.5),  GRAVEL),           // mountain stream beds
                GRASS), DIRT);
    }

    // ---- Amber Sands: a golden dune desert. Mostly loose amber sand; sandstone only on rare
    //      outcrops and steep faces, striped in warm amber / red / orange. ---------
    private static RuleSource amberSands() {
        ConditionSource sandPocket = noise(Noises.SURFACE, 0.4, 1.0);

        return sequence(
                // Pillars and steep faces, all the way down
                when(noise(Noises.BADLANDS_PILLAR, 0.6, 1.5), AMBER_BANDS),   // rare outcrops (raise 0.6 for fewer)
                when(SurfaceRules.steep(), AMBER_BANDS),

                when(SurfaceRules.ON_FLOOR, sequence(
                        // Baked flats: dry clay pans, a mix of terracotta shades
                        when(noise(Noises.BADLANDS_SURFACE, 0.45, 1.5), sequence(
                                when(noise(Noises.SURFACE, 0.45, 1.0), ORANGE_TERRACOTTA),
                                when(noise(Noises.SURFACE, -1.0, -0.4), BROWN_TERRACOTTA),
                                TERRACOTTA)),
                        when(noise(Noises.SURFACE, 0.55, 1.0), COARSE_DIRT),   // dry scrub patches: ferns and grass can root here
                        when(sandPocket, SAND),
                        when(noise(Noises.PATCH, 0.85), AMBER_SANDSTONE),
                        AMBER_SAND)),
                when(SurfaceRules.UNDER_FLOOR, AMBER_SANDSTONE));
    }

    /** Horizontal stripes, from low to high, like layered canyon walls. */
    private static RuleSource amberBands() {
        RuleSource[] palette = {AMBER_SANDSTONE, RED_SANDSTONE, AMBER_SANDSTONE, ORANGE_TERRACOTTA,
                AMBER_SANDSTONE, TERRACOTTA, RED_SANDSTONE, AMBER_SANDSTONE};
        int[] thickness = {5, 2, 4, 1, 4, 1, 2, 3};

        List<Integer> starts = new ArrayList<>();
        List<RuleSource> blocks = new ArrayList<>();
        int y = 50;
        for (int i = 0; y < 180; i++) {
            starts.add(y);
            blocks.add(palette[i % palette.length]);
            y += thickness[i % thickness.length];
        }

        // A sequence takes the first match, so list the highest stripe first
        List<RuleSource> rules = new ArrayList<>();
        for (int i = starts.size() - 1; i >= 0; i--) {
            rules.add(when(atOrAbove(starts.get(i)), blocks.get(i)));
        }
        rules.add(AMBER_SANDSTONE);
        return SurfaceRules.sequence(rules.toArray(new RuleSource[0]));
    }

    // ---- Caldera Grotto: grass with mud pockets and olivine / white sand patches -------------
    private static RuleSource calderaGrotto() {
        // update 166: the crater floor is bare volcanic ground (basalt, tuff, blackstone, a little magma); only the oases are green
        return landSurface(sequence(
                when(noise(Noises.PATCH, 0.8), block(Blocks.MAGMA_BLOCK)),
                // the oases: moss and grass in rings round the pools
                when(noise(Noises.SWAMP, 0.45, 1.0), MOSS_BLOCK),
                when(noise(Noises.PATCH, 0.4, 1.0), GRASS),
                when(noise(Noises.GRAVEL, 0.45), WHITE_SAND),
                when(noise(Noises.SURFACE, 0.1), TUFF),
                when(noise(Noises.GRAVEL, 0.0), block(Blocks.BLACKSTONE)),
                BASALT), BASALT);
    }

    // ---- White Sand Shore: white sand above and below the water, a few black basalt stones, white sandstone under it ----
    private static RuleSource whitesandShore() {
        return surface(sequence(
                when(noise(Noises.PATCH, 0.62), BASALT),
                // update 161: grassy dunes above the tide line, so the palms and the shore flowers have soil to grow in
                when(atOrAbove(67), when(noise(Noises.SURFACE, 0.38), GRASS)),
                WHITE_SAND),
                sequence(
                        when(SurfaceRules.stoneDepthCheck(2, false, CaveSurface.FLOOR), WHITE_SAND),
                        WHITE_SANDSTONE));
    }

    // ---- Bluebell Woods: podzol and bare roots in the shade, like the ground under big old oaks -
    // (Podzol and rooted dirt both count as soil, so the bluebell floor still grows on them)
    private static RuleSource bluebellWoods() {
        return landSurface(sequence(
                when(noise(Noises.PATCH,   0.55), PODZOL),
                when(noise(Noises.SURFACE, 0.6),  ROOTED_DIRT),
                GRASS), DIRT);
    }

    // ---- Volcanic Jungle: mossy and wet low down, bare black earth and stone on the upper slopes -------
    private static RuleSource volcanicJungle() {
        // update 166: black ash, basalt and tuff are the ground; grass and moss only grow in patches between them
        return landSurface(sequence(
                // the cone and the rim: mostly bare volcanic rock
                when(atOrAbove(100), sequence(
                        when(noise(Noises.PATCH,   0.75), block(Blocks.MAGMA_BLOCK)),
                        when(noise(Noises.SURFACE, -0.2), BASALT),
                        when(noise(Noises.GRAVEL,  -0.1), TUFF),
                        when(noise(Noises.PATCH,   0.2),  block(Blocks.BLACKSTONE)),
                        GRASS)),
                // the flanks: ash-dark earth, tuff and basalt with grassy patches
                when(atOrAbove(88), sequence(
                        when(noise(Noises.SURFACE, 0.1), BASALT),
                        when(noise(Noises.GRAVEL,  0.0), TUFF),
                        when(noise(Noises.PATCH,   0.1), COARSE_DIRT),
                        when(noise(Noises.SURFACE, 0.3), ROOTED_DIRT),
                        GRASS)),
                // the foot: damp black soil, moss and the odd basalt slab
                when(noise(Noises.SWAMP,   0.5), MUD),
                when(noise(Noises.SURFACE, 0.35), BASALT),
                when(noise(Noises.PATCH,   0.3),  MOSS_BLOCK),
                when(noise(Noises.GRAVEL,  0.3), COARSE_DIRT),
                GRASS), DIRT);
    }

    // ---- Cloud Forest (a rare highland jungle): wet, mossy and muddy, with podzol and roots under the mist ----
    private static RuleSource cloudForest() {
        return landSurface(sequence(
                when(noise(Noises.SWAMP,   0.5),  MUD),
                when(noise(Noises.PATCH,   0.15), MOSS_BLOCK),
                when(noise(Noises.SURFACE, 0.35), PODZOL),
                when(noise(Noises.PATCH,   0.6),  ROOTED_DIRT),
                GRASS), DIRT);
    }

    // ---- Vanilla Forest and Flower Forest: grass, with small coarse dirt patches and tiny rooted dirt clumps ----
    private static RuleSource forestFloor() {
        return landSurface(sequence(
                when(noise(Noises.PATCH,   0.82, 1.0), ROOTED_DIRT),   // rare, 1 to 3 blocks
                when(noise(Noises.SURFACE, 0.58, 1.0), COARSE_DIRT),   // small scattered patches
                GRASS), DIRT);
    }

    // ---- Birch Forest: grass with a few small coarse dirt patches ----
    private static RuleSource birchFloor() {
        return landSurface(sequence(
                when(noise(Noises.SURFACE, 0.66, 1.0), COARSE_DIRT),
                GRASS), DIRT);
    }

    // ---- Old Growth Birch Forest: deeper soil, with podzol patches under the thick stands and a little coarse dirt ----
    private static RuleSource oldBirchFloor() {
        return landSurface(sequence(
                when(noise(Noises.PATCH,   0.78, 1.0), COARSE_DIRT),
                when(noise(Noises.SURFACE, 0.55, 1.0), PODZOL),
                GRASS), DIRT);
    }

    // ---- Flower Forest: lush grass, with only a few coarse dirt patches (no rooted dirt) ----
    private static RuleSource flowerForestFloor() {
        return landSurface(sequence(
                when(noise(Noises.SURFACE, 0.72, 1.0), COARSE_DIRT),
                GRASS), DIRT);
    }

    // ---- Riverine Oasis: damp mud at the river's edge, rich grass, roots under the big trees --
    private static RuleSource riverineOasis() {
        return landSurface(sequence(
                onShore(sequence(
                        when(noise(Noises.SWAMP, 0.0), MUD),
                        when(noise(Noises.GRAVEL, 0.5), GRAVEL))),             // mud banks and gravel bars at the water
                when(noise(Noises.PATCH, 0.35), ROOTED_DIRT),
                GRASS), DIRT);
    }

    // ---- Fungal Reach (update 142): a lush cave of grass and moss with mycelium and podzol patches; a mossy, glowing ceiling ----
    private static RuleSource fungalReach() {
        ConditionSource floor = SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR);
        ConditionSource ceiling = SurfaceRules.stoneDepthCheck(0, false, CaveSurface.CEILING);
        return sequence(
                when(floor, sequence(
                        when(noise(Noises.SWAMP, 0.55, 1.0), MUD),
                        when(noise(Noises.PATCH, 0.45, 1.0), MYCELIUM),
                        when(noise(Noises.GRAVEL, 0.5, 1.0), MOSS_BLOCK),
                        when(noise(Noises.PATCH, 0.25, 0.45), PODZOL),
                        GRASS)),
                when(ceiling, sequence(
                        when(noise(Noises.PATCH, 0.35, 1.0), MOSS_BLOCK),
                        when(noise(Noises.GRAVEL, 0.55, 1.0), MYCELIUM))));
    }

    // ---- the ten cave biomes (update 143): what their floors and ceilings are made of. Nothing that falls is ever put on a ceiling. ----
    private static RuleSource caveBiomes() {
        ConditionSource floor = SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR);
        ConditionSource ceiling = SurfaceRules.stoneDepthCheck(0, false, CaveSurface.CEILING);
        return sequence(
                forBiome(NTBiomes.CRYSTAL_HOLLOWS, sequence(
                        when(floor, sequence(when(noise(Noises.PATCH, 0.3, 1.0), block(Blocks.CALCITE)), when(noise(Noises.GRAVEL, 0.45, 1.0), TUFF), block(Blocks.SMOOTH_BASALT))),
                        when(ceiling, sequence(when(noise(Noises.PATCH, 0.3, 1.0), block(Blocks.CALCITE)), when(noise(Noises.GRAVEL, 0.5, 1.0), block(Blocks.AMETHYST_BLOCK)))))),
                forBiome(NTBiomes.EMBER_CAVERNS, sequence(
                        when(floor, sequence(when(noise(Noises.PATCH, 0.65, 1.0), block(NTBlocks.EMBERSTONE.get())), when(noise(Noises.PATCH, 0.4, 0.65), block(Blocks.MAGMA_BLOCK)), when(noise(Noises.SURFACE, 0.55, 1.0), block(Blocks.OBSIDIAN)), when(noise(Noises.GRAVEL, -0.1, 1.0), block(Blocks.BLACKSTONE)), BASALT)),
                        when(ceiling, sequence(when(noise(Noises.PATCH, 0.65, 1.0), block(NTBlocks.EMBERSTONE.get())), when(noise(Noises.GRAVEL, 0.5, 1.0), block(Blocks.BLACKSTONE)), block(Blocks.SMOOTH_BASALT))))),
                forBiome(NTBiomes.DUSTVAULT, sequence(
                        when(floor, sequence(when(noise(Noises.PATCH, 0.5, 1.0), block(Blocks.CUT_SANDSTONE)), when(noise(Noises.GRAVEL, 0.4, 1.0), RED_SAND), SAND)),
                        when(ceiling, sequence(when(noise(Noises.PATCH, 0.4, 1.0), ORANGE_TERRACOTTA), SANDSTONE)))),
                forBiome(NTBiomes.OSSUARY, sequence(
                        when(floor, sequence(when(noise(Noises.PATCH, 0.6, 1.0), block(Blocks.BONE_BLOCK)), when(noise(Noises.GRAVEL, 0.3, 1.0), GRAVEL), COARSE_DIRT)),
                        when(ceiling, sequence(when(noise(Noises.PATCH, 0.3, 1.0), block(Blocks.CALCITE)), when(noise(Noises.GRAVEL, 0.4, 1.0), COARSE_DIRT))))),
                forBiome(NTBiomes.FLOODED_GROTTO, sequence(
                        when(floor, sequence(when(noise(Noises.SWAMP, 0.2, 1.0), CLAY), when(noise(Noises.PATCH, 0.3, 1.0), GRAVEL), MOSS_BLOCK)),
                        when(ceiling, when(noise(Noises.PATCH, 0.3, 1.0), MOSS_BLOCK)))),
                forBiome(NTBiomes.GLACIAL_CAVERN, sequence(
                        when(floor, sequence(when(noise(Noises.PATCH, 0.35, 1.0), PACKED_ICE), when(noise(Noises.GRAVEL, 0.5, 1.0), block(Blocks.BLUE_ICE)), SNOW_BLOCK)),
                        when(ceiling, sequence(when(noise(Noises.PATCH, 0.2, 1.0), PACKED_ICE), when(noise(Noises.GRAVEL, 0.55, 1.0), block(Blocks.BLUE_ICE)))))),
                forBiome(NTBiomes.SLATE_GALLERIES, sequence(
                        when(floor, sequence(when(noise(Noises.GRAVEL, 0.3, 1.0), rock(NTBlocks.GNEISS)), rock(NTBlocks.SLATE))),
                        when(ceiling, sequence(when(noise(Noises.GRAVEL, 0.3, 1.0), rock(NTBlocks.GNEISS)), rock(NTBlocks.SLATE))))),
                forBiome(NTBiomes.ROOTMIRE, sequence(
                        when(floor, sequence(when(noise(Noises.SWAMP, 0.1, 1.0), MUD), when(noise(Noises.PATCH, 0.3, 1.0), ROOTED_DIRT), when(noise(Noises.GRAVEL, 0.4, 1.0), PODZOL), MUD)),
                        when(ceiling, sequence(when(noise(Noises.PATCH, 0.2, 1.0), ROOTED_DIRT), MUD)))));
    }
}
