package net.candyperfumeboy.novamterram.client;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTGem;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Shows our gems' colours on the icon of trimmed armor (inventory, hotbar, hand, dropped).
 * Vanilla armor models list their trims in override files, and a mod can only add to those by replacing
 * the vanilla files, which breaks other mods that do the same. Instead, each vanilla armor model is wrapped
 * here, and when the item has one of our trim materials, a second model (just the trim layer, in
 * models/item/trim_overlay/) is drawn on top of it. No vanilla file is replaced.
 * The trim textures themselves come from the paletted atlas in atlases/blocks.json.
 */
@EventBusSubscriber(modid = NovamTerram.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class TrimmedArmorModels {
    private static final String[] SLOTS = {"helmet", "chestplate", "leggings", "boots"};
    private static final String[] ARMOR = {"leather", "chainmail", "iron", "golden", "diamond", "netherite"};

    /** Names of our trim materials: the asset name is "nt_" plus each of these. */
    private static List<String> materials() {
        List<String> names = new ArrayList<>(List.of("opal", "iolite", "kyanite", "rhodochrosite", "jadeite", "lignite"));
        for (NTGem gem : NTBlocks.GEMS) {
            names.add(gem.name);
        }
        return names;
    }

    private static ModelResourceLocation overlayId(String slot, String material, boolean leather) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID,
                "item/trim_overlay/" + slot + "_" + material + (leather ? "_leather" : "")));
    }

    @SubscribeEvent
    public static void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
        for (String slot : SLOTS) {
            for (String material : materials()) {
                event.register(overlayId(slot, material, false));
                event.register(overlayId(slot, material, true));
            }
        }
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        Map<String, BakedModel> overlays = new HashMap<>();
        for (String slot : SLOTS) {
            for (String material : materials()) {
                for (boolean leather : new boolean[]{false, true}) {
                    BakedModel overlay = models.get(overlayId(slot, material, leather));
                    if (overlay != null) {
                        overlays.put(key(slot, material, leather), overlay);
                    }
                }
            }
        }
        for (String armor : ARMOR) {
            for (String slot : SLOTS) {
                wrap(models, armor + "_" + slot, slot, armor.equals("leather"), overlays);
            }
        }
        wrap(models, "turtle_helmet", "helmet", false, overlays);
    }

    private static void wrap(Map<ModelResourceLocation, BakedModel> models, String item, String slot, boolean leather,
                             Map<String, BakedModel> overlays) {
        ModelResourceLocation id = ModelResourceLocation.inventory(ResourceLocation.withDefaultNamespace(item));
        BakedModel base = models.get(id);
        if (base != null) {
            models.put(id, new TrimmedArmorModel(base, slot, leather, overlays));
        }
    }

    private static String key(String slot, String material, boolean leather) {
        return slot + "_" + material + (leather ? "_leather" : "");
    }

    /** A vanilla armor model that also draws the trim overlay when the armor has one of our trim materials. */
    private static class TrimmedArmorModel extends BakedModelWrapper<BakedModel> {
        private final String slot;
        private final boolean leather;
        private final Map<String, BakedModel> overlays;

        TrimmedArmorModel(BakedModel original, String slot, boolean leather, Map<String, BakedModel> overlays) {
            super(original);
            this.slot = slot;
            this.leather = leather;
            this.overlays = overlays;
        }

        @Override
        public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
            ArmorTrim trim = stack.get(DataComponents.TRIM);
            if (trim != null) {
                String asset = trim.material().value().assetName();
                if (asset.startsWith("nt_")) {
                    BakedModel overlay = overlays.get(key(slot, asset.substring(3), leather));
                    if (overlay != null) {
                        List<BakedModel> passes = new ArrayList<>(super.getRenderPasses(stack, fabulous));
                        passes.add(overlay);
                        return passes;
                    }
                }
            }
            return super.getRenderPasses(stack, fabulous);
        }
    }
}
