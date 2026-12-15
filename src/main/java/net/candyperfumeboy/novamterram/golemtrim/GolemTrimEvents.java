package net.candyperfumeboy.novamterram.golemtrim;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Using a golem trim template on an iron golem, with a trim material in the other hand. */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class GolemTrimEvents {
    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof IronGolem golem) || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        ItemStack held = event.getItemStack();
        // shears take the trim off again and give the template back
        if (held.is(net.minecraft.world.item.Items.SHEARS) && golem.hasData(NTGolemTrims.TRIM.get())) {
            event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
            event.setCanceled(true);
            if (!event.getLevel().isClientSide) {
                GolemTrim old = golem.getData(NTGolemTrims.TRIM.get());
                golem.removeData(NTGolemTrims.TRIM.get());
                var template = net.candyperfumeboy.novamterram.item.NTItems.GOLEM_TRIM_TEMPLATES.get(old.pattern());
                if (template != null) {
                    golem.spawnAtLocation(new ItemStack(template.get()));
                }
                held.hurtAndBreak(1, event.getEntity(), net.minecraft.world.entity.LivingEntity.getSlotForHand(InteractionHand.MAIN_HAND));
                event.getLevel().playSound(null, golem.blockPosition(), SoundEvents.SHEEP_SHEAR, SoundSource.NEUTRAL, 1.0F, 1.0F);
            }
            return;
        }
        String pattern = NTGolemTrims.patternOf(held.getItem());
        if (pattern == null) {
            return;
        }
        ItemStack other = event.getEntity().getOffhandItem();
        String material = NTGolemTrims.materialOf(other.getItem());
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        event.setCanceled(true);
        if (event.getLevel().isClientSide) {
            return;
        }
        if (material == null) {
            event.getEntity().displayClientMessage(Component.translatable("message.novamterram.golem_trim.needs_material"), true);
            return;
        }
        golem.setData(NTGolemTrims.TRIM.get(), new GolemTrim(pattern, material));
        if (!event.getEntity().getAbilities().instabuild) {
            other.shrink(1);
        }
        event.getLevel().playSound(null, golem.blockPosition(), SoundEvents.SMITHING_TABLE_USE, SoundSource.NEUTRAL, 1.0F, 1.0F);
    }
}
