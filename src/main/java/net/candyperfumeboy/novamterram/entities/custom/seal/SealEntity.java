package net.candyperfumeboy.novamterram.entities.custom.seal;

import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.candyperfumeboy.novamterram.entities.custom.bears.BrownBearEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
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
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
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
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cod;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Salmon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * A seal: swims smoothly (like an axolotl), flop-walks on land, surfaces to breathe, and basks on shores and ice.
 * Pups follow their mother. Three coats: grey, harbor (spotted) and dark. Fish tempt and breed them.
 * Sounds are vanilla placeholders (dolphin and frog) until real ones are added.
 * When one seal is hit the whole colony nearby bolts for the water; seals hunt cod and salmon, haul out together on
 * shores to bask, slide on their bellies over ice and snow, and keep clear of bears. Pups are born white.
 */
public class SealEntity extends Animal {
    /** The tag of the fish this animal hunts (otters override it with a smaller-fish tag). */
    protected net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> preyTag() {
        return SEAL_PREY;
    }

    public static final net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> SEAL_PREY = net.minecraft.tags.TagKey.create(
            net.minecraft.core.registries.Registries.ENTITY_TYPE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("novamterram", "seal_prey"));

    private static final EntityDataAccessor<Integer> DATA_COAT = SynchedEntityData.defineId(SealEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_RESTING = SynchedEntityData.defineId(SealEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SLIDING = SynchedEntityData.defineId(SealEntity.class, EntityDataSerializers.BOOLEAN);

    // client-side eased head angles, used by SealModel
    public float smoothYaw, smoothPitch, animAge;

    private int spookedUntil;
    private Vec3 spookedFrom = Vec3.ZERO;

    public SealEntity(EntityType<? extends SealEntity> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.1F, 0.3F, false);
        this.lookControl = new SmoothSwimmingLookControl(this, 20);
    }

    /** The movement speed attribute while the seal is on land (it is 1.0 in the water). */
    private static final double LAND_SPEED = 0.17D;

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
        this.goalSelector.addGoal(0, new FleeGoal());
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5D));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, PolarBear.class, 12.0F, 1.3D, 1.7D));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, BrownBearEntity.class, 12.0F, 1.3D, 1.7D));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1D, stack -> this.isFood(stack), false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(5, new HuntFishGoal());
        this.goalSelector.addGoal(5, new HaulOutGoal());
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
        builder.define(DATA_SLIDING, false);
    }

    /** 0 grey, 1 harbor (spotted), 2 dark. */
    public int getCoat() { return this.entityData.get(DATA_COAT); }
    public void setCoat(int coat) { this.entityData.set(DATA_COAT, Math.floorMod(coat, 7)); }
    public boolean isResting() { return this.entityData.get(DATA_RESTING); }
    public void setResting(boolean resting) { this.entityData.set(DATA_RESTING, resting); }
    /** True while the seal is belly-sliding over ice or snow. */
    public boolean isSliding() { return this.entityData.get(DATA_SLIDING); }

    /** Sends this seal running from a spot for a while. */
    void spook(Vec3 from, int ticks) {
        this.spookedFrom = from;
        this.spookedUntil = this.tickCount + ticks;
        this.setResting(false);
    }

    boolean isSpooked() {
        return this.tickCount < this.spookedUntil;
    }

    /** The whole colony nearby bolts when one of them is hurt. */
    private void alarmColony(Vec3 from) {
        for (SealEntity other : this.level().getEntitiesOfClass(SealEntity.class, this.getBoundingBox().inflate(24.0D, 8.0D, 24.0D),
                seal -> seal != this && seal.isAlive())) {
            other.spook(from, 140);
        }
    }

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
        // The swimming pace (1.0, like a dolphin) is far too much for a shuffle on land, and clamping the velocity afterwards made it
        // lurch and glide: the land pace is simply a different attribute value, set as the seal enters and leaves the water.
        var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            double want = this.isInWater() ? 1.0D : LAND_SPEED;
            if (speed.getBaseValue() != want) speed.setBaseValue(want);
        }
        // When the air runs low, rise towards the surface
        if (this.isInWater() && this.getAirSupply() < 200) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.03D, 0.0D));
        }
        if (!this.level().isClientSide) {
            // belly slide: on ice and snow a moving seal glides faster, flat on its belly
            BlockState under = this.getBlockStateOn();
            boolean slick = this.onGround() && !this.isInWater() && !this.isResting()
                    && (under.is(BlockTags.ICE) || under.is(Blocks.SNOW_BLOCK) || under.is(Blocks.POWDER_SNOW));
            Vec3 motion = this.getDeltaMovement();
            boolean sliding = slick && motion.horizontalDistanceSqr() > 0.0004D;
            if (sliding && motion.horizontalDistanceSqr() < 0.09D) {
                this.setDeltaMovement(motion.x * 1.08D, motion.y, motion.z * 1.08D);
            }
            if (sliding != this.isSliding()) {
                this.entityData.set(DATA_SLIDING, sliding);
            }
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
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide) {
            Vec3 from = source.getSourcePosition() != null ? source.getSourcePosition() : this.position();
            this.spook(from, 160);
            this.alarmColony(from);
        }
        return hurt;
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
                    && SealEntity.this.getLastHurtByMob() == null && !SealEntity.this.isSpooked()
                    && SealEntity.this.getRandom().nextInt(300) == 0;
        }

        @Override
        public void start() {
            this.timer = 200 + SealEntity.this.getRandom().nextInt(300);
            SealEntity.this.getNavigation().stop();
            SealEntity.this.setResting(true);
        }

        @Override
        public boolean canContinueToUse() {
            return this.timer > 0 && !SealEntity.this.isInWater() && SealEntity.this.getLastHurtByMob() == null
                    && !SealEntity.this.isSpooked();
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

    /** Bolts away from whatever hurt the colony, preferring the open water. */
    private class FleeGoal extends Goal {
        private int repath;

        FleeGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return SealEntity.this.isSpooked();
        }

        @Override
        public boolean canContinueToUse() {
            return SealEntity.this.isSpooked() || !SealEntity.this.getNavigation().isDone();
        }

        @Override
        public void start() {
            this.repath = 0;
            SealEntity.this.setResting(false);
            SealEntity.this.playSound(SoundEvents.DOLPHIN_HURT, 0.8F, 0.7F);
        }

        @Override
        public void tick() {
            if (--this.repath > 0) return;
            this.repath = 15;
            if (SealEntity.this.getNavigation().isDone()) this.runAway();
        }

        @Override
        public void stop() {
            SealEntity.this.getNavigation().stop();
        }

        private void runAway() {
            Vec3 from = SealEntity.this.spookedFrom;
            BlockPos origin = SealEntity.this.blockPosition();
            Vec3 best = null;
            double bestScore = -1.0E9D;
            for (int i = 0; i < 32; i++) {
                BlockPos pos = origin.offset(SealEntity.this.getRandom().nextInt(29) - 14,
                        SealEntity.this.getRandom().nextInt(7) - 3, SealEntity.this.getRandom().nextInt(29) - 14);
                if (!SealEntity.this.level().getFluidState(pos).is(FluidTags.WATER)) continue;
                // far from the danger, not too far to swim, and water beats land
                double score = pos.distToCenterSqr(from.x, from.y, from.z) - 0.3D * pos.distSqr(origin);
                if (score > bestScore) {
                    bestScore = score;
                    best = Vec3.atCenterOf(pos);
                }
            }
            if (best == null) best = DefaultRandomPos.getPosAway(SealEntity.this, 16, 7, from);
            if (best != null) SealEntity.this.getNavigation().moveTo(best.x, best.y, best.z, 1.8D);
        }
    }

    /** Dives after a cod or salmon, and eats it. */
    private class HuntFishGoal extends Goal {
        private AbstractFish prey;
        private int readyAt;
        private int repath;

        HuntFishGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            SealEntity seal = SealEntity.this;
            if (seal.tickCount < this.readyAt || !seal.isInWater() || seal.isBaby() || seal.isResting() || seal.isSpooked()
                    || seal.getAirSupply() < 400 || seal.getRandom().nextInt(40) != 0) {
                return false;
            }
            AbstractFish nearest = null;
            for (AbstractFish fish : seal.level().getEntitiesOfClass(AbstractFish.class, seal.getBoundingBox().inflate(12.0D, 6.0D, 12.0D),
                    f -> f.isAlive() && f.isInWater() && !f.fromBucket() && (f instanceof Cod || f instanceof Salmon || f.getType().is(seal.preyTag())))) {
                if (nearest == null || fish.distanceToSqr(seal) < nearest.distanceToSqr(seal)) nearest = fish;
            }
            this.prey = nearest;
            return nearest != null;
        }

        @Override
        public boolean canContinueToUse() {
            SealEntity seal = SealEntity.this;
            return this.prey != null && this.prey.isAlive() && seal.isInWater() && !seal.isSpooked()
                    && seal.getAirSupply() > 250 && seal.distanceToSqr(this.prey) < 400.0D;
        }

        @Override
        public void start() {
            this.repath = 0;
        }

        @Override
        public void tick() {
            SealEntity seal = SealEntity.this;
            seal.getLookControl().setLookAt(this.prey, 30.0F, 30.0F);
            if (--this.repath <= 0) {
                this.repath = 8;
                seal.getNavigation().moveTo(this.prey, 1.7D);
            }
            if (seal.distanceToSqr(this.prey) < 2.5D) {
                this.prey.hurt(seal.damageSources().mobAttack(seal), 8.0F);
                if (!this.prey.isAlive()) {
                    seal.heal(2.0F);
                    seal.playSound(SoundEvents.DOLPHIN_EAT, 1.0F, 0.9F);
                }
            }
        }

        @Override
        public void stop() {
            this.prey = null;
            this.readyAt = SealEntity.this.tickCount + 1200 + SealEntity.this.getRandom().nextInt(1200);
            SealEntity.this.getNavigation().stop();
        }
    }

    /** Swims to a shore, preferably one with other seals already on it, and lies there for a while. */
    private class HaulOutGoal extends Goal {
        private BlockPos spot;
        private boolean arrived;
        private int rest;
        private int timeout;

        HaulOutGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            SealEntity seal = SealEntity.this;
            if (!seal.isInWater() || seal.isSpooked() || seal.isBaby() || !seal.level().isDay()
                    || seal.getRandom().nextInt(500) != 0) {
                return false;
            }
            this.spot = this.findShore();
            return this.spot != null;
        }

        @Override
        public boolean canContinueToUse() {
            return !SealEntity.this.isSpooked() && SealEntity.this.getLastHurtByMob() == null
                    && this.timeout > 0 && (!this.arrived || this.rest > 0);
        }

        @Override
        public void start() {
            this.arrived = false;
            this.rest = 0;
            this.timeout = 400;
            SealEntity.this.getNavigation().moveTo(this.spot.getX() + 0.5D, this.spot.getY(), this.spot.getZ() + 0.5D, 1.2D);
        }

        @Override
        public void tick() {
            SealEntity seal = SealEntity.this;
            if (this.arrived) {
                this.rest--;
                seal.getNavigation().stop();
                return;
            }
            this.timeout--;
            if (!seal.isInWater() && seal.onGround() && seal.distanceToSqr(this.spot.getX() + 0.5D, this.spot.getY(), this.spot.getZ() + 0.5D) < 6.0D) {
                this.arrived = true;
                this.rest = 400 + seal.getRandom().nextInt(600);
                seal.getNavigation().stop();
                seal.setResting(true);
            } else if (seal.getNavigation().isDone()) {
                seal.getNavigation().moveTo(this.spot.getX() + 0.5D, this.spot.getY(), this.spot.getZ() + 0.5D, 1.2D);
            }
        }

        @Override
        public void stop() {
            SealEntity.this.setResting(false);
            this.spot = null;
        }

        private BlockPos findShore() {
            SealEntity seal = SealEntity.this;
            BlockPos origin = seal.blockPosition();
            BlockPos best = null;
            double bestScore = -1.0D;
            for (int i = 0; i < 30; i++) {
                BlockPos pos = origin.offset(seal.getRandom().nextInt(25) - 12, seal.getRandom().nextInt(7) - 3, seal.getRandom().nextInt(25) - 12);
                BlockPos floor = pos.below();
                if (!seal.level().getBlockState(pos).isAir() || !seal.level().getFluidState(pos).isEmpty()) continue;
                if (!seal.level().getBlockState(floor).isFaceSturdy(seal.level(), floor, Direction.UP)) continue;
                boolean shore = false;
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    for (int k = 1; k <= 3 && !shore; k++) {
                        BlockPos side = pos.relative(dir, k);
                        shore = seal.level().getFluidState(side).is(FluidTags.WATER) || seal.level().getFluidState(side.below()).is(FluidTags.WATER);
                    }
                }
                if (!shore) continue;
                int colony = seal.level().getEntitiesOfClass(SealEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(5.0D),
                        other -> other != seal && other.isAlive()).size();
                double score = 1.0D + colony * 3.0D - 0.05D * pos.distSqr(origin);
                if (score > bestScore) {
                    bestScore = score;
                    best = pos;
                }
            }
            return best;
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
