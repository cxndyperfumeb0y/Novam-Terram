package net.candyperfumeboy.novamterram;

import net.candyperfumeboy.novamterram.worldgen.structure.StructureCatalog;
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

    // =====================================================================================
    //  1. BIOMES: our own biomes. One master switch, then one switch per biome.
    //     Read when a world's biome layout is built: restart the game, then make a NEW world.
    // =====================================================================================

    public static final ModConfigSpec.BooleanValue ENABLE_NEW_BIOMES = toggle("biomes.enable_new_biomes",
            "Master switch for every Novam Terram biome. Turn it off and no new biome generates at all, whatever the switches below say. "
                    + "Read when a world is created, so restart and make a NEW world.", true);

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


    public static final ModConfigSpec.BooleanValue ENABLE_JOSHUA_TREE_MESA = toggle("biomes.enable_joshua_tree_mesa", "Should the Joshua Tree Mesa (flat-topped desert mesas with joshua trees) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_CRANBERRY_BOG = toggle("biomes.enable_cranberry_bog", "Should the Cranberry Bog (a cool, flat, wet peat bog) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_MIOMBO_WOODLAND = toggle("biomes.enable_miombo_woodland", "Should the Miombo Woodland (the open woodland belt between jungle and savanna) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_CLOUD_FOREST = toggle("biomes.enable_cloud_forest", "Should the Cloud Forest (a very rare mist-wreathed, moss-hung highland jungle, found in patches of the ordinary jungle) generate?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_VOLCANIC_JUNGLE = toggle("biomes.enable_volcanic_jungle", "Should the Volcanic Jungle (the green flanks of the wet volcanic islands, between the white-sand shore and the caldera) generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_WHITESAND_SHORE = toggle("biomes.enable_whitesand_shore", "Should the White Sand Shore (the white beach and shallows ringing the wet volcanic islands) generate? Off, the ring is Caldera Grotto instead.", true);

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
    public static final ModConfigSpec.BooleanValue ENABLE_PIEDMONT = toggle("biomes.enable_piedmont", "Should the Piedmont (rolling hardwood countryside of tall poplars, meadow and red clay) generate?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_WILLOW_BOTTOMLAND = toggle("biomes.enable_willow_bottomland", "Should the Willow Bottomland (a floodplain ribbon along temperate rivers) generate?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_ALDER_CARR = toggle("biomes.enable_alder_carr", "Should the Alder Carr (a wet woodland ribbon along cold rivers) generate?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_RIVERINE_OASIS = toggle("biomes.enable_riverine_oasis", "Should the narrow Riverine Oasis (a green ribbon of groves, reeds and oleander along desert rivers) generate?", true);

    // Exotic & Tropical
    public static final ModConfigSpec.BooleanValue ENABLE_RAINFOREST = toggle("biomes.enable_rainforest", "Should the Emerald Rainforest generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_SAFFRON_GROVE = toggle("biomes.enable_saffron_grove", "Should the humid, orange-hazed Saffron Grove generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_MYRTLE_FIELDS = toggle("biomes.enable_myrtle_fields", "Should the flowering Myrtle Fields generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_MUSHROOM_OVERHAUL = toggle("biomes.enable_mushroom_overhaul", "Should mushroom islands be a little larger and more common, with the mod's own mushrooms, plants and mooshrooms?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_FUNGAL_REACH = toggle("biomes.enable_fungal_reach", "Should the Fungal Reach, the glowing mushroom cave under the mushroom islands, generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_CAVE_BIOMES = toggle("biomes.enable_cave_biomes", "Should the nine new cave biomes (Crystal Hollows, Ember Caverns, Dustvault, Ossuary, Flooded Grotto, Glacial Cavern, Slate Galleries, Rootmire and Salt Cavern) generate underground?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_CRYSTAL_HOLLOWS = toggle("biomes.enable_crystal_hollows", "Should the Crystal Hollows (cold or inland caves of amethyst and crystal) generate? (Needs the cave biomes switch above as well.)", true);
    public static final ModConfigSpec.BooleanValue ENABLE_EMBER_CAVERNS = toggle("biomes.enable_ember_caverns", "Should the Ember Caverns (lava halls under hot country and under every volcanic island) generate? (Needs the cave biomes switch above as well.)", true);
    public static final ModConfigSpec.BooleanValue ENABLE_DUSTVAULT = toggle("biomes.enable_dustvault", "Should the Dustvault (dry caves under the hot country) generate? (Needs the cave biomes switch above as well.)", true);
    public static final ModConfigSpec.BooleanValue ENABLE_OSSUARY = toggle("biomes.enable_ossuary", "Should the Ossuary (bone caves under dry, mild country) generate? (Needs the cave biomes switch above as well.)", true);
    public static final ModConfigSpec.BooleanValue ENABLE_FLOODED_GROTTO = toggle("biomes.enable_flooded_grotto", "Should the Flooded Grotto (water-filled caves) generate? (Needs the cave biomes switch above as well.)", true);
    public static final ModConfigSpec.BooleanValue ENABLE_GLACIAL_CAVERN = toggle("biomes.enable_glacial_cavern", "Should the Glacial Cavern (ice caves under cold country) generate? (Needs the cave biomes switch above as well.)", true);
    public static final ModConfigSpec.BooleanValue ENABLE_SLATE_GALLERIES = toggle("biomes.enable_slate_galleries", "Should the Slate Galleries (long slate halls near the coast) generate? (Needs the cave biomes switch above as well.)", true);
    public static final ModConfigSpec.BooleanValue ENABLE_ROOTMIRE = toggle("biomes.enable_rootmire", "Should the Rootmire (root-choked caves under cool, humid country) generate? (Needs the cave biomes switch above as well.)", true);

    public static final ModConfigSpec.BooleanValue ENABLE_AMBER_SANDS = toggle("biomes.enable_amber_sands", "Should the rare, crystalline Amber Sands generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_CALDERA_GROTTO = toggle("biomes.enable_caldera_grotto", "Should the Caldera Grotto generate?", true);


    // =====================================================================================
    //  2. VANILLA BIOME ADDITIONS: what Novam Terram adds to vanilla biomes (trees, plants, rocks, details).
    //     These are checked while chunks generate, so they only change chunks that do not exist yet. Turning a family off
    //     also puts the vanilla trees back where we had replaced them (that part is read when the world loads).
    // =====================================================================================

    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_BIOME_ADDITIONS = toggle("vanilla_biomes.enable_vanilla_additions",
            "Master switch for everything Novam Terram adds to vanilla biomes. Off leaves every vanilla biome as vanilla made it.", true);
    public static final ModConfigSpec.BooleanValue ENABLE_OCEAN_CLIMATES = toggle("vanilla_biomes.enable_ocean_climates",
            "Should oceans match the land beside them: lukewarm ocean beside temperate land, warm ocean beside warm and hot land, cold ocean beside cold land?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_FOREST = toggle("vanilla_biomes.enable_vanilla_forest",
            "Should we add our trees, plants and details to Forest and Flower Forest?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_BIRCH_FOREST = toggle("vanilla_biomes.enable_vanilla_birch_forest",
            "Should we add our trees, plants and details to Birch Forest and Old Growth Birch Forest?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_DARK_FOREST = toggle("vanilla_biomes.enable_vanilla_dark_forest",
            "Should we add our trees, plants and details to Dark Forest?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_PLAINS = toggle("vanilla_biomes.enable_vanilla_plains",
            "Should we add our trees, plants and details to Plains, Sunflower Plains and Snowy Plains?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_MEADOW_AND_GROVE = toggle("vanilla_biomes.enable_vanilla_meadow_and_grove",
            "Should we add our trees, plants and details to Meadow, Grove and Cherry Grove?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_TAIGA = toggle("vanilla_biomes.enable_vanilla_taiga",
            "Should we add our trees, plants and details to the Taigas (Taiga, Snowy Taiga and both Old Growth Taigas)?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_JUNGLE = toggle("vanilla_biomes.enable_vanilla_jungle",
            "Should we add our trees, plants and details to Jungle, Sparse Jungle and Bamboo Jungle?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_SAVANNA = toggle("vanilla_biomes.enable_vanilla_savanna",
            "Should we add our trees, plants and details to Savanna, Savanna Plateau and Windswept Savanna?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_DESERT = toggle("vanilla_biomes.enable_vanilla_desert",
            "Should we add our trees, plants and details to Desert?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_BADLANDS = toggle("vanilla_biomes.enable_vanilla_badlands",
            "Should we add our trees, plants and details to the Badlands (Badlands, Eroded and Wooded)?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_SWAMP = toggle("vanilla_biomes.enable_vanilla_swamp",
            "Should we add our trees, plants and details to Swamp and Mangrove Swamp?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_WINDSWEPT = toggle("vanilla_biomes.enable_vanilla_windswept",
            "Should we add our trees, plants and details to the Windswept Hills, Gravelly Hills and Forest?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_RIVER = toggle("vanilla_biomes.enable_vanilla_river",
            "Should we add our trees, plants and details to River and Frozen River?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_OTHER = toggle("vanilla_biomes.enable_vanilla_other",
            "Should we add our trees, plants and details to every other vanilla biome we touch (peaks, shores, oceans, caves and so on)?", true);

    /** The vanilla biome family (the part after "enable_vanilla_") that a vanilla biome belongs to. */
    private static final java.util.Map<String, String> VANILLA_FAMILY = new java.util.HashMap<>();
    private static final java.util.Map<String, ModConfigSpec.BooleanValue> VANILLA_FAMILY_SWITCH = new java.util.HashMap<>();
    static {
        VANILLA_FAMILY_SWITCH.put("forest", ENABLE_VANILLA_FOREST);
        VANILLA_FAMILY.put("forest", "forest");
        VANILLA_FAMILY.put("flower_forest", "forest");
        VANILLA_FAMILY_SWITCH.put("birch_forest", ENABLE_VANILLA_BIRCH_FOREST);
        VANILLA_FAMILY.put("birch_forest", "birch_forest");
        VANILLA_FAMILY.put("old_growth_birch_forest", "birch_forest");
        VANILLA_FAMILY_SWITCH.put("dark_forest", ENABLE_VANILLA_DARK_FOREST);
        VANILLA_FAMILY.put("dark_forest", "dark_forest");
        VANILLA_FAMILY_SWITCH.put("plains", ENABLE_VANILLA_PLAINS);
        VANILLA_FAMILY.put("plains", "plains");
        VANILLA_FAMILY.put("sunflower_plains", "plains");
        VANILLA_FAMILY.put("snowy_plains", "plains");
        VANILLA_FAMILY_SWITCH.put("meadow_and_grove", ENABLE_VANILLA_MEADOW_AND_GROVE);
        VANILLA_FAMILY.put("meadow", "meadow_and_grove");
        VANILLA_FAMILY.put("grove", "meadow_and_grove");
        VANILLA_FAMILY.put("cherry_grove", "meadow_and_grove");
        VANILLA_FAMILY_SWITCH.put("taiga", ENABLE_VANILLA_TAIGA);
        VANILLA_FAMILY.put("taiga", "taiga");
        VANILLA_FAMILY.put("snowy_taiga", "taiga");
        VANILLA_FAMILY.put("old_growth_pine_taiga", "taiga");
        VANILLA_FAMILY.put("old_growth_spruce_taiga", "taiga");
        VANILLA_FAMILY_SWITCH.put("jungle", ENABLE_VANILLA_JUNGLE);
        VANILLA_FAMILY.put("jungle", "jungle");
        VANILLA_FAMILY.put("sparse_jungle", "jungle");
        VANILLA_FAMILY.put("bamboo_jungle", "jungle");
        VANILLA_FAMILY_SWITCH.put("savanna", ENABLE_VANILLA_SAVANNA);
        VANILLA_FAMILY.put("savanna", "savanna");
        VANILLA_FAMILY.put("savanna_plateau", "savanna");
        VANILLA_FAMILY.put("windswept_savanna", "savanna");
        VANILLA_FAMILY_SWITCH.put("desert", ENABLE_VANILLA_DESERT);
        VANILLA_FAMILY.put("desert", "desert");
        VANILLA_FAMILY_SWITCH.put("badlands", ENABLE_VANILLA_BADLANDS);
        VANILLA_FAMILY.put("badlands", "badlands");
        VANILLA_FAMILY.put("eroded_badlands", "badlands");
        VANILLA_FAMILY.put("wooded_badlands", "badlands");
        VANILLA_FAMILY_SWITCH.put("swamp", ENABLE_VANILLA_SWAMP);
        VANILLA_FAMILY.put("swamp", "swamp");
        VANILLA_FAMILY.put("mangrove_swamp", "swamp");
        VANILLA_FAMILY_SWITCH.put("windswept", ENABLE_VANILLA_WINDSWEPT);
        VANILLA_FAMILY.put("windswept_hills", "windswept");
        VANILLA_FAMILY.put("windswept_gravelly_hills", "windswept");
        VANILLA_FAMILY.put("windswept_forest", "windswept");
        VANILLA_FAMILY_SWITCH.put("river", ENABLE_VANILLA_RIVER);
        VANILLA_FAMILY.put("river", "river");
        VANILLA_FAMILY.put("frozen_river", "river");
        VANILLA_FAMILY_SWITCH.put("other", ENABLE_VANILLA_OTHER);
    }

    /** True if our additions are switched on for this vanilla family (and for vanilla additions in general). */
    public static boolean vanillaAdditionsEnabled(String family) {
        if (!ENABLE_VANILLA_BIOME_ADDITIONS.get()) return false;
        ModConfigSpec.BooleanValue value = VANILLA_FAMILY_SWITCH.get(family);
        return value == null || value.get();
    }

    /** True if our additions may be placed in this biome: always for our own biomes, by family switch for vanilla ones. */
    public static boolean additionsEnabledIn(net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome> biome) {
        if (!"minecraft".equals(biome.location().getNamespace())) return true;
        return vanillaAdditionsEnabled(VANILLA_FAMILY.getOrDefault(biome.location().getPath(), "other"));
    }

    // --- REGION SETTINGS ---

    public static final ModConfigSpec.IntValue OVERWORLD_REGION_WEIGHT = BUILDER
            .comment("How often Novam Terram biomes appear compared with vanilla biomes. Higher means more of ours. 0 turns them all off.")
            .translation(KEY_PREFIX + "overworld_weight")
            .defineInRange("region.overworld_weight", 10, 0, 100);
    static { NAMES.put("region.overworld_weight", "How often Novam Terram biomes appear compared with vanilla biomes. Higher means more of ours. 0 turns them all off."); }

    // =====================================================================================
    //  3. FEATURES: groups of decorations. Checked while chunks generate (new chunks only).
    // =====================================================================================

    // These switch whole groups of decorations on or off. They are checked while chunks generate, so they only
    // change chunks that have not been created yet (use a new world or fresh chunks to see the difference).

    public static final ModConfigSpec.BooleanValue ENABLE_CUSTOM_TREES = toggle("features.enable_custom_trees",
            "Should our hand-built trees generate (Fraser fir, rhododendron, paulownia, cypress and the rest)? Turning this off leaves the biomes treeless apart from vanilla trees.", true);

    public static final ModConfigSpec.BooleanValue ENABLE_CUSTOM_PLANTS = toggle("features.enable_custom_plants",
            "Should our flowers, shrubs, ferns, berries and ground cover generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_LANDFORMS = toggle("features.enable_landforms",
            "Should our other rock features generate: boulders, dens, bones, petrified cacti, natural arches, spires, hoodoos, buttes and the like?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_WATER_FEATURES = toggle("features.enable_water_features",
            "Should our ponds, tarns, springs, sinkholes, oases and streams generate?", true);

    public static final ModConfigSpec.BooleanValue ENABLE_GOURD_GOLEMS = toggle("features.enable_gourd_golems",
            "Do carved white pumpkins, striped squashes and their jack-o'-lanterns bring snow golems to life?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_DISPENSER_SHEARS = toggle("features.enable_dispenser_shears",
            "Can dispensers with shears carve our gourds and take gourd heads off snow golems?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_GOLEM_AND_GOURD_TRADES = toggle("features.enable_golem_and_gourd_trades",
            "Do villagers and the wandering trader trade gourds and what is made of them?", true);

    // =====================================================================================
    //  4. ROCKS: our own stones. A master switch, the vanilla-biome switch, then one switch per rock.
    //     Read when the game starts and when a world's data is generated: restart, then make a NEW world.
    // =====================================================================================


    public static final ModConfigSpec.BooleanValue ENABLE_BIOME_ROCKS = toggle("rocks.enable_biome_rocks",
            "Should biomes replace their stone with their own rock (marble, limestone, slate, gneiss and so on)? This is read when the game starts, so restart after changing it.", true);

    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_BIOME_ROCKS = toggle("rocks.enable_vanilla_biome_rocks",
            "Should some vanilla biomes (plains, taiga, jungle, peaks and others) also get our rocks below the surface? This is read when the game starts, so restart after changing it.", true);

    // =====================================================================================
    //  5. NEW MOBS: natural spawning of the animals this mod adds. Spawn eggs and commands still work.
    // =====================================================================================
    public static final ModConfigSpec.BooleanValue ENABLE_NEW_MOBS = toggle("new_mobs.enable_new_mobs",
            "Master switch for every new mob (foxes, hyenas, fauns, songbirds, bears, seals, river dolphins and the new fish). Off means none of them spawn naturally.", true);
    public static final ModConfigSpec.BooleanValue ENABLE_SILVER_FOX = toggle("new_mobs.enable_silver_fox", "Should silver foxes spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_DESERT_FOX = toggle("new_mobs.enable_desert_fox", "Should desert foxes spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_HYENA = toggle("new_mobs.enable_hyena", "Should hyenas spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_FAUN = toggle("new_mobs.enable_faun", "Should fauns (the shy forest deer) spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_OWL = toggle("new_mobs.enable_owl", "Should owls spawn naturally in the swamps and the bayou?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_SONGBIRD = toggle("new_mobs.enable_songbird", "Should songbirds spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_SPECTACLED_BEAR = toggle("new_mobs.enable_spectacled_bear", "Should spectacled bears spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_SUN_BEAR = toggle("new_mobs.enable_sun_bear", "Should sun bears spawn naturally in the jungles?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_BROWN_BEAR = toggle("new_mobs.enable_brown_bear", "Should brown bears spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_DOLPHIN_BEHAVIOURS = toggle("mob_improvements.enable_dolphin_behaviours", "Should dolphins form pods that leap together, rescue drowning swimmers, hunt wild fish and sometimes bring gifts?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_RIVER_DOLPHIN = toggle("new_mobs.enable_river_dolphin", "Should the pink river dolphin (a variant of the dolphin that lives in rivers, and very rarely in jungles) spawn?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_NEW_FISH = toggle("new_mobs.enable_new_fish", "Should the mod's regional freshwater and sea fish (trout, bass, catfish, piranha, tuna, blue tang and the rest) spawn naturally?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_SEAL = toggle("new_mobs.enable_seal", "Should seals spawn naturally?", true);

    // =====================================================================================
    //  6. MOB IMPROVEMENTS: what Novam Terram adds to the vanilla animals. Each one can be switched off on its own.
    // =====================================================================================
    public static final ModConfigSpec.BooleanValue ENABLE_MOB_IMPROVEMENTS = toggle("mob_improvements.enable_mob_improvements",
            "Master switch for every change to vanilla animals (herds, routines, coats, extra behaviours, wild cats and camels). Off leaves the vanilla animals as vanilla made them.", true);
    public static final ModConfigSpec.BooleanValue ENABLE_GOAT_BEHAVIOURS = toggle("mob_improvements.enable_goat_behaviours", "Should goats have herd behaviour, the goat bell, feeding, charging and their feud with spectacled bears?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_CAMEL_BEHAVIOURS = toggle("mob_improvements.enable_camel_behaviours", "Should camels herd behind a leader, bolt together when one is hit, rest in the midday heat and drop leather?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_SWAMP_FROGS = toggle("mob_improvements.enable_swamp_frogs", "Do frogs of the Cypress Bayou and the cool Swamp have their own variants (bullfrogs, tree frogs, bog frogs, leopard frogs)?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_WILD_CAMELS = toggle("mob_improvements.enable_wild_camels", "Do camels spawn naturally in deserts, badlands and the dry biomes of this mod? (Village camels are not affected.)", true);
    public static final ModConfigSpec.BooleanValue ENABLE_CAMEL_GEAR = toggle("mob_improvements.enable_camel_gear", "Can a saddled camel wear horse armour (right click it with leather, iron, gold or diamond horse armour; sneak with an empty hand to take it off)?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_EQUINE_BEHAVIOURS = toggle("mob_improvements.enable_equine_behaviours", "Should wild horses, donkeys and mules herd behind a leader, bolt together when one is hurt, and should natural horses get biome coats?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_ANIMAL_ROUTINES = toggle("mob_improvements.enable_animal_routines", "Should wild cows, sheep, goats, pigs, horses and camels have a daily routine: sheltering from rain, drinking at water at dusk, and goats climbing high rock at dawn?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_LLAMA_BEHAVIOURS = toggle("mob_improvements.enable_llama_behaviours", "Should llamas have biome coats, herd defence, spitting and forage behaviour?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_RABBIT_BEHAVIOURS = toggle("mob_improvements.enable_rabbit_behaviours", "Should rabbits dig and use burrows?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_WILD_CATS = toggle("mob_improvements.enable_wild_cats", "Do wild cats (ocelots in the coats of servals, sand cats, snow leopards, bobcats, jaguars, jaguarundis and caracals) also live outside the jungle: in savannas, deserts, badlands, cold lands, mountains, forests and wetlands?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_PARROT_BEHAVIOURS = toggle("mob_improvements.enable_parrot_behaviours", "Should parrots have the extra shoulder and feeding behaviour?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_OCELOT_BEHAVIOURS = toggle("mob_improvements.enable_ocelot_behaviours", "Should ocelots have the extra taming, trust and household behaviour?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_PANDA_BEHAVIOURS = toggle("mob_improvements.enable_panda_behaviours", "Should pandas have the extra behaviour?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_POLAR_BEAR_BEHAVIOURS = toggle("mob_improvements.enable_polar_bear_behaviours", "Should polar bears have the extra behaviour (cubs, feeding, fishing)?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_HORSE_TRAMPLING = toggle("mob_improvements.enable_horse_trampling", "Should horses trample the things in front of them?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_MOOSHROOM_KINDS = toggle("mob_improvements.enable_mooshroom_kinds", "Should the mooshrooms of the mushroom islands come in the mod's own kinds (amber, violet, pearl and wisp), each with its own mushrooms?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_MOB_COATS = toggle("mob_improvements.enable_mob_coats", "Should turtles, wolves and wild sheep get biome coats?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_FOX_BEHAVIOURS = toggle("mob_improvements.enable_fox_behaviours", "Should foxes (vanilla and ours) have the sit, follow and trust behaviour?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_SONGBIRD_PREDATION = toggle("mob_improvements.enable_songbird_predation", "Should wild foxes and ocelots hunt songbirds?", true);

    // --- each of our stones. Switching one off stops it forming in the ground, in boulders and rock bodies
    // (the blocks and recipes stay in the game). Read when the game starts and when the world's data is generated: restart, then make a NEW world. ---
    public static final java.util.List<String> ROCK_NAMES = java.util.List.of("marble", "limestone", "slate", "serpentinite", "rhyolite",
            "gneiss", "travertine", "chalk", "shale", "soapstone");
    private static final java.util.Map<String, ModConfigSpec.BooleanValue> ROCKS = new java.util.LinkedHashMap<>();
    static {
        for (String rock : ROCK_NAMES) {
            ROCKS.put(rock, toggle("rocks.enable_" + rock, "Should " + rock + " generate in the world?", true));
        }
    }

    // --- our villages: one master switch and one per village. Read when a world's data loads: restart, then make a NEW world
    // (villages that already generated stay). ---
    public static final ModConfigSpec.BooleanValue ENABLE_VILLAGES = toggle("villages.enable_villages",
            "Master switch for all of our villages. Off means none of them generate, whatever their own switches say.", true);
    /** One switch per structure, by config key: villages under villages.*, everything else under structures.* (see StructureCatalog). */
    private static final java.util.Map<String, ModConfigSpec.BooleanValue> OWN_SWITCH = new java.util.LinkedHashMap<>();
    /** The group switch of each re-skinned structure kind (mansions, desert temples, jungle temples, witch huts). */
    private static final java.util.Map<StructureCatalog.Kind, ModConfigSpec.BooleanValue> GROUP_SWITCH = new java.util.EnumMap<>(StructureCatalog.Kind.class);

    public static final ModConfigSpec.BooleanValue ENABLE_STRUCTURES = toggle("structures.enable_structures",
            "Master switch for the vanilla structures re-skinned in our biomes (woodland mansions, desert temples, jungle temples and witch huts). Off means none of them generate, whatever their own switches say.", true);
    public static final ModConfigSpec.BooleanValue ENABLE_MANSIONS = toggle("structures.enable_mansions",
            "Should woodland mansions of the local wood and stone generate in our biomes (Blue Grove, Blackwood Forest, Autumnal Taiga, Piedmont)? Vanilla's own mansion in the Dark Forest is not affected.", true);
    public static final ModConfigSpec.BooleanValue ENABLE_DESERT_TEMPLES = toggle("structures.enable_desert_temples",
            "Should desert temples of the local sandstone generate in Amber Sands, the Sahel and the Joshua Tree Mesa?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_JUNGLE_TEMPLES = toggle("structures.enable_jungle_temples",
            "Should jungle temples of the local stone generate in the Monsoon Forest, the Rainforest and karst jungles?", true);
    public static final ModConfigSpec.BooleanValue ENABLE_WITCH_HUTS = toggle("villages.enable_swamp_witch_huts",
            "Should the cypress and alder witch huts generate in the Cypress Fen and the cool Swamp? (They replace the vanilla swamp hut there; the mangrove swamp keeps the vanilla one.)", true);
    static {
        GROUP_SWITCH.put(StructureCatalog.Kind.MANSION, ENABLE_MANSIONS);
        GROUP_SWITCH.put(StructureCatalog.Kind.DESERT_TEMPLE, ENABLE_DESERT_TEMPLES);
        GROUP_SWITCH.put(StructureCatalog.Kind.JUNGLE_TEMPLE, ENABLE_JUNGLE_TEMPLES);
        GROUP_SWITCH.put(StructureCatalog.Kind.WITCH_HUT, ENABLE_WITCH_HUTS);
        for (StructureCatalog.Entry entry : StructureCatalog.ALL) {
            if (entry.kind() == StructureCatalog.Kind.VILLAGE) {
                OWN_SWITCH.put(entry.key(), toggle("villages.enable_" + entry.key() + "_village",
                        "Should the " + entry.key().replace('_', ' ') + " village generate in " + entry.where() + "?", true));
            } else {
                OWN_SWITCH.put(entry.key(), toggle("structures.enable_" + entry.key(),
                        "Should the " + entry.kind().noun + " of " + entry.where() + " generate?", true));
            }
        }
    }

    /**
     * True if the structure with this config key may generate: its own switch, its group's switch and the master switch
     * (villages: the villages master switch). Used by the {@code novamterram:config} condition on the structure sets.
     * Safe to call before the config has loaded.
     */
    public static boolean villageEnabled(String key) {
        try {
            StructureCatalog.Entry entry = StructureCatalog.byKey(key);
            ModConfigSpec.BooleanValue own = OWN_SWITCH.get(key);
            if (entry == null) {
                return true;
            }
            boolean ownOn = own == null || own.get();
            if (entry.kind() == StructureCatalog.Kind.VILLAGE) {
                return ENABLE_VILLAGES.get() && ownOn;
            }
            return ENABLE_STRUCTURES.get() && GROUP_SWITCH.get(entry.kind()).get() && ownOn;
        } catch (IllegalStateException notLoadedYet) {
            return true;
        }
    }

    /** A new mob's own switch, together with the master switch for new mobs. */
    public static boolean newMob(ModConfigSpec.BooleanValue own) {
        return ENABLE_NEW_MOBS.get() && own.get();
    }

    /** A mob improvement's own switch, together with the master switch for improvements. */
    public static boolean improved(ModConfigSpec.BooleanValue own) {
        return ENABLE_MOB_IMPROVEMENTS.get() && own.get();
    }

    /** True if the named rock may generate. */
    public static boolean rockEnabled(String name) {
        ModConfigSpec.BooleanValue value = ROCKS.get(name);
        return value == null || value.get();
    }

    /**
     * True if the named group of features is switched on. A group can be several names joined with "+", such as
     * "landforms+rock_marble" or "landforms+rock_marble": every one of them must be on. Used by the NTPlacementFilter (config mode).
     */
    public static boolean featureEnabled(String group) {
        if (group.indexOf('+') >= 0) {
            for (String part : group.split("\\+")) {
                if (!featureEnabled(part)) return false;
            }
            return true;
        }
        if (group.startsWith("rock_")) return rockEnabled(group.substring(5));
        return switch (group) {
            case "trees" -> ENABLE_CUSTOM_TREES.get();
            case "plants" -> ENABLE_CUSTOM_PLANTS.get();
            case "landforms" -> ENABLE_LANDFORMS.get();
            case "water" -> ENABLE_WATER_FEATURES.get();
            case "mushroom" -> ENABLE_MUSHROOM_OVERHAUL.get();
            default -> true;
        };
    }

    static final ModConfigSpec SPEC = BUILDER.build();
}