package net.candyperfumeboy.novamterram.block;

import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.util.valueproviders.UniformInt;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One of the newer gems. Everything about a gem is here, and the datagen and worldgen just loop over
 * NTBlocks.GEMS, so adding a gem is one line in NTBlocks plus its textures:
 *   item/{name}.png  item/raw_{name}.png  block/{name}_block.png  block/{name}_cluster.png
 *   block/{host}_{name}_ore.png for every host rock
 *   trims/color_palettes/nt_{name}.png
 * A host is the name of a rock ("gneiss", "chalk", ...) or "pegmatite".
 * The raw gem is what ores and geodes give; the Lapidary Table cuts it into the gem.
 */
public class NTGem {
    public final String name;
    /** 0xRRGGBB, used for the trim name colour. */
    public final int colour;
    public final boolean geode;
    public final DeferredItem<Item> raw;
    public final DeferredItem<Item> cut;
    public final DeferredBlock<Block> block;
    public final DeferredBlock<Block> cluster;
    /** Only the gems that form geodes have bud stages and a budding block (otherwise these are null). */
    public final DeferredBlock<Block> smallBud;
    public final DeferredBlock<Block> mediumBud;
    public final DeferredBlock<Block> largeBud;
    public final DeferredBlock<Block> budding;
    /** Host rock name to the ore that forms in it. */
    public final Map<String, DeferredBlock<Block>> ores = new LinkedHashMap<>();

    NTGem(String name, int colour, boolean geode, String... hosts) {
        this.name = name;
        this.colour = colour;
        this.geode = geode;
        this.raw = NTItems.ITEMS.registerSimpleItem("raw_" + name);
        this.cut = NTItems.ITEMS.registerSimpleItem(name);
        this.block = NTBlocks.<Block>registerBlock(name + "_block", () -> new Block(BlockBehaviour.Properties.of()
                .strength(4f).lightLevel(state -> 3).requiresCorrectToolForDrops().sound(SoundType.AMETHYST)));
        this.cluster = NTBlocks.<Block>registerBlock(name + "_cluster", () -> new AmethystClusterBlock(7, 3,
                BlockBehaviour.Properties.of().noOcclusion().randomTicks().strength(1.5f)
                        .sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 5).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
        if (geode) {
            this.smallBud = bud("small_" + name + "_bud", 3, 4, SoundType.SMALL_AMETHYST_BUD, 1);
            this.mediumBud = bud("medium_" + name + "_bud", 4, 3, SoundType.MEDIUM_AMETHYST_BUD, 2);
            this.largeBud = bud("large_" + name + "_bud", 5, 3, SoundType.LARGE_AMETHYST_BUD, 4);
            this.budding = NTBlocks.<Block>registerBlock("budding_" + name, () -> new net.candyperfumeboy.novamterram.block.custom.BuddingGemBlock(
                    BlockBehaviour.Properties.of().randomTicks().strength(1.5f).sound(SoundType.AMETHYST).requiresCorrectToolForDrops()
                            .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY),
                    smallBud, mediumBud, largeBud, cluster));
        } else {
            this.smallBud = null;
            this.mediumBud = null;
            this.largeBud = null;
            this.budding = null;
        }
        for (String host : hosts) {
            ores.put(host, NTBlocks.<Block>registerBlock(host + "_" + name + "_ore", () -> new DropExperienceBlock(UniformInt.of(2, 4),
                    BlockBehaviour.Properties.of().strength(3f).requiresCorrectToolForDrops().sound(SoundType.STONE))));
        }
    }

    private static DeferredBlock<Block> bud(String name, int height, int offset, SoundType sound, int light) {
        return NTBlocks.<Block>registerBlock(name, () -> new AmethystClusterBlock(height, offset,
                BlockBehaviour.Properties.of().noOcclusion().randomTicks().strength(1.5f).sound(sound)
                        .lightLevel(state -> light).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    }
}
