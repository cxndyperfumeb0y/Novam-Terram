package net.candyperfumeboy.novamterram.item.custom;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

/**
 * Every food that comes in a container and gives it back when you finish it: stew in a bowl, syrup or tea in a
 * glass bottle. Use the constructor for bowl foods and the two factories for bottles:
 *   syrup(...) drinks like a honey bottle, tea(...) drinks like a potion and can clear harmful effects.
 */
public class ContainerFoodItem extends Item {
    private final ItemLike container;
    private final SoundEvent drinkSound;
    private final boolean cleansing;
    /** Teas show a one-line description (translation key: item key + ".desc"). */
    private final boolean describe;
    /** Coconut milk clears every effect, like a bucket of milk. */
    private boolean clearsAll;

    /** A food eaten from a container (a bowl of stew). */
    public ContainerFoodItem(Properties properties, ItemLike container) {
        this(properties, container, null, false, false);
    }

    private ContainerFoodItem(Properties properties, ItemLike container, SoundEvent drinkSound, boolean cleansing, boolean describe) {
        super(properties);
        this.container = container;
        this.drinkSound = drinkSound;
        this.cleansing = cleansing;
        this.describe = describe;
    }

    /** A bottle of syrup or honey: drunk like a honey bottle. */
    public static ContainerFoodItem syrup(Properties properties) {
        return new ContainerFoodItem(properties, Items.GLASS_BOTTLE, SoundEvents.HONEY_DRINK, false, false);
    }

    /** A bottle of milk: drunk like a honey bottle, and it clears every status effect, good or bad, like a bucket of milk. */
    public static ContainerFoodItem milk(Properties properties) {
        ContainerFoodItem item = syrup(properties);
        item.clearsAll = true;
        return item;
    }

    /** A bottle of tea (or herbal honey): drunk like a potion. Some also clear harmful effects. */
    public static ContainerFoodItem tea(Properties properties, boolean cleansing) {
        return new ContainerFoodItem(properties, Items.GLASS_BOTTLE, SoundEvents.GENERIC_DRINK, cleansing, true);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, java.util.List<net.minecraft.network.chat.Component> tooltip,
                                net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (describe) {
            tooltip.add(net.minecraft.network.chat.Component.translatable(this.getDescriptionId() + ".desc")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        super.finishUsingItem(stack, level, entity);
        if (clearsAll && !level.isClientSide) {
            entity.removeAllEffects();
        }
        if (cleansing && !level.isClientSide) {
            entity.getActiveEffects().stream()
                    .filter(effect -> effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
                    .map(effect -> effect.getEffect())
                    .toList()
                    .forEach(entity::removeEffect);
        }
        if (stack.isEmpty()) {
            return new ItemStack(container);
        }
        if (entity instanceof Player player && !player.hasInfiniteMaterials()) {
            ItemStack back = new ItemStack(container);
            if (!player.getInventory().add(back)) {
                player.drop(back, false);
            }
        }
        return stack;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return drinkSound != null ? UseAnim.DRINK : super.getUseAnimation(stack);
    }

    @Override
    public SoundEvent getDrinkingSound() {
        return drinkSound != null ? drinkSound : super.getDrinkingSound();
    }

    @Override
    public SoundEvent getEatingSound() {
        return drinkSound != null ? drinkSound : super.getEatingSound();
    }
}
