package net.candyperfumeboy.novamterram.datagen;

import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTRockSet;
import net.candyperfumeboy.novamterram.block.custom.OliveHangingBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.*;
import java.util.List;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public class NTBlockStateProvider extends BlockStateProvider {
    public NTBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, NovamTerram.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        // --- MINERALS & ORES ---
        blockWithItem(NTBlocks.LIGNITE_BLOCK);
        blockWithItem(NTBlocks.OPAL_BLOCK);
        blockWithItem(NTBlocks.OPAL_ORE);
        blockWithItem(NTBlocks.RHODOCHROSITE_BLOCK);
        blockWithItem(NTBlocks.RHODOCHROSITE_ORE);
        blockWithItem(NTBlocks.JADEITE_BLOCK);
        blockWithItem(NTBlocks.JADEITE_ORE);
        blockWithItem(NTBlocks.IOLITE_BLOCK);
        blockWithItem(NTBlocks.IOLITE_ORE);
        blockWithItem(NTBlocks.KYANITE_BLOCK);
        blockWithItem(NTBlocks.KYANITE_ORE);
        blockWithItem(NTBlocks.LIGNITE_ORE);
        blockWithItem(NTBlocks.DEEPSLATE_LIGNITE_ORE);
        blockWithItem(NTBlocks.LIGNITE_NETHER_ORE);
        blockWithItem(NTBlocks.LIGNITE_END_ORE);

        // --- SANDSTONE SET (OLIVINE) ---
        sandstoneFamily("white", NTBlocks.WHITE_SANDSTONE, NTBlocks.CUT_WHITE_SANDSTONE, NTBlocks.CHISELED_WHITE_SANDSTONE, NTBlocks.WHITE_SANDSTONE_STAIRS, NTBlocks.WHITE_SANDSTONE_SLAB, NTBlocks.WHITE_SANDSTONE_WALL);
        smoothSandstone("white", NTBlocks.SMOOTH_WHITE_SANDSTONE, NTBlocks.SMOOTH_WHITE_SANDSTONE_STAIRS, NTBlocks.SMOOTH_WHITE_SANDSTONE_SLAB, NTBlocks.CUT_WHITE_SANDSTONE_SLAB);
        sandstoneFamily("olivine", NTBlocks.OLIVINE_SANDSTONE, NTBlocks.CUT_OLIVINE_SANDSTONE, NTBlocks.CHISELED_OLIVINE_SANDSTONE, NTBlocks.OLIVINE_SANDSTONE_STAIRS, NTBlocks.OLIVINE_SANDSTONE_SLAB, NTBlocks.OLIVINE_SANDSTONE_WALL);
        smoothSandstone("olivine", NTBlocks.SMOOTH_OLIVINE_SANDSTONE, NTBlocks.SMOOTH_OLIVINE_SANDSTONE_STAIRS, NTBlocks.SMOOTH_OLIVINE_SANDSTONE_SLAB, NTBlocks.CUT_OLIVINE_SANDSTONE_SLAB);
        blockWithItem(NTBlocks.OLIVINE_SAND);
        blockWithItem(NTBlocks.WHITE_SAND);

        blockItem(NTBlocks.WHITE_SANDSTONE_STAIRS);
        blockItem(NTBlocks.WHITE_SANDSTONE_SLAB);
        blockItem(NTBlocks.OLIVINE_SANDSTONE_STAIRS);
        blockItem(NTBlocks.OLIVINE_SANDSTONE_SLAB);

        // --- SANDSTONE SET (AMBER) ---
        sandstoneFamily("amber", NTBlocks.AMBER_SANDSTONE, NTBlocks.CUT_AMBER_SANDSTONE, NTBlocks.CHISELED_AMBER_SANDSTONE, NTBlocks.AMBER_SANDSTONE_STAIRS, NTBlocks.AMBER_SANDSTONE_SLAB, NTBlocks.AMBER_SANDSTONE_WALL);
        smoothSandstone("amber", NTBlocks.SMOOTH_AMBER_SANDSTONE, NTBlocks.SMOOTH_AMBER_SANDSTONE_STAIRS, NTBlocks.SMOOTH_AMBER_SANDSTONE_SLAB, NTBlocks.CUT_AMBER_SANDSTONE_SLAB);
        blockWithItem(NTBlocks.AMBER_SAND);

        blockItem(NTBlocks.AMBER_SANDSTONE_STAIRS);
        blockItem(NTBlocks.AMBER_SANDSTONE_SLAB);

        // --- NEW BLOCKS ---
        podzolVariant(NTBlocks.SAFFRON_MOSS.get(), "saffron");
        petrifiedCactusBlock(NTBlocks.PETRIFIED_CACTUS.get());

        // --- ROCKS ---
        for (NTRockSet rock : NTBlocks.ROCK_SETS) {
            stoneFamily(rock.rock, rock.stairs, rock.slab, rock.wall);
            stoneFamily(rock.cobble, rock.cobbleStairs, rock.cobbleSlab, rock.cobbleWall);
            stoneFamily(rock.mossyCobble, rock.mossyStairs, rock.mossySlab, rock.mossyWall);
            stoneFamily(rock.polished, rock.polishedStairs, rock.polishedSlab, rock.polishedWall);
            stoneFamily(rock.bricks, rock.brickStairs, rock.brickSlab, rock.brickWall);
            stoneFamily(rock.tiles, rock.tileStairs, rock.tileSlab, rock.tileWall);
            stoneFamily(rock.mossyBricks, rock.mossyBrickStairs, rock.mossyBrickSlab, rock.mossyBrickWall);
            blockWithItem(rock.chiseled);
            blockWithItem(rock.crackedBricks);
            blockWithItem(rock.crackedTiles);

            buttonBlock(rock.button.get(), blockTexture(rock.rock.get()));
            pressurePlateBlock(rock.pressurePlate.get(), blockTexture(rock.rock.get()));
            buttonBlock(rock.polishedButton.get(), blockTexture(rock.polished.get()));
            pressurePlateBlock(rock.polishedPressurePlate.get(), blockTexture(rock.polished.get()));
            blockItem(rock.pressurePlate);
            blockItem(rock.polishedPressurePlate);

            // Pillar: {name}_pillar.png is the side and {name}_pillar_top.png the ends
            logBlock(rock.pillar.get());
            blockItem(rock.pillar);
        }
        NTBlocks.HOST_ORES.forEach(this::blockWithItem);
        NTBlocks.DEEPSLATE_GEM_ORES.forEach(this::blockWithItem);

        // --- THE NEWER GEMS (NTGem): storage block, ores in each host rock, and the crystal cluster ---
        blockWithItem(NTBlocks.PEGMATITE);
        simpleBlockWithItem(NTBlocks.LAPIDARY_TABLE.get(), models().cubeBottomTop("lapidary_table",
                modLoc("block/lapidary_table_side"), mcLoc("block/smooth_stone"), modLoc("block/lapidary_table_top")));
        for (net.candyperfumeboy.novamterram.block.NTGem gem : NTBlocks.GEMS) {
            blockWithItem(gem.block);
            gem.ores.values().forEach(this::blockWithItem);
            gemCluster(gem.cluster);
            if (gem.geode) {
                gemCluster(gem.smallBud);
                gemCluster(gem.mediumBud);
                gemCluster(gem.largeBud);
                blockWithItem(gem.budding);
            }
        }

        // --- WOOD LOOP (Full Sets) ---
        for (NTWoodSet set : NTBlocks.WOOD_SETS) {
            Block log = set.log.get();
            Block planks = set.planks.get();

            logBlock(set.log.get());
            axisBlock(set.wood.get(), blockTexture(log), blockTexture(log));
            logBlock(set.strippedLog.get());
            axisBlock(set.strippedWood.get(), blockTexture(set.strippedLog.get()), blockTexture(set.strippedLog.get()));

            blockItem(set.log);
            blockItem(set.wood);
            blockItem(set.strippedLog);
            blockItem(set.strippedWood);

            simpleBlockWithItem(planks, cubeAll(planks));
            leavesBlock(set.leaves.get());
            saplingBlock(set.sapling.get());

            stairsBlock(set.stairs.get(), blockTexture(planks));
            slabBlock(set.slab.get(), blockTexture(planks), blockTexture(planks));
            buttonBlock(set.button.get(), blockTexture(planks));
            pressurePlateBlock(set.pressurePlate.get(), blockTexture(planks));
            fenceBlock(set.fence.get(), blockTexture(planks));
            fenceGateBlock(set.fenceGate.get(), blockTexture(planks));

            doorBlockWithRenderType(set.door.get(), modLoc("block/" + set.name + "_door_bottom"), modLoc("block/" + set.name + "_door_top"), "cutout");
            trapdoorBlockWithRenderType(set.trapdoor.get(), modLoc("block/" + set.name + "_trapdoor"), true, "cutout");

            blockItem(set.stairs);
            blockItem(set.slab);
            blockItem(set.pressurePlate);
            blockItem(set.fenceGate);
            blockItem(set.trapdoor, "_bottom");

            signBlock(set.sign.get(), set.wallSign.get(), blockTexture(planks));
            hangingSignBlock(set.hangingSign.get(), set.wallHangingSign.get(), blockTexture(planks));
        }

        // --- AEGEAN FLORA (Olive & Shrubbery) ---
        leavesBlock(NTBlocks.OLIVE_LEAVES.get());
        hangingFruitBlock(NTBlocks.OLIVE_HANGING.get(), "olive_stage");

        // --- HIGHLANDS & STANDALONE FLORA ---
        leavesBlock(NTBlocks.ORANGE_AUTUMNAL_LEAVES.get());
        saplingBlock(NTBlocks.ORANGE_AUTUMNAL_PINE_SAPLING.get());
        leafCarpetBlock(NTBlocks.ORANGE_AUTUMNAL_LEAF_CARPET.get(), NTBlocks.ORANGE_AUTUMNAL_LEAVES.get());
        leafCarpetBlock(NTBlocks.MAPLE_LEAF_CARPET.get(), NTBlocks.MAPLE.leaves.get());

        leavesBlock(NTBlocks.YELLOW_AUTUMNAL_LEAVES.get());
        leavesBlock(NTBlocks.GOLDEN_ASPEN_LEAVES.get());
        leavesBlock(NTBlocks.FROSTED_SPRUCE_LEAVES.get());
        leavesBlock(NTBlocks.FRASER_FIR_LEAVES.get());
        leavesBlock(NTBlocks.RHODODENDRON_LEAVES.get());
        crossBlock(NTBlocks.BUNCHBERRY.get());
        crossBlock(NTBlocks.LINGONBERRY.get());
        crossBlock(NTBlocks.FLAME_AZALEA.get());
        saplingBlock(NTBlocks.YELLOW_AUTUMNAL_PINE_SAPLING.get());
        leafCarpetBlock(NTBlocks.YELLOW_AUTUMNAL_LEAF_CARPET.get(), NTBlocks.YELLOW_AUTUMNAL_LEAVES.get());

        leavesBlock(NTBlocks.PAULOWNIA_LEAVES.get());
        leavesBlock(NTBlocks.WHITE_PAULOWNIA_LEAVES.get());
        saplingBlock(NTBlocks.WHITE_PAULOWNIA_SAPLING.get());
        leavesBlock(NTBlocks.VIOLET_PAULOWNIA_LEAVES.get());
        saplingBlock(NTBlocks.VIOLET_PAULOWNIA_SAPLING.get());
        leavesBlock(NTBlocks.WISTERIA_LEAVES.get());
        saplingBlock(NTBlocks.WISTERIA_SAPLING.get());
        saplingBlock(NTBlocks.PAULOWNIA_SAPLING.get());
        leafCarpetBlock(NTBlocks.PAULOWNIA_LEAF_CARPET.get(), NTBlocks.PAULOWNIA_LEAVES.get());

        myrtleLeavesBlock(NTBlocks.WHITE_MYRTLE_LEAVES.get());
        saplingBlock(NTBlocks.WHITE_MYRTLE_SAPLING.get());
        myrtleLeavesBlock(NTBlocks.RED_MYRTLE_LEAVES.get());
        saplingBlock(NTBlocks.RED_MYRTLE_SAPLING.get());
        myrtleLeavesBlock(NTBlocks.PURPLE_MYRTLE_LEAVES.get());
        saplingBlock(NTBlocks.PURPLE_MYRTLE_SAPLING.get());
        for (DeferredBlock<FlowerPotBlock> pot : NTBlocks.POTTED_SAPLINGS) {
            pottedSapling(pot.get());
        }
        tintedLeafCarpetBlock(NTBlocks.MYRTLE_LEAF_CARPET.get(), NTBlocks.WHITE_MYRTLE_LEAVES.get());
        tintedLeafCarpetBlock(NTBlocks.RED_MYRTLE_LEAF_CARPET.get(), NTBlocks.RED_MYRTLE_LEAVES.get());
        tintedLeafCarpetBlock(NTBlocks.PURPLE_MYRTLE_LEAF_CARPET.get(), NTBlocks.PURPLE_MYRTLE_LEAVES.get());

        // --- SPECIALS & FLOWERS ---
        podzolVariant(NTBlocks.BLUE_PODZOL.get(), "blue_podzol");

        crossBlock(NTBlocks.HEATHER.get());
        crossBlock(NTBlocks.LAVENDER.get());
        crossBlock(NTBlocks.ASTER.get());
        crossBlock(NTBlocks.TRILLIUM.get());
        crossBlock(NTBlocks.THISTLE.get());
        crossBlock(NTBlocks.GOLDENROD.get());
        saffronCrocus(NTBlocks.SAFFRON_CROCUS.get());
        simpleBlockWithItem(NTBlocks.BLUE_MOSS_BLOCK.get(), models().cubeAll("blue_moss_block", modLoc("block/blue_moss_block")));
        leafCarpetBlock(NTBlocks.BLUE_LICHEN.get(), NTBlocks.BLUE_LICHEN.get());
        crossBlock(NTBlocks.GLACIER_LILY.get());
        hangingLichenBlock(NTBlocks.HANGING_BLUE_LICHEN.get());
        crossBlock(NTBlocks.FROSTBELL.get());
        crossBlock(NTBlocks.FROST_FERN.get());
        crossBlock(NTBlocks.GLOWCAP.get());
        tallCrossBlock(NTBlocks.FROST_LUPINE.get());
        blueberryBush(NTBlocks.BLUEBERRY_BUSH.get());
        pomegranateShrub(NTBlocks.POMEGRANATE_SHRUB.get());
        crossBlock(NTBlocks.CHANTERELLE.get());
        spoutBlock(NTBlocks.MAPLE_SPOUT.get());
        NTBlocks.BIRD_FEEDERS.forEach((wood, feeder) -> birdFeederBlock(feeder.get(), wood));
        simpleBlockWithItem(NTBlocks.MAPLE_SYRUP_BLOCK.get(), models().cubeAll("maple_syrup_block",
                modLoc("block/maple_syrup_block")).renderType("translucent"));
        for (var gourd : List.of(NTBlocks.WHITE_PUMPKIN, NTBlocks.STRIPED_SQUASH)) {
            String gn = gourd.getId().getPath();
            simpleBlockWithItem(gourd.get(), models().cubeColumn(gn, modLoc("block/" + gn + "_side"), modLoc("block/" + gn + "_top")));
        }
        crossBlock(NTBlocks.AUTUMN_CROCUS.get());
        crossBlock(NTBlocks.BRACKEN.get());
        crossBlock(NTBlocks.GORSE.get());
        crossBlock(NTBlocks.CALIFORNIA_POPPY.get());
        crossBlock(NTBlocks.SAGEBRUSH.get());
        crossBlock(NTBlocks.AGAVE.get());
        crossBlock(NTBlocks.DRY_GRASS.get());
        crossBlock(NTBlocks.BROMELIAD.get());
        crossBlock(NTBlocks.BLUEBELL.get());
        crossBlock(NTBlocks.PURPLE_CONEFLOWER.get());
        crossBlock(NTBlocks.WILD_COLUMBINE.get());
        crossBlock(NTBlocks.CARDINAL_FLOWER.get());

        crossBlock(NTBlocks.PURPLE_BLUEBELL.get());

        petalBlock(NTBlocks.HEATHER_PETALS.get());
        petalBlock(NTBlocks.LAVENDER_PETALS.get());
        petalBlock(NTBlocks.ASTER_PETALS.get());
        bluebellClusterBlock(NTBlocks.BLUEBELL_CLUSTER.get());
        bluebellClusterBlock(NTBlocks.PURPLE_BLUEBELL_CLUSTER.get());
        // --- ROYAL FOREST FLORA ---
        crossBlock(NTBlocks.SILVER_SAGE.get());
        crossBlock(NTBlocks.BLEEDING_HEART.get());

        // Double Tall Iris
        tallCrossBlock(NTBlocks.IRIS.get());
    }

    // --- NEW HELPERS ---
    /** Smooth sandstone (the plain top texture on every side), its stairs and slab, and the cut sandstone slab. */
    private void smoothSandstone(String type, DeferredBlock<Block> smooth, DeferredBlock<StairBlock> stairs,
                                 DeferredBlock<SlabBlock> slab, DeferredBlock<SlabBlock> cutSlab) {
        ResourceLocation top = modLoc("block/" + type + "_sandstone_top");
        simpleBlockWithItem(smooth.get(), models().cubeAll("smooth_" + type + "_sandstone", top));
        stairsBlock(stairs.get(), top);
        slabBlock(slab.get(), modLoc("block/smooth_" + type + "_sandstone"), top);
        slabBlock(cutSlab.get(), modLoc("block/cut_" + type + "_sandstone"), modLoc("block/cut_" + type + "_sandstone"), top, top);
        blockItem(stairs);
        blockItem(slab);
        blockItem(cutSlab);
    }

    /** Sandstone works like vanilla: its own side, top and bottom faces, and cut and chiseled blocks that use the top face at both ends. */
    private void sandstoneFamily(String type, DeferredBlock<Block> rock, DeferredBlock<Block> cut, DeferredBlock<Block> chiseled,
                                 DeferredBlock<StairBlock> stairs, DeferredBlock<SlabBlock> slab, DeferredBlock<WallBlock> wall) {
        ResourceLocation side = modLoc("block/" + type + "_sandstone");
        ResourceLocation top = modLoc("block/" + type + "_sandstone_top");
        ResourceLocation bottom = modLoc("block/" + type + "_sandstone_bottom");
        simpleBlockWithItem(rock.get(), models().cubeBottomTop(type + "_sandstone", side, bottom, top));
        simpleBlockWithItem(cut.get(), models().cubeBottomTop("cut_" + type + "_sandstone", modLoc("block/cut_" + type + "_sandstone"), top, top));
        simpleBlockWithItem(chiseled.get(), models().cubeBottomTop("chiseled_" + type + "_sandstone", modLoc("block/chiseled_" + type + "_sandstone"), top, top));
        stairsBlock(stairs.get(), side, bottom, top);
        slabBlock(slab.get(), modLoc("block/" + type + "_sandstone"), side, bottom, top);
        wallBlock(wall.get(), top);
    }

    private void petrifiedCactusBlock(Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        // The vanilla cactus model (inset sides with spiked faces), with our own textures
        ModelFile model = models().withExistingParent(name, mcLoc("block/cactus"))
                .texture("particle", modLoc("block/" + name + "_side"))
                .texture("side", modLoc("block/" + name + "_side"))
                .texture("top", modLoc("block/" + name + "_top"))
                .texture("bottom", modLoc("block/" + name + "_bottom"))
                .renderType("cutout");
        simpleBlock(block, model);
        itemModels().withExistingParent(name, modLoc("block/" + name));
    }

    private void tallCrossBlock(Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();

        // Generate the two models (top and bottom)
        ModelFile bottom = models().cross(name + "_bottom", modLoc("block/" + name + "_bottom")).renderType("cutout");
        ModelFile top = models().cross(name + "_top", modLoc("block/" + name + "_top")).renderType("cutout");

        // Map the models to the block states
        getVariantBuilder(block).forAllStates(state -> {
            boolean isLower = state.getValue(TallFlowerBlock.HALF) == DoubleBlockHalf.LOWER;
            return ConfiguredModel.builder()
                    .modelFile(isLower ? bottom : top)
                    .build();
        });

        // Item model (usually uses the top texture or a composite, but standard is the top/full flower)
        itemModels().withExistingParent(name, mcLoc("item/generated"))
                .texture("layer0", modLoc("block/" + name + "_top"));
    }
    private void hangingFruitBlock(Block block, String textureBaseName) {
        getVariantBuilder(block).forAllStates(state -> {
            int age = state.getValue(OliveHangingBlock.AGE);
            String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath() + "_age" + age;

            ModelFile model = models().withExistingParent(modelName, mcLoc("block/cross"))
                    .texture("cross", modLoc("block/" + textureBaseName + age))
                    .renderType("cutout");

            return ConfiguredModel.builder().modelFile(model).build();
        });
    }

    // --- EXISTING HELPERS ---
    /**
     * Myrtle leaves are two layers: a grey leaf layer that takes the biome's foliage tint, and the blossoms on top,
     * which are never tinted (so white blossoms stay white).
     */
    private void myrtleLeavesBlock(Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        simpleBlockWithItem(block, myrtleLayers(name, 16, blockTexture(block),
                modLoc("block/" + name + "_blossom")).renderType("cutout_mipped"));
    }

    private BlockModelBuilder myrtleLayers(String name, int height, ResourceLocation leaf, ResourceLocation blossom) {
        BlockModelBuilder model = models().getBuilder(name)
                .parent(new ModelFile.UncheckedModelFile(mcLoc("block/block")))
                .texture("particle", leaf)
                .texture("leaf", leaf)
                .texture("blossom", blossom);
        model.element().from(0, 0, 0).to(16, height, 16).allFaces((d, f) -> f.texture("#leaf").tintindex(0)).end();
        model.element().from(0, 0, 0).to(16, height, 16).allFaces((d, f) -> f.texture("#blossom")).end();
        return model;
    }

    /** A leaf carpet with the same two layers as the leaves. */
    private void tintedLeafCarpetBlock(Block carpetBlock, Block leafSource) {
        String name = BuiltInRegistries.BLOCK.getKey(carpetBlock).getPath();
        ResourceLocation leaf = blockTexture(leafSource);
        BlockModelBuilder model = myrtleLayers(name, 1, leaf,
                modLoc("block/" + BuiltInRegistries.BLOCK.getKey(leafSource).getPath() + "_blossom"));
        model.renderType("cutout");
        simpleBlock(carpetBlock, model);
        simpleBlockItem(carpetBlock, model);
    }

    private void leafCarpetBlock(Block carpetBlock, Block leafSource) {
        String name = BuiltInRegistries.BLOCK.getKey(carpetBlock).getPath();
        ResourceLocation leafTex = blockTexture(leafSource);
        ModelFile model = models().withExistingParent(name, mcLoc("block/carpet"))
                .texture("wool", leafTex)
                .texture("particle", leafTex)
                .renderType("cutout");   // see-through where the leaf texture has gaps
        simpleBlock(carpetBlock, model);
        simpleBlockItem(carpetBlock, model);
    }

    /** A sapling sitting in a flower pot. */
    private void pottedSapling(FlowerPotBlock pot) {
        String name = BuiltInRegistries.BLOCK.getKey(pot).getPath();
        simpleBlock(pot, models().withExistingParent(name, mcLoc("block/flower_pot_cross"))
                .texture("plant", blockTexture(pot.getPotted())).renderType("cutout"));
    }

    private void saplingBlock(Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        simpleBlock(block, models().cross(name, blockTexture(block)).renderType("cutout"));
    }

    private void leavesBlock(Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        simpleBlockWithItem(block, models().singleTexture(name, mcLoc("block/leaves"), "all", blockTexture(block)).renderType("cutout"));
    }

    private void blockWithItem(DeferredBlock<?> deferredBlock){
        simpleBlockWithItem(deferredBlock.get(), cubeAll(deferredBlock.get()));
    }

    private void blockItem(DeferredBlock<?> deferredBlock) {
        blockItem(deferredBlock, "");
    }

    private void blockItem(DeferredBlock<?> deferredBlock, String appendix) {
        simpleBlockItem(deferredBlock.get(), new ModelFile.UncheckedModelFile(modLoc("block/" + deferredBlock.getId().getPath() + appendix)));
    }

    /**
     * A full block with its stairs, slab and (optionally) wall, all using the block's texture.
     * Item models for the walls are made in NTItemModelProvider.
     */
    private void stoneFamily(DeferredBlock<Block> base, DeferredBlock<StairBlock> stairs, DeferredBlock<SlabBlock> slab,
                             DeferredBlock<WallBlock> wall) {
        blockWithItem(base);
        ResourceLocation texture = blockTexture(base.get());
        stairsBlock(stairs.get(), texture);
        slabBlock(slab.get(), texture, texture);
        blockItem(stairs);
        blockItem(slab);
        if (wall != null) {
            wallBlock(wall.get(), texture);
        }
    }

    private void podzolVariant(Block block, String name) {
        ModelFile model = models().cubeBottomTop(name, modLoc("block/" + name + "_side"), mcLoc("block/dirt"), modLoc("block/" + name + "_top"));
        simpleBlock(block, model);
        simpleBlockItem(block, model);
    }

    private void petalBlock(Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        BlockModelBuilder[] models = new BlockModelBuilder[4];
        for (int i = 1; i <= 4; i++) {
            models[i - 1] = models().withExistingParent(name + "_" + i, mcLoc("block/block"))
                    .texture("particle", modLoc("block/" + name))
                    .texture("texture", modLoc("block/" + name))
                    .renderType("cutout");
            models[i - 1].element().from(1, 0.1f, 2).to(9, 0.1f, 10).face(Direction.UP).texture("#texture").ao(false).end().face(Direction.DOWN).texture("#texture").ao(false).end().end();
            if (i >= 2) models[i - 1].element().from(8, 0.15f, 1).to(16, 0.15f, 9).face(Direction.UP).texture("#texture").ao(false).end().face(Direction.DOWN).texture("#texture").ao(false).end().end();
            if (i >= 3) models[i - 1].element().from(2, 0.2f, 8).to(10, 0.2f, 16).face(Direction.UP).texture("#texture").ao(false).end().face(Direction.DOWN).texture("#texture").ao(false).end().end();
            if (i >= 4) models[i - 1].element().from(7, 0.25f, 7).to(15, 0.25f, 15).face(Direction.UP).texture("#texture").ao(false).end().face(Direction.DOWN).texture("#texture").ao(false).end().end();
        }
        getVariantBuilder(block).forAllStates(state -> {
            int amount = state.getValue(PinkPetalsBlock.AMOUNT);
            int rotation = (int) state.getValue(PinkPetalsBlock.FACING).toYRot();
            return ConfiguredModel.builder().modelFile(models[amount - 1]).rotationY((rotation + 180) % 360).build();
        });
    }

    /** Like petalBlock, but each clump is two crossed upright pictures. */
    private void bluebellClusterBlock(Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        ResourceLocation texture = modLoc("block/" + name);
        float[][] spots = {{4.5f, 5.5f}, {11.5f, 4.5f}, {11f, 11.5f}, {4.5f, 11f}}; // x, z of each clump
        BlockModelBuilder[] models = new BlockModelBuilder[4];

        for (int amount = 1; amount <= 4; amount++) {
            BlockModelBuilder model = models().withExistingParent(name + "_" + amount, mcLoc("block/block"))
                    .texture("particle", texture)
                    .texture("texture", texture)
                    .renderType("cutout")
                    .ao(false);
            for (int clump = 0; clump < amount; clump++) {
                float x = spots[clump][0];
                float z = spots[clump][1];
                float u = clump % 2 == 0 ? 0 : 8; // the texture holds two different clumps side by side
                for (float angle : new float[]{45f, -45f}) {
                    model.element().from(x - 4, 0, z).to(x + 4, 12, z).shade(false)
                            .rotation().origin(x, 0, z).axis(Direction.Axis.Y).angle(angle).end()
                            .face(Direction.NORTH).uvs(u, 4, u + 8, 16).texture("#texture").end()
                            .face(Direction.SOUTH).uvs(u, 4, u + 8, 16).texture("#texture").end()
                            .end();
                }
            }
            models[amount - 1] = model;
        }

        getVariantBuilder(block).forAllStates(state -> {
            int amount = state.getValue(PinkPetalsBlock.AMOUNT);
            int rotation = (int) state.getValue(PinkPetalsBlock.FACING).toYRot();
            return ConfiguredModel.builder().modelFile(models[amount - 1]).rotationY((rotation + 180) % 360).build();
        });
    }

    private void saffronCrocus(Block block) {
        ModelFile bloom = models().cross("saffron_crocus", modLoc("block/saffron_crocus")).renderType("cutout");
        ModelFile picked = models().cross("saffron_crocus_picked", modLoc("block/saffron_crocus_picked")).renderType("cutout");
        getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(net.candyperfumeboy.novamterram.block.custom.SaffronCrocusBlock.PICKED) ? picked : bloom).build());
    }

    private void blueberryBush(Block block) {
        getVariantBuilder(block).forAllStates(state -> {
            int age = state.getValue(net.candyperfumeboy.novamterram.block.custom.PomegranateShrubBlock.AGE);
            return ConfiguredModel.builder().modelFile(models().cross("blueberry_bush_stage" + age,
                    modLoc("block/blueberry_bush_stage" + age)).renderType("cutout")).build();
        });
    }

    private void pomegranateShrub(Block block) {
        getVariantBuilder(block).forAllStates(state -> {
            int age = state.getValue(net.candyperfumeboy.novamterram.block.custom.PomegranateShrubBlock.AGE);
            return ConfiguredModel.builder().modelFile(models().cross("pomegranate_shrub_stage" + age,
                    modLoc("block/pomegranate_shrub_stage" + age)).renderType("cutout")).build();
        });
    }

    /** The sap spout: built facing north (nozzle towards -z) and turned to its facing; shows a drop when full. */
    private void spoutBlock(Block block) {
        ModelFile plain = spoutModel("maple_spout", false, -1);
        ModelFile[] bucket = {spoutModel("maple_spout_bucket_0", true, 0), spoutModel("maple_spout_bucket_1", true, 1),
                spoutModel("maple_spout_bucket_2", true, 2), spoutModel("maple_spout_bucket_3", false, 3)};
        getVariantBuilder(block).forAllStates(state -> {
            int rotation = switch (state.getValue(net.candyperfumeboy.novamterram.block.custom.SpoutBlock.FACING)) {
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                default -> 0;
            };
            return ConfiguredModel.builder()
                    .modelFile(state.getValue(net.candyperfumeboy.novamterram.block.custom.SpoutBlock.BUCKET)
                            ? bucket[state.getValue(net.candyperfumeboy.novamterram.block.custom.SpoutBlock.SAP)] : plain)
                    .rotationY(rotation).build();
        });
    }

    private ModelFile spoutModel(String name, boolean withDrop, int level) {
        BlockModelBuilder m = models().getBuilder(name)
                .texture("particle", modLoc("block/maple_spout"))
                .texture("0", modLoc("block/maple_spout"))
                .texture("1", modLoc("block/maple_sap_drop"))
                .texture("2", modLoc("block/spout_bucket"))
                .texture("3", modLoc("block/spout_bucket_inner"))
                .texture("4", modLoc("block/spout_sap"))
                .renderType("cutout");
        m.element().from(6, 4, 13).to(10, 11, 16).allFaces((d, f) -> f.texture("#0")).end();   // the plate on the log
        m.element().from(7, 7, 9).to(9, 9, 13).allFaces((d, f) -> f.texture("#0")).end();      // the pipe
        m.element().from(7, 5, 9).to(9, 7, 11).allFaces((d, f) -> f.texture("#0")).end();      // the tip, pointing down
        if (level >= 0) {
            // a bucket hanging under the tip, built from plain boxes: a base, four thin walls and a rim
            m.element().from(5.5F, 0.5F, 7.5F).to(10.5F, 1.0F, 12.5F).allFaces((d, f) -> f.texture("#2")).end();      // base
            m.element().from(5.5F, 1.0F, 7.5F).to(10.5F, 4.0F, 8.0F).allFaces((d, f) -> f.texture("#2")).end();      // walls
            m.element().from(5.5F, 1.0F, 12.0F).to(10.5F, 4.0F, 12.5F).allFaces((d, f) -> f.texture("#2")).end();
            m.element().from(5.5F, 1.0F, 8.0F).to(6.0F, 4.0F, 12.0F).allFaces((d, f) -> f.texture("#2")).end();
            m.element().from(10.0F, 1.0F, 8.0F).to(10.5F, 4.0F, 12.0F).allFaces((d, f) -> f.texture("#2")).end();
            m.element().from(5.25F, 4.0F, 7.25F).to(10.75F, 4.5F, 12.75F).allFaces((d, f) -> f.texture("#3")).end(); // dark rim (sits on top of the walls, which stop at y=4, so no two faces share a plane)
            if (level > 0) {                                                                                           // the sap inside
                float top = level == 1 ? 2.2F : level == 2 ? 3.3F : 4.2F;
                m.element().from(6.0F, 1.0F, 8.0F).to(10.0F, top, 12.0F).allFaces((d, f) -> f.texture("#4")).end();
            }
        }
        if (withDrop) {
            m.element().from(7.5F, 2, 9.5F).to(8.5F, 5, 10.5F).allFaces((d, f) -> f.texture("#1")).end();
        }
        return m;
    }

    /** A feeder on a post: a roofed tray, with a layer of seed in it when it holds any food. */
    private void birdFeederBlock(Block block, String wood) {
        ResourceLocation planks = NTBlocks.VANILLA_FEEDER_WOODS.contains(wood)
                ? mcLoc("block/" + wood + "_planks") : modLoc("block/" + wood + "_planks");
        ModelFile empty = feederModel(wood + "_bird_feeder", false, planks);
        ModelFile full = feederModel(wood + "_bird_feeder_full", true, planks);
        getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(net.candyperfumeboy.novamterram.block.custom.BirdFeederBlock.LEVEL) > 0 ? full : empty)
                .build());
        simpleBlockItem(block, empty);
    }

    private ModelFile feederModel(String name, boolean seeds, ResourceLocation planks) {
        BlockModelBuilder m = models().getBuilder(name)
                .parent(new ModelFile.UncheckedModelFile(mcLoc("block/block")))
                .texture("particle", planks)
                .texture("0", planks)
                .texture("1", planks)
                .texture("2", mcLoc("block/hay_block_side"))
                .renderType("cutout");
        m.element().from(7, 0, 7).to(9, 9, 9).allFaces((d, f) -> f.texture("#0")).end();         // the post
        m.element().from(4, 9, 4).to(12, 10, 12).allFaces((d, f) -> f.texture("#1")).end();      // the tray
        m.element().from(4, 10, 4).to(5, 12, 12).allFaces((d, f) -> f.texture("#1")).end();      // tray rims
        m.element().from(11, 10, 4).to(12, 12, 12).allFaces((d, f) -> f.texture("#1")).end();
        m.element().from(5, 10, 4).to(11, 12, 5).allFaces((d, f) -> f.texture("#1")).end();
        m.element().from(5, 10, 11).to(11, 12, 12).allFaces((d, f) -> f.texture("#1")).end();
        if (seeds) {
            m.element().from(5, 10, 5).to(11, 11, 11).allFaces((d, f) -> f.texture("#2")).end(); // the seed
        }
        m.element().from(3, 13, 3).to(13, 14, 13).allFaces((d, f) -> f.texture("#0")).end();     // the roof
        m.element().from(4, 12, 4).to(5, 13, 5).allFaces((d, f) -> f.texture("#0")).end();       // roof posts
        m.element().from(11, 12, 4).to(12, 13, 5).allFaces((d, f) -> f.texture("#0")).end();
        m.element().from(4, 12, 11).to(5, 13, 12).allFaces((d, f) -> f.texture("#0")).end();
        m.element().from(11, 12, 11).to(12, 13, 12).allFaces((d, f) -> f.texture("#0")).end();
        return m;
    }

    /** Hanging lichen: a body model whose strands run the full height, and a tip model for the last block of a strand. */
    private void hangingLichenBlock(Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        ModelFile body = models().cross(name, modLoc("block/" + name)).renderType("cutout");
        ModelFile tip = models().cross(name + "_tip", modLoc("block/" + name + "_tip")).renderType("cutout");
        getVariantBuilder(block)
                .partialState().with(net.candyperfumeboy.novamterram.block.custom.HangingBlueLichenBlock.TIP, false)
                .modelForState().modelFile(body).addModel()
                .partialState().with(net.candyperfumeboy.novamterram.block.custom.HangingBlueLichenBlock.TIP, true)
                .modelForState().modelFile(tip).addModel();
    }

    /** A crystal cluster like the vanilla amethyst cluster: a cross model that points the way it faces. */
    private void gemCluster(DeferredBlock<Block> cluster) {
        String name = cluster.getId().getPath();
        var model = models().cross(name, modLoc("block/" + name)).renderType("cutout");
        getVariantBuilder(cluster.get()).forAllStatesExcept(state -> {
            Direction facing = state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING);
            int x = facing == Direction.UP ? 0 : facing == Direction.DOWN ? 180 : 90;
            int y = switch (facing) {
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                default -> 0;
            };
            return ConfiguredModel.builder().modelFile(model).rotationX(x).rotationY(y).build();
        }, net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED);
    }

    private void crossBlock(Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        simpleBlock(block, models().cross(name, blockTexture(block)).renderType("cutout"));
    }
}
