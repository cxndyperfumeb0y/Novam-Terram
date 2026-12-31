package net.candyperfumeboy.novamterram.entities.custom.dolphin;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.client.renderer.entity.DolphinRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Dolphin;

/**
 * Draws every dolphin (the vanilla ones too): four skin tones chosen from the dolphin's UUID so each pod is a mix, and the
 * pink skin for river dolphins.
 */
public class NTDolphinRenderer extends DolphinRenderer {
    private static final ResourceLocation[] SKINS = {
            ResourceLocation.withDefaultNamespace("textures/entity/dolphin.png"),
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/dolphin/dolphin_slate.png"),
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/dolphin/dolphin_silver.png"),
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/dolphin/dolphin_spotted.png")};
    private static final ResourceLocation PINK =
            ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/dolphin/river_dolphin.png");

    public NTDolphinRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    /** Calves are drawn at about two thirds of the adult size. */
    @Override
    protected void scale(Dolphin dolphin, com.mojang.blaze3d.vertex.PoseStack poseStack, float partialTick) {
        super.scale(dolphin, poseStack, partialTick);
        if (dolphin instanceof DolphinCalfEntity) {
            poseStack.scale(0.65F, 0.65F, 0.65F);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(Dolphin dolphin) {
        if (dolphin.getData(net.candyperfumeboy.novamterram.entities.NTAttachments.RIVER_DOLPHIN) || (dolphin instanceof DolphinCalfEntity calf && calf.isRiver())) return PINK;
        return SKINS[Math.floorMod(dolphin.getUUID().hashCode(), SKINS.length)];
    }
}
