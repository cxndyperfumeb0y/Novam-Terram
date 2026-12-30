package net.candyperfumeboy.novamterram.entities.custom.faun;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * The faun's flower crown, a model of its own (update 152) so that its texture can no longer collide with the faun's coat.
 * It has the same root, body, neck and head chain as {@link FaunModel} with the same pivots; FaunModel copies its pose onto these
 * parts every frame, so the wreath rides the head through every animation. Two parts share one 32x32 layout: a ring of leaves
 * (drawn untinted) and five blossoms (drawn tinted with the colour of the flower the faun ate).
 */
public class FaunCrownModel extends EntityModel<FaunEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart leaves;
    private final ModelPart blossoms;

    public FaunCrownModel(ModelPart modelRoot) {
        this.root = modelRoot.getChild("root");
        this.body = this.root.getChild("body");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.leaves = this.head.getChild("leaves");
        this.blossoms = this.head.getChild("blossoms");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        // the same chain and pivots as FaunModel
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, -14.0F, 0.0F));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -5.0F, -6.0F, 0.3491F, 0.0F, 0.0F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -8.0F, -1.0F, -0.3491F, 0.0F, 0.0F));

        // a band of leaves round the top of the head (the head box is x -3..3, y -6..0, z -3..4)
        CubeDeformation snug = new CubeDeformation(0.3F);
        head.addOrReplaceChild("leaves", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 1.0F, 1.0F, snug)     // brow
                .texOffs(0, 2).addBox(-3.0F, -6.0F, 3.0F, 6.0F, 1.0F, 1.0F, snug)      // back of the head
                .texOffs(0, 4).addBox(2.0F, -6.0F, -2.0F, 1.0F, 1.0F, 5.0F, snug)      // one side
                .texOffs(0, 10).addBox(-3.0F, -6.0F, -2.0F, 1.0F, 1.0F, 5.0F, snug),   // the other
                PartPose.ZERO);

        // five blossoms set into the band
        head.addOrReplaceChild("blossoms", CubeListBuilder.create()
                .texOffs(16, 0).addBox(-1.0F, -6.8F, -3.7F, 2.0F, 2.0F, 2.0F)          // centre of the brow
                .texOffs(16, 4).addBox(2.2F, -6.6F, -1.2F, 2.0F, 2.0F, 2.0F)
                .texOffs(16, 8).addBox(-4.2F, -6.6F, -1.2F, 2.0F, 2.0F, 2.0F)
                .texOffs(16, 12).addBox(1.2F, -6.6F, 2.8F, 2.0F, 2.0F, 2.0F)
                .texOffs(16, 16).addBox(-3.2F, -6.6F, 2.8F, 2.0F, 2.0F, 2.0F),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 32);
    }

    ModelPart root() { return this.root; }
    ModelPart body() { return this.body; }
    ModelPart neck() { return this.neck; }
    ModelPart head() { return this.head; }

    @Override
    public void setupAnim(FaunEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // posed by FaunModel.copyPoseTo
    }

    /** Draws only the leaves (true) or only the blossoms (false). */
    public void show(boolean leavesOnly) {
        this.leaves.visible = leavesOnly;
        this.blossoms.visible = !leavesOnly;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        poseStack.pushPose();
        if (this.young) {
            // the same scale and drop as the faun itself, so the crown sits on a fawn's head
            poseStack.scale(0.55F, 0.55F, 0.55F);
            poseStack.translate(0.0D, 1.227D, 0.0D);
        }
        this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        poseStack.popPose();
    }
}
