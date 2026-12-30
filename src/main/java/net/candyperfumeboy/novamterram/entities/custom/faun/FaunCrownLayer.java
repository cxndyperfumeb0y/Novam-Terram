package net.candyperfumeboy.novamterram.entities.custom.faun;

import com.mojang.blaze3d.vertex.PoseStack;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.entities.NTModelLayers;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

/** The faun's flower crown: a ring of leaves, then the blossoms tinted to the flower it ate (see FaunCrownModel). */
public class FaunCrownLayer extends RenderLayer<FaunEntity, FaunModel<FaunEntity>> {
    private static final ResourceLocation LEAVES =
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/faun_crown_leaves.png");
    private static final ResourceLocation BLOSSOMS =
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/faun_crown.png");

    private final FaunCrownModel crown;

    public FaunCrownLayer(RenderLayerParent<FaunEntity, FaunModel<FaunEntity>> renderer, EntityModelSet models) {
        super(renderer);
        this.crown = new FaunCrownModel(models.bakeLayer(NTModelLayers.FAUN_CROWN_LAYER));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, FaunEntity faun,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (!faun.isFloral() || faun.isInvisible()) return;
        this.getParentModel().copyPoseTo(this.crown);
        this.crown.show(true);
        renderColoredCutoutModel(this.crown, LEAVES, poseStack, buffer, packedLight, faun, 0xFFFFFFFF);
        this.crown.show(false);
        renderColoredCutoutModel(this.crown, BLOSSOMS, poseStack, buffer, packedLight, faun, faun.getCrownColor());
    }
}
