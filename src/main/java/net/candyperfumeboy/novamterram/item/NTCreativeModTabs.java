package net.candyperfumeboy.novamterram.item;

import net.candyperfumeboy.novamterram.block.NTRockSet;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTFlora;
import net.candyperfumeboy.novamterram.entities.custom.fish.NTFish;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import java.util.HashSet;
import java.util.Set;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class NTCreativeModTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NovamTerram.MOD_ID);

    /**
     * The one Novam Terram tab, in this order: geology (rocks, sands, soils), wood, leaves and saplings,
     * flora, then food in five groups (fruit/nuts/berries, gourds, cooking, honey, drinks and teas), mob drops, spawn eggs
     * (land, birds, water) and finally every fish egg and bucket. Anything not listed lands at the very end on its own.
     */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> NOVAM_TERRAM_TAB =
            CREATIVE_MODE_TABS.register("novam_terram_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.novam_terram_tab"))
                    .icon(() -> new ItemStack(NTBlocks.MARBLE.polished.get()))
                    .displayItems((parameters, tabOutput) -> {

                        // Remember everything that gets added, so the catch-all at the end can find the rest.
                        Set<Item> shown = new HashSet<>();
                        CreativeModeTab.Output output = (stack, visibility) -> {
                            if (shown.add(stack.getItem())) tabOutput.accept(stack, visibility);
                        };

                        // --- 1. GEOLOGY ---
                        geology(output);

                        // --- 2. WOOD: log to boat, one tree at a time ---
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
                            output.accept(wood.signItem);
                            output.accept(wood.hangingSignItem);
                            output.accept(wood.boat);
                            output.accept(wood.chestBoat);
                        }

                        // --- 3. LEAVES & SAPLINGS ---
                        for (NTWoodSet wood : NTBlocks.WOOD_SETS) {
                            output.accept(wood.leaves);
                            output.accept(wood.sapling);
                        }
                        output.accept(NTBlocks.ORANGE_AUTUMNAL_LEAVES.get());
                        output.accept(NTBlocks.YELLOW_AUTUMNAL_LEAVES.get());
                        output.accept(NTBlocks.GOLDEN_ASPEN_LEAVES.get());
                        output.accept(NTBlocks.FROSTED_SPRUCE_LEAVES.get());
                        output.accept(NTBlocks.FRASER_FIR_LEAVES.get());
                        output.accept(NTBlocks.RHODODENDRON_LEAVES.get());
                        output.accept(NTBlocks.PAULOWNIA_LEAVES.get());
                        output.accept(NTBlocks.WHITE_PAULOWNIA_LEAVES.get());
                        output.accept(NTBlocks.VIOLET_PAULOWNIA_LEAVES.get());
                        output.accept(NTBlocks.WISTERIA_LEAVES.get());
                        output.accept(NTBlocks.JACARANDA_LEAVES.get());
                        output.accept(NTBlocks.WHITE_MYRTLE_LEAVES.get());
                        output.accept(NTBlocks.RED_MYRTLE_LEAVES.get());
                        output.accept(NTBlocks.PURPLE_MYRTLE_LEAVES.get());
                        output.accept(NTBlocks.OLIVE_LEAVES.get());
                        output.accept(NTBlocks.BANANA_STEM.get());
                        output.accept(NTBlocks.BANANA_LEAVES.get());

                        // --- 4. GROUND COVER & FLORA ---
                        output.accept(NTItems.PEAT_TURF.get());
                        // the mushrooms, together
                        output.accept(NTBlocks.PORCINI.get());
                        output.accept(NTBlocks.CHANTERELLE_ITEM.get());
                        output.accept(NTBlocks.GLOWCAP.get());
                        output.accept(NTBlocks.INKCAP_ITEM.get());
                        output.accept(NTBlocks.DEATHCAP_ITEM.get());
                        output.accept(NTBlocks.INKCAP_BLOCK.get());
                        output.accept(NTBlocks.DEATHCAP_BLOCK.get());
                        // the mushroom fields' own mushrooms (update 140), small and giant
                        output.accept(NTBlocks.AMBER_CAP_ITEM.get());
                        output.accept(NTBlocks.VIOLET_CAP_ITEM.get());
                        output.accept(NTBlocks.PEARL_CAP_ITEM.get());
                        output.accept(NTBlocks.WISP_CAP_ITEM.get());
                        output.accept(NTBlocks.AMBER_CAP_BLOCK.get());
                        output.accept(NTBlocks.VIOLET_CAP_BLOCK.get());
                        output.accept(NTBlocks.PEARL_CAP_BLOCK.get());
                        output.accept(NTBlocks.WISP_CAP_BLOCK.get());
                        output.accept(NTBlocks.SPANISH_MOSS.get());
                        // Every plant of NTFlora, in the order it is registered in NTBlocks.
                        for (NTFlora.Plant plant : NTFlora.all()) {
                            output.accept(plant.block().get());
                        }

                        // --- 5. FRUIT, NUTS & BERRIES ---
                        for (var item : new Item[]{
                                NTItems.OLIVE.get(), NTItems.HICKORY_NUT.get(), NTItems.ALMOND.get(), NTItems.PISTACHIO.get(),
                                NTItems.POMEGRANATE.get(), NTItems.PINEAPPLE.get(), NTItems.BANANA.get(), NTItems.PAPAYA.get(),
                                NTItems.PASSION_FRUIT.get(), NTItems.BLUEBERRY.get(), NTItems.CRANBERRY.get(), NTItems.HUCKLEBERRY.get(),
                                NTItems.MYRTLE_BERRY.get(), NTItems.SAFFRON_THREADS.get()}) {
                            output.accept(item);
                        }

                        // --- 6. GOURDS ---
                        output.accept(NTBlocks.WHITE_PUMPKIN.get());
                        output.accept(NTBlocks.CARVED_WHITE_PUMPKIN.get());
                        output.accept(NTBlocks.WHITE_JACK_O_LANTERN.get());
                        output.accept(NTBlocks.STRIPED_SQUASH.get());
                        output.accept(NTBlocks.CARVED_STRIPED_SQUASH.get());
                        output.accept(NTBlocks.STRIPED_JACK_O_LANTERN.get());

                        // --- 7. COOKING: the kettle and fireplace first ---
                        output.accept(NTBlocks.COPPER_KETTLE.get());
                        output.accept(NTBlocks.FIREPLACE.get());
                        for (var item : new Item[]{
                                NTItems.CHOCOLATE_BAR.get(), NTItems.CHOCOLATE_BANANA.get(), NTItems.TROPICAL_FRUIT_BOWL.get(),
                                NTItems.ROASTED_SQUASH_SEEDS.get(), NTItems.SAUTEED_CHANTERELLE.get(), NTItems.HONEYED_BERRIES.get(),
                                NTItems.BERRY_PIE.get(), NTItems.FORAGERS_STEW.get(), NTItems.SAFFRON_STEW.get(),
                                NTItems.WHITE_PUMPKIN_SOUP.get(), NTItems.STRIPED_SQUASH_SOUP.get()}) {
                            output.accept(item);
                        }

                        output.accept(NTItems.BANANA_BREAD.get());
                        output.accept(NTItems.BERRY_JAM.get());
                        for (var pattern : NTItems.VILLAGE_PATTERNS.values()) {
                            output.accept(pattern.get());
                        }

                        // --- 8. HONEY ---
                        for (var item : new Item[]{
                                NTItems.LAVENDER_HONEY.get(), NTItems.HEATHER_HONEY.get(), NTItems.GOLDENROD_HONEY.get(),
                                NTItems.COLUMBINE_HONEY.get(), NTItems.MYRTLE_HONEY.get()}) {
                            output.accept(item);
                        }

                        // --- 9. DRINKS: hot chocolate and juice, then the teas ---
                        for (var item : new Item[]{
                                NTItems.HOT_CHOCOLATE.get(), NTItems.PINEAPPLE_JUICE.get(),
                                NTItems.LAVENDER_TEA.get(), NTItems.HEATHER_TEA.get(), NTItems.GOLDENROD_TEA.get(),
                                NTItems.CONEFLOWER_TEA.get(), NTItems.COLUMBINE_TEA.get(), NTItems.FROSTBELL_TEA.get(),
                                NTItems.SAFFRON_TEA.get(), NTItems.SAGE_TEA.get(), NTItems.MYRTLE_TEA.get(),
                                NTItems.ROSEMARY_TEA.get(),
                                NTItems.GENTIAN_TEA.get(), NTItems.POPPY_TEA.get(), NTItems.THISTLE_TEA.get(),
                                NTItems.MARSH_TEA.get(), NTItems.BERRY_TEA.get(),
                                NTItems.MEADOW_BLEND.get(), NTItems.HIGHLAND_BLEND.get()}) {
                            output.accept(item);
                        }

                        // --- 10. MOB DROPS ---
                        output.accept(NTItems.BEAR_CLAW.get());
                        output.accept(NTItems.GOAT_BELL.get());

                        // --- 11. SPAWN EGGS: land animals, birds, then the water ---
                        for (var item : new Item[]{
                                NTItems.SILVER_FOX_SPAWN_EGG.get(), NTItems.DESERT_FOX_SPAWN_EGG.get(),
                                NTItems.BROWN_BEAR_SPAWN_EGG.get(), NTItems.SPECTACLED_BEAR_SPAWN_EGG.get(), NTItems.SUN_BEAR_SPAWN_EGG.get(),
                                NTItems.HYENA_SPAWN_EGG.get(), NTItems.FAUN_SPAWN_EGG.get(), NTItems.SONGBIRD_SPAWN_EGG.get(), NTItems.OWL_SPAWN_EGG.get(),
                                NTItems.SEAL_SPAWN_EGG.get(), NTItems.DAPPLED_MOOSHROOM_SPAWN_EGG.get(), NTItems.RIVER_DOLPHIN_SPAWN_EGG.get()}) {
                            output.accept(item);
                        }

                        // --- 12. FISH: every species' spawn egg, then every fish bucket (order of the NTFish table) ---
                        for (NTFish.Species fish : NTFish.ALL) {
                            output.accept(fish.egg.get());
                        }
                        for (NTFish.Species fish : NTFish.ALL) {
                            output.accept(fish.bucket.get());
                        }

                        // --- EVERYTHING ELSE ---
                        // Any item of the mod that is not listed above lands here automatically, so a new block or item
                        // can never be forgotten. Move it up into a proper section whenever you like.
                        for (DeferredHolder<Item, ? extends Item> entry : NTItems.ITEMS.getEntries()) {
                            output.accept(entry.get());
                        }
                    }).build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }

    private static void geology(CreativeModeTab.Output output) {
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
        output.accept(NTBlocks.RED_PODZOL.get());
        output.accept(NTBlocks.SAFFRON_MOSS.get());
        output.accept(NTBlocks.PEAT.get());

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

    }
}
