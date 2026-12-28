package net.candyperfumeboy.novamterram.entities.custom.mooshroom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

/** The vanilla cow model with four recoloured coats and the vanilla mooshroom's back-and-head mushrooms, in the mod's mushrooms. */
public class DappledMooshroomRenderer extends MobRenderer<DappledMooshroom, CowModel<DappledMooshroom>> {
    private static final ResourceLocation[] COATS = {
            tex("amber"), tex("violet"), tex("pearl"), tex("wisp")};

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/dappled_mooshroom/" + name + ".png");
    }

    public DappledMooshroomRenderer(EntityRendererProvider.Context context) {
        super(context, new CowModel<>(context.bakeLayer(ModelLayers.COW)), 0.7F);
        this.addLayer(new MushroomLayer(this, context));
    }

    @Override
    public ResourceLocation getTextureLocation(DappledMooshroom cow) {
        return COATS[cow.getKind()];
    }

    /** Draws the mushrooms the way the vanilla mooshroom does: two on the back, one on the head. */
    private static class MushroomLayer extends RenderLayer<DappledMooshroom, CowModel<DappledMooshroom>> {
        private final net.minecraft.client.renderer.block.BlockRenderDispatcher blocks;

        MushroomLayer(RenderLayerParent<DappledMooshroom, CowModel<DappledMooshroom>> parent, EntityRendererProvider.Context context) {
            super(parent);
            this.blocks = context.getBlockRenderDispatcher();
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, DappledMooshroom cow,
                           float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                           float netHeadYaw, float headPitch) {
            if (cow.isBaby() || cow.isInvisible()) return;
            BlockState state = DappledMooshroom.mushroomOf(cow.getKind());
            int overlay = LivingEntityRenderer.getOverlayCoords(cow, 0.0F);

            poseStack.pushPose();
            poseStack.translate(0.2F, -0.35F, 0.5F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-48.0F));
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            this.blocks.renderSingleBlock(state, poseStack, buffer, packedLight, overlay);
            poseStack.popPose();

            poseStack.pushPose();
            poseStack.translate(0.2F, -0.35F, 0.5F);
            poseStack.mulPose(Axis.YP.rotationDegrees(42.0F));
            poseStack.translate(0.1F, 0.0F, -0.6F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-48.0F));
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            this.blocks.renderSingleBlock(state, poseStack, buffer, packedLight, overlay);
            poseStack.popPose();

            poseStack.pushPose();
            this.getParentModel().getHead().translateAndRotate(poseStack);
            poseStack.translate(0.0F, -0.7F, -0.2F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-78.0F));
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            this.blocks.renderSingleBlock(state, poseStack, buffer, packedLight, overlay);
            poseStack.popPose();
        }
    }
}
