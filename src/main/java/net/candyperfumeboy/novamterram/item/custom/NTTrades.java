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
 * Gives the mod's herbs, flowers and teas a place in villager and wandering trader trades, and masons sell the mod's polished rocks.
 */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class NTTrades {

    /** The villages this mod adds; the cartographer's map points at the nearest of them. */
    private static final net.minecraft.tags.TagKey<net.minecraft.world.level.levelgen.structure.Structure> VILLAGE_MAPS =
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "on_village_maps"));

    /** Fletchers sell the local wood: logs and saplings of the trees that grow where their village stands. */
    private static void regionalWood(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.FLETCHER) return;
        var trades = event.getTrades();
        var taiga = java.util.Set.of(net.minecraft.world.entity.npc.VillagerType.TAIGA, net.minecraft.world.entity.npc.VillagerType.SNOW);
        var swamp = java.util.Set.of(net.minecraft.world.entity.npc.VillagerType.SWAMP);
        var savanna = java.util.Set.of(net.minecraft.world.entity.npc.VillagerType.SAVANNA);
        var plains = java.util.Set.of(net.minecraft.world.entity.npc.VillagerType.PLAINS);
        wood(trades, taiga, NTBlocks.RED_SPRUCE, 2);
        wood(trades, taiga, NTBlocks.MAPLE, 3);
        wood(trades, swamp, NTBlocks.WILLOW, 2);
        wood(trades, swamp, NTBlocks.ALDER, 3);
        wood(trades, swamp, NTBlocks.CYPRESS, 4);
        wood(trades, savanna, NTBlocks.MIOMBO, 2);
        wood(trades, plains, NTBlocks.POPLAR, 2);
        wood(trades, plains, NTBlocks.HICKORY, 3);
    }

    private static void wood(it.unimi.dsi.fastutil.ints.Int2ObjectMap<List<VillagerTrades.ItemListing>> trades,
                             java.util.Set<net.minecraft.world.entity.npc.VillagerType> types, net.candyperfumeboy.novamterram.block.NTWoodSet set, int level) {
        trades.get(level).add(only(types, new VillagerTrades.ItemsForEmeralds(new ItemStack(set.log.get(), 4), 1, 4, 12, level * 5, 0.05F)));
        trades.get(level).add(only(types, new VillagerTrades.ItemsForEmeralds(new ItemStack(set.sapling.get()), 3, 1, 8, level * 5, 0.05F)));
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        biomeFlavour(event);
        regionalWood(event);
        villageTrades(event);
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
        } else if (event.getType() == VillagerProfession.CARTOGRAPHER) {
            // reed paper: cartographers already buy paper, and cattail presses into it
            event.getTrades().get(2).add(new VillagerTrades.EmeraldForItems(NTBlocks.CATTAIL.get(), 16, 12, 5));
            // a map to the nearest village of ours, the way vanilla cartographers sell maps to its structures
            event.getTrades().get(3).add(new VillagerTrades.TreasureMapForEmeralds(8, VILLAGE_MAPS, "filled_map.novamterram.village",
                    net.minecraft.world.level.saveddata.maps.MapDecorationTypes.TARGET_X, 12, 8));
        } else if (event.getType() == VillagerProfession.CLERIC) {
            var trades = event.getTrades();
            trades.get(1).add(new VillagerTrades.EmeraldForItems(NTBlocks.SUNDEW.get(), 10, 12, 2));
            trades.get(3).add(new VillagerTrades.EmeraldForItems(NTBlocks.RED_ALOE.get(), 10, 12, 10));
            trades.get(2).add(new VillagerTrades.EmeraldForItems(NTBlocks.SILVER_SAGE.get(), 10, 12, 5));
            trades.get(3).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.SAGE_TEA.get()), 3, 1, 8, 10, 0.05F));
            trades.get(4).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.LAVENDER_TEA.get()), 2, 1, 8, 15, 0.05F));
        } else if (event.getType() == VillagerProfession.MASON) {
            var trades = event.getTrades();
            // masons sell polished blocks of the mod's rocks
            trades.get(3).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.MARBLE.polished.get(), 4), 1, 4, 12, 15, 0.05F));
            trades.get(3).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.SLATE.polished.get(), 4), 1, 4, 12, 15, 0.05F));
            trades.get(4).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.LIMESTONE.polished.get(), 4), 1, 4, 12, 20, 0.05F));
            trades.get(4).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.TRAVERTINE.polished.get(), 4), 1, 4, 12, 20, 0.05F));
        } else if (event.getType() == VillagerProfession.SHEPHERD) {
            event.getTrades().get(1).add(new VillagerTrades.EmeraldForItems(NTBlocks.COTTON_GRASS.get(), 14, 16, 2));
            event.getTrades().get(2).add(new VillagerTrades.EmeraldForItems(NTBlocks.HEATHER.get(), 12, 12, 5));
            event.getTrades().get(3).add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.GOAT_BELL.get()), 5, 1, 6, 10, 0.05F));
            event.getTrades().get(4).add(new VillagerTrades.EmeraldForItems(Items.STRING, 20, 12, 15));
        }
    }

    // ---------------------------------------------------------------------------------------------------
    //  Village trades (update 115). Every village family has its own identity: its masons sell the stone it
    //  is built of, its shepherds sell its dyes, banner and crest pattern, and its farmers trade its fruit.
    //  Villagers are matched by the biome they stand in when their trades are generated (inside the village),
    //  because several families share one vanilla villager type.
    // ---------------------------------------------------------------------------------------------------
    private record Family(String id, java.util.List<net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome>> biomes,
                          net.minecraft.world.item.DyeColor base, net.minecraft.world.item.DyeColor crest,
                          net.minecraft.world.item.DyeColor dyeA, net.minecraft.world.item.DyeColor dyeB,
                          java.util.function.Supplier<net.minecraft.world.level.block.Block[]> stone) {
    }

    private static net.minecraft.world.level.block.Block[] stoneOf(net.candyperfumeboy.novamterram.block.NTRockSet rock) {
        return new net.minecraft.world.level.block.Block[]{rock.cobble.get(), rock.polished.get(), rock.bricks.get(), rock.chiseled.get()};
    }

    private static java.util.List<Family> families;

    private static java.util.List<Family> families() {
        if (families == null) {
            families = java.util.List.of(
                    new Family("blue_spruce", java.util.List.of(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.BLUE_GROVE),
                            net.minecraft.world.item.DyeColor.LIGHT_BLUE, net.minecraft.world.item.DyeColor.BLUE,
                            net.minecraft.world.item.DyeColor.LIGHT_BLUE, net.minecraft.world.item.DyeColor.BLUE, () -> stoneOf(NTBlocks.SLATE)),
                    new Family("blackwood", java.util.List.of(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.BLACKWOOD_FOREST),
                            net.minecraft.world.item.DyeColor.BLACK, net.minecraft.world.item.DyeColor.RED,
                            net.minecraft.world.item.DyeColor.BLACK, net.minecraft.world.item.DyeColor.GRAY, () -> stoneOf(NTBlocks.SLATE)),
                    new Family("autumnal", java.util.List.of(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.AUTUMNAL_TAIGA),
                            net.minecraft.world.item.DyeColor.BROWN, net.minecraft.world.item.DyeColor.ORANGE,
                            net.minecraft.world.item.DyeColor.ORANGE, net.minecraft.world.item.DyeColor.BROWN, () -> stoneOf(NTBlocks.SLATE)),
                    new Family("miombo", java.util.List.of(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.MIOMBO_WOODLAND),
                            net.minecraft.world.item.DyeColor.YELLOW, net.minecraft.world.item.DyeColor.BROWN,
                            net.minecraft.world.item.DyeColor.YELLOW, net.minecraft.world.item.DyeColor.ORANGE, () -> stoneOf(NTBlocks.SERPENTINITE)),
                    new Family("piedmont", java.util.List.of(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.PIEDMONT),
                            net.minecraft.world.item.DyeColor.GREEN, net.minecraft.world.item.DyeColor.WHITE,
                            net.minecraft.world.item.DyeColor.GREEN, net.minecraft.world.item.DyeColor.WHITE, () -> stoneOf(NTBlocks.GNEISS)),
                    new Family("ozark", java.util.List.of(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.OZARK_FOREST),
                            net.minecraft.world.item.DyeColor.LIGHT_GRAY, net.minecraft.world.item.DyeColor.GREEN,
                            net.minecraft.world.item.DyeColor.LIGHT_GRAY, net.minecraft.world.item.DyeColor.GREEN, () -> stoneOf(NTBlocks.LIMESTONE)),
                    new Family("willow", java.util.List.of(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.WILLOW_BOTTOMLAND),
                            net.minecraft.world.item.DyeColor.LIME, net.minecraft.world.item.DyeColor.GREEN,
                            net.minecraft.world.item.DyeColor.LIME, net.minecraft.world.item.DyeColor.GREEN, () -> stoneOf(NTBlocks.SHALE)),
                    new Family("jungle", java.util.List.of(net.minecraft.world.level.biome.Biomes.JUNGLE, net.minecraft.world.level.biome.Biomes.BAMBOO_JUNGLE,
                            net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.KARST_JUNGLE),
                            net.minecraft.world.item.DyeColor.GREEN, net.minecraft.world.item.DyeColor.LIME,
                            net.minecraft.world.item.DyeColor.LIME, net.minecraft.world.item.DyeColor.CYAN, () -> stoneOf(NTBlocks.LIMESTONE)),
                    new Family("rainforest", java.util.List.of(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.RAINFOREST),
                            net.minecraft.world.item.DyeColor.CYAN, net.minecraft.world.item.DyeColor.GREEN,
                            net.minecraft.world.item.DyeColor.CYAN, net.minecraft.world.item.DyeColor.GREEN, () -> stoneOf(NTBlocks.SHALE)),
                    new Family("sparse_jungle", java.util.List.of(net.minecraft.world.level.biome.Biomes.SPARSE_JUNGLE),
                            net.minecraft.world.item.DyeColor.LIME, net.minecraft.world.item.DyeColor.ORANGE,
                            net.minecraft.world.item.DyeColor.LIME, net.minecraft.world.item.DyeColor.ORANGE, () -> stoneOf(NTBlocks.LIMESTONE)),
                    new Family("monsoon", java.util.List.of(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.MONSOON_FOREST),
                            net.minecraft.world.item.DyeColor.GRAY, net.minecraft.world.item.DyeColor.CYAN,
                            net.minecraft.world.item.DyeColor.PINK, net.minecraft.world.item.DyeColor.MAGENTA, () -> stoneOf(NTBlocks.SHALE)),
                    new Family("bayou", java.util.List.of(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.CYPRESS_FEN),
                            net.minecraft.world.item.DyeColor.GRAY, net.minecraft.world.item.DyeColor.GREEN,
                            net.minecraft.world.item.DyeColor.GREEN, net.minecraft.world.item.DyeColor.BROWN, () -> stoneOf(NTBlocks.TRAVERTINE)),
                    new Family("swamp", java.util.List.of(net.minecraft.world.level.biome.Biomes.SWAMP),
                            net.minecraft.world.item.DyeColor.BROWN, net.minecraft.world.item.DyeColor.LIME,
                            net.minecraft.world.item.DyeColor.BROWN, net.minecraft.world.item.DyeColor.GREEN, () -> stoneOf(NTBlocks.SOAPSTONE)),
                    new Family("amber_sands", java.util.List.of(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.AMBER_SANDS),
                            net.minecraft.world.item.DyeColor.ORANGE, net.minecraft.world.item.DyeColor.YELLOW,
                            net.minecraft.world.item.DyeColor.ORANGE, net.minecraft.world.item.DyeColor.YELLOW,
                            () -> new net.minecraft.world.level.block.Block[]{NTBlocks.AMBER_SANDSTONE.get(), NTBlocks.CUT_AMBER_SANDSTONE.get(),
                                    NTBlocks.SMOOTH_AMBER_SANDSTONE.get(), NTBlocks.CHISELED_AMBER_SANDSTONE.get()}));
        }
        return families;
    }

    /** A trade only villagers standing in one of these biomes offer. */
    private static VillagerTrades.ItemListing inBiomes(java.util.List<net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome>> biomes,
                                                      VillagerTrades.ItemListing listing) {
        return (entity, random) -> {
            var here = entity.level().getBiome(entity.blockPosition());
            for (var key : biomes) {
                if (here.is(key)) return listing.getOffer(entity, random);
            }
            return null;
        };
    }

    /** The village's own banner (its base colour with its crest on top), sold for emeralds. */
    private static VillagerTrades.ItemListing crestBanner(Family family) {
        return (entity, random) -> {
            var patterns = entity.level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BANNER_PATTERN);
            var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BANNER_PATTERN,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, family.id()));
            var holder = patterns.getHolder(key);
            Item bannerItem = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                    net.minecraft.resources.ResourceLocation.withDefaultNamespace(family.base().getName() + "_banner"));
            if (holder.isEmpty()) return null;
            ItemStack banner = new ItemStack(bannerItem);
            banner.set(net.minecraft.core.component.DataComponents.BANNER_PATTERNS,
                    new net.minecraft.world.level.block.entity.BannerPatternLayers(java.util.List.of(
                            new net.minecraft.world.level.block.entity.BannerPatternLayers.Layer(holder.get(), family.crest()))));
            return new net.minecraft.world.item.trading.MerchantOffer(
                    new net.minecraft.world.item.trading.ItemCost(Items.EMERALD, 3), banner, 12, 15, 0.05F);
        };
    }

    private static void villageTrades(VillagerTradesEvent event) {
        var trades = event.getTrades();
        VillagerProfession job = event.getType();
        for (Family family : families()) {
            var here = family.biomes();
            if (job == VillagerProfession.MASON) {
                // the stone the village is built of: cobble, polished, bricks, chiselled
                trades.get(2).add(inBiomes(here, (entity, random) -> offer(family.stone().get()[0], 8, 1, 16, 5)));
                trades.get(3).add(inBiomes(here, (entity, random) -> offer(family.stone().get()[1], 4, 1, 12, 10)));
                trades.get(4).add(inBiomes(here, (entity, random) -> offer(family.stone().get()[2], 4, 1, 12, 15)));
                trades.get(5).add(inBiomes(here, (entity, random) -> offer(family.stone().get()[3], 2, 1, 12, 30)));
            } else if (job == VillagerProfession.SHEPHERD) {
                // regional dyes, the village's own banner and, late on, its crest pattern for the loom
                trades.get(2).add(inBiomes(here, new VillagerTrades.ItemsForEmeralds(
                        new ItemStack(net.minecraft.world.item.DyeItem.byColor(family.dyeA()), 4), 1, 4, 16, 5, 0.05F)));
                trades.get(3).add(inBiomes(here, new VillagerTrades.ItemsForEmeralds(
                        new ItemStack(net.minecraft.world.item.DyeItem.byColor(family.dyeB()), 4), 1, 4, 16, 10, 0.05F)));
                trades.get(4).add(inBiomes(here, crestBanner(family)));
                trades.get(5).add(inBiomes(here, new VillagerTrades.ItemsForEmeralds(
                        new ItemStack(NTItems.VILLAGE_PATTERNS.get(family.id()).get()), 8, 1, 3, 30, 0.05F)));
            }
        }
        if (job == VillagerProfession.CLERIC || job == VillagerProfession.LEATHERWORKER || job == VillagerProfession.FLETCHER) {
            // the swamp folk (update 128): herbs for the cleric, feathers and nests for the rest
            var wet = java.util.List.of(net.minecraft.world.level.biome.Biomes.SWAMP, net.minecraft.world.level.biome.Biomes.MANGROVE_SWAMP,
                    net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.CYPRESS_FEN);
            if (job == VillagerProfession.CLERIC) {
                trades.get(1).add(inBiomes(wet, new VillagerTrades.EmeraldForItems(NTBlocks.NIGHTSHADE.get(), 12, 16, 2)));
                trades.get(2).add(inBiomes(wet, new VillagerTrades.EmeraldForItems(NTBlocks.BELLADONNA.get(), 10, 16, 5)));
                trades.get(3).add(inBiomes(wet, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.GLOWCAP.get(), 3), 2, 3, 12, 10, 0.05F)));
                trades.get(4).add(inBiomes(wet, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.DEATHCAP.get(), 2), 3, 2, 8, 15, 0.05F)));
            } else if (job == VillagerProfession.FLETCHER) {
                trades.get(2).add(inBiomes(wet, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.OWL_NEST.get()), 3, 1, 8, 5, 0.05F)));
            } else {
                trades.get(2).add(inBiomes(wet, new VillagerTrades.EmeraldForItems(Items.FEATHER, 24, 16, 2)));
            }
        }
        if (job == VillagerProfession.FARMER) {
            var berryBiomes = java.util.List.of(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.BLUE_GROVE);
            var huckleBiomes = java.util.List.of(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.BLACKWOOD_FOREST,
                    net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.OZARK_FOREST,
                    net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.PIEDMONT,
                    net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.AUTUMNAL_TAIGA);
            var tropics = java.util.List.of(net.minecraft.world.level.biome.Biomes.JUNGLE, net.minecraft.world.level.biome.Biomes.BAMBOO_JUNGLE,
                    net.minecraft.world.level.biome.Biomes.SPARSE_JUNGLE, net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.KARST_JUNGLE,
                    net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.RAINFOREST, net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.MONSOON_FOREST);
            // blueberry country: buy the berries, sell jam and pie
            trades.get(1).add(inBiomes(berryBiomes, new VillagerTrades.EmeraldForItems(NTItems.BLUEBERRY.get(), 14, 16, 2)));
            trades.get(2).add(inBiomes(berryBiomes, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.BERRY_JAM.get()), 2, 1, 8, 5, 0.05F)));
            // huckleberry country
            trades.get(1).add(inBiomes(huckleBiomes, new VillagerTrades.EmeraldForItems(NTItems.HUCKLEBERRY.get(), 14, 16, 2)));
            trades.get(2).add(inBiomes(huckleBiomes, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.BERRY_JAM.get()), 2, 1, 8, 5, 0.05F)));
            trades.get(3).add(inBiomes(huckleBiomes, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.BERRY_PIE.get()), 3, 1, 8, 10, 0.05F)));
            // the tropics: buy bananas, sell what is baked or dipped from them
            trades.get(1).add(inBiomes(tropics, new VillagerTrades.EmeraldForItems(NTItems.BANANA.get(), 12, 16, 2)));
            trades.get(2).add(inBiomes(tropics, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.BANANA_BREAD.get()), 2, 1, 8, 5, 0.05F)));
            trades.get(3).add(inBiomes(tropics, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.CHOCOLATE_BANANA.get()), 2, 1, 8, 10, 0.05F)));
            trades.get(4).add(inBiomes(tropics, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.TROPICAL_FRUIT_BOWL.get()), 3, 1, 6, 15, 0.05F)));
        }
    }

    /** emeralds for a number of the block */
    private static net.minecraft.world.item.trading.MerchantOffer offer(net.minecraft.world.level.block.Block block, int count, int emeralds, int uses, int xp) {
        return new net.minecraft.world.item.trading.MerchantOffer(
                new net.minecraft.world.item.trading.ItemCost(Items.EMERALD, emeralds), new ItemStack(block, count), uses, xp, 0.05F);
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
            trades.get(2).add(only(cold, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.BERRY_PIE.get()), 3, 1, 8, 5, 0.05F)));
            trades.get(2).add(only(cold, new VillagerTrades.EmeraldForItems(NTItems.CRANBERRY.get(), 12, 12, 5)));
            trades.get(2).add(only(plains, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.BERRY_PIE.get()), 3, 1, 8, 5, 0.05F)));
            trades.get(2).add(only(dry, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.OLIVE.get(), 4), 1, 4, 12, 5, 0.05F)));
            trades.get(3).add(only(dry, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.HONEYED_BERRIES.get()), 3, 1, 8, 10, 0.05F)));
            trades.get(3).add(only(wet, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.FORAGERS_STEW.get()), 3, 1, 8, 10, 0.05F)));
        } else if (event.getType() == VillagerProfession.LEATHERWORKER) {
            trades.get(2).add(only(cold, new VillagerTrades.EmeraldForItems(NTItems.BEAR_CLAW.get(), 4, 12, 8)));
        } else if (event.getType() == VillagerProfession.FISHERMAN) {
            trades.get(2).add(only(wet, new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.HONEYED_BERRIES.get()), 3, 1, 8, 5, 0.05F)));
        }
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        if (net.candyperfumeboy.novamterram.Config.ENABLE_GOLEM_AND_GOURD_TRADES.get()) {
            event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.WHITE_PUMPKIN.get()), 2, 1, 8, 1, 0.05F));
            event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.STRIPED_SQUASH.get()), 2, 1, 8, 1, 0.05F));
        }
        // the swamps' witch herbs and an owl's nest
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.NIGHTSHADE.get(), 2), 1, 2, 12, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.BELLADONNA.get(), 2), 2, 2, 12, 1, 0.05F));
        event.getRareTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.OWL_NEST.get()), 3, 1, 6, 1, 0.05F));
        // from the newest biomes
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTItems.CRANBERRY.get(), 4), 1, 4, 12, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.CRANBERRY_BUSH.get()), 3, 1, 8, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.JOSHUA_SAPLING.get()), 4, 1, 8, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.YUCCA.get(), 2), 1, 2, 12, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.SAGEBRUSH.get(), 2), 1, 2, 12, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.PAMPAS_GRASS.get(), 2), 1, 2, 12, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.YARETA.get(), 2), 1, 2, 12, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.PUYA.get()), 2, 1, 8, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.SUNDEW.get(), 2), 1, 2, 12, 1, 0.05F));
        // mossy cobbled rock from the mod's own stone
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.SLATE.mossyCobble.get(), 4), 1, 4, 12, 1, 0.05F));
        event.getGenericTrades().add(new VillagerTrades.ItemsForEmeralds(new ItemStack(NTBlocks.LIMESTONE.mossyCobble.get(), 4), 1, 4, 12, 1, 0.05F));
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
