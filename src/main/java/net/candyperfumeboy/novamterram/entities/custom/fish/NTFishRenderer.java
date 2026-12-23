package net.candyperfumeboy.novamterram.entities.custom.fish;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Draws one of the mod's fish with its own generated model ({@link NTFishModels}) and texture. */
public class NTFishRenderer extends MobRenderer<NTFishEntity, NTFishModel> {
    private final ResourceLocation texture;
    private final float size;

    /** {@code salmonBody} is kept only so existing registrations compile; every fish now has its own model. */
    public NTFishRenderer(EntityRendererProvider.Context context, String name, boolean salmonBody, float size) {
        super(context, new NTFishModel(context.bakeLayer(NTFishModels.layer(name))), 0.25F * NTFishModels.scale(name));
        this.texture = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/fish/" + name + ".png");
        this.size = NTFishModels.scale(name);
    }

    @Override
    public ResourceLocation getTextureLocation(NTFishEntity fish) {
        return this.texture;
    }

    @Override
    protected void scale(NTFishEntity fish, PoseStack poseStack, float partialTick) {
        poseStack.scale(this.size, this.size, this.size);
    }

    @Override
    protected void setupRotations(NTFishEntity fish, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTicks, float scale) {
        super.setupRotations(fish, poseStack, ageInTicks, rotationYaw, partialTicks, scale);
        if (!fish.isInWater()) {
            poseStack.translate(0.15F, 0.1F, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
        }
    }
}
