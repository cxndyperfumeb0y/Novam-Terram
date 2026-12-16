package net.candyperfumeboy.novamterram.entities.custom.herd;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * Base coat colours for goats. Vanilla has one pale goat, so this redraws the same texture, tinted. Roughly four
 * goats in ten stay the vanilla colour. The coat comes from the UUID, like the markings, so it needs no saved data.
 */
public class GoatCoatLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation VANILLA = ResourceLocation.withDefaultNamespace("textures/entity/goat/goat.png");
    // tan, chestnut, black, slate grey, dun
    private static final int[] TINTS = {0xFFE3C79A, 0xFF9A6E4C, 0xFF4A4644, 0xFFA7ABB2, 0xFFC9B48E};

    public GoatCoatLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    /** -1 for the vanilla coat, otherwise an index into the tints. */
    public static int coatOf(LivingEntity entity) {
        int roll = Math.floorMod((int) (entity.getUUID().getLeastSignificantBits() >>> 7), 10);
        return roll < 4 ? -1 : roll - 4 < TINTS.length ? roll - 4 : 0;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        int coat = coatOf(entity);
        if (coat < 0 || entity.isInvisible()) return;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(VANILLA));
        this.getParentModel().renderToBuffer(poseStack, consumer, packedLight,
                LivingEntityRenderer.getOverlayCoords(entity, 0.0F), TINTS[coat]);
    }
}
