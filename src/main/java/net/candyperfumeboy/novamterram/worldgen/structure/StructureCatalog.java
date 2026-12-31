package net.candyperfumeboy.novamterram.worldgen.structure;

import java.util.ArrayList;
import java.util.List;

/**
 * Every structure Novam Terram adds, in one list: the villages (jigsaw structures with the village palette) and the vanilla structures
 * re-skinned in our biomes (mansions, desert temples, jungle temples, witch huts). The config switches, the biome tags
 * ({@code novamterram:has_structure/<id>}, written by NTBiomeTagsProvider) and the structure data files
 * ({@code worldgen/structure/<id>.json} and its structure set) are all driven from this list, so they cannot drift apart.
 * It holds names only (no game classes), so the config can read it while it loads.
 *
 * To add a structure: add a row here, add its structure and structure_set JSON (the set's {@code novamterram:config} key is the row's
 * {@code key}), and run datagen: the biome tag and the config switch follow by themselves.
 */
public final class StructureCatalog {
    private StructureCatalog() {}

    public enum Kind {
        /** Our own villages: pools of the vanilla buildings run through the village palette (jigsaw, so they keep hugging the terrain). */
        VILLAGE("villages", "village"),
        /** Vanilla's woodland mansion in the local wood and stone. */
        MANSION("mansions", "woodland mansion"),
        /** Vanilla's desert temple in the local sandstone. */
        DESERT_TEMPLE("desert_temples", "desert temple"),
        /** Vanilla's jungle temple in the local stone. */
        JUNGLE_TEMPLE("jungle_temples", "jungle temple"),
        /** Vanilla's swamp hut in the local wood. */
        WITCH_HUT("witch_huts", "witch hut");

        /** The group's name: the switch {@code structures.enable_<group>} (and the old {@code villages.*} ones for villages and huts). */
        public final String group;
        public final String noun;

        Kind(String group, String noun) {
            this.group = group;
            this.noun = noun;
        }
    }

    /**
     * @param id     the structure's file name ({@code novamterram:<id>}); its biome tag is {@code novamterram:has_structure/<id>}
     * @param key    the config key: the switch name and the {@code novamterram:config} condition on its structure set
     * @param where  the biomes, in words, for the config text
     * @param biomes the biomes it generates in, as ids
     */
    public record Entry(String id, Kind kind, String key, String where, List<String> biomes) {
        public String tagPath() {
            return "has_structure/" + this.id;
        }
    }

    public static final List<Entry> ALL = new ArrayList<>();

    private static void add(String id, Kind kind, String key, String where, String... biomes) {
        ALL.add(new Entry(id, kind, key, where, List.of(biomes)));
    }

