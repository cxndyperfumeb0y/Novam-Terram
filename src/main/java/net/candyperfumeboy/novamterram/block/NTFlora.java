package net.candyperfumeboy.novamterram.block;

import net.candyperfumeboy.novamterram.block.custom.FruitBushBlock;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Every plant of the mod (flowers, tall plants, bushes, petal and leaf carpets, saplings) is registered here, one line each.
 * Registering a plant also feeds the data generators, which loop over {@link #all()} and make its block state, item model,
 * loot table, block tags, composter value and creative-tab entry on their own. So adding a plant means:
 *   1. one line in NTBlocks, such as   HEATHER = NTFlora.cross("heather", MobEffects.FIRE_RESISTANCE, Blocks.DANDELION, 0.65F);
 *   2. its texture(s) (see each kind below for the file names).
 * The NTBlocks field keeps its name, so worldgen and recipes use the plant exactly as before.
 */
public final class NTFlora {

    public enum Kind {
        /** FlowerBlock cross model. Texture: block/NAME.png. In SMALL_FLOWERS. */
        CROSS,
        /** Cross plant with a hand-written block state (see NTBlockStateProvider). Texture: block/NAME.png. */
        CROSS_CUSTOM,
        /** Two-block tall flower. Textures: block/NAME_bottom.png and block/NAME_top.png. In TALL_FLOWERS. */
        TALL,
        /** Berry bush with four growth stages. Textures: block/NAME_stage0..3.png and item/NAME.png. */
        BUSH,
        /** Pink-petals style carpet (1 to 4 petals). Texture: block/NAME.png. */
        PETALS,
        /** One-layer carpet showing the leaf texture of a leaves block (or its own texture). */
        LEAF_CARPET,
        /** One-layer carpet in two layers like myrtle leaves: tinted leaf plus NAME's leaves "_blossom" overlay. */
        TINTED_CARPET,
        /** Sapling. Texture: block/NAME.png. In SAPLINGS and gets a potted version. */
        SAPLING
    }

    /** One registered plant. leafSource is only used by the two carpet kinds (null = the carpet's own texture). */
    public record Plant(String name, Kind kind, DeferredBlock<Block> block, float compost, Supplier<? extends Block> leafSource) {}

    public static final List<Plant> ALL = new ArrayList<>();

    private NTFlora() {}

    /** The finished list, for the data generators. Touching NTBlocks first makes sure every plant has been registered. */
    public static List<Plant> all() {
        //noinspection ResultOfMethodCallIgnored
        NTBlocks.BLOCKS.getClass();
        return ALL;
    }

    private static DeferredBlock<Block> add(String name, Kind kind, float compost, Supplier<? extends Block> leafSource,
                                            Supplier<? extends Block> block) {
        DeferredBlock<Block> registered = NTBlocks.registerBlock(name, block::get);
        ALL.add(new Plant(name, kind, registered, compost, leafSource));
        return registered;
    }

    // ---------------- one factory per kind ----------------

    /** A small flower, fern or grass. The stew effect is what suspicious stew gets from it. */
    public static DeferredBlock<Block> cross(String name, Holder<MobEffect> stewEffect, Block copyFrom, float compost) {
        return add(name, Kind.CROSS, compost, null, () -> new FlowerBlock(stewEffect, 5,
                BlockBehaviour.Properties.ofFullCopy(copyFrom).noCollission().instabreak()));
    }

    /** A small flower with its own block class and block state (the saffron crocus, which can be picked). */
    public static DeferredBlock<Block> customCross(String name, Supplier<? extends Block> block, float compost) {
        return add(name, Kind.CROSS_CUSTOM, compost, null, block);
    }

    /** A short grass that roots in sand (beach grass). Texture: block/NAME.png. */
    public static DeferredBlock<Block> sandGrass(String name, float compost) {
        return add(name, Kind.CROSS, compost, null, () -> new net.candyperfumeboy.novamterram.block.custom.SandGrassBlock(
                BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS).noCollission().instabreak()));
    }

    /** The cattail: a tall reed that can stand in shallow water. Textures: block/NAME_bottom.png and NAME_top.png. */
    public static DeferredBlock<Block> reed(String name, float compost) {
        return add(name, Kind.TALL, compost, null,
                () -> new net.candyperfumeboy.novamterram.block.custom.CattailBlock(
                        BlockBehaviour.Properties.ofFullCopy(Blocks.PEONY).noCollission().instabreak()));
    }

    public static DeferredBlock<Block> tall(String name, float compost) {
        return add(name, Kind.TALL, compost, null,
                () -> new TallFlowerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.PEONY).noCollission().instabreak()));
    }

    /** A berry bush that behaves exactly like the vanilla sweet berry bush; right-click ripe ones for the fruit. */
    public static DeferredBlock<Block> bush(String name, Supplier<? extends Item> fruit, float compost) {
        return add(name, Kind.BUSH, compost, null,
                () -> new FruitBushBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH), () -> fruit.get()));
    }

    public static DeferredBlock<Block> petals(String name, float compost) {
        return add(name, Kind.PETALS, compost, null,
                () -> new PinkPetalsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.PINK_PETALS)));
    }

    /** A fallen-leaf carpet showing the texture of the given leaves (null: its own texture). */
    public static DeferredBlock<Block> leafCarpet(String name, MapColor color, Supplier<? extends Block> leaves, float compost) {
        return add(name, Kind.LEAF_CARPET, compost, leaves, () -> carpet(color));
    }

    /** A leaf carpet in the two layers of myrtle leaves (tinted leaf, untinted blossoms). */
    public static DeferredBlock<Block> tintedCarpet(String name, MapColor color, Supplier<? extends Block> leaves, float compost) {
        return add(name, Kind.TINTED_CARPET, compost, leaves, () -> carpet(color));
    }

    public static DeferredBlock<Block> sapling(String name, TreeGrower grower, Block copyFrom, float compost) {
        return add(name, Kind.SAPLING, compost, null, () -> new SaplingBlock(grower, BlockBehaviour.Properties.ofFullCopy(copyFrom)));
    }

    /** noOcclusion: the carpet has see-through gaps, so it must not hide the top of the block under it. */
    private static Block carpet(MapColor color) {
        return new CarpetBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_CARPET).mapColor(color).noOcclusion());
    }
}
