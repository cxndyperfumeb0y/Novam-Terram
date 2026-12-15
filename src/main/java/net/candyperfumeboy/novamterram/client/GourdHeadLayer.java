package net.candyperfumeboy.novamterram.client;

import net.candyperfumeboy.novamterram.golemtrim.GolemTrim;
import net.candyperfumeboy.novamterram.golemtrim.NTGolemTrims;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.SnowGolemModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Draws this mod's carved pumpkin or squash (or its jack-o'-lantern) on a snow golem's head, placed as vanilla does. */
public class GourdHeadLayer extends RenderLayer<SnowGolem, SnowGolemModel<SnowGolem>> {
    public GourdHeadLayer(RenderLayerParent<SnowGolem, SnowGolemModel<SnowGolem>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, SnowGolem golem, float limbSwing,
                       float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (golem.isInvisible() || !golem.hasData(NTGolemTrims.GOURD_HEAD.get())) {
            return;
        }
        Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID,
                golem.getData(NTGolemTrims.GOURD_HEAD.get())));
        poseStack.pushPose();
        getParentModel().getHead().translateAndRotate(poseStack);
        poseStack.translate(0.0F, -0.34375F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(0.625F, -0.625F, -0.625F);
        Minecraft.getInstance().getItemRenderer().renderStatic(golem, new ItemStack(block), ItemDisplayContext.HEAD, false,
                poseStack, buffer, golem.level(), packedLight, LivingEntityRenderer.getOverlayCoords(golem, 0.0F), golem.getId());
        poseStack.popPose();
    }
}
