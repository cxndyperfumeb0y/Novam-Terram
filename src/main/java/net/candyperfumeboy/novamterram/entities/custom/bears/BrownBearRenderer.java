package net.candyperfumeboy.novamterram.entities.custom.bears;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.entities.NTModelLayers; // Make sure this import is correct
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BrownBearRenderer extends MobRenderer<BrownBearEntity, NTBearModel<BrownBearEntity>> {
    // dark brown, cinnamon, blond, silver-tipped grizzly
    private static final ResourceLocation[] COATS = {
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/bear/brown_bear.png"),
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/bear/brown_bear_1.png"),
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/bear/brown_bear_2.png"),
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/bear/brown_bear_3.png")};

    private static final float ADULT_SCALE = 1.25F;

    public BrownBearRenderer(EntityRendererProvider.Context context) {
        // Now using your custom layer from NTModelLayers
        super(context, new NTBearModel<>(context.bakeLayer(NTModelLayers.BROWN_BEAR_LAYER)), 0.9F);
    }

    @Override
    protected void setupRotations(BrownBearEntity bear, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTicks, float scale) {
        super.setupRotations(bear, poseStack, ageInTicks, rotationYaw, partialTicks, scale);

        // 1. Standing (and sleeping) are posed in NTBearModel, so the whole model is not tipped here

        // 2. Sleeping is posed in NTBearModel

        // 3. Diving Animation
        if (bear.isDiving()) {
            poseStack.mulPose(Axis.XP.rotationDegrees(30.0F));
            poseStack.translate(0.0D, -0.1D, 0.2D);
        }
    }

    @Override
    protected void scale(BrownBearEntity bear, PoseStack poseStack, float partialTickTime) {
        // The model does not shrink babies by itself. Adults are drawn 25% bigger than the model's plain size
        // (the vanilla polar bear, which this model comes from, is drawn at 1.2).
        float size = bear.isBaby() ? ADULT_SCALE * 0.45F : ADULT_SCALE;
        poseStack.scale(size, size, size);
        super.scale(bear, poseStack, partialTickTime);
    }

    @Override
    public ResourceLocation getTextureLocation(BrownBearEntity bear) {
        return COATS[Math.floorMod(bear.getCoat(), COATS.length)];
    }
}