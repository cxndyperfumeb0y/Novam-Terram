package net.candyperfumeboy.novamterram.block;

import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * One type of rock and everything built from it:
 * the raw rock (drops cobbled rock when mined, like stone), cobbled and mossy rock, a pillar, tiles, polished rock, bricks and a chiseled block, plus stairs, slabs and walls.
 *
 * To add a new rock: add one line in NTBlocks, textures named
 *   {name}.png  cobbled_{name}.png  mossy_cobbled_{name}.png  {name}_pillar.png  {name}_pillar_top.png
 *   {name}_tiles.png  polished_{name}.png  {name}_bricks.png  chiseled_{name}.png
 * and a worldgen entry (see NTConfiguredTerrain / NTBiomeModifiers).
 */
public class NTRockSet {
    public final String name;

    public final DeferredBlock<Block> rock;
    public final DeferredBlock<StairBlock> stairs;
    public final DeferredBlock<SlabBlock> slab;
    public final DeferredBlock<WallBlock> wall;

    public final DeferredBlock<Block> cobble;
    public final DeferredBlock<StairBlock> cobbleStairs;
    public final DeferredBlock<SlabBlock> cobbleSlab;
    public final DeferredBlock<WallBlock> cobbleWall;

    public final DeferredBlock<Block> mossyCobble;
    public final DeferredBlock<StairBlock> mossyStairs;
    public final DeferredBlock<SlabBlock> mossySlab;
    public final DeferredBlock<WallBlock> mossyWall;

    public final DeferredBlock<RotatedPillarBlock> pillar;

    public final DeferredBlock<Block> tiles;
    public final DeferredBlock<StairBlock> tileStairs;
    public final DeferredBlock<SlabBlock> tileSlab;

    public final DeferredBlock<Block> polished;
    public final DeferredBlock<StairBlock> polishedStairs;
    public final DeferredBlock<SlabBlock> polishedSlab;

    public final DeferredBlock<Block> bricks;
    public final DeferredBlock<StairBlock> brickStairs;
    public final DeferredBlock<SlabBlock> brickSlab;
    public final DeferredBlock<WallBlock> brickWall;

    public final DeferredBlock<Block> chiseled;

    // Everything vanilla stone has that the set was missing: buttons, pressure plates, cracked and mossy bricks,
    // and the walls that deepslate has on its polished and tile blocks.
    public final DeferredBlock<ButtonBlock> button;
    public final DeferredBlock<PressurePlateBlock> pressurePlate;
    public final DeferredBlock<ButtonBlock> polishedButton;
    public final DeferredBlock<PressurePlateBlock> polishedPressurePlate;
    public final DeferredBlock<WallBlock> polishedWall;
    public final DeferredBlock<WallBlock> tileWall;
    public final DeferredBlock<Block> crackedBricks;
    public final DeferredBlock<Block> crackedTiles;
    public final DeferredBlock<Block> mossyBricks;
    public final DeferredBlock<StairBlock> mossyBrickStairs;
    public final DeferredBlock<SlabBlock> mossyBrickSlab;
    public final DeferredBlock<WallBlock> mossyBrickWall;

