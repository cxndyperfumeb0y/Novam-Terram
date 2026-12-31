package net.candyperfumeboy.novamterram.worldgen.biome;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

public class NTBiomes {

        public static final DeferredRegister<Biome> BIOMES =
                DeferredRegister.create(Registries.BIOME, NovamTerram.MOD_ID);

        /** Every biome key made with registerKey, used for the automatic names. Must stay above the keys. */
        public static final List<ResourceKey<Biome>> ALL = new ArrayList<>();

        // =========================================================================
        // EXISTING BIOMES
        // =========================================================================
        public static final ResourceKey<Biome> BLUE_GROVE = registerKey("blue_grove");
        public static final ResourceKey<Biome> AEGEAN = registerKey("aegean");
        public static final ResourceKey<Biome> MAQUIS = registerKey("maquis");
        public static final ResourceKey<Biome> HEATH = registerKey("heath");
        public static final ResourceKey<Biome> ANDEAN_HILLS = registerKey("andean_hills");
        public static final ResourceKey<Biome> MATORRAL_HILLS = registerKey("matorral_hills");
        public static final ResourceKey<Biome> PRAIRIE_SCRUB = registerKey("prairie_scrub");
        public static final ResourceKey<Biome> KARST_JUNGLE = registerKey("karst_jungle");
        public static final ResourceKey<Biome> FJORD_COAST = registerKey("fjord_coast");
        public static final ResourceKey<Biome> JOSHUA_TREE_MESA = registerKey("joshua_tree_mesa");
        public static final ResourceKey<Biome> CRANBERRY_BOG = registerKey("cranberry_bog");
        public static final ResourceKey<Biome> MIOMBO_WOODLAND = registerKey("miombo_woodland");
        public static final ResourceKey<Biome> SAHEL = registerKey("sahel");
        public static final ResourceKey<Biome> RAINFOREST = registerKey("rainforest");
        public static final ResourceKey<Biome> CYPRESS_FEN = registerKey("cypress_fen");
        public static final ResourceKey<Biome> MIRROR_MIRE = registerKey("mirror_mire");
        public static final ResourceKey<Biome> AUTUMNAL_TAIGA = registerKey("autumnal_taiga");
        public static final ResourceKey<Biome> ROYAL_FOREST = registerKey("royal_forest");
        public static final ResourceKey<Biome> MYRTLE_FIELDS = registerKey("myrtle_fields");
        public static final ResourceKey<Biome> SAFFRON_GROVE = registerKey("saffron_grove");
        public static final ResourceKey<Biome> AMBER_SANDS = registerKey("amber_sands");
        public static final ResourceKey<Biome> FUNGAL_REACH = registerKey("fungal_reach");
        public static final ResourceKey<Biome> CALDERA_GROTTO = registerKey("caldera_grotto");
        public static final ResourceKey<Biome> BLUEBELL_WOODS = registerKey("bluebell_woods");
        public static final ResourceKey<Biome> APPALACHIAN_HIGHLANDS = registerKey("appalachian_highlands");
        public static final ResourceKey<Biome> ADIRONDACK_HIGHLANDS = registerKey("adirondack_highlands");
        public static final ResourceKey<Biome> COASTAL_CHAPARRAL = registerKey("coastal_chaparral");
        public static final ResourceKey<Biome> OZARK_FOREST = registerKey("ozark_forest");
        public static final ResourceKey<Biome> CLOUD_FOREST = registerKey("cloud_forest");
        public static final ResourceKey<Biome> VOLCANIC_JUNGLE = registerKey("volcanic_jungle");
        public static final ResourceKey<Biome> WHITESAND_SHORE = registerKey("whitesand_shore");
        public static final ResourceKey<Biome> RIVERINE_OASIS = registerKey("riverine_oasis");
        public static final ResourceKey<Biome> THAW_MEADOWS = registerKey("thaw_meadows");
        public static final ResourceKey<Biome> SILVERBIRCH_TAIGA = registerKey("silverbirch_taiga");
        public static final ResourceKey<Biome> LARCH_MUSKEG = registerKey("larch_muskeg");
        public static final ResourceKey<Biome> BLACKWOOD_FOREST = registerKey("blackwood_forest");

        // Transitional biomes (update 16)
        public static final ResourceKey<Biome> MONSOON_FOREST = registerKey("monsoon_forest");
        public static final ResourceKey<Biome> MORAINE_HILLS = registerKey("moraine_hills");
        public static final ResourceKey<Biome> PIEDMONT = registerKey("piedmont");
        public static final ResourceKey<Biome> WILLOW_BOTTOMLAND = registerKey("willow_bottomland");
        public static final ResourceKey<Biome> ALDER_CARR = registerKey("alder_carr");

        // Cave biomes (update 143)
        public static final ResourceKey<Biome> CRYSTAL_HOLLOWS = registerKey("crystal_hollows");
        public static final ResourceKey<Biome> EMBER_CAVERNS = registerKey("ember_caverns");
        public static final ResourceKey<Biome> DUSTVAULT = registerKey("dustvault");
        public static final ResourceKey<Biome> OSSUARY = registerKey("ossuary");
        public static final ResourceKey<Biome> FLOODED_GROTTO = registerKey("flooded_grotto");
        public static final ResourceKey<Biome> GLACIAL_CAVERN = registerKey("glacial_cavern");
        public static final ResourceKey<Biome> SLATE_GALLERIES = registerKey("slate_galleries");
        public static final ResourceKey<Biome> ROOTMIRE = registerKey("rootmire");

        // Helper method to create keys
        private static ResourceKey<Biome> registerKey(String name) {
                ResourceKey<Biome> key = ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, name));
                ALL.add(key);
                return key;
        }

        // Register method to be called in your Main Mod Class constructor
        public static void register(IEventBus eventBus) {
                BIOMES.register(eventBus);
        }
}