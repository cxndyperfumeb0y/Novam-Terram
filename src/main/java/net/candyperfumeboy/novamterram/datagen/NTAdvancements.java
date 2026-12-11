package net.candyperfumeboy.novamterram.datagen;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTRockSet;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * The Novam Terram advancement tab: one advancement for each biome, one for finding a gem and one for all of them,
 * the petrified cactus, and the rocks. The titles and descriptions are kept in TEXT so the language file can use them.
 */
public class NTAdvancements implements AdvancementProvider.AdvancementGenerator {
    /** id -> {title, description} */
    public static final Map<String, String[]> TEXT = new LinkedHashMap<>();

    private static final ResourceLocation BACKGROUND = ResourceLocation.withDefaultNamespace("textures/gui/advancements/backgrounds/stone.png");

    /** Biomes that are off by default in the config, so they are not needed for the big biome advancement. */
    private static final List<ResourceKey<Biome>> OPTIONAL_BIOMES = List.of(NTBiomes.GALLERY_FOREST, NTBiomes.FUNGAL_REACH);

    static {
        put("root", "Novam Terram", "A new land lies beyond the old one.");
        put("explorer", "A Whole New World", "Visit every Novam Terram biome that is on by default.");
        put("first_gem", "Something Shiny", "Pick up a gem from the new stone.");
        put("all_gems", "Gemcutter", "Collect every cut gem, from opal to peridot to fluorite.");
        put("rockhound", "Rockhound", "Collect the rough form of every gem before it is cut.");
        put("petrified_cactus", "Stone Thorns", "Collect a petrified cactus from the Amber Sands.");
        put("geologist", "Geologist", "Collect every kind of rock: marble, limestone, slate, serpentinite, rhyolite, gneiss, travertine, chalk, shale and soapstone.");
        for (ResourceKey<Biome> key : NTBiomes.ALL) {
            String name = key.location().getPath();
            put("visit_" + name, toTitle(name), "Visit the " + toTitle(name) + ".");
        }
    }

