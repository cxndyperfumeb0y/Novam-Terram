package net.candyperfumeboy.novamterram.entities.custom.dolphin;

import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.level.Level;

/**
 * Update 84: a dolphin calf. Vanilla dolphins have no baby form, so a calf is its own small dolphin that is born when two
 * adults breed (see {@link DolphinBehaviours}), stays close to the adults, and after about ten minutes grows into an adult
 * (a vanilla dolphin, or a pink river dolphin if it was born to river dolphins). Feeding it fish speeds the growing up.
 */
public class DolphinCalfEntity extends Dolphin {
    /** Ticks from birth to adult. */
    public static final int GROW_TICKS = 12000;

    private int growth;
    private boolean river;

    public DolphinCalfEntity(EntityType<? extends DolphinCalfEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean isBaby() {
        return true;
    }

    public void setRiver(boolean river) {
        this.river = river;
    }

    public boolean isRiver() {
        return this.river;
    }

    /** Fish speed it up: each one is worth this many ticks of growing. */
    public void feedGrowth(int ticks) {
        this.growth += ticks;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.isAlive() && ++this.growth >= GROW_TICKS) {
            grow();
        }
    }

    private void grow() {
        Dolphin adult;
        if (this.river) {
            adult = this.convertTo(NTEntities.RIVER_DOLPHIN.get(), true);
        } else {
            adult = this.convertTo(EntityType.DOLPHIN, true);
        }
        if (adult != null) {
            adult.setAirSupply(adult.getMaxAirSupply());
            if (this.level() instanceof net.minecraft.server.level.ServerLevel server) {
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.HEART, adult.getX(), adult.getEyeY() + 0.3D, adult.getZ(), 7, 0.4D, 0.3D, 0.4D, 0.0D);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("NTCalfGrowth", this.growth);
        tag.putBoolean("NTCalfRiver", this.river);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.growth = tag.getInt("NTCalfGrowth");
        this.river = tag.getBoolean("NTCalfRiver");
    }
}
