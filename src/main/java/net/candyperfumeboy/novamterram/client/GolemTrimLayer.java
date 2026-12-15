package net.candyperfumeboy.novamterram.client;

import net.candyperfumeboy.novamterram.golemtrim.GolemTrim;
import net.candyperfumeboy.novamterram.golemtrim.NTGolemTrims;

import com.mojang.blaze3d.vertex.PoseStack;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.IronGolem;

/** Draws the golem's trim: the pattern texture over the whole golem model, tinted with the material colour. */
public class GolemTrimLayer extends RenderLayer<IronGolem, IronGolemModel<IronGolem>> {
    private final IronGolemModel<IronGolem> model;

    public GolemTrimLayer(RenderLayerParent<IronGolem, IronGolemModel<IronGolem>> parent, EntityModelSet models) {
        super(parent);
        this.model = new IronGolemModel<>(models.bakeLayer(ModelLayers.IRON_GOLEM));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, IronGolem golem, float limbSwing,
                       float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (golem.isInvisible()) {
            return;
        }
        if (!golem.hasData(NTGolemTrims.TRIM.get())) {
            return;
        }
        GolemTrim trim = golem.getData(NTGolemTrims.TRIM.get());
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID,
                "textures/entity/golem_trim/" + trim.pattern() + ".png");
        coloredCutoutModelCopyLayerRender(getParentModel(), model, texture, poseStack, buffer, packedLight, golem,
                limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, partialTick,
                0xFF000000 | NTGolemTrims.colourOf(trim.material()));
    }
}
