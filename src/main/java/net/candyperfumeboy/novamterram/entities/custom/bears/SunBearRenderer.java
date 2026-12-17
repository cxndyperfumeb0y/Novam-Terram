package net.candyperfumeboy.novamterram.entities.custom.bears;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.entities.NTModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;

/** The sun bear uses the shared bear model, drawn smaller (it is the smallest bear). */
public class SunBearRenderer extends MobRenderer<SunBearEntity, NTBearModel<SunBearEntity>> {
    private static final ResourceLocation BLACK = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/bear/sun_bear_0.png");
    private static final ResourceLocation CHESTNUT = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/bear/sun_bear_1.png");

    public SunBearRenderer(EntityRendererProvider.Context context) {
        super(context, new NTBearModel<>(context.bakeLayer(NTModelLayers.SUN_BEAR_LAYER)), 0.55F);
    }

    @Override
    public ResourceLocation getTextureLocation(SunBearEntity bear) {
        return bear.getVariant() == 1 ? CHESTNUT : BLACK;
    }

    @Override
    protected void scale(SunBearEntity bear, PoseStack poseStack, float partialTickTime) {
        // small, low and round: clearly the smallest bear
        float size = bear.isBaby() ? 0.5F : 1.0F;
        poseStack.scale(0.74F * size, 0.66F * size, 0.76F * size);
        super.scale(bear, poseStack, partialTickTime);
    }
}
