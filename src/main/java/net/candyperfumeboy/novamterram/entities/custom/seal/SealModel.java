package net.candyperfumeboy.novamterram.entities.custom.seal;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * A seal: a tapered torso lying low to the ground, a round head with a short muzzle and no ears, two front flippers and
 * two hind flippers trailing behind. Texture sheet 64x64 (see tools in the repo's texture scripts).
 */
@OnlyIn(Dist.CLIENT)
public class SealModel extends HierarchicalModel<SealEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart rump;
    private final ModelPart head;
    private final ModelPart frontLeft;
    private final ModelPart frontRight;
    private final ModelPart hindLeft;
    private final ModelPart hindRight;

    public SealModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.rump = root.getChild("rump");
        this.head = root.getChild("head");
        this.frontLeft = root.getChild("front_left");
        this.frontRight = root.getChild("front_right");
        this.hindLeft = root.getChild("hind_left");
        this.hindRight = root.getChild("hind_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -3.5F, -7.0F, 8.0F, 7.0F, 11.0F),
                PartPose.offset(0.0F, 20.5F, 0.0F));
        root.addOrReplaceChild("rump", CubeListBuilder.create().texOffs(0, 18).addBox(-3.0F, -2.5F, 0.0F, 6.0F, 5.0F, 7.0F),
                PartPose.offset(0.0F, 21.0F, 4.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 30).addBox(-3.0F, -2.5F, -5.0F, 6.0F, 5.0F, 5.0F)
                        .texOffs(24, 30).addBox(-1.5F, 0.0F, -7.0F, 3.0F, 2.0F, 2.0F)
                        // whisker bar across the muzzle (a flat plane, texture row y=50)
                        .texOffs(0, 50).addBox(-3.5F, 0.6F, -6.4F, 7.0F, 1.0F, 0.0F),
                PartPose.offset(0.0F, 19.5F, -7.0F));
        root.addOrReplaceChild("front_left", CubeListBuilder.create().texOffs(0, 40).addBox(0.0F, -0.5F, -1.5F, 5.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(4.0F, 22.5F, -4.0F, 0.0F, 0.0F, 0.45F));
        root.addOrReplaceChild("front_right", CubeListBuilder.create().texOffs(0, 40).mirror().addBox(-5.0F, -0.5F, -1.5F, 5.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(-4.0F, 22.5F, -4.0F, 0.0F, 0.0F, -0.45F));
        root.addOrReplaceChild("hind_left", CubeListBuilder.create().texOffs(18, 40).addBox(0.0F, -0.5F, 0.0F, 4.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(0.5F, 22.0F, 10.5F, 0.0F, 0.3F, 0.0F));
        root.addOrReplaceChild("hind_right", CubeListBuilder.create().texOffs(18, 40).mirror().addBox(-4.0F, -0.5F, 0.0F, 4.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(-0.5F, 22.0F, 10.5F, 0.0F, -0.3F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(SealEntity seal, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        float rad = (float) Math.PI / 180.0F;
        // Ease the head toward where the seal looks instead of snapping to it every frame (swimming keeps changing the
        // body pitch, which made the head twitch). The eased values live on the seal, since one model draws every seal.
        float dt = Mth.clamp(ageInTicks - seal.animAge, 0.0F, 4.0F);
        seal.animAge = ageInTicks;
        float ease = 1.0F - (float) Math.exp(-dt * 0.3F);
        float targetYaw = Mth.clamp(netHeadYaw, -40.0F, 40.0F);
        float targetPitch = Mth.clamp(headPitch, -25.0F, 25.0F) * 0.7F;
        seal.smoothYaw += (targetYaw - seal.smoothYaw) * ease;
        seal.smoothPitch += (targetPitch - seal.smoothPitch) * ease;
        this.head.yRot = seal.smoothYaw * rad;
        this.head.xRot = seal.smoothPitch * rad;

        if (seal.isResting()) {
            // basking: head up, front flippers spread out flat
            this.head.xRot -= 0.5F;
            this.head.y -= 0.5F;
            this.frontLeft.zRot = 0.1F;
            this.frontRight.zRot = -0.1F;
            return;
        }
        float amount = Math.min(1.0F, limbSwingAmount * 2.0F);
        if (seal.isSliding()) {
            // belly slide on ice and snow: flat out, head up, flippers swept back
            this.head.xRot -= 0.35F;
            this.frontLeft.zRot = 1.1F;
            this.frontRight.zRot = -1.1F;
            this.frontLeft.yRot = 0.6F;
            this.frontRight.yRot = -0.6F;
            this.hindLeft.yRot += 0.2F;
            this.hindRight.yRot -= 0.2F;
            return;
        }
        if (seal.isInWater()) {
            // swimming: the hind flippers sweep together, the front flippers trail
            float sweep = Mth.cos(limbSwing * 0.5F) * 0.5F * amount;
            this.hindLeft.yRot += sweep;
            this.hindRight.yRot += sweep;
            this.rump.yRot = sweep * 0.4F;
            this.frontLeft.zRot = 0.9F;
            this.frontRight.zRot = -0.9F;
        } else {
            // waddling: a soft, rolling hop forward on the front flippers
            float phase = limbSwing * 0.55F;
            float hop = Mth.sin(phase) * Mth.sin(phase) * 1.0F * amount;
            this.body.y -= hop;
            this.head.y -= hop * 1.1F;
            this.head.xRot -= Mth.sin(phase) * 0.08F * amount;
            this.rump.y -= hop * 0.5F;
            this.rump.yRot = Mth.sin(phase) * 0.12F * amount;
            this.body.zRot = Mth.sin(phase) * 0.06F * amount;
            this.frontLeft.xRot = Mth.cos(phase) * 0.8F * amount;
            this.frontRight.xRot = -Mth.cos(phase) * 0.8F * amount;
            this.hindLeft.yRot += Mth.sin(phase) * 0.15F * amount;
            this.hindRight.yRot += Mth.sin(phase) * 0.15F * amount;
        }
    }
}
