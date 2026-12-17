package net.candyperfumeboy.novamterram.datagen;

import net.candyperfumeboy.novamterram.Config;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.candyperfumeboy.novamterram.entities.variants.NTBoatEntities;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.Util;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.LanguageProvider;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Builds en_us.json when you run datagen.
 *
 * Every block, item, entity and biome gets a name made from its ID, so
 * "purple_myrtle_sapling" becomes "Purple Myrtle Sapling" with nothing to type.
 *
 * You only need to edit this file when:
 *  - a name should be different from its ID: add it to addSpecialNames()
 *  - you add a chat message or subtitle: add it to addText()
 */
public class NTLanguageProvider extends LanguageProvider {

    private final Set<String> named = new HashSet<>();

    public NTLanguageProvider(PackOutput output) {
        super(output, NovamTerram.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        // These two go first, so the automatic names don't replace them
        addSpecialNames();
        addText();

        NTBlocks.BLOCKS.getEntries().forEach(block -> addAutomatic(block.get().getDescriptionId(), block.getId()));
        // Items that place a block (including signs) share the block's name, so they are skipped here
        NTItems.ITEMS.getEntries().forEach(item -> addAutomatic(item.get().getDescriptionId(), item.getId()));
        NTEntities.ENTITY_TYPES.getEntries().forEach(entity -> addAutomatic(entity.get().getDescriptionId(), entity.getId()));
        NTBoatEntities.ENTITY_TYPES.getEntries().forEach(entity -> addAutomatic(entity.get().getDescriptionId(), entity.getId()));
        NTBiomes.ALL.forEach(biome -> addAutomatic(Util.makeDescriptionId("biome", biome.location()), biome.location()));
    }

    private void addSpecialNames() {
        biomeName(NTBiomes.RAINFOREST, "Emerald Rainforest");
        biomeName(NTBiomes.BLUE_GROVE, "Blue Taiga Grove");
        biomeName(NTBiomes.AEGEAN, "Aegean Coast");
        biomeName(NTBiomes.HEATH, "Highland Heath");
        biomeName(NTBiomes.BLACKWOOD_FOREST, "The Blackwoods");
        biomeName(NTBiomes.ROYAL_FOREST, "Royal Grove");
        biomeName(NTBiomes.CYPRESS_FEN, "Cypress Swamp");
        biomeName(NTBiomes.AMBER_SANDS, "Amber Badlands");
        addBlock(NTBlocks.LIGNITE_BLOCK, "Block of Lignite");
        addBlock(NTBlocks.LIGNITE_NETHER_ORE, "Nether Lignite Ore");
        addBlock(NTBlocks.LIGNITE_END_ORE, "End Lignite Ore");
        addItem(NTItems.LIGNITE_COAL, "Lignite");
        NTBlocks.BIRD_FEEDERS.forEach((wood, feeder) -> {
            StringBuilder title = new StringBuilder();
            for (String part : wood.split("_")) title.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1)).append(' ');
            addBlock(feeder, title + "Bird Feeder");
        });
        addItem(NTItems.HEATHER_HONEY, "Heather Honey");
        addItem(NTItems.MYRTLE_BERRY, "Myrtle Berry");
        addItem(NTItems.MYRTLE_TEA, "Myrtle Tea");
        addItem(NTItems.MYRTLE_HONEY, "Myrtle Honey");
        addItem(NTItems.LAVENDER_TEA, "Lavender Tea");
        addItem(NTItems.HEATHER_TEA, "Heather Tea");
        addItem(NTItems.GOLDENROD_TEA, "Goldenrod Tea");
        addItem(NTItems.CONEFLOWER_TEA, "Coneflower Tea");
        addItem(NTItems.COLUMBINE_TEA, "Columbine Tea");
        addItem(NTItems.FROSTBELL_TEA, "Frostbell Tea");
        addItem(NTItems.SAFFRON_TEA, "Saffron Tea");
        addItem(NTItems.SAGE_TEA, "Sage Tea");

