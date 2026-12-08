package net.candyperfumeboy.novamterram.entities.custom.bears;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.PathType;

public abstract class AbstractNTBear extends Animal {
    // Synced Data
    private static final EntityDataAccessor<Boolean> IS_STANDING = SynchedEntityData.defineId(AbstractNTBear.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SLEEPING = SynchedEntityData.defineId(AbstractNTBear.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_TRUST = SynchedEntityData.defineId(AbstractNTBear.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_DANCING = SynchedEntityData.defineId(AbstractNTBear.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_DIVING = SynchedEntityData.defineId(AbstractNTBear.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_CLIMBING = SynchedEntityData.defineId(AbstractNTBear.class, EntityDataSerializers.BOOLEAN);

    // Animation Scales
    private float clientSideStandAnimationO;
    private float clientSideStandAnimation;

    // Logic Timers

    protected AbstractNTBear(EntityType<? extends Animal> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_STANDING, false);
        builder.define(DATA_SLEEPING, false);
        builder.define(DATA_TRUST, 0);
        builder.define(DATA_DANCING, false);
        builder.define(DATA_DIVING, false);
        builder.define(DATA_CLIMBING, false);
    }

    /* --- GETTERS & SETTERS --- */
    public boolean isStanding() { return this.entityData.get(IS_STANDING); }
    public void setStanding(boolean standing) { this.entityData.set(IS_STANDING, standing); }

    public boolean isSleepyTime() { return this.entityData.get(DATA_SLEEPING); }
    public void setSleepyTime(boolean s) { this.entityData.set(DATA_SLEEPING, s); }

    public int getTrustLevel() { return this.entityData.get(DATA_TRUST); }
    public void setTrustLevel(int level) { this.entityData.set(DATA_TRUST, Mth.clamp(level, 0, 100)); }

    public boolean isDancing() { return this.entityData.get(DATA_DANCING); }
    public void setDancing(boolean dancing) { this.entityData.set(DATA_DANCING, dancing); }

    public boolean isDiving() { return this.entityData.get(DATA_DIVING); }
    public void setDiving(boolean diving) { this.entityData.set(DATA_DIVING, diving); }

    public boolean isClimbing() { return this.entityData.get(DATA_CLIMBING); }
    public void setClimbing(boolean climbing) { this.entityData.set(DATA_CLIMBING, climbing); }

    /* --- CORE LOGIC --- */
    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide) {
            float oldAnimation = this.clientSideStandAnimation;
            this.clientSideStandAnimationO = oldAnimation;
            this.clientSideStandAnimation = Mth.clamp(this.clientSideStandAnimation + (this.isStanding() ? 1.0F : -1.0F), 0.0F, 6.0F);
        }

        // Only bears that can dance look for music, every two seconds.
        if (!this.level().isClientSide && this.canDance() && this.tickCount % 40 == 0) {
            this.setDancing(this.isMusicNearby());
        }
    }

    protected boolean canDance() { return false; }

    // True while a jukebox within 3 blocks is actually playing (a finished or stopped disc does not count).
    private boolean isMusicNearby() {
        BlockPos pos = this.blockPosition();
        for (BlockPos check : BlockPos.betweenClosed(pos.offset(-3, -1, -3), pos.offset(3, 1, 3))) {
            if (this.level().getBlockState(check).is(Blocks.JUKEBOX)
                    && this.level().getBlockEntity(check) instanceof net.minecraft.world.level.block.entity.JukeboxBlockEntity jukebox
                    && jukebox.getSongPlayer().isPlaying()) {
                return true;
            }
        }
        return false;
    }

    public float getStandingAnimationScale(float partialTicks) {
        return Mth.lerp(partialTicks, this.clientSideStandAnimationO, this.clientSideStandAnimation) / 6.0F;
    }

    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction moveFunction) {
        super.positionRider(rider, moveFunction);
        if (this.hasPassenger(rider)) {
            float vOffset = this.isStanding() ? 1.4F : 0.45F;
            float bOffset = this.isStanding() ? 0.2F : 0.5F;
            float radian = this.yBodyRot * ((float)Math.PI / 180F);
            moveFunction.accept(rider, this.getX() + (bOffset * Mth.sin(radian)), this.getY() + vOffset, this.getZ() + (-bOffset * Mth.cos(radian)));
        }
    }

    @Override
    protected float getWaterSlowDown() { return 0.98F; }

    @Override
    public void addAdditionalSaveData(CompoundTag c) {
        super.addAdditionalSaveData(c);
        c.putInt("TrustLevel", this.getTrustLevel());
    }

    // Sleeping, diving and climbing are temporary, so they are not saved.
    @Override
    public void readAdditionalSaveData(CompoundTag c) {
        super.readAdditionalSaveData(c);
        this.setTrustLevel(c.getInt("TrustLevel"));
    }
}
