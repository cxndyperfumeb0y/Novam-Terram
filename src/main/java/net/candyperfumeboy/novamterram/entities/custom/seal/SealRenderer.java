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

    // pups are born in a soft white coat
    private static final ResourceLocation PUP = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/seal/seal_pup.png");

    public SealRenderer(EntityRendererProvider.Context context) {
        super(context, new SealModel(context.bakeLayer(NTModelLayers.SEAL_LAYER)), 0.7F);
    }

    @Override
    protected void scale(SealEntity seal, PoseStack poseStack, float partialTickTime) {
        // adults are drawn a third larger than the model's own size; pups are small
        float size = seal.isBaby() ? 0.7F : 1.35F;
        poseStack.scale(size, size, size);
        super.scale(seal, poseStack, partialTickTime);
    }

    @Override
    public ResourceLocation getTextureLocation(SealEntity seal) {
        if (seal.isBaby()) return PUP;
        return COATS[Math.floorMod(seal.getCoat(), COATS.length)];
    }
}
