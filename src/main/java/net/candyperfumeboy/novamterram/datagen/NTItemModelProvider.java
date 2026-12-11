package net.candyperfumeboy.novamterram.datagen;

import net.candyperfumeboy.novamterram.block.NTRockSet;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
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
        // --- MINERALS & ORES ---
        basicItem(NTItems.LIGNITE_COAL.get());
        basicItem(NTItems.OPAL.get()); basicItem(NTItems.RAW_OPAL.get());
        basicItem(NTItems.KYANITE.get()); basicItem(NTItems.RAW_KYANITE.get());
        basicItem(NTItems.JADEITE.get()); basicItem(NTItems.RAW_JADEITE.get());
        basicItem(NTItems.RHODOCHROSITE.get()); basicItem(NTItems.RAW_RHODOCHROSITE.get());
        basicItem(NTItems.RAW_IOLITE.get()); basicItem(NTItems.IOLITE.get());
        for (net.candyperfumeboy.novamterram.block.NTGem gem : NTBlocks.GEMS) {
            basicItem(gem.raw.get());
            basicItem(gem.cut.get());
            basicBlockItem(gem.cluster);
            if (gem.geode) {
                basicBlockItem(gem.smallBud);
                basicBlockItem(gem.mediumBud);
                basicBlockItem(gem.largeBud);
            }
        }
        basicItem(NTItems.BEAR_CLAW.get());
        basicItem(NTItems.OLIVE.get());
        basicItem(NTItems.MAPLE_SYRUP.get());
        basicItem(NTItems.MAPLE_SAP.get());
        basicItem(NTItems.BIRCH_SAP.get()); basicItem(NTItems.BIRCH_SYRUP.get());
        basicItem(NTItems.HICKORY_SAP.get()); basicItem(NTItems.HICKORY_SYRUP.get());
        basicItem(NTItems.SPRUCE_SAP.get()); basicItem(NTItems.SPRUCE_TIP_SYRUP.get());
        basicItem(NTItems.SAFFRON_THREADS.get());
        basicItem(NTItems.SAFFRON_STEW.get());
        basicItem(NTItems.HEATHER_HONEY.get());
        basicItem(NTItems.MYRTLE_BERRY.get());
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

        basicItem(NTItems.POMEGRANATE.get());
        basicItem(NTItems.BLUEBERRY.get());
        basicItem(NTItems.SPRUCE_CONE.get());
        basicBlockItem(NTBlocks.HANGING_BLUE_LICHEN);
        basicBlockItem(NTBlocks.GLACIER_LILY); basicBlockItem(NTBlocks.FROSTBELL); basicBlockItem(NTBlocks.FROST_FERN); basicBlockItem(NTBlocks.GLOWCAP);
        basicBlockItem(NTBlocks.BUNCHBERRY); basicBlockItem(NTBlocks.LINGONBERRY); basicBlockItem(NTBlocks.FLAME_AZALEA);
        withExistingParent("blueberry_bush", mcLoc("item/generated")).texture("layer0", modLoc("item/blueberry_bush"));
        basicItem(NTItems.ALMOND.get());
        basicItem(NTItems.PISTACHIO.get());
        withExistingParent("pomegranate_shrub", mcLoc("item/generated")).texture("layer0", modLoc("item/pomegranate_shrub"));
        basicItem(NTItems.HICKORY_NUT.get());
        basicItem(NTItems.SAUTEED_CHANTERELLE.get());
        basicBlockItem(NTBlocks.CHANTERELLE);
        withExistingParent("maple_spout", mcLoc("item/generated")).texture("layer0", modLoc("item/maple_spout"));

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
        saplingItem(NTBlocks.ORANGE_AUTUMNAL_PINE_SAPLING); saplingItem(NTBlocks.YELLOW_AUTUMNAL_PINE_SAPLING);
        saplingItem(NTBlocks.WHITE_PAULOWNIA_SAPLING); saplingItem(NTBlocks.VIOLET_PAULOWNIA_SAPLING); saplingItem(NTBlocks.WISTERIA_SAPLING);
        saplingItem(NTBlocks.PAULOWNIA_SAPLING); saplingItem(NTBlocks.PURPLE_MYRTLE_SAPLING); saplingItem(NTBlocks.WHITE_MYRTLE_SAPLING); saplingItem(NTBlocks.RED_MYRTLE_SAPLING);
        simpleBlockItemModel(NTBlocks.ORANGE_AUTUMNAL_LEAF_CARPET); simpleBlockItemModel(NTBlocks.MAPLE_LEAF_CARPET); simpleBlockItemModel(NTBlocks.YELLOW_AUTUMNAL_LEAF_CARPET);
        simpleBlockItemModel(NTBlocks.PAULOWNIA_LEAF_CARPET); simpleBlockItemModel(NTBlocks.MYRTLE_LEAF_CARPET);
        simpleBlockItemModel(NTBlocks.RED_MYRTLE_LEAF_CARPET); simpleBlockItemModel(NTBlocks.PURPLE_MYRTLE_LEAF_CARPET);
        simpleBlockItemModel(NTBlocks.OLIVE_LEAVES);
        podzolItem(NTBlocks.BLUE_PODZOL);
        basicBlockItem(NTBlocks.HEATHER); basicBlockItem(NTBlocks.LAVENDER); basicBlockItem(NTBlocks.ASTER); basicBlockItem(NTBlocks.BLUEBELL); basicBlockItem(NTBlocks.PURPLE_BLUEBELL);
        basicBlockItem(NTBlocks.GOLDENROD); basicBlockItem(NTBlocks.SAFFRON_CROCUS); basicBlockItem(NTBlocks.AUTUMN_CROCUS); basicBlockItem(NTBlocks.BRACKEN);
        basicBlockItem(NTBlocks.GORSE); basicBlockItem(NTBlocks.CALIFORNIA_POPPY); basicBlockItem(NTBlocks.SAGEBRUSH); basicBlockItem(NTBlocks.AGAVE); basicBlockItem(NTBlocks.DRY_GRASS);
        basicBlockItem(NTBlocks.THISTLE); basicBlockItem(NTBlocks.TRILLIUM); basicBlockItem(NTBlocks.BROMELIAD);
        basicBlockItem(NTBlocks.HEATHER_PETALS); basicBlockItem(NTBlocks.LAVENDER_PETALS); basicBlockItem(NTBlocks.ASTER_PETALS);
        basicBlockItem(NTBlocks.BLUEBELL_CLUSTER); basicBlockItem(NTBlocks.PURPLE_BLUEBELL_CLUSTER);
        basicBlockItem(NTBlocks.SILVER_SAGE); basicBlockItem(NTBlocks.BLEEDING_HEART);
        irisItem(NTBlocks.IRIS);
        basicBlockItem(NTBlocks.PURPLE_CONEFLOWER);
        basicBlockItem(NTBlocks.WILD_COLUMBINE);
        basicBlockItem(NTBlocks.CARDINAL_FLOWER);

    }

    // --- HELPERS ---
    public void irisItem(DeferredBlock<Block> block) { String name = block.getId().getPath(); withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("item/" + name)); }
    public void basicBlockItem(DeferredBlock<Block> block) { String name = block.getId().getPath(); withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("block/" + name)); }
    private ItemModelBuilder saplingItemModel(String name) { return withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("block/" + name)); }
    private ItemModelBuilder saplingItem(DeferredBlock<Block> item) { return saplingItemModel(item.getId().getPath()); }
    public void buttonItem(String name, String baseBlockName) { this.withExistingParent(name, mcLoc("block/button_inventory")).texture("texture", modLoc("block/" + baseBlockName)); }
    public void buttonItem(DeferredBlock<?> block, DeferredBlock<Block> baseBlock) { buttonItem(block.getId().getPath(), baseBlock.getId().getPath()); }
    public void fenceItem(String name, String baseBlockName) { this.withExistingParent(name, mcLoc("block/fence_inventory")).texture("texture", modLoc("block/" + baseBlockName)); }
    public void simpleBlockItemModel(DeferredBlock<Block> block) { String name = block.getId().getPath(); getBuilder(name).parent(new ModelFile.UncheckedModelFile(modLoc("block/" + name))); }
    public void fenceItem(DeferredBlock<?> block, DeferredBlock<Block> baseBlock) { fenceItem(block.getId().getPath(), baseBlock.getId().getPath()); }
    public void wallItem(DeferredBlock<?> block, DeferredBlock<Block> baseBlock) { this.withExistingParent(block.getId().getPath(), mcLoc("block/wall_inventory")).texture("wall", modLoc("block/" + baseBlock.getId().getPath())); }
    private void podzolItem(DeferredBlock<?> block) { String name = block.getId().getPath(); withExistingParent(name, mcLoc("block/cube_all")).texture("all", modLoc("block/" + name + "_side")); }
}
