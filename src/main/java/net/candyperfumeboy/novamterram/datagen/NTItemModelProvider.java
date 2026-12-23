package net.candyperfumeboy.novamterram.datagen;

import net.candyperfumeboy.novamterram.block.NTRockSet;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTFlora;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public class NTItemModelProvider extends ItemModelProvider {
    public NTItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, NovamTerram.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        trimOverlays();
        // --- MINERALS & ORES ---
        basicItem(NTItems.LIGNITE_COAL.get());
        for (net.candyperfumeboy.novamterram.block.NTGem gem : NTBlocks.GEMS) {
            basicItem(gem.raw.get());
            basicItem(gem.cut.get());
        }
        basicItem(NTItems.BEAR_CLAW.get());
        for (net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.Item> bucket : java.util.List.of(
                NTItems.PIKE_BUCKET, NTItems.PERCH_BUCKET, NTItems.ARAPAIMA_BUCKET, NTItems.SARDINE_BUCKET, NTItems.CLOWNFISH_BUCKET)) {
            basicItem(bucket.get());
        }
        for (net.candyperfumeboy.novamterram.entities.custom.fish.NTFish.Species fish : net.candyperfumeboy.novamterram.entities.custom.fish.NTFish.ALL) {
            basicItem(fish.bucket.get());
        }
        basicItem(NTItems.OLIVE.get());
        basicItem(NTItems.SAFFRON_THREADS.get());
        basicItem(NTItems.SAFFRON_STEW.get());
        basicItem(NTItems.WHITE_PUMPKIN_SOUP.get());
        basicItem(NTItems.STRIPED_SQUASH_SOUP.get());
        basicItem(NTItems.ROASTED_SQUASH_SEEDS.get());
        basicItem(NTItems.HEATHER_HONEY.get());
        basicItem(NTItems.MYRTLE_BERRY.get());
        basicItem(NTItems.GOAT_BELL.get());
        basicItem(NTItems.MYRTLE_TEA.get());
        basicItem(NTItems.MYRTLE_HONEY.get());
        basicItem(NTItems.LAVENDER_TEA.get());
        basicItem(NTItems.HEATHER_TEA.get());
        basicItem(NTItems.GOLDENROD_TEA.get());
        basicItem(NTItems.CONEFLOWER_TEA.get());
        basicItem(NTItems.COLUMBINE_TEA.get());
        basicItem(NTItems.FROSTBELL_TEA.get());
        basicItem(NTItems.SAFFRON_TEA.get());
        basicItem(NTItems.SAGE_TEA.get());
        basicItem(NTItems.LABRADOR_INFUSION.get());
        basicItem(NTItems.WINTERGREEN_TEA.get());
        basicItem(NTItems.ROSEMARY_TEA.get());
        basicItem(NTItems.GENTIAN_TEA.get());
        basicItem(NTItems.POPPY_TEA.get());
        basicItem(NTItems.THISTLE_TEA.get());
        basicItem(NTItems.SPRUCE_TIP_TEA.get());
        basicItem(NTItems.MARSH_TEA.get());
        basicItem(NTItems.BERRY_TEA.get());
        basicItem(NTItems.MEADOW_BLEND.get());
        basicItem(NTItems.HIGHLAND_BLEND.get());

        basicItem(NTItems.POMEGRANATE.get());
        basicItem(NTItems.PINEAPPLE.get());
        basicItem(NTItems.BANANA.get());
        basicItem(NTItems.PAPAYA.get());
        basicItem(NTItems.PASSION_FRUIT.get());
        basicItem(NTItems.CHOCOLATE_BAR.get());
        basicItem(NTItems.CHOCOLATE_BANANA.get());
        basicItem(NTItems.TROPICAL_FRUIT_BOWL.get());
        basicItem(NTItems.HOT_CHOCOLATE.get());
        basicItem(NTItems.PINEAPPLE_JUICE.get());
        basicItem(NTItems.BLUEBERRY.get());
        basicItem(NTItems.HUCKLEBERRY.get());
        basicItem(NTItems.CRANBERRY.get());
        basicItem(NTItems.LAVENDER_HONEY.get());
        basicItem(NTItems.GOLDENROD_HONEY.get());
        basicItem(NTItems.COLUMBINE_HONEY.get());
        basicItem(NTItems.BERRY_PIE.get());
        basicItem(NTItems.HONEYED_BERRIES.get());
        basicItem(NTItems.FORAGERS_STEW.get());
        basicItem(NTItems.SPRUCE_CONE.get());
        basicBlockItem(NTBlocks.HANGING_BLUE_LICHEN);
        basicBlockItem(NTBlocks.LAVENDER_WREATH);
        basicBlockItem(NTBlocks.GOLDENROD_WREATH);
        basicBlockItem(NTBlocks.HEATHER_WREATH);
        basicBlockItem(NTBlocks.GLOWCAP);

        basicItem(NTItems.ALMOND.get());
        basicItem(NTItems.PISTACHIO.get());
        basicItem(NTItems.HICKORY_NUT.get());
        basicItem(NTItems.SAUTEED_CHANTERELLE.get());
        basicBlockItem(NTBlocks.CHANTERELLE);

        // --- SANDSTONE SETS ---
        // Olivine
        this.withExistingParent("olivine_sandstone_wall", mcLoc("block/wall_inventory")).texture("wall", modLoc("block/olivine_sandstone_top"));
        // Amber
        this.withExistingParent("amber_sandstone_wall", mcLoc("block/wall_inventory")).texture("wall", modLoc("block/amber_sandstone_top"));
        // White
        this.withExistingParent("white_sandstone_wall", mcLoc("block/wall_inventory")).texture("wall", modLoc("block/white_sandstone_top"));

        // --- ROCKS (walls need their own inventory model) ---
        for (NTRockSet rock : NTBlocks.ROCK_SETS) {
            wallItem(rock.wall, rock.rock);
            wallItem(rock.cobbleWall, rock.cobble);
            wallItem(rock.mossyWall, rock.mossyCobble);
            wallItem(rock.brickWall, rock.bricks);
            wallItem(rock.polishedWall, rock.polished);
            wallItem(rock.tileWall, rock.tiles);
            wallItem(rock.mossyBrickWall, rock.mossyBricks);
            buttonItem(rock.button, rock.rock);
            buttonItem(rock.polishedButton, rock.polished);
        }

        // --- WOOD LOOP ---
        for (NTWoodSet set : NTBlocks.WOOD_SETS) {
            buttonItem(set.button, set.planks);
            fenceItem(set.fence, set.planks);
            basicItem(set.boat.get());
            basicItem(set.chestBoat.get());
            basicItem(set.signItem.get());
            basicItem(set.hangingSignItem.get());
            basicItem(set.door.asItem());
            saplingItemModel(set.sapling.getId().getPath());
        }

        // --- FLORA ---
        floraItems();

        basicItem(NTItems.PEAT_TURF.get());

        simpleBlockItemModel(NTBlocks.OLIVE_LEAVES);
        simpleBlockItemModel(NTBlocks.BANANA_LEAVES);
        simpleBlockItemModel(NTBlocks.BANANA_STEM);
        podzolItem(NTBlocks.BLUE_PODZOL);
        podzolItem(NTBlocks.RED_PODZOL);

    }

    // --- HELPERS ---
    /** Item models of every plant in NTFlora. (Tall plants get theirs together with their block state.) */
    private void floraItems() {
        for (NTFlora.Plant plant : NTFlora.all()) {
            String name = plant.name();
            switch (plant.kind()) {
                case CROSS, CROSS_CUSTOM, SAPLING, PETALS -> basicBlockItem(plant.block());
                case BUSH -> withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("item/" + name));
                case LEAF_CARPET, TINTED_CARPET -> simpleBlockItemModel(plant.block());
                case TALL -> { }
            }
        }
    }

    public void basicBlockItem(DeferredBlock<Block> block) { String name = block.getId().getPath(); withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("block/" + name)); }
    private ItemModelBuilder saplingItemModel(String name) { return withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("block/" + name)); }
    public void buttonItem(String name, String baseBlockName) { this.withExistingParent(name, mcLoc("block/button_inventory")).texture("texture", modLoc("block/" + baseBlockName)); }
    public void buttonItem(DeferredBlock<?> block, DeferredBlock<Block> baseBlock) { buttonItem(block.getId().getPath(), baseBlock.getId().getPath()); }
    public void fenceItem(String name, String baseBlockName) { this.withExistingParent(name, mcLoc("block/fence_inventory")).texture("texture", modLoc("block/" + baseBlockName)); }
    public void simpleBlockItemModel(DeferredBlock<Block> block) { String name = block.getId().getPath(); getBuilder(name).parent(new ModelFile.UncheckedModelFile(modLoc("block/" + name))); }
    public void fenceItem(DeferredBlock<?> block, DeferredBlock<Block> baseBlock) { fenceItem(block.getId().getPath(), baseBlock.getId().getPath()); }
    public void wallItem(DeferredBlock<?> block, DeferredBlock<Block> baseBlock) { this.withExistingParent(block.getId().getPath(), mcLoc("block/wall_inventory")).texture("wall", modLoc("block/" + baseBlock.getId().getPath())); }
    private void podzolItem(DeferredBlock<?> block) { String name = block.getId().getPath(); withExistingParent(name, mcLoc("block/cube_all")).texture("all", modLoc("block/" + name + "_side")); }

    /**
     * The model drawn on top of each vanilla armor piece that wears one of our trims (see TrimmedArmorModels):
     * item/trim_overlay/{slot}_{material}.json, and {slot}_{material}_leather.json for leather armor, which has
     * two dyed layers (left blank here) under the trim layer. The trim textures are made by the paletted atlas
     * at load time, so they are told to the file helper as generated.
     */
    private void trimOverlays() {
        for (String slot : new String[]{"helmet", "chestplate", "leggings", "boots"}) {
            for (String material : net.candyperfumeboy.novamterram.worldgen.NTTrimMaterials.names()) {
                net.minecraft.resources.ResourceLocation trim = net.minecraft.resources.ResourceLocation.withDefaultNamespace(
                        "trims/items/" + slot + "_trim_nt_" + material);
                this.existingFileHelper.trackGenerated(net.minecraft.resources.ResourceLocation.withDefaultNamespace(
                        "trims/items/" + slot + "_trim_nt_" + material), net.neoforged.neoforge.client.model.generators.ModelProvider.TEXTURE);
                withExistingParent("item/trim_overlay/" + slot + "_" + material, mcLoc("item/generated"))
                        .texture("layer0", trim);
                withExistingParent("item/trim_overlay/" + slot + "_" + material + "_leather", mcLoc("item/generated"))
                        .texture("layer0", modLoc("item/blank"))
                        .texture("layer1", modLoc("item/blank"))
                        .texture("layer2", trim);
            }
        }
    }
}
