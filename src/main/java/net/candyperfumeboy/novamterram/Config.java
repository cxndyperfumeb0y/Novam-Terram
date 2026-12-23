package net.candyperfumeboy.novamterram;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    /** Every setting's path and its description. The language file is built from this, so the in-game config screen has real names. */
    public static final java.util.Map<String, String> NAMES = new java.util.LinkedHashMap<>();
    public static final String KEY_PREFIX = "novamterram.configuration.";

    private static ModConfigSpec.BooleanValue toggle(String path, String comment, boolean defaultValue) {
        NAMES.put(path, comment);
        String last = path.substring(path.lastIndexOf('.') + 1);
        return BUILDER.comment(comment).translation(KEY_PREFIX + last).define(path, defaultValue);
    }

    // --- BIOME SETTINGS ---

    // Mediterranean & Coastal
    public static final ModConfigSpec.BooleanValue ENABLE_AEGEAN = toggle("biomes.enable_aegean_coast", "Should the Aegean Coast biome generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_MAQUIS = toggle("biomes.enable_maquis", "Should the Maquis biome generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_COASTAL_CHAPARRAL = toggle("biomes.enable_coastal_chaparral", "Should the arid Coastal Chaparral generate?", true);

    // Forests & Woods
    public static final ModConfigSpec.BooleanValue ENABLE_BLUE_GROVE = toggle("biomes.enable_blue_grove", "Should the Blue Taiga Grove generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_ROYAL_FOREST = toggle("biomes.enable_royal_forest", "Should the rare, flowering Royal Forest (Paulownia trees) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_BLUEBELL_WOODS = toggle("biomes.enable_bluebell_woods", "Should the flower-carpeted Bluebell Woods generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_ADIRONDACK_HIGHLANDS = toggle("biomes.enable_adirondack_highlands", "Should the Adirondack Highlands (cold, glaciated boreal mountains with lakes) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_APPALACHIAN_HIGHLANDS = toggle("biomes.enable_appalachian_highlands", "Should the Appalachian Highlands (old, rounded, misty hardwood mountains) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_OZARK_FOREST = toggle("biomes.enable_ozark_forest", "Should the rocky Ozark Hardwood Forest generate?", true);

    // Highlands & Mountains
    public static final ModConfigSpec.BooleanValue ENABLE_ANDEAN_HILLS = toggle("biomes.enable_andean_hills", "Should the Andean Hills biome generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_MATORRAL_HILLS = toggle("biomes.enable_matorral_hills", "Should the Matorral Hills (the dry shrubland on the lower slopes around the Andean Hills) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_SAHEL = toggle("biomes.enable_sahel", "Should the Sahel (the dry transition belt where savanna meets desert) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_PRAIRIE_SCRUB = toggle("biomes.enable_prairie_scrub", "Should the Prairie Scrub (the dry, shrubby fringe where plains start to give way to arid land) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_KARST_JUNGLE = toggle("biomes.enable_karst_jungle", "Should the Karst Jungle (limestone towers rising out of wet jungle) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_FJORD_COAST = toggle("biomes.enable_fjord_coast", "Should the Fjord Coast (cold coast of steep cliffs cut by long flooded channels) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_MELTWATER_BASIN = toggle("biomes.enable_meltwater_basin", "Should the Meltwater Basin (a flat cold outwash basin of glacial pools and gravel) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_JOSHUA_TREE_MESA = toggle("biomes.enable_joshua_tree_mesa", "Should the Joshua Tree Mesa (flat-topped desert mesas with joshua trees) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_CRANBERRY_BOG = toggle("biomes.enable_cranberry_bog", "Should the Cranberry Bog (a cool, flat, wet peat bog) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_MIOMBO_WOODLAND = toggle("biomes.enable_miombo_woodland", "Should the Miombo Woodland (the open woodland belt between jungle and savanna) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_CLOUD_FOREST = toggle("biomes.enable_cloud_forest", "Should the Cloud Forest (the mist-wreathed, moss-hung highland of the wet volcanic islands) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_HEATH = toggle("biomes.enable_heath", "Should the Highland Heath generate?", true);


    // Taigas & Cold Biomes
    public static final ModConfigSpec.BooleanValue ENABLE_AUTUMNAL_TAIGA = toggle("biomes.enable_autumnal_taiga", "Should the Autumnal Taiga (Orange/Yellow Pines) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_THAW_MEADOWS = toggle("biomes.enable_thaw_meadows", "Should the Thaw Meadows (melting snow, first spring flowers) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_SILVERBIRCH_TAIGA = toggle("biomes.enable_silverbirch_taiga", "Should the Silverbirch Taiga (weeping, stool and ghost birches) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_LARCH_MUSKEG = toggle("biomes.enable_larch_muskeg", "Should the Larch Muskeg (a cold peat bog of gold larches) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_BLACKWOOD_FOREST = toggle("biomes.enable_blackwood_forest", "Should the Blackwood Forest (a dark red spruce and black pine wood full of lakes, mushrooms and berries) generate?", true);

    // Wetlands & Rivers
    public static final ModConfigSpec.BooleanValue ENABLE_MIRROR_MIRE = toggle("biomes.enable_mirror_mire", "Should the Mirror Mire generate as a rare heart within Blue Groves?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_CYPRESS_FEN = toggle("biomes.enable_cypress_fen", "Should the Cypress Fen biome generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_MONSOON_FOREST = toggle("biomes.enable_monsoon_forest", "Should the Monsoon Forest (a hot, very wet forest where vanilla would only place desert) generate?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_MORAINE_HILLS = toggle("biomes.enable_moraine_hills", "Should the Moraine Hills (the glacial foothills below the Adirondack Highlands) generate?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_PIEDMONT = toggle("biomes.enable_piedmont", "Should the Piedmont (the hardwood foothills below the Appalachian Highlands) generate?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_COASTAL_DUNES = toggle("biomes.enable_coastal_dunes", "Should the Coastal Dunes (the warm-climate beach) generate?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_TIDAL_FLATS = toggle("biomes.enable_tidal_flats", "Should the Tidal Flats (the temperate-climate muddy shore) generate?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_WILLOW_BOTTOMLAND = toggle("biomes.enable_willow_bottomland", "Should the Willow Bottomland (a floodplain ribbon along temperate rivers) generate?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_ALDER_CARR = toggle("biomes.enable_alder_carr", "Should the Alder Carr (a wet woodland ribbon along cold rivers) generate?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_RIVERINE_OASIS = toggle("biomes.enable_riverine_oasis", "Should the narrow Riverine Oasis (a green ribbon of groves, reeds and oleander along desert rivers) generate?", true);

    // Exotic & Tropical
    public static final ModConfigSpec.BooleanValue ENABLE_RAINFOREST = toggle("biomes.enable_rainforest", "Should the Emerald Rainforest generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_SAFFRON_GROVE = toggle("biomes.enable_saffron_grove", "Should the humid, orange-hazed Saffron Grove generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_MYRTLE_FIELDS = toggle("biomes.enable_myrtle_fields", "Should the flowering Myrtle Fields generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_FUNGAL_REACH = toggle("biomes.enable_fungal_reach", "Should the vertical, misty Fungal Reach generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_AMBER_SANDS = toggle("biomes.enable_amber_sands", "Should the rare, crystalline Amber Sands generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_CALDERA_GROTTO = toggle("biomes.enable_caldera_grotto", "Should the Caldera Grotto generate?", true);

    // --- REGION SETTINGS ---

    public static final ModConfigSpec.IntValue OVERWORLD_REGION_WEIGHT = BUILDER
            .comment("How often Novam Terram biomes appear compared with vanilla biomes. Higher means more of ours. 0 turns them all off.")
            .translation(KEY_PREFIX + "overworld_weight")
            .defineInRange("region.overworld_weight", 10, 0, 100);
    static { NAMES.put("region.overworld_weight", "How often Novam Terram biomes appear compared with vanilla biomes. Higher means more of ours. 0 turns them all off."); }

    // --- FEATURE SETTINGS ---
    // These switch whole groups of decorations on or off. They are checked while chunks generate, so they only
    // change chunks that have not been created yet (use a new world or fresh chunks to see the difference).

    public static final ModConfigSpec.BooleanValue ENABLE_CUSTOM_TREES = toggle("features.enable_custom_trees",
            "Should our hand-built trees generate (frosted spruce, Fraser fir, rhododendron, paulownia, cypress and the rest)? Turning this off leaves the biomes treeless apart from vanilla trees.", true);

    public static final ModConfigSpec.BooleanValue ENABLE_CUSTOM_PLANTS = toggle("features.enable_custom_plants",
            "Should our flowers, shrubs, ferns, berries and ground cover generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_LANDFORMS = toggle("features.enable_landforms",
            "Should our rock features generate: boulders, arches, hoodoos, spires, cairns, dens, bones, petrified cacti and cliffs?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_WATER_FEATURES = toggle("features.enable_water_features",
            "Should our ponds, tarns, springs, sinkholes, oases and streams generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_ORES = toggle("features.enable_ores",
            "Should our ores and gems generate underground?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_GOURD_GOLEMS = toggle("features.enable_gourd_golems",
            "Do carved white pumpkins, striped squashes and their jack-o'-lanterns bring snow golems to life?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_DISPENSER_SHEARS = toggle("features.enable_dispenser_shears",
            "Can dispensers with shears carve our gourds and take gourd heads off snow golems?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_GOLEM_AND_GOURD_TRADES = toggle("features.enable_golem_and_gourd_trades",
            "Do villagers and the wandering trader trade gourds and what is made of them?", true);

    // --- TERRAIN SETTINGS ---

    public static final ModConfigSpec.BooleanValue ENABLE_BIOME_ROCKS = toggle("terrain.enable_biome_rocks",
            "Should biomes replace their stone with their own rock (marble, limestone, slate, gneiss and so on)? This is read when the game starts, so restart after changing it.", true);

    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_BIOME_ROCKS = toggle("terrain.enable_vanilla_biome_rocks",
            "Should some vanilla biomes (plains, taiga, jungle, peaks and others) also get our rocks below the surface? This is read when the game starts, so restart after changing it.", true);

    // --- MOBS: natural spawning of each new mob. Spawn eggs and commands still work. ---
    public static final ModConfigSpec.BooleanValue ENABLE_SILVER_FOX = toggle("mobs.enable_silver_fox", "Should silver foxes spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_DESERT_FOX = toggle("mobs.enable_desert_fox", "Should desert foxes spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_HYENA = toggle("mobs.enable_hyena", "Should hyenas spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_FAUN = toggle("mobs.enable_faun", "Should fauns (the shy forest deer) spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_SONGBIRD = toggle("mobs.enable_songbird", "Should songbirds spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_SPECTACLED_BEAR = toggle("mobs.enable_spectacled_bear", "Should spectacled bears spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_SUN_BEAR = toggle("mobs.enable_sun_bear", "Should sun bears spawn naturally in the jungles?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_BROWN_BEAR = toggle("mobs.enable_brown_bear", "Should brown bears spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_DOLPHIN_BEHAVIOURS = toggle("mobs.enable_dolphin_behaviours", "Should dolphins form pods that leap together, rescue drowning swimmers, hunt wild fish and sometimes bring gifts?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_OTTER = toggle("mobs.enable_otter", "Should otters spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_RIVER_DOLPHIN = toggle("mobs.enable_river_dolphin", "Should the rare pink river dolphin spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_NEW_FISH = toggle("mobs.enable_new_fish", "Should the mod's fish (pike, perch, arapaima, sardine, clownfish and the 22 regional freshwater and sea fish) spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_SEAL = toggle("mobs.enable_seal", "Should seals spawn naturally?", true);

    // --- MOB BEHAVIOURS: what Novam Terram adds to the vanilla animals. Each one can be switched off on its own. ---
    public static final ModConfigSpec.BooleanValue ENABLE_GOAT_BEHAVIOURS = toggle("mobs.enable_goat_behaviours", "Should goats have herd behaviour, the goat bell, feeding, charging and their feud with spectacled bears?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_CAMEL_BEHAVIOURS = toggle("mobs.enable_camel_behaviours", "Should camels herd behind a leader, bolt together when one is hit, rest in the midday heat and drop leather?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_WILD_CAMELS = toggle("mobs.enable_wild_camels", "Do camels spawn naturally in deserts, badlands and the dry biomes of this mod? (Village camels are not affected.)", true);
    public static final ModConfigSpec.BooleanValue ENABLE_CAMEL_GEAR = toggle("mobs.enable_camel_gear", "Can a saddled camel wear horse armour (right click it with leather, iron, gold or diamond horse armour; sneak with an empty hand to take it off)?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_EQUINE_BEHAVIOURS = toggle("mobs.enable_equine_behaviours", "Should wild horses, donkeys and mules herd behind a leader, bolt together when one is hurt, and should natural horses get biome coats?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_ANIMAL_ROUTINES = toggle("mobs.enable_animal_routines", "Should wild cows, sheep, goats, pigs, horses and camels have a daily routine: sheltering from rain, drinking at water at dusk, and goats climbing high rock at dawn?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_LLAMA_BEHAVIOURS = toggle("mobs.enable_llama_behaviours", "Should llamas have biome coats, herd defence, spitting and forage behaviour?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_RABBIT_BEHAVIOURS = toggle("mobs.enable_rabbit_behaviours", "Should rabbits dig and use burrows?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_WILD_CATS = toggle("mobs.enable_wild_cats", "Do wild cats (ocelots in the coats of servals, sand cats, snow leopards, bobcats, jaguars, jaguarundis and caracals) also live outside the jungle: in savannas, deserts, badlands, cold lands, mountains, forests and wetlands?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_PARROT_BEHAVIOURS = toggle("mobs.enable_parrot_behaviours", "Should parrots have the extra shoulder and feeding behaviour?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_OCELOT_BEHAVIOURS = toggle("mobs.enable_ocelot_behaviours", "Should ocelots have the extra taming, trust and household behaviour?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_PANDA_BEHAVIOURS = toggle("mobs.enable_panda_behaviours", "Should pandas have the extra behaviour?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_POLAR_BEAR_BEHAVIOURS = toggle("mobs.enable_polar_bear_behaviours", "Should polar bears have the extra behaviour (cubs, feeding, fishing)?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_HORSE_TRAMPLING = toggle("mobs.enable_horse_trampling", "Should horses trample the things in front of them?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_MOB_COATS = toggle("mobs.enable_mob_coats", "Should turtles, wolves and wild sheep get biome coats?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_FOX_BEHAVIOURS = toggle("mobs.enable_fox_behaviours", "Should foxes (vanilla and ours) have the sit, follow and trust behaviour?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_SONGBIRD_PREDATION = toggle("mobs.enable_songbird_predation", "Should wild foxes and ocelots hunt songbirds?", true);

    // --- ROCKS: each of our stones. Switching one off stops it forming in the ground, in boulders and rock bodies, and its ores
    // (the blocks and recipes stay in the game). Read when the game starts and when the world's data is generated: restart, then make a NEW world. ---
    public static final java.util.List<String> ROCK_NAMES = java.util.List.of("marble", "limestone", "slate", "serpentinite", "rhyolite",
            "gneiss", "travertine", "chalk", "shale", "soapstone");
    private static final java.util.Map<String, ModConfigSpec.BooleanValue> ROCKS = new java.util.LinkedHashMap<>();
    static {
        for (String rock : ROCK_NAMES) {
            ROCKS.put(rock, toggle("rocks.enable_" + rock, "Should " + rock + " generate in the world?", true));
        }
    }

    /** True if the named rock may generate. */
    public static boolean rockEnabled(String name) {
        ModConfigSpec.BooleanValue value = ROCKS.get(name);
        return value == null || value.get();
    }

    // --- ORES: each gem's ores, and lignite. ---
    public static final java.util.List<String> GEM_NAMES = java.util.List.of("opal", "iolite", "kyanite", "jadeite", "rhodochrosite",
            "peridot", "garnet", "tourmaline", "moonstone", "turquoise", "fluorite");
    private static final java.util.Map<String, ModConfigSpec.BooleanValue> GEMS = new java.util.LinkedHashMap<>();
    static {
        for (String gem : GEM_NAMES) {
            GEMS.put(gem, toggle("ores.enable_" + gem, "Should " + gem + " ore generate in the world?", true));
        }
    }
    public static final ModConfigSpec.BooleanValue ENABLE_LIGNITE = toggle("ores.enable_lignite", "Should lignite ore generate (in the Overworld, the Nether and the End)?", true);

    /** True if the named gem's ores may generate. */
    public static boolean gemEnabled(String name) {
        ModConfigSpec.BooleanValue value = GEMS.get(name);
        return value == null || value.get();
    }

    /**
     * True if the named group of features is switched on. A group can be several names joined with "+", such as
     * "landforms+rock_marble" or "ores+gem_opal": every one of them must be on. Used by the NTPlacementFilter (config mode).
     */
    public static boolean featureEnabled(String group) {
        if (group.indexOf('+') >= 0) {
            for (String part : group.split("\\+")) {
                if (!featureEnabled(part)) return false;
            }
            return true;
        }
        if (group.startsWith("rock_")) return rockEnabled(group.substring(5));
        if (group.startsWith("gem_")) return gemEnabled(group.substring(4));
        if (group.equals("lignite")) return ENABLE_LIGNITE.get();
        return switch (group) {
            case "trees" -> ENABLE_CUSTOM_TREES.get();
            case "plants" -> ENABLE_CUSTOM_PLANTS.get();
            case "landforms" -> ENABLE_LANDFORMS.get();
            case "water" -> ENABLE_WATER_FEATURES.get();
            case "ores" -> ENABLE_ORES.get();
            default -> true;
        };
    }

    static final ModConfigSpec SPEC = BUILDER.build();
}