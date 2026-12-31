package net.candyperfumeboy.novamterram.entities.custom.mooshroom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MushroomCowRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * The vanilla mooshroom's renderer, with the mod's four kinds added: a recoloured coat, and the kind's own mushrooms in place of the
 * red or brown ones. Plain mooshrooms are drawn exactly as in vanilla (their layers are kept and called).
 */
public class MooshroomRenderer extends MushroomCowRenderer {
    private static final ResourceLocation[] COATS = {tex("amber"), tex("violet"), tex("pearl"), tex("wisp")};

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/dappled_mooshroom/" + name + ".png");
    }

    public MooshroomRenderer(EntityRendererProvider.Context context) {
        super(context);
        // take the vanilla mushroom layer (and any other) into ours, so a kind can replace it
        List<RenderLayer<MushroomCow, CowModel<MushroomCow>>> vanilla = new ArrayList<>(this.layers);
        this.layers.clear();
        this.addLayer(new KindLayer(this, vanilla, context));
    }

    @Override
    public ResourceLocation getTextureLocation(MushroomCow cow) {
        int kind = MooshroomKinds.get(cow);
        return kind >= 0 && kind < COATS.length ? COATS[kind] : super.getTextureLocation(cow);
    }

    private static class KindLayer extends RenderLayer<MushroomCow, CowModel<MushroomCow>> {
        private final List<RenderLayer<MushroomCow, CowModel<MushroomCow>>> vanilla;
        private final BlockRenderDispatcher blocks;

        KindLayer(RenderLayerParent<MushroomCow, CowModel<MushroomCow>> parent,
                  List<RenderLayer<MushroomCow, CowModel<MushroomCow>>> vanilla, EntityRendererProvider.Context context) {
            super(parent);
            this.vanilla = vanilla;
            this.blocks = context.getBlockRenderDispatcher();
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, MushroomCow cow,
                           float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                           float netHeadYaw, float headPitch) {
            if (!MooshroomKinds.isKind(cow)) {
                for (RenderLayer<MushroomCow, CowModel<MushroomCow>> layer : this.vanilla) {
                    layer.render(poseStack, buffer, packedLight, cow, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
                }
                return;
            }
            if (cow.isBaby() || cow.isInvisible()) return;
            BlockState state = MooshroomKinds.mushroomOf(MooshroomKinds.get(cow));
            int overlay = LivingEntityRenderer.getOverlayCoords(cow, 0.0F);

            // two big ones on the back and a crown on the head, like the vanilla mooshroom's (the same size as its red and brown ones)
            upright(poseStack, buffer, packedLight, overlay, state, 0.2F, -0.45F, 0.5F, -48.0F, 0.95F);
            upright(poseStack, buffer, packedLight, overlay, state, 0.0F, -0.45F, -0.2F, 40.0F, 0.85F);
            poseStack.pushPose();
            this.getParentModel().getHead().translateAndRotate(poseStack);
            poseStack.translate(0.0F, -0.8F, -0.2F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-78.0F));
            poseStack.scale(-0.8F, -0.8F, 0.8F);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            this.blocks.renderSingleBlock(state, poseStack, buffer, packedLight, overlay,
                    net.neoforged.neoforge.client.model.data.ModelData.EMPTY, null);
            poseStack.popPose();

            // and some that grow out of the flanks and hang off the belly, sideways and upside down
            hanging(poseStack, buffer, packedLight, overlay, state, 0.62F, 0.02F, 0.35F, 100.0F, 0.6F);
            hanging(poseStack, buffer, packedLight, overlay, state, -0.62F, 0.12F, -0.1F, -100.0F, 0.55F);
            hanging(poseStack, buffer, packedLight, overlay, state, 0.12F, 0.42F, 0.15F, 0.0F, 0.5F);
        }

        private void upright(PoseStack poseStack, MultiBufferSource buffer, int light, int overlay, BlockState state,
                             float x, float y, float z, float yaw, float size) {
            poseStack.pushPose();
            poseStack.translate(x, y, z);
            poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
            poseStack.scale(-size, -size, size);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            this.blocks.renderSingleBlock(state, poseStack, buffer, light, overlay,
                    net.neoforged.neoforge.client.model.data.ModelData.EMPTY, null);
            poseStack.popPose();
        }

        /** Not flipped upright: the cow's model space is upside down, so this one hangs, tipped over by {@code roll}. */
        private void hanging(PoseStack poseStack, MultiBufferSource buffer, int light, int overlay, BlockState state,
                             float x, float y, float z, float roll, float size) {
            poseStack.pushPose();
            poseStack.translate(x, y, z);
            poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
            poseStack.scale(size, size, size);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            this.blocks.renderSingleBlock(state, poseStack, buffer, light, overlay,
                    net.neoforged.neoforge.client.model.data.ModelData.EMPTY, null);
            poseStack.popPose();
        }
    }
}
