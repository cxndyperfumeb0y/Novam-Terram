package net.candyperfumeboy.novamterram.item.custom;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

/** Gives the mod's herbs, flowers and teas a place in villager and wandering trader trades. */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class NTTrades {

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.FARMER) {
            var trades = event.getTrades();
            // farmers buy herbs and sell teas as they level up
            trades.get(1).add(new VillagerTrades.EmeraldForItems(NTItems.MYRTLE_BERRY.get(), 14, 16, 2));
            trades.get(2).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.MYRTLE_TEA.get()), 2, 1, 8, 5, 0.05F));
            trades.get(2).add(new VillagerTrades.EmeraldForItems(NTBlocks.LAVENDER.get(), 12, 12, 5));
            trades.get(2).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.HEATHER_TEA.get()), 2, 1, 8, 5, 0.05F));
            trades.get(3).add(new VillagerTrades.EmeraldForItems(NTBlocks.GOLDENROD.get(), 12, 12, 10));
            trades.get(3).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.GOLDENROD_TEA.get()), 2, 1, 8, 10, 0.05F));
            trades.get(4).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.SAFFRON_TEA.get()), 4, 1, 6, 15, 0.05F));
            trades.get(5).add(new VillagerTrades.EmeraldForItems(NTItems.SAFFRON_THREADS.get(), 6, 12, 30));
        } else if (event.getType() == VillagerProfession.CLERIC) {
            var trades = event.getTrades();
            trades.get(2).add(new VillagerTrades.EmeraldForItems(NTBlocks.SILVER_SAGE.get(), 10, 12, 5));
            trades.get(3).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.SAGE_TEA.get()), 3, 1, 8, 10, 0.05F));
            trades.get(4).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.LAVENDER_TEA.get()), 2, 1, 8, 15, 0.05F));
        } else if (event.getType() == VillagerProfession.SHEPHERD) {
            event.getTrades().get(2).add(new VillagerTrades.EmeraldForItems(NTBlocks.HEATHER.get(), 12, 12, 5));
        }
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        // rare flowers from far-off biomes
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.BLUEBELL.get(), 3), 1, 3, 12, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.FROSTBELL.get(), 2), 1, 2, 12, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.TRILLIUM.get(), 2), 1, 2, 12, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.GLACIER_LILY.get(), 2), 1, 2, 12, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.COLUMBINE_TEA.get()), 3, 1, 6, 1, 0.05F));
        event.getRareTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.CONEFLOWER_TEA.get()), 5, 1, 4, 1, 0.05F));
        event.getRareTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.FROSTBELL_TEA.get()), 5, 1, 4, 1, 0.05F));
    }
}
