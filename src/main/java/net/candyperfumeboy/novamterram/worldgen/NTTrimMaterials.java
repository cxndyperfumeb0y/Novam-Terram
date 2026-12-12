package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.Map;

/**
 * Armor trim materials made from our gems. Each one needs a palette image at
 * textures/trims/color_palettes/nt_{name}.png (already added) and is listed in the armor_trims atlas.
 * The item model index is kept under 0.1 on purpose: vanilla armor models have trim overrides from 0.1 up, and a
 * value below all of them matches none, so our trims are drawn by client/TrimmedArmorModels instead.
 * Put a trim template and one of these gems in a smithing table to use them.
 */
public class NTTrimMaterials {
    public static final ResourceKey<TrimMaterial> LIGNITE = key("lignite");

    /** Every trim material name (lignite, then each gem). The asset name is "nt_" plus the name. */
    public static java.util.List<String> names() {
        java.util.List<String> names = new java.util.ArrayList<>();
        names.add("lignite");
        for (net.candyperfumeboy.novamterram.block.NTGem gem : net.candyperfumeboy.novamterram.block.NTBlocks.GEMS) {
            names.add(gem.name);
        }
        return names;
    }

    private static ResourceKey<TrimMaterial> key(String name) {
        return ResourceKey.create(Registries.TRIM_MATERIAL, ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, name));
    }

    public static void bootstrap(BootstrapContext<TrimMaterial> context) {
        register(context, LIGNITE, NTItems.LIGNITE_COAL, 0x6A4A3A, 0.010F);
        // Every gem. Item model indexes are 0.011 and up, in the order of NTBlocks.GEMS (each one must be different)
        int i = 0;
        for (net.candyperfumeboy.novamterram.block.NTGem gem : net.candyperfumeboy.novamterram.block.NTBlocks.GEMS) {
            register(context, key(gem.name), gem.cut, gem.colour, 0.011F + 0.001F * i++);
        }
    }

    private static void register(BootstrapContext<TrimMaterial> context, ResourceKey<TrimMaterial> key,
                                 DeferredItem<Item> gem, int textColor, float itemModelIndex) {
        // The asset name decides which palette image is used: "nt_opal" -> color_palettes/nt_opal.png
        String assetName = "nt_" + key.location().getPath();
        Component description = Component.translatable(Util.makeDescriptionId("trim_material", key.location()))
                .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(textColor)));
        context.register(key, new TrimMaterial(assetName, BuiltInRegistries.ITEM.wrapAsHolder(gem.get()),
                itemModelIndex, Map.of(), description));
    }
}
