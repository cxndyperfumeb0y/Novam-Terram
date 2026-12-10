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
 * Put a trim template and one of these gems in a smithing table to use them.
 */
public class NTTrimMaterials {
    public static final ResourceKey<TrimMaterial> OPAL = key("opal");
    public static final ResourceKey<TrimMaterial> IOLITE = key("iolite");
    public static final ResourceKey<TrimMaterial> KYANITE = key("kyanite");
    public static final ResourceKey<TrimMaterial> RHODOCHROSITE = key("rhodochrosite");
    public static final ResourceKey<TrimMaterial> JADEITE = key("jadeite");
    public static final ResourceKey<TrimMaterial> LIGNITE = key("lignite");

    private static ResourceKey<TrimMaterial> key(String name) {
        return ResourceKey.create(Registries.TRIM_MATERIAL, ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, name));
    }

    public static void bootstrap(BootstrapContext<TrimMaterial> context) {
        register(context, OPAL, NTItems.OPAL, 0x9FB4F0, 0.81F);
        register(context, IOLITE, NTItems.IOLITE, 0x7C74E6, 0.82F);
        register(context, KYANITE, NTItems.KYANITE, 0x5079CE, 0.83F);
        register(context, RHODOCHROSITE, NTItems.RHODOCHROSITE, 0xD9707A, 0.84F);
        register(context, JADEITE, NTItems.JADEITE, 0x6DCE6B, 0.85F);
        register(context, LIGNITE, NTItems.LIGNITE_COAL, 0x6A4A3A, 0.86F);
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
