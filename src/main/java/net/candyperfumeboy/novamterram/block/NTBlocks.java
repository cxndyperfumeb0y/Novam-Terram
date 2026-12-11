package net.candyperfumeboy.novamterram.block;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.custom.AuraBlock;
import net.candyperfumeboy.novamterram.block.custom.BluebellClusterBlock;
import net.candyperfumeboy.novamterram.block.custom.OliveHangingBlock;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.candyperfumeboy.novamterram.worldgen.tree.NTTreeGrowers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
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
    public static final DeferredBlock<Block> OPAL_BLOCK = gemBlock("opal_block", AuraBlock.GemAura.OPAL);
    public static final DeferredBlock<Block> OPAL_ORE = ore("opal_ore", SoundType.STONE);
    public static final DeferredBlock<Block> IOLITE_BLOCK = gemBlock("iolite_block", AuraBlock.GemAura.IOLITE);
    public static final DeferredBlock<Block> IOLITE_ORE = ore("iolite_ore", SoundType.STONE);
    public static final DeferredBlock<Block> KYANITE_BLOCK = gemBlock("kyanite_block", AuraBlock.GemAura.KYANITE);
    public static final DeferredBlock<Block> KYANITE_ORE = ore("kyanite_ore", SoundType.STONE);
    public static final DeferredBlock<Block> JADEITE_BLOCK = gemBlock("jadeite_block", AuraBlock.GemAura.JADEITE);
    public static final DeferredBlock<Block> JADEITE_ORE = ore("jadeite_ore", SoundType.STONE);
    public static final DeferredBlock<Block> RHODOCHROSITE_BLOCK = gemBlock("rhodochrosite_block", AuraBlock.GemAura.RHODOCHROSITE);
    public static final DeferredBlock<Block> RHODOCHROSITE_ORE = ore("rhodochrosite_ore", SoundType.STONE);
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

    /** Cuts rough gems into gemstones (see lapidary/). */
    public static final DeferredBlock<Block> LAPIDARY_TABLE = registerBlock("lapidary_table", () -> new net.candyperfumeboy.novamterram.block.custom.LapidaryTableBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.5f).requiresCorrectToolForDrops().sound(SoundType.STONE)));

    /** Pegmatite: coarse pink-white granite that forms in veins, and where the rarer crystals grow. */
    public static final DeferredBlock<Block> PEGMATITE = registerBlock("pegmatite", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.TERRACOTTA_PINK).strength(2.4f, 6.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)));

    // THE NEWER GEMS (see NTGem): the hosts say which rock each one forms in. Only some also form geodes.
    public static final NTGem PERIDOT = new NTGem("peridot", 0xB5D84A, true, "serpentinite", "rhyolite");
    public static final NTGem GARNET = new NTGem("garnet", 0xC0283A, true, "gneiss", "slate");
    public static final NTGem TOURMALINE = new NTGem("tourmaline", 0xD8508C, true, "pegmatite", "rhyolite");
    public static final NTGem MOONSTONE = new NTGem("moonstone", 0xDDE3F5, true, "pegmatite", "marble");
    public static final NTGem TURQUOISE = new NTGem("turquoise", 0x48D6B8, true, "limestone", "travertine");
    public static final NTGem FLUORITE = new NTGem("fluorite", 0x86D8AA, true, "pegmatite", "travertine");
    public static final NTGem JET = new NTGem("jet", 0x5A5866, false, "shale", "soapstone");
    public static final List<NTGem> GEMS = List.of(PERIDOT, GARNET, TOURMALINE, MOONSTONE, TURQUOISE, FLUORITE, JET);

    /** The rock block a host name stands for ("gneiss", "pegmatite", ...). */
    public static Block hostBlock(String host) {
        if (host.equals("pegmatite")) {
            return PEGMATITE.get();
        }
        for (NTRockSet rock : ROCK_SETS) {
            if (rock.name.equals(host)) {
                return rock.rock.get();
            }
        }
        throw new IllegalArgumentException("Unknown host rock " + host);
    }

    // GEM ORES THAT FORM INSIDE A SPECIFIC ROCK (named after the rock first, like "deepslate_iron_ore")
    public static final DeferredBlock<Block> LIMESTONE_OPAL_ORE = ore("limestone_opal_ore", SoundType.STONE);
    public static final DeferredBlock<Block> SLATE_IOLITE_ORE = ore("slate_iolite_ore", SoundType.STONE);
    public static final DeferredBlock<Block> SLATE_KYANITE_ORE = ore("slate_kyanite_ore", SoundType.STONE);
    public static final DeferredBlock<Block> MARBLE_KYANITE_ORE = ore("marble_kyanite_ore", SoundType.STONE);
    public static final DeferredBlock<Block> SERPENTINITE_JADEITE_ORE = ore("serpentinite_jadeite_ore", SoundType.STONE);
    public static final DeferredBlock<Block> LIMESTONE_RHODOCHROSITE_ORE = ore("limestone_rhodochrosite_ore", SoundType.STONE);
    public static final DeferredBlock<Block> MARBLE_RHODOCHROSITE_ORE = ore("marble_rhodochrosite_ore", SoundType.STONE);
    public static final DeferredBlock<Block> RHYOLITE_OPAL_ORE = ore("rhyolite_opal_ore", SoundType.STONE);
    public static final DeferredBlock<Block> TRAVERTINE_RHODOCHROSITE_ORE = ore("travertine_rhodochrosite_ore", SoundType.STONE);
    public static final DeferredBlock<Block> GNEISS_KYANITE_ORE = ore("gneiss_kyanite_ore", SoundType.STONE);
    public static final DeferredBlock<Block> GNEISS_IOLITE_ORE = ore("gneiss_iolite_ore", SoundType.STONE);
    public static final List<DeferredBlock<Block>> HOST_ORES = List.of(RHYOLITE_OPAL_ORE, TRAVERTINE_RHODOCHROSITE_ORE,
            GNEISS_KYANITE_ORE, GNEISS_IOLITE_ORE, LIMESTONE_OPAL_ORE, SLATE_IOLITE_ORE, SLATE_KYANITE_ORE,
            MARBLE_KYANITE_ORE, SERPENTINITE_JADEITE_ORE, LIMESTONE_RHODOCHROSITE_ORE, MARBLE_RHODOCHROSITE_ORE);

    // THE GEM ORES AS THEY APPEAR IN DEEPSLATE
    public static final DeferredBlock<Block> DEEPSLATE_OPAL_ORE = ore("deepslate_opal_ore", SoundType.DEEPSLATE);
    public static final DeferredBlock<Block> DEEPSLATE_IOLITE_ORE = ore("deepslate_iolite_ore", SoundType.DEEPSLATE);
    public static final DeferredBlock<Block> DEEPSLATE_KYANITE_ORE = ore("deepslate_kyanite_ore", SoundType.DEEPSLATE);
    public static final DeferredBlock<Block> DEEPSLATE_JADEITE_ORE = ore("deepslate_jadeite_ore", SoundType.DEEPSLATE);
    public static final DeferredBlock<Block> DEEPSLATE_RHODOCHROSITE_ORE = ore("deepslate_rhodochrosite_ore", SoundType.DEEPSLATE);
    public static final List<DeferredBlock<Block>> DEEPSLATE_GEM_ORES = List.of(DEEPSLATE_OPAL_ORE, DEEPSLATE_IOLITE_ORE,
            DEEPSLATE_KYANITE_ORE, DEEPSLATE_JADEITE_ORE, DEEPSLATE_RHODOCHROSITE_ORE);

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
    public static final DeferredBlock<Block> BUNCHBERRY = flower("bunchberry", MobEffects.SATURATION, Blocks.DANDELION);
    public static final DeferredBlock<Block> LINGONBERRY = flower("lingonberry", MobEffects.SATURATION, Blocks.FERN);
    public static final DeferredBlock<Block> FLAME_AZALEA = flower("flame_azalea", MobEffects.FIRE_RESISTANCE, Blocks.DANDELION);
    public static final DeferredBlock<Block> ORANGE_AUTUMNAL_PINE_SAPLING = sapling("orange_autumnal_pine_sapling", NTTreeGrowers.ORANGE_AUTUMNAL_PINE, Blocks.SPRUCE_SAPLING);
    public static final DeferredBlock<Block> YELLOW_AUTUMNAL_PINE_SAPLING = sapling("yellow_autumnal_pine_sapling", NTTreeGrowers.YELLOW_AUTUMNAL_PINE, Blocks.SPRUCE_SAPLING);
    public static final DeferredBlock<Block> ORANGE_AUTUMNAL_LEAF_CARPET = leafCarpet("orange_autumnal_leaf_carpet", MapColor.COLOR_ORANGE);
    public static final DeferredBlock<Block> YELLOW_AUTUMNAL_LEAF_CARPET = leafCarpet("yellow_autumnal_leaf_carpet", MapColor.COLOR_YELLOW);
    public static final DeferredBlock<Block> MAPLE_LEAF_CARPET = leafCarpet("maple_leaf_carpet", MapColor.COLOR_RED);

    // Paulownia
    public static final DeferredBlock<Block> PAULOWNIA_LEAVES = leaves("paulownia_leaves", Blocks.OAK_LEAVES, NTParticles.PAULOWNIA_LEAF);
    public static final DeferredBlock<Block> PAULOWNIA_SAPLING = sapling("paulownia_sapling", NTTreeGrowers.PAULOWNIA, Blocks.OAK_SAPLING);
    public static final DeferredBlock<Block> WHITE_PAULOWNIA_LEAVES = leaves("white_paulownia_leaves", Blocks.OAK_LEAVES, NTParticles.MYRTLE_LEAF);
    public static final DeferredBlock<Block> WHITE_PAULOWNIA_SAPLING = sapling("white_paulownia_sapling", NTTreeGrowers.WHITE_PAULOWNIA, Blocks.OAK_SAPLING);
    public static final DeferredBlock<Block> VIOLET_PAULOWNIA_LEAVES = leaves("violet_paulownia_leaves", Blocks.OAK_LEAVES, NTParticles.PAULOWNIA_LEAF);
    public static final DeferredBlock<Block> VIOLET_PAULOWNIA_SAPLING = sapling("violet_paulownia_sapling", NTTreeGrowers.VIOLET_PAULOWNIA, Blocks.OAK_SAPLING);
    public static final DeferredBlock<Block> WISTERIA_LEAVES = leaves("wisteria_leaves", Blocks.OAK_LEAVES, NTParticles.PURPLE_MYRTLE_LEAF);
    public static final DeferredBlock<Block> WISTERIA_SAPLING = sapling("wisteria_sapling", NTTreeGrowers.WISTERIA, Blocks.OAK_SAPLING);
    public static final DeferredBlock<Block> PAULOWNIA_LEAF_CARPET = leafCarpet("paulownia_leaf_carpet", MapColor.COLOR_PURPLE);

    // Myrtle
    public static final DeferredBlock<Block> WHITE_MYRTLE_LEAVES = leaves("white_myrtle_leaves", Blocks.CHERRY_LEAVES, NTParticles.MYRTLE_LEAF);
    public static final DeferredBlock<Block> WHITE_MYRTLE_SAPLING = sapling("white_myrtle_sapling", NTTreeGrowers.WHITE_MYRTLE, Blocks.OAK_SAPLING);
    public static final DeferredBlock<Block> RED_MYRTLE_LEAVES = leaves("red_myrtle_leaves", Blocks.CHERRY_LEAVES, NTParticles.RED_MYRTLE_LEAF);
    public static final DeferredBlock<Block> RED_MYRTLE_SAPLING = sapling("red_myrtle_sapling", NTTreeGrowers.RED_MYRTLE, Blocks.OAK_SAPLING);
    public static final DeferredBlock<Block> PURPLE_MYRTLE_LEAVES = leaves("purple_myrtle_leaves", Blocks.CHERRY_LEAVES, NTParticles.PURPLE_MYRTLE_LEAF);
    public static final DeferredBlock<Block> PURPLE_MYRTLE_SAPLING = sapling("purple_myrtle_sapling", NTTreeGrowers.PURPLE_MYRTLE, Blocks.OAK_SAPLING);
    /** The white myrtle's carpet (the id stays "myrtle_leaf_carpet" so old worlds keep it). */
    public static final DeferredBlock<Block> MYRTLE_LEAF_CARPET = leafCarpet("myrtle_leaf_carpet", MapColor.PLANT);
    public static final DeferredBlock<Block> RED_MYRTLE_LEAF_CARPET = leafCarpet("red_myrtle_leaf_carpet", MapColor.COLOR_RED);
    public static final DeferredBlock<Block> PURPLE_MYRTLE_LEAF_CARPET = leafCarpet("purple_myrtle_leaf_carpet", MapColor.COLOR_PURPLE);

    // ==========================================
    // FLOWERS & PETALS
    // ==========================================
    public static final DeferredBlock<Block> HEATHER = flower("heather", MobEffects.FIRE_RESISTANCE, Blocks.DANDELION);
    public static final DeferredBlock<Block> HEATHER_PETALS = registerBlock("heather_petals", () -> new PinkPetalsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.PINK_PETALS)));
    public static final DeferredBlock<Block> LAVENDER = flower("lavender", MobEffects.REGENERATION, Blocks.DANDELION);
    public static final DeferredBlock<Block> LAVENDER_PETALS = registerBlock("lavender_petals", () -> new PinkPetalsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.PINK_PETALS)));
    public static final DeferredBlock<Block> ASTER = flower("aster", MobEffects.REGENERATION, Blocks.DANDELION);
    public static final DeferredBlock<Block> ASTER_PETALS = registerBlock("aster_petals", () -> new PinkPetalsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.PINK_PETALS)));
    public static final DeferredBlock<Block> TRILLIUM = flower("trillium", MobEffects.REGENERATION, Blocks.DANDELION);
    /** Saffron crocus: right-click to pick its threads; they grow back. */
    public static final DeferredBlock<Block> SAFFRON_CROCUS = registerBlock("saffron_crocus",
            () -> new net.candyperfumeboy.novamterram.block.custom.SaffronCrocusBlock(MobEffects.REGENERATION, 5,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION).noCollission().instabreak()));
    /** A fruiting shrub for the Saffron Grove: right-click ripe ones for pomegranates. */
    public static final DeferredBlock<Block> POMEGRANATE_SHRUB = registerBlock("pomegranate_shrub",
            () -> new net.candyperfumeboy.novamterram.block.custom.PomegranateShrubBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH)));
    public static final DeferredBlock<Block> GOLDENROD = flower("goldenrod", MobEffects.MOVEMENT_SPEED, Blocks.DANDELION);
    public static final DeferredBlock<Block> AUTUMN_CROCUS = flower("autumn_crocus", MobEffects.REGENERATION, Blocks.DANDELION);
    /** A russet fern for the Autumnal Taiga floor (a plain no-collision plant; it is not a stew flower). */
    public static final DeferredBlock<Block> BRACKEN = flower("bracken", MobEffects.SATURATION, Blocks.FERN);
    /** A wild edible mushroom. It has its own item (below) so the item can be food. */
    public static final DeferredBlock<Block> CHANTERELLE = BLOCKS.register("chanterelle",
            () -> new FlowerBlock(MobEffects.SATURATION, 5, BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION).noCollission().instabreak()));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> CHANTERELLE_ITEM = NTItems.ITEMS.register("chanterelle",
            () -> new BlockItem(CHANTERELLE.get(), new Item.Properties().food(
                    new net.minecraft.world.food.FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).build())));
    public static final DeferredBlock<Block> THISTLE = flower("thistle", MobEffects.DIG_SPEED, Blocks.DANDELION);
    public static final DeferredBlock<Block> BROMELIAD = flower("bromeliad", MobEffects.REGENERATION, Blocks.DANDELION);
    // No block item: the olive item is what you get from it
    public static final DeferredBlock<Block> OLIVE_HANGING = BLOCKS.register("olive_hanging",
            () -> new OliveHangingBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.COCOA).noCollission().instabreak().randomTicks()));
    public static final DeferredBlock<Block> OLIVE_LEAVES = registerBlock("olive_leaves",
            () -> new OliveLeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES).randomTicks()));
    public static final DeferredBlock<Block> SILVER_SAGE = flower("silver_sage", MobEffects.ABSORPTION, Blocks.DANDELION);
    public static final DeferredBlock<Block> PURPLE_CONEFLOWER = flower("purple_coneflower", MobEffects.DAMAGE_RESISTANCE, Blocks.DANDELION);
    public static final DeferredBlock<Block> WILD_COLUMBINE = flower("wild_columbine", MobEffects.JUMP, Blocks.DANDELION);
    public static final DeferredBlock<Block> CARDINAL_FLOWER = flower("cardinal_flower", MobEffects.DAMAGE_BOOST, Blocks.DANDELION);
    public static final DeferredBlock<Block> BLEEDING_HEART = flower("bleeding_heart", MobEffects.REGENERATION, Blocks.DANDELION);
    public static final DeferredBlock<Block> IRIS = registerBlock("iris",
            () -> new TallFlowerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.PEONY).noCollission().instabreak()));
    public static final DeferredBlock<Block> GORSE = flower("gorse", MobEffects.SATURATION, Blocks.FERN);
    // ---- Coastal Chaparral flora ----
    public static final DeferredBlock<Block> CALIFORNIA_POPPY = flower("california_poppy", MobEffects.REGENERATION, Blocks.DANDELION);
    public static final DeferredBlock<Block> SAGEBRUSH = flower("sagebrush", MobEffects.SATURATION, Blocks.FERN);
    public static final DeferredBlock<Block> AGAVE = flower("agave", MobEffects.SATURATION, Blocks.FERN);
    public static final DeferredBlock<Block> DRY_GRASS = flower("dry_grass", MobEffects.SATURATION, Blocks.FERN);
    // ---- Blue Grove flora ----
    public static final DeferredBlock<Block> BLUE_MOSS_BLOCK = registerBlock("blue_moss_block",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_BLOCK).mapColor(MapColor.COLOR_LIGHT_BLUE)));
    public static final DeferredBlock<Block> HANGING_BLUE_LICHEN = registerBlock("hanging_blue_lichen",
            () -> new net.candyperfumeboy.novamterram.block.custom.HangingBlueLichenBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.HANGING_ROOTS).mapColor(MapColor.COLOR_LIGHT_BLUE).noCollission().instabreak()));
    public static final DeferredBlock<Block> BLUE_LICHEN = leafCarpet("blue_lichen", MapColor.COLOR_LIGHT_BLUE);
    public static final DeferredBlock<Block> GLACIER_LILY = flower("glacier_lily", MobEffects.REGENERATION, Blocks.DANDELION);
    public static final DeferredBlock<Block> FROSTBELL = flower("frostbell", MobEffects.WATER_BREATHING, Blocks.CORNFLOWER);
    public static final DeferredBlock<Block> FROST_FERN = flower("frost_fern", MobEffects.SATURATION, Blocks.FERN);
    /** Glowing mushrooms that grow only at the foot of the Blue Grove's giant trees; bright enough to keep mobs from spawning. */
    public static final DeferredBlock<Block> GLOWCAP = registerBlock("glowcap",
            () -> new FlowerBlock(MobEffects.NIGHT_VISION, 5, BlockBehaviour.Properties.ofFullCopy(Blocks.BROWN_MUSHROOM)
                    .lightLevel(state -> 12).noCollission().instabreak()));
    public static final DeferredBlock<Block> FROST_LUPINE = registerBlock("frost_lupine",
            () -> new TallFlowerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.PEONY).noCollission().instabreak()));
    public static final DeferredBlock<Block> BLUEBERRY_BUSH = registerBlock("blueberry_bush",
            () -> new net.candyperfumeboy.novamterram.block.custom.BlueberryBushBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH)));
    public static final DeferredBlock<Block> BLUEBELL = flower("bluebell", MobEffects.NIGHT_VISION, Blocks.CORNFLOWER);
    public static final DeferredBlock<Block> PURPLE_BLUEBELL = flower("purple_bluebell", MobEffects.NIGHT_VISION, Blocks.CORNFLOWER);
    public static final DeferredBlock<Block> BLUEBELL_CLUSTER = bluebellCluster("bluebell_cluster", MapColor.COLOR_BLUE);
    public static final DeferredBlock<Block> PURPLE_BLUEBELL_CLUSTER = bluebellCluster("purple_bluebell_cluster", MapColor.COLOR_PURPLE);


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

    // Maple extras
    public static final DeferredBlock<Block> MAPLE_SPOUT = registerBlock("maple_spout",
            () -> new net.candyperfumeboy.novamterram.block.custom.SpoutBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE).strength(0.5F).sound(SoundType.COPPER).noOcclusion().randomTicks()));
    public static final DeferredBlock<Block> MAPLE_SYRUP_BLOCK = registerBlock("maple_syrup_block",
            () -> new HalfTransparentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.HONEY_BLOCK)));

    // Gourds for the Autumnal Taiga floor
    public static final DeferredBlock<Block> WHITE_PUMPKIN = registerBlock("white_pumpkin",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.PUMPKIN).mapColor(MapColor.QUARTZ)));
    public static final DeferredBlock<Block> STRIPED_SQUASH = registerBlock("striped_squash",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.PUMPKIN).mapColor(MapColor.COLOR_LIGHT_GREEN)));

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

    /** Loop over this to do something for every wood (models, tags, recipes, creative tab...). */
    public static final List<NTWoodSet> WOOD_SETS = List.of(BLUE_SPRUCE, TEAK, BALSA, MAHOGANY, ASPEN, HICKORY, RED_CEDAR, MAPLE, ALMOND, PISTACHIO);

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
        saplings.addAll(List.of(ORANGE_AUTUMNAL_PINE_SAPLING, YELLOW_AUTUMNAL_PINE_SAPLING, PAULOWNIA_SAPLING,
                WHITE_MYRTLE_SAPLING, RED_MYRTLE_SAPLING, PURPLE_MYRTLE_SAPLING));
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
                WHITE_PAULOWNIA_LEAVES, VIOLET_PAULOWNIA_LEAVES, WISTERIA_LEAVES)) {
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

    private static DeferredBlock<Block> gemBlock(String name, AuraBlock.GemAura aura) {
        return registerBlock(name, () -> new AuraBlock(BlockBehaviour.Properties.of()
                .strength(4f).lightLevel(state -> 5).requiresCorrectToolForDrops().randomTicks().sound(SoundType.AMETHYST), aura));
    }

    private static DeferredBlock<Block> ore(String name, SoundType sound) {
        return registerBlock(name, () -> new DropExperienceBlock(UniformInt.of(2, 4),
                BlockBehaviour.Properties.of().strength(3f).requiresCorrectToolForDrops().sound(sound)));
    }

    private static DeferredBlock<Block> leaves(String name, Block copyFrom, Supplier<? extends ParticleOptions> particle) {
        return registerBlock(name, () -> new NTParticleLeavesBlock(BlockBehaviour.Properties.ofFullCopy(copyFrom), particle));
    }

    private static DeferredBlock<Block> sapling(String name, TreeGrower grower, Block copyFrom) {
        return registerBlock(name, () -> new SaplingBlock(grower, BlockBehaviour.Properties.ofFullCopy(copyFrom)));
    }

    /** A fallen-leaf carpet: one thin layer like moss carpet, with the leaf texture's gaps showing through. */
    /** noOcclusion: the carpet has see-through gaps, so it must not hide the top of the block under it. */
    private static DeferredBlock<Block> leafCarpet(String name, MapColor color) {
        return registerBlock(name, () -> new CarpetBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_CARPET).mapColor(color).noOcclusion()));
    }

    private static DeferredBlock<Block> bluebellCluster(String name, MapColor color) {
        return registerBlock(name, () -> new BluebellClusterBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.PINK_PETALS).mapColor(color)));
    }

    private static DeferredBlock<Block> flower(String name, Holder<MobEffect> stewEffect, Block copyFrom) {
        return registerBlock(name, () -> new FlowerBlock(stewEffect, 5,
                BlockBehaviour.Properties.ofFullCopy(copyFrom).noCollission().instabreak()));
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
