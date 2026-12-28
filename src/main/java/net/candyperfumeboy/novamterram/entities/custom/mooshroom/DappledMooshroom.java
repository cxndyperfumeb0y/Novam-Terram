package net.candyperfumeboy.novamterram.entities.custom.mooshroom;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/**
 * The dappled mooshrooms of the mushroom islands: cows that carry one of the mod's four mushrooms on their backs.
 * <ul>
 *   <li>amber: russet and cream, with amber caps;</li>
 *   <li>violet: heather-grey with a dusky violet saddle;</li>
 *   <li>pearl: pale and soft, with white puffballs;</li>
 *   <li>wisp: dark teal and faintly glowing, with the glowing wisp caps (rare).</li>
 * </ul>
 * Shear one and it turns into an ordinary cow and drops five of its mushrooms; a bowl gives mushroom stew; milk works as for any cow.
 * Calves take the kind of one of their parents.
 */
public class DappledMooshroom extends Cow {
    public static final int AMBER = 0, VIOLET = 1, PEARL = 2, WISP = 3;
    private static final int KINDS = 4;

    private static final EntityDataAccessor<Integer> DATA_KIND =
            SynchedEntityData.defineId(DappledMooshroom.class, EntityDataSerializers.INT);

    public DappledMooshroom(EntityType<? extends DappledMooshroom> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_KIND, AMBER);
    }

    public int getKind() {
        return Math.floorMod(this.entityData.get(DATA_KIND), KINDS);
    }

    public void setKind(int kind) {
        this.entityData.set(DATA_KIND, Math.floorMod(kind, KINDS));
    }

    /** The mushroom (as a block) this kind carries, drawn on its back. */
    public static BlockState mushroomOf(int kind) {
        return blockOf(kind).defaultBlockState();
    }

    public static Block blockOf(int kind) {
        return switch (Math.floorMod(kind, KINDS)) {
            case VIOLET -> NTBlocks.VIOLET_CAP.get();
            case PEARL -> NTBlocks.PEARL_CAP.get();
            case WISP -> NTBlocks.WISP_CAP.get();
            default -> NTBlocks.AMBER_CAP.get();
        };
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Kind", this.getKind());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setKind(tag.getInt("Kind"));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
                                        @Nullable SpawnGroupData data) {
        if (spawnType != MobSpawnType.BREEDING) {
            int roll = this.random.nextInt(100);
            this.setKind(roll < 38 ? AMBER : roll < 68 ? VIOLET : roll < 90 ? PEARL : WISP);
        }
        return super.finalizeSpawn(level, difficulty, spawnType, data);
    }

    @Override
    public DappledMooshroom getBreedOffspring(ServerLevel level, AgeableMob partner) {
        DappledMooshroom calf = NTEntities.DAPPLED_MOOSHROOM.get().create(level);
        if (calf != null) {
            int kind = partner instanceof DappledMooshroom other && this.random.nextBoolean() ? other.getKind() : this.getKind();
            calf.setKind(kind);
        }
        return calf;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(Items.BOWL) && !this.isBaby()) {
            ItemStack stew = new ItemStack(Items.MUSHROOM_STEW);
            ItemStack result = net.minecraft.world.item.ItemUtils.createFilledResult(held, player, stew, false);
            player.setItemInHand(hand, result);
            this.playSound(SoundEvents.MOOSHROOM_MILK, 1.0F, 1.0F);
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (held.getItem() instanceof ShearsItem && this.readyForShearing()) {
            if (!this.level().isClientSide) {
                this.shear(SoundSource.PLAYERS);
                held.hurtAndBreak(1, player, getSlotForHand(hand));
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    public boolean readyForShearing() {
        return this.isAlive() && !this.isBaby();
    }

    /** Becomes an ordinary cow and drops five of its mushrooms. */
    public void shear(SoundSource source) {
        this.level().playSound(null, this, SoundEvents.MOOSHROOM_SHEAR, source, 1.0F, 1.0F);
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(0.5), this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            this.discard();
            Cow cow = EntityType.COW.create(server);
            if (cow != null) {
                cow.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                cow.setHealth(this.getHealth());
                cow.yBodyRot = this.yBodyRot;
                if (this.hasCustomName()) {
                    cow.setCustomName(this.getCustomName());
                    cow.setCustomNameVisible(this.isCustomNameVisible());
                }
                if (this.isPersistenceRequired()) {
                    cow.setPersistenceRequired();
                }
                cow.setInvulnerable(this.isInvulnerable());
                server.addFreshEntity(cow);
                for (int i = 0; i < 5; i++) {
                    server.addFreshEntity(new ItemEntity(server, this.getX(), this.getY(1.0), this.getZ(),
                            new ItemStack(blockOf(this.getKind()).asItem())));
                }
            }
        }
    }
}
