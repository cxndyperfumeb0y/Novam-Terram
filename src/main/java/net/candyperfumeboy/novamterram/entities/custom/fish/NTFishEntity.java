package net.candyperfumeboy.novamterram.entities.custom.fish;

import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.AbstractSchoolingFish;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Update 69: one class for all of the mod's fish (pike, perch, arapaima, sardine, clownfish). They behave like vanilla
 * cod and salmon (schooling, buckets, flopping on land) and are drawn with the vanilla cod / salmon models
 * (see {@link NTFishRenderer}); each has its own texture, bucket and school size.
 */
public class NTFishEntity extends AbstractSchoolingFish {
    public NTFishEntity(EntityType<? extends NTFishEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes(double health) {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, health);
    }

    @Override
    public int getMaxSchoolSize() {
        EntityType<?> t = this.getType();
        NTFish.Species species = NTFish.of(t);
        if (species != null) return species.school;
        return 1;
    }

    @Override
    public ItemStack getBucketItemStack() {
        EntityType<?> t = this.getType();
        NTFish.Species species = NTFish.of(t);
        if (species != null) return new ItemStack(species.bucket.get());
        return new ItemStack(net.minecraft.world.item.Items.WATER_BUCKET);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.COD_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.COD_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return SoundEvents.COD_HURT;
    }

    @Override
    protected SoundEvent getFlopSound() {
        return SoundEvents.COD_FLOP;
    }
}