    NTRockSet(String name, MapColor color, float hardness) {
        this.name = name;

        this.rock = NTBlocks.registerBlock(name, () -> new Block(props(Blocks.DIORITE, color, hardness)));
        this.stairs = NTBlocks.registerBlock(name + "_stairs", () -> new StairBlock(this.rock.get().defaultBlockState(), props(Blocks.DIORITE_STAIRS, color, hardness)));
        this.slab = NTBlocks.registerBlock(name + "_slab", () -> new SlabBlock(props(Blocks.DIORITE_SLAB, color, hardness)));
        this.wall = NTBlocks.registerBlock(name + "_wall", () -> new WallBlock(props(Blocks.DIORITE_WALL, color, hardness)));

        this.cobble = NTBlocks.registerBlock("cobbled_" + name, () -> new Block(props(Blocks.COBBLESTONE, color, hardness)));
        this.cobbleStairs = NTBlocks.registerBlock("cobbled_" + name + "_stairs", () -> new StairBlock(this.cobble.get().defaultBlockState(), props(Blocks.COBBLESTONE_STAIRS, color, hardness)));
        this.cobbleSlab = NTBlocks.registerBlock("cobbled_" + name + "_slab", () -> new SlabBlock(props(Blocks.COBBLESTONE_SLAB, color, hardness)));
        this.cobbleWall = NTBlocks.registerBlock("cobbled_" + name + "_wall", () -> new WallBlock(props(Blocks.COBBLESTONE_WALL, color, hardness)));

        this.mossyCobble = NTBlocks.registerBlock("mossy_cobbled_" + name, () -> new Block(props(Blocks.MOSSY_COBBLESTONE, color, hardness)));
        this.mossyStairs = NTBlocks.registerBlock("mossy_cobbled_" + name + "_stairs", () -> new StairBlock(this.mossyCobble.get().defaultBlockState(), props(Blocks.MOSSY_COBBLESTONE_STAIRS, color, hardness)));
        this.mossySlab = NTBlocks.registerBlock("mossy_cobbled_" + name + "_slab", () -> new SlabBlock(props(Blocks.MOSSY_COBBLESTONE_SLAB, color, hardness)));
        this.mossyWall = NTBlocks.registerBlock("mossy_cobbled_" + name + "_wall", () -> new WallBlock(props(Blocks.MOSSY_COBBLESTONE_WALL, color, hardness)));

        this.pillar = NTBlocks.registerBlock(name + "_pillar", () -> new RotatedPillarBlock(props(Blocks.QUARTZ_PILLAR, color, hardness)));

        this.tiles = NTBlocks.registerBlock(name + "_tiles", () -> new Block(props(Blocks.POLISHED_DIORITE, color, hardness)));
        this.tileStairs = NTBlocks.registerBlock(name + "_tile_stairs", () -> new StairBlock(this.tiles.get().defaultBlockState(), props(Blocks.POLISHED_DIORITE_STAIRS, color, hardness)));
        this.tileSlab = NTBlocks.registerBlock(name + "_tile_slab", () -> new SlabBlock(props(Blocks.POLISHED_DIORITE_SLAB, color, hardness)));

        this.polished = NTBlocks.registerBlock("polished_" + name, () -> new Block(props(Blocks.POLISHED_DIORITE, color, hardness)));
        this.polishedStairs = NTBlocks.registerBlock("polished_" + name + "_stairs", () -> new StairBlock(this.polished.get().defaultBlockState(), props(Blocks.POLISHED_DIORITE_STAIRS, color, hardness)));
        this.polishedSlab = NTBlocks.registerBlock("polished_" + name + "_slab", () -> new SlabBlock(props(Blocks.POLISHED_DIORITE_SLAB, color, hardness)));

        this.bricks = NTBlocks.registerBlock(name + "_bricks", () -> new Block(props(Blocks.STONE_BRICKS, color, hardness)));
        this.brickStairs = NTBlocks.registerBlock(name + "_brick_stairs", () -> new StairBlock(this.bricks.get().defaultBlockState(), props(Blocks.STONE_BRICK_STAIRS, color, hardness)));
        this.brickSlab = NTBlocks.registerBlock(name + "_brick_slab", () -> new SlabBlock(props(Blocks.STONE_BRICK_SLAB, color, hardness)));
        this.brickWall = NTBlocks.registerBlock(name + "_brick_wall", () -> new WallBlock(props(Blocks.STONE_BRICK_WALL, color, hardness)));

        this.chiseled = NTBlocks.registerBlock("chiseled_" + name, () -> new Block(props(Blocks.CHISELED_STONE_BRICKS, color, hardness)));

        this.button = NTBlocks.registerBlock(name + "_button", () -> new ButtonBlock(BlockSetType.STONE, 20, BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BUTTON).mapColor(color)));
        this.pressurePlate = NTBlocks.registerBlock(name + "_pressure_plate", () -> new PressurePlateBlock(BlockSetType.STONE, BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_PRESSURE_PLATE).mapColor(color)));
        this.polishedButton = NTBlocks.registerBlock("polished_" + name + "_button", () -> new ButtonBlock(BlockSetType.STONE, 20, BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_BLACKSTONE_BUTTON).mapColor(color).sound(SoundType.STONE)));
        this.polishedPressurePlate = NTBlocks.registerBlock("polished_" + name + "_pressure_plate", () -> new PressurePlateBlock(BlockSetType.STONE, BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE).mapColor(color).sound(SoundType.STONE)));
        this.polishedWall = NTBlocks.registerBlock("polished_" + name + "_wall", () -> new WallBlock(props(Blocks.POLISHED_DEEPSLATE_WALL, color, hardness)));
        this.tileWall = NTBlocks.registerBlock(name + "_tile_wall", () -> new WallBlock(props(Blocks.DEEPSLATE_TILE_WALL, color, hardness)));
        this.crackedBricks = NTBlocks.registerBlock("cracked_" + name + "_bricks", () -> new Block(props(Blocks.CRACKED_STONE_BRICKS, color, hardness)));
        this.crackedTiles = NTBlocks.registerBlock("cracked_" + name + "_tiles", () -> new Block(props(Blocks.CRACKED_DEEPSLATE_TILES, color, hardness)));
        this.mossyBricks = NTBlocks.registerBlock("mossy_" + name + "_bricks", () -> new Block(props(Blocks.MOSSY_STONE_BRICKS, color, hardness)));
        this.mossyBrickStairs = NTBlocks.registerBlock("mossy_" + name + "_brick_stairs", () -> new StairBlock(this.mossyBricks.get().defaultBlockState(), props(Blocks.MOSSY_STONE_BRICK_STAIRS, color, hardness)));
        this.mossyBrickSlab = NTBlocks.registerBlock("mossy_" + name + "_brick_slab", () -> new SlabBlock(props(Blocks.MOSSY_STONE_BRICK_SLAB, color, hardness)));
        this.mossyBrickWall = NTBlocks.registerBlock("mossy_" + name + "_brick_wall", () -> new WallBlock(props(Blocks.MOSSY_STONE_BRICK_WALL, color, hardness)));
    }

    private static BlockBehaviour.Properties props(Block copyFrom, MapColor color, float hardness) {
        return BlockBehaviour.Properties.ofFullCopy(copyFrom).mapColor(color).sound(SoundType.STONE)
                .strength(hardness, 6.0F);
    }
}
