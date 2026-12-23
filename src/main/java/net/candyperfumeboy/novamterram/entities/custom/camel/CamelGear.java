package net.candyperfumeboy.novamterram.entities.custom.camel;

import net.candyperfumeboy.novamterram.Config;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Camel armour. A saddled camel can wear any of the four vanilla horse armours (leather, iron, gold, diamond): right click
 * it with the armour. Sneak and right click with an empty hand to take it off again. It uses the camel's body armour slot,
 * so it is saved with the camel, adds its armour points and drops when the camel dies. The look is drawn by
 * {@link CamelArmorLayer}.
 */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class CamelGear {
    public static boolean isCamelArmour(ItemStack stack) {
        return stack.is(Items.LEATHER_HORSE_ARMOR) || stack.is(Items.IRON_HORSE_ARMOR)
                || stack.is(Items.GOLDEN_HORSE_ARMOR) || stack.is(Items.DIAMOND_HORSE_ARMOR);
    }

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (!Config.improved(Config.ENABLE_CAMEL_GEAR)) return;
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getTarget() instanceof Camel camel)) return;
        if (!camel.isSaddled() || camel.isBaby()) return;
        Player player = event.getEntity();
        ItemStack held = event.getItemStack();
        ItemStack worn = camel.getItemBySlot(EquipmentSlot.BODY);
        boolean put = isCamelArmour(held) && worn.isEmpty();
        boolean take = held.isEmpty() && player.isSecondaryUseActive() && !worn.isEmpty();
        if (!put && !take) return;
        if (!event.getLevel().isClientSide) {
            if (put) {
                camel.setItemSlot(EquipmentSlot.BODY, held.copyWithCount(1));
                camel.setDropChance(EquipmentSlot.BODY, 1.0F);
                if (!player.getAbilities().instabuild) held.shrink(1);
            } else {
                camel.setItemSlot(EquipmentSlot.BODY, ItemStack.EMPTY);
                if (!player.getInventory().add(worn)) player.drop(worn, false);
            }
            camel.level().playSound(null, camel.blockPosition(), SoundEvents.HORSE_ARMOR, SoundSource.NEUTRAL, 0.8F, 1.0F);
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        event.setCanceled(true);
    }
}
