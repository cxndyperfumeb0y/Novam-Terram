package net.candyperfumeboy.novamterram.entities.custom.herd;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * Coat markings for llamas and goats: a see-through overlay of patches or speckles over the normal coat. Which animal has
 * which marking comes from its UUID, so it is the same on the server and the client, with no extra data to sync.
 * Half of all animals are plain; the rest are dark-patched, pale-patched or speckled.
 */
public class HerdMarkingLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private final ResourceLocation[] markings;

    /** @param prefix "llama", "goat" or "camel": textures/entity/markings/PREFIX_dark.png, _pale.png and _speckle.png */
    public HerdMarkingLayer(RenderLayerParent<T, M> parent, String prefix) {
        super(parent);
        String[] names = prefix.equals("llama")
                ? new String[] {"dark", "pale", "speckle", "socks", "mask"}
                : prefix.equals("camel")
                ? new String[] {"socks_dark", "socks_pale"}
                : new String[] {"dark", "pale", "speckle", "dapple", "frost"};
        this.markings = new ResourceLocation[names.length];
        for (int i = 0; i < names.length; i++) {
            this.markings[i] = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/markings/" + prefix + "_" + names[i] + ".png");
        }
    }

    /** -1 for a plain coat (four animals in nine), otherwise 0 to 4. */
    public static int markingOf(LivingEntity entity) {
        int roll = Math.floorMod(entity.getUUID().hashCode(), 9);
        return roll < 4 ? -1 : roll - 4;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        int marking = markingOf(entity);
        if (marking < 0 || entity.isInvisible()) return;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(this.markings[marking % this.markings.length]));
        this.getParentModel().renderToBuffer(poseStack, consumer, packedLight,
                LivingEntityRenderer.getOverlayCoords(entity, 0.0F), -1);
    }
}
