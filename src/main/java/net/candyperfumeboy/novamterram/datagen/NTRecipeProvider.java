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
import net.neoforged.neoforge.common.Tags;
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
        brewingRecipes(recipeOutput);


        // ==========================================

        // HEATHER HONEY
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, NTItems.HEATHER_HONEY.get())
                .requires(Items.HONEY_BOTTLE).requires(NTBlocks.HEATHER.get(), 3)
                .unlockedBy("has_heather", has(NTBlocks.HEATHER.get()))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, NTItems.MYRTLE_HONEY.get())
                .requires(Items.HONEY_BOTTLE).requires(NTItems.MYRTLE_BERRY.get(), 3)
                .unlockedBy("has_myrtle_berry", has(NTItems.MYRTLE_BERRY.get()))
                .save(recipeOutput);

        // TEAS: brewed in the copper kettle (see brewingRecipes below)
        // CACAO AND TROPICAL FRUIT
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, NTItems.CHOCOLATE_BAR.get(), 3)
                .requires(Items.COCOA_BEANS, 3).requires(Items.SUGAR).requires(Items.MILK_BUCKET)
                .unlockedBy("has_cocoa_beans", has(Items.COCOA_BEANS)).save(recipeOutput);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, NTItems.CHOCOLATE_BANANA.get())
                .requires(NTItems.BANANA.get()).requires(NTItems.CHOCOLATE_BAR.get())
                .unlockedBy("has_banana", has(NTItems.BANANA.get())).save(recipeOutput);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, NTItems.TROPICAL_FRUIT_BOWL.get())
                .requires(Items.BOWL).requires(NTItems.PINEAPPLE.get()).requires(NTItems.BANANA.get())
                .requires(NTItems.PAPAYA.get()).requires(NTItems.PASSION_FRUIT.get())
                .unlockedBy("has_pineapple", has(NTItems.PINEAPPLE.get())).save(recipeOutput);


        // DYES & FLORA
        // ==========================================
        flowerToDye(recipeOutput, NTBlocks.HEATHER, Items.LIGHT_BLUE_DYE, "heather");
        flowerToDye(recipeOutput, NTBlocks.BLUEBELL, Items.LIGHT_BLUE_DYE, "bluebell");


        flowerToDye(recipeOutput, NTBlocks.HEATHER_PETALS, Items.LIGHT_BLUE_DYE, "heather_petals");
        flowerToDye(recipeOutput, NTBlocks.LAVENDER, Items.PURPLE_DYE, "lavender");
        flowerToDye(recipeOutput, NTBlocks.LAVENDER_PETALS, Items.PURPLE_DYE, "lavender_petals");
        flowerToDye(recipeOutput, NTBlocks.ASTER, Items.WHITE_DYE, "aster");
        flowerToDye(recipeOutput, NTBlocks.ASTER_PETALS, Items.WHITE_DYE, "aster_petals");
        flowerToDye(recipeOutput, NTBlocks.TRILLIUM, Items.LIGHT_GRAY_DYE, "trillium");
        flowerToDye(recipeOutput, NTBlocks.THISTLE, Items.PURPLE_DYE, "thistle");
        // every other flower gives a dye of its own colour (tall flowers give two)
        flowerToDye(recipeOutput, NTBlocks.GORSE, Items.YELLOW_DYE, "gorse");
        flowerToDye(recipeOutput, NTBlocks.DESERT_MARIGOLD, Items.YELLOW_DYE, "desert_marigold");
        flowerToDye(recipeOutput, NTBlocks.CALIFORNIA_POPPY, Items.ORANGE_DYE, "california_poppy");
        flowerToDye(recipeOutput, NTBlocks.RED_BANEBERRY, Items.RED_DYE, "red_baneberry");
        flowerToDye(recipeOutput, NTBlocks.OLEANDER, Items.PINK_DYE, "oleander");
        flowerToDye(recipeOutput, NTBlocks.PRAIRIE_CLOVER, Items.PINK_DYE, "prairie_clover");
        flowerToDye(recipeOutput, NTBlocks.PROTEA, Items.PINK_DYE, "protea");
        flowerToDye(recipeOutput, NTBlocks.SNOWDROP, Items.WHITE_DYE, "snowdrop");
        flowerToDye(recipeOutput, NTBlocks.GLACIER_LILY, Items.WHITE_DYE, "glacier_lily");
        flowerToDye(recipeOutput, NTBlocks.IRIS, Items.BLUE_DYE, 2, "iris");
        // Fibres: cotton grass spins into string, cattail reeds press into paper
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.STRING)
                .requires(NTBlocks.COTTON_GRASS.get(), 2)
                .unlockedBy("has_cotton_grass", has(NTBlocks.COTTON_GRASS.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":string_from_cotton_grass");
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.PAPER, 3)
                .define('#', NTBlocks.CATTAIL.get())
                .pattern("###")
                .unlockedBy("has_cattail", has(NTBlocks.CATTAIL.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":paper_from_cattail");
        flowerToDye(recipeOutput, NTBlocks.RED_ALOE, Items.ORANGE_DYE, "red_aloe");
        flowerToDye(recipeOutput, NTBlocks.YUCCA, Items.WHITE_DYE, "yucca");
        // the last of the plants that were only decoration
        flowerToDye(recipeOutput, NTBlocks.SAGEBRUSH, Items.LIGHT_GRAY_DYE, "sagebrush");
        flowerToDye(recipeOutput, NTBlocks.SUNDEW, Items.RED_DYE, "sundew");
        flowerToDye(recipeOutput, NTBlocks.PUYA, Items.CYAN_DYE, "puya");
        flowerToDye(recipeOutput, NTBlocks.YARETA, Items.LIME_DYE, "yareta");
        flowerToDye(recipeOutput, NTBlocks.ROSEMARY, Items.GREEN_DYE, "rosemary");
        flowerToDye(recipeOutput, NTBlocks.PAMPAS_GRASS, Items.WHITE_DYE, 2, "pampas_grass");
        flowerToDye(recipeOutput, NTBlocks.BLUESTEM, Items.ORANGE_DYE, 2, "bluestem");
        flowerToDye(recipeOutput, NTBlocks.CATTAIL, Items.BROWN_DYE, 2, "cattail");
        flowerToDye(recipeOutput, NTBlocks.FROSTBELL, Items.LIGHT_BLUE_DYE, "frostbell");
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
        // Coconut milk: only from the flesh of a cracked coconut, scraped into a glass bottle
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, NTItems.COCONUT_MILK.get())
                .requires(NTItems.COCONUT_FLESH.get()).requires(Items.GLASS_BOTTLE)
                .unlockedBy("has_coconut_flesh", has(NTItems.COCONUT_FLESH.get()))
                .save(recipeOutput, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(net.candyperfumeboy.novamterram.NovamTerram.MOD_ID, "coconut_milk_from_flesh"));
        // Banana bread: wheat either side of a banana, with sugar, like a loaf of bread
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, NTItems.BANANA_BREAD.get())
                .define('W', Items.WHEAT).define('B', NTItems.BANANA.get()).define('S', Items.SUGAR)
                .pattern("WBW").pattern("BSB")
                .unlockedBy("has_banana", has(NTItems.BANANA.get()))
                .save(recipeOutput);
        // Berry jam: berries boiled down with sugar in a bowl
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, NTItems.BERRY_JAM.get())
                .requires(Items.BOWL).requires(Items.SUGAR)
                .requires(net.minecraft.world.item.crafting.Ingredient.of(net.candyperfumeboy.novamterram.item.NTItemTags.FORAGE_BERRIES), 3)
                .unlockedBy("has_blueberry", has(NTItems.BLUEBERRY.get()))
                .save(recipeOutput);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, NTItems.HONEYED_BERRIES.get(), 3)
                .requires(net.minecraft.world.item.crafting.Ingredient.of(net.candyperfumeboy.novamterram.item.NTItemTags.FORAGE_BERRIES), 3)
                .requires(Items.HONEY_BOTTLE)
                .unlockedBy("has_blueberry", has(NTItems.BLUEBERRY.get()))
                .save(recipeOutput);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, NTItems.FORAGERS_STEW.get())
                .requires(Items.BOWL).requires(NTBlocks.PORCINI.get()).requires(NTBlocks.CHANTERELLE_ITEM.get())
                .requires(net.candyperfumeboy.novamterram.item.NTItemTags.FORAGE_BERRIES)
                .unlockedBy("has_porcini", has(NTBlocks.PORCINI.get()))
                .save(recipeOutput);

        // Two inkcaps boil down to black dye
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.BLACK_DYE)
                .requires(NTBlocks.INKCAP.get(), 2)
                .unlockedBy("has_inkcap", has(NTBlocks.INKCAP.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":black_dye_from_inkcap");

        // the four caps of the Mushroom Fields each make a dye (update 142)
        capDye(recipeOutput, NTBlocks.AMBER_CAP, Items.ORANGE_DYE, "orange");
        capDye(recipeOutput, NTBlocks.VIOLET_CAP, Items.PURPLE_DYE, "purple");
        capDye(recipeOutput, NTBlocks.PEARL_CAP, Items.WHITE_DYE, "white");
        capDye(recipeOutput, NTBlocks.WISP_CAP, Items.CYAN_DYE, "cyan");

        // Mushroom soup: a bowl and any two mushrooms (ours or vanilla's) make the ordinary mushroom stew
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, Items.MUSHROOM_STEW)
                .requires(Items.BOWL).requires(net.minecraft.world.item.crafting.Ingredient.of(Tags.Items.MUSHROOMS), 2)
                .unlockedBy("has_porcini", has(NTBlocks.PORCINI.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":mushroom_stew_from_wild_mushrooms");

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
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(NTBlocks.CHANTERELLE_ITEM.get()), RecipeCategory.FOOD, NTItems.SAUTEED_CHANTERELLE.get(), 0.2F, 200)
                .unlockedBy("has_chanterelle", has(NTBlocks.CHANTERELLE_ITEM.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":sauteed_chanterelle_from_smelting");
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(NTBlocks.CHANTERELLE_ITEM.get()), RecipeCategory.FOOD, NTItems.SAUTEED_CHANTERELLE.get(), 0.2F, 100)
                .unlockedBy("has_chanterelle", has(NTBlocks.CHANTERELLE_ITEM.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":sauteed_chanterelle_from_smoking");
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(NTBlocks.CHANTERELLE_ITEM.get()), RecipeCategory.FOOD, NTItems.SAUTEED_CHANTERELLE.get(), 0.2F, 600)
                .unlockedBy("has_chanterelle", has(NTBlocks.CHANTERELLE_ITEM.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":sauteed_chanterelle_from_campfire");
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
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, NTBlocks.OWL_NEST.get())
                .define('S', Items.STICK).define('F', Items.FEATHER)
                .pattern("SSS").pattern("SFS")
                .unlockedBy("has_feather", has(Items.FEATHER))
                .save(recipeOutput);
        flowerToDye(recipeOutput, NTBlocks.NIGHTSHADE, Items.PURPLE_DYE, "nightshade");
        flowerToDye(recipeOutput, NTBlocks.BELLADONNA, Items.BLACK_DYE, "belladonna");
        flowerToDye(recipeOutput, NTBlocks.BLEEDING_HEART, Items.PINK_DYE, "bleeding_heart");
        flowerToDye(recipeOutput, NTBlocks.PURPLE_CONEFLOWER, Items.MAGENTA_DYE, "purple_coneflower");
        flowerToDye(recipeOutput, NTBlocks.WILD_COLUMBINE, Items.ORANGE_DYE, "wild_columbine");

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
        // GLASS
        // ==========================================
        List<ItemLike> GLASS_SMELTABLES = List.of(NTBlocks.OLIVINE_SAND, NTBlocks.AMBER_SAND, NTBlocks.WHITE_SAND);

        oreSmelting(recipeOutput, GLASS_SMELTABLES, RecipeCategory.MISC, Blocks.GLASS, 0.1f, 200, "glass");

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
        // ROCKS
        // ==========================================
        rockRecipes(recipeOutput, NTBlocks.MARBLE);
        rockRecipes(recipeOutput, NTBlocks.LIMESTONE);
        rockRecipes(recipeOutput, NTBlocks.SLATE);
        rockRecipes(recipeOutput, NTBlocks.SERPENTINITE);
        rockRecipes(recipeOutput, NTBlocks.RHYOLITE);
        rockRecipes(recipeOutput, NTBlocks.GNEISS);
        rockRecipes(recipeOutput, NTBlocks.TRAVERTINE);
        rockRecipes(recipeOutput, NTBlocks.CHALK);
        rockRecipes(recipeOutput, NTBlocks.SHALE);
        rockRecipes(recipeOutput, NTBlocks.SOAPSTONE);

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

    // --- ROCK HELPERS ---

    private void rockRecipes(RecipeOutput out, NTRockSet rock) {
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
        // Two brick slabs on top of each other give a chiseled block, like vanilla
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, rock.chiseled.get())
                .pattern("S").pattern("S")
                .define('S', rock.brickSlab.get())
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

    /** Herbal tea: a bottle of water, a little sugar and the herbs. */
    /** The kettle, the fireplace and every tea the kettle brews. */
    private void brewingRecipes(RecipeOutput recipeOutput) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, NTBlocks.COPPER_KETTLE.get())
                .pattern(" N ").pattern("CCC").pattern("CCC")
                .define('C', Items.COPPER_INGOT).define('N', Items.IRON_NUGGET)
                .unlockedBy("has_copper_ingot", has(Items.COPPER_INGOT)).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, NTBlocks.FIREPLACE.get())
                .pattern("B B").pattern("BCB").pattern("BBB")
                .define('B', Items.STONE_BRICKS).define('C', Items.CAMPFIRE)
                .unlockedBy("has_campfire", has(Items.CAMPFIRE)).save(recipeOutput);
        for (net.candyperfumeboy.novamterram.brewing.NTTeas.Brew brew : net.candyperfumeboy.novamterram.brewing.NTTeas.BREWS) {
            KettleRecipeBuilder builder = new KettleRecipeBuilder(brew.tea().get(), brew.brewTime());
            brew.parts().forEach(builder::part);
            builder.save(recipeOutput, brew.id());
        }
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

    private void capDye(RecipeOutput recipeOutput, net.neoforged.neoforge.registries.DeferredBlock<net.minecraft.world.level.block.Block> cap,
                        net.minecraft.world.item.Item dye, String colour) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, dye, 2)
                .requires(cap.get())
                .unlockedBy("has_cap", has(cap.get()))
                .save(recipeOutput, NovamTerram.MOD_ID + ":" + colour + "_dye_from_" + cap.getId().getPath());
    }
}
