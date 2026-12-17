package net.candyperfumeboy.novamterram.golemtrim;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Shears take a pumpkin or squash off a snow golem that wears one of this mod's. */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class GolemTrimEvents {
    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        ItemStack held = event.getItemStack();
        if (event.getTarget() instanceof SnowGolem snow && held.is(Items.SHEARS) && snow.hasData(NTGolemTrims.GOURD_HEAD.get())) {
            finish(event);
            if (!event.getLevel().isClientSide) {
                removeGourd(snow);
                held.hurtAndBreak(1, event.getEntity(), LivingEntity.getSlotForHand(InteractionHand.MAIN_HAND));
            }
        }
    }

    /** Takes a mod pumpkin or squash off a snow golem's head (it drops as an item). */
    public static void removeGourd(SnowGolem snow) {
        Block head = gourdOf(snow);
        snow.removeData(NTGolemTrims.GOURD_HEAD.get());
        snow.spawnAtLocation(new ItemStack(head));
        snow.level().playSound(null, snow.blockPosition(), SoundEvents.SNOW_GOLEM_SHEAR, SoundSource.NEUTRAL, 1.0F, 1.0F);
    }

    private static Block gourdOf(SnowGolem snow) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, snow.getData(NTGolemTrims.GOURD_HEAD.get())));
    }

    /** A snow golem that dies drops the pumpkin or squash it wore. */
    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        var entity = event.getEntity();
        if (entity.level().isClientSide) {
            return;
        }
        if (entity instanceof SnowGolem snow && snow.hasData(NTGolemTrims.GOURD_HEAD.get())) {
            event.getDrops().add(new ItemEntity(snow.level(), snow.getX(), snow.getY() + 1.0, snow.getZ(), new ItemStack(gourdOf(snow))));
        }
    }

    private static void finish(PlayerInteractEvent.EntityInteract event) {
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        event.setCanceled(true);
    }
}
