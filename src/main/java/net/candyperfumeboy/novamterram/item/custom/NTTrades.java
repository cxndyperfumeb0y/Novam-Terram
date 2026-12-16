package net.candyperfumeboy.novamterram.item.custom;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Gives the mod's herbs, flowers and teas a place in villager and wandering trader trades, and makes gems a currency.
 * Each gem trade picks one gem at random when the trader makes its offers, so it adds only one entry per level and
 * does not crowd out the vanilla trades:
 *   Stone mason, journeyman: buys two cut gems for three emeralds. Expert: sells a cut gem for eight emeralds.
 *   Wandering trader: sells two rough gems for five emeralds, and rarely a cut gem for ten.
 */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class NTTrades {

    private static List<Item> cutGems() {
        List<Item> list = new ArrayList<>();
        NTBlocks.GEMS.forEach(gem -> list.add(gem.cut.get()));
        return list;
    }

    private static List<Item> roughGems() {
        List<Item> list = new ArrayList<>();
        NTBlocks.GEMS.forEach(gem -> list.add(gem.raw.get()));
        return list;
    }

    private static Item pick(List<Item> items, RandomSource random) {
        return items.get(random.nextInt(items.size()));
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        biomeFlavour(event);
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
            if (net.candyperfumeboy.novamterram.Config.ENABLE_GOLEM_AND_GOURD_TRADES.get()) {
                // gourds, seeds and soups: farmers buy the gourds and sell what is made of them
                trades.get(2).add(new VillagerTrades.EmeraldForItems(NTBlocks.WHITE_PUMPKIN.get(), 6, 12, 5));
                trades.get(2).add(new VillagerTrades.EmeraldForItems(NTBlocks.STRIPED_SQUASH.get(), 6, 12, 5));
                trades.get(3).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.ROASTED_SQUASH_SEEDS.get(), 4), 1, 4, 12, 10, 0.05F));
                trades.get(3).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.WHITE_PUMPKIN_SOUP.get()), 3, 1, 6, 10, 0.05F));
                trades.get(4).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.STRIPED_SQUASH_SOUP.get()), 3, 1, 6, 15, 0.05F));
                trades.get(4).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.WHITE_JACK_O_LANTERN.get()), 2, 1, 8, 15, 0.05F));
                trades.get(5).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.STRIPED_JACK_O_LANTERN.get()), 2, 1, 8, 30, 0.05F));
            }
        } else if (event.getType() == VillagerProfession.CLERIC) {
            var trades = event.getTrades();
            trades.get(2).add(new VillagerTrades.EmeraldForItems(NTBlocks.SILVER_SAGE.get(), 10, 12, 5));
            trades.get(3).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.SAGE_TEA.get()), 3, 1, 8, 10, 0.05F));
            trades.get(4).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.LAVENDER_TEA.get()), 2, 1, 8, 15, 0.05F));
        } else if (event.getType() == VillagerProfession.MASON) {
            var trades = event.getTrades();
            trades.get(3).add((entity, random) -> new BasicItemListing(
                    new ItemStack(pick(cutGems(), random), 2), new ItemStack(Items.EMERALD, 3), 12, 15, 0.05F).getOffer(entity, random));
            trades.get(4).add((entity, random) -> new BasicItemListing(
                    8, new ItemStack(pick(cutGems(), random)), 6, 20, 0.05F).getOffer(entity, random));
        } else if (event.getType() == VillagerProfession.ARMORER && net.candyperfumeboy.novamterram.Config.ENABLE_GOLEM_AND_GOURD_TRADES.get()) {
            var trades = event.getTrades();
            // golem plating at journeyman, and a golem trim template (a random pattern) at expert
            trades.get(3).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.GOLEM_PLATING.get()), 8, 1, 8, 10, 0.05F));
            trades.get(4).add((entity, random) -> new BasicItemListing(new ItemStack(Items.EMERALD, 16), new ItemStack(Items.DIAMOND),
                    new ItemStack(randomTemplate(random)), 2, 20, 0.05F).getOffer(entity, random));
        } else if (event.getType() == VillagerProfession.SHEPHERD) {
            event.getTrades().get(2).add(new VillagerTrades.EmeraldForItems(NTBlocks.HEATHER.get(), 12, 12, 5));
            event.getTrades().get(3).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.GOAT_BELL.get()), 5, 1, 6, 10, 0.05F));
            event.getTrades().get(4).add(new VillagerTrades.EmeraldForItems(Items.STRING, 20, 12, 15));
        }
    }

    /** A trade only this kind of villager (by home biome) offers: the rest get nothing in that slot. */
    private static net.minecraft.world.entity.npc.VillagerTrades.ItemListing only(
            java.util.Set<net.minecraft.world.entity.npc.VillagerType> types, net.minecraft.world.entity.npc.VillagerTrades.ItemListing listing) {
        return (entity, random) -> entity instanceof net.minecraft.world.entity.npc.Villager villager
                && types.contains(villager.getVillagerData().getType()) ? listing.getOffer(entity, random) : null;
    }

    /** Biome flavour: what a villager sells and buys depends on the land it comes from. */
    private static void biomeFlavour(VillagerTradesEvent event) {
        var trades = event.getTrades();
        var cold = java.util.Set.of(net.minecraft.world.entity.npc.VillagerType.SNOW, net.minecraft.world.entity.npc.VillagerType.TAIGA);
        var dry = java.util.Set.of(net.minecraft.world.entity.npc.VillagerType.DESERT, net.minecraft.world.entity.npc.VillagerType.SAVANNA);
        var wet = java.util.Set.of(net.minecraft.world.entity.npc.VillagerType.SWAMP, net.minecraft.world.entity.npc.VillagerType.JUNGLE);
        var plains = java.util.Set.of(net.minecraft.world.entity.npc.VillagerType.PLAINS);
        if (event.getType() == VillagerProfession.FARMER) {
            trades.get(2).add(only(cold, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.MAPLE_SYRUP.get()), 3, 1, 8, 5, 0.05F)));
            trades.get(2).add(only(cold, new VillagerTrades.EmeraldForItems(NTItems.CRANBERRY.get(), 12, 12, 5)));
            trades.get(2).add(only(plains, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.BERRY_PIE.get()), 3, 1, 8, 5, 0.05F)));
            trades.get(2).add(only(dry, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.OLIVE.get(), 4), 1, 4, 12, 5, 0.05F)));
            trades.get(3).add(only(dry, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.HONEYED_BERRIES.get()), 3, 1, 8, 10, 0.05F)));
            trades.get(3).add(only(wet, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.FORAGERS_STEW.get()), 3, 1, 8, 10, 0.05F)));
        } else if (event.getType() == VillagerProfession.SHEPHERD) {
            trades.get(3).add(only(plains, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.LAVENDER_WREATH.get()), 4, 1, 6, 10, 0.05F)));
            trades.get(3).add(only(dry, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.GOLDENROD_WREATH.get()), 4, 1, 6, 10, 0.05F)));
            trades.get(3).add(only(cold, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.HEATHER_WREATH.get()), 4, 1, 6, 10, 0.05F)));
        } else if (event.getType() == VillagerProfession.LEATHERWORKER) {
            trades.get(2).add(only(cold, new VillagerTrades.EmeraldForItems(NTItems.BEAR_CLAW.get(), 4, 12, 8)));
        } else if (event.getType() == VillagerProfession.FISHERMAN) {
            trades.get(2).add(only(wet, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.HONEYED_BERRIES.get()), 3, 1, 8, 5, 0.05F)));
        }
    }

    private static Item randomTemplate(RandomSource random) {
        List<Item> templates = new ArrayList<>();
        NTItems.GOLEM_TRIM_TEMPLATES.values().forEach(t -> templates.add(t.get()));
        return pick(templates, random);
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        if (net.candyperfumeboy.novamterram.Config.ENABLE_GOLEM_AND_GOURD_TRADES.get()) {
            event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.WHITE_PUMPKIN.get()), 2, 1, 8, 1, 0.05F));
            event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.STRIPED_SQUASH.get()), 2, 1, 8, 1, 0.05F));
            event.getRareTrades().add((entity, random) -> new BasicItemListing(
                    12, new ItemStack(randomTemplate(random)), 2, 1, 0.05F).getOffer(entity, random));
        }
        // from the newest biomes
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.CRANBERRY.get(), 4), 1, 4, 12, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.CRANBERRY_BUSH.get()), 3, 1, 8, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.JOSHUA_SAPLING.get()), 4, 1, 8, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.YUCCA.get(), 2), 1, 2, 12, 1, 0.05F));
        // rare flowers from far-off biomes
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.BLUEBELL.get(), 3), 1, 3, 12, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.FROSTBELL.get(), 2), 1, 2, 12, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.TRILLIUM.get(), 2), 1, 2, 12, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.GLACIER_LILY.get(), 2), 1, 2, 12, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.COLUMBINE_TEA.get()), 3, 1, 6, 1, 0.05F));
        event.getGenericTrades().add((entity, random) -> new BasicItemListing(
                5, new ItemStack(pick(roughGems(), random), 2), 6, 1, 0.05F).getOffer(entity, random));
        event.getRareTrades().add((entity, random) -> new BasicItemListing(
                10, new ItemStack(pick(cutGems(), random)), 3, 1, 0.05F).getOffer(entity, random));
        event.getRareTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.CONEFLOWER_TEA.get()), 5, 1, 4, 1, 0.05F));
        event.getRareTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.FROSTBELL_TEA.get()), 5, 1, 4, 1, 0.05F));
    }
}