    @Override
    public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver, ExistingFileHelper helper) {
        HolderLookup.RegistryLookup<Biome> biomes = registries.lookupOrThrow(Registries.BIOME);

        AdvancementHolder root = Advancement.Builder.advancement()
                .display(new ItemStack(NTItems.OPAL.get()), title("root"),
                        description("root"), BACKGROUND, AdvancementType.TASK, false, false, false)
                .addCriterion("tick", PlayerTrigger.TriggerInstance.tick())
                .save(saver, id("root"));

        // --- Biomes ---
        Advancement.Builder allBiomes = Advancement.Builder.advancement();
        for (ResourceKey<Biome> key : NTBiomes.ALL) {
            String name = key.location().getPath();
            String niceName = toTitle(name);
            String advId = "visit_" + name;
            Advancement.Builder.advancement().parent(root)
                    .display(new ItemStack(Items.COMPASS), title(advId),
                            description(advId), null, AdvancementType.TASK, true, true, false)
                    .addCriterion(name, PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inBiome(biomes.getOrThrow(key))))
                    .save(saver, id(advId));
            if (!OPTIONAL_BIOMES.contains(key)) {
                allBiomes.addCriterion(name, PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inBiome(biomes.getOrThrow(key))));
            }
        }
        allBiomes.parent(root)
                .display(new ItemStack(Items.FILLED_MAP), title("explorer"),
                        description("explorer"), null, AdvancementType.CHALLENGE, true, true, false)
                .rewards(net.minecraft.advancements.AdvancementRewards.Builder.experience(200))
                .save(saver, id("explorer"));

        // --- Gems ---
        List<ItemLike> gems = List.of(NTItems.OPAL.get(), NTItems.IOLITE.get(), NTItems.KYANITE.get(),
                NTItems.RHODOCHROSITE.get(), NTItems.JADEITE.get());
        gems = new java.util.ArrayList<>(gems);
        for (var gem : NTBlocks.GEMS) {
            gems.add(gem.cut.get());
        }
        Advancement.Builder firstGem = Advancement.Builder.advancement().parent(root)
                .display(new ItemStack(NTItems.IOLITE.get()), title("first_gem"),
                        description("first_gem"), null, AdvancementType.TASK, true, true, false)
                .requirements(AdvancementRequirements.Strategy.OR);
        for (ItemLike gem : gems) {
            String name = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(gem.asItem()).getPath();
            firstGem.addCriterion(name, InventoryChangeTrigger.TriggerInstance.hasItems(gem));
        }
        AdvancementHolder first = firstGem.save(saver, id("first_gem"));

        Advancement.Builder allGems = Advancement.Builder.advancement().parent(first)
                .display(new ItemStack(NTItems.JADEITE.get()), title("all_gems"),
                        description("all_gems"), null, AdvancementType.CHALLENGE, true, true, false)
                .rewards(net.minecraft.advancements.AdvancementRewards.Builder.experience(100));
        for (ItemLike gem : gems) {
            String name = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(gem.asItem()).getPath();
            allGems.addCriterion(name, InventoryChangeTrigger.TriggerInstance.hasItems(gem));
        }
        AdvancementHolder cutAll = allGems.save(saver, id("all_gems"));

        // Rockhound: the rough gems, straight out of the ground (a different task from cutting them)
        List<ItemLike> rough = new java.util.ArrayList<>(List.of(NTItems.RAW_OPAL.get(), NTItems.RAW_IOLITE.get(), NTItems.RAW_KYANITE.get(),
                NTItems.RAW_RHODOCHROSITE.get(), NTItems.RAW_JADEITE.get()));
        for (var gem : NTBlocks.GEMS) {
            rough.add(gem.raw.get());
        }
        Advancement.Builder rockhound = Advancement.Builder.advancement().parent(first)
                .display(new ItemStack(NTItems.RAW_KYANITE.get()), title("rockhound"),
                        description("rockhound"), null, AdvancementType.CHALLENGE, true, true, false)
                .rewards(net.minecraft.advancements.AdvancementRewards.Builder.experience(100));
        for (ItemLike gem : rough) {
            String name = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(gem.asItem()).getPath();
            rockhound.addCriterion(name, InventoryChangeTrigger.TriggerInstance.hasItems(gem));
        }
        rockhound.save(saver, id("rockhound"));

        // --- Petrified cactus ---
        Advancement.Builder.advancement().parent(root)
                .display(new ItemStack(NTBlocks.PETRIFIED_CACTUS.get()), title("petrified_cactus"),
                        description("petrified_cactus"), null, AdvancementType.TASK, true, true, false)
                .addCriterion("petrified_cactus", InventoryChangeTrigger.TriggerInstance.hasItems(NTBlocks.PETRIFIED_CACTUS.get()))
                .save(saver, id("petrified_cactus"));

        // --- Rocks ---
        Advancement.Builder rocks = Advancement.Builder.advancement().parent(root)
                .display(new ItemStack(NTBlocks.MARBLE.polished.get()), title("geologist"),
                        description("geologist"), null, AdvancementType.GOAL, true, true, false);
        for (NTRockSet rock : NTBlocks.ROCK_SETS) {
            rocks.addCriterion(rock.name, InventoryChangeTrigger.TriggerInstance.hasItems(rock.rock.get()));
        }
        rocks.save(saver, id("geologist"));
    }

    private static String id(String path) {
        return NovamTerram.MOD_ID + ":" + path;
    }

    private static void put(String id, String title, String description) {
        TEXT.put(id, new String[]{title, description});
    }

    private static Component title(String id) {
        return Component.translatable("advancements." + NovamTerram.MOD_ID + "." + id + ".title");
    }

    private static Component description(String id) {
        return Component.translatable("advancements." + NovamTerram.MOD_ID + "." + id + ".description");
    }

    private static String toTitle(String path) {
        StringBuilder out = new StringBuilder();
        for (String part : path.split("_")) {
            if (out.length() > 0) out.append(' ');
            out.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return out.toString();
    }
}
