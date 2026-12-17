package net.candyperfumeboy.novamterram.entities.custom.camel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.client.model.CamelModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;

/** Draws the horse armour a camel wears as plates painted over its body, hump, neck and head (see {@link CamelGear}). */
public class CamelArmorLayer extends RenderLayer<Camel, CamelModel<Camel>> {
    public CamelArmorLayer(RenderLayerParent<Camel, CamelModel<Camel>> parent) {
        super(parent);
    }

    private static String materialOf(ItemStack stack) {
        if (stack.is(Items.IRON_HORSE_ARMOR)) return "iron";
        if (stack.is(Items.GOLDEN_HORSE_ARMOR)) return "gold";
        if (stack.is(Items.DIAMOND_HORSE_ARMOR)) return "diamond";
        if (stack.is(Items.LEATHER_HORSE_ARMOR)) return "leather";
        return null;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Camel camel,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        ItemStack stack = camel.getItemBySlot(EquipmentSlot.BODY);
        String material = stack.isEmpty() ? null : materialOf(stack);
        if (material == null || camel.isInvisible()) return;
        int colour = -1;
        if (material.equals("leather")) {
            colour = 0xFF000000 | DyedItemColor.getOrDefault(stack, -6265536);
        }
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/camel/camel_armor_" + material + ".png");
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        this.getParentModel().renderToBuffer(poseStack, consumer, packedLight,
                LivingEntityRenderer.getOverlayCoords(camel, 0.0F), colour);
    }
}
