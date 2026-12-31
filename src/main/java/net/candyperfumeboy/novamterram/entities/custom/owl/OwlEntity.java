package net.candyperfumeboy.novamterram.entities.custom.owl;

import javax.annotation.Nullable;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;

import java.util.EnumSet;
import java.util.UUID;

/**
 * An owl of the swamps. By day it flies to a leafy perch and roosts there with its eyes shut; at night it wakes, drifts
 * between the trees and hunts silverfish, endermites, bats, rabbits, frogs and tadpoles. The Cypress Bayou has mostly big, dark-eyed barred owls,
 * the cool vanilla Swamp mostly small grey screech owls with ear tufts. It is not hostile to players.
 */
public class OwlEntity extends PathfinderMob implements FlyingAnimal {
    public static final int BARRED = 0;
    public static final int SCREECH = 1;
    private static final int UNSET = -1;

    private static final EntityDataAccessor<Integer> DATA_KIND = SynchedEntityData.defineId(OwlEntity.class, EntityDataSerializers.INT);
    private int roostAirTicks;
    private int roostShownTicks;
    private static final EntityDataAccessor<Boolean> DATA_ROOSTING = SynchedEntityData.defineId(OwlEntity.class, EntityDataSerializers.BOOLEAN);

    /** The player this owl has come to trust (fed it), and for how many more ticks the owl remembers. */
    @Nullable
    private UUID trusted;
    private int trustTicks;
    private int giftCooldown;

