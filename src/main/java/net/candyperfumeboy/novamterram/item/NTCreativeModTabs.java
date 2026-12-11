package net.candyperfumeboy.novamterram.item;

import net.candyperfumeboy.novamterram.block.NTRockSet;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import java.util.HashSet;
import java.util.Set;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class NTCreativeModTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NovamTerram.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> NOVAM_TERRAM_TAB =
            CREATIVE_MODE_TABS.register("novam_terram_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.novam_terram_tab"))
                    .icon(() -> new ItemStack(NTItems.OLIVE.get()))

                    .displayItems((parameters, tabOutput) -> {

                        // Remember everything that gets added below, so the catch-all at the end can find the rest.
                        Set<Item> shown = new HashSet<>();
                        CreativeModeTab.Output output = (stack, visibility) -> {
                            shown.add(stack.getItem());
                            tabOutput.accept(stack, visibility);
                        };

                        // --- MINERALS & ORES ---
                        // Every gem lists the same way: gem, rough gem, storage block, then its ores in every rock
                        gem(output, "opal", NTItems.OPAL.get(), NTItems.RAW_OPAL.get(), NTBlocks.OPAL_BLOCK.get());
                        gem(output, "iolite", NTItems.IOLITE.get(), NTItems.RAW_IOLITE.get(), NTBlocks.IOLITE_BLOCK.get());
                        gem(output, "kyanite", NTItems.KYANITE.get(), NTItems.RAW_KYANITE.get(), NTBlocks.KYANITE_BLOCK.get());
                        gem(output, "jadeite", NTItems.JADEITE.get(), NTItems.RAW_JADEITE.get(), NTBlocks.JADEITE_BLOCK.get());
                        gem(output, "rhodochrosite", NTItems.RHODOCHROSITE.get(), NTItems.RAW_RHODOCHROSITE.get(), NTBlocks.RHODOCHROSITE_BLOCK.get());
                        for (var gem : NTBlocks.GEMS) {
                            gem(output, gem.name, gem.cut.get(), gem.raw.get(), gem.block.get());
                        }
                        output.accept(NTBlocks.PEGMATITE.get());

                        output.accept(NTItems.LIGNITE_COAL.get());
                        output.accept(NTBlocks.LIGNITE_BLOCK.get());
                        output.accept(NTBlocks.LIGNITE_ORE.get());
                        output.accept(NTBlocks.DEEPSLATE_LIGNITE_ORE.get());
                        output.accept(NTBlocks.LIGNITE_NETHER_ORE.get());
                        output.accept(NTBlocks.LIGNITE_END_ORE.get());

                        // --- ROCKS ---
                        for (NTRockSet rock : NTBlocks.ROCK_SETS) {
                            output.accept(rock.rock.get());
                            output.accept(rock.cobble.get());
                            output.accept(rock.cobbleStairs.get());
                            output.accept(rock.cobbleSlab.get());
                            output.accept(rock.cobbleWall.get());
                            output.accept(rock.mossyCobble.get());
                            output.accept(rock.mossyStairs.get());
                            output.accept(rock.mossySlab.get());
                            output.accept(rock.mossyWall.get());
                            output.accept(rock.pillar.get());
                            output.accept(rock.tiles.get());
                            output.accept(rock.tileStairs.get());
                            output.accept(rock.tileSlab.get());
                            output.accept(rock.stairs.get());
                            output.accept(rock.slab.get());
                            output.accept(rock.wall.get());
                            output.accept(rock.polished.get());
                            output.accept(rock.polishedStairs.get());
                            output.accept(rock.polishedSlab.get());
                            output.accept(rock.bricks.get());
                            output.accept(rock.brickStairs.get());
                            output.accept(rock.brickSlab.get());
                            output.accept(rock.brickWall.get());
                            output.accept(rock.chiseled.get());
                            output.accept(rock.polishedWall.get());
                            output.accept(rock.tileWall.get());
                            output.accept(rock.crackedBricks.get());
                            output.accept(rock.crackedTiles.get());
                            output.accept(rock.mossyBricks.get());
                            output.accept(rock.mossyBrickStairs.get());
                            output.accept(rock.mossyBrickSlab.get());
                            output.accept(rock.mossyBrickWall.get());
                            output.accept(rock.button.get());
                            output.accept(rock.pressurePlate.get());
                            output.accept(rock.polishedButton.get());
                            output.accept(rock.polishedPressurePlate.get());
                        }

                        // --- SANDS, SOILS & STONE ---
                        output.accept(NTBlocks.BLUE_PODZOL.get());
                        output.accept(NTBlocks.SAFFRON_MOSS.get());

                        // Olivine Set
                        output.accept(NTBlocks.OLIVINE_SAND.get());
                        output.accept(NTBlocks.OLIVINE_SANDSTONE.get());
                        output.accept(NTBlocks.CUT_OLIVINE_SANDSTONE.get());
                        output.accept(NTBlocks.CHISELED_OLIVINE_SANDSTONE.get());
                        output.accept(NTBlocks.OLIVINE_SANDSTONE_STAIRS.get());
                        output.accept(NTBlocks.OLIVINE_SANDSTONE_SLAB.get());
                        output.accept(NTBlocks.OLIVINE_SANDSTONE_WALL.get());
                        output.accept(NTBlocks.SMOOTH_OLIVINE_SANDSTONE.get());
                        output.accept(NTBlocks.SMOOTH_OLIVINE_SANDSTONE_STAIRS.get());
                        output.accept(NTBlocks.SMOOTH_OLIVINE_SANDSTONE_SLAB.get());
                        output.accept(NTBlocks.CUT_OLIVINE_SANDSTONE_SLAB.get());

                        // Amber Set
                        output.accept(NTBlocks.AMBER_SAND.get());
                        output.accept(NTBlocks.AMBER_SANDSTONE.get());
                        output.accept(NTBlocks.CUT_AMBER_SANDSTONE.get());
                        output.accept(NTBlocks.CHISELED_AMBER_SANDSTONE.get());
                        output.accept(NTBlocks.AMBER_SANDSTONE_STAIRS.get());
                        output.accept(NTBlocks.AMBER_SANDSTONE_SLAB.get());
                        output.accept(NTBlocks.AMBER_SANDSTONE_WALL.get());
                        output.accept(NTBlocks.SMOOTH_AMBER_SANDSTONE.get());
                        output.accept(NTBlocks.SMOOTH_AMBER_SANDSTONE_STAIRS.get());
                        output.accept(NTBlocks.SMOOTH_AMBER_SANDSTONE_SLAB.get());
                        output.accept(NTBlocks.CUT_AMBER_SANDSTONE_SLAB.get());
                        output.accept(NTBlocks.PETRIFIED_CACTUS.get());

                        // White Sand/Sandstone Set
                        output.accept(NTBlocks.WHITE_SAND.get());
                        output.accept(NTBlocks.WHITE_SANDSTONE.get());
                        output.accept(NTBlocks.CUT_WHITE_SANDSTONE.get());
                        output.accept(NTBlocks.CHISELED_WHITE_SANDSTONE.get());
                        output.accept(NTBlocks.WHITE_SANDSTONE_STAIRS.get());
                        output.accept(NTBlocks.WHITE_SANDSTONE_SLAB.get());
                        output.accept(NTBlocks.WHITE_SANDSTONE_WALL.get());
                        output.accept(NTBlocks.SMOOTH_WHITE_SANDSTONE.get());
                        output.accept(NTBlocks.SMOOTH_WHITE_SANDSTONE_STAIRS.get());
                        output.accept(NTBlocks.SMOOTH_WHITE_SANDSTONE_SLAB.get());
                        output.accept(NTBlocks.CUT_WHITE_SANDSTONE_SLAB.get());

                        // --- WOOD SETS ---
                        for (NTWoodSet wood : NTBlocks.WOOD_SETS) {
                            output.accept(wood.log);
                            output.accept(wood.wood);
                            output.accept(wood.strippedLog);
                            output.accept(wood.strippedWood);
                            output.accept(wood.planks);
                            output.accept(wood.stairs);
                            output.accept(wood.slab);
                            output.accept(wood.fence);
                            output.accept(wood.fenceGate);
                            output.accept(wood.door);
                            output.accept(wood.trapdoor);
                            output.accept(wood.pressurePlate);
                            output.accept(wood.button);
                            output.accept(wood.leaves);
                            output.accept(wood.sapling);
                            output.accept(wood.signItem);
                            output.accept(wood.hangingSignItem);
                            output.accept(wood.boat);
                            output.accept(wood.chestBoat);
                        }

                        // --- SPECIAL TREES ---
                        output.accept(NTBlocks.ORANGE_AUTUMNAL_LEAVES.get());
                        output.accept(NTBlocks.ORANGE_AUTUMNAL_PINE_SAPLING.get());
                        output.accept(NTBlocks.ORANGE_AUTUMNAL_LEAF_CARPET.get());
                        output.accept(NTBlocks.MAPLE_LEAF_CARPET.get());
                        output.accept(NTItems.MAPLE_SYRUP.get());
                        output.accept(NTItems.MAPLE_SAP.get());
                        output.accept(NTItems.BIRCH_SAP.get());
                        output.accept(NTItems.BIRCH_SYRUP.get());
                        output.accept(NTItems.HICKORY_SAP.get());
                        output.accept(NTItems.HICKORY_SYRUP.get());
                        output.accept(NTItems.SPRUCE_SAP.get());
                        output.accept(NTItems.SPRUCE_TIP_SYRUP.get());
                        output.accept(NTBlocks.MAPLE_SPOUT.get());
                        output.accept(NTBlocks.MAPLE_SYRUP_BLOCK.get());
                        output.accept(NTBlocks.CHANTERELLE_ITEM.get());
                        output.accept(NTItems.SAUTEED_CHANTERELLE.get());
                        output.accept(NTItems.MYRTLE_BERRY.get());
                        output.accept(NTItems.MYRTLE_HONEY.get());
                        output.accept(NTItems.HEATHER_HONEY.get());
                        output.accept(NTItems.LAVENDER_TEA.get());
                        output.accept(NTItems.HEATHER_TEA.get());
                        output.accept(NTItems.GOLDENROD_TEA.get());
                        output.accept(NTItems.CONEFLOWER_TEA.get());
                        output.accept(NTItems.COLUMBINE_TEA.get());
                        output.accept(NTItems.FROSTBELL_TEA.get());
                        output.accept(NTItems.SAFFRON_TEA.get());
                        output.accept(NTItems.SAGE_TEA.get());
                        output.accept(NTItems.MYRTLE_TEA.get());
                        output.accept(NTItems.HICKORY_NUT.get());
                        output.accept(NTBlocks.WHITE_PUMPKIN.get());
                        output.accept(NTBlocks.STRIPED_SQUASH.get());

                        output.accept(NTBlocks.YELLOW_AUTUMNAL_LEAVES.get());
                        output.accept(NTBlocks.GOLDEN_ASPEN_LEAVES.get());
                        output.accept(NTBlocks.FROSTED_SPRUCE_LEAVES.get());
                        output.accept(NTBlocks.FRASER_FIR_LEAVES.get());
                        output.accept(NTBlocks.RHODODENDRON_LEAVES.get());
                        output.accept(NTBlocks.BUNCHBERRY.get());
                        output.accept(NTBlocks.LINGONBERRY.get());
                        output.accept(NTBlocks.FLAME_AZALEA.get());
                        output.accept(NTBlocks.YELLOW_AUTUMNAL_PINE_SAPLING.get());
                        output.accept(NTBlocks.YELLOW_AUTUMNAL_LEAF_CARPET.get());

                        output.accept(NTBlocks.PAULOWNIA_LEAVES.get());
                        output.accept(NTBlocks.PAULOWNIA_SAPLING.get());
                        output.accept(NTBlocks.WHITE_PAULOWNIA_LEAVES.get());
                        output.accept(NTBlocks.WHITE_PAULOWNIA_SAPLING.get());
                        output.accept(NTBlocks.VIOLET_PAULOWNIA_LEAVES.get());
                        output.accept(NTBlocks.VIOLET_PAULOWNIA_SAPLING.get());
                        output.accept(NTBlocks.WISTERIA_LEAVES.get());
                        output.accept(NTBlocks.WISTERIA_SAPLING.get());
                        output.accept(NTBlocks.PAULOWNIA_LEAF_CARPET.get());

                        output.accept(NTBlocks.WHITE_MYRTLE_LEAVES.get());
                        output.accept(NTBlocks.WHITE_MYRTLE_SAPLING.get());
                        output.accept(NTBlocks.RED_MYRTLE_LEAVES.get());
                        output.accept(NTBlocks.RED_MYRTLE_SAPLING.get());
                        output.accept(NTBlocks.PURPLE_MYRTLE_LEAVES.get());
                        output.accept(NTBlocks.PURPLE_MYRTLE_SAPLING.get());
                        output.accept(NTBlocks.MYRTLE_LEAF_CARPET.get());
                        output.accept(NTBlocks.RED_MYRTLE_LEAF_CARPET.get());
                        output.accept(NTBlocks.PURPLE_MYRTLE_LEAF_CARPET.get());

                        output.accept(NTBlocks.OLIVE_LEAVES.get());
                        output.accept(NTItems.OLIVE.get());

                        // --- FOLIAGE ---
                        output.accept(NTBlocks.LAVENDER.get());
                        output.accept(NTBlocks.LAVENDER_PETALS.get());
                        output.accept(NTBlocks.HEATHER.get());
                        output.accept(NTBlocks.HEATHER_PETALS.get());
                        output.accept(NTBlocks.ASTER.get());
                        output.accept(NTBlocks.ASTER_PETALS.get());
                        output.accept(NTBlocks.TRILLIUM.get());
                        output.accept(NTBlocks.THISTLE.get());
                        output.accept(NTBlocks.GOLDENROD.get());
                        output.accept(NTBlocks.SAFFRON_CROCUS.get());
                        output.accept(NTBlocks.BLUE_MOSS_BLOCK.get());
                        output.accept(NTBlocks.BLUE_LICHEN.get());
                        output.accept(NTBlocks.HANGING_BLUE_LICHEN.get());
                        output.accept(NTItems.SPRUCE_CONE.get());
                        output.accept(NTBlocks.GLACIER_LILY.get());
                        output.accept(NTBlocks.FROSTBELL.get());
                        output.accept(NTBlocks.FROST_FERN.get());
                        output.accept(NTBlocks.GLOWCAP.get());
                        output.accept(NTBlocks.FROST_LUPINE.get());
                        output.accept(NTBlocks.BLUEBERRY_BUSH.get());
                        output.accept(NTItems.BLUEBERRY.get());
                        output.accept(NTItems.SAFFRON_THREADS.get());
                        output.accept(NTItems.SAFFRON_STEW.get());
                        output.accept(NTBlocks.POMEGRANATE_SHRUB.get());
                        output.accept(NTItems.POMEGRANATE.get());
                        output.accept(NTItems.ALMOND.get());
                        output.accept(NTItems.PISTACHIO.get());
                        output.accept(NTBlocks.AUTUMN_CROCUS.get());
                        output.accept(NTBlocks.BRACKEN.get());
                        output.accept(NTBlocks.GORSE.get());
                        output.accept(NTBlocks.CALIFORNIA_POPPY.get());
                        output.accept(NTBlocks.SAGEBRUSH.get());
                        output.accept(NTBlocks.AGAVE.get());
                        output.accept(NTBlocks.DRY_GRASS.get());
                        output.accept(NTBlocks.BROMELIAD.get());
                        output.accept(NTBlocks.SILVER_SAGE.get());
                        output.accept(NTBlocks.IRIS.get());
                        output.accept(NTBlocks.BLEEDING_HEART.get());
                        output.accept(NTBlocks.PURPLE_CONEFLOWER.get());
                        output.accept(NTBlocks.WILD_COLUMBINE.get());
                        output.accept(NTBlocks.CARDINAL_FLOWER.get());
                        output.accept(NTBlocks.BLUEBELL.get());
                        output.accept(NTBlocks.PURPLE_BLUEBELL.get());
                        output.accept(NTBlocks.BLUEBELL_CLUSTER.get());
                        output.accept(NTBlocks.PURPLE_BLUEBELL_CLUSTER.get());

                        // --- MOB DROPS & SPAWN EGGS ---
                        output.accept(NTItems.BEAR_CLAW.get());
                        output.accept(NTItems.SILVER_FOX_SPAWN_EGG.get());
                        output.accept(NTItems.DESERT_FOX_SPAWN_EGG.get());

                        output.accept(NTItems.SPECTACLED_BEAR_SPAWN_EGG.get());
                        output.accept(NTItems.BROWN_BEAR_SPAWN_EGG.get());
                        output.accept(NTItems.SONGBIRD_SPAWN_EGG.get());
                        output.accept(NTItems.FAUN_SPAWN_EGG.get());
                        output.accept(NTItems.HYENA_SPAWN_EGG.get());

                        // --- EVERYTHING ELSE ---
                        // Any item of the mod that is not listed above lands here automatically, so a new block or item
                        // can never be forgotten. Move it up into a proper section whenever you like.
                        for (DeferredHolder<Item, ? extends Item> entry : NTItems.ITEMS.getEntries()) {
                            if (!shown.contains(entry.get())) output.accept(entry.get());
                        }
                    }).build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }

    /** One gem's entries: the gem, the rough gem, the storage block, then every ore of that gem (stone, deepslate and host rocks). */
    private static void gem(CreativeModeTab.Output output, String name, Item cut, Item raw, Block block) {
        output.accept(cut);
        output.accept(raw);
        output.accept(block);
        for (var entry : NTBlocks.BLOCKS.getEntries()) {
            String path = entry.getId().getPath();
            if (path.equals(name + "_ore") || path.endsWith("_" + name + "_ore")) {
                output.accept(entry.get());
            }
        }
    }
}
