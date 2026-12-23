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

    // How far each cat is into sitting / grooming / resting, so poses ease in and out instead of snapping.
    // [sit, groom, rest, last ageInTicks]
    private final java.util.Map<Ocelot, float[]> blends = new java.util.WeakHashMap<>();

    private ModelPart[] parts() {
        return new ModelPart[] {this.body, this.head, this.tail1, this.tail2,
                this.leftFrontLeg, this.rightFrontLeg, this.leftHindLeg, this.rightHindLeg};
    }

    private static float[] capture(ModelPart[] parts) {
        float[] out = new float[parts.length * 6];
        for (int i = 0; i < parts.length; i++) {
            ModelPart p = parts[i];
            out[i * 6] = p.x; out[i * 6 + 1] = p.y; out[i * 6 + 2] = p.z;
            out[i * 6 + 3] = p.xRot; out[i * 6 + 4] = p.yRot; out[i * 6 + 5] = p.zRot;
        }
        return out;
    }

    private static void applyBlend(ModelPart[] parts, float[] from, float[] to, float t) {
        for (int i = 0; i < parts.length; i++) {
            ModelPart p = parts[i];
            p.x = Mth.lerp(t, from[i * 6], to[i * 6]);
            p.y = Mth.lerp(t, from[i * 6 + 1], to[i * 6 + 1]);
            p.z = Mth.lerp(t, from[i * 6 + 2], to[i * 6 + 2]);
            p.xRot = Mth.lerp(t, from[i * 6 + 3], to[i * 6 + 3]);
            p.yRot = Mth.lerp(t, from[i * 6 + 4], to[i * 6 + 4]);
            p.zRot = Mth.lerp(t, from[i * 6 + 5], to[i * 6 + 5]);
        }
    }

    private static float approach(float value, float target, float step) {
        return value < target ? Math.min(value + step, target) : Math.max(value - step, target);
    }

    private static float ease(float t) { return t * t * (3.0F - 2.0F * t); }

    /**
     * Small things that make the cat look alive: the tail always sways (less while it is moving, and it swings a little
     * with the stride), a grooming cat nods and licks a raised paw, and a resting cat puts its head down with its tail
     * wrapped round it. Every pose is blended in and out over about eight ticks.
     */
    @Override
    public void setupAnim(Ocelot ocelot, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(ocelot, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        IOcelotMixin cat = (IOcelotMixin) ocelot;
        int pose = cat.novamterram$getPose();
        float sitTarget = (cat.novamterram$isSitting() || pose != 0) ? 1.0F : 0.0F;
        float[] b = this.blends.computeIfAbsent(ocelot, o -> new float[] {sitTarget, pose == 1 ? 1.0F : 0.0F, pose == 2 ? 1.0F : 0.0F, ageInTicks});
        float step = Mth.clamp(ageInTicks - b[3], 0.0F, 4.0F) * 0.12F;
        b[3] = ageInTicks;
        b[0] = approach(b[0], sitTarget, step);
        b[1] = approach(b[1], pose == 1 ? 1.0F : 0.0F, step);
        b[2] = approach(b[2], pose == 2 ? 1.0F : 0.0F, step);

        // Standing: the tail waves slowly, and keeps time with the legs while the cat walks
        float moving = Mth.clamp(limbSwingAmount * 3.0F, 0.0F, 1.0F);
        float idle = ageInTicks * 0.07F;
        float calm = 1.0F - 0.6F * moving;
        float stride = Mth.cos(limbSwing * 0.6662F) * 0.12F * limbSwingAmount;
        swayTail(Mth.sin(idle) * 0.22F * calm + stride, Mth.sin(idle - 0.9F) * 0.25F * calm + stride * 0.6F);

        float sit = ease(b[0]);
        if (sit <= 0.001F) return;
        ModelPart[] parts = parts();
        float[] standing = capture(parts);

        // The sitting layout (the same one vanilla cats use)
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
        this.leftFrontLeg.yRot = this.rightFrontLeg.yRot = this.leftHindLeg.yRot = this.rightHindLeg.yRot = 0.0F;
        this.leftFrontLeg.zRot = this.rightFrontLeg.zRot = this.leftHindLeg.zRot = this.rightHindLeg.zRot = 0.0F;

        float rest = ease(b[2]);
        swayTail(Mth.lerp(rest, Mth.sin(idle) * 0.12F, 0.7F), Mth.lerp(rest, Mth.sin(idle - 0.9F) * 0.15F, 0.4F));
        float[] seated = capture(parts);
        applyBlend(parts, standing, seated, sit);

        // Grooming and resting: head and paw on top of the sitting pose, blended in by the same amounts
        float groom = ease(b[1]);
        if (groom > 0.001F) {
            float lick = Mth.sin(ageInTicks * 0.45F);
            this.head.xRot = Mth.lerp(groom, this.head.xRot, 0.45F + lick * 0.3F);
            this.head.yRot = Mth.lerp(groom, this.head.yRot, 0.35F);
            this.leftFrontLeg.xRot = Mth.lerp(groom, this.leftFrontLeg.xRot, -1.0F + lick * 0.2F);
        }
        if (rest > 0.001F) {
            this.head.xRot = Mth.lerp(rest, this.head.xRot, 0.6F);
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
