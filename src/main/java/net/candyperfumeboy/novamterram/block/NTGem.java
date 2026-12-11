package net.candyperfumeboy.novamterram.block;

import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One of the newer gems. Everything about a gem is here, and the datagen and worldgen just loop over
 * NTBlocks.GEMS, so adding a gem is one line in NTBlocks plus its textures:
 *   item/{name}.png  item/raw_{name}.png  block/{name}_block.png
 *   block/{host}_{name}_ore.png for every host rock
 *   trims/color_palettes/nt_{name}.png
 * A host is the name of a rock ("gneiss", "limestone", ...) or "pegmatite".
 * Ores give the raw gem; a blast furnace fires it into the gem, which is a trim material and a beacon payment.
 */
public class NTGem {
    public final String name;
    /** 0xRRGGBB, used for the trim name colour. */
    public final int colour;
    public final DeferredItem<Item> raw;
    public final DeferredItem<Item> cut;
    public final DeferredBlock<Block> block;
    /** Host rock name to the ore that forms in it. */
    public final Map<String, DeferredBlock<Block>> ores = new LinkedHashMap<>();

    NTGem(String name, int colour, String... hosts) {
        this.name = name;
        this.colour = colour;
        this.raw = NTItems.ITEMS.registerSimpleItem("raw_" + name);
        this.cut = NTItems.ITEMS.registerSimpleItem(name);
        this.block = NTBlocks.<Block>registerBlock(name + "_block", () -> new Block(BlockBehaviour.Properties.of()
                .strength(4f).lightLevel(state -> 3).requiresCorrectToolForDrops().sound(SoundType.AMETHYST)));
        for (String host : hosts) {
            ores.put(host, NTBlocks.<Block>registerBlock(host + "_" + name + "_ore", () -> new DropExperienceBlock(UniformInt.of(2, 4),
                    BlockBehaviour.Properties.of().strength(3f).requiresCorrectToolForDrops().sound(SoundType.STONE))));
        }
    }
}
