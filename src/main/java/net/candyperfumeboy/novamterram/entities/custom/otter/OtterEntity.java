package net.candyperfumeboy.novamterram.entities.custom.otter;

import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.candyperfumeboy.novamterram.entities.custom.seal.SealEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

/**
 * Update 70: otters. They share the seal's semi-aquatic behaviour (smooth swimming, hunting fish, hauling out to bask,
 * fleeing from bears) with a smaller body and their own model. Update 83: seven coats: 0 river otter, 1 dark river otter,
 * 2 sea otter (pale head, coast), 3 giant otter (cream throat bib, rainforest/swamp), 4 small-clawed otter (white face,
 * rainforest/swamp), 5 ginger (rare), 6 cream (very rare). The model smooths its poses with the three blend fields below.
 */
public class OtterEntity extends SealEntity {
    /** Animation state kept on the entity so poses blend smoothly (written by OtterModel.setupAnim, client only). */
    public float moveAmount, swimBlend, restBlend;

    public OtterEntity(EntityType<? extends OtterEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createOtterAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.9D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    private static final net.minecraft.tags.TagKey<EntityType<?>> OTTER_PREY = net.minecraft.tags.TagKey.create(
            net.minecraft.core.registries.Registries.ENTITY_TYPE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("novamterram", "otter_prey"));

    @Override
    protected net.minecraft.tags.TagKey<EntityType<?>> preyTag() {
        return OTTER_PREY;
    }

    @Override
    public int getMaxAirSupply() {
        return 1200;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        OtterEntity pup = NTEntities.OTTER.get().create(level);
        if (pup != null) {
            pup.setCoat(partner instanceof OtterEntity other && this.random.nextBoolean() ? other.getCoat() : this.getCoat());
        }
        return pup;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
                                        @Nullable SpawnGroupData data) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, spawnType, data);
        if (spawnType != MobSpawnType.BREEDING) {
            var biome = level.getBiome(this.blockPosition());
            boolean coast = biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_BEACH) || biome.is(net.minecraft.world.level.biome.Biomes.STONY_SHORE);
            boolean wet = biome.is(BiomeTags.IS_JUNGLE) || biome.is(net.minecraft.world.level.biome.Biomes.MANGROVE_SWAMP)
                    || biome.is(net.minecraft.world.level.biome.Biomes.SWAMP);
            int roll = this.random.nextInt(100);
            int coat;
            if (roll < 2) coat = 6;
            else if (coast) coat = roll < 85 ? 2 : (roll < 94 ? 1 : 5);
            else if (wet) coat = roll < 30 ? 3 : (roll < 62 ? 4 : (roll < 90 ? 0 : 5));
            else coat = roll < 62 ? 0 : (roll < 86 ? 1 : (roll < 96 ? 5 : 0));
            this.setCoat(coat);
        }
        return result;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.FOX_AMBIENT;   // placeholders
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.FOX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }
}
