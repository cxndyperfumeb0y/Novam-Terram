package net.candyperfumeboy.novamterram.entities.custom.bears;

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

@OnlyIn(Dist.CLIENT)
public class NTBearModel<T extends AbstractNTBear> extends HierarchicalModel<T> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;

    public NTBearModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
    }

    /** The plain bear (the spectacled bear). */
    public static LayerDefinition createBodyLayer() { return build(false, false); }

    /** The brown bear: no hump any more (removed in update 64); it is told apart by its size and colour. */
    public static LayerDefinition createBrownBodyLayer() { return build(false, false); }

    /** The sun bear: the plain bear shape; it is told apart by its small size, tan muzzle and golden chest crescent. */
    public static LayerDefinition createSunBodyLayer() { return build(false, false); }

    /** The saddle: only the torso, puffed out a little so it sits over the fur (drawn with entity/bear/spectacled_saddle.png). */
    public static LayerDefinition createSaddleLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        net.minecraft.client.model.geom.builders.CubeDeformation fat = new net.minecraft.client.model.geom.builders.CubeDeformation(0.45F);
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 10.0F, -16.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-5.0F, -13.0F, -7.0F, 14.0F, 14.0F, 11.0F, fat)
                        .texOffs(39, 0).addBox(-4.0F, -25.0F, -7.0F, 12.0F, 12.0F, 10.0F, fat),
                PartPose.offsetAndRotation(-2.0F, 9.0F, 12.0F, (float)(Math.PI / 2), 0.0F, 0.0F));
        root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create(), PartPose.offset(-4.5F, 14.0F, 6.0F));
        root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create(), PartPose.offset(4.5F, 14.0F, 6.0F));
        root.addOrReplaceChild("right_front_leg", CubeListBuilder.create(), PartPose.offset(-3.5F, 14.0F, -8.0F));
        root.addOrReplaceChild("left_front_leg", CubeListBuilder.create(), PartPose.offset(3.5F, 14.0F, -8.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static LayerDefinition build(boolean hump, boolean tongue) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        CubeListBuilder headCubes = CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -3.0F, -3.0F, 7.0F, 7.0F, 7.0F)
                        .texOffs(0, 44).addBox("mouth", -2.5F, 1.0F, -6.0F, 5.0F, 3.0F, 3.0F)
                        .texOffs(26, 0).addBox("right_ear", -4.5F, -4.0F, -1.0F, 2.0F, 2.0F, 1.0F)
                        .texOffs(26, 0).mirror().addBox("left_ear", 2.5F, -4.0F, -1.0F, 2.0F, 2.0F, 1.0F);
        if (tongue) {
            headCubes = headCubes.texOffs(0, 51).addBox("tongue", -1.0F, 2.6F, -8.0F, 2.0F, 1.0F, 3.0F);
        }
        root.addOrReplaceChild("head", headCubes, PartPose.offset(0.0F, 10.0F, -16.0F));

        CubeListBuilder bodyCubes = CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-5.0F, -13.0F, -7.0F, 14.0F, 14.0F, 11.0F)
                        .texOffs(39, 0).addBox(-4.0F, -25.0F, -7.0F, 12.0F, 12.0F, 10.0F);
        if (hump) {
            bodyCubes = bodyCubes.texOffs(0, 51).addBox("hump", 0.0F, -23.0F, 3.0F, 4.0F, 5.0F, 2.0F);
        }
        root.addOrReplaceChild("body", bodyCubes,
                // Add the rotation directly to the PartPose here
                PartPose.offsetAndRotation(-2.0F, 9.0F, 12.0F, (float)(Math.PI / 2), 0.0F, 0.0F));

        CubeListBuilder hindLegs = CubeListBuilder.create().texOffs(50, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 8.0F);
        root.addOrReplaceChild("right_hind_leg", hindLegs, PartPose.offset(-4.5F, 14.0F, 6.0F));
        root.addOrReplaceChild("left_hind_leg", hindLegs, PartPose.offset(4.5F, 14.0F, 6.0F));

        CubeListBuilder frontLegs = CubeListBuilder.create().texOffs(50, 40).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 6.0F);
        root.addOrReplaceChild("right_front_leg", frontLegs, PartPose.offset(-3.5F, 14.0F, -8.0F));
        root.addOrReplaceChild("left_front_leg", frontLegs, PartPose.offset(3.5F, 14.0F, -8.0F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // 1. Reset parts to bind pose
        this.root().getAllParts().forEach(ModelPart::resetPose);

        // 2. Set default "Quadruped" body orientation (usually PI/2 for Minecraft animals)
        this.body.xRot = (float) (Math.PI / 2);

        // 3. Head tracking
        this.head.xRot = headPitch * ((float)Math.PI / 180F);
        this.head.yRot = netHeadYaw * ((float)Math.PI / 180F);

        // 4. Sleeping replaces everything else
        if (entity.isSleepyTime()) {
            this.applySleepingPose(ageInTicks);
            return;
        }

        // 5. Walking (additive to the default pose)
        float step = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        float otherStep = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        this.rightHindLeg.xRot = step;
        this.leftHindLeg.xRot = otherStep;
        this.rightFrontLeg.xRot = otherStep;
        this.leftFrontLeg.xRot = step;

        // 6. Rearing up. ageInTicks minus tickCount is the partial tick, which keeps it smooth.
        float stand = entity.getStandingAnimationScale(ageInTicks - entity.tickCount);
        if (stand > 0.0F) {
            this.applyStandingPose(stand);
        }
    }

    // The torso swings up around the hips, so it stays on the hind legs, and the
    // front legs and head move up with it. "amount" goes from 0 (on all fours) to 1.
    private void applyStandingPose(float amount) {
        this.body.xRot = (float) (Math.PI / 2) - amount * (float) Math.toRadians(65.0D);
        this.body.y = Mth.lerp(amount, 9.0F, 13.5F);
        this.body.z = Mth.lerp(amount, 12.0F, 7.0F);

        this.head.y = Mth.lerp(amount, 10.0F, -10.0F);
        this.head.z = Mth.lerp(amount, -16.0F, -8.0F);

        // Front legs become arms hanging from the shoulders
        for (ModelPart arm : new ModelPart[] {this.rightFrontLeg, this.leftFrontLeg}) {
            arm.x = Math.signum(arm.x) * Mth.lerp(amount, 3.5F, 6.0F);
            arm.y = Mth.lerp(amount, 14.0F, -2.0F);
            arm.z = Mth.lerp(amount, -8.0F, -6.0F);
            arm.xRot = Mth.lerp(amount, arm.xRot, -0.5F);
        }

        // Hind legs stay planted
        for (ModelPart leg : new ModelPart[] {this.rightHindLeg, this.leftHindLeg}) {
            leg.z = Mth.lerp(amount, 6.0F, 4.0F);
            leg.xRot *= 1.0F - amount;
        }
    }

    // Lying on its belly with its chin on its front paws, hind legs along its sides,
    // breathing slowly. Model units are pixels and y points down (24 is the ground).
    private void applySleepingPose(float ageInTicks) {
        float breath = Mth.sin(ageInTicks * 0.06F) * 0.25F;
        this.body.y = 17.0F - breath;

        this.head.y = 13.9F - breath;
        this.head.z = -16.0F;
        this.head.xRot = 0.0F;
        this.head.yRot = 0.15F;

        float flat = -(float) (Math.PI / 2);
        this.lie(this.rightHindLeg, -8.8F, 18.0F, 9.0F, flat);
        this.lie(this.leftHindLeg, 8.8F, 18.0F, 9.0F, flat);
        this.lie(this.rightFrontLeg, -4.6F, 20.0F, -10.0F, flat);
        this.lie(this.leftFrontLeg, 4.6F, 20.0F, -10.0F, flat);
    }

    private void lie(ModelPart leg, float x, float y, float z, float xRot) {
        leg.setPos(x, y, z);
        leg.xRot = xRot;
    }

    @Override
    public ModelPart root() { return this.root; }
}