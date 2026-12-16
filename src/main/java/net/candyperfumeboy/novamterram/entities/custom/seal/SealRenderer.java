package net.candyperfumeboy.novamterram.entities.custom.seal;

import com.mojang.blaze3d.vertex.PoseStack;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.entities.NTModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SealRenderer extends MobRenderer<SealEntity, SealModel> {
    // grey, harbor (spotted), dark, ringed, leopard, sand, silver
    private static final ResourceLocation[] COATS = {
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/seal/seal_grey.png"),
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/seal/seal_harbor.png"),
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/seal/seal_dark.png"),
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/seal/seal_ringed.png"),
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/seal/seal_leopard.png"),
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/seal/seal_sand.png"),
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/seal/seal_silver.png")};

    public SealRenderer(EntityRendererProvider.Context context) {
        super(context, new SealModel(context.bakeLayer(NTModelLayers.SEAL_LAYER)), 0.5F);
    }

    @Override
    protected void scale(SealEntity seal, PoseStack poseStack, float partialTickTime) {
        // the model is life-size at 1.0; pups are small
        float size = seal.isBaby() ? 0.55F : 1.0F;
        poseStack.scale(size, size, size);
        super.scale(seal, poseStack, partialTickTime);
    }

    @Override
    public ResourceLocation getTextureLocation(SealEntity seal) {
        return COATS[Math.floorMod(seal.getCoat(), COATS.length)];
    }
}
