package net.candyperfumeboy.novamterram.entities.custom.owl;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * An upright owl: a round body, a round head that can look right round, folded wings, a short tail and two feathered legs.
 * Model space: y points down (ground = 24), the owl faces -z. Texture 64x32 (see the owl textures for the layout).
 */
public class OwlModel extends HierarchicalModel<OwlEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tuftLeft;
    private final ModelPart tuftRight;
    private final ModelPart wingLeft;
    private final ModelPart wingRight;
    private final ModelPart tail;
    private final ModelPart legLeft;
    private final ModelPart legRight;

    public OwlModel(ModelPart modelRoot) {
        this.root = modelRoot.getChild("root");
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.tuftLeft = head.getChild("tuft_left");
        this.tuftRight = head.getChild("tuft_right");
        this.wingLeft = body.getChild("wing_left");
        this.wingRight = body.getChild("wing_right");
        this.tail = body.getChild("tail");
        this.legLeft = root.getChild("leg_left");
        this.legRight = root.getChild("leg_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        // Body 6x7x5, a rounder 7x5x5 head with a small beak, folded wings that hang past the hips, a short tail.
        // (Screech owls also get two small ear tufts; barred owls have smooth round heads.)
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -7.0F, -2.5F, 6.0F, 7.0F, 5.0F),
                PartPose.offset(0.0F, -2.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(22, 0).addBox(-3.5F, -5.0F, -2.5F, 7.0F, 5.0F, 5.0F)
                        .texOffs(46, 0).addBox(-0.5F, -2.5F, -3.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, -6.5F, -0.2F));
        head.addOrReplaceChild("tuft_left",
                CubeListBuilder.create().texOffs(54, 0).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-2.6F, -4.6F, -1.0F, 0.0F, 0.0F, -0.3F));
        head.addOrReplaceChild("tuft_right",
                CubeListBuilder.create().texOffs(58, 0).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(2.6F, -4.6F, -1.0F, 0.0F, 0.0F, 0.3F));

        // wings: the folded wing, and the long flight feathers that trail behind it past the hips (same skin, swung back)
        PartDefinition wingL = body.addOrReplaceChild("wing_left",
                CubeListBuilder.create().texOffs(0, 12).addBox(-1.0F, 0.0F, -2.0F, 1.0F, 7.0F, 4.0F),
                PartPose.offset(-3.0F, -6.5F, 0.5F));
        wingL.addOrReplaceChild("primaries_left",
                CubeListBuilder.create().texOffs(0, 12).addBox(-1.0F, 0.0F, -2.0F, 1.0F, 7.0F, 4.0F),
                PartPose.offsetAndRotation(-0.15F, 3.0F, 1.6F, 0.42F, 0.0F, -0.06F));
        PartDefinition wingR = body.addOrReplaceChild("wing_right",
                CubeListBuilder.create().texOffs(10, 12).addBox(0.0F, 0.0F, -2.0F, 1.0F, 7.0F, 4.0F),
                PartPose.offset(3.0F, -6.5F, 0.5F));
        wingR.addOrReplaceChild("primaries_right",
                CubeListBuilder.create().texOffs(10, 12).addBox(0.0F, 0.0F, -2.0F, 1.0F, 7.0F, 4.0F),
                PartPose.offsetAndRotation(0.15F, 3.0F, 1.6F, 0.42F, 0.0F, 0.06F));
        // tail: a middle feather and two that fan out beside it
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(20, 12).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 2.5F, 0.5F, 0.0F, 0.0F));
        tail.addOrReplaceChild("tail_fan_left",
                CubeListBuilder.create().texOffs(20, 12).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-1.4F, 0.0F, 0.5F, 0.0F, 0.0F, 0.22F));
        tail.addOrReplaceChild("tail_fan_right",
                CubeListBuilder.create().texOffs(20, 12).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(1.4F, 0.0F, 0.5F, 0.0F, 0.0F, -0.22F));

        PartDefinition legL = root.addOrReplaceChild("leg_left",
                CubeListBuilder.create().texOffs(30, 12).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(-1.5F, -2.0F, 0.0F));
        legL.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(38, 12).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 1.0F, 2.0F),
                PartPose.offset(0.0F, 2.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_right",
                CubeListBuilder.create().texOffs(34, 12).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(1.5F, -2.0F, 0.0F));
        legR.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(48, 12).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 1.0F, 2.0F),
                PartPose.offset(0.0F, 2.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(OwlEntity owl, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        tuftLeft.visible = tuftRight.visible = owl.getKind() == OwlEntity.SCREECH;

        // an owl turns its head a long way round
        this.head.yRot = Mth.clamp(netHeadYaw, -120.0F, 120.0F) * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;

        float time = ageInTicks + owl.getId() * 13;
        if (owl.isFlying() && !owl.isRoosting()) {
            // lean forward, wings out and flapping, feet tucked
            float flap = (Mth.sin(ageInTicks * 0.9F) + 1.0F) * 0.9F;
            this.body.xRot = 0.9F;
            this.head.xRot -= 0.7F;
            this.wingLeft.zRot = 0.6F + flap;
            this.wingRight.zRot = -0.6F - flap;
            this.tail.xRot = 0.1F;
            this.legLeft.xRot = 1.0F;
            this.legRight.xRot = 1.0F;
        } else {
            // upright and still, with a slow breath; a small waddle when walking
            float breath = Mth.sin(time * 0.08F) * 0.02F;
            this.body.xRot = 0.08F + breath;
            this.wingLeft.zRot = 0.05F;
            this.wingRight.zRot = -0.05F;
            this.legLeft.xRot = Mth.cos(limbSwing * 0.8F) * 0.8F * limbSwingAmount;
            this.legRight.xRot = -Mth.cos(limbSwing * 0.8F) * 0.8F * limbSwingAmount;
            if (owl.isRoosting()) {
                // fluffed up, head sunk down
                this.head.xRot = 0.15F;
                this.head.y += 0.5F;
            }
        }
    }
}
