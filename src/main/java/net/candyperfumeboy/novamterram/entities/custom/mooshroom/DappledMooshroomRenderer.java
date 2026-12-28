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

            // two big ones on the back and a crown on the head, like the vanilla mooshroom's but half again as large
            upright(poseStack, buffer, packedLight, overlay, state, 0.2F, -0.45F, 0.5F, -48.0F, 1.5F);
            upright(poseStack, buffer, packedLight, overlay, state, 0.0F, -0.45F, -0.2F, 40.0F, 1.35F);
            poseStack.pushPose();
            this.getParentModel().getHead().translateAndRotate(poseStack);
            poseStack.translate(0.0F, -0.8F, -0.2F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-78.0F));
            poseStack.scale(-1.3F, -1.3F, 1.3F);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            this.blocks.renderSingleBlock(state, poseStack, buffer, packedLight, overlay,
                    net.neoforged.neoforge.client.model.data.ModelData.EMPTY, null);
            poseStack.popPose();

            // and some that grow out of the flanks and hang off the belly, sideways and upside down
            hanging(poseStack, buffer, packedLight, overlay, state, 0.62F, 0.02F, 0.35F, 100.0F, 1.1F);
            hanging(poseStack, buffer, packedLight, overlay, state, -0.62F, 0.12F, -0.1F, -100.0F, 1.0F);
            hanging(poseStack, buffer, packedLight, overlay, state, 0.12F, 0.42F, 0.15F, 0.0F, 0.9F);
        }

        private void upright(PoseStack poseStack, MultiBufferSource buffer, int light, int overlay, BlockState state,
                             float x, float y, float z, float yaw, float size) {
            poseStack.pushPose();
            poseStack.translate(x, y, z);
            poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
            poseStack.scale(-size, -size, size);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            this.blocks.renderSingleBlock(state, poseStack, buffer, light, overlay,
                    net.neoforged.neoforge.client.model.data.ModelData.EMPTY, null);
            poseStack.popPose();
        }

        /** Not flipped upright: the cow's model space is upside down, so this one hangs, tipped over by {@code roll}. */
        private void hanging(PoseStack poseStack, MultiBufferSource buffer, int light, int overlay, BlockState state,
                             float x, float y, float z, float roll, float size) {
            poseStack.pushPose();
            poseStack.translate(x, y, z);
            poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
            poseStack.scale(size, size, size);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            this.blocks.renderSingleBlock(state, poseStack, buffer, light, overlay,
                    net.neoforged.neoforge.client.model.data.ModelData.EMPTY, null);
            poseStack.popPose();
        }
    }
}