    public OwlEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, false);
        this.setPathfindingMalus(PathType.DANGER_FIRE, -1.0F);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0F);
        this.setPathfindingMalus(PathType.COCOA, -1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.FLYING_SPEED, 0.5D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        navigation.setCanPassDoors(true);
        return navigation;
    }

    // --- state ---

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_KIND, UNSET);
        builder.define(DATA_ROOSTING, false);
    }

    public int getKind() { return Math.max(BARRED, this.entityData.get(DATA_KIND)); }
    public void setKind(int kind) { this.entityData.set(DATA_KIND, kind); }
    /** True once the owl has been roosting for half a second without a break: the sleeping skin only shows then. */
    public boolean isAsleepForRender() { return this.roostShownTicks >= 10; }
    public boolean isRoosting() { return this.entityData.get(DATA_ROOSTING); }
    public void setRoosting(boolean roosting) { this.entityData.set(DATA_ROOSTING, roosting); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("OwlKind", getKind());
        tag.putBoolean("Roosting", isRoosting());
        if (trusted != null) {
            tag.putUUID("Trusted", trusted);
            tag.putInt("TrustTicks", trustTicks);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setKind(tag.getInt("OwlKind"));
        setRoosting(tag.getBoolean("Roosting"));
        if (tag.hasUUID("Trusted")) {
            trusted = tag.getUUID("Trusted");
            trustTicks = tag.getInt("TrustTicks");
        }
    }

    // --- behaviour ---

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.4D));
        this.goalSelector.addGoal(2, new HuntGoal(this));
        this.goalSelector.addGoal(3, new PerchGoal(this));
        this.goalSelector.addGoal(4, new DriftGoal(this));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                target -> this.isHuntingTime() && isPrey(target)));
    }

    private static boolean isPrey(LivingEntity target) {
        return target instanceof Silverfish || target instanceof Endermite || target instanceof Bat || target instanceof Rabbit
                || target instanceof net.minecraft.world.entity.animal.frog.Frog || target instanceof net.minecraft.world.entity.animal.frog.Tadpole;
    }

    /** Owls hunt in the dark. */
    boolean isHuntingTime() {
        return !this.level().isDay() && !this.level().isThundering();
    }

    /** Owls are fed rabbit and chicken, the meat they hunt. */
    private static boolean isOwlFood(ItemStack stack) {
        return stack.is(Items.RABBIT) || stack.is(Items.CHICKEN);
    }

    /**
     * Feeding an owl (it takes raw rabbit or chicken) heals it and earns its trust for ten minutes. A trusted owl
     * leaves a feather now and then, and at night its sharp eyes lend the player night vision while it is near.
     */
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isOwlFood(stack)) {
            if (!this.level().isClientSide) {
                this.heal(4.0F);
                this.trusted = player.getUUID();
                this.trustTicks = 12000;
                this.giftCooldown = 600 + this.random.nextInt(600);
                setRoosting(false);
                stack.consume(1, player);
                this.playSound(SoundEvents.PARROT_EAT, 0.8F, 0.7F);
                ((net.minecraft.server.level.ServerLevel) this.level()).sendParticles(ParticleTypes.HEART,
                        this.getX(), this.getY() + 0.7D, this.getZ(), 4, 0.25D, 0.25D, 0.25D, 0.0D);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Nullable
    private Player trustedPlayer() {
        return trusted == null ? null : this.level().getPlayerByUUID(trusted);
    }

    /** Every second: shed a feather while roosting or trusting, wake for passers-by, and see for a trusted friend. */
    private void slowTick() {
        // a roosting owl is light-sleeping: a player who walks up to it wakes it, unless they sneak
        if (isRoosting()) {
            Player near = this.level().getNearestPlayer(this, 3.0D);
            if (near != null && !near.isCrouching() && !near.isSpectator()) {
                setRoosting(false);
                this.getJumpControl().jump();
            }
            boolean nesting = this.level().getBlockState(this.blockPosition()).is(net.candyperfumeboy.novamterram.block.NTBlocks.OWL_NEST.get());
            if (this.random.nextInt(nesting ? 300 : 900) == 0) {
                this.spawnAtLocation(Items.FEATHER);   // a feather drifts down from its perch
            }
        }
        if (trusted != null) {
            trustTicks -= 20;
            if (trustTicks <= 0) {
                trusted = null;
                return;
            }
            Player friend = trustedPlayer();
            if (friend == null || friend.distanceToSqr(this) > 64.0D) {
                return;
            }
            if (!this.level().isDay() && !isRoosting()) {
                friend.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, true));
            }
            if (--giftCooldown <= 0 && !isRoosting()) {
                giftCooldown = 2400 + this.random.nextInt(2400);
                this.spawnAtLocation(Items.FEATHER);
            }
        }
    }

    @Override
    public boolean isFlying() {
        // airborne for a good moment, not just the instant after it spawns or steps off a block
        return this.airTicks > 6 && !this.isInWater();
    }

    private int airTicks;

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide) {
            setRoosting(false);
        }
        return super.hurt(source, amount);
    }

    private void pickKind() {
        // a new owl picks its kind from where it lives: mostly barred owls in the bayou, mostly screech owls elsewhere
        boolean bayou = this.level().getBiome(this.blockPosition()).is(NTBiomes.CYPRESS_FEN);
        setKind(this.random.nextFloat() < (bayou ? 0.8F : 0.3F) ? BARRED : SCREECH);
    }

    /** The kind is settled before the owl is first sent to any player, so it never shows the wrong coat for a moment. */
    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (!this.level().isClientSide && this.entityData.get(DATA_KIND) == UNSET) {
            pickKind();
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.airTicks = this.onGround() ? 0 : this.airTicks + 1;
        // for the renderer: how long the owl has been roosting without a break (so a state that flips for a tick never shows a sleeping skin)
        this.roostShownTicks = isRoosting() ? Math.min(this.roostShownTicks + 1, 100) : 0;
        if (!this.level().isClientSide && this.entityData.get(DATA_KIND) == UNSET) {
            pickKind();
        }
        if (!this.level().isClientSide && isFlying() && this.tickCount % 12 == 0) {
            this.playSound(net.candyperfumeboy.novamterram.entities.NTSounds.OWL_FLAP.get(), 0.3F, 0.9F + this.random.nextFloat() * 0.2F);
        }
        if (!this.level().isClientSide && this.tickCount % 20 == 0) {
            slowTick();
        }
        if (!this.level().isClientSide && isRoosting()) {
            // asleep: stay put, and wake when night falls, when something is hunted, or if the perch is gone
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, Math.min(0.0D, this.getDeltaMovement().y), 0.0D);
            // (off the ground for a whole second, not for a tick: a roosting owl is sunk into its nest and was flickering awake)
            this.roostAirTicks = this.onGround() ? 0 : this.roostAirTicks + 1;
            if (this.isHuntingTime() || this.getTarget() != null || this.roostAirTicks > 20) {
                setRoosting(false);
            }
        }
    }

    // --- sounds: a low, soft hoot made from the note-block flute, and the parrot's other calls pitched down ---

    @Override
    protected SoundEvent getAmbientSound() {
        if (isRoosting()) return null;
        return getKind() == SCREECH ? net.candyperfumeboy.novamterram.entities.NTSounds.OWL_TRILL.get()
                : net.candyperfumeboy.novamterram.entities.NTSounds.OWL_AMBIENT.get();
    }

    @Override
    public void playAmbientSound() {
        SoundEvent sound = getAmbientSound();
        if (sound != null) {
            this.playSound(sound, 0.8F, 0.95F + this.random.nextFloat() * 0.1F);
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return net.candyperfumeboy.novamterram.entities.NTSounds.OWL_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return net.candyperfumeboy.novamterram.entities.NTSounds.OWL_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.CHICKEN_STEP, 0.15F, 0.7F);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 320;
    }

    // --- goals ---

    /** Chasing prey, but only in the dark. */
    private static class HuntGoal extends MeleeAttackGoal {
        private final OwlEntity owl;

        HuntGoal(OwlEntity owl) {
            super(owl, 1.3D, true);
            this.owl = owl;
        }

        @Override
        public boolean canUse() {
            return owl.isHuntingTime() && !owl.isRoosting() && super.canUse();
        }
    }

    /** Wandering through the air between the trees, mostly at night. */
    private static class DriftGoal extends WaterAvoidingRandomFlyingGoal {
        private final OwlEntity owl;

        DriftGoal(OwlEntity owl) {
            super(owl, 1.0D);
            this.owl = owl;
        }

        @Override
        public boolean canUse() {
            return !owl.isRoosting() && (owl.isHuntingTime() || owl.getRandom().nextInt(6) == 0) && super.canUse();
        }
    }

    /** By day: pick a leafy or wooden perch nearby, fly to it and roost. */
    private static class PerchGoal extends Goal {
        private final OwlEntity owl;
        private BlockPos perch;
        private int patience;

        PerchGoal(OwlEntity owl) {
            this.owl = owl;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            if (owl.isHuntingTime() || owl.isRoosting() || owl.getTarget() != null || owl.getRandom().nextInt(30) != 0) {
                return false;
            }
            perch = findPerch();
            return perch != null;
        }

        private boolean onNest;

        private BlockPos findPerch() {
            LevelReader level = owl.level();
            BlockPos center = owl.blockPosition();
            // an owl would rather roost on a twig nest, if one is within reach
            onNest = false;
            for (int i = 0; i < 30; i++) {
                BlockPos nest = center.offset(owl.getRandom().nextInt(25) - 12, owl.getRandom().nextInt(15) - 7, owl.getRandom().nextInt(25) - 12);
                if (level.getBlockState(nest).is(net.candyperfumeboy.novamterram.block.NTBlocks.OWL_NEST.get()) && level.isEmptyBlock(nest.above())) {
                    onNest = true;
                    return nest.above();
                }
            }
            for (int i = 0; i < 24; i++) {
                BlockPos base = center.offset(owl.getRandom().nextInt(21) - 10, owl.getRandom().nextInt(13) - 6, owl.getRandom().nextInt(21) - 10);
                BlockState state = level.getBlockState(base);
                if ((state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS))
                        && level.isEmptyBlock(base.above()) && level.isEmptyBlock(base.above(2))) {
                    return base.above();
                }
            }
            return null;
        }

        @Override
        public void start() {
            patience = 240;
            owl.getNavigation().moveTo(perch.getX() + 0.5D, perch.getY(), perch.getZ() + 0.5D, 1.0D);
        }

        @Override
        public boolean canContinueToUse() {
            return perch != null && !owl.isHuntingTime() && !owl.isRoosting() && owl.getTarget() == null && patience > 0;
        }

        @Override
        public void tick() {
            patience--;
            double dx = owl.getX() - (perch.getX() + 0.5D);
            double dz = owl.getZ() - (perch.getZ() + 0.5D);
            if (dx * dx + dz * dz < 0.6D && Math.abs(owl.getY() - perch.getY()) < 1.2D) {
                owl.setPos(perch.getX() + 0.5D, perch.getY() - (onNest ? 0.69D : 0.0D), perch.getZ() + 0.5D);
                owl.getNavigation().stop();
                owl.setRoosting(true);
            } else if (owl.getNavigation().isDone()) {
                owl.getNavigation().moveTo(perch.getX() + 0.5D, perch.getY(), perch.getZ() + 0.5D, 1.0D);
            }
        }

        @Override
        public void stop() {
            perch = null;
        }
    }
}
