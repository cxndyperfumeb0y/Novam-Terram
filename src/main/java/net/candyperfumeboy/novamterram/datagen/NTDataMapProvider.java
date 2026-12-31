package net.candyperfumeboy.novamterram.datagen;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTFlora;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import java.util.concurrent.CompletableFuture;


public class NTDataMapProvider extends DataMapProvider {
    protected NTDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        // ==========================================
        // VILLAGER TYPES (what villagers of each biome wear)
        // ==========================================
        var villagerTypes = this.builder(NeoForgeDataMaps.VILLAGER_TYPES);
        net.candyperfumeboy.novamterram.NovamTerram.villagerTypes().forEach((type, biomes) -> {
            for (var biome : biomes) {
                villagerTypes.add(biome.location(), new net.neoforged.neoforge.registries.datamaps.builtin.BiomeVillagerType(type), false);
            }
        });
        // ==========================================
        // FURNACE FUELS
        // ==========================================
        var fuels = this.builder(NeoForgeDataMaps.FURNACE_FUELS);
        fuels
                // Peat burns slowly, about half as long as coal; the block is four peat
                .add(NTItems.PEAT_TURF.getId(), new FurnaceFuel(800), false)
                .add(NTBlocks.PEAT.getId(), new FurnaceFuel(3200), false);
        // Dry plants burn briefly, like a sapling or a stick
        for (var dry : java.util.List.of(NTBlocks.DRY_GRASS, NTBlocks.BLUESTEM, NTBlocks.PAMPAS_GRASS, NTBlocks.SAGEBRUSH, NTBlocks.CATTAIL, NTBlocks.BEACH_GRASS)) {
            fuels.add(dry.getId(), new FurnaceFuel(100), false);
        }

        // ==========================================
        // COMPOSTABLES
        // ==========================================
        var composters = this.builder(NeoForgeDataMaps.COMPOSTABLES);

        // --- Standard Wood Sets Loop ---
        for (NTWoodSet set : NTBlocks.WOOD_SETS) {
            composters.add(set.sapling.getId(), new Compostable(0.3F), false);
            composters.add(set.leaves.getId(), new Compostable(0.3F), false);
        }

        // every plant of NTFlora, with the value given where it is registered
        for (NTFlora.Plant plant : NTFlora.all()) {
            composters.add(plant.block().getId(), new Compostable(plant.compost()), false);
        }

        // --- Aegean Flora (Olive) ---
        composters.add(NTItems.OLIVE.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.OLIVE_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.BANANA_LEAVES.getId(), new Compostable(0.3F), false);

        // --- Autumnal Pine (Orange & Yellow) ---
        composters.add(NTBlocks.ORANGE_AUTUMNAL_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.YELLOW_AUTUMNAL_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.GOLDEN_ASPEN_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.FROSTED_SPRUCE_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.FRASER_FIR_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.RHODODENDRON_LEAVES.getId(), new Compostable(0.3F), false);

        // --- Paulownia ---
        composters.add(NTBlocks.WHITE_PAULOWNIA_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.VIOLET_PAULOWNIA_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.WISTERIA_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.JACARANDA_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.PAULOWNIA_LEAVES.getId(), new Compostable(0.3F), false);

        // --- White Myrtle ---
        composters.add(NTBlocks.WHITE_MYRTLE_LEAVES.getId(), new Compostable(0.3F), false);

// --- Red Myrtle ---
        composters.add(NTBlocks.RED_MYRTLE_LEAVES.getId(), new Compostable(0.3F), false);

// --- Purple Myrtle ---
        composters.add(NTBlocks.PURPLE_MYRTLE_LEAVES.getId(), new Compostable(0.3F), false);

        // --- Flowers (0.65F) & Petals (0.3F) ---



        composters.add(NTItems.BLUEBERRY.getId(), new Compostable(0.3F), false);
        composters.add(NTItems.HUCKLEBERRY.getId(), new Compostable(0.3F), false);
        composters.add(NTItems.CRANBERRY.getId(), new Compostable(0.3F), false);
        composters.add(NTItems.MYRTLE_BERRY.getId(), new Compostable(0.3F), false);
        composters.add(NTItems.POMEGRANATE.getId(), new Compostable(0.5F), false);
        for (var fruit : java.util.List.of(NTItems.COCONUT, NTItems.COCONUT_FLESH, NTItems.PINEAPPLE, NTItems.BANANA, NTItems.PAPAYA, NTItems.PASSION_FRUIT)) {
            composters.add(fruit.getId(), new Compostable(0.5F), false);
        }
        composters.add(NTItems.CHOCOLATE_BAR.getId(), new Compostable(0.85F), false);
        composters.add(NTItems.BERRY_PIE.getId(), new Compostable(1.0F), false);
        composters.add(NTItems.BANANA_BREAD.getId(), new Compostable(0.85F), false);
        composters.add(NTItems.BERRY_JAM.getId(), new Compostable(0.65F), false);
        composters.add(NTItems.CHOCOLATE_BANANA.getId(), new Compostable(0.85F), false);
        composters.add(NTItems.HONEYED_BERRIES.getId(), new Compostable(0.5F), false);
        composters.add(NTItems.ALMOND.getId(), new Compostable(0.3F), false);
        composters.add(NTItems.PISTACHIO.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.CHANTERELLE.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.PORCINI.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.GLOWCAP.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.INKCAP.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.DEATHCAP.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.SPANISH_MOSS.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.INKCAP_BLOCK.getId(), new Compostable(0.85F), false);
        composters.add(NTBlocks.DEATHCAP_BLOCK.getId(), new Compostable(0.85F), false);
        for (var small : java.util.List.of(NTBlocks.AMBER_CAP, NTBlocks.VIOLET_CAP, NTBlocks.PEARL_CAP, NTBlocks.WISP_CAP)) {
            composters.add(small.getId(), new Compostable(0.65F), false);
        }
        for (var cap : java.util.List.of(NTBlocks.AMBER_CAP_BLOCK, NTBlocks.VIOLET_CAP_BLOCK, NTBlocks.PEARL_CAP_BLOCK, NTBlocks.WISP_CAP_BLOCK)) {
            composters.add(cap.getId(), new Compostable(0.85F), false);
        }
        composters.add(NTBlocks.WHITE_PUMPKIN.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.STRIPED_SQUASH.getId(), new Compostable(0.65F), false);
        composters.add(NTItems.HICKORY_NUT.getId(), new Compostable(0.3F), false);


    }
}
