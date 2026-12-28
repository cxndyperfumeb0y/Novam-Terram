package net.candyperfumeboy.novamterram.datagen;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTFlora;
import net.candyperfumeboy.novamterram.block.NTRockSet;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class NTBlockTagProvider extends BlockTagsProvider {
    public NTBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, NovamTerram.MOD_ID, existingFileHelper);
    }

    private static net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> vanillaBlockTag(String name) {
        return BlockTags.create(net.minecraft.resources.ResourceLocation.withDefaultNamespace(name));
    }

    static net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> commonBlock(String path) {
        return BlockTags.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", path));
    }

    /** Puts one of our sandstone blocks (found by its name) into a common sandstone tag; names that do not exist are skipped. */
    private void commonSandstone(String tagPath, String blockName) {
        var block = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, blockName));
        if (block != net.minecraft.world.level.block.Blocks.AIR) {
            tag(commonBlock(tagPath)).add(block);
        }
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // --- TEA KETTLE: the kettle and the fireplace are picked up with a pickaxe; the kettle sits over any of these heat sources ---
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(NTBlocks.COPPER_KETTLE.get(), NTBlocks.FIREPLACE.get());
        tag(net.candyperfumeboy.novamterram.brewing.NTBrewing.KETTLE_HEAT)
                .add(NTBlocks.FIREPLACE.get(), net.minecraft.world.level.block.Blocks.CAMPFIRE, net.minecraft.world.level.block.Blocks.SOUL_CAMPFIRE,
                        net.minecraft.world.level.block.Blocks.FURNACE, net.minecraft.world.level.block.Blocks.BLAST_FURNACE,
                        net.minecraft.world.level.block.Blocks.SMOKER, net.minecraft.world.level.block.Blocks.MAGMA_BLOCK);
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(NTBlocks.ROCK_SALT.get(), NTBlocks.EMBERSTONE.get(), NTBlocks.FOSSIL_STONE.get());
        tag(BlockTags.NEEDS_STONE_TOOL).add(NTBlocks.ROCK_SALT.get(), NTBlocks.EMBERSTONE.get(), NTBlocks.FOSSIL_STONE.get());
        // --- PICKAXE MINEABLE ---
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(NTBlocks.CUT_OLIVINE_SANDSTONE.get(), NTBlocks.OLIVINE_SANDSTONE.get(),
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
                .add(NTBlocks.OLIVINE_SAND.get(), NTBlocks.BLUE_PODZOL.get(), NTBlocks.RED_PODZOL.get(),
                        NTBlocks.SAFFRON_MOSS.get(), NTBlocks.AMBER_SAND.get(),
                        NTBlocks.WHITE_SAND.get());

        // --- HOE MINEABLE ---
        tag(BlockTags.MINEABLE_WITH_HOE)
                .add(NTBlocks.ORANGE_AUTUMNAL_LEAVES.get(), NTBlocks.YELLOW_AUTUMNAL_LEAVES.get(), NTBlocks.GOLDEN_ASPEN_LEAVES.get(),
                        NTBlocks.FROSTED_SPRUCE_LEAVES.get(), NTBlocks.FRASER_FIR_LEAVES.get(), NTBlocks.RHODODENDRON_LEAVES.get(),
                        NTBlocks.PAULOWNIA_LEAVES.get(), NTBlocks.WHITE_PAULOWNIA_LEAVES.get(), NTBlocks.VIOLET_PAULOWNIA_LEAVES.get(), NTBlocks.WISTERIA_LEAVES.get(), NTBlocks.JACARANDA_LEAVES.get(), NTBlocks.WHITE_MYRTLE_LEAVES.get(),
                        NTBlocks.RED_MYRTLE_LEAVES.get(),NTBlocks.PURPLE_MYRTLE_LEAVES.get(),
                        NTBlocks.OLIVE_LEAVES.get(), NTBlocks.OLIVE_HANGING.get(),
                        NTBlocks.BANANA_LEAVES.get(), NTBlocks.BANANA_HANGING.get());
        tag(BlockTags.MINEABLE_WITH_HOE).add(NTBlocks.OWL_NEST.get());
        tag(BlockTags.MINEABLE_WITH_AXE).add(NTBlocks.BANANA_STEM.get(), NTBlocks.INKCAP_BLOCK.get(), NTBlocks.DEATHCAP_BLOCK.get(),
                NTBlocks.AMBER_CAP_BLOCK.get(), NTBlocks.VIOLET_CAP_BLOCK.get(), NTBlocks.PEARL_CAP_BLOCK.get(), NTBlocks.WISP_CAP_BLOCK.get());
        // the small mushrooms of the Mushroom Fields are picked up by endermen like the vanilla ones
        tag(BlockTags.ENDERMAN_HOLDABLE).add(NTBlocks.AMBER_CAP.get(), NTBlocks.VIOLET_CAP.get(), NTBlocks.PEARL_CAP.get(), NTBlocks.WISP_CAP.get());
        // Spanish moss hangs and climbs like a vine
        tag(BlockTags.CLIMBABLE).add(NTBlocks.SPANISH_MOSS.get());
        tag(BlockTags.FALL_DAMAGE_RESETTING).add(NTBlocks.SPANISH_MOSS.get());
        tag(BlockTags.SWORD_EFFICIENT).add(NTBlocks.SPANISH_MOSS.get());
        tag(BlockTags.REPLACEABLE).add(NTBlocks.SPANISH_MOSS.get());

        // --- ROCKS ---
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
        // --- COMMON TAGS (so other mods, recipes and tools recognise our stones) ---
        for (NTRockSet rock : NTBlocks.ROCK_SETS) {
            tag(Tags.Blocks.STONES).add(rock.rock.get());
            tag(Tags.Blocks.COBBLESTONES).add(rock.cobble.get(), rock.mossyCobble.get());
        }

        // --- SAND & DIRT ---
        tag(BlockTags.SAND).add(NTBlocks.OLIVINE_SAND.get(), NTBlocks.AMBER_SAND.get(), NTBlocks.WHITE_SAND.get());
        tag(BlockTags.CAMEL_SAND_STEP_SOUND_BLOCKS).add(NTBlocks.OLIVINE_SAND.get(), NTBlocks.AMBER_SAND.get(), NTBlocks.WHITE_SAND.get());
        tag(BlockTags.DIRT).add(NTBlocks.BLUE_PODZOL.get(), NTBlocks.RED_PODZOL.get(), NTBlocks.SAFFRON_MOSS.get());

        // --- INFRASTRUCTURE ---
        tag(BlockTags.WALLS).add(NTBlocks.OLIVINE_SANDSTONE_WALL.get(), NTBlocks.AMBER_SANDSTONE_WALL.get(), NTBlocks.WHITE_SANDSTONE_WALL.get());
        tag(BlockTags.STAIRS).add(NTBlocks.SMOOTH_OLIVINE_SANDSTONE_STAIRS.get(), NTBlocks.SMOOTH_AMBER_SANDSTONE_STAIRS.get(), NTBlocks.SMOOTH_WHITE_SANDSTONE_STAIRS.get(), NTBlocks.OLIVINE_SANDSTONE_STAIRS.get(), NTBlocks.AMBER_SANDSTONE_STAIRS.get(), NTBlocks.WHITE_SANDSTONE_STAIRS.get());
        tag(BlockTags.SLABS).add(NTBlocks.SMOOTH_OLIVINE_SANDSTONE_SLAB.get(), NTBlocks.CUT_OLIVINE_SANDSTONE_SLAB.get(), NTBlocks.SMOOTH_AMBER_SANDSTONE_SLAB.get(), NTBlocks.CUT_AMBER_SANDSTONE_SLAB.get(), NTBlocks.SMOOTH_WHITE_SANDSTONE_SLAB.get(), NTBlocks.CUT_WHITE_SANDSTONE_SLAB.get(), NTBlocks.OLIVINE_SANDSTONE_SLAB.get(), NTBlocks.AMBER_SANDSTONE_SLAB.get(), NTBlocks.WHITE_SANDSTONE_SLAB.get());

        // --- FLORA ---
                tag(BlockTags.MINEABLE_WITH_SHOVEL).add(NTBlocks.PEAT.get());
        // Peat counts as soil, so saplings, flowers and trees can stand on them
        tag(BlockTags.DIRT).add(NTBlocks.PEAT.get());
        // Grasses, sedges, reeds and cushion plants are not flowers: bees ignore them, as they do vanilla grass
        java.util.Set<net.minecraft.world.level.block.Block> notFlowers = java.util.Set.of(NTBlocks.DRY_GRASS.get(), NTBlocks.COTTON_GRASS.get(),
                NTBlocks.BLUESTEM.get(), NTBlocks.PAMPAS_GRASS.get(), NTBlocks.CATTAIL.get(), NTBlocks.YARETA.get());
        for (NTFlora.Plant plant : NTFlora.all()) {
            if (notFlowers.contains(plant.block().get())) continue;
            switch (plant.kind()) {
                case CROSS, CROSS_CUSTOM -> tag(BlockTags.SMALL_FLOWERS).add(plant.block().get());
                case TALL -> tag(BlockTags.TALL_FLOWERS).add(plant.block().get());
                case BUSH -> tag(BlockTags.FLOWERS).add(plant.block().get());   // berry bushes are visited by bees too
                case SAPLING -> tag(BlockTags.SAPLINGS).add(plant.block().get());
                default -> { }
            }
        }
        // bees also work the blossoming trees
        tag(BlockTags.FLOWERS).add(NTBlocks.PAULOWNIA_LEAVES.get(), NTBlocks.WHITE_PAULOWNIA_LEAVES.get(), NTBlocks.VIOLET_PAULOWNIA_LEAVES.get(),
                NTBlocks.WISTERIA_LEAVES.get(), NTBlocks.JACARANDA_LEAVES.get(), NTBlocks.RHODODENDRON_LEAVES.get(),
                NTBlocks.WHITE_MYRTLE_LEAVES.get(), NTBlocks.RED_MYRTLE_LEAVES.get(), NTBlocks.PURPLE_MYRTLE_LEAVES.get());
        tag(BlockTags.MINEABLE_WITH_AXE).add(NTBlocks.WHITE_PUMPKIN.get(), NTBlocks.STRIPED_SQUASH.get(),
                NTBlocks.CARVED_WHITE_PUMPKIN.get(), NTBlocks.WHITE_JACK_O_LANTERN.get(), NTBlocks.CARVED_STRIPED_SQUASH.get(), NTBlocks.STRIPED_JACK_O_LANTERN.get());
        tag(BlockTags.LEAVES).add(NTBlocks.ORANGE_AUTUMNAL_LEAVES.get(), NTBlocks.YELLOW_AUTUMNAL_LEAVES.get(), NTBlocks.GOLDEN_ASPEN_LEAVES.get(), NTBlocks.FROSTED_SPRUCE_LEAVES.get(), NTBlocks.FRASER_FIR_LEAVES.get(), NTBlocks.RHODODENDRON_LEAVES.get(), NTBlocks.PAULOWNIA_LEAVES.get(), NTBlocks.WHITE_PAULOWNIA_LEAVES.get(), NTBlocks.VIOLET_PAULOWNIA_LEAVES.get(), NTBlocks.WISTERIA_LEAVES.get(), NTBlocks.JACARANDA_LEAVES.get(), NTBlocks.WHITE_MYRTLE_LEAVES.get(), NTBlocks.RED_MYRTLE_LEAVES.get(), NTBlocks.PURPLE_MYRTLE_LEAVES.get(), NTBlocks.OLIVE_LEAVES.get(), NTBlocks.BANANA_LEAVES.get());

        // petal carpets are flowers to the bees
        tag(BlockTags.FLOWERS).add(NTBlocks.ASTER_PETALS.get(), NTBlocks.HEATHER_PETALS.get(), NTBlocks.LAVENDER_PETALS.get());

        // --- GROUND ANIMALS CAN STAND ON: without these, vanilla and our animals never spawn on our own soils and rocks ---
        var soils = new net.minecraft.world.level.block.Block[]{NTBlocks.BLUE_PODZOL.get(), NTBlocks.RED_PODZOL.get(),
                NTBlocks.SAFFRON_MOSS.get(), NTBlocks.PEAT.get()};
        tag(vanillaBlockTag("animals_spawnable_on")).add(soils);
        tag(vanillaBlockTag("foxes_spawnable_on")).add(soils);
        tag(vanillaBlockTag("wolves_spawnable_on")).add(soils);
        tag(vanillaBlockTag("rabbits_spawnable_on")).add(soils).add(NTBlocks.OLIVINE_SAND.get(), NTBlocks.AMBER_SAND.get(), NTBlocks.WHITE_SAND.get());
        // goats climb on stone: every rock of ours is a goat's footing too
        for (NTRockSet rock : NTBlocks.ROCK_SETS) {
            tag(vanillaBlockTag("goats_spawnable_on")).add(rock.rock.get());
        }

        // --- COMMON ("c:") TAGS, so other mods and datapacks recognise our woods, stones and sands ---
        for (NTWoodSet set : NTBlocks.WOOD_SETS) {
            tag(commonBlock("stripped_logs")).add(set.strippedLog.get());
            tag(commonBlock("stripped_woods")).add(set.strippedWood.get());
            tag(commonBlock("fences")).add(set.fence.get());
            tag(commonBlock("fences/wooden")).add(set.fence.get());
            tag(commonBlock("fence_gates")).add(set.fenceGate.get());
            tag(commonBlock("fence_gates/wooden")).add(set.fenceGate.get());
        }
        for (NTRockSet rock : NTBlocks.ROCK_SETS) {
            tag(commonBlock("cobblestones/normal")).add(rock.cobble.get());
            tag(commonBlock("cobblestones/mossy")).add(rock.mossyCobble.get());
        }
        tag(commonBlock("sands")).add(NTBlocks.OLIVINE_SAND.get(), NTBlocks.AMBER_SAND.get(), NTBlocks.WHITE_SAND.get());
        for (String sand : java.util.List.of("olivine", "amber", "white")) {
            for (String name : java.util.List.of(sand + "_sandstone", "cut_" + sand + "_sandstone", "chiseled_" + sand + "_sandstone", "smooth_" + sand + "_sandstone")) {
                commonSandstone("sandstone/blocks", name);
            }
            for (String name : java.util.List.of(sand + "_sandstone_slab", "cut_" + sand + "_sandstone_slab", "smooth_" + sand + "_sandstone_slab")) {
                commonSandstone("sandstone/slabs", name);
            }
            for (String name : java.util.List.of(sand + "_sandstone_stairs", "smooth_" + sand + "_sandstone_stairs")) {
                commonSandstone("sandstone/stairs", name);
            }
        }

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
