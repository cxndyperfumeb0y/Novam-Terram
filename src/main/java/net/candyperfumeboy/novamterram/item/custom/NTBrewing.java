package net.candyperfumeboy.novamterram.item.custom;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;

/** A few of the mod's plants as brewing ingredients, each brewed onto an awkward potion like the vanilla ones. */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class NTBrewing {

    @SubscribeEvent
    public static void onRegisterBrewing(RegisterBrewingRecipesEvent event) {
        var builder = event.getBuilder();
        builder.addMix(Potions.AWKWARD, NTBlocks.RED_ALOE.get().asItem(), Potions.FIRE_RESISTANCE);   // the soothing aloe
        builder.addMix(Potions.AWKWARD, NTBlocks.SUNDEW.get().asItem(), Potions.POISON);              // the insect-eating sundew
        builder.addMix(Potions.AWKWARD, NTBlocks.PUYA.get().asItem(), Potions.LEAPING);               // the spiny, springing puya
    }
}
