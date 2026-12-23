package net.candyperfumeboy.novamterram.entities.custom.bears;

import com.mojang.blaze3d.vertex.PoseStack;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.entities.NTModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SpectacledBearRenderer extends MobRenderer<SpectacledBearEntity, NTBearModel<SpectacledBearEntity>> {

    private static final ResourceLocation VARIANT_0 = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/bear/spectacled_bear_0.png");
    private static final ResourceLocation VARIANT_1 = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/bear/spectacled_bear_1.png");
    private static final ResourceLocation VARIANT_2 = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/bear/spectacled_bear_2.png");
    private static final ResourceLocation VARIANT_3 = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/bear/spectacled_bear_3.png");

    public SpectacledBearRenderer(EntityRendererProvider.Context context) {
        // We pass the baked model layer here
        super(context, new NTBearModel<>(context.bakeLayer(NTModelLayers.SPECTACLED_BEAR_LAYER)), 0.8F);
        this.addLayer(new SpectacledSaddleLayer(this, new NTBearModel<>(context.bakeLayer(NTModelLayers.SPECTACLED_SADDLE_LAYER))));
    }

    private static final ResourceLocation[] VARIANTS = new ResourceLocation[8];
    static {
        for (int i = 0; i < VARIANTS.length; i++) {
            VARIANTS[i] = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/bear/spectacled_bear_" + i + ".png");
        }
    }

    @Override
    public ResourceLocation getTextureLocation(SpectacledBearEntity bear) {
        int v = bear.getVariant();
        return VARIANTS[v >= 0 && v < VARIANTS.length ? v : 0];
    }

    @Override
    protected void setupRotations(SpectacledBearEntity bear, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTicks, float scale) {
        // We only perform the base rotation (Yaw/Turning).
        // By removing custom PoseStack rotations here, we prevent the "Double Rotation"
        // that was likely causing the limbs to appear detached.
        super.setupRotations(bear, poseStack, ageInTicks, rotationYaw, partialTicks, scale);
    }

    @Override
    protected void scale(SpectacledBearEntity bear, PoseStack poseStack, float partialTickTime) {
        if (bear.isBaby()) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
        } else {
            poseStack.scale(0.92F, 1.04F, 1.0F);   // a lean, long-limbed bear next to the heavy brown bear and the small sun bear
        }
        super.scale(bear, poseStack, partialTickTime);
    }
}