package net.candyperfumeboy.novamterram.entities.custom.bears;

import net.candyperfumeboy.novamterram.block.custom.BananaHangingBlock;
import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.UUID;

/**
 * The sun bear: the small, shy bear of the jungles. It shares everything in {@link AbstractNTBear} (standing, sleeping,
 * the model and its poses, cub scavenging) and adds jungle habits of its own:
 * <ul>
 *   <li>it licks honey out of bee nests, a little at a time, and leaves the hive standing;</li>
 *   <li>it picks ripe wild fruit: cocoa pods, banana bunches, berry bushes and our tropical fruit plants;</li>
 *   <li>it tears open fallen logs to get at the insects inside;</li>
 *   <li>it is mostly active at night and naps through the day at the foot of a tree;</li>
 *   <li>it climbs trunks (it is a very good climber) and ignores most of the fall.</li>
 * </ul>
 */
public class SunBearEntity extends AbstractNTBear implements NeutralMob {
    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(SunBearEntity.class, EntityDataSerializers.INT);
    private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
    private static final Ingredient SCAVENGE_FOODS = Ingredient.of(Items.HONEYCOMB, Items.SWEET_BERRIES, Items.COCOA_BEANS);

    private int remainingPersistentAngerTime;
    @Nullable private UUID persistentAngerTarget;
    private int climbEnergy = 1000;
    private long nextSip;
    private long nextFruit;
    private long nextDig;

