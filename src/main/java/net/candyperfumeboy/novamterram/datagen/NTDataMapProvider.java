package net.candyperfumeboy.novamterram.datagen;

import net.candyperfumeboy.novamterram.block.NTBlocks;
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
        // FURNACE FUELS
        // ==========================================
        this.builder(NeoForgeDataMaps.FURNACE_FUELS)
                .add(NTItems.LIGNITE_COAL.getId(), new FurnaceFuel(1200), false)
                .add(NTItems.SPRUCE_CONE.getId(), new FurnaceFuel(300), false)
                // Peat burns slowly, about half as long as coal; the block is four peat
                .add(NTItems.PEAT.getId(), new FurnaceFuel(800), false)
                .add(NTBlocks.PEAT.getId(), new FurnaceFuel(3200), false);

        // ==========================================
        // COMPOSTABLES
        // ==========================================
        var composters = this.builder(NeoForgeDataMaps.COMPOSTABLES);

        // --- Standard Wood Sets Loop ---
        for (NTWoodSet set : NTBlocks.WOOD_SETS) {
            composters.add(set.sapling.getId(), new Compostable(0.3F), false);
            composters.add(set.leaves.getId(), new Compostable(0.3F), false);
        }

        // --- Aegean Flora (Olive) ---
        composters.add(NTItems.OLIVE.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.OLIVE_LEAVES.getId(), new Compostable(0.3F), false);

        // --- Autumnal Pine (Orange & Yellow) ---
        composters.add(NTBlocks.ORANGE_AUTUMNAL_PINE_SAPLING.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.YELLOW_AUTUMNAL_PINE_SAPLING.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.ORANGE_AUTUMNAL_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.YELLOW_AUTUMNAL_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.GOLDEN_ASPEN_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.FROSTED_SPRUCE_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.FRASER_FIR_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.RHODODENDRON_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.BUNCHBERRY.getId(), new Compostable(0.65F), false);
        for (var plant : java.util.List.of(NTBlocks.COTTON_GRASS, NTBlocks.SUNDEW, NTBlocks.SNOWDROP, NTBlocks.VIOLET_CROCUS,
                NTBlocks.GOLDEN_CROCUS, NTBlocks.PASQUEFLOWER, NTBlocks.SIBERIAN_SQUILL, NTBlocks.COLTSFOOT,
                NTBlocks.RED_BANEBERRY, NTBlocks.LABRADOR_TEA)) {
            composters.add(plant.getId(), new Compostable(0.65F), false);
        }
        composters.add(NTBlocks.WILLOW_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.SILVERBIRCH_SAPLING.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.LINGONBERRY.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.FLAME_AZALEA.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.ORANGE_AUTUMNAL_LEAF_CARPET.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.YELLOW_AUTUMNAL_LEAF_CARPET.getId(), new Compostable(0.3F), false);

        // --- Paulownia ---
        composters.add(NTBlocks.PAULOWNIA_SAPLING.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.WHITE_PAULOWNIA_SAPLING.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.WHITE_PAULOWNIA_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.VIOLET_PAULOWNIA_SAPLING.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.VIOLET_PAULOWNIA_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.WISTERIA_SAPLING.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.WISTERIA_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.PAULOWNIA_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.PAULOWNIA_LEAF_CARPET.getId(), new Compostable(0.3F), false);

        // --- White Myrtle ---
        composters.add(NTBlocks.WHITE_MYRTLE_SAPLING.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.WHITE_MYRTLE_LEAVES.getId(), new Compostable(0.3F), false);

// --- Red Myrtle ---
        composters.add(NTBlocks.RED_MYRTLE_SAPLING.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.RED_MYRTLE_LEAVES.getId(), new Compostable(0.3F), false);

// --- Purple Myrtle ---
        composters.add(NTBlocks.PURPLE_MYRTLE_SAPLING.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.PURPLE_MYRTLE_LEAVES.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.MYRTLE_LEAF_CARPET.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.RED_MYRTLE_LEAF_CARPET.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.PURPLE_MYRTLE_LEAF_CARPET.getId(), new Compostable(0.3F), false);

        // --- Flowers (0.65F) & Petals (0.3F) ---
        composters.add(NTBlocks.HEATHER.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.HEATHER_PETALS.getId(), new Compostable(0.3F), false);

        composters.add(NTBlocks.LAVENDER.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.LAVENDER_PETALS.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.BLUEBELL.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.PURPLE_BLUEBELL.getId(), new Compostable(0.65F), false);

        composters.add(NTBlocks.ASTER.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.ASTER_PETALS.getId(), new Compostable(0.3F), false);

        composters.add(NTBlocks.TRILLIUM.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.THISTLE.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.GOLDENROD.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.SAFFRON_CROCUS.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.POMEGRANATE_SHRUB.getId(), new Compostable(0.5F), false);
        composters.add(NTBlocks.BLUEBERRY_BUSH.getId(), new Compostable(0.5F), false);
        composters.add(NTItems.BLUEBERRY.getId(), new Compostable(0.3F), false);
        composters.add(NTItems.MYRTLE_BERRY.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.BLUE_MOSS_BLOCK.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.HANGING_BLUE_LICHEN.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.BLUE_LICHEN.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.GLACIER_LILY.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.FROSTBELL.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.FROST_FERN.getId(), new Compostable(0.5F), false);
        composters.add(NTBlocks.FROST_LUPINE.getId(), new Compostable(0.65F), false);
        composters.add(NTItems.POMEGRANATE.getId(), new Compostable(0.5F), false);
        composters.add(NTItems.ALMOND.getId(), new Compostable(0.3F), false);
        composters.add(NTItems.PISTACHIO.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.CHANTERELLE.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.WHITE_PUMPKIN.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.STRIPED_SQUASH.getId(), new Compostable(0.65F), false);
        composters.add(NTItems.HICKORY_NUT.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.AUTUMN_CROCUS.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.BRACKEN.getId(), new Compostable(0.5F), false);
        composters.add(NTBlocks.GORSE.getId(), new Compostable(0.5F), false);
        composters.add(NTBlocks.CALIFORNIA_POPPY.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.SAGEBRUSH.getId(), new Compostable(0.5F), false);
        composters.add(NTBlocks.AGAVE.getId(), new Compostable(0.5F), false);
        composters.add(NTBlocks.DRY_GRASS.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.MAPLE_LEAF_CARPET.getId(), new Compostable(0.3F), false);
        composters.add(NTBlocks.BROMELIAD.getId(), new Compostable(0.65F), false);

        composters.add(NTBlocks.SILVER_SAGE.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.BLEEDING_HEART.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.IRIS.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.PURPLE_CONEFLOWER.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.WILD_COLUMBINE.getId(), new Compostable(0.65F), false);
        composters.add(NTBlocks.CARDINAL_FLOWER.getId(), new Compostable(0.65F), false);

    }
}
