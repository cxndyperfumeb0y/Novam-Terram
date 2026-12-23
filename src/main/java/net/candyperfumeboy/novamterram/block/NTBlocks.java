package net.candyperfumeboy.novamterram.block;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTGem.Ore;
import net.candyperfumeboy.novamterram.block.custom.OliveHangingBlock;
import net.candyperfumeboy.novamterram.block.custom.CarvedGourdBlock;
import net.candyperfumeboy.novamterram.block.custom.CarvableGourdBlock;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.candyperfumeboy.novamterram.worldgen.tree.NTTreeGrowers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

public class NTBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(NovamTerram.MOD_ID);

    // ==========================================
    // GEMS & ORES
    // ==========================================
    public static final DeferredBlock<Block> LIGNITE_BLOCK = registerBlock("lignite_block", () -> new Block(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final DeferredBlock<Block> LIGNITE_ORE = ore("lignite_ore", SoundType.STONE);
    public static final DeferredBlock<Block> LIGNITE_NETHER_ORE = ore("lignite_nether_ore", SoundType.NETHER_ORE);
    public static final DeferredBlock<Block> LIGNITE_END_ORE = ore("lignite_end_ore", SoundType.STONE);
    public static final DeferredBlock<Block> DEEPSLATE_LIGNITE_ORE = ore("deepslate_lignite_ore", SoundType.DEEPSLATE);

    // ROCKS: each type of rock, with its polished, brick, chiseled, stair, slab and wall forms
    public static final NTRockSet MARBLE = new NTRockSet("marble", MapColor.QUARTZ, 1.5F);
    public static final NTRockSet LIMESTONE = new NTRockSet("limestone", MapColor.SAND, 1.2F);
    public static final NTRockSet SLATE = new NTRockSet("slate", MapColor.DEEPSLATE, 2.0F);
    public static final NTRockSet SERPENTINITE = new NTRockSet("serpentinite", MapColor.COLOR_GREEN, 1.8F);
    public static final NTRockSet RHYOLITE = new NTRockSet("rhyolite", MapColor.TERRACOTTA_PINK, 2.2F);
    public static final NTRockSet GNEISS = new NTRockSet("gneiss", MapColor.COLOR_GRAY, 2.0F);
    public static final NTRockSet TRAVERTINE = new NTRockSet("travertine", MapColor.TERRACOTTA_YELLOW, 1.3F);
    // Rocks of the vanilla biomes (see NTSurfaceRules.deepRock): chalk under plains and shores, shale under swamps, soapstone under cold forests
    public static final NTRockSet CHALK = new NTRockSet("chalk", MapColor.TERRACOTTA_WHITE, 0.8F);
    public static final NTRockSet SHALE = new NTRockSet("shale", MapColor.TERRACOTTA_GRAY, 1.4F);
    public static final NTRockSet SOAPSTONE = new NTRockSet("soapstone", MapColor.TERRACOTTA_LIGHT_GRAY, 1.0F);
    public static final List<NTRockSet> ROCK_SETS = List.of(MARBLE, LIMESTONE, SLATE, SERPENTINITE, RHYOLITE, GNEISS, TRAVERTINE,
            CHALK, SHALE, SOAPSTONE);

    // GEMS (see NTGem). Ore.rock(host, vein size, attempts per chunk, lowest y, highest y) forms inside one of our rocks;
    // Ore.stone(...) forms in plain stone and deepslate, in the named biomes.
    public static final NTGem OPAL = new NTGem("opal", 0x9FB4F0, false,
            Ore.stone(12, 12, -64, 120, "opal"), Ore.rock("limestone", 8, 12, -20, 90), Ore.rock("rhyolite", 8, 10, -20, 110));
    public static final NTGem IOLITE = new NTGem("iolite", 0x7C74E6, false,
            Ore.stone(5, 3, -64, 0, "slate"), Ore.rock("slate", 7, 10, -40, 60), Ore.rock("gneiss", 7, 7, -40, 40));
    public static final NTGem KYANITE = new NTGem("kyanite", 0x5079CE, false,
            Ore.stone(5, 3, 0, 100, "marble"), Ore.rock("slate", 7, 8, -10, 120), Ore.rock("marble", 7, 10, 20, 200),
            Ore.rock("gneiss", 7, 8, -20, 140));
    public static final NTGem JADEITE = new NTGem("jadeite", 0x6DCE6B, true,
            Ore.stone(5, 3, -50, 40, "serpentinite"), Ore.rock("serpentinite", 7, 10, -30, 80));
    public static final NTGem RHODOCHROSITE = new NTGem("rhodochrosite", 0xD9707A, true,
            Ore.stone(4, 2, -64, -8, "overworld"), Ore.rock("limestone", 6, 7, -50, 30), Ore.rock("marble", 6, 7, -50, 60),
            Ore.rock("travertine", 6, 7, -30, 60));
    public static final NTGem PERIDOT = new NTGem("peridot", 0xB5D84A, false,
            Ore.rock("serpentinite", 7, 8, -30, 80), Ore.rock("rhyolite", 7, 8, -30, 80));
    public static final NTGem GARNET = new NTGem("garnet", 0xC0283A, false,
            Ore.rock("gneiss", 7, 8, -40, 60), Ore.rock("slate", 7, 8, -40, 60));
    public static final NTGem TOURMALINE = new NTGem("tourmaline", 0xD8508C, false, Ore.rock("rhyolite", 7, 8, -20, 90));
    public static final NTGem MOONSTONE = new NTGem("moonstone", 0xDDE3F5, false, Ore.rock("marble", 7, 8, -10, 100));
    public static final NTGem TURQUOISE = new NTGem("turquoise", 0x48D6B8, false,
            Ore.rock("limestone", 7, 8, -20, 70), Ore.rock("travertine", 7, 8, -20, 70));
    public static final NTGem FLUORITE = new NTGem("fluorite", 0x86D8AA, false, Ore.rock("travertine", 7, 8, -40, 50));
    /** In this order: it decides the trim item-model index of each gem. */
    public static final List<NTGem> GEMS = List.of(OPAL, IOLITE, KYANITE, JADEITE, RHODOCHROSITE,
            PERIDOT, GARNET, TOURMALINE, MOONSTONE, TURQUOISE, FLUORITE);

    /** The rock block a host name stands for ("gneiss", "slate", ...). */
    public static Block hostBlock(String host) {
        for (NTRockSet rock : ROCK_SETS) {
            if (rock.name.equals(host)) {
                return rock.rock.get();
            }
        }
        throw new IllegalArgumentException("Unknown host rock " + host);
    }

    // ==========================================
    // HIGHLANDS & TAIGA FLORA
    // ==========================================
    // Autumnal Pine
    public static final DeferredBlock<Block> ORANGE_AUTUMNAL_LEAVES = leaves("orange_autumnal_leaves", Blocks.SPRUCE_LEAVES, NTParticles.ORANGE_LEAF);
    public static final DeferredBlock<Block> YELLOW_AUTUMNAL_LEAVES = leaves("yellow_autumnal_leaves", Blocks.SPRUCE_LEAVES, NTParticles.YELLOW_LEAF);
    /** The yellow leaves of Saffron Grove's golden aspens. */
    public static final DeferredBlock<Block> GOLDEN_ASPEN_LEAVES = leaves("golden_aspen_leaves", Blocks.OAK_LEAVES, NTParticles.YELLOW_LEAF);
    /** Frost-dusted spruce boughs of the Adirondack boreal forest. */
    public static final DeferredBlock<Block> FROSTED_SPRUCE_LEAVES = leaves("frosted_spruce_leaves", Blocks.SPRUCE_LEAVES, null);
    /** The near-black needles of the Appalachian Fraser fir. */
    public static final DeferredBlock<Block> FRASER_FIR_LEAVES = leaves("fraser_fir_leaves", Blocks.SPRUCE_LEAVES, null);
    /** Glossy rhododendron foliage with pink blossom. */
    public static final DeferredBlock<Block> RHODODENDRON_LEAVES = leaves("rhododendron_leaves", Blocks.OAK_LEAVES, null);
    public static final DeferredBlock<Block> BUNCHBERRY = NTFlora.cross("bunchberry", MobEffects.SATURATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> LINGONBERRY = NTFlora.cross("lingonberry", MobEffects.SATURATION, Blocks.FERN, 0.65F);
    public static final DeferredBlock<Block> FLAME_AZALEA = NTFlora.cross("flame_azalea", MobEffects.FIRE_RESISTANCE, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> ORANGE_AUTUMNAL_PINE_SAPLING = NTFlora.sapling("orange_autumnal_pine_sapling", NTTreeGrowers.ORANGE_AUTUMNAL_PINE, Blocks.SPRUCE_SAPLING, 0.3F);
    public static final DeferredBlock<Block> YELLOW_AUTUMNAL_PINE_SAPLING = NTFlora.sapling("yellow_autumnal_pine_sapling", NTTreeGrowers.YELLOW_AUTUMNAL_PINE, Blocks.SPRUCE_SAPLING, 0.3F);
    public static final DeferredBlock<Block> ORANGE_AUTUMNAL_LEAF_CARPET = NTFlora.leafCarpet("orange_autumnal_leaf_carpet", MapColor.COLOR_ORANGE, () -> ORANGE_AUTUMNAL_LEAVES.get(), 0.3F);
    public static final DeferredBlock<Block> YELLOW_AUTUMNAL_LEAF_CARPET = NTFlora.leafCarpet("yellow_autumnal_leaf_carpet", MapColor.COLOR_YELLOW, () -> YELLOW_AUTUMNAL_LEAVES.get(), 0.3F);
    public static final DeferredBlock<Block> MAPLE_LEAF_CARPET = NTFlora.leafCarpet("maple_leaf_carpet", MapColor.COLOR_RED, () -> NTBlocks.MAPLE.leaves.get(), 0.3F);

    // Paulownia
    public static final DeferredBlock<Block> PAULOWNIA_LEAVES = leaves("paulownia_leaves", Blocks.OAK_LEAVES, NTParticles.PAULOWNIA_LEAF);
    public static final DeferredBlock<Block> PAULOWNIA_SAPLING = NTFlora.sapling("paulownia_sapling", NTTreeGrowers.PAULOWNIA, Blocks.OAK_SAPLING, 0.3F);
    public static final DeferredBlock<Block> WHITE_PAULOWNIA_LEAVES = leaves("white_paulownia_leaves", Blocks.OAK_LEAVES, NTParticles.MYRTLE_LEAF);
    public static final DeferredBlock<Block> WHITE_PAULOWNIA_SAPLING = NTFlora.sapling("white_paulownia_sapling", NTTreeGrowers.WHITE_PAULOWNIA, Blocks.OAK_SAPLING, 0.3F);
    public static final DeferredBlock<Block> VIOLET_PAULOWNIA_LEAVES = leaves("violet_paulownia_leaves", Blocks.OAK_LEAVES, NTParticles.PAULOWNIA_LEAF);
    public static final DeferredBlock<Block> VIOLET_PAULOWNIA_SAPLING = NTFlora.sapling("violet_paulownia_sapling", NTTreeGrowers.VIOLET_PAULOWNIA, Blocks.OAK_SAPLING, 0.3F);
    public static final DeferredBlock<Block> WISTERIA_LEAVES = leaves("wisteria_leaves", Blocks.OAK_LEAVES, NTParticles.PURPLE_MYRTLE_LEAF);
    public static final DeferredBlock<Block> JACARANDA_LEAVES = leaves("jacaranda_leaves", Blocks.OAK_LEAVES, null);
    public static final DeferredBlock<Block> JACARANDA_SAPLING = NTFlora.sapling("jacaranda_sapling", NTTreeGrowers.JACARANDA, Blocks.JUNGLE_SAPLING, 0.3F);
    public static final DeferredBlock<Block> WISTERIA_SAPLING = NTFlora.sapling("wisteria_sapling", NTTreeGrowers.WISTERIA, Blocks.OAK_SAPLING, 0.3F);
    public static final DeferredBlock<Block> PAULOWNIA_LEAF_CARPET = NTFlora.leafCarpet("paulownia_leaf_carpet", MapColor.COLOR_PURPLE, () -> PAULOWNIA_LEAVES.get(), 0.3F);

    // Myrtle
    public static final DeferredBlock<Block> WHITE_MYRTLE_LEAVES = leaves("white_myrtle_leaves", Blocks.CHERRY_LEAVES, NTParticles.MYRTLE_LEAF);
    public static final DeferredBlock<Block> WHITE_MYRTLE_SAPLING = NTFlora.sapling("white_myrtle_sapling", NTTreeGrowers.WHITE_MYRTLE, Blocks.OAK_SAPLING, 0.3F);
    public static final DeferredBlock<Block> RED_MYRTLE_LEAVES = leaves("red_myrtle_leaves", Blocks.CHERRY_LEAVES, NTParticles.RED_MYRTLE_LEAF);
    public static final DeferredBlock<Block> RED_MYRTLE_SAPLING = NTFlora.sapling("red_myrtle_sapling", NTTreeGrowers.RED_MYRTLE, Blocks.OAK_SAPLING, 0.3F);
    public static final DeferredBlock<Block> PURPLE_MYRTLE_LEAVES = leaves("purple_myrtle_leaves", Blocks.CHERRY_LEAVES, NTParticles.PURPLE_MYRTLE_LEAF);
    public static final DeferredBlock<Block> PURPLE_MYRTLE_SAPLING = NTFlora.sapling("purple_myrtle_sapling", NTTreeGrowers.PURPLE_MYRTLE, Blocks.OAK_SAPLING, 0.3F);
    /** The white myrtle's carpet (the id stays "myrtle_leaf_carpet" so old worlds keep it). */
    public static final DeferredBlock<Block> MYRTLE_LEAF_CARPET = NTFlora.tintedCarpet("myrtle_leaf_carpet", MapColor.PLANT, () -> WHITE_MYRTLE_LEAVES.get(), 0.3F);
    public static final DeferredBlock<Block> RED_MYRTLE_LEAF_CARPET = NTFlora.tintedCarpet("red_myrtle_leaf_carpet", MapColor.COLOR_RED, () -> RED_MYRTLE_LEAVES.get(), 0.3F);
    public static final DeferredBlock<Block> PURPLE_MYRTLE_LEAF_CARPET = NTFlora.tintedCarpet("purple_myrtle_leaf_carpet", MapColor.COLOR_PURPLE, () -> PURPLE_MYRTLE_LEAVES.get(), 0.3F);

    // ==========================================
    // FLOWERS & PETALS
    // ==========================================
    public static final DeferredBlock<Block> HEATHER = NTFlora.cross("heather", MobEffects.FIRE_RESISTANCE, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> HEATHER_PETALS = NTFlora.petals("heather_petals", 0.3F);
    public static final DeferredBlock<Block> LAVENDER = NTFlora.cross("lavender", MobEffects.REGENERATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> LAVENDER_PETALS = NTFlora.petals("lavender_petals", 0.3F);
    public static final DeferredBlock<Block> ASTER = NTFlora.cross("aster", MobEffects.REGENERATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> ASTER_PETALS = NTFlora.petals("aster_petals", 0.3F);
    public static final DeferredBlock<Block> TRILLIUM = NTFlora.cross("trillium", MobEffects.REGENERATION, Blocks.DANDELION, 0.65F);
    /** Saffron crocus: right-click to pick its threads; they grow back. */
    public static final DeferredBlock<Block> SAFFRON_CROCUS = NTFlora.customCross("saffron_crocus",
            () -> new net.candyperfumeboy.novamterram.block.custom.SaffronCrocusBlock(MobEffects.REGENERATION, 5,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION).noCollission().instabreak()), 0.65F);
    /** A fruiting shrub for the Saffron Grove: right-click ripe ones for pomegranates. */
    public static final DeferredBlock<Block> POMEGRANATE_SHRUB = NTFlora.bush("pomegranate_shrub", () -> net.candyperfumeboy.novamterram.item.NTItems.POMEGRANATE.get(), 0.5F);
    // ---- Tropical fruit plants for the jungles: right-click ripe ones, like the pomegranate shrub ----
    public static final DeferredBlock<Block> PINEAPPLE_PLANT = NTFlora.bush("pineapple_plant", () -> net.candyperfumeboy.novamterram.item.NTItems.PINEAPPLE.get(), 0.5F);
    public static final DeferredBlock<Block> BANANA_PLANT = NTFlora.bush("banana_plant", () -> net.candyperfumeboy.novamterram.item.NTItems.BANANA.get(), 0.5F);
    public static final DeferredBlock<Block> PAPAYA_PLANT = NTFlora.bush("papaya_plant", () -> net.candyperfumeboy.novamterram.item.NTItems.PAPAYA.get(), 0.5F);
    public static final DeferredBlock<Block> PASSION_FRUIT_VINE = NTFlora.bush("passion_fruit_vine", () -> net.candyperfumeboy.novamterram.item.NTItems.PASSION_FRUIT.get(), 0.5F);
    // ---- Banana tree (update 55): a pseudo-stem, big leaves and bunches that ripen hanging beside the stem ----
    public static final DeferredBlock<Block> BANANA_STEM = registerBlock("banana_stem",
            () -> new net.minecraft.world.level.block.RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
                    .mapColor(MapColor.COLOR_LIGHT_GREEN).strength(1.0F).sound(SoundType.BAMBOO_WOOD)));
    public static final DeferredBlock<Block> BANANA_LEAVES = registerBlock("banana_leaves",
            () -> new net.candyperfumeboy.novamterram.block.custom.BananaLeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LEAVES).randomTicks()));
    // No block item: the banana item is what you get from it
    public static final DeferredBlock<Block> BANANA_HANGING = BLOCKS.register("banana_hanging",
            () -> new net.candyperfumeboy.novamterram.block.custom.BananaHangingBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.COCOA).noCollission().instabreak().randomTicks()));
    public static final DeferredBlock<Block> GOLDENROD = NTFlora.cross("goldenrod", MobEffects.MOVEMENT_SPEED, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> AUTUMN_CROCUS = NTFlora.cross("autumn_crocus", MobEffects.REGENERATION, Blocks.DANDELION, 0.65F);
    /** A russet fern for the Autumnal Taiga floor (a plain no-collision plant; it is not a stew flower). */
    public static final DeferredBlock<Block> BRACKEN = NTFlora.cross("bracken", MobEffects.SATURATION, Blocks.FERN, 0.5F);
    /** A wild edible mushroom. It has its own item (below) so the item can be food. */
    public static final DeferredBlock<Block> CHANTERELLE = BLOCKS.register("chanterelle",
            () -> new FlowerBlock(MobEffects.SATURATION, 5, BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION).noCollission().instabreak()));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> CHANTERELLE_ITEM = NTItems.ITEMS.register("chanterelle",
            () -> new BlockItem(CHANTERELLE.get(), new Item.Properties().food(
                    new net.minecraft.world.food.FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).build())));
    public static final DeferredBlock<Block> THISTLE = NTFlora.cross("thistle", MobEffects.DIG_SPEED, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> BROMELIAD = NTFlora.cross("bromeliad", MobEffects.REGENERATION, Blocks.DANDELION, 0.65F);
    // Misty Rainforest flora (update 64)
    public static final DeferredBlock<Block> SWORD_FERN = NTFlora.cross("sword_fern", MobEffects.SATURATION, Blocks.FERN, 0.5F);
    /** Update 70: bank plants of rivers, ponds and lakes (placed only beside water by ShoreFlora). */
    public static final DeferredBlock<Block> MARSH_MARIGOLD = NTFlora.cross("marsh_marigold", MobEffects.SATURATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> PICKERELWEED = NTFlora.tall("pickerelweed", 0.65F);
    public static final DeferredBlock<Block> SKUNK_CABBAGE = NTFlora.cross("skunk_cabbage", MobEffects.SATURATION, Blocks.FERN, 0.5F);
    public static final DeferredBlock<Block> WOOD_SORREL = NTFlora.cross("wood_sorrel", MobEffects.SATURATION, Blocks.FERN, 0.5F);
    // No block item: the olive item is what you get from it
    public static final DeferredBlock<Block> OLIVE_HANGING = BLOCKS.register("olive_hanging",
            () -> new OliveHangingBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.COCOA).noCollission().instabreak().randomTicks()));
    public static final DeferredBlock<Block> OLIVE_LEAVES = registerBlock("olive_leaves",
            () -> new OliveLeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES).randomTicks()));
    // ---- Tea kettle and the fireplace it can hang over (update 83); see brewing/ ----
    public static final DeferredBlock<Block> COPPER_KETTLE = registerBlock("copper_kettle", () -> new net.candyperfumeboy.novamterram.block.custom.KettleBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.5F, 4.0F).sound(SoundType.COPPER).noOcclusion()));
    public static final DeferredBlock<Block> FIREPLACE = registerBlock("fireplace", () -> new net.candyperfumeboy.novamterram.block.custom.FireplaceBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS).strength(2.5F, 6.0F).requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT) ? 14 : 0)));
    // ---- Wreaths: hung on the side of a block, made from eight flowers ----
    public static final DeferredBlock<Block> LAVENDER_WREATH = registerBlock("lavender_wreath", () -> new net.candyperfumeboy.novamterram.block.custom.WreathBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).noCollission().instabreak().sound(SoundType.GRASS).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final DeferredBlock<Block> GOLDENROD_WREATH = registerBlock("goldenrod_wreath", () -> new net.candyperfumeboy.novamterram.block.custom.WreathBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).noCollission().instabreak().sound(SoundType.GRASS).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final DeferredBlock<Block> HEATHER_WREATH = registerBlock("heather_wreath", () -> new net.candyperfumeboy.novamterram.block.custom.WreathBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).noCollission().instabreak().sound(SoundType.GRASS).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final DeferredBlock<Block> SILVER_SAGE = NTFlora.cross("silver_sage", MobEffects.ABSORPTION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> PURPLE_CONEFLOWER = NTFlora.cross("purple_coneflower", MobEffects.DAMAGE_RESISTANCE, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> WILD_COLUMBINE = NTFlora.cross("wild_columbine", MobEffects.JUMP, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> CARDINAL_FLOWER = NTFlora.cross("cardinal_flower", MobEffects.DAMAGE_BOOST, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> BLEEDING_HEART = NTFlora.cross("bleeding_heart", MobEffects.REGENERATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> IRIS = NTFlora.tall("iris", 0.65F);
    public static final DeferredBlock<Block> GORSE = NTFlora.cross("gorse", MobEffects.SATURATION, Blocks.FERN, 0.5F);
    // ---- Coastal Chaparral flora ----
    public static final DeferredBlock<Block> CALIFORNIA_POPPY = NTFlora.cross("california_poppy", MobEffects.REGENERATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> OLEANDER = NTFlora.cross("oleander", MobEffects.REGENERATION, Blocks.ALLIUM, 0.65F);
    public static final DeferredBlock<Block> SAGEBRUSH = NTFlora.cross("sagebrush", MobEffects.SATURATION, Blocks.FERN, 0.5F);
    public static final DeferredBlock<Block> AGAVE = NTFlora.cross("agave", MobEffects.SATURATION, Blocks.FERN, 0.5F);
    public static final DeferredBlock<Block> DRY_GRASS = NTFlora.cross("dry_grass", MobEffects.SATURATION, Blocks.FERN, 0.3F);
    // ---- Blue Grove flora ----
    public static final DeferredBlock<Block> BLUE_MOSS_BLOCK = registerBlock("blue_moss_block",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_BLOCK).mapColor(MapColor.COLOR_LIGHT_BLUE)));
    public static final DeferredBlock<Block> HANGING_BLUE_LICHEN = registerBlock("hanging_blue_lichen",
            () -> new net.candyperfumeboy.novamterram.block.custom.HangingBlueLichenBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.HANGING_ROOTS).mapColor(MapColor.COLOR_LIGHT_BLUE).noCollission().instabreak()));
    public static final DeferredBlock<Block> BLUE_LICHEN = NTFlora.leafCarpet("blue_lichen", MapColor.COLOR_LIGHT_BLUE, null, 0.3F);
    public static final DeferredBlock<Block> GLACIER_LILY = NTFlora.cross("glacier_lily", MobEffects.REGENERATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> FROSTBELL = NTFlora.cross("frostbell", MobEffects.WATER_BREATHING, Blocks.CORNFLOWER, 0.65F);
    public static final DeferredBlock<Block> FROST_FERN = NTFlora.cross("frost_fern", MobEffects.SATURATION, Blocks.FERN, 0.5F);
    /** Glowing mushrooms that grow only at the foot of the Blue Grove's giant trees; bright enough to keep mobs from spawning. */
    public static final DeferredBlock<Block> GLOWCAP = registerBlock("glowcap",
            () -> new FlowerBlock(MobEffects.NIGHT_VISION, 5, BlockBehaviour.Properties.ofFullCopy(Blocks.BROWN_MUSHROOM)
                    .lightLevel(state -> 12).noCollission().instabreak()));
    public static final DeferredBlock<Block> FROST_LUPINE = NTFlora.tall("frost_lupine", 0.65F);
    public static final DeferredBlock<Block> BLUEBERRY_BUSH = NTFlora.bush("blueberry_bush", () -> net.candyperfumeboy.novamterram.item.NTItems.BLUEBERRY.get(), 0.5F);
    public static final DeferredBlock<Block> BLUEBELL = NTFlora.cross("bluebell", MobEffects.NIGHT_VISION, Blocks.CORNFLOWER, 0.65F);
    public static final DeferredBlock<Block> PURPLE_BLUEBELL = NTFlora.cross("purple_bluebell", MobEffects.NIGHT_VISION, Blocks.CORNFLOWER, 0.65F);


    // ---- Thaw Meadows flora: the first flowers of spring, coming up as the snow melts ----
    public static final DeferredBlock<Block> SNOWDROP = NTFlora.cross("snowdrop", MobEffects.SATURATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> VIOLET_CROCUS = NTFlora.cross("violet_crocus", MobEffects.REGENERATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> GOLDEN_CROCUS = NTFlora.cross("golden_crocus", MobEffects.REGENERATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> PASQUEFLOWER = NTFlora.cross("pasqueflower", MobEffects.JUMP, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> SIBERIAN_SQUILL = NTFlora.cross("siberian_squill", MobEffects.REGENERATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> COLTSFOOT = NTFlora.cross("coltsfoot", MobEffects.SATURATION, Blocks.DANDELION, 0.65F);
    /** The dark, catkin-hung leaves of the low willow shrubs of the Thaw Meadows. */
    public static final DeferredBlock<Block> WILLOW_LEAVES = leaves("willow_leaves", Blocks.OAK_LEAVES, null);

    // ---- Silverbirch Taiga: the sapling of its birches (the trunks and leaves are ordinary birch) and its red floor plants ----
    public static final DeferredBlock<Block> RED_BANEBERRY = NTFlora.cross("red_baneberry", MobEffects.SATURATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> SILVERBIRCH_SAPLING = NTFlora.sapling("silverbirch_sapling", NTTreeGrowers.SILVERBIRCH, Blocks.BIRCH_SAPLING, 0.3F);

    // ---- Larch Muskeg: peat and the plants of the bog ----
    public static final DeferredBlock<Block> PEAT = registerBlock("peat",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.TERRACOTTA_BROWN).sound(SoundType.MUD)));
    public static final DeferredBlock<Block> LABRADOR_TEA = NTFlora.cross("labrador_tea", MobEffects.SATURATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> COTTON_GRASS = NTFlora.cross("cotton_grass", MobEffects.SATURATION, Blocks.FERN, 0.65F);
    // ---- Blackwood Forest: the plants of the dark spruce woods and their lakes ----
    public static final DeferredBlock<Block> PORCINI = NTFlora.cross("porcini", MobEffects.SATURATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> WINTERGREEN = NTFlora.cross("wintergreen", MobEffects.SATURATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> TWINFLOWER = NTFlora.cross("twinflower", MobEffects.REGENERATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> GOLDEN_BROOM = NTFlora.cross("golden_broom", MobEffects.SATURATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> WILD_LAVENDER = NTFlora.cross("wild_lavender", MobEffects.REGENERATION, Blocks.ALLIUM, 0.65F);
    public static final DeferredBlock<Block> ROSEMARY = NTFlora.cross("rosemary", MobEffects.SATURATION, Blocks.FERN, 0.5F);
    public static final DeferredBlock<Block> BLANKET_FLOWER = NTFlora.cross("blanket_flower", MobEffects.REGENERATION, Blocks.POPPY, 0.65F);
    public static final DeferredBlock<Block> PRAIRIE_CLOVER = NTFlora.cross("prairie_clover", MobEffects.SATURATION, Blocks.POPPY, 0.65F);
    public static final DeferredBlock<Block> BLUESTEM = NTFlora.tall("bluestem", 0.5F);
    public static final DeferredBlock<Block> YUCCA = NTFlora.cross("yucca", MobEffects.SATURATION, Blocks.FERN, 0.5F);
    public static final DeferredBlock<Block> DESERT_MARIGOLD = NTFlora.cross("desert_marigold", MobEffects.REGENERATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> PRICKLY_PEAR = NTFlora.cross("prickly_pear", MobEffects.SATURATION, Blocks.FERN, 0.5F);
    public static final DeferredBlock<Block> PAMPAS_GRASS = NTFlora.tall("pampas_grass", 0.5F);
    public static final DeferredBlock<Block> ALPINE_GENTIAN = NTFlora.cross("alpine_gentian", MobEffects.REGENERATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> YARETA = NTFlora.cross("yareta", MobEffects.SATURATION, Blocks.FERN, 0.5F);
    public static final DeferredBlock<Block> PUYA = NTFlora.tall("puya", 0.65F);
    public static final DeferredBlock<Block> PROTEA = NTFlora.cross("protea", MobEffects.REGENERATION, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> RED_ALOE = NTFlora.cross("red_aloe", MobEffects.FIRE_RESISTANCE, Blocks.DANDELION, 0.65F);
    public static final DeferredBlock<Block> TORCH_LILY = NTFlora.tall("torch_lily", 0.65F);
    public static final DeferredBlock<Block> ELEPHANT_GRASS = NTFlora.tall("elephant_grass", 0.5F);
    public static final DeferredBlock<Block> CATTAIL = NTFlora.tall("cattail", 0.65F);
    public static final DeferredBlock<Block> JOSHUA_SAPLING = NTFlora.sapling("joshua_sapling", NTTreeGrowers.JOSHUA, Blocks.ACACIA_SAPLING, 0.3F);
    public static final DeferredBlock<Block> CRANBERRY_BUSH = NTFlora.bush("cranberry_bush", () -> net.candyperfumeboy.novamterram.item.NTItems.CRANBERRY.get(), 0.5F);
    // sphagnum moss carpet removed in update 83 (its texture file may still sit unused in textures/block)
    public static final DeferredBlock<Block> HUCKLEBERRY_BUSH = NTFlora.bush("huckleberry_bush", () -> net.candyperfumeboy.novamterram.item.NTItems.HUCKLEBERRY.get(), 0.5F);
    public static final DeferredBlock<Block> SUNDEW = NTFlora.cross("sundew", MobEffects.SATURATION, Blocks.DANDELION, 0.65F);

    // ==========================================
    // SANDS, SOILS & STONE
    // ==========================================
    public static final DeferredBlock<Block> OLIVINE_SAND = sand("olivine_sand", -8356741);
    public static final DeferredBlock<Block> OLIVINE_SANDSTONE = stoneBlock("olivine_sandstone", Blocks.SANDSTONE);
    public static final DeferredBlock<Block> CUT_OLIVINE_SANDSTONE = stoneBlock("cut_olivine_sandstone", Blocks.CUT_SANDSTONE);
    public static final DeferredBlock<Block> CHISELED_OLIVINE_SANDSTONE = stoneBlock("chiseled_olivine_sandstone", Blocks.CHISELED_SANDSTONE);
    public static final DeferredBlock<StairBlock> OLIVINE_SANDSTONE_STAIRS = registerBlock("olivine_sandstone_stairs", () -> new StairBlock(OLIVINE_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE_STAIRS)));
    public static final DeferredBlock<SlabBlock> OLIVINE_SANDSTONE_SLAB = registerBlock("olivine_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE_SLAB)));
    public static final DeferredBlock<WallBlock> OLIVINE_SANDSTONE_WALL = registerBlock("olivine_sandstone_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE_WALL)));
    public static final DeferredBlock<Block> SMOOTH_OLIVINE_SANDSTONE = stoneBlock("smooth_olivine_sandstone", Blocks.SMOOTH_SANDSTONE);
    public static final DeferredBlock<StairBlock> SMOOTH_OLIVINE_SANDSTONE_STAIRS = registerBlock("smooth_olivine_sandstone_stairs", () -> new StairBlock(SMOOTH_OLIVINE_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.SMOOTH_SANDSTONE_STAIRS)));
    public static final DeferredBlock<SlabBlock> SMOOTH_OLIVINE_SANDSTONE_SLAB = registerBlock("smooth_olivine_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SMOOTH_SANDSTONE_SLAB)));
    public static final DeferredBlock<SlabBlock> CUT_OLIVINE_SANDSTONE_SLAB = registerBlock("cut_olivine_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CUT_SANDSTONE_SLAB)));
    public static final DeferredBlock<Block> BLUE_PODZOL = registerBlock("blue_podzol", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.PODZOL).sound(SoundType.ROOTED_DIRT)));
    public static final DeferredBlock<Block> RED_PODZOL = registerBlock("red_podzol", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.PODZOL).sound(SoundType.ROOTED_DIRT)));
    public static final DeferredBlock<Block> WHITE_SAND = sand("white_sand", 0xFFFFFF);

    public static final DeferredBlock<Block> WHITE_SANDSTONE = stoneBlock("white_sandstone", Blocks.SANDSTONE);
    public static final DeferredBlock<Block> CUT_WHITE_SANDSTONE = stoneBlock("cut_white_sandstone", Blocks.CUT_SANDSTONE);
    public static final DeferredBlock<Block> CHISELED_WHITE_SANDSTONE = stoneBlock("chiseled_white_sandstone", Blocks.CHISELED_SANDSTONE);
    public static final DeferredBlock<StairBlock> WHITE_SANDSTONE_STAIRS = registerBlock("white_sandstone_stairs", () -> new StairBlock(WHITE_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE_STAIRS)));
    public static final DeferredBlock<SlabBlock> WHITE_SANDSTONE_SLAB = registerBlock("white_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE_SLAB)));
    public static final DeferredBlock<WallBlock> WHITE_SANDSTONE_WALL = registerBlock("white_sandstone_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE_WALL)));
    public static final DeferredBlock<Block> SMOOTH_WHITE_SANDSTONE = stoneBlock("smooth_white_sandstone", Blocks.SMOOTH_SANDSTONE);
    public static final DeferredBlock<StairBlock> SMOOTH_WHITE_SANDSTONE_STAIRS = registerBlock("smooth_white_sandstone_stairs", () -> new StairBlock(SMOOTH_WHITE_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.SMOOTH_SANDSTONE_STAIRS)));
    public static final DeferredBlock<SlabBlock> SMOOTH_WHITE_SANDSTONE_SLAB = registerBlock("smooth_white_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SMOOTH_SANDSTONE_SLAB)));
    public static final DeferredBlock<SlabBlock> CUT_WHITE_SANDSTONE_SLAB = registerBlock("cut_white_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CUT_SANDSTONE_SLAB)));
    public static final DeferredBlock<Block> SAFFRON_MOSS = registerBlock("saffron_moss", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.GRASS_BLOCK)));

    // Amber set
    public static final DeferredBlock<Block> AMBER_SAND = sand("amber_sand", 0xFFCC00);

    public static final DeferredBlock<Block> AMBER_SANDSTONE = stoneBlock("amber_sandstone", Blocks.SANDSTONE);
    public static final DeferredBlock<Block> CUT_AMBER_SANDSTONE = stoneBlock("cut_amber_sandstone", Blocks.CUT_SANDSTONE);
    public static final DeferredBlock<Block> CHISELED_AMBER_SANDSTONE = stoneBlock("chiseled_amber_sandstone", Blocks.CHISELED_SANDSTONE);
    public static final DeferredBlock<StairBlock> AMBER_SANDSTONE_STAIRS = registerBlock("amber_sandstone_stairs", () -> new StairBlock(AMBER_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE_STAIRS)));
    public static final DeferredBlock<SlabBlock> AMBER_SANDSTONE_SLAB = registerBlock("amber_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE_SLAB)));
    public static final DeferredBlock<WallBlock> AMBER_SANDSTONE_WALL = registerBlock("amber_sandstone_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE_WALL)));
    public static final DeferredBlock<Block> SMOOTH_AMBER_SANDSTONE = stoneBlock("smooth_amber_sandstone", Blocks.SMOOTH_SANDSTONE);
    public static final DeferredBlock<StairBlock> SMOOTH_AMBER_SANDSTONE_STAIRS = registerBlock("smooth_amber_sandstone_stairs", () -> new StairBlock(SMOOTH_AMBER_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.SMOOTH_SANDSTONE_STAIRS)));
    public static final DeferredBlock<SlabBlock> SMOOTH_AMBER_SANDSTONE_SLAB = registerBlock("smooth_amber_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SMOOTH_SANDSTONE_SLAB)));
    public static final DeferredBlock<SlabBlock> CUT_AMBER_SANDSTONE_SLAB = registerBlock("cut_amber_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CUT_SANDSTONE_SLAB)));

    public static final DeferredBlock<Block> PETRIFIED_CACTUS = registerBlock("petrified_cactus", () -> new net.candyperfumeboy.novamterram.block.custom.PetrifiedCactusBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CACTUS).sound(SoundType.STONE)));

    // ==========================================
    // WOOD SETS (all blocks and items for each wood are in NTWoodSet)
    // ==========================================
    public static final NTWoodSet BLUE_SPRUCE = new NTWoodSet("blue_spruce", NTWoodTypes.BLUE_SPRUCE_BLOCK_SET, NTWoodTypes.BLUE_SPRUCE,
            NTTreeGrowers.BLUE_SPRUCE, Blocks.SPRUCE_LOG, Blocks.SPRUCE_PLANKS, NTParticles.BLUE_SPRUCE_LEAF);
    public static final NTWoodSet TEAK = new NTWoodSet("teak", NTWoodTypes.TEAK_SET, NTWoodTypes.TEAK,
            NTTreeGrowers.TEAK, Blocks.JUNGLE_LOG, Blocks.JUNGLE_PLANKS, null);
    public static final NTWoodSet BALSA = new NTWoodSet("balsa", NTWoodTypes.BALSA_SET, NTWoodTypes.BALSA,
            NTTreeGrowers.BALSA, Blocks.OAK_LOG, Blocks.OAK_PLANKS, null);
    public static final NTWoodSet MAHOGANY = new NTWoodSet("mahogany", NTWoodTypes.MAHOGANY_SET, NTWoodTypes.MAHOGANY,
            NTTreeGrowers.MAHOGANY, Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_PLANKS, null);
    public static final NTWoodSet ASPEN = new NTWoodSet("aspen", NTWoodTypes.ASPEN_SET, NTWoodTypes.ASPEN,
            NTTreeGrowers.ASPEN, Blocks.BIRCH_LOG, Blocks.BIRCH_PLANKS, null);

    // Gourds for the Autumnal Taiga floor
    // carved and lit versions come first: the whole gourds below refer to them
    public static final DeferredBlock<Block> CARVED_WHITE_PUMPKIN = registerBlock("carved_white_pumpkin",
            () -> new CarvedGourdBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CARVED_PUMPKIN).mapColor(MapColor.QUARTZ)));
    public static final DeferredBlock<Block> WHITE_JACK_O_LANTERN = registerBlock("white_jack_o_lantern",
            () -> new CarvedGourdBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.JACK_O_LANTERN).mapColor(MapColor.QUARTZ)));
    public static final DeferredBlock<Block> CARVED_STRIPED_SQUASH = registerBlock("carved_striped_squash",
            () -> new CarvedGourdBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CARVED_PUMPKIN).mapColor(MapColor.COLOR_LIGHT_GREEN)));
    public static final DeferredBlock<Block> STRIPED_JACK_O_LANTERN = registerBlock("striped_jack_o_lantern",
            () -> new CarvedGourdBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.JACK_O_LANTERN).mapColor(MapColor.COLOR_LIGHT_GREEN)));
    public static final DeferredBlock<Block> WHITE_PUMPKIN = registerBlock("white_pumpkin",
            () -> new CarvableGourdBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.PUMPKIN).mapColor(MapColor.QUARTZ), CARVED_WHITE_PUMPKIN));
    public static final DeferredBlock<Block> STRIPED_SQUASH = registerBlock("striped_squash",
            () -> new CarvableGourdBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.PUMPKIN).mapColor(MapColor.COLOR_LIGHT_GREEN), CARVED_STRIPED_SQUASH));

    /** Maple: red leaves (the red autumn tree), a warm light wood. The Autumnal Taiga's one wood. */
    public static final NTWoodSet MAPLE = new NTWoodSet("maple", NTWoodTypes.MAPLE_SET, NTWoodTypes.MAPLE,
            NTTreeGrowers.MAPLE, Blocks.OAK_LOG, Blocks.OAK_PLANKS, NTParticles.RED_LEAF);

    /** Saffron Grove woods: almond (pale pink blossom) and pistachio (olive green, broad and low). */
    public static final NTWoodSet ALMOND = new NTWoodSet("almond", NTWoodTypes.ALMOND_SET, NTWoodTypes.ALMOND,
            NTTreeGrowers.ALMOND, Blocks.CHERRY_LOG, Blocks.CHERRY_PLANKS, null);
    public static final NTWoodSet PISTACHIO = new NTWoodSet("pistachio", NTWoodTypes.PISTACHIO_SET, NTWoodTypes.PISTACHIO,
            NTTreeGrowers.PISTACHIO, Blocks.ACACIA_LOG, Blocks.ACACIA_PLANKS, null);

    public static final NTWoodSet HICKORY = new NTWoodSet("hickory", NTWoodTypes.HICKORY_SET, NTWoodTypes.HICKORY,
            NTTreeGrowers.HICKORY, Blocks.OAK_LOG, Blocks.OAK_PLANKS, null);
    public static final NTWoodSet RED_CEDAR = new NTWoodSet("red_cedar", NTWoodTypes.RED_CEDAR_SET, NTWoodTypes.RED_CEDAR,
            NTTreeGrowers.RED_CEDAR, Blocks.SPRUCE_LOG, Blocks.SPRUCE_PLANKS, null);

    /** Larch: the lacy gold conifer of the Muskeg, with a pale straw-gold wood. */
    public static final NTWoodSet LARCH = new NTWoodSet("larch", NTWoodTypes.LARCH_SET, NTWoodTypes.LARCH,
            NTTreeGrowers.LARCH, Blocks.SPRUCE_LOG, Blocks.SPRUCE_PLANKS, null);

    /** Red spruce: the dark conifer of the Blackwood Forest, with deep red-brown wood. */
    public static final NTWoodSet RED_SPRUCE = new NTWoodSet("red_spruce", NTWoodTypes.RED_SPRUCE_SET, NTWoodTypes.RED_SPRUCE,
            NTTreeGrowers.RED_SPRUCE, Blocks.SPRUCE_LOG, Blocks.SPRUCE_PLANKS, null);

    /** Baobab: the great swollen tree of the savanna, with grey bark and a pale, warm wood. */
    public static final NTWoodSet BAOBAB = new NTWoodSet("baobab", NTWoodTypes.BAOBAB_SET, NTWoodTypes.BAOBAB,
            NTTreeGrowers.BAOBAB, Blocks.ACACIA_LOG, Blocks.ACACIA_PLANKS, null);

    /** Miombo: the fine-grained salmon-orange timber of the miombo woodland, with rough warm-brown bark and its own lime-olive leaves. */
    public static final NTWoodSet MIOMBO = new NTWoodSet("miombo", NTWoodTypes.MIOMBO_SET, NTWoodTypes.MIOMBO,
            NTTreeGrowers.MIOMBO, Blocks.ACACIA_LOG, Blocks.ACACIA_PLANKS, null);

    /** Willow: the pale, soft, yellow-grey timber of the river bottoms, with its own silvery-green leaves. */
    public static final NTWoodSet WILLOW = new NTWoodSet("weeping_willow", NTWoodTypes.WILLOW_SET, NTWoodTypes.WILLOW,
            NTTreeGrowers.WILLOW, Blocks.OAK_LOG, Blocks.OAK_PLANKS, null);

    /** Alder: the pinkish timber of the carr, with a dark grey bark and deep blue-green leaves. */
    public static final NTWoodSet ALDER = new NTWoodSet("alder", NTWoodTypes.ALDER_SET, NTWoodTypes.ALDER,
            NTTreeGrowers.ALDER, Blocks.BIRCH_LOG, Blocks.BIRCH_PLANKS, null);

    /** Rosewood: the dark red-purple timber of the monsoon forest. */
    public static final NTWoodSet ROSEWOOD = new NTWoodSet("rosewood", NTWoodTypes.ROSEWOOD_SET, NTWoodTypes.ROSEWOOD,
            NTTreeGrowers.ROSEWOOD, Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_PLANKS, null);

    public static final List<NTWoodSet> WOOD_SETS = List.of(BLUE_SPRUCE, TEAK, BALSA, MAHOGANY, ASPEN, HICKORY, RED_CEDAR, MAPLE, ALMOND, PISTACHIO, LARCH, RED_SPRUCE, BAOBAB, MIOMBO, WILLOW, ALDER, ROSEWOOD);

    /** Vanilla woods that get a bird feeder (the mod's own woods are added from WOOD_SETS). */
    public static final List<String> VANILLA_FEEDER_WOODS = List.of("oak", "spruce", "birch", "jungle", "acacia",
            "dark_oak", "mangrove", "cherry", "bamboo", "crimson", "warped");

    /** One bird feeder per wood, keyed by wood name (e.g. "oak", "teak"). */
    public static final java.util.Map<String, DeferredBlock<Block>> BIRD_FEEDERS = birdFeeders();

    private static java.util.Map<String, DeferredBlock<Block>> birdFeeders() {
        java.util.Map<String, DeferredBlock<Block>> map = new java.util.LinkedHashMap<>();
        List<String> names = new java.util.ArrayList<>(VANILLA_FEEDER_WOODS);
        for (NTWoodSet set : WOOD_SETS) names.add(set.name);
        for (String wood : names) {
            map.put(wood, registerBlock(wood + "_bird_feeder",
                    () -> new net.candyperfumeboy.novamterram.block.custom.BirdFeederBlock(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.WOOD).strength(0.5F).sound(SoundType.WOOD).noOcclusion())));
        }
        return map;
    }

    /** A flower-pot version of every sapling, so they can be potted like the vanilla ones. (No items: the pot is the block.) */
    public static final List<DeferredBlock<FlowerPotBlock>> POTTED_SAPLINGS = pottedSaplings();

    private static List<DeferredBlock<FlowerPotBlock>> pottedSaplings() {
        List<DeferredBlock<? extends Block>> saplings = new java.util.ArrayList<>();
        for (NTWoodSet set : WOOD_SETS) {
            saplings.add(set.sapling);
        }
        for (NTFlora.Plant plant : NTFlora.ALL) {
            if (plant.kind() == NTFlora.Kind.SAPLING) saplings.add(plant.block());
        }
        List<DeferredBlock<FlowerPotBlock>> pots = new java.util.ArrayList<>();
        for (DeferredBlock<? extends Block> sapling : saplings) {
            pots.add(BLOCKS.register("potted_" + sapling.getId().getPath(),
                    () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, sapling,
                            BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_OAK_SAPLING))));
        }
        return pots;
    }

    // ==========================================
    // FIRE
    // ==========================================
    /** Called from common setup. Same numbers as the vanilla wood blocks. */
    public static void registerWoodLogic() {
        FireBlock fire = (FireBlock) Blocks.FIRE;

        // Tell the empty flower pot about our potted saplings
        FlowerPotBlock emptyPot = (FlowerPotBlock) Blocks.FLOWER_POT;
        for (DeferredBlock<FlowerPotBlock> pot : POTTED_SAPLINGS) {
            emptyPot.addPlant(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(pot.get().getPotted()), pot);
        }

        for (NTWoodSet set : WOOD_SETS) {
            for (Supplier<? extends Block> log : List.<Supplier<? extends Block>>of(set.log, set.wood, set.strippedLog, set.strippedWood)) {
                fire.setFlammable(log.get(), 5, 5);
            }
            for (Supplier<? extends Block> part : List.<Supplier<? extends Block>>of(set.planks, set.stairs, set.slab, set.fence, set.fenceGate)) {
                fire.setFlammable(part.get(), 5, 20);
            }
            fire.setFlammable(set.leaves.get(), 30, 60);
        }

        for (DeferredBlock<Block> leaves : List.of(ORANGE_AUTUMNAL_LEAVES, YELLOW_AUTUMNAL_LEAVES, GOLDEN_ASPEN_LEAVES, PAULOWNIA_LEAVES,
                FROSTED_SPRUCE_LEAVES, FRASER_FIR_LEAVES, RHODODENDRON_LEAVES,
                WHITE_MYRTLE_LEAVES, RED_MYRTLE_LEAVES, PURPLE_MYRTLE_LEAVES, OLIVE_LEAVES,
                WHITE_PAULOWNIA_LEAVES, VIOLET_PAULOWNIA_LEAVES, WISTERIA_LEAVES, WILLOW_LEAVES, JACARANDA_LEAVES, BANANA_LEAVES)) {
            fire.setFlammable(leaves.get(), 30, 60);
        }
    }

    // ==========================================
    // HELPERS
    // ==========================================
    /** Registers a block together with its normal block item. */
    static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        DeferredBlock<T> registered = BLOCKS.register(name, block);
        NTItems.ITEMS.register(name, () -> new BlockItem(registered.get(), new Item.Properties()));
        return registered;
    }

    private static DeferredBlock<Block> ore(String name, SoundType sound) {
        return registerBlock(name, () -> new DropExperienceBlock(UniformInt.of(2, 4),
                BlockBehaviour.Properties.of().strength(3f).requiresCorrectToolForDrops().sound(sound)));
    }

    private static DeferredBlock<Block> leaves(String name, Block copyFrom, Supplier<? extends ParticleOptions> particle) {
        return registerBlock(name, () -> new NTParticleLeavesBlock(BlockBehaviour.Properties.ofFullCopy(copyFrom), particle));
    }





    private static DeferredBlock<Block> sand(String name, int dustColor) {
        return registerBlock(name, () -> new ColoredFallingBlock(new ColorRGBA(dustColor),
                BlockBehaviour.Properties.ofFullCopy(Blocks.SAND).sound(SoundType.SAND)));
    }

    private static DeferredBlock<Block> stoneBlock(String name, Block copyFrom) {
        return registerBlock(name, () -> new Block(BlockBehaviour.Properties.ofFullCopy(copyFrom).sound(SoundType.STONE)));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }

    // ==========================================
    // LEAVES
    // ==========================================
    /** Leaves that can drop a falling-leaf particle. Pass null for no particle. */
    static class NTParticleLeavesBlock extends LeavesBlock {
        @Nullable
        private final Supplier<? extends ParticleOptions> particle;

        NTParticleLeavesBlock(Properties properties, @Nullable Supplier<? extends ParticleOptions> particle) {
            super(properties);
            this.particle = particle;
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            super.animateTick(state, level, pos, random);

            if (this.particle != null && random.nextInt(15) == 0 && level.isEmptyBlock(pos.below())) {
                level.addParticle(this.particle.get(),
                        pos.getX() + random.nextDouble(), pos.getY() - 0.05D, pos.getZ() + random.nextDouble(),
                        0.0D, 0.0D, 0.0D);
            }
        }
    }

    /** Olive leaves also grow olives underneath. */
    private static class OliveLeavesBlock extends NTParticleLeavesBlock {
        OliveLeavesBlock(Properties properties) {
            super(properties, null);
        }

        @Override
        public boolean isRandomlyTicking(BlockState state) {
            return true; // Normal leaves only tick to decay, these also need to grow olives
        }

        @Override
        public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            super.randomTick(state, level, pos, random); // Keeps vanilla leaf decay

            if (random.nextFloat() < 0.05f && level.isEmptyBlock(pos.below())) {
                level.setBlock(pos.below(), OLIVE_HANGING.get().defaultBlockState().setValue(OliveHangingBlock.AGE, 0), 3);
            }
        }
    }
}