    public SunBearEntity(EntityType<? extends SunBearEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, 0);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 18.0D)
                .add(Attributes.STEP_HEIGHT, 1.2D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SunBearPanicGoal());
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(3, new BabyScavengerGoal(this, SCAVENGE_FOODS::test));
        this.goalSelector.addGoal(4, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new net.minecraft.world.entity.ai.goal.FollowParentGoal(this, 1.25D));
        this.goalSelector.addGoal(5, new TemptGoal(this, 1.1D, this::isFood, false));
        this.goalSelector.addGoal(6, new SipHoneyGoal(this));
        this.goalSelector.addGoal(7, new PickFruitGoal(this));
        this.goalSelector.addGoal(8, new TrunkNapGoal(this));
        this.goalSelector.addGoal(9, new TearLogGoal(this));
        this.goalSelector.addGoal(11, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(12, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new ResetUniversalAngerTargetGoal<>(this, false));
    }

    // ---------------------------------------------------------------- cubs on the back

    private int cubRideCooldown;

    /** Cubs ride on a grown bear's back for a while, then climb off (always once grown, or when the mother takes to the water). */
    private void cubRiding() {
        if (this.getVehicle() instanceof SunBearEntity mother
                && (!this.isBaby() || mother.isInWater() || this.getRandom().nextInt(600) == 0)) {
            this.stopRiding();
            this.cubRideCooldown = 1200;
        }
        if (this.cubRideCooldown > 0) this.cubRideCooldown--;
        if (this.isBaby() && !this.isPassenger() && this.cubRideCooldown == 0 && this.getTarget() == null
                && this.tickCount % 20 == 0 && this.getRandom().nextInt(25) == 0) {
            for (SunBearEntity parent : this.level().getEntitiesOfClass(SunBearEntity.class, this.getBoundingBox().inflate(4.0D))) {
                if (!parent.isBaby() && parent.getPassengers().isEmpty() && !parent.isPassenger() && !parent.isInWater() && parent.onGround()) {
                    this.startRiding(parent, true);
                    break;
                }
            }
        }
    }

    @Override
    public void positionRider(net.minecraft.world.entity.Entity passenger, MoveFunction moveFunction) {
        if (!this.hasPassenger(passenger)) return;
        float radian = this.yBodyRot * ((float) Math.PI / 180F);
        double back = -0.3D;
        moveFunction.accept(passenger, this.getX() + back * net.minecraft.util.Mth.sin(radian),
                this.getY() + this.getBbHeight() * 0.8D, this.getZ() - back * net.minecraft.util.Mth.cos(radian));
    }

    // ---------------------------------------------------------------- climbing

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) this.cubRiding();
        if (!this.level().isClientSide) {
            this.updatePersistentAnger((ServerLevel) this.level(), true);
            this.handleClimbing();
        }
    }

    /** Pushes up whenever the bear walks into a wall or trunk, for as long as it has energy. */
    private void handleClimbing() {
        boolean moving = this.getDeltaMovement().lengthSqr() > 0.001D;
        if (this.horizontalCollision && moving && this.climbEnergy > 0 && !this.isSleepyTime()) {
            this.setDeltaMovement(this.getDeltaMovement().x, 0.25D, this.getDeltaMovement().z);
            this.setClimbing(true);
            this.setStanding(false);
            this.resetFallDistance();
            if (this.tickCount % 20 == 0) this.climbEnergy--;
        } else {
            this.setClimbing(false);
            if (this.onGround() && this.climbEnergy < 1000) this.climbEnergy++;
        }
    }

    // Climbers land well: the first few blocks of a fall do no damage.
    @Override
    protected int calculateFallDamage(float fallDistance, float damageMultiplier) {
        return Math.max(0, super.calculateFallDamage(fallDistance, damageMultiplier) - 7);
    }

    // ---------------------------------------------------------------- basics

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.HONEYCOMB) || stack.is(NTItems.BANANA.get()) || stack.is(NTItems.PINEAPPLE.get())
                || stack.is(NTItems.PAPAYA.get()) || stack.is(NTItems.PASSION_FRUIT.get());
    }

    public int getVariant() { return this.entityData.get(DATA_VARIANT); }
    public void setVariant(int v) { this.entityData.set(DATA_VARIANT, v); }

    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty,
                                                                   net.minecraft.world.entity.MobSpawnType spawnType, @Nullable net.minecraft.world.entity.SpawnGroupData data) {
        if (spawnType != net.minecraft.world.entity.MobSpawnType.BREEDING) this.setVariant(this.random.nextInt(4) == 0 ? 1 : 0);
        return super.finalizeSpawn(level, difficulty, spawnType, data);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        SunBearEntity baby = NTEntities.SUN_BEAR.get().create(level);
        if (baby != null && partner instanceof SunBearEntity parent) {
            baby.setVariant(this.random.nextBoolean() ? this.getVariant() : parent.getVariant());
        }
        return baby;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag c) {
        super.addAdditionalSaveData(c);
        this.addPersistentAngerSaveData(c);
        c.putInt("Variant", this.getVariant());
        c.putInt("ClimbEnergy", this.climbEnergy);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag c) {
        super.readAdditionalSaveData(c);
        this.readPersistentAngerSaveData(this.level(), c);
        if (c.contains("Variant")) this.setVariant(c.getInt("Variant"));
        if (c.contains("ClimbEnergy")) this.climbEnergy = c.getInt("ClimbEnergy");
    }

    @Override public void startPersistentAngerTimer() { this.setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(this.random)); }
    @Override public void setRemainingPersistentAngerTime(int t) { this.remainingPersistentAngerTime = t; }
    @Override public int getRemainingPersistentAngerTime() { return this.remainingPersistentAngerTime; }
    @Override public void setPersistentAngerTarget(@Nullable UUID t) { this.persistentAngerTarget = t; }
    @Nullable @Override public UUID getPersistentAngerTarget() { return this.persistentAngerTarget; }

    // A squeakier voice than the bigger bears
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.POLAR_BEAR_AMBIENT_BABY; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 1.2F; }
    @Override protected SoundEvent getHurtSound(DamageSource ds) { return SoundEvents.POLAR_BEAR_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.POLAR_BEAR_DEATH; }
    @Override protected void playStepSound(BlockPos p, BlockState b) { this.playSound(SoundEvents.POLAR_BEAR_STEP, 0.12F, 1.1F); }

    // ---------------------------------------------------------------- goals

    /** Cubs and burning bears run; adults stand their ground. */
    class SunBearPanicGoal extends PanicGoal {
        SunBearPanicGoal() { super(SunBearEntity.this, 1.8D); }
        @Override public boolean canUse() { return (SunBearEntity.this.isBaby() || SunBearEntity.this.isOnFire()) && super.canUse(); }
    }

    /**
     * Honey bear: reaches into a bee nest and licks out some of the honey (two levels), then leaves the hive standing.
     * Now and then a few of the bees take offence.
     */
    static class SipHoneyGoal extends MoveToBlockGoal {
        private final SunBearEntity bear;

        SipHoneyGoal(SunBearEntity bear) {
            super(bear, 1.0D, 16, 4);
            this.bear = bear;
        }

        @Override
        protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            BlockState s = level.getBlockState(pos);
            return s.is(BlockTags.BEEHIVES) && s.hasProperty(BeehiveBlock.HONEY_LEVEL) && s.getValue(BeehiveBlock.HONEY_LEVEL) >= 3;
        }

        @Override
        public boolean canUse() {
            return bear.level().getGameTime() >= bear.nextSip && !bear.isBaby() && bear.getTarget() == null
                    && bear.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING) && super.canUse();
        }

        // Nests hang above the ground, so the bear only has to get close and reach up.
        @Override protected BlockPos getMoveToTarget() { return this.blockPos; }
        @Override public double acceptedDistance() { return 3.0D; }

        @Override
        public void tick() {
            super.tick();
            if (!this.isReachedTarget()) return;
            Level level = bear.level();
            BlockState s = level.getBlockState(this.blockPos);
            if (isValidTarget(level, this.blockPos)) {
                level.setBlock(this.blockPos, s.setValue(BeehiveBlock.HONEY_LEVEL, s.getValue(BeehiveBlock.HONEY_LEVEL) - 2), 3);
                bear.heal(3.0F);
                bear.playSound(SoundEvents.HONEY_DRINK, 1.0F, 1.0F);
                if (!level.isClientSide && bear.getRandom().nextInt(4) == 0) {
                    for (Bee bee : level.getEntitiesOfClass(Bee.class, new AABB(this.blockPos).inflate(6.0D))) {
                        bee.setTarget(bear);
                        bee.setPersistentAngerTarget(bear.getUUID());
                        bee.startPersistentAngerTimer();
                    }
                }
            }
            bear.nextSip = level.getGameTime() + 3000L;
            this.stop();
        }
    }

    /** Walks to the nearest ripe wild fruit and eats it: cocoa pods, banana bunches, berry bushes, tropical fruit plants. */
    static class PickFruitGoal extends Goal {
        private final SunBearEntity bear;
        private BlockPos fruit;
        private int ticks;

        PickFruitGoal(SunBearEntity bear) {
            this.bear = bear;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        /** The age property of a ripe fruit block, or null when the block is not ripe fruit. */
        private static Property<Integer> ripeAge(BlockState s, int[] ripeOut) {
            if (s.getBlock() instanceof SweetBerryBushBlock) { ripeOut[0] = 3; return SweetBerryBushBlock.AGE; }
            if (s.is(Blocks.COCOA)) { ripeOut[0] = 2; return CocoaBlock.AGE; }
            if (s.getBlock() instanceof BananaHangingBlock) { ripeOut[0] = 2; return BananaHangingBlock.AGE; }
            return null;
        }

        private static boolean isRipe(BlockState s) {
            int[] ripe = new int[1];
            Property<Integer> age = ripeAge(s, ripe);
            return age != null && s.getValue(age) >= ripe[0];
        }

        @Override
        public boolean canUse() {
            Level level = bear.level();
            if (level.getGameTime() < bear.nextFruit || bear.getRandom().nextInt(20) != 0 || bear.getTarget() != null || bear.isSleepyTime()) return false;
            double best = Double.MAX_VALUE;
            fruit = null;
            for (BlockPos p : BlockPos.betweenClosed(bear.blockPosition().offset(-10, -3, -10), bear.blockPosition().offset(10, 4, 10))) {
                if (isRipe(level.getBlockState(p))) {
                    double d = p.distSqr(bear.blockPosition());
                    if (d < best) { best = d; fruit = p.immutable(); }
                }
            }
            return fruit != null;
        }

        @Override
        public boolean canContinueToUse() {
            return fruit != null && ticks < 240 && bear.getTarget() == null && isRipe(bear.level().getBlockState(fruit));
        }

        @Override
        public void start() {
            ticks = 0;
            bear.getNavigation().moveTo(fruit.getX() + 0.5D, fruit.getY(), fruit.getZ() + 0.5D, 1.0D);
        }

        @Override
        public void tick() {
            ticks++;
            bear.getLookControl().setLookAt(Vec3.atCenterOf(fruit));
            if (bear.distanceToSqr(Vec3.atCenterOf(fruit)) < 6.25D) {
                Level level = bear.level();
                BlockState s = level.getBlockState(fruit);
                int[] ripe = new int[1];
                Property<Integer> age = ripeAge(s, ripe);
                if (age != null) {
                    level.setBlock(fruit, s.setValue(age, s.getBlock() instanceof SweetBerryBushBlock ? 1 : 0), 2);
                    bear.heal(2.0F);
                    bear.playSound(SoundEvents.PANDA_EAT, 1.0F, 1.1F);
                }
                bear.nextFruit = level.getGameTime() + 300L;
                fruit = null;
            } else if (bear.getNavigation().isDone()) {
                bear.getNavigation().moveTo(fruit.getX() + 0.5D, fruit.getY(), fruit.getZ() + 0.5D, 1.0D);
            }
        }

        @Override
        public void stop() {
            fruit = null;
            bear.getNavigation().stop();
        }
    }

    /** At night the bear forages; by day it naps at the foot of a tree, curled up against the trunk. */
    static class TrunkNapGoal extends MoveToBlockGoal {
        private final SunBearEntity bear;

        TrunkNapGoal(SunBearEntity bear) {
            super(bear, 0.9D, 14, 3);
            this.bear = bear;
        }

        private boolean napTime() {
            return bear.level().isDay() && !bear.level().isRaining() && bear.getTarget() == null && bear.getControllingPassenger() == null;
        }

        /** The lowest log of an upright trunk standing on the ground, with at least two more logs above it. */
        @Override
        protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            BlockState s = level.getBlockState(pos);
            return s.is(BlockTags.LOGS) && !level.getBlockState(pos.below()).is(BlockTags.LOGS)
                    && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)
                    && level.getBlockState(pos.above()).is(BlockTags.LOGS) && level.getBlockState(pos.above(2)).is(BlockTags.LOGS);
        }

        @Override public boolean canUse() { return napTime() && super.canUse(); }
        @Override public boolean canContinueToUse() { return napTime() && bear.hurtTime == 0 && super.canContinueToUse(); }
        @Override protected BlockPos getMoveToTarget() { return this.blockPos; }
        @Override public double acceptedDistance() { return 2.0D; }

        @Override
        public void tick() {
            super.tick();
            if (this.isReachedTarget()) {
                bear.getNavigation().stop();
                bear.setSleepyTime(true);
            }
        }

        @Override
        public void stop() {
            super.stop();
            bear.setSleepyTime(false);
        }
    }

    /** Rears up at a fallen log and tears at it for the insects inside. */
    static class TearLogGoal extends Goal {
        private final SunBearEntity bear;
        private BlockPos log;
        private int work;

        TearLogGoal(SunBearEntity bear) {
            this.bear = bear;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        /** A log lying on its side. */
        private static boolean isFallenLog(BlockState s) {
            return s.is(BlockTags.LOGS) && s.hasProperty(RotatedPillarBlock.AXIS) && s.getValue(RotatedPillarBlock.AXIS) != net.minecraft.core.Direction.Axis.Y;
        }

        @Override
        public boolean canUse() {
            Level level = bear.level();
            if (level.getGameTime() < bear.nextDig || bear.getRandom().nextInt(40) != 0 || bear.isBaby() || bear.getTarget() != null || bear.isSleepyTime()) return false;
            double best = Double.MAX_VALUE;
            log = null;
            for (BlockPos p : BlockPos.betweenClosed(bear.blockPosition().offset(-8, -2, -8), bear.blockPosition().offset(8, 2, 8))) {
                if (isFallenLog(level.getBlockState(p))) {
                    double d = p.distSqr(bear.blockPosition());
                    if (d < best) { best = d; log = p.immutable(); }
                }
            }
            return log != null;
        }

        @Override
        public boolean canContinueToUse() {
            return log != null && work < 70 && bear.getTarget() == null && isFallenLog(bear.level().getBlockState(log));
        }

        @Override
        public void start() {
            work = 0;
            bear.getNavigation().moveTo(log.getX() + 0.5D, log.getY(), log.getZ() + 0.5D, 1.0D);
        }

        @Override
        public void tick() {
            bear.getLookControl().setLookAt(Vec3.atCenterOf(log));
            if (bear.distanceToSqr(Vec3.atCenterOf(log)) > 4.0D) {
                if (bear.getNavigation().isDone()) bear.getNavigation().moveTo(log.getX() + 0.5D, log.getY(), log.getZ() + 0.5D, 1.0D);
                return;
            }
            bear.getNavigation().stop();
            bear.setStanding(true);
            work++;
            if (work % 12 == 0 && bear.level() instanceof ServerLevel server) {
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, server.getBlockState(log)),
                        log.getX() + 0.5D, log.getY() + 0.6D, log.getZ() + 0.5D, 5, 0.25D, 0.15D, 0.25D, 0.05D);
                bear.playSound(SoundEvents.WOOD_HIT, 0.8F, 0.9F);
            }
        }

        @Override
        public void stop() {
            if (work >= 60) {
                bear.heal(1.0F);
                if (!bear.level().isClientSide && bear.getRandom().nextInt(5) == 0) bear.spawnAtLocation(Items.STICK);
            }
            bear.setStanding(false);
            bear.nextDig = bear.level().getGameTime() + 2400L;
            log = null;
        }
    }
}
