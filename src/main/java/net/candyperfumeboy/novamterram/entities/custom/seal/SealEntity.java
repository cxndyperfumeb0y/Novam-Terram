package net.candyperfumeboy.novamterram.entities.custom.seal;

import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * A seal: swims smoothly (like an axolotl), flop-walks on land, surfaces to breathe, and basks on shores and ice.
 * Pups follow their mother. Three coats: grey, harbor (spotted) and dark. Fish tempt and breed them.
 * Sounds are vanilla placeholders (dolphin and frog) until real ones are added.
 */
public class SealEntity extends Animal {
    private static final EntityDataAccessor<Integer> DATA_COAT = SynchedEntityData.defineId(SealEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_RESTING = SynchedEntityData.defineId(SealEntity.class, EntityDataSerializers.BOOLEAN);

    public SealEntity(EntityType<? extends SealEntity> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.1F, 0.3F, false);
        this.lookControl = new SmoothSwimmingLookControl(this, 20);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5D));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1D, stack -> this.isFood(stack), false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(5, new BaskGoal());
        this.goalSelector.addGoal(6, new SwimAboutGoal());
        this.goalSelector.addGoal(7, new WaddleAboutGoal());
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    /* --- DATA --- */
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_COAT, 0);
        builder.define(DATA_RESTING, false);
    }

    /** 0 grey, 1 harbor (spotted), 2 dark. */
    public int getCoat() { return this.entityData.get(DATA_COAT); }
    public void setCoat(int coat) { this.entityData.set(DATA_COAT, Math.floorMod(coat, 7)); }
    public boolean isResting() { return this.entityData.get(DATA_RESTING); }
    public void setResting(boolean resting) { this.entityData.set(DATA_RESTING, resting); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Coat", this.getCoat());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setCoat(tag.getInt("Coat"));
    }

    /* --- BREATHING AND MOVEMENT --- */
    @Override
    public int getMaxAirSupply() {
        return 900;   // seals dive for 45 seconds
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // When the air runs low, rise towards the surface
        if (this.isInWater() && this.getAirSupply() < 200) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.03D, 0.0D));
        }
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isControlledByLocalInstance() && this.isInWater()) {
            this.moveRelative(this.getSpeed(), travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
        } else {
            super.travel(travelVector);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        this.setResting(false);
        return super.hurt(source, amount);
    }

    /* --- FOOD, BREEDING, SPAWNING --- */
    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ItemTags.FISHES);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        SealEntity pup = NTEntities.SEAL.get().create(level);
        if (pup != null) {
            pup.setCoat(partner instanceof SealEntity other && this.random.nextBoolean() ? other.getCoat() : this.getCoat());
        }
        return pup;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
                                        @Nullable SpawnGroupData data) {
        if (spawnType != MobSpawnType.BREEDING) {
            int roll = this.random.nextInt(100);
            this.setCoat(roll < 30 ? 0 : roll < 55 ? 1 : roll < 65 ? 2 : roll < 77 ? 3 : roll < 85 ? 4 : roll < 93 ? 5 : 6);
        }
        if (data == null) {
            data = new AgeableMob.AgeableMobGroupData(0.2F);   // one in five wild groups has a pup
        }
        return super.finalizeSpawn(level, difficulty, spawnType, data);
    }

    /* --- SOUNDS (vanilla placeholders) --- */
    @Override
    protected SoundEvent getAmbientSound() {
        return this.isInWater() ? SoundEvents.DOLPHIN_AMBIENT_WATER : SoundEvents.DOLPHIN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.DOLPHIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.DOLPHIN_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.FROG_STEP, 0.15F, 0.8F);
    }

    /* --- GOALS --- */

    /** Lie still on a shore for a while. */
    private class BaskGoal extends Goal {
        private int timer;

        BaskGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return !SealEntity.this.isInWater() && SealEntity.this.onGround() && !SealEntity.this.isBaby()
                    && SealEntity.this.getLastHurtByMob() == null && SealEntity.this.getRandom().nextInt(300) == 0;
        }

        @Override
        public void start() {
            this.timer = 200 + SealEntity.this.getRandom().nextInt(300);
            SealEntity.this.getNavigation().stop();
            SealEntity.this.setResting(true);
        }

        @Override
        public boolean canContinueToUse() {
            return this.timer > 0 && !SealEntity.this.isInWater() && SealEntity.this.getLastHurtByMob() == null;
        }

        @Override
        public void tick() {
            this.timer--;
            SealEntity.this.getNavigation().stop();
        }

        @Override
        public void stop() {
            SealEntity.this.setResting(false);
        }
    }

    /** Wander through the water. */
    private class SwimAboutGoal extends RandomSwimmingGoal {
        SwimAboutGoal() {
            super(SealEntity.this, 1.0D, 10);
        }

        @Override
        public boolean canUse() {
            return SealEntity.this.isInWater() && super.canUse();
        }
    }

    /** Wander on land. */
    private class WaddleAboutGoal extends WaterAvoidingRandomStrollGoal {
        WaddleAboutGoal() {
            super(SealEntity.this, 0.9D);
        }

        @Override
        public boolean canUse() {
            return !SealEntity.this.isInWater() && !SealEntity.this.isResting() && super.canUse();
        }
    }
}
