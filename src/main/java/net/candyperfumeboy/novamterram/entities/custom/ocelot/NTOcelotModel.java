package net.candyperfumeboy.novamterram.entities.custom.ocelot;

import net.candyperfumeboy.novamterram.util.IOcelotMixin;
import net.minecraft.client.model.OcelotModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Ocelot;

/** The vanilla ocelot model plus a sitting pose (the same one vanilla cats use). */
public class NTOcelotModel extends OcelotModel<Ocelot> {

    public NTOcelotModel(ModelPart root) {
        super(root);
    }

    public ModelPart headPart() {
        return this.head;
    }

    @Override
    public void prepareMobModel(Ocelot ocelot, float limbSwing, float limbSwingAmount, float partialTick) {
        // Vanilla resets every part position first, so nothing needs undoing on standing up
        super.prepareMobModel(ocelot, limbSwing, limbSwingAmount, partialTick);
        if (!((IOcelotMixin) ocelot).novamterram$isSitting() && ((IOcelotMixin) ocelot).novamterram$getPose() == 0) return;

        this.body.xRot = (float) Math.PI / 4F;
        this.body.y -= 4.0F;
        this.body.z += 5.0F;
        this.head.y -= 3.3F;
        this.head.z += 1.0F;

        this.tail1.y += 8.0F;
        this.tail1.z -= 2.0F;
        this.tail2.y += 2.0F;
        this.tail2.z -= 0.8F;
        this.tail1.xRot = 1.7278761F;
        this.tail2.xRot = 2.670354F;

        this.leftFrontLeg.xRot = this.rightFrontLeg.xRot = -0.15707964F;
        this.leftFrontLeg.y = this.rightFrontLeg.y = 16.1F;
        this.leftFrontLeg.z = this.rightFrontLeg.z = -7.0F;

        this.leftHindLeg.xRot = this.rightHindLeg.xRot = (float) -Math.PI / 2F;
        this.leftHindLeg.y = this.rightHindLeg.y = 21.0F;
        this.leftHindLeg.z = this.rightHindLeg.z = 1.0F;

        this.state = SITTING_STATE; // tells setupAnim not to animate the legs
    }

    /**
     * Small things that make the cat look alive: the tail sways when it stands still, a grooming cat nods and licks a
     * raised paw, and a resting cat puts its head down with its tail wrapped round it.
     */
    @Override
    public void setupAnim(Ocelot ocelot, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(ocelot, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        int pose = ((IOcelotMixin) ocelot).novamterram$getPose();
        if (pose == 2) {
            this.head.xRot = 0.6F;
            swayTail(0.7F, 0.4F);
        } else if (pose == 1) {
            float lick = Mth.sin(ageInTicks * 0.45F);
            this.head.xRot = 0.45F + lick * 0.3F;
            this.head.yRot = 0.35F;
            this.leftFrontLeg.xRot = -1.0F + lick * 0.2F;
        } else if (limbSwingAmount < 0.05F) {
            swayTail(Mth.sin(ageInTicks * 0.07F) * 0.22F, Mth.sin(ageInTicks * 0.07F - 0.9F) * 0.25F);
        }
    }

    /**
     * Swings the tail sideways as ONE piece. In the vanilla model the two tail parts are separate, each with its own
     * pivot, so turning them independently pulls them apart. Here the second part is moved round the first one's
     * pivot by the same angle, then bent a little further ({@code bend}), so the tail curves instead of breaking.
     */
    private void swayTail(float yaw, float bend) {
        float reach = this.tail2.z - this.tail1.z;   // how far behind the first part the second one hangs
        this.tail1.yRot = yaw;
        this.tail2.yRot = yaw + bend;
        this.tail2.x = this.tail1.x + reach * Mth.sin(yaw);
        this.tail2.z = this.tail1.z + reach * Mth.cos(yaw);
    }
}
