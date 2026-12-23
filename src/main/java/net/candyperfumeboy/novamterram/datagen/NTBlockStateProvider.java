package net.candyperfumeboy.novamterram.datagen;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTFlora;
import net.candyperfumeboy.novamterram.block.NTRockSet;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.block.custom.OliveHangingBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.List;

public class NTBlockStateProvider extends BlockStateProvider {
    public NTBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, NovamTerram.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        // --- MINERALS & ORES ---
        blockWithItem(NTBlocks.LIGNITE_BLOCK);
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
        // --- GEMS (NTGem): every ore in stone, deepslate and each host rock ---
        for (net.candyperfumeboy.novamterram.block.NTGem gem : NTBlocks.GEMS) {
            gem.ores.values().forEach(this::blockWithItem);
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
        // --- BANANA TREE ---
        leavesBlock(NTBlocks.BANANA_LEAVES.get());
        hangingFruitBlock(NTBlocks.BANANA_HANGING.get(), "banana_stage");
        logBlock((net.minecraft.world.level.block.RotatedPillarBlock) NTBlocks.BANANA_STEM.get());

        // --- HIGHLANDS & STANDALONE FLORA ---
        leavesBlock(NTBlocks.ORANGE_AUTUMNAL_LEAVES.get());

        leavesBlock(NTBlocks.YELLOW_AUTUMNAL_LEAVES.get());
        leavesBlock(NTBlocks.GOLDEN_ASPEN_LEAVES.get());
        leavesBlock(NTBlocks.FROSTED_SPRUCE_LEAVES.get());
        leavesBlock(NTBlocks.FRASER_FIR_LEAVES.get());
        leavesBlock(NTBlocks.RHODODENDRON_LEAVES.get());
        // Silverbirch Taiga, Larch Muskeg and Thaw Meadows
        leavesBlock(NTBlocks.WILLOW_LEAVES.get());
        simpleBlockWithItem(NTBlocks.PEAT.get(), models().cubeAll("peat", modLoc("block/peat")));

        leavesBlock(NTBlocks.PAULOWNIA_LEAVES.get());
        leavesBlock(NTBlocks.WHITE_PAULOWNIA_LEAVES.get());
        leavesBlock(NTBlocks.VIOLET_PAULOWNIA_LEAVES.get());
        leavesBlock(NTBlocks.WISTERIA_LEAVES.get());
        leavesBlock(NTBlocks.JACARANDA_LEAVES.get());

        myrtleLeavesBlock(NTBlocks.WHITE_MYRTLE_LEAVES.get());
        myrtleLeavesBlock(NTBlocks.RED_MYRTLE_LEAVES.get());
        myrtleLeavesBlock(NTBlocks.PURPLE_MYRTLE_LEAVES.get());
        for (DeferredBlock<FlowerPotBlock> pot : NTBlocks.POTTED_SAPLINGS) {
            pottedSapling(pot.get());
        }

        // --- SPECIALS & FLOWERS ---
        podzolVariant(NTBlocks.BLUE_PODZOL.get(), "blue_podzol");
        podzolVariant(NTBlocks.RED_PODZOL.get(), "red_podzol");

        floraStates();
        saffronCrocus(NTBlocks.SAFFRON_CROCUS.get());
        simpleBlockWithItem(NTBlocks.BLUE_MOSS_BLOCK.get(), models().cubeAll("blue_moss_block", modLoc("block/blue_moss_block")));
        hangingLichenBlock(NTBlocks.HANGING_BLUE_LICHEN.get());
        kettleBlock();
        fireplaceBlock();
        wreathBlock(NTBlocks.LAVENDER_WREATH.get());
        wreathBlock(NTBlocks.GOLDENROD_WREATH.get());
        wreathBlock(NTBlocks.HEATHER_WREATH.get());
        crossBlock(NTBlocks.GLOWCAP.get());
        crossBlock(NTBlocks.CHANTERELLE.get());
        NTBlocks.BIRD_FEEDERS.forEach((wood, feeder) -> birdFeederBlock(feeder.get(), wood));
        for (var gourd : List.of(NTBlocks.WHITE_PUMPKIN, NTBlocks.STRIPED_SQUASH)) {
            String gn = gourd.getId().getPath();
            simpleBlockWithItem(gourd.get(), models().cubeColumn(gn, modLoc("block/" + gn + "_side"), modLoc("block/" + gn + "_top")));
        }
        // carved and lit: the face on the front (north), the whole gourd's side and top elsewhere; facing picks the rotation
        for (String[] g : new String[][]{{"white_pumpkin", "carved_white_pumpkin", "white_jack_o_lantern"},
                {"striped_squash", "carved_striped_squash", "striped_jack_o_lantern"}}) {
            for (int i = 1; i <= 2; i++) {
                String name = g[i];
                var model = models().orientable(name, modLoc("block/" + g[0] + "_side"), modLoc("block/" + name), modLoc("block/" + g[0] + "_top"));
                Block block = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(modLoc(name));
                horizontalBlock(block, model);
                simpleBlockItem(block, model);
            }
        }


        // --- ROYAL FOREST FLORA ---

        // Double Tall Iris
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


    private void saffronCrocus(Block block) {
        ModelFile bloom = models().cross("saffron_crocus", modLoc("block/saffron_crocus")).renderType("cutout");
        ModelFile picked = models().cross("saffron_crocus_picked", modLoc("block/saffron_crocus_picked")).renderType("cutout");
        getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(net.candyperfumeboy.novamterram.block.custom.SaffronCrocusBlock.PICKED) ? picked : bloom).build());
    }

    /** Every plant of NTFlora gets its block state here, by kind. Nothing to edit when a plant is added. */
    private void floraStates() {
        for (NTFlora.Plant plant : NTFlora.all()) {
            Block block = plant.block().get();
            switch (plant.kind()) {
                case CROSS -> crossBlock(block);
                case SAPLING -> saplingBlock(block);
                case CROSS_CUSTOM -> { }   // hand-written state, see saffronCrocus
                case TALL -> tallCrossBlock(block);
                case PETALS -> petalBlock(block);
                case LEAF_CARPET -> leafCarpetBlock(block, plant.leafSource() == null ? block : plant.leafSource().get());
                case TINTED_CARPET -> tintedLeafCarpetBlock(block, plant.leafSource().get());
                case BUSH -> fruitBushBlock(block, plant.name());
            }
        }
    }

    /** A berry bush: one cross model per growth stage (texture block/NAME_stageN). */
    private void fruitBushBlock(Block block, String name) {
        getVariantBuilder(block).forAllStates(state -> {
            int age = state.getValue(net.candyperfumeboy.novamterram.block.custom.FruitBushBlock.AGE);
            return ConfiguredModel.builder().modelFile(models().cross(name + "_stage" + age,
                    modLoc("block/" + name + "_stage" + age)).renderType("cutout")).build();
        });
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

    /** A flat ring on the back of its block space, facing the way the block does (a wreath hangs on a wall). */
    private void wreathBlock(Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        ModelFile model = models().getBuilder("block/" + name)
                .texture("particle", modLoc("block/" + name))
                .texture("wreath", modLoc("block/" + name))
                .element().from(1, 1, 15).to(15, 15, 16)
                .face(net.minecraft.core.Direction.NORTH).uvs(0, 0, 16, 16).texture("#wreath").end()
                .face(net.minecraft.core.Direction.SOUTH).uvs(0, 0, 16, 16).texture("#wreath").end()
                .end()
                .renderType("cutout");
        horizontalBlock(block, model);
    }

    // ---------------- Tea kettle and fireplace (update 83) ----------------

    /** Adds one box to a model, with explicit UVs on every face so boxes that reach outside 0..16 never smear a texture. */
    private static void box(BlockModelBuilder m, float x1, float y1, float z1, float x2, float y2, float z2, String tex) {
        var e = m.element().from(x1, y1, z1).to(x2, y2, z2);
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            float w, h, u, v;
            switch (d.getAxis()) {
                case Y -> { w = x2 - x1; h = z2 - z1; u = x1; v = z1; }
                case X -> { w = z2 - z1; h = y2 - y1; u = z1; v = 16 - y2; }
                default -> { w = x2 - x1; h = y2 - y1; u = x1; v = 16 - y2; }
            }
            u = Math.max(0, Math.min(((u % 16) + 16) % 16, 16 - w));
            v = Math.max(0, Math.min(((v % 16) + 16) % 16, 16 - h));
            e.face(d).uvs(u, v, u + w, v + h).texture("#" + tex).end();
        }
        e.end();
    }

    /** The copper kettle, spout to the north: an octagonal pot, shoulder and lid, a stepped spout, and a bail with a wooden grip. */
    private BlockModelBuilder kettleModel(String name, boolean tripod) {
        BlockModelBuilder m = models().getBuilder(name)
                .parent(new ModelFile.UncheckedModelFile(mcLoc("block/block")))
                .texture("particle", modLoc("block/kettle_copper"))
                .texture("copper", modLoc("block/kettle_copper"))
                .texture("iron", mcLoc("block/iron_block"))
                .texture("wood", mcLoc("block/dark_oak_planks"))
                .renderType("cutout");
        box(m, 5, 0, 5, 11, 1, 11, "copper");        // foot
        box(m, 4, 1, 5, 12, 8, 11, "copper");        // the pot: two boxes cross to make an eight-sided body
        box(m, 5, 1, 4, 11, 8, 12, "copper");
        box(m, 5, 8, 5, 11, 9, 11, "copper");        // shoulder
        box(m, 6, 9, 6, 10, 10, 10, "copper");       // lid
        box(m, 7.5F, 10, 7.5F, 8.5F, 11.5F, 8.5F, "wood"); // lid knob
        box(m, 7, 2, 3, 9, 6, 4, "copper");          // spout, rising in three steps
        box(m, 7, 4, 2, 9, 8, 3, "copper");
        box(m, 7, 6, 1, 9, 9, 2, "copper");
        box(m, 3, 6, 7.5F, 4, 12, 8.5F, "iron");     // bail posts and bar
        box(m, 12, 6, 7.5F, 13, 12, 8.5F, "iron");
        box(m, 3, 12, 7.5F, 13, 13, 8.5F, "iron");
        box(m, 6, 13, 7, 10, 14, 9, "wood");         // wooden grip
        if (tripod) {
            // a ring that carries the pot and four legs that stand on the campfire logs (the campfire top is nine pixels lower)
            box(m, 4, -1, 4, 12, 0, 5, "iron");
            box(m, 4, -1, 11, 12, 0, 12, "iron");
            box(m, 4, -1, 5, 5, 0, 11, "iron");
            box(m, 11, -1, 5, 12, 0, 11, "iron");
            box(m, 4, -9, 4, 5, -1, 5, "iron");
            box(m, 11, -9, 4, 12, -1, 5, "iron");
            box(m, 4, -9, 11, 5, -1, 12, "iron");
            box(m, 11, -9, 11, 12, -1, 12, "iron");
        }
        return m;
    }

    private void kettleBlock() {
        BlockModelBuilder flat = kettleModel("copper_kettle", false);
        BlockModelBuilder stand = kettleModel("copper_kettle_stand", true);
        getVariantBuilder(NTBlocks.COPPER_KETTLE.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(net.candyperfumeboy.novamterram.block.custom.KettleBlock.TRIPOD) ? stand : flat)
                .rotationY((((int) state.getValue(net.candyperfumeboy.novamterram.block.custom.KettleBlock.FACING).toYRot()) + 180) % 360)
                .build(), net.candyperfumeboy.novamterram.block.custom.KettleBlock.BREWING);
        simpleBlockItem(NTBlocks.COPPER_KETTLE.get(), flat);
    }

    /** A brick fireplace open to the north: hearth, side walls, sooty back wall, a full top, and logs (burning when lit). */
    private BlockModelBuilder fireplaceModel(String name, boolean lit) {
        BlockModelBuilder m = models().getBuilder(name)
                .parent(new ModelFile.UncheckedModelFile(mcLoc("block/block")))
                .texture("particle", mcLoc("block/stone_bricks"))
                .texture("bricks", mcLoc("block/stone_bricks"))
                .texture("soot", mcLoc("block/blackstone"))
                .texture("log", mcLoc(lit ? "block/campfire_log_lit" : "block/campfire_log"))
                .texture("fire", mcLoc("block/campfire_fire"))
                .renderType("cutout");
        box(m, 0, 0, 0, 16, 2, 16, "bricks");        // hearth
        box(m, 0, 2, 0, 3, 13, 16, "bricks");        // side walls
        box(m, 13, 2, 0, 16, 13, 16, "bricks");
        box(m, 3, 2, 12, 13, 13, 16, "soot");        // back wall, blackened
        box(m, 3, 2, 2, 13, 2.1F, 12, "soot");       // ash on the hearth
        box(m, 0, 13, 0, 16, 16, 16, "bricks");      // mantel and flat top (a kettle stands on it)
        box(m, 4, 2.1F, 4, 12, 4.6F, 7, "log");      // logs
        box(m, 5, 2.1F, 7, 11, 4.6F, 10, "log");
        box(m, 4, 4.6F, 5, 12, 6.6F, 8, "log");
        if (lit) {
            m.element().from(3, 2, 8).to(13, 12, 8)
                    .face(net.minecraft.core.Direction.NORTH).uvs(0, 0, 16, 16).texture("#fire").end()
                    .face(net.minecraft.core.Direction.SOUTH).uvs(0, 0, 16, 16).texture("#fire").end().end();
            m.element().from(8, 2, 3).to(8, 12, 13)
                    .face(net.minecraft.core.Direction.EAST).uvs(0, 0, 16, 16).texture("#fire").end()
                    .face(net.minecraft.core.Direction.WEST).uvs(0, 0, 16, 16).texture("#fire").end().end();
        }
        return m;
    }

    private void fireplaceBlock() {
        BlockModelBuilder cold = fireplaceModel("fireplace", false);
        BlockModelBuilder lit = fireplaceModel("fireplace_lit", true);
        getVariantBuilder(NTBlocks.FIREPLACE.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(net.candyperfumeboy.novamterram.block.custom.FireplaceBlock.LIT) ? lit : cold)
                .rotationY((((int) state.getValue(net.candyperfumeboy.novamterram.block.custom.FireplaceBlock.FACING).toYRot()) + 180) % 360)
                .build());
        simpleBlockItem(NTBlocks.FIREPLACE.get(), cold);
    }

    private void crossBlock(Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        simpleBlock(block, models().cross(name, blockTexture(block)).renderType("cutout"));
    }
}
