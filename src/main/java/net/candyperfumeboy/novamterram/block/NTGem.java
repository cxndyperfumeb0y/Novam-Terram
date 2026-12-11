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
import java.util.List;
import java.util.Map;

/**
 * A gem. Everything about a gem is here (its two items, its ores and where they generate), and the datagen and
 * worldgen just loop over NTBlocks.GEMS, so adding a gem is one line in NTBlocks plus its textures:
 *   item/{name}.png  item/raw_{name}.png  trims/color_palettes/nt_{name}.png
 *   block/{host}_{name}_ore.png for every rock host, block/{name}_ore.png and block/deepslate_{name}_ore.png for "stone"
 * Ores give the raw gem; a blast furnace fires it into the gem, which is a trim material, a beacon payment and a trade good.
 */
public class NTGem {
    /**
     * Where one gem's ore forms: the host ("stone" means plain stone, which also makes the deepslate version, or the
     * name of one of our rocks), the vein size, how many attempts per chunk, the height range, and which biomes
     * (a rock's name, "overworld", or "opal" for the swamp, taiga and lush cave biomes).
     */
    public record Ore(String host, int size, int count, int minY, int maxY, String biomes) {
        /** An ore that only forms inside one of our rocks, in the biomes that rock is in. */
        public static Ore rock(String host, int size, int count, int minY, int maxY) {
            return new Ore(host, size, count, minY, maxY, host);
        }

        /** An ore in plain stone and deepslate, in the biomes named by "biomes". */
        public static Ore stone(int size, int count, int minY, int maxY, String biomes) {
            return new Ore("stone", size, count, minY, maxY, biomes);
        }
    }

    public final String name;
    /** 0xRRGGBB, used for the trim name colour. */
    public final int colour;
    /** True if its ores need a diamond pickaxe, false for iron. */
    public final boolean diamondTier;
    public final DeferredItem<Item> raw;
    public final DeferredItem<Item> cut;
    /** Where its ores generate. */
    public final List<Ore> specs;
    /** Host name to the ore block ("stone" and "deepslate" for the plain-stone ore, then one per rock). */
    public final Map<String, DeferredBlock<Block>> ores = new LinkedHashMap<>();

    NTGem(String name, int colour, boolean diamondTier, Ore... specs) {
        this.name = name;
        this.colour = colour;
        this.diamondTier = diamondTier;
        this.specs = List.of(specs);
        this.raw = NTItems.ITEMS.registerSimpleItem("raw_" + name);
        this.cut = NTItems.ITEMS.registerSimpleItem(name);
        for (Ore spec : this.specs) {
            if (spec.host().equals("stone")) {
                ores.put("stone", oreBlock(name + "_ore", SoundType.STONE));
                ores.put("deepslate", oreBlock("deepslate_" + name + "_ore", SoundType.DEEPSLATE));
            } else {
                ores.put(spec.host(), oreBlock(spec.host() + "_" + name + "_ore", SoundType.STONE));
            }
        }
    }

    private static DeferredBlock<Block> oreBlock(String id, SoundType sound) {
        return NTBlocks.<Block>registerBlock(id, () -> new DropExperienceBlock(UniformInt.of(2, 4),
                BlockBehaviour.Properties.of().strength(3f).requiresCorrectToolForDrops().sound(sound)));
    }
}
