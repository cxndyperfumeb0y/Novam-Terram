package net.candyperfumeboy.novamterram.datagen;

import net.candyperfumeboy.novamterram.block.NTRockSet;
import java.util.List;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class NTBlockTagProvider extends BlockTagsProvider {
    public NTBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, NovamTerram.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // --- PICKAXE MINEABLE ---
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(NTBlocks.LIGNITE_BLOCK.get(), NTBlocks.OPAL_BLOCK.get(), NTBlocks.OPAL_ORE.get(),
                        NTBlocks.RHODOCHROSITE_BLOCK.get(), NTBlocks.RHODOCHROSITE_ORE.get(),
                        NTBlocks.KYANITE_BLOCK.get(), NTBlocks.KYANITE_ORE.get(),
                        NTBlocks.IOLITE_BLOCK.get(), NTBlocks.IOLITE_ORE.get(),
                        NTBlocks.JADEITE_BLOCK.get(), NTBlocks.JADEITE_ORE.get(),
                        NTBlocks.DEEPSLATE_LIGNITE_ORE.get(), NTBlocks.LIGNITE_ORE.get(),
                        NTBlocks.LIGNITE_END_ORE.get(), NTBlocks.LIGNITE_NETHER_ORE.get(),
                        NTBlocks.CUT_OLIVINE_SANDSTONE.get(), NTBlocks.OLIVINE_SANDSTONE.get(),
                        NTBlocks.CHISELED_OLIVINE_SANDSTONE.get(), NTBlocks.OLIVINE_SANDSTONE_STAIRS.get(),
                        NTBlocks.OLIVINE_SANDSTONE_SLAB.get(), NTBlocks.OLIVINE_SANDSTONE_WALL.get(),
                        NTBlocks.SMOOTH_OLIVINE_SANDSTONE.get(), NTBlocks.SMOOTH_OLIVINE_SANDSTONE_STAIRS.get(),
                        NTBlocks.SMOOTH_OLIVINE_SANDSTONE_SLAB.get(), NTBlocks.CUT_OLIVINE_SANDSTONE_SLAB.get(),
                        NTBlocks.PETRIFIED_CACTUS.get(),
                        NTBlocks.AMBER_SANDSTONE.get(), NTBlocks.CUT_AMBER_SANDSTONE.get(),
                        NTBlocks.CHISELED_AMBER_SANDSTONE.get(), NTBlocks.AMBER_SANDSTONE_STAIRS.get(),
                        NTBlocks.AMBER_SANDSTONE_SLAB.get(), NTBlocks.AMBER_SANDSTONE_WALL.get(),
                        NTBlocks.SMOOTH_AMBER_SANDSTONE.get(), NTBlocks.SMOOTH_AMBER_SANDSTONE_STAIRS.get(),
                        NTBlocks.SMOOTH_AMBER_SANDSTONE_SLAB.get(), NTBlocks.CUT_AMBER_SANDSTONE_SLAB.get(),
                        NTBlocks.WHITE_SANDSTONE.get(), NTBlocks.CUT_WHITE_SANDSTONE.get(),
                        NTBlocks.CHISELED_WHITE_SANDSTONE.get(), NTBlocks.WHITE_SANDSTONE_STAIRS.get(),
                        NTBlocks.WHITE_SANDSTONE_SLAB.get(), NTBlocks.WHITE_SANDSTONE_WALL.get(),
                        NTBlocks.SMOOTH_WHITE_SANDSTONE.get(), NTBlocks.SMOOTH_WHITE_SANDSTONE_STAIRS.get(),
                        NTBlocks.SMOOTH_WHITE_SANDSTONE_SLAB.get(), NTBlocks.CUT_WHITE_SANDSTONE_SLAB.get());

        // --- SHOVEL MINEABLE ---
        tag(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(NTBlocks.OLIVINE_SAND.get(), NTBlocks.BLUE_PODZOL.get(),
                        NTBlocks.SAFFRON_MOSS.get(), NTBlocks.AMBER_SAND.get(),
                        NTBlocks.WHITE_SAND.get());

        // --- HOE MINEABLE ---
        tag(BlockTags.MINEABLE_WITH_HOE)
                .add(NTBlocks.ORANGE_AUTUMNAL_LEAVES.get(), NTBlocks.YELLOW_AUTUMNAL_LEAVES.get(), NTBlocks.GOLDEN_ASPEN_LEAVES.get(),
                        NTBlocks.FROSTED_SPRUCE_LEAVES.get(), NTBlocks.FRASER_FIR_LEAVES.get(), NTBlocks.RHODODENDRON_LEAVES.get(),
                        NTBlocks.PAULOWNIA_LEAVES.get(), NTBlocks.WHITE_PAULOWNIA_LEAVES.get(), NTBlocks.VIOLET_PAULOWNIA_LEAVES.get(), NTBlocks.WISTERIA_LEAVES.get(), NTBlocks.WHITE_MYRTLE_LEAVES.get(),
                        NTBlocks.RED_MYRTLE_LEAVES.get(),NTBlocks.PURPLE_MYRTLE_LEAVES.get(),
                        NTBlocks.OLIVE_LEAVES.get(), NTBlocks.OLIVE_HANGING.get());

        // --- TOOL LEVELS ---
        tag(BlockTags.NEEDS_IRON_TOOL).add(NTBlocks.DEEPSLATE_LIGNITE_ORE.get(), NTBlocks.LIGNITE_END_ORE.get(),
                NTBlocks.LIGNITE_NETHER_ORE.get(), NTBlocks.OPAL_ORE.get(), NTBlocks.OPAL_BLOCK.get(),
                NTBlocks.IOLITE_ORE.get(), NTBlocks.IOLITE_BLOCK.get(), NTBlocks.KYANITE_ORE.get(), NTBlocks.KYANITE_BLOCK.get());
        tag(BlockTags.NEEDS_DIAMOND_TOOL).add(NTBlocks.JADEITE_ORE.get(), NTBlocks.JADEITE_BLOCK.get(),
                NTBlocks.RHODOCHROSITE_ORE.get(), NTBlocks.RHODOCHROSITE_BLOCK.get());

        // --- GEM ORES IN RHYOLITE, GNEISS AND TRAVERTINE ---
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(NTBlocks.RHYOLITE_OPAL_ORE.get(), NTBlocks.TRAVERTINE_RHODOCHROSITE_ORE.get(),
                NTBlocks.GNEISS_KYANITE_ORE.get(), NTBlocks.GNEISS_IOLITE_ORE.get());
        tag(BlockTags.NEEDS_IRON_TOOL).add(NTBlocks.RHYOLITE_OPAL_ORE.get(), NTBlocks.GNEISS_KYANITE_ORE.get(), NTBlocks.GNEISS_IOLITE_ORE.get());
        tag(BlockTags.NEEDS_DIAMOND_TOOL).add(NTBlocks.TRAVERTINE_RHODOCHROSITE_ORE.get());

        // --- GEM ORES IN DEEPSLATE ---
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
                NTBlocks.DEEPSLATE_OPAL_ORE.get(), NTBlocks.DEEPSLATE_IOLITE_ORE.get(), NTBlocks.DEEPSLATE_KYANITE_ORE.get(),
                NTBlocks.DEEPSLATE_JADEITE_ORE.get(), NTBlocks.DEEPSLATE_RHODOCHROSITE_ORE.get());
        tag(BlockTags.NEEDS_IRON_TOOL).add(NTBlocks.DEEPSLATE_OPAL_ORE.get(), NTBlocks.DEEPSLATE_IOLITE_ORE.get(),
                NTBlocks.DEEPSLATE_KYANITE_ORE.get());
        tag(BlockTags.NEEDS_DIAMOND_TOOL).add(NTBlocks.DEEPSLATE_JADEITE_ORE.get(), NTBlocks.DEEPSLATE_RHODOCHROSITE_ORE.get());

        // --- ROCKS AND GEM ORES IN ROCK ---
        for (NTRockSet rock : NTBlocks.ROCK_SETS) {
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(rock.mossyCobble.get(), rock.mossyStairs.get(), rock.mossySlab.get(), rock.mossyWall.get(),
                    rock.pillar.get(), rock.tiles.get(), rock.tileStairs.get(), rock.tileSlab.get());
            tag(BlockTags.STAIRS).add(rock.mossyStairs.get(), rock.tileStairs.get(), rock.mossyBrickStairs.get());
            tag(BlockTags.SLABS).add(rock.mossySlab.get(), rock.tileSlab.get(), rock.mossyBrickSlab.get());
            tag(BlockTags.WALLS).add(rock.mossyWall.get(), rock.tileWall.get(), rock.polishedWall.get(), rock.mossyBrickWall.get());
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(rock.tileWall.get(), rock.polishedWall.get(), rock.crackedBricks.get(), rock.crackedTiles.get(),
                    rock.mossyBricks.get(), rock.mossyBrickStairs.get(), rock.mossyBrickSlab.get(), rock.mossyBrickWall.get(),
                    rock.button.get(), rock.pressurePlate.get(), rock.polishedButton.get(), rock.polishedPressurePlate.get());
            tag(BlockTags.BUTTONS).add(rock.button.get(), rock.polishedButton.get());
            tag(BlockTags.STONE_BUTTONS).add(rock.button.get(), rock.polishedButton.get());
            tag(BlockTags.PRESSURE_PLATES).add(rock.pressurePlate.get(), rock.polishedPressurePlate.get());
            tag(BlockTags.STONE_PRESSURE_PLATES).add(rock.pressurePlate.get(), rock.polishedPressurePlate.get());
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(rock.cobble.get(), rock.cobbleStairs.get(), rock.cobbleSlab.get(), rock.cobbleWall.get(), rock.rock.get(), rock.stairs.get(), rock.slab.get(), rock.wall.get(),
                    rock.polished.get(), rock.polishedStairs.get(), rock.polishedSlab.get(),
                    rock.bricks.get(), rock.brickStairs.get(), rock.brickSlab.get(), rock.brickWall.get(), rock.chiseled.get());
            tag(BlockTags.STAIRS).add(rock.cobbleStairs.get(), rock.stairs.get(), rock.polishedStairs.get(), rock.brickStairs.get());
            tag(BlockTags.SLABS).add(rock.cobbleSlab.get(), rock.slab.get(), rock.polishedSlab.get(), rock.brickSlab.get());
            tag(BlockTags.WALLS).add(rock.cobbleWall.get(), rock.wall.get(), rock.brickWall.get());
            // Ores generated by other features and mods can form inside these rocks as well
            tag(BlockTags.STONE_ORE_REPLACEABLES).add(rock.rock.get());
            // Caves, ravines and cave-biome features cut through these rocks like stone (needed for deep marble)
            tag(BlockTags.OVERWORLD_CARVER_REPLACEABLES).add(rock.rock.get());
            tag(BlockTags.BASE_STONE_OVERWORLD).add(rock.rock.get());
            // Other mods that look for "stone" by the shared tag treat these rocks as stone too
            tag(Tags.Blocks.STONES).add(rock.rock.get());
        }
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
                NTBlocks.LIMESTONE_OPAL_ORE.get(), NTBlocks.SLATE_IOLITE_ORE.get(), NTBlocks.SLATE_KYANITE_ORE.get(),
                NTBlocks.MARBLE_KYANITE_ORE.get(), NTBlocks.SERPENTINITE_JADEITE_ORE.get(),
                NTBlocks.LIMESTONE_RHODOCHROSITE_ORE.get(), NTBlocks.MARBLE_RHODOCHROSITE_ORE.get());
        tag(BlockTags.NEEDS_IRON_TOOL).add(NTBlocks.LIMESTONE_OPAL_ORE.get(), NTBlocks.SLATE_IOLITE_ORE.get(),
                NTBlocks.SLATE_KYANITE_ORE.get(), NTBlocks.MARBLE_KYANITE_ORE.get());
        tag(BlockTags.NEEDS_DIAMOND_TOOL).add(NTBlocks.SERPENTINITE_JADEITE_ORE.get(),
                NTBlocks.LIMESTONE_RHODOCHROSITE_ORE.get(), NTBlocks.MARBLE_RHODOCHROSITE_ORE.get());

        // --- THE NEWER GEMS ---
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(NTBlocks.PEGMATITE.get(), NTBlocks.LAPIDARY_TABLE.get());
        tag(BlockTags.NEEDS_STONE_TOOL).add(NTBlocks.PEGMATITE.get());
        tag(BlockTags.STONE_ORE_REPLACEABLES).add(NTBlocks.PEGMATITE.get());
        tag(BlockTags.BASE_STONE_OVERWORLD).add(NTBlocks.PEGMATITE.get());
        tag(Tags.Blocks.STONES).add(NTBlocks.PEGMATITE.get());
        for (net.candyperfumeboy.novamterram.block.NTGem gem : NTBlocks.GEMS) {
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(gem.block.get(), gem.cluster.get());
            if (gem.geode) {
                tag(BlockTags.MINEABLE_WITH_PICKAXE).add(gem.smallBud.get(), gem.mediumBud.get(), gem.largeBud.get(), gem.budding.get());
            }
            tag(BlockTags.NEEDS_IRON_TOOL).add(gem.block.get());
            for (var ore : gem.ores.values()) {
                tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ore.get());
                tag(BlockTags.NEEDS_IRON_TOOL).add(ore.get());
                tag(Tags.Blocks.ORES).add(ore.get());
                tag(Tags.Blocks.ORES_IN_GROUND_STONE).add(ore.get());
            }
        }

        // --- COMMON TAGS (so other mods, recipes and tools recognise our ores, storage blocks and stones) ---
        var stoneOres = new java.util.ArrayList<Block>(List.of(NTBlocks.OPAL_ORE.get(), NTBlocks.IOLITE_ORE.get(), NTBlocks.KYANITE_ORE.get(),
                NTBlocks.JADEITE_ORE.get(), NTBlocks.RHODOCHROSITE_ORE.get(), NTBlocks.LIGNITE_ORE.get()));
        NTBlocks.HOST_ORES.forEach(ore -> stoneOres.add(ore.get()));
        var deepslateOres = new java.util.ArrayList<Block>(List.of(NTBlocks.DEEPSLATE_LIGNITE_ORE.get()));
        NTBlocks.DEEPSLATE_GEM_ORES.forEach(ore -> deepslateOres.add(ore.get()));
        for (Block ore : stoneOres) {
            tag(Tags.Blocks.ORES).add(ore);
            tag(Tags.Blocks.ORES_IN_GROUND_STONE).add(ore);
        }
        for (Block ore : deepslateOres) {
            tag(Tags.Blocks.ORES).add(ore);
            tag(Tags.Blocks.ORES_IN_GROUND_DEEPSLATE).add(ore);
        }
        tag(Tags.Blocks.ORES).add(NTBlocks.LIGNITE_NETHER_ORE.get(), NTBlocks.LIGNITE_END_ORE.get());
        tag(Tags.Blocks.ORES_IN_GROUND_NETHERRACK).add(NTBlocks.LIGNITE_NETHER_ORE.get());
        tag(Tags.Blocks.STORAGE_BLOCKS).add(NTBlocks.LIGNITE_BLOCK.get(), NTBlocks.OPAL_BLOCK.get(), NTBlocks.IOLITE_BLOCK.get(),
                NTBlocks.KYANITE_BLOCK.get(), NTBlocks.JADEITE_BLOCK.get(), NTBlocks.RHODOCHROSITE_BLOCK.get());
        for (NTRockSet rock : NTBlocks.ROCK_SETS) {
            tag(Tags.Blocks.STONES).add(rock.rock.get());
            tag(Tags.Blocks.COBBLESTONES).add(rock.cobble.get(), rock.mossyCobble.get());
        }

        // --- SAND & DIRT ---
        tag(BlockTags.SAND).add(NTBlocks.OLIVINE_SAND.get(), NTBlocks.AMBER_SAND.get(), NTBlocks.WHITE_SAND.get());
        tag(BlockTags.CAMEL_SAND_STEP_SOUND_BLOCKS).add(NTBlocks.OLIVINE_SAND.get(), NTBlocks.AMBER_SAND.get(), NTBlocks.WHITE_SAND.get());
        tag(BlockTags.DIRT).add(NTBlocks.BLUE_PODZOL.get(), NTBlocks.SAFFRON_MOSS.get(), NTBlocks.BLUE_MOSS_BLOCK.get());

        // --- INFRASTRUCTURE ---
        tag(BlockTags.WALLS).add(NTBlocks.OLIVINE_SANDSTONE_WALL.get(), NTBlocks.AMBER_SANDSTONE_WALL.get(), NTBlocks.WHITE_SANDSTONE_WALL.get());
        tag(BlockTags.STAIRS).add(NTBlocks.SMOOTH_OLIVINE_SANDSTONE_STAIRS.get(), NTBlocks.SMOOTH_AMBER_SANDSTONE_STAIRS.get(), NTBlocks.SMOOTH_WHITE_SANDSTONE_STAIRS.get(), NTBlocks.OLIVINE_SANDSTONE_STAIRS.get(), NTBlocks.AMBER_SANDSTONE_STAIRS.get(), NTBlocks.WHITE_SANDSTONE_STAIRS.get());
        tag(BlockTags.SLABS).add(NTBlocks.SMOOTH_OLIVINE_SANDSTONE_SLAB.get(), NTBlocks.CUT_OLIVINE_SANDSTONE_SLAB.get(), NTBlocks.SMOOTH_AMBER_SANDSTONE_SLAB.get(), NTBlocks.CUT_AMBER_SANDSTONE_SLAB.get(), NTBlocks.SMOOTH_WHITE_SANDSTONE_SLAB.get(), NTBlocks.CUT_WHITE_SANDSTONE_SLAB.get(), NTBlocks.OLIVINE_SANDSTONE_SLAB.get(), NTBlocks.AMBER_SANDSTONE_SLAB.get(), NTBlocks.WHITE_SANDSTONE_SLAB.get());

        // --- BEACON & ORES ---
        tag(BlockTags.BEACON_BASE_BLOCKS).add(NTBlocks.OPAL_BLOCK.get(), NTBlocks.IOLITE_BLOCK.get(), NTBlocks.KYANITE_BLOCK.get(), NTBlocks.JADEITE_BLOCK.get(), NTBlocks.RHODOCHROSITE_BLOCK.get());
        tag(Tags.Blocks.ORES).add(NTBlocks.OPAL_ORE.get(), NTBlocks.IOLITE_ORE.get(), NTBlocks.KYANITE_ORE.get(), NTBlocks.JADEITE_ORE.get(), NTBlocks.RHODOCHROSITE_ORE.get(), NTBlocks.LIGNITE_ORE.get(), NTBlocks.DEEPSLATE_LIGNITE_ORE.get(), NTBlocks.LIGNITE_NETHER_ORE.get(), NTBlocks.LIGNITE_END_ORE.get());
        tag(Tags.Blocks.STORAGE_BLOCKS).add(NTBlocks.OPAL_BLOCK.get(), NTBlocks.IOLITE_BLOCK.get(), NTBlocks.KYANITE_BLOCK.get(), NTBlocks.JADEITE_BLOCK.get(), NTBlocks.RHODOCHROSITE_BLOCK.get(), NTBlocks.LIGNITE_BLOCK.get());

        // --- FLORA ---
        tag(BlockTags.SMALL_FLOWERS).add(NTBlocks.HEATHER.get(), NTBlocks.PURPLE_BLUEBELL.get(), NTBlocks.BLUEBELL.get(), NTBlocks.LAVENDER.get(), NTBlocks.ASTER.get(), NTBlocks.THISTLE.get(), NTBlocks.GOLDENROD.get(), NTBlocks.AUTUMN_CROCUS.get(), NTBlocks.SAFFRON_CROCUS.get(), NTBlocks.BROMELIAD.get(), NTBlocks.TRILLIUM.get(), NTBlocks.BUNCHBERRY.get(), NTBlocks.LINGONBERRY.get(), NTBlocks.FLAME_AZALEA.get(), NTBlocks.SILVER_SAGE.get(), NTBlocks.BLEEDING_HEART.get(), NTBlocks.PURPLE_CONEFLOWER.get(), NTBlocks.WILD_COLUMBINE.get(), NTBlocks.CARDINAL_FLOWER.get(), NTBlocks.GLACIER_LILY.get(), NTBlocks.FROSTBELL.get(), NTBlocks.CALIFORNIA_POPPY.get(), NTBlocks.GORSE.get(), NTBlocks.SAGEBRUSH.get(), NTBlocks.AGAVE.get(), NTBlocks.DRY_GRASS.get());
        tag(BlockTags.MINEABLE_WITH_HOE).add(NTBlocks.BLUE_MOSS_BLOCK.get());
        tag(BlockTags.TALL_FLOWERS).add(NTBlocks.IRIS.get(), NTBlocks.FROST_LUPINE.get());
        // Same tags vanilla gives pink petals: bees like them, trees can grow through them
        for (var tag : List.of(BlockTags.FLOWERS, BlockTags.SWORD_EFFICIENT, BlockTags.INSIDE_STEP_SOUND_BLOCKS,
                BlockTags.REPLACEABLE_BY_TREES, BlockTags.MINEABLE_WITH_HOE)) {
            tag(tag).add(NTBlocks.BLUEBELL_CLUSTER.get(), NTBlocks.PURPLE_BLUEBELL_CLUSTER.get());
        }
        NTBlocks.BIRD_FEEDERS.values().forEach(feeder -> tag(BlockTags.MINEABLE_WITH_AXE).add(feeder.get()));
        tag(BlockTags.MINEABLE_WITH_AXE).add(NTBlocks.MAPLE_SPOUT.get(), NTBlocks.WHITE_PUMPKIN.get(), NTBlocks.STRIPED_SQUASH.get());
        tag(BlockTags.SAPLINGS).add(NTBlocks.ORANGE_AUTUMNAL_PINE_SAPLING.get(), NTBlocks.YELLOW_AUTUMNAL_PINE_SAPLING.get(), NTBlocks.PAULOWNIA_SAPLING.get(), NTBlocks.WHITE_PAULOWNIA_SAPLING.get(), NTBlocks.VIOLET_PAULOWNIA_SAPLING.get(), NTBlocks.WISTERIA_SAPLING.get(), NTBlocks.WHITE_MYRTLE_SAPLING.get(), NTBlocks.RED_MYRTLE_SAPLING.get(), NTBlocks.PURPLE_MYRTLE_SAPLING.get());
        tag(BlockTags.LEAVES).add(NTBlocks.ORANGE_AUTUMNAL_LEAVES.get(), NTBlocks.YELLOW_AUTUMNAL_LEAVES.get(), NTBlocks.GOLDEN_ASPEN_LEAVES.get(), NTBlocks.FROSTED_SPRUCE_LEAVES.get(), NTBlocks.FRASER_FIR_LEAVES.get(), NTBlocks.RHODODENDRON_LEAVES.get(), NTBlocks.PAULOWNIA_LEAVES.get(), NTBlocks.WHITE_PAULOWNIA_LEAVES.get(), NTBlocks.VIOLET_PAULOWNIA_LEAVES.get(), NTBlocks.WISTERIA_LEAVES.get(), NTBlocks.WHITE_MYRTLE_LEAVES.get(), NTBlocks.RED_MYRTLE_LEAVES.get(), NTBlocks.PURPLE_MYRTLE_LEAVES.get(), NTBlocks.OLIVE_LEAVES.get());

        for (var pot : NTBlocks.POTTED_SAPLINGS) {
            tag(BlockTags.FLOWER_POTS).add(pot.get());
        }

        // --- WOOD LOOP ---
        for (NTWoodSet set : NTBlocks.WOOD_SETS) {
            tag(BlockTags.MINEABLE_WITH_AXE).add(set.log.get(), set.wood.get(), set.strippedLog.get(), set.strippedWood.get(), set.planks.get(), set.stairs.get(), set.slab.get(), set.fence.get(), set.fenceGate.get(), set.door.get(), set.trapdoor.get(), set.pressurePlate.get(), set.button.get(), set.sign.get(), set.wallSign.get(), set.hangingSign.get(), set.wallHangingSign.get());
            tag(BlockTags.LOGS_THAT_BURN).add(set.log.get(), set.wood.get(), set.strippedLog.get(), set.strippedWood.get());
            // IMPORTANT: "logs" is what leaves look for when they work out whether they are attached to a tree.
            // Without it, every leaf of these woods decays on its own.
            tag(BlockTags.LOGS).add(set.log.get(), set.wood.get(), set.strippedLog.get(), set.strippedWood.get());
            tag(BlockTags.OVERWORLD_NATURAL_LOGS).add(set.log.get());
            // vanilla puts the wooden stairs and slabs inside the general stairs and slabs tags too
            tag(BlockTags.STAIRS).add(set.stairs.get());
            tag(BlockTags.SLABS).add(set.slab.get());
            tag(BlockTags.ALL_SIGNS).add(set.sign.get(), set.wallSign.get());
            tag(BlockTags.ALL_HANGING_SIGNS).add(set.hangingSign.get(), set.wallHangingSign.get());
            tag(BlockTags.PLANKS).add(set.planks.get());
            tag(BlockTags.SAPLINGS).add(set.sapling.get());
            tag(BlockTags.LEAVES).add(set.leaves.get());
            tag(BlockTags.MINEABLE_WITH_HOE).add(set.leaves.get());
            tag(BlockTags.FENCE_GATES).add(set.fenceGate.get());
            tag(BlockTags.FENCES).add(set.fence.get());
            tag(BlockTags.DOORS).add(set.door.get());
            tag(BlockTags.TRAPDOORS).add(set.trapdoor.get());
            tag(BlockTags.BUTTONS).add(set.button.get());
            tag(BlockTags.PRESSURE_PLATES).add(set.pressurePlate.get());

            // The "wooden" tags make fences connect to vanilla fences and let these burn as furnace fuel
            tag(BlockTags.WOODEN_FENCES).add(set.fence.get());
            tag(BlockTags.WOODEN_STAIRS).add(set.stairs.get());
            tag(BlockTags.WOODEN_SLABS).add(set.slab.get());
            tag(BlockTags.WOODEN_DOORS).add(set.door.get());
            tag(BlockTags.WOODEN_TRAPDOORS).add(set.trapdoor.get());
            tag(BlockTags.WOODEN_PRESSURE_PLATES).add(set.pressurePlate.get());
            tag(BlockTags.WOODEN_BUTTONS).add(set.button.get());

            tag(BlockTags.STANDING_SIGNS).add(set.sign.get());
            tag(BlockTags.WALL_SIGNS).add(set.wallSign.get());
            tag(BlockTags.CEILING_HANGING_SIGNS).add(set.hangingSign.get());
            tag(BlockTags.WALL_HANGING_SIGNS).add(set.wallHangingSign.get());
        }
    }
}
