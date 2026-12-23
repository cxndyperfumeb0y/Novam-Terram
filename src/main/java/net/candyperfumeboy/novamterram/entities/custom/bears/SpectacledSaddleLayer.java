package net.candyperfumeboy.novamterram.entities.custom.bears;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;

/** Draws the saddle on a saddled spectacled bear, over a slightly larger copy of its torso. */
public class SpectacledSaddleLayer extends RenderLayer<SpectacledBearEntity, NTBearModel<SpectacledBearEntity>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/bear/spectacled_saddle.png");
    private final NTBearModel<SpectacledBearEntity> model;

    public SpectacledSaddleLayer(RenderLayerParent<SpectacledBearEntity, NTBearModel<SpectacledBearEntity>> parent, NTBearModel<SpectacledBearEntity> model) {
        super(parent);
        this.model = model;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, SpectacledBearEntity bear, float limbSwing,
                       float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!bear.isSaddled() || bear.isBaby() || bear.isInvisible()) return;
        this.getParentModel().copyPropertiesTo(this.model);
        this.model.prepareMobModel(bear, limbSwing, limbSwingAmount, partialTick);
        this.model.setupAnim(bear, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        this.model.renderToBuffer(poseStack, consumer, packedLight, LivingEntityRenderer.getOverlayCoords(bear, 0.0F), -1);
    }
}