        addBlock(NTBlocks.OLIVE_HANGING, "Hanging Olives");
        addBlock(NTBlocks.BANANA_HANGING, "Hanging Bananas");
    }

    private void addText() {
        // Creative tab
        add("creativetab.novam_terram_tab", "Novam Terram");

        addConfigText();

        // Tags (shown by EMI and JEI)
        add("tag.item.novamterram.forage_berries", "Forage Berries");
        add("tag.item.novamterram.goat_forage", "Goat Forage");
        add("tag.item.novamterram.llama_forage", "Llama Forage");
        add("tag.entity_type.novamterram.bear_prey", "Bear Prey");

        // Advancements
        NTAdvancements.TEXT.forEach((id, text) -> {
            add("advancements." + NovamTerram.MOD_ID + "." + id + ".title", text[0]);
            add("advancements." + NovamTerram.MOD_ID + "." + id + ".description", text[1]);
        });

        // Armor trim materials (gems)
        for (String gem : new String[]{"lignite"}) {
            add("trim_material." + NovamTerram.MOD_ID + "." + gem, toTitle(gem) + " Material");
        }
        for (var gem : NTBlocks.GEMS) {
            add("trim_material." + NovamTerram.MOD_ID + "." + gem.name, toTitle(gem.name) + " Material");
        }

        // Ocelot
        // Coat names: shown instead of "Cat" and "Ocelot" (see CatMixin and OcelotMixin)
        String[] ocelotCoats = {"", "White Ocelot", "Grey Ocelot", "Golden Ocelot", "Black Ocelot", "Serval", "Sand Cat", "Snow Leopard",
                "Bobcat", "Jaguar", "Jaguarundi", "Caracal"};
        for (int i = 1; i < ocelotCoats.length; i++) add("ocelot_coat.novamterram." + i, ocelotCoats[i]);
        add("cat_coat.novamterram.saleem", "Saleem");
        add("cat_coat.novamterram.goji", "Goji");
        add("cat_coat.novamterram.pickles", "Pickles");
        add("cat_coat.novamterram.bulleit", "Bulleit");
        for (String coat : NTEntities.MORE_CAT_COATS) {
            StringBuilder name = new StringBuilder();
            for (String word : coat.split("_")) name.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1)).append(' ');
            add("cat_coat.novamterram." + coat, name.toString() + "Cat");
        }
        add("entity.novamterram.ocelot.tame_success", "This ocelot trusts you completely.");
        add("entity.novamterram.ocelot.trust_gained", "This ocelot seems wary of your presence...");
        add("entity.novamterram.ocelot.play", "The ocelot is ready to play!");
        add("entity.novamterram.ocelot.sitting", "The ocelot is now sitting.");
        add("entity.novamterram.ocelot.standing", "The ocelot is now following.");

        // Fox
        add("message.novamterram.fox.trust_success", "This fox trusts you completely.");
        add("message.novamterram.fox.trust_fail", "This fox seems wary of your presence...");

        // Hyena
        add("message.novamterram.hyena.trust_success", "This hyena trusts you completely.");
        add("message.novamterram.hyena.trust_fail", "This hyena seems wary of your presence...");
        add("message.novamterram.hyena.waiting", "Hyena is waiting.");
        add("message.novamterram.hyena.following", "Hyena is following!");

        // Songbird
        add("message.novamterram.songbird.trust_success", "This songbird trusts you completely.");
        add("message.novamterram.songbird.trust_fail", "This songbird seems wary of your presence...");
        add("message.novamterram.songbird.waiting", "Songbird is waiting.");
        add("message.novamterram.songbird.following", "Songbird is following!");
        add("message.novamterram.songbird.gift", "Your songbird brought you a seed.");
        add("message.novamterram.songbird.on_head", "Double-tap sneak to let your songbird hop off.");
        add("message.novamterram.songbird.alarm", "Your songbird is sounding the alarm!");

        // Faun
        add("message.novamterram.faun.trust_success", "This faun trusts you completely.");
        add("message.novamterram.faun.trust_fail", "This faun seems wary of your presence...");
        add("message.novamterram.faun.trust_lost", "The faun no longer trusts you.");
        add("message.novamterram.faun.gift", "A faun left you a gift.");
        add("message.novamterram.faun.alarm", "A faun sounds the alarm!");
        add("message.novamterram.faun.guide_start", "The faun wants to show you something...");
        add("message.novamterram.faun.guide_none", "The faun finds nothing to show you here.");
        add("message.novamterram.faun.guide_wait", "The faun needs to rest before leading you again.");
        add("message.novamterram.faun.guide_done", "The faun has found something!");
        add("message.novamterram.faun.guide_lost", "The faun stopped leading you.");

        // Subtitles
        add("subtitles.entity.novamterram.fox.death_silver", "Silver Fox shatters");
        add("subtitles.entity.novamterram.fox.death_desert", "Desert Fox crumbles");
        add("subtitles.entity.novamterram.faun.ambient", "Faun bleats");
        add("subtitles.entity.novamterram.faun.alert", "Faun sounds alarm");
        add("subtitles.entity.novamterram.songbird.ambient", "Songbird chirps");
        add("subtitles.entity.novamterram.hyena.ambient", "Hyena giggles");
    }

    /** The in-game config screen: readable names and hover text for every setting and section. */
    private void addConfigText() {
        String prefix = Config.KEY_PREFIX;
        add(prefix + "title", "Novam Terram Settings");
        add(prefix + "section.novamterram.common.toml", "Novam Terram Settings");
        add(prefix + "section.novamterram.common.toml.title", "Novam Terram Settings");

        Map<String, String> sections = new LinkedHashMap<>();
        sections.put("biomes", "Biomes");
        sections.put("region", "Biome Frequency");
        sections.put("features", "Features");
        sections.put("terrain", "Terrain and Rocks");
        sections.put("mobs", "Mobs");
        sections.put("rocks", "Rocks");
        sections.put("ores", "Ores");
        sections.forEach((section, title) -> {
            add(prefix + section, title);
            add(prefix + section + ".title", title);
        });

        Config.NAMES.forEach((path, comment) -> {
            String last = path.substring(path.lastIndexOf('.') + 1);
            String name = last.startsWith("enable_") ? last.substring("enable_".length()) : last;
            if (last.equals("overworld_weight")) {
                name = "biome_frequency";
            }
            String title = toTitle(name);
            if (last.startsWith("enable_")) {
                // a biome switch carries the biome's in-game name, so the two always match
                for (var biome : NTBiomes.ALL) {
                    String id = biome.location().getPath();
                    if (name.equals(id) || name.startsWith(id + "_")) {
                        title = biomeTitles.getOrDefault(biome, toTitle(id));
                        break;
                    }
                }
            }
            add(prefix + last, title);
            add(prefix + last + ".tooltip", comment);
        });
    }

    @Override
    public void add(String key, String value) {
        super.add(key, value);
        named.add(key);
    }

    /** The in-game name of every biome that has a special name; the config screen uses the same names. */
    private final Map<net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome>, String> biomeTitles = new LinkedHashMap<>();

    private void biomeName(net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome> biome, String name) {
        biomeTitles.put(biome, name);
        add(Util.makeDescriptionId("biome", biome.location()), name);
    }

    private void addAutomatic(String key, ResourceLocation id) {
        if (!named.contains(key)) {
            add(key, toTitle(id.getPath()));
        }
    }

    /** "stripped_teak_log" -> "Stripped Teak Log" */
    /** "red_cedar" becomes "Red Cedar". */
    static String toTitle(String path) {
        return Arrays.stream(path.split("_"))
                .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(Collectors.joining(" "));
    }
}
