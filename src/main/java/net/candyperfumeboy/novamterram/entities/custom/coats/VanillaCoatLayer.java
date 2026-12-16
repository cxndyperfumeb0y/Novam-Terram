package net.candyperfumeboy.novamterram.entities.custom.coats;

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

import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Draws the vanilla texture again over the animal, tinted by its coat. It is skipped for the vanilla coat and wherever
 * another vanilla layer (a saddle, a wolf's collar) would be hidden under it.
 */
public class VanillaCoatLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private final Function<T, ResourceLocation> texture;
    private final int[] tints;
    private final Predicate<T> skip;

    public VanillaCoatLayer(RenderLayerParent<T, M> parent, Function<T, ResourceLocation> texture, int[] tints, Predicate<T> skip) {
        super(parent);
        this.texture = texture;
        this.tints = tints;
        this.skip = skip;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        int coat = MobCoats.get(entity);
        if (coat <= 0 || coat >= this.tints.length || entity.isInvisible() || this.skip.test(entity)) return;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(this.texture.apply(entity)));
        this.getParentModel().renderToBuffer(poseStack, consumer, packedLight,
                LivingEntityRenderer.getOverlayCoords(entity, 0.0F), this.tints[coat]);
    }
}
