package net.candyperfumeboy.novamterram.entities.custom.otter;

import com.mojang.blaze3d.vertex.PoseStack;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.entities.NTModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class OtterRenderer extends MobRenderer<OtterEntity, OtterModel> {
    private static final String[] COAT_NAMES = {"river", "dark", "sea", "giant", "small_clawed", "ginger", "cream"};
    private static final ResourceLocation[] COATS = new ResourceLocation[COAT_NAMES.length];

    static {
        for (int i = 0; i < COAT_NAMES.length; i++) {
            COATS[i] = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/otter/otter_" + COAT_NAMES[i] + ".png");
        }
    }

    public OtterRenderer(EntityRendererProvider.Context context) {
        super(context, new OtterModel(context.bakeLayer(NTModelLayers.OTTER_LAYER)), 0.35F);
    }

    @Override
    protected void scale(OtterEntity otter, PoseStack poseStack, float partialTickTime) {
        float size = otter.isBaby() ? 0.55F : 1.0F;
        poseStack.scale(size, size, size);
        super.scale(otter, poseStack, partialTickTime);
    }

    @Override
    public ResourceLocation getTextureLocation(OtterEntity otter) {
        return COATS[Math.floorMod(otter.getCoat(), COATS.length)];
    }
}