    static {
        // villages (the keys are the ones the config has always used)
        add("blue_spruce_village", Kind.VILLAGE, "blue_spruce", "the Blue Grove", "novamterram:blue_grove");
        add("village_blackwood", Kind.VILLAGE, "blackwood", "the Blackwood Forest", "novamterram:blackwood_forest");
        add("village_autumnal", Kind.VILLAGE, "autumnal", "the Autumnal Taiga", "novamterram:autumnal_taiga");
        add("village_miombo", Kind.VILLAGE, "miombo", "the Miombo Woodland", "novamterram:miombo_woodland");
        add("village_piedmont", Kind.VILLAGE, "piedmont", "the Piedmont", "novamterram:piedmont");
        add("village_ozark", Kind.VILLAGE, "ozark", "the Ozark Forest", "novamterram:ozark_forest");
        add("village_willow", Kind.VILLAGE, "willow", "the Willow Bottomland", "novamterram:willow_bottomland");
        add("village_jungle", Kind.VILLAGE, "jungle", "jungles, bamboo jungles and karst jungles",
                "minecraft:jungle", "minecraft:bamboo_jungle", "novamterram:karst_jungle");
        add("village_rainforest", Kind.VILLAGE, "rainforest", "the Rainforest", "novamterram:rainforest");
        add("village_sparse_jungle", Kind.VILLAGE, "sparse_jungle", "sparse jungles", "minecraft:sparse_jungle");
        add("village_monsoon", Kind.VILLAGE, "monsoon", "the Monsoon Forest", "novamterram:monsoon_forest");
        add("village_amber_sands", Kind.VILLAGE, "amber_sands", "Amber Sands", "novamterram:amber_sands");
        add("village_bayou", Kind.VILLAGE, "bayou", "the Cypress Fen", "novamterram:cypress_fen");
        add("village_swamp", Kind.VILLAGE, "swamp", "the cool Swamp", "minecraft:swamp");
        add("village_whitesand", Kind.VILLAGE, "whitesand", "the White Sand Shore (palm, limestone and white sandstone)", "novamterram:whitesand_shore");
        add("village_sporewood", Kind.VILLAGE, "sporewood", "the Mushroom Fields (sporewood and soapstone)", "minecraft:mushroom_fields");

        // woodland mansions
        add("mansion_blue_grove", Kind.MANSION, "mansion_blue_grove", "the Blue Grove (blue spruce, spruce and slate)", "novamterram:blue_grove");
        add("mansion_blackwood", Kind.MANSION, "mansion_blackwood", "the Blackwood Forest (red spruce, spruce and slate)", "novamterram:blackwood_forest");
        add("mansion_autumnal", Kind.MANSION, "mansion_autumnal", "the Autumnal Taiga (maple, larch, spruce and slate)", "novamterram:autumnal_taiga");
        add("mansion_piedmont", Kind.MANSION, "mansion_piedmont", "the Piedmont (poplar, hickory and gneiss)", "novamterram:piedmont");

        // desert temples
        add("desert_temple_amber_sands", Kind.DESERT_TEMPLE, "desert_temple_amber_sands", "Amber Sands (amber sandstone)", "novamterram:amber_sands");
        add("desert_temple_joshua_tree_mesa", Kind.DESERT_TEMPLE, "desert_temple_joshua_tree_mesa", "the Joshua Tree Mesa (red sandstone)", "novamterram:joshua_tree_mesa");
        add("desert_temple_sahel", Kind.DESERT_TEMPLE, "desert_temple_sahel", "the Sahel (sand, sandstone, dirt and grass)", "novamterram:sahel");

        // jungle temples
        add("jungle_temple_monsoon_forest", Kind.JUNGLE_TEMPLE, "jungle_temple_monsoon_forest", "the Monsoon Forest (shale)", "novamterram:monsoon_forest");
        add("jungle_temple_rainforest", Kind.JUNGLE_TEMPLE, "jungle_temple_rainforest", "the Rainforest (mossy serpentinite)", "novamterram:rainforest");
        add("jungle_temple_karst_jungle", Kind.JUNGLE_TEMPLE, "jungle_temple_karst_jungle", "karst jungles (limestone)", "novamterram:karst_jungle");
        add("jungle_temple_aegean", Kind.JUNGLE_TEMPLE, "jungle_temple_aegean", "the Aegean Coast (all marble)", "novamterram:aegean");

        // witch huts (they replace the vanilla swamp hut in these biomes: see the vanilla swamp hut tag in NTBiomeTagsProvider)
        add("swamp_witch_hut", Kind.WITCH_HUT, "swamp_witch_hut", "the cool Swamp (alder)", "minecraft:swamp");
        add("bayou_witch_hut", Kind.WITCH_HUT, "bayou_witch_hut", "the Cypress Fen (cypress, hung with moss)", "novamterram:cypress_fen");
    }

    /** The row with this config key, or null. */
    public static Entry byKey(String key) {
        for (Entry entry : ALL) {
            if (entry.key().equals(key)) {
                return entry;
            }
        }
        return null;
    }

    public static List<Entry> of(Kind kind) {
        List<Entry> out = new ArrayList<>();
        for (Entry entry : ALL) {
            if (entry.kind() == kind) {
                out.add(entry);
            }
        }
        return out;
    }
}
