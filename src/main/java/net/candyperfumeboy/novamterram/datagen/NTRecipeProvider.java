package net.candyperfumeboy.novamterram.datagen;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTRockSet;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class NTRecipeProvider extends RecipeProvider implements IConditionBuilder {
    public NTRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {
        // Spruce cones: split into sticks
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.STICK, 2)
                .requires(NTItems.SPRUCE_CONE.get())
                .unlockedBy("has_spruce_cone", has(NTItems.SPRUCE_CONE.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":stick_from_spruce_cone");


        // ==========================================

        // BIRD FEEDER and HEATHER HONEY
        NTBlocks.BIRD_FEEDERS.forEach((wood, feeder) -> {
            ItemLike slab, planks;
            if (NTBlocks.VANILLA_FEEDER_WOODS.contains(wood)) {
                slab = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(wood + "_slab"));
                planks = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(wood + "_planks"));
            } else {
                NTWoodSet set = NTBlocks.WOOD_SETS.stream().filter(w -> w.name.equals(wood)).findFirst().orElseThrow();
                slab = set.slab.get();
                planks = set.planks.get();
            }
            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, feeder.get())
                    .pattern("SSS").pattern("P P").pattern(" T ")
                    .define('S', slab).define('P', planks).define('T', Items.STICK)
                    .unlockedBy("has_stick", has(Items.STICK))
                    .save(recipeOutput);
        });
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, NTItems.HEATHER_HONEY.get())
                .requires(Items.HONEY_BOTTLE).requires(NTBlocks.HEATHER.get(), 3)
                .unlockedBy("has_heather", has(NTBlocks.HEATHER.get()))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, NTItems.MYRTLE_HONEY.get())
                .requires(Items.HONEY_BOTTLE).requires(NTItems.MYRTLE_BERRY.get(), 3)
                .unlockedBy("has_myrtle_berry", has(NTItems.MYRTLE_BERRY.get()))
                .save(recipeOutput);

        // HERBAL TEAS
        teaRecipe(recipeOutput, NTItems.MYRTLE_TEA.get(), NTItems.MYRTLE_BERRY.get(), 2, "myrtle");
        teaRecipe(recipeOutput, NTItems.LAVENDER_TEA.get(), NTBlocks.LAVENDER.get(), 2, "lavender");
        teaRecipe(recipeOutput, NTItems.HEATHER_TEA.get(), NTBlocks.HEATHER.get(), 2, "heather");
        teaRecipe(recipeOutput, NTItems.GOLDENROD_TEA.get(), NTBlocks.GOLDENROD.get(), 2, "goldenrod");
        teaRecipe(recipeOutput, NTItems.CONEFLOWER_TEA.get(), NTBlocks.PURPLE_CONEFLOWER.get(), 2, "purple_coneflower");
        teaRecipe(recipeOutput, NTItems.COLUMBINE_TEA.get(), NTBlocks.WILD_COLUMBINE.get(), 2, "wild_columbine");
        teaRecipe(recipeOutput, NTItems.FROSTBELL_TEA.get(), NTBlocks.FROSTBELL.get(), 2, "frostbell");
        teaRecipe(recipeOutput, NTItems.SAFFRON_TEA.get(), NTItems.SAFFRON_THREADS.get(), 2, "saffron");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, NTItems.SAGE_TEA.get())
                .requires(net.neoforged.neoforge.common.crafting.DataComponentIngredient.of(false,
                        net.minecraft.core.component.DataComponents.POTION_CONTENTS,
                        new net.minecraft.world.item.alchemy.PotionContents(net.minecraft.world.item.alchemy.Potions.WATER),
                        Items.POTION))
                .requires(Items.SUGAR).requires(NTBlocks.SILVER_SAGE.get()).requires(NTBlocks.SAGEBRUSH.get())
                .unlockedBy("has_silver_sage", has(NTBlocks.SILVER_SAGE.get()))
                .save(recipeOutput);

        // DYES & FLORA
        // ==========================================
        flowerToDye(recipeOutput, NTBlocks.HEATHER, Items.LIGHT_BLUE_DYE, "heather");
        flowerToDye(recipeOutput, NTBlocks.BLUEBELL, Items.LIGHT_BLUE_DYE, "bluebell");

        flowerToDye(recipeOutput, NTBlocks.PURPLE_BLUEBELL, Items.LIGHT_BLUE_DYE, "purple_bluebell");

        flowerToDye(recipeOutput, NTBlocks.HEATHER_PETALS, Items.LIGHT_BLUE_DYE, "heather_petals");
        flowerToDye(recipeOutput, NTBlocks.LAVENDER, Items.PURPLE_DYE, "lavender");
        flowerToDye(recipeOutput, NTBlocks.LAVENDER_PETALS, Items.PURPLE_DYE, "lavender_petals");
        flowerToDye(recipeOutput, NTBlocks.ASTER, Items.WHITE_DYE, "aster");
        flowerToDye(recipeOutput, NTBlocks.ASTER_PETALS, Items.WHITE_DYE, "aster_petals");
        flowerToDye(recipeOutput, NTBlocks.TRILLIUM, Items.LIGHT_GRAY_DYE, "trillium");
        flowerToDye(recipeOutput, NTBlocks.THISTLE, Items.PURPLE_DYE, "thistle");
        // every other flower gives a dye of its own colour (tall flowers give two)
        flowerToDye(recipeOutput, NTBlocks.GORSE, Items.YELLOW_DYE, "gorse");
        flowerToDye(recipeOutput, NTBlocks.GOLDEN_CROCUS, Items.YELLOW_DYE, "golden_crocus");
        flowerToDye(recipeOutput, NTBlocks.COLTSFOOT, Items.YELLOW_DYE, "coltsfoot");
        flowerToDye(recipeOutput, NTBlocks.GOLDEN_BROOM, Items.YELLOW_DYE, "golden_broom");
        flowerToDye(recipeOutput, NTBlocks.DESERT_MARIGOLD, Items.YELLOW_DYE, "desert_marigold");
        flowerToDye(recipeOutput, NTBlocks.FLAME_AZALEA, Items.ORANGE_DYE, "flame_azalea");
        flowerToDye(recipeOutput, NTBlocks.CALIFORNIA_POPPY, Items.ORANGE_DYE, "california_poppy");
        flowerToDye(recipeOutput, NTBlocks.VIOLET_CROCUS, Items.PURPLE_DYE, "violet_crocus");
        flowerToDye(recipeOutput, NTBlocks.PASQUEFLOWER, Items.PURPLE_DYE, "pasqueflower");
        flowerToDye(recipeOutput, NTBlocks.WILD_LAVENDER, Items.PURPLE_DYE, "wild_lavender");
        flowerToDye(recipeOutput, NTBlocks.RED_BANEBERRY, Items.RED_DYE, "red_baneberry");
        flowerToDye(recipeOutput, NTBlocks.BLANKET_FLOWER, Items.RED_DYE, "blanket_flower");
        flowerToDye(recipeOutput, NTBlocks.OLEANDER, Items.PINK_DYE, "oleander");
        flowerToDye(recipeOutput, NTBlocks.TWINFLOWER, Items.PINK_DYE, "twinflower");
        flowerToDye(recipeOutput, NTBlocks.PRAIRIE_CLOVER, Items.PINK_DYE, "prairie_clover");
        flowerToDye(recipeOutput, NTBlocks.PROTEA, Items.PINK_DYE, "protea");
        flowerToDye(recipeOutput, NTBlocks.SNOWDROP, Items.WHITE_DYE, "snowdrop");
        flowerToDye(recipeOutput, NTBlocks.GLACIER_LILY, Items.WHITE_DYE, "glacier_lily");
        flowerToDye(recipeOutput, NTBlocks.FROSTBELL, Items.LIGHT_BLUE_DYE, "frostbell");
        flowerToDye(recipeOutput, NTBlocks.SIBERIAN_SQUILL, Items.BLUE_DYE, "siberian_squill");
        flowerToDye(recipeOutput, NTBlocks.ALPINE_GENTIAN, Items.BLUE_DYE, "alpine_gentian");
        flowerToDye(recipeOutput, NTBlocks.FROST_LUPINE, Items.BLUE_DYE, 2, "frost_lupine");
        flowerToDye(recipeOutput, NTBlocks.TORCH_LILY, Items.ORANGE_DYE, 2, "torch_lily");

        // ---- Bees and honey: a honey bottle and two flowers make a flower honey ----
        flowerHoney(recipeOutput, NTItems.LAVENDER_HONEY, NTBlocks.LAVENDER, "lavender");
        flowerHoney(recipeOutput, NTItems.GOLDENROD_HONEY, NTBlocks.GOLDENROD, "goldenrod");
        flowerHoney(recipeOutput, NTItems.COLUMBINE_HONEY, NTBlocks.WILD_COLUMBINE, "columbine");

        // ---- Foraging: pie, honeyed berries and a forager's stew ----
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, NTItems.BERRY_PIE.get())
                .requires(net.minecraft.world.item.crafting.Ingredient.of(net.candyperfumeboy.novamterram.item.NTItemTags.FORAGE_BERRIES), 3)
                .requires(Items.SUGAR).requires(Items.EGG)
                .unlockedBy("has_blueberry", has(NTItems.BLUEBERRY.get()))
                .save(recipeOutput);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, NTItems.HONEYED_BERRIES.get(), 3)
                .requires(net.minecraft.world.item.crafting.Ingredient.of(net.candyperfumeboy.novamterram.item.NTItemTags.FORAGE_BERRIES), 3)
                .requires(Items.HONEY_BOTTLE)
                .unlockedBy("has_blueberry", has(NTItems.BLUEBERRY.get()))
                .save(recipeOutput);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, NTItems.FORAGERS_STEW.get())
                .requires(Items.BOWL).requires(NTBlocks.PORCINI.get()).requires(NTBlocks.WINTERGREEN.get())
                .requires(net.candyperfumeboy.novamterram.item.NTItemTags.FORAGE_BERRIES)
                .unlockedBy("has_porcini", has(NTBlocks.PORCINI.get()))
                .save(recipeOutput);

        // ---- Wreaths: eight flowers in a ring ----
        wreath(recipeOutput, NTBlocks.LAVENDER_WREATH, NTBlocks.LAVENDER, "lavender");
        wreath(recipeOutput, NTBlocks.GOLDENROD_WREATH, NTBlocks.GOLDENROD, "goldenrod");
        wreath(recipeOutput, NTBlocks.HEATHER_WREATH, NTBlocks.HEATHER, "heather");
        // Gourds: seeds, and a pie, so they are worth picking
        for (var gourd : java.util.List.of(NTBlocks.WHITE_PUMPKIN, NTBlocks.STRIPED_SQUASH)) {
            String gn = gourd.getId().getPath();
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.PUMPKIN_SEEDS, 4)
                    .requires(gourd.get())
                    .unlockedBy("has_" + gn, has(gourd.get()))
                    .save(recipeOutput, NovamTerram.MOD_ID + ":pumpkin_seeds_from_" + gn);
            ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, Items.PUMPKIN_PIE)
                    .requires(gourd.get())
                    .requires(Items.SUGAR)
                    .requires(Items.EGG)
                    .unlockedBy("has_" + gn, has(gourd.get()))
                    .save(recipeOutput, NovamTerram.MOD_ID + ":pumpkin_pie_from_" + gn);
            // a hearty soup: the gourd, a carrot and a bowl
            ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, gourd == NTBlocks.WHITE_PUMPKIN ? NTItems.WHITE_PUMPKIN_SOUP.get() : NTItems.STRIPED_SQUASH_SOUP.get())
                    .requires(Items.BOWL)
                    .requires(gourd.get())
                    .requires(Items.CARROT)
                    .unlockedBy("has_" + gn, has(gourd.get()))
                    .save(recipeOutput);
        }
        // goat bell: a gold cup with an iron clapper
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, NTItems.GOAT_BELL.get())
                .pattern(" N ").pattern("GGG").pattern("G G")
                .define('N', Items.IRON_NUGGET).define('G', Items.GOLD_NUGGET)
                .unlockedBy("has_gold_nugget", has(Items.GOLD_NUGGET))
                .save(recipeOutput);
        // golem plating: eight iron ingots. Trimming it is a smithing recipe (data/novamterram/recipe/golem_trim_smithing.json).
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, NTItems.GOLEM_PLATING.get())
                .pattern("III").pattern("I I").pattern("III")
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                .save(recipeOutput);
        // a golem trim template copies itself: seven diamonds, an iron block and the template, as in vanilla
        NTItems.GOLEM_TRIM_TEMPLATES.forEach((pattern, template) ->
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, template.get(), 2)
                        .pattern("DTD").pattern("DID").pattern("DDD")
                        .define('D', Items.DIAMOND).define('T', template.get()).define('I', Items.IRON_BLOCK)
                        .unlockedBy("has_golem_trim_template_" + pattern, has(template.get()))
                        .save(recipeOutput, NovamTerram.MOD_ID + ":golem_trim_template_" + pattern + "_duplication"));
        // jack-o'-lanterns: a carved gourd over a torch, as in vanilla
        for (var pair : java.util.List.of(
                java.util.Map.entry(NTBlocks.CARVED_WHITE_PUMPKIN, NTBlocks.WHITE_JACK_O_LANTERN),
                java.util.Map.entry(NTBlocks.CARVED_STRIPED_SQUASH, NTBlocks.STRIPED_JACK_O_LANTERN))) {
            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, pair.getValue().get())
                    .pattern("A").pattern("B")
                    .define('A', pair.getKey().get()).define('B', Items.TORCH)
                    .unlockedBy("has_" + pair.getKey().getId().getPath(), has(pair.getKey().get()))
                    .save(recipeOutput);
        }
        // pumpkin seeds roast into a quick snack (furnace, smoker or campfire)
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.PUMPKIN_SEEDS), RecipeCategory.FOOD, NTItems.ROASTED_SQUASH_SEEDS.get(), 0.1F, 200)
                .unlockedBy("has_pumpkin_seeds", has(Items.PUMPKIN_SEEDS))
                .save(recipeOutput);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(Items.PUMPKIN_SEEDS), RecipeCategory.FOOD, NTItems.ROASTED_SQUASH_SEEDS.get(), 0.1F, 100)
                .unlockedBy("has_pumpkin_seeds", has(Items.PUMPKIN_SEEDS))
                .save(recipeOutput, NovamTerram.MOD_ID + ":roasted_squash_seeds_from_smoking");
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(Items.PUMPKIN_SEEDS), RecipeCategory.FOOD, NTItems.ROASTED_SQUASH_SEEDS.get(), 0.1F, 600)
                .unlockedBy("has_pumpkin_seeds", has(Items.PUMPKIN_SEEDS))
                .save(recipeOutput, NovamTerram.MOD_ID + ":roasted_squash_seeds_from_campfire");
        // Sap tapping: the spout is copper and sticks; sap is cooked down into syrup
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, NTBlocks.MAPLE_SPOUT.get(), 2)
                .pattern("CC")
                .pattern("SS")
                .define('C', Items.COPPER_INGOT)
                .define('S', Items.STICK)
                .unlockedBy("has_copper_ingot", has(Items.COPPER_INGOT))
                .save(recipeOutput);
        // Birch, hickory and spruce saps boil down the same way
        boilSap(recipeOutput, NTItems.BIRCH_SAP.get(), NTItems.BIRCH_SYRUP.get(), "birch_syrup");
        boilSap(recipeOutput, NTItems.HICKORY_SAP.get(), NTItems.HICKORY_SYRUP.get(), "hickory_syrup");
        boilSap(recipeOutput, NTItems.SPRUCE_SAP.get(), NTItems.SPRUCE_TIP_SYRUP.get(), "spruce_tip_syrup");
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(NTItems.MAPLE_SAP.get()), RecipeCategory.FOOD, NTItems.MAPLE_SYRUP.get(), 0.1F, 300)
                .unlockedBy("has_maple_sap", has(NTItems.MAPLE_SAP.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":maple_syrup_from_smelting");
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(NTItems.MAPLE_SAP.get()), RecipeCategory.FOOD, NTItems.MAPLE_SYRUP.get(), 0.1F, 600)
                .unlockedBy("has_maple_sap", has(NTItems.MAPLE_SAP.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":maple_syrup_from_campfire");
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(NTBlocks.CHANTERELLE_ITEM.get()), RecipeCategory.FOOD, NTItems.SAUTEED_CHANTERELLE.get(), 0.2F, 200)
                .unlockedBy("has_chanterelle", has(NTBlocks.CHANTERELLE_ITEM.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":sauteed_chanterelle_from_smelting");
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(NTBlocks.CHANTERELLE_ITEM.get()), RecipeCategory.FOOD, NTItems.SAUTEED_CHANTERELLE.get(), 0.2F, 100)
                .unlockedBy("has_chanterelle", has(NTBlocks.CHANTERELLE_ITEM.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":sauteed_chanterelle_from_smoking");
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(NTBlocks.CHANTERELLE_ITEM.get()), RecipeCategory.FOOD, NTItems.SAUTEED_CHANTERELLE.get(), 0.2F, 600)
                .unlockedBy("has_chanterelle", has(NTBlocks.CHANTERELLE_ITEM.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":sauteed_chanterelle_from_campfire");
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, NTBlocks.MAPLE_SYRUP_BLOCK.get())
                .pattern("SS")
                .pattern("SS")
                .define('S', NTItems.MAPLE_SYRUP.get())
                .unlockedBy("has_maple_syrup", has(NTItems.MAPLE_SYRUP.get()))
                .save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, NTBlocks.PEAT.get())
                .pattern("PP")
                .pattern("PP")
                .define('P', NTItems.PEAT_TURF.get())
                .unlockedBy("has_peat", has(NTItems.PEAT_TURF.get()))
                .save(recipeOutput);
        flowerToDye(recipeOutput, NTBlocks.GOLDENROD, Items.YELLOW_DYE, "goldenrod");
        flowerToDye(recipeOutput, NTBlocks.SAFFRON_CROCUS, Items.ORANGE_DYE, "saffron_crocus");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.ORANGE_DYE, 2)
                .requires(NTItems.SAFFRON_THREADS.get())
                .unlockedBy("has_saffron_threads", has(NTItems.SAFFRON_THREADS.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":orange_dye_from_saffron_threads");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, NTItems.SAFFRON_STEW.get())
                .requires(Items.BOWL)
                .requires(NTItems.SAFFRON_THREADS.get(), 2)
                .requires(Items.BAKED_POTATO)
                .requires(Items.COOKED_MUTTON)
                .unlockedBy("has_saffron_threads", has(NTItems.SAFFRON_THREADS.get()))
                .save(recipeOutput);
        flowerToDye(recipeOutput, NTBlocks.AUTUMN_CROCUS, Items.PURPLE_DYE, "autumn_crocus");
        flowerToDye(recipeOutput, NTBlocks.MAPLE_LEAF_CARPET, Items.RED_DYE, "maple_carpet");
        flowerToDye(recipeOutput, NTBlocks.BROMELIAD, Items.RED_DYE, "bromeliad");
        flowerToDye(recipeOutput, NTBlocks.SILVER_SAGE, Items.LIGHT_GRAY_DYE, "silver_sage");
        flowerToDye(recipeOutput, NTBlocks.BLEEDING_HEART, Items.PINK_DYE, "bleeding_heart");
        flowerToDye(recipeOutput, NTBlocks.PURPLE_CONEFLOWER, Items.MAGENTA_DYE, "purple_coneflower");
        flowerToDye(recipeOutput, NTBlocks.WILD_COLUMBINE, Items.ORANGE_DYE, "wild_columbine");
        flowerToDye(recipeOutput, NTBlocks.CARDINAL_FLOWER, Items.RED_DYE, "cardinal_flower");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.GREEN_DYE)
                .requires(NTItems.OLIVE.get())
                .unlockedBy("has_olive", has(NTItems.OLIVE.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":green_dye_from_olive");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.PURPLE_DYE, 2)
                .requires(NTBlocks.IRIS.get())
                .unlockedBy("has_iris", has(NTBlocks.IRIS.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":purple_dye_from_iris");

        flowerToDye(recipeOutput, NTBlocks.PAULOWNIA_LEAF_CARPET, Items.MAGENTA_DYE, "paulownia_carpet");
        flowerToDye(recipeOutput, NTBlocks.ORANGE_AUTUMNAL_LEAF_CARPET, Items.ORANGE_DYE, "orange_autumnal_carpet");
        flowerToDye(recipeOutput, NTBlocks.YELLOW_AUTUMNAL_LEAF_CARPET, Items.YELLOW_DYE, "yellow_autumnal_carpet");

        leafCarpetRecipe(recipeOutput, NTBlocks.ORANGE_AUTUMNAL_LEAF_CARPET, NTBlocks.ORANGE_AUTUMNAL_LEAVES);
        leafCarpetRecipe(recipeOutput, NTBlocks.MAPLE_LEAF_CARPET, NTBlocks.MAPLE.leaves);
        leafCarpetRecipe(recipeOutput, NTBlocks.YELLOW_AUTUMNAL_LEAF_CARPET, NTBlocks.YELLOW_AUTUMNAL_LEAVES);
        leafCarpetRecipe(recipeOutput, NTBlocks.PAULOWNIA_LEAF_CARPET, NTBlocks.PAULOWNIA_LEAVES);
        leafCarpetRecipe(recipeOutput, NTBlocks.MYRTLE_LEAF_CARPET, NTBlocks.WHITE_MYRTLE_LEAVES);
        leafCarpetRecipe(recipeOutput, NTBlocks.RED_MYRTLE_LEAF_CARPET, NTBlocks.RED_MYRTLE_LEAVES);
        leafCarpetRecipe(recipeOutput, NTBlocks.PURPLE_MYRTLE_LEAF_CARPET, NTBlocks.PURPLE_MYRTLE_LEAVES);

        // ==========================================
        // MINERALS & ORES
        // ==========================================
        List<ItemLike> LIGNITE_SMELTABLES = List.of(NTBlocks.LIGNITE_ORE, NTBlocks.DEEPSLATE_LIGNITE_ORE, NTBlocks.LIGNITE_NETHER_ORE, NTBlocks.LIGNITE_END_ORE);
        List<ItemLike> GLASS_SMELTABLES = List.of(NTBlocks.OLIVINE_SAND, NTBlocks.AMBER_SAND, NTBlocks.WHITE_SAND);

        oreSmelting(recipeOutput, LIGNITE_SMELTABLES, RecipeCategory.MISC, NTItems.LIGNITE_COAL.get(), 0.15f, 200, "lignite");
        oreSmelting(recipeOutput, GLASS_SMELTABLES, RecipeCategory.MISC, Blocks.GLASS, 0.1f, 200, "glass");

        oreBlasting(recipeOutput, LIGNITE_SMELTABLES, RecipeCategory.MISC, NTItems.LIGNITE_COAL.get(), 0.15f, 100, "lignite");

        // Raw gems and gem ores are fired in a blast furnace only (no furnace)
        for (net.candyperfumeboy.novamterram.block.NTGem gem : NTBlocks.GEMS) {
            List<ItemLike> fired = new java.util.ArrayList<>();
            fired.add(gem.raw.get());
            gem.ores.values().forEach(ore -> fired.add(ore.get()));
            oreBlasting(recipeOutput, fired, RecipeCategory.MISC, gem.cut.get(), 0.7f, 100, gem.name);
        }

        // ==========================================
        // METAMORPHISM: heat and pressure turn one rock into the next.
        // A furnace makes the first change, a blast furnace the harder one.
        // ==========================================
        metamorphism(recipeOutput, NTBlocks.CHALK.rock.get(), NTBlocks.LIMESTONE.rock.get(), false);
        metamorphism(recipeOutput, NTBlocks.TRAVERTINE.rock.get(), NTBlocks.LIMESTONE.rock.get(), false);
        metamorphism(recipeOutput, NTBlocks.LIMESTONE.rock.get(), NTBlocks.MARBLE.rock.get(), true);
        metamorphism(recipeOutput, NTBlocks.SHALE.rock.get(), NTBlocks.SLATE.rock.get(), false);
        metamorphism(recipeOutput, NTBlocks.SLATE.rock.get(), NTBlocks.GNEISS.rock.get(), true);
        metamorphism(recipeOutput, NTBlocks.SERPENTINITE.rock.get(), NTBlocks.SOAPSTONE.rock.get(), true);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, NTBlocks.LIGNITE_BLOCK.get())
                .pattern("LLL").pattern("LLL").pattern("LLL")
                .define('L', NTItems.LIGNITE_COAL.get())
                .unlockedBy("has_lignite", has(NTItems.LIGNITE_COAL)).save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, NTItems.LIGNITE_COAL.get(), 9)
                .requires(NTBlocks.LIGNITE_BLOCK)
                .unlockedBy("has_lignite_block", has(NTBlocks.LIGNITE_BLOCK)).save(recipeOutput);

        // ==========================================
        // SANDSTONE SETS
        // ==========================================

        registerSandstoneRecipes(recipeOutput, NTBlocks.OLIVINE_SAND, NTBlocks.OLIVINE_SANDSTONE, NTBlocks.OLIVINE_SANDSTONE_STAIRS, NTBlocks.OLIVINE_SANDSTONE_SLAB, null, null, null, null, NTBlocks.OLIVINE_SANDSTONE_WALL, null, null, NTBlocks.CUT_OLIVINE_SANDSTONE, NTBlocks.CHISELED_OLIVINE_SANDSTONE);
        registerSmoothSandstoneRecipes(recipeOutput, "olivine", NTBlocks.OLIVINE_SANDSTONE, NTBlocks.CUT_OLIVINE_SANDSTONE, NTBlocks.SMOOTH_OLIVINE_SANDSTONE, NTBlocks.SMOOTH_OLIVINE_SANDSTONE_STAIRS, NTBlocks.SMOOTH_OLIVINE_SANDSTONE_SLAB, NTBlocks.CUT_OLIVINE_SANDSTONE_SLAB);
        registerSandstoneRecipes(recipeOutput, NTBlocks.AMBER_SAND, NTBlocks.AMBER_SANDSTONE, NTBlocks.AMBER_SANDSTONE_STAIRS, NTBlocks.AMBER_SANDSTONE_SLAB, null, null, null, null, NTBlocks.AMBER_SANDSTONE_WALL, null, null, NTBlocks.CUT_AMBER_SANDSTONE, NTBlocks.CHISELED_AMBER_SANDSTONE);
        registerSmoothSandstoneRecipes(recipeOutput, "amber", NTBlocks.AMBER_SANDSTONE, NTBlocks.CUT_AMBER_SANDSTONE, NTBlocks.SMOOTH_AMBER_SANDSTONE, NTBlocks.SMOOTH_AMBER_SANDSTONE_STAIRS, NTBlocks.SMOOTH_AMBER_SANDSTONE_SLAB, NTBlocks.CUT_AMBER_SANDSTONE_SLAB);
        registerSandstoneRecipes(recipeOutput, NTBlocks.WHITE_SAND, NTBlocks.WHITE_SANDSTONE, NTBlocks.WHITE_SANDSTONE_STAIRS, NTBlocks.WHITE_SANDSTONE_SLAB, null, null, null, null, NTBlocks.WHITE_SANDSTONE_WALL, null, null, NTBlocks.CUT_WHITE_SANDSTONE, NTBlocks.CHISELED_WHITE_SANDSTONE);
        registerSmoothSandstoneRecipes(recipeOutput, "white", NTBlocks.WHITE_SANDSTONE, NTBlocks.CUT_WHITE_SANDSTONE, NTBlocks.SMOOTH_WHITE_SANDSTONE, NTBlocks.SMOOTH_WHITE_SANDSTONE_STAIRS, NTBlocks.SMOOTH_WHITE_SANDSTONE_SLAB, NTBlocks.CUT_WHITE_SANDSTONE_SLAB);

        // ==========================================
        // GEM DYES
        // ==========================================
        gemDye(recipeOutput, NTBlocks.OPAL.cut.get(), Items.CYAN_DYE, "opal");
        gemDye(recipeOutput, NTBlocks.IOLITE.cut.get(), Items.PURPLE_DYE, "iolite");
        gemDye(recipeOutput, NTBlocks.KYANITE.cut.get(), Items.BLUE_DYE, "kyanite");
        gemDye(recipeOutput, NTBlocks.JADEITE.cut.get(), Items.GREEN_DYE, "jadeite");
        gemDye(recipeOutput, NTBlocks.RHODOCHROSITE.cut.get(), Items.PINK_DYE, "rhodochrosite");

        // ==========================================
        // ROCKS (each rock has a gem that is set into its chiseled block)
        // ==========================================
        rockRecipes(recipeOutput, NTBlocks.MARBLE, NTBlocks.KYANITE.cut.get());
        rockRecipes(recipeOutput, NTBlocks.LIMESTONE, NTBlocks.OPAL.cut.get());
        rockRecipes(recipeOutput, NTBlocks.SLATE, NTBlocks.IOLITE.cut.get());
        rockRecipes(recipeOutput, NTBlocks.SERPENTINITE, NTBlocks.JADEITE.cut.get());
        rockRecipes(recipeOutput, NTBlocks.RHYOLITE, NTBlocks.OPAL.cut.get());
        rockRecipes(recipeOutput, NTBlocks.GNEISS, NTBlocks.KYANITE.cut.get());
        rockRecipes(recipeOutput, NTBlocks.TRAVERTINE, NTBlocks.RHODOCHROSITE.cut.get());
        rockRecipes(recipeOutput, NTBlocks.CHALK, NTBlocks.RHODOCHROSITE.cut.get());
        rockRecipes(recipeOutput, NTBlocks.SHALE, NTBlocks.OPAL.cut.get());
        rockRecipes(recipeOutput, NTBlocks.SOAPSTONE, NTBlocks.JADEITE.cut.get());

        // ==========================================
        // THE WOOD LOOP
        // ==========================================
        for (NTWoodSet set : NTBlocks.WOOD_SETS) {
            Block log = set.log.get();
            Block strippedLog = set.strippedLog.get();
            Block planks = set.planks.get();

            planksFromLogs(recipeOutput, planks, log, 4);
            planksFromLogs(recipeOutput, planks, set.wood.get(), 4);
            planksFromLogs(recipeOutput, planks, strippedLog, 4);
            planksFromLogs(recipeOutput, planks, set.strippedWood.get(), 4);

            woodFromLogs(recipeOutput, set.wood.get(), log);
            woodFromLogs(recipeOutput, set.strippedWood.get(), strippedLog);

            stairBuilder(set.stairs.get(), Ingredient.of(planks)).group("planks")
                    .unlockedBy("has_planks", has(planks)).save(recipeOutput);
            slab(recipeOutput, RecipeCategory.BUILDING_BLOCKS, set.slab.get(), planks);
            buttonBuilder(set.button.get(), Ingredient.of(planks)).group("planks")
                    .unlockedBy("has_planks", has(planks)).save(recipeOutput);
            pressurePlate(recipeOutput, set.pressurePlate.get(), planks);
            fenceBuilder(set.fence.get(), Ingredient.of(planks)).group("planks")
                    .unlockedBy("has_planks", has(planks)).save(recipeOutput);
            fenceGateBuilder(set.fenceGate.get(), Ingredient.of(planks)).group("planks")
                    .unlockedBy("has_planks", has(planks)).save(recipeOutput);
            doorBuilder(set.door.get(), Ingredient.of(planks)).group("planks")
                    .unlockedBy("has_planks", has(planks)).save(recipeOutput);
            trapdoorBuilder(set.trapdoor.get(), Ingredient.of(planks)).group("planks")
                    .unlockedBy("has_planks", has(planks)).save(recipeOutput);

            signBuilder(set.signItem.get(), Ingredient.of(planks))
                    .unlockedBy("has_planks", has(planks)).save(recipeOutput);

            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, set.hangingSignItem.get(), 6)
                    .pattern("C C").pattern("SSS").pattern("SSS")
                    .define('C', Items.CHAIN).define('S', strippedLog)
                    .unlockedBy("has_stripped_log", has(strippedLog)).save(recipeOutput);

            Item boat = set.boat.get();
            ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, boat)
                    .pattern("P P").pattern("PPP")
                    .define('P', planks).group("boat")
                    .unlockedBy("in_water", insideOf(Blocks.WATER)).save(recipeOutput);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, set.chestBoat.get())
                    .requires(boat).requires(Blocks.CHEST).group("chest_boat")
                    .unlockedBy("has_boat", has(boat)).save(recipeOutput);
        }
    }

    // --- ROCK AND GEM HELPERS ---

    private void gemDye(RecipeOutput out, Item gem, Item dye, String name) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, dye, 2)
                .requires(gem)
                .unlockedBy("has_" + name, has(gem))
                .save(out, NovamTerram.MOD_ID + ":" + name + "_to_dye");
    }

    private void rockRecipes(RecipeOutput out, NTRockSet rock, Item gem) {
        Block raw = rock.rock.get();
        Block polished = rock.polished.get();
        Block bricks = rock.bricks.get();

        // Cobbled rock: smelt it back into rock, and build stairs, slabs and walls from it
        Block cobble = rock.cobble.get();
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(cobble), RecipeCategory.BUILDING_BLOCKS, raw, 0.1f, 200)
                .unlockedBy("has_cobble", has(cobble)).save(out, NovamTerram.MOD_ID + ":" + rock.name + "_from_smelting_cobble");
        stairBuilder(rock.cobbleStairs.get(), Ingredient.of(cobble)).unlockedBy("has_cobble", has(cobble)).save(out);
        slab(out, RecipeCategory.BUILDING_BLOCKS, rock.cobbleSlab.get(), cobble);
        wall(out, RecipeCategory.DECORATIONS, rock.cobbleWall.get(), cobble);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.cobbleStairs.get(), cobble);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.cobbleSlab.get(), cobble, 2);
        stonecut(out, RecipeCategory.DECORATIONS, rock.cobbleWall.get(), cobble);

        // Mossy cobbled rock, made like vanilla's: cobbled rock with moss or a vine
        Block mossy = rock.mossyCobble.get();
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, mossy)
                .requires(cobble).requires(Items.MOSS_BLOCK)
                .unlockedBy("has_moss_block", has(Items.MOSS_BLOCK)).save(out, NovamTerram.MOD_ID + ":" + rock.name + "_mossy_from_moss");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, mossy)
                .requires(cobble).requires(Items.VINE)
                .unlockedBy("has_vine", has(Items.VINE)).save(out, NovamTerram.MOD_ID + ":" + rock.name + "_mossy_from_vine");
        stairBuilder(rock.mossyStairs.get(), Ingredient.of(mossy)).unlockedBy("has_mossy", has(mossy)).save(out);
        slab(out, RecipeCategory.BUILDING_BLOCKS, rock.mossySlab.get(), mossy);
        wall(out, RecipeCategory.DECORATIONS, rock.mossyWall.get(), mossy);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.mossyStairs.get(), mossy);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.mossySlab.get(), mossy, 2);
        stonecut(out, RecipeCategory.DECORATIONS, rock.mossyWall.get(), mossy);

        // Pillar: two polished blocks on top of each other, like a quartz pillar
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, rock.pillar.get(), 2)
                .pattern("P").pattern("P")
                .define('P', polished)
                .unlockedBy("has_polished", has(polished)).save(out);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.pillar.get(), raw);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.pillar.get(), polished);

        // Tiles: four polished slabs in a square
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, rock.tiles.get(), 4)
                .pattern("SS").pattern("SS")
                .define('S', rock.polishedSlab.get())
                .unlockedBy("has_polished_slab", has(rock.polishedSlab.get())).save(out);
        Block tiles = rock.tiles.get();
        stairBuilder(rock.tileStairs.get(), Ingredient.of(tiles)).unlockedBy("has_tiles", has(tiles)).save(out);
        slab(out, RecipeCategory.BUILDING_BLOCKS, rock.tileSlab.get(), tiles);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, tiles, raw);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, tiles, polished);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.tileStairs.get(), raw);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.tileStairs.get(), polished);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.tileStairs.get(), tiles);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.tileSlab.get(), raw, 2);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.tileSlab.get(), polished, 2);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.tileSlab.get(), tiles, 2);

        // Polished rock and bricks, like granite
        polished(out, RecipeCategory.BUILDING_BLOCKS, polished, raw);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, bricks, 4)
                .pattern("PP").pattern("PP")
                .define('P', polished)
                .unlockedBy("has_polished", has(polished)).save(out);
        // A gem set between two brick slabs gives two chiseled blocks
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, rock.chiseled.get(), 2)
                .pattern("S").pattern("G").pattern("S")
                .define('S', rock.brickSlab.get()).define('G', gem)
                .unlockedBy("has_brick_slab", has(rock.brickSlab.get())).save(out);

        // Stairs, slabs and walls: crafting table and stonecutter
        stairBuilder(rock.stairs.get(), Ingredient.of(raw)).unlockedBy("has_rock", has(raw)).save(out);
        slab(out, RecipeCategory.BUILDING_BLOCKS, rock.slab.get(), raw);
        wall(out, RecipeCategory.DECORATIONS, rock.wall.get(), raw);
        stairBuilder(rock.polishedStairs.get(), Ingredient.of(polished)).unlockedBy("has_polished", has(polished)).save(out);
        slab(out, RecipeCategory.BUILDING_BLOCKS, rock.polishedSlab.get(), polished);
        stairBuilder(rock.brickStairs.get(), Ingredient.of(bricks)).unlockedBy("has_bricks", has(bricks)).save(out);
        slab(out, RecipeCategory.BUILDING_BLOCKS, rock.brickSlab.get(), bricks);
        wall(out, RecipeCategory.DECORATIONS, rock.brickWall.get(), bricks);

        // Parity with vanilla stone: buttons, pressure plates, cracked and mossy bricks, and the deepslate-style walls
        buttonBuilder(rock.button.get(), Ingredient.of(raw)).unlockedBy("has_rock", has(raw)).save(out);
        pressurePlate(out, rock.pressurePlate.get(), raw);
        buttonBuilder(rock.polishedButton.get(), Ingredient.of(polished)).unlockedBy("has_polished", has(polished)).save(out);
        pressurePlate(out, rock.polishedPressurePlate.get(), polished);
        wall(out, RecipeCategory.DECORATIONS, rock.polishedWall.get(), polished);
        wall(out, RecipeCategory.DECORATIONS, rock.tileWall.get(), rock.tiles.get());
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(bricks), RecipeCategory.BUILDING_BLOCKS, rock.crackedBricks.get(), 0.1f, 200)
                .unlockedBy("has_bricks", has(bricks)).save(out, NovamTerram.MOD_ID + ":cracked_" + rock.name + "_bricks_from_smelting");
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(rock.tiles.get()), RecipeCategory.BUILDING_BLOCKS, rock.crackedTiles.get(), 0.1f, 200)
                .unlockedBy("has_tiles", has(rock.tiles.get())).save(out, NovamTerram.MOD_ID + ":cracked_" + rock.name + "_tiles_from_smelting");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, rock.mossyBricks.get())
                .requires(bricks).requires(Items.MOSS_BLOCK)
                .unlockedBy("has_moss_block", has(Items.MOSS_BLOCK)).save(out, NovamTerram.MOD_ID + ":mossy_" + rock.name + "_bricks_from_moss");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, rock.mossyBricks.get())
                .requires(bricks).requires(Items.VINE)
                .unlockedBy("has_vine", has(Items.VINE)).save(out, NovamTerram.MOD_ID + ":mossy_" + rock.name + "_bricks_from_vine");
        Block mossyBricks = rock.mossyBricks.get();
        stairBuilder(rock.mossyBrickStairs.get(), Ingredient.of(mossyBricks)).unlockedBy("has_mossy_bricks", has(mossyBricks)).save(out);
        slab(out, RecipeCategory.BUILDING_BLOCKS, rock.mossyBrickSlab.get(), mossyBricks);
        wall(out, RecipeCategory.DECORATIONS, rock.mossyBrickWall.get(), mossyBricks);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.mossyBrickStairs.get(), mossyBricks);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.mossyBrickSlab.get(), mossyBricks, 2);
        stonecut(out, RecipeCategory.DECORATIONS, rock.mossyBrickWall.get(), mossyBricks);
        stonecut(out, RecipeCategory.DECORATIONS, rock.polishedWall.get(), raw);
        stonecut(out, RecipeCategory.DECORATIONS, rock.polishedWall.get(), polished);
        stonecut(out, RecipeCategory.DECORATIONS, rock.tileWall.get(), rock.tiles.get());

        stonecut(out, RecipeCategory.BUILDING_BLOCKS, polished, raw);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, bricks, raw);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, bricks, polished);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.chiseled.get(), raw);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.stairs.get(), raw);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.slab.get(), raw, 2);
        stonecut(out, RecipeCategory.DECORATIONS, rock.wall.get(), raw);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.polishedStairs.get(), raw);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.polishedSlab.get(), raw, 2);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.polishedStairs.get(), polished);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.polishedSlab.get(), polished, 2);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.brickStairs.get(), raw);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.brickSlab.get(), raw, 2);
        stonecut(out, RecipeCategory.DECORATIONS, rock.brickWall.get(), raw);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.brickStairs.get(), polished);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.brickSlab.get(), polished, 2);
        stonecut(out, RecipeCategory.DECORATIONS, rock.brickWall.get(), polished);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.brickStairs.get(), bricks);
        stonecut(out, RecipeCategory.BUILDING_BLOCKS, rock.brickSlab.get(), bricks, 2);
        stonecut(out, RecipeCategory.DECORATIONS, rock.brickWall.get(), bricks);
    }

    // --- CUSTOM HELPERS ---

    /**
     * Stonecutter recipe saved under this mod's name. The vanilla helper (stonecutterResultFromBase) saves it under
     * "minecraft", which scatters hundreds of files into data/minecraft.
     */
    private static void stonecut(RecipeOutput out, RecipeCategory category, ItemLike result, ItemLike base) {
        stonecut(out, category, result, base, 1);
    }

    private static void stonecut(RecipeOutput out, RecipeCategory category, ItemLike result, ItemLike base, int count) {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(base), category, result, count)
                .unlockedBy(getHasName(base), has(base))
                .save(out, ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, getConversionRecipeName(result, base) + "_stonecutting"));
    }

    private void registerSmoothSandstoneRecipes(RecipeOutput out, String type,
                                                DeferredHolder<Block, ? extends Block> stone,
                                                DeferredHolder<Block, ? extends Block> cut,
                                                DeferredHolder<Block, ? extends Block> smooth,
                                                DeferredHolder<Block, ? extends Block> smoothStairs,
                                                DeferredHolder<Block, ? extends Block> smoothSlab,
                                                DeferredHolder<Block, ? extends Block> cutSlab) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(stone.get()), RecipeCategory.BUILDING_BLOCKS, smooth.get(), 0.1F, 200)
                .unlockedBy("has_stone", has(stone.get()))
                .save(out, ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "smooth_" + type + "_sandstone_from_smelting"));
        stairBuilder(smoothStairs.get(), Ingredient.of(smooth.get())).unlockedBy("has_smooth", has(smooth.get())).save(out);
        slab(out, RecipeCategory.BUILDING_BLOCKS, smoothSlab.get(), smooth.get());
        slab(out, RecipeCategory.BUILDING_BLOCKS, cutSlab.get(), cut.get());
    }

    private void registerSandstoneRecipes(RecipeOutput out,
                                          DeferredHolder<Block, ? extends Block> sand,
                                          DeferredHolder<Block, ? extends Block> stone,
                                          DeferredHolder<Block, ? extends Block> stairs,
                                          DeferredHolder<Block, ? extends Block> slab,
                                          DeferredHolder<Block, ? extends Block> btn,
                                          DeferredHolder<Block, ? extends Block> plate,
                                          DeferredHolder<Block, ? extends Block> fence,
                                          DeferredHolder<Block, ? extends Block> gate,
                                          DeferredHolder<Block, ? extends Block> wall,
                                          DeferredHolder<Block, ? extends Block> door,
                                          DeferredHolder<Block, ? extends Block> trap,
                                          DeferredHolder<Block, ? extends Block> cut,
                                          DeferredHolder<Block, ? extends Block> chiseled) {

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, stone.get())
                .pattern("SS").pattern("SS")
                .define('S', sand.get())
                .unlockedBy("has_sand", has(sand.get())).save(out);

        stairBuilder(stairs.get(), Ingredient.of(stone.get()))
                .unlockedBy("has_stone", has(stone.get())).save(out);

        slab(out, RecipeCategory.BUILDING_BLOCKS, slab.get(), stone.get());

        if(btn != null) buttonBuilder(btn.get(), Ingredient.of(stone.get()))
                .unlockedBy("has_stone", has(stone.get())).save(out);
        if(plate != null) pressurePlate(out, plate.get(), stone.get());
        if(fence != null) fenceBuilder(fence.get(), Ingredient.of(stone.get()))
                .unlockedBy("has_stone", has(stone.get())).save(out);
        if(gate != null) fenceGateBuilder(gate.get(), Ingredient.of(stone.get()))
                .unlockedBy("has_stone", has(stone.get())).save(out);

        wall(out, RecipeCategory.BUILDING_BLOCKS, wall.get(), stone.get());

        if(door != null) doorBuilder(door.get(), Ingredient.of(stone.get()))
                .unlockedBy("has_stone", has(stone.get())).save(out);
        if(trap != null) trapdoorBuilder(trap.get(), Ingredient.of(stone.get()))
                .unlockedBy("has_stone", has(stone.get())).save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, cut.get(), 4)
                .pattern("SS").pattern("SS")
                .define('S', stone.get())
                .unlockedBy("has_stone", has(stone.get())).save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, chiseled.get())
                .pattern("S").pattern("S")
                .define('S', slab.get())
                .unlockedBy("has_slab", has(slab.get())).save(out);
    }

    private void boilSap(RecipeOutput recipeOutput, Item sap, Item syrup, String name) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(sap), RecipeCategory.FOOD, syrup, 0.1F, 300)
                .unlockedBy("has_" + name + "_sap", has(sap))
                .save(recipeOutput, NovamTerram.MOD_ID + ":" + name + "_from_smelting");
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(sap), RecipeCategory.FOOD, syrup, 0.1F, 600)
                .unlockedBy("has_" + name + "_sap", has(sap))
                .save(recipeOutput, NovamTerram.MOD_ID + ":" + name + "_from_campfire");
    }


    /** Herbal tea: a bottle of water, a little sugar and the herbs. */
    private void teaRecipe(RecipeOutput recipeOutput, Item tea, ItemLike herb, int herbCount, String name) {
        Ingredient water =
                net.neoforged.neoforge.common.crafting.DataComponentIngredient.of(false,
                        net.minecraft.core.component.DataComponents.POTION_CONTENTS,
                        new net.minecraft.world.item.alchemy.PotionContents(net.minecraft.world.item.alchemy.Potions.WATER),
                        Items.POTION);
        ShapelessRecipeBuilder b = ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, tea)
                .requires(water).requires(Items.SUGAR).requires(herb, herbCount);
        b.unlockedBy("has_" + name, has(herb)).save(recipeOutput);
    }

    private void flowerToDye(RecipeOutput recipeOutput, DeferredHolder<Block, Block> flower, Item dye, String name) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, dye)
                .requires(flower.get())
                .unlockedBy("has_" + name, has(flower.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":" + getItemName(dye) + "_from_" + name);
    }

    /** Tall flowers give two dyes. */
    private void flowerToDye(RecipeOutput recipeOutput, DeferredHolder<Block, Block> flower, Item dye, int count, String name) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, dye, count)
                .requires(flower.get())
                .unlockedBy("has_" + name, has(flower.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":" + getItemName(dye) + "_from_" + name);
    }

    private void flowerHoney(RecipeOutput recipeOutput, net.neoforged.neoforge.registries.DeferredItem<Item> honey,
                             DeferredHolder<Block, Block> flower, String name) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, honey.get())
                .requires(Items.HONEY_BOTTLE).requires(flower.get(), 2)
                .unlockedBy("has_" + name, has(flower.get()))
                .save(recipeOutput);
    }

    private void wreath(RecipeOutput recipeOutput, DeferredHolder<Block, Block> wreath, DeferredHolder<Block, Block> flower, String name) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, wreath.get())
                .pattern("FFF").pattern("F F").pattern("FFF")
                .define('F', flower.get())
                .unlockedBy("has_" + name, has(flower.get()))
                .save(recipeOutput);
    }

    private void leafCarpetRecipe(RecipeOutput recipeOutput, DeferredHolder<Block, Block> carpet, DeferredHolder<Block, ? extends Block> leaves) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, carpet.get(), 3)
                .pattern("LL")
                .define('L', leaves.get())
                .unlockedBy(getHasName(leaves.get()), has(leaves.get()))
                .save(recipeOutput);
    }

    protected static void planksFromLogs(RecipeOutput recipeOutput, ItemLike pPlanks, Block pLog, int pAmount) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, pPlanks, pAmount)
                .requires(pLog).group("planks")
                .unlockedBy(getHasName(pLog), has(pLog)).save(recipeOutput, NovamTerram.MOD_ID + ":" + getItemName(pPlanks) + "_from_" + getItemName(pLog));
    }

    protected static void woodFromLogs(RecipeOutput recipeOutput, ItemLike pWood, ItemLike pLog) {
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, pWood, 3)
                .pattern("##").pattern("##")
                .define('#', pLog).group("bark")
                .unlockedBy(getHasName(pLog), has(pLog)).save(recipeOutput);
    }

    /** One rock turns into another in a furnace (or in a blast furnace for the harder changes). */
    private void metamorphism(RecipeOutput recipeOutput, Block from, Block to, boolean blast) {
        String name = NovamTerram.MOD_ID + ":metamorphism/" + getItemName(from) + "_to_" + getItemName(to);
        if (blast) {
            SimpleCookingRecipeBuilder.blasting(Ingredient.of(from), RecipeCategory.BUILDING_BLOCKS, to, 0.2f, 300)
                    .unlockedBy(getHasName(from), has(from)).save(recipeOutput, name + "_blasting");
        } else {
            SimpleCookingRecipeBuilder.smelting(Ingredient.of(from), RecipeCategory.BUILDING_BLOCKS, to, 0.1f, 200)
                    .unlockedBy(getHasName(from), has(from)).save(recipeOutput, name + "_smelting");
        }
    }

    protected static void oreSmelting(RecipeOutput recipeOutput, List<ItemLike> pIngredients, RecipeCategory pCategory, ItemLike pResult, float pExperience, int pCookingTIme, String pGroup) {
        oreCooking(recipeOutput, RecipeSerializer.SMELTING_RECIPE, SmeltingRecipe::new, pIngredients, pCategory, pResult, pExperience, pCookingTIme, pGroup, "_from_smelting");
    }

    protected static void oreBlasting(RecipeOutput recipeOutput, List<ItemLike> pIngredients, RecipeCategory pCategory, ItemLike pResult, float pExperience, int pCookingTime, String pGroup) {
        oreCooking(recipeOutput, RecipeSerializer.BLASTING_RECIPE, BlastingRecipe::new, pIngredients, pCategory, pResult, pExperience, pCookingTime, pGroup, "_from_blasting");
    }

    protected static <T extends AbstractCookingRecipe> void oreCooking(RecipeOutput recipeOutput, RecipeSerializer<T> pCookingSerializer, AbstractCookingRecipe.Factory<T> factory, List<ItemLike> pIngredients, RecipeCategory pCategory, ItemLike pResult, float pExperience, int pCookingTime, String pGroup, String pRecipeName) {
        for(ItemLike itemlike : pIngredients) {
            SimpleCookingRecipeBuilder.generic(Ingredient.of(itemlike), pCategory, pResult, pExperience, pCookingTime, pCookingSerializer, factory)
                    .group(pGroup).unlockedBy(getHasName(itemlike), has(itemlike))
                    .save(recipeOutput, NovamTerram.MOD_ID + ":" + getItemName(pResult) + pRecipeName + "_" + getItemName(itemlike));
        }
    }
}
