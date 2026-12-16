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

    /** The trim carried by trimmed golem plating. */
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(NovamTerram.MOD_ID);
    public static final java.util.function.Supplier<net.minecraft.core.component.DataComponentType<GolemTrim>> TRIM_COMPONENT =
            COMPONENTS.registerComponentType("golem_trim", b -> b.persistent(GolemTrim.CODEC).networkSynchronized(GolemTrim.STREAM_CODEC));

    public static final DeferredRegister<net.minecraft.world.item.crafting.RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.RECIPE_SERIALIZER, NovamTerram.MOD_ID);
    static {
        RECIPE_SERIALIZERS.register("golem_trim", () -> GolemTrimRecipe.SERIALIZER);
    }

    /** Which pumpkin or squash block a snow golem wears (the block's id path). Vanilla golems have none. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> GOURD_HEAD = ATTACHMENTS.register("gourd_head",
            () -> AttachmentType.builder((Supplier<String>) () -> null)
                    .serialize(com.mojang.serialization.Codec.STRING)
                    .sync(net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8)
                    .build());

    /** The player (UUID text) who hung a bell on this goat. Synced so the client can draw the bell. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> GOAT_BELL = ATTACHMENTS.register("goat_bell",
            () -> AttachmentType.builder((Supplier<String>) () -> null)
                    .serialize(com.mojang.serialization.Codec.STRING)
                    .sync(net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8)
                    .build());

    /** Biome coat of a pig, cow, chicken, turtle or wolf (see MobCoats): -1 not rolled, 0 vanilla. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MOB_COAT = ATTACHMENTS.register("mob_coat",
            () -> AttachmentType.builder((Supplier<Integer>) () -> -1)
                    .serialize(com.mojang.serialization.Codec.INT)
                    .sync(net.minecraft.network.codec.ByteBufCodecs.VAR_INT)
                    .build());

    /** Material name to 0xRRGGBB tint. */
    private static Map<String, Integer> colours;
    /** Item to material name. */
    private static Map<Item, String> byItem;

    public static void register(IEventBus bus) {
        ATTACHMENTS.register(bus);
        COMPONENTS.register(bus);
        RECIPE_SERIALIZERS.register(bus);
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

    /** All material names, for the language file. */
    public static java.util.Set<String> materialNames() {
        init();
        return colours.keySet();
    }

    /** A smithing template item for one pattern, built like vanilla's armor trim template. */
    public static Item template(String pattern) {
        net.minecraft.network.chat.MutableComponent applies = net.minecraft.network.chat.Component.translatable("item.novamterram.smithing_template.golem_trim.applies_to").withStyle(net.minecraft.ChatFormatting.BLUE);
        net.minecraft.network.chat.MutableComponent ingredients = net.minecraft.network.chat.Component.translatable("item.novamterram.smithing_template.golem_trim.ingredients").withStyle(net.minecraft.ChatFormatting.BLUE);
        net.minecraft.network.chat.MutableComponent title = net.minecraft.network.chat.Component.translatable("trim_pattern.novamterram." + pattern).withStyle(net.minecraft.ChatFormatting.GRAY);
        net.minecraft.network.chat.MutableComponent baseSlot = net.minecraft.network.chat.Component.translatable("item.novamterram.smithing_template.golem_trim.base_slot_description");
        net.minecraft.network.chat.MutableComponent addSlot = net.minecraft.network.chat.Component.translatable("item.novamterram.smithing_template.golem_trim.additions_slot_description");
        java.util.List<net.minecraft.resources.ResourceLocation> baseIcons = java.util.List.of(
                net.minecraft.resources.ResourceLocation.withDefaultNamespace("item/empty_slot_ingot"));
        java.util.List<net.minecraft.resources.ResourceLocation> addIcons = java.util.List.of(
                net.minecraft.resources.ResourceLocation.withDefaultNamespace("item/empty_slot_ingot"),
                net.minecraft.resources.ResourceLocation.withDefaultNamespace("item/empty_slot_redstone_dust"),
                net.minecraft.resources.ResourceLocation.withDefaultNamespace("item/empty_slot_lapis_lazuli"),
                net.minecraft.resources.ResourceLocation.withDefaultNamespace("item/empty_slot_quartz"),
                net.minecraft.resources.ResourceLocation.withDefaultNamespace("item/empty_slot_diamond"),
                net.minecraft.resources.ResourceLocation.withDefaultNamespace("item/empty_slot_emerald"),
                net.minecraft.resources.ResourceLocation.withDefaultNamespace("item/empty_slot_amethyst_shard"));
        return new net.minecraft.world.item.SmithingTemplateItem(applies, ingredients, title, baseSlot, addSlot, baseIcons, addIcons);
    }

    /** The pattern a template item stands for, or null. */
    public static String patternOf(Item item) {
        for (String pattern : PATTERNS) {
            if (NTItems.GOLEM_TRIM_TEMPLATES.get(pattern).get() == item) return pattern;
        }
        return null;
    }
}
