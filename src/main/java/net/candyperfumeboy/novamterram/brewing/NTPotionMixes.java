package net.candyperfumeboy.novamterram.brewing;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;

/** The witch's herbs in the brewing stand (update 128): each turns an awkward potion into a potion of its own kind. */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class NTPotionMixes {
    @SubscribeEvent
    public static void onBrewing(RegisterBrewingRecipesEvent event) {
        var builder = event.getBuilder();
        builder.addMix(Potions.AWKWARD, NTBlocks.NIGHTSHADE.get().asItem(), Potions.POISON);
        builder.addMix(Potions.AWKWARD, NTBlocks.BELLADONNA.get().asItem(), Potions.WEAKNESS);
        builder.addMix(Potions.AWKWARD, NTBlocks.DEATHCAP.get().asItem(), Potions.HARMING);
        builder.addMix(Potions.AWKWARD, NTBlocks.GLOWCAP.get().asItem(), Potions.NIGHT_VISION);
        builder.addMix(Potions.AWKWARD, net.minecraft.world.item.Items.FEATHER, Potions.SLOW_FALLING);
    }
}
