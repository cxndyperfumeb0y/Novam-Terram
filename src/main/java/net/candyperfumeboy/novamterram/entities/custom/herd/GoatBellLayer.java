package net.candyperfumeboy.novamterram.entities.custom.herd;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.entities.NTModelLayers;
import net.candyperfumeboy.novamterram.entities.NTAttachments;
import net.minecraft.client.model.GoatModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.goat.Goat;

/**
 * The bell on a belled goat: a thin leather collar (4 by 3 pixels) and a tiny gold bell (2 pixels) under the chin. The position was set by
 * eye from the goat model's numbers and has never been seen in game, so nudge the offsets in {@link #createLayer()}.
 */
public class GoatBellLayer extends RenderLayer<Goat, GoatModel<Goat>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/goat_bell.png");
    private final ModelPart root;

    public GoatBellLayer(RenderLayerParent<Goat, GoatModel<Goat>> parent, EntityModelSet models) {
        super(parent);
        this.root = models.bakeLayer(NTModelLayers.GOAT_BELL_LAYER);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();
        // collar band and the bell hanging from it (model-space pixels; y grows downward, 24 is the ground)
        part.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, 0.0F, -1.5F, 4.0F, 1.0F, 3.0F),
                PartPose.offset(1.0F, 15.0F, -8.0F));
        part.addOrReplaceChild("bell", CubeListBuilder.create().texOffs(0, 6).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(1.0F, 16.0F, -9.0F));
        return LayerDefinition.create(mesh, 16, 16);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Goat goat,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (goat.isInvisible() || !goat.hasData(NTAttachments.GOAT_BELL.get())) return;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        this.root.render(poseStack, consumer, packedLight, LivingEntityRenderer.getOverlayCoords(goat, 0.0F));
    }
}
