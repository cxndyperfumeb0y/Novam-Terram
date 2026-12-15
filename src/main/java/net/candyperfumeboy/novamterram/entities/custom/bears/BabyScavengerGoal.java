package net.candyperfumeboy.novamterram.entities.custom.bears;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;

/** A bear cub that wanders over to dropped food nearby and eats it (shared by the brown and spectacled bears). */
class BabyScavengerGoal extends Goal {
    private final AbstractNTBear baby;
    private final Predicate<ItemStack> foods;
    private ItemEntity food;

    BabyScavengerGoal(AbstractNTBear baby, Predicate<ItemStack> foods) {
        this.baby = baby;
        this.foods = foods;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!baby.isBaby() || baby.isPassenger() || baby.getRandom().nextInt(10) != 0) return false;
        List<ItemEntity> items = baby.level().getEntitiesOfClass(ItemEntity.class, baby.getBoundingBox().inflate(6.0D), i -> foods.test(i.getItem()));
        food = items.isEmpty() ? null : items.get(0);
        return food != null;
    }

    @Override
    public boolean canContinueToUse() {
        return food != null && food.isAlive() && baby.isBaby() && baby.distanceToSqr(food) < 100.0D;
    }

    @Override
    public void tick() {
        if (baby.getNavigation().isDone()) baby.getNavigation().moveTo(food, 1.2D);
        if (baby.distanceToSqr(food) < 2.5D) {
            food.getItem().shrink(1);
            if (food.getItem().isEmpty()) food.discard();
            baby.heal(2.0F);
            baby.playSound(SoundEvents.PANDA_EAT, 1.0F, 1.0F);
            food = null;
        }
    }
}
