package net.candyperfumeboy.novamterram.golemtrim;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTGem;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Iron golem trims: a golem-only smithing template (one per pattern) used on a golem with a trim material in the other hand
 * paints a tinted pattern on its body. The trim is stored on the golem as synced entity data.
 */
public class NTGolemTrims {
    /** The pattern names. Each has a template item "golem_trim_template_{name}" and a texture entity/golem_trim/{name}.png. */
    public static final List<String> PATTERNS = List.of("rivet", "band", "chevron", "plate");

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, NovamTerram.MOD_ID);
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<GolemTrim>> TRIM = ATTACHMENTS.register("golem_trim",
            () -> AttachmentType.builder((Supplier<GolemTrim>) () -> null)
                    .serialize(GolemTrim.CODEC)
                    .sync(GolemTrim.STREAM_CODEC)
                    .build());

    /** Material name to 0xRRGGBB tint. */
    private static Map<String, Integer> colours;
    /** Item to material name. */
    private static Map<Item, String> byItem;

    public static void register(IEventBus bus) {
        ATTACHMENTS.register(bus);
    }

    private static void init() {
        if (colours != null) return;
        Map<String, Integer> c = new LinkedHashMap<>();
        Map<Item, String> m = new LinkedHashMap<>();
        add(c, m, "iron", 0xD8D8D8, Items.IRON_INGOT);
        add(c, m, "copper", 0xC8734D, Items.COPPER_INGOT);
        add(c, m, "gold", 0xF2C73C, Items.GOLD_INGOT);
        add(c, m, "diamond", 0x4FD6D0, Items.DIAMOND);
        add(c, m, "emerald", 0x2FB05A, Items.EMERALD);
        add(c, m, "netherite", 0x5A4E54, Items.NETHERITE_INGOT);
        add(c, m, "amethyst", 0xA070D8, Items.AMETHYST_SHARD);
        add(c, m, "lapis", 0x2D4FC0, Items.LAPIS_LAZULI);
        add(c, m, "quartz", 0xE8E0D8, Items.QUARTZ);
        add(c, m, "redstone", 0xB02020, Items.REDSTONE);
        add(c, m, "lignite", 0x6A4A3A, NTItems.LIGNITE_COAL.get());
        for (NTGem gem : NTBlocks.GEMS) {
            add(c, m, gem.name, gem.colour, gem.cut.get());
        }
        colours = c;
        byItem = m;
    }

    private static void add(Map<String, Integer> c, Map<Item, String> m, String name, int colour, Item item) {
        c.put(name, colour);
        m.put(item, name);
    }

    /** The material name an item stands for, or null if it is not a trim material. */
    public static String materialOf(Item item) {
        init();
        return byItem.get(item);
    }

    /** The tint of a material, 0xRRGGBB (white if unknown). */
    public static int colourOf(String material) {
        init();
        return colours.getOrDefault(material, 0xFFFFFF);
    }

    /** The pattern a template item stands for, or null. */
    public static String patternOf(Item item) {
        for (String pattern : PATTERNS) {
            if (NTItems.GOLEM_TRIM_TEMPLATES.get(pattern).get() == item) return pattern;
        }
        return null;
    }
}
