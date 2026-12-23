package net.candyperfumeboy.novamterram.entities.custom.fish;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Animation for the generated fish models (see {@link NTFishModels}): the body and head sway, the tail and tail fin beat in a wave
 * (a forked tail beats as a pair), the pectoral fins flap, and everything quickens on land.
 */
@OnlyIn(Dist.CLIENT)
public class NTFishModel extends HierarchicalModel<NTFishEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart tailFin;
    private final ModelPart tailFin2;
    private final ModelPart pecL;
    private final ModelPart pecR;

    public NTFishModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.tail = this.body.getChild("tail");
        this.tailFin = this.tail.getChild("tailfin");
        this.tailFin2 = this.tail.hasChild("tailfin2") ? this.tail.getChild("tailfin2") : null;
        this.pecL = this.body.getChild("pec_l");
        this.pecR = this.body.getChild("pec_r");
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(NTFishEntity fish, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        float speed = fish.isInWater() ? 1.0F : 1.7F;
        float amount = fish.isInWater() ? 1.0F : 1.4F;
        float t = ageInTicks * speed * 0.45F;
        this.body.yRot = -0.08F * amount * Mth.sin(t);
        this.head.yRot = 0.10F * amount * Mth.sin(t);
        this.tail.yRot = -0.30F * amount * Mth.sin(t - 0.6F);
        this.tailFin.yRot = -0.35F * amount * Mth.sin(t - 1.2F);
        if (this.tailFin2 != null) this.tailFin2.yRot = this.tailFin.yRot;
        float flap = 0.25F * Mth.sin(t * 0.8F);
        this.pecL.zRot += flap;
        this.pecR.zRot -= flap;
    }
}
