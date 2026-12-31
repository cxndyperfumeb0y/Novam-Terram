package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.worldgen.tree.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.candyperfumeboy.novamterram.worldgen.biome.features.forest.Apiary;
import net.candyperfumeboy.novamterram.worldgen.biome.features.forest.FlowerArch;
import net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestStream;
import net.candyperfumeboy.novamterram.worldgen.biome.features.forest.HollowLog;
import net.candyperfumeboy.novamterram.worldgen.biome.features.forest.MushroomRing;
import net.candyperfumeboy.novamterram.worldgen.biome.features.forest.Stump;
import net.candyperfumeboy.novamterram.worldgen.biome.features.ambersands.AmberSandsFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.autumnaltaiga.AutumnalTaigaFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.blackwood.BlackwoodForestFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.bluebell.BluebellWoodsFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.cypressfen.CypressFenFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.den.BearDen;
import net.candyperfumeboy.novamterram.worldgen.biome.features.den.SilverFoxDen;
import net.candyperfumeboy.novamterram.worldgen.biome.features.highland.HighlandFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.larchmuskeg.LarchMuskegFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.ozark.OzarkForestFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.plant.CanopyVines;
import net.candyperfumeboy.novamterram.worldgen.biome.features.plant.GreatOakRing;
import net.candyperfumeboy.novamterram.worldgen.biome.features.saffrongrove.SaffronGroveFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.Cairn;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.GeothermalVent;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.GiantBones;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.NaturalArch;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.PeridotSpring;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.SealedPool;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.Spire;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.SpireConfiguration;
import net.candyperfumeboy.novamterram.worldgen.biome.features.silverbirch.SilverbirchTaigaFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.thawmeadows.ThawMeadowsFeatures;

public class NTFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, NovamTerram.MOD_ID);

    // One configurable rock feature for spires, hoodoos and pillars, and one for arches (see SpireConfiguration)
    public static final DeferredHolder<Feature<?>, Spire> SPIRE =
            FEATURES.register("spire", () -> new Spire(SpireConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, NaturalArch> NATURAL_ARCH =
            FEATURES.register("natural_arch", () -> new NaturalArch(SpireConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, AmberSandsFeatures.Oasis> AMBER_OASIS =
            FEATURES.register("amber_oasis", () -> new AmberSandsFeatures.Oasis(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, AmberSandsFeatures.Dunes> AMBER_DUNES =
            FEATURES.register("amber_dunes", () -> new AmberSandsFeatures.Dunes(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, GiantBones> GIANT_BONES =
            FEATURES.register("giant_bones", () -> new GiantBones(NoneFeatureConfiguration.CODEC));

    // Hand-built trees (see worldgen/tree)
    public static final DeferredHolder<Feature<?>, CalderaBanyan> CALDERA_BANYAN =
            FEATURES.register("caldera_banyan", () -> new CalderaBanyan(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, SporecapTree> SPORECAP_TREE =
            FEATURES.register("sporecap_tree", () -> new SporecapTree(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, PaulowniaTree> PAULOWNIA_TREE =
            FEATURES.register("paulownia_tree", () -> new PaulowniaTree(HandTreeConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, WisteriaTree> WISTERIA_TREE =
            FEATURES.register("wisteria_tree", () -> new WisteriaTree(HandTreeConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, FrostSpruceTree> FROST_SPRUCE_TREE =
            FEATURES.register("frost_spruce_tree", () -> new FrostSpruceTree(HandTreeConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, TaigaSpruceTree> SPIRE_SPRUCE_TREE =
            FEATURES.register("spire_spruce_tree", () -> new TaigaSpruceTree(HandTreeConfiguration.CODEC, TaigaSpruceTree.Style.SPIRE));
    public static final DeferredHolder<Feature<?>, TaigaSpruceTree> WINDSWEPT_SPRUCE_TREE =
            FEATURES.register("windswept_spruce_tree", () -> new TaigaSpruceTree(HandTreeConfiguration.CODEC, TaigaSpruceTree.Style.WINDSWEPT));
    public static final DeferredHolder<Feature<?>, TaigaSpruceTree> SNOWY_SPRUCE_TREE =
            FEATURES.register("snowy_spruce_tree", () -> new TaigaSpruceTree(HandTreeConfiguration.CODEC, TaigaSpruceTree.Style.SNOWY));
    public static final DeferredHolder<Feature<?>, BlackSpruceTree> BLACK_SPRUCE_TREE =
            FEATURES.register("black_spruce_tree", () -> new BlackSpruceTree(HandTreeConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, FenTree> FEN_TUPELO_TREE =
            FEATURES.register("fen_tupelo_tree", () -> new FenTree(HandTreeConfiguration.CODEC, FenTree.Style.TUPELO));
    public static final DeferredHolder<Feature<?>, FenTree> FEN_POND_CYPRESS_TREE =
            FEATURES.register("fen_pond_cypress_tree", () -> new FenTree(HandTreeConfiguration.CODEC, FenTree.Style.POND));
    public static final DeferredHolder<Feature<?>, FenTree> CARR_ALDER_CLUMP =
            FEATURES.register("carr_alder_clump", () -> new FenTree(HandTreeConfiguration.CODEC, FenTree.Style.CLUMP));
    public static final DeferredHolder<Feature<?>, FenTree> FEN_BUTTONBUSH =
            FEATURES.register("fen_buttonbush", () -> new FenTree(HandTreeConfiguration.CODEC, FenTree.Style.BUTTONBUSH));
    public static final DeferredHolder<Feature<?>, JoshuaTree> JOSHUA_TREE =
            FEATURES.register("joshua_tree", () -> new JoshuaTree(HandTreeConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, MatorralTree> MATORRAL_DOME_TREE =
            FEATURES.register("matorral_dome_tree", () -> new MatorralTree(HandTreeConfiguration.CODEC, MatorralTree.Style.DOME));
    public static final DeferredHolder<Feature<?>, MatorralTree> MATORRAL_UMBRELLA_TREE =
            FEATURES.register("matorral_umbrella_tree", () -> new MatorralTree(HandTreeConfiguration.CODEC, MatorralTree.Style.UMBRELLA));
    public static final DeferredHolder<Feature<?>, MatorralTree> MATORRAL_COLUMN_TREE =
            FEATURES.register("matorral_column_tree", () -> new MatorralTree(HandTreeConfiguration.CODEC, MatorralTree.Style.COLUMN));
    public static final DeferredHolder<Feature<?>, KarstTree> KARST_TOWER_TREE =
            FEATURES.register("karst_tower_tree", () -> new KarstTree(HandTreeConfiguration.CODEC, KarstTree.Style.TOWER));
    public static final DeferredHolder<Feature<?>, KarstTree> KARST_TERRACE_TREE =
            FEATURES.register("karst_terrace_tree", () -> new KarstTree(HandTreeConfiguration.CODEC, KarstTree.Style.TERRACE));
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.tree.MangroveTree> MANGROVE_STILT_TREE =
            FEATURES.register("mangrove_stilt_tree", () -> new net.candyperfumeboy.novamterram.worldgen.tree.MangroveTree(HandTreeConfiguration.CODEC, net.candyperfumeboy.novamterram.worldgen.tree.MangroveTree.Kind.STILT));
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.tree.MangroveTree> MANGROVE_LEANER_TREE =
            FEATURES.register("mangrove_leaner_tree", () -> new net.candyperfumeboy.novamterram.worldgen.tree.MangroveTree(HandTreeConfiguration.CODEC, net.candyperfumeboy.novamterram.worldgen.tree.MangroveTree.Kind.LEANER));
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.tree.MangroveTree> MANGROVE_THICKET_TREE =
            FEATURES.register("mangrove_thicket_tree", () -> new net.candyperfumeboy.novamterram.worldgen.tree.MangroveTree(HandTreeConfiguration.CODEC, net.candyperfumeboy.novamterram.worldgen.tree.MangroveTree.Kind.THICKET));
    public static final DeferredHolder<Feature<?>, KarstTree> KARST_UMBRELLA_TREE =
            FEATURES.register("karst_umbrella_tree", () -> new KarstTree(HandTreeConfiguration.CODEC, KarstTree.Style.UMBRELLA));
    public static final DeferredHolder<Feature<?>, KarstTree> KARST_CLOUD_TREE =
            FEATURES.register("karst_cloud_tree", () -> new KarstTree(HandTreeConfiguration.CODEC, KarstTree.Style.CLOUD));
    public static final DeferredHolder<Feature<?>, KarstTree> KARST_LEANER_TREE =
            FEATURES.register("karst_leaner_tree", () -> new KarstTree(HandTreeConfiguration.CODEC, KarstTree.Style.LEANER));
    public static final DeferredHolder<Feature<?>, RabbitBurrow> RABBIT_BURROW =
            FEATURES.register("rabbit_burrow", () -> new RabbitBurrow(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, SaguaroCactus> SAGUARO =
            FEATURES.register("saguaro", () -> new SaguaroCactus(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, FraserFirTree> FRASER_FIR_TREE =
            FEATURES.register("fraser_fir_tree", () -> new FraserFirTree(HandTreeConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, KrummholzBirch> KRUMMHOLZ_BIRCH =
            FEATURES.register("krummholz_birch", () -> new KrummholzBirch(HandTreeConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, RhododendronThicket> RHODODENDRON_THICKET =
            FEATURES.register("rhododendron_thicket", () -> new RhododendronThicket(HandTreeConfiguration.CODEC));

    // Silverbirch Taiga and Larch Muskeg trees: three birch outlines, a larch and a bog snag
    public static final DeferredHolder<Feature<?>, SilverbirchTree> SILVERBIRCH_WEEPING =
            FEATURES.register("silverbirch_weeping", () -> new SilverbirchTree(HandTreeConfiguration.CODEC, SilverbirchTree.Kind.WEEPING));
    public static final DeferredHolder<Feature<?>, SilverbirchTree> SILVERBIRCH_STOOL =
            FEATURES.register("silverbirch_stool", () -> new SilverbirchTree(HandTreeConfiguration.CODEC, SilverbirchTree.Kind.STOOL));
    public static final DeferredHolder<Feature<?>, SilverbirchTree> SILVERBIRCH_GHOST =
            FEATURES.register("silverbirch_ghost", () -> new SilverbirchTree(HandTreeConfiguration.CODEC, SilverbirchTree.Kind.GHOST));
    public static final DeferredHolder<Feature<?>, BayouCypress> BAYOU_CYPRESS =
            FEATURES.register("bayou_cypress", () -> new BayouCypress(HandTreeConfiguration.CODEC, BayouCypress.Kind.LIVE));
    public static final DeferredHolder<Feature<?>, BayouCypress> BAYOU_GHOST_CYPRESS =
            FEATURES.register("bayou_ghost_cypress", () -> new BayouCypress(HandTreeConfiguration.CODEC, BayouCypress.Kind.GHOST));
    public static final DeferredHolder<Feature<?>, CypressFenFeatures.SunkenLog> SUNKEN_LOG =
            FEATURES.register("sunken_log", () -> new CypressFenFeatures.SunkenLog(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, LarchTree> LARCH_TREE =
            FEATURES.register("larch_tree", () -> new LarchTree(HandTreeConfiguration.CODEC, LarchTree.Kind.LARCH));
    public static final DeferredHolder<Feature<?>, LarchTree> BOG_SNAG =
            FEATURES.register("bog_snag", () -> new LarchTree(HandTreeConfiguration.CODEC, LarchTree.Kind.SNAG));
    public static final DeferredHolder<Feature<?>, LarchMuskegFeatures.Hummock> BOG_HUMMOCK =
            FEATURES.register("bog_hummock", () -> new LarchMuskegFeatures.Hummock(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, BlackwoodTree> RED_SPRUCE_TREE =
            FEATURES.register("red_spruce_tree", () -> new BlackwoodTree(HandTreeConfiguration.CODEC, BlackwoodTree.Kind.RED_SPRUCE));
    public static final DeferredHolder<Feature<?>, BlackwoodTree> GREAT_RED_SPRUCE =
            FEATURES.register("great_red_spruce", () -> new BlackwoodTree(HandTreeConfiguration.CODEC, BlackwoodTree.Kind.GREAT));
    public static final DeferredHolder<Feature<?>, BlackwoodTree> BLACK_PINE =
            FEATURES.register("black_pine", () -> new BlackwoodTree(HandTreeConfiguration.CODEC, BlackwoodTree.Kind.PINE));
    public static final DeferredHolder<Feature<?>, BlackwoodTree> BLACKWOOD_SNAG =
            FEATURES.register("blackwood_snag", () -> new BlackwoodTree(HandTreeConfiguration.CODEC, BlackwoodTree.Kind.SNAG));
    public static final DeferredHolder<Feature<?>, JacarandaTree> JACARANDA_TREE =
            FEATURES.register("jacaranda_tree", () -> new JacarandaTree(HandTreeConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, AndeanTree> ANDEAN_QUENUA =
            FEATURES.register("andean_quenua", () -> new AndeanTree(HandTreeConfiguration.CODEC, AndeanTree.Kind.QUENUA));
    public static final DeferredHolder<Feature<?>, AndeanTree> ANDEAN_KRUMMHOLZ =
            FEATURES.register("andean_krummholz", () -> new AndeanTree(HandTreeConfiguration.CODEC, AndeanTree.Kind.KRUMMHOLZ));
    public static final DeferredHolder<Feature<?>, SavannaTree> SAVANNA_BAOBAB =
            FEATURES.register("savanna_baobab", () -> new SavannaTree(HandTreeConfiguration.CODEC, SavannaTree.Kind.BAOBAB));
    public static final DeferredHolder<Feature<?>, SavannaTree> SAVANNA_UMBRELLA =
            FEATURES.register("savanna_umbrella", () -> new SavannaTree(HandTreeConfiguration.CODEC, SavannaTree.Kind.UMBRELLA));
    public static final DeferredHolder<Feature<?>, SavannaTree> MIOMBO_TREE =
            FEATURES.register("miombo_tree", () -> new SavannaTree(HandTreeConfiguration.CODEC, SavannaTree.Kind.MIOMBO));
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree> WILLOW_TREE =
            FEATURES.register("willow_tree", () -> new net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree(HandTreeConfiguration.CODEC, net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree.Kind.WILLOW));
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree> ALDER_TREE =
            FEATURES.register("alder_tree", () -> new net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree(HandTreeConfiguration.CODEC, net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree.Kind.ALDER));
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.tree.SwampAlder> SWAMP_ALDER_TREE =
            FEATURES.register("swamp_alder_tree", () -> new net.candyperfumeboy.novamterram.worldgen.tree.SwampAlder(HandTreeConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree> POPLAR_TREE =
            FEATURES.register("poplar_tree", () -> new net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree(HandTreeConfiguration.CODEC, net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree.Kind.POPLAR));
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree> BLUE_ASPEN_TREE =
            FEATURES.register("blue_aspen_tree", () -> new net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree(HandTreeConfiguration.CODEC, net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree.Kind.BLUE_ASPEN));
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree> ROSEWOOD_TREE =
            FEATURES.register("rosewood_tree", () -> new net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree(HandTreeConfiguration.CODEC, net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree.Kind.ROSEWOOD));
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree> ROSEWOOD_TALL_TREE =
            FEATURES.register("rosewood_tall_tree", () -> new net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree(HandTreeConfiguration.CODEC, net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree.Kind.ROSEWOOD_TALL));
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree> ROSEWOOD_LEANER_TREE =
            FEATURES.register("rosewood_leaner_tree", () -> new net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree(HandTreeConfiguration.CODEC, net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree.Kind.ROSEWOOD_LEANER));
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree> ROSEWOOD_YOUNG_TREE =
            FEATURES.register("rosewood_young_tree", () -> new net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree(HandTreeConfiguration.CODEC, net.candyperfumeboy.novamterram.worldgen.tree.RiparianTree.Kind.ROSEWOOD_YOUNG));
    public static final DeferredHolder<Feature<?>, CloudTree> CLOUD_ELFIN =
            FEATURES.register("cloud_elfin", () -> new CloudTree(HandTreeConfiguration.CODEC, CloudTree.Kind.ELFIN));
    public static final DeferredHolder<Feature<?>, CloudTree> CLOUD_TREE_FERN =
            FEATURES.register("cloud_tree_fern", () -> new CloudTree(HandTreeConfiguration.CODEC, CloudTree.Kind.TREE_FERN));
    public static final DeferredHolder<Feature<?>, SavannaTree> SAVANNA_SCRUB =
            FEATURES.register("savanna_scrub", () -> new SavannaTree(HandTreeConfiguration.CODEC, SavannaTree.Kind.SCRUB));
    public static final DeferredHolder<Feature<?>, TermiteMound> TERMITE_MOUND =
            FEATURES.register("termite_mound", () -> new TermiteMound(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, BlackwoodTree> RED_SHRUB =
            FEATURES.register("red_shrub", () -> new BlackwoodTree(HandTreeConfiguration.CODEC, BlackwoodTree.Kind.SHRUB));
    public static final DeferredHolder<Feature<?>, BlackwoodForestFeatures.ShoreMoss> SHORE_MOSS =
            FEATURES.register("shore_moss", () -> new BlackwoodForestFeatures.ShoreMoss(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, BlackwoodForestFeatures.HollowStump> HOLLOW_STUMP =
            FEATURES.register("hollow_stump", () -> new BlackwoodForestFeatures.HollowStump(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, BlackwoodForestFeatures.ShoreReeds> SHORE_REEDS =
            FEATURES.register("shore_reeds", () -> new BlackwoodForestFeatures.ShoreReeds(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, SilverbirchTaigaFeatures.FallenLog> COLD_FALLEN_LOG =
            FEATURES.register("cold_fallen_log", () -> new SilverbirchTaigaFeatures.FallenLog(net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration.CODEC));
    /** A fallen log with no snow on it (the red spruce logs of the Blackwood). */
    public static final DeferredHolder<Feature<?>, SilverbirchTaigaFeatures.FallenLog> BARE_FALLEN_LOG =
            FEATURES.register("bare_fallen_log", () -> new SilverbirchTaigaFeatures.FallenLog(net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration.CODEC, false));
    public static final DeferredHolder<Feature<?>, ThawMeadowsFeatures.Snow> THAW_SNOW =
            FEATURES.register("thaw_snow", () -> new ThawMeadowsFeatures.Snow(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, MyrtleTree> MYRTLE_TREE =
            FEATURES.register("myrtle_tree", () -> new MyrtleTree(HandTreeConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.aegean.SunkenRuin> SUNKEN_RUIN =
            FEATURES.register("sunken_ruin", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.aegean.SunkenRuin(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.volcanic.LavaPool> LAVA_POOL =
            FEATURES.register("lava_pool", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.volcanic.LavaPool(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.volcanic.BasaltColumns> BASALT_COLUMNS =
            FEATURES.register("basalt_columns", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.volcanic.BasaltColumns(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.volcanic.ScoriaCone> SCORIA_CONE =
            FEATURES.register("scoria_cone", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.volcanic.ScoriaCone(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.aegean.MarbleRuin> MARBLE_RUIN =
            FEATURES.register("marble_ruin", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.aegean.MarbleRuin(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, OliveTree> OLIVE_TREE =
            FEATURES.register("olive_tree", () -> new OliveTree(HandTreeConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.tree.BananaTree> BANANA_TREE =
            FEATURES.register("banana_tree", () -> new net.candyperfumeboy.novamterram.worldgen.tree.BananaTree(HandTreeConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.tree.PalmTree> PALM_TREE =
            FEATURES.register("palm_tree", () -> new net.candyperfumeboy.novamterram.worldgen.tree.PalmTree(HandTreeConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.tree.SporeTree> SPORE_TREE =
            FEATURES.register("spore_tree", () -> new net.candyperfumeboy.novamterram.worldgen.tree.SporeTree(HandTreeConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, CanopyTree> CANOPY_TREE =
            FEATURES.register("canopy_tree", () -> new CanopyTree(HandTreeConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, Cairn> CAIRN =
            FEATURES.register("cairn", () -> new Cairn(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, SilverFoxDen> SILVER_FOX_DEN =
            FEATURES.register("silver_fox_den_feature",
                    () -> new SilverFoxDen(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, PeridotSpring> PERIDOT_SPRING =
            FEATURES.register("peridot_spring_feature",
                    () -> new PeridotSpring(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, GeothermalVent> GEOTHERMAL_VENT =
            FEATURES.register("geothermal_vent_feature",
                    () -> new GeothermalVent(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, BearDen> BEAR_DEN =
            FEATURES.register("bear_den_feature",
                    () -> new BearDen(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, BluebellWoodsFeatures.Floor> BLUEBELL_FLOOR =
            FEATURES.register("bluebell_floor", () -> new BluebellWoodsFeatures.Floor(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, GreatOakRing> GREAT_OAK_RING =
            FEATURES.register("great_oak_ring", () -> new GreatOakRing(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, BluebellWoodsFeatures.Pond> BLUEBELL_POND =
            FEATURES.register("bluebell_pond", () -> new BluebellWoodsFeatures.Pond(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, SilverbirchTaigaFeatures.FallenLog> DRY_FALLEN_LOG =
            FEATURES.register("dry_fallen_log", () -> new SilverbirchTaigaFeatures.FallenLog(net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration.CODEC, false));
    public static final DeferredHolder<Feature<?>, HollowLog> FOREST_HOLLOW_LOG =
            FEATURES.register("forest_hollow_log", () -> new HollowLog(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, Stump> FOREST_STUMP =
            FEATURES.register("forest_stump", () -> new Stump(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, Apiary> FOREST_APIARY =
            FEATURES.register("forest_apiary", () -> new Apiary(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, MushroomRing> FOREST_MUSHROOM_RING =
            FEATURES.register("forest_mushroom_ring", () -> new MushroomRing(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, ForestStream> FOREST_STREAM =
            FEATURES.register("forest_stream", () -> new ForestStream(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, SealedPool> SEALED_POOL =
            FEATURES.register("sealed_pool", () -> new SealedPool(net.minecraft.world.level.levelgen.feature.configurations.DeltaFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, OzarkForestFeatures.Sinkhole> OZARK_SINKHOLE =
            FEATURES.register("ozark_sinkhole", () -> new OzarkForestFeatures.Sinkhole(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, OzarkForestFeatures.Outcrop> OZARK_OUTCROP =
            FEATURES.register("ozark_outcrop", () -> new OzarkForestFeatures.Outcrop(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, OzarkForestFeatures.Spring> OZARK_SPRING =
            FEATURES.register("ozark_spring", () -> new OzarkForestFeatures.Spring(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, OzarkForestFeatures.FallenLog> OZARK_FALLEN_LOG =
            FEATURES.register("ozark_fallen_log", () -> new OzarkForestFeatures.FallenLog(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, OzarkForestFeatures.Stump> OZARK_STUMP =
            FEATURES.register("ozark_stump", () -> new OzarkForestFeatures.Stump(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, OzarkForestFeatures.FallenLog> AUTUMNAL_FALLEN_LOG =
            FEATURES.register("autumnal_fallen_log", () -> new OzarkForestFeatures.FallenLog(NoneFeatureConfiguration.CODEC, true));
    public static final DeferredHolder<Feature<?>, OzarkForestFeatures.Stump> AUTUMNAL_STUMP =
            FEATURES.register("autumnal_stump", () -> new OzarkForestFeatures.Stump(NoneFeatureConfiguration.CODEC, true));
    public static final DeferredHolder<Feature<?>, AutumnalTaigaFeatures.Tarn> AUTUMNAL_TARN =
            FEATURES.register("autumnal_tarn", () -> new AutumnalTaigaFeatures.Tarn(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, AutumnalTaigaFeatures.Tarn> BOREAL_TARN =
            FEATURES.register("boreal_tarn", () -> new AutumnalTaigaFeatures.Tarn(NoneFeatureConfiguration.CODEC, true));
    public static final DeferredHolder<Feature<?>, HighlandFeatures.Erratic> GLACIAL_ERRATIC =
            FEATURES.register("glacial_erratic", () -> new HighlandFeatures.Erratic(NoneFeatureConfiguration.CODEC, true));
    public static final DeferredHolder<Feature<?>, HighlandFeatures.Erratic> MOSSY_ERRATIC =
            FEATURES.register("mossy_erratic", () -> new HighlandFeatures.Erratic(NoneFeatureConfiguration.CODEC, false));

    public static final DeferredHolder<Feature<?>, SaffronGroveFeatures.Oasis> SAFFRON_OASIS =
            FEATURES.register("saffron_oasis", () -> new SaffronGroveFeatures.Oasis(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, CanopyVines> CANOPY_VINES =
            FEATURES.register("canopy_vines", () -> new CanopyVines(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, FlowerArch> FOREST_ARCH =
            FEATURES.register("forest_arch", () -> new FlowerArch(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, BluebellWoodsFeatures.Ruin> BLUEBELL_RUIN =
            FEATURES.register("bluebell_ruin", () -> new BluebellWoodsFeatures.Ruin(NoneFeatureConfiguration.CODEC));

    // Limestone country underground and rock shapes (see CaveFeatures)
    public static final DeferredHolder<Feature<?>, CaveFeatures.Formations> CAVE_FORMATIONS =
            FEATURES.register("cave_formations", () -> new CaveFeatures.Formations(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, CaveFeatures.Flowstone> FLOWSTONE =
            FEATURES.register("flowstone", () -> new CaveFeatures.Flowstone(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, CaveFeatures.Terraces> TRAVERTINE_TERRACES =
            FEATURES.register("travertine_terraces", () -> new CaveFeatures.Terraces(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, CaveFeatures.NaturalBridge> NATURAL_BRIDGE =
            FEATURES.register("natural_bridge", () -> new CaveFeatures.NaturalBridge(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, CaveFeatures.ContactMarble> CONTACT_MARBLE =
            FEATURES.register("contact_marble", () -> new CaveFeatures.ContactMarble(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, CaveFeatures.Dike> DIKE =
            FEATURES.register("dike", () -> new CaveFeatures.Dike(net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration.CODEC));

    // Sparse Jungle trees (update 46, see SparseJungleTree)
    public static final DeferredHolder<Feature<?>, SparseJungleTree> SJ_EMERGENT =
            FEATURES.register("sparse_jungle_emergent", () -> new SparseJungleTree(HandTreeConfiguration.CODEC, SparseJungleTree.Style.EMERGENT));
    public static final DeferredHolder<Feature<?>, SparseJungleTree> SJ_BENT =
            FEATURES.register("sparse_jungle_bent", () -> new SparseJungleTree(HandTreeConfiguration.CODEC, SparseJungleTree.Style.BENT));
    public static final DeferredHolder<Feature<?>, SparseJungleTree> SJ_THICKET =
            FEATURES.register("sparse_jungle_thicket", () -> new SparseJungleTree(HandTreeConfiguration.CODEC, SparseJungleTree.Style.THICKET));
    public static final DeferredHolder<Feature<?>, SparseJungleTree> SJ_TEAK =
            FEATURES.register("sparse_jungle_teak", () -> new SparseJungleTree(HandTreeConfiguration.CODEC, SparseJungleTree.Style.TEAK));
    public static final DeferredHolder<Feature<?>, SparseJungleTree> SJ_GIANT =
            FEATURES.register("sparse_jungle_giant", () -> new SparseJungleTree(HandTreeConfiguration.CODEC, SparseJungleTree.Style.GIANT));

    // Amazon rainforest trees (update 62, see RainforestTree)
    public static final DeferredHolder<Feature<?>, RainforestTree> RF_GIANT =
            FEATURES.register("rainforest_giant", () -> new RainforestTree(HandTreeConfiguration.CODEC, RainforestTree.Style.GIANT));
    public static final DeferredHolder<Feature<?>, RainforestTree> RF_CANOPY =
            FEATURES.register("rainforest_canopy", () -> new RainforestTree(HandTreeConfiguration.CODEC, RainforestTree.Style.CANOPY));
    public static final DeferredHolder<Feature<?>, RainforestTree> RF_UNDERSTORY =
            FEATURES.register("rainforest_understory", () -> new RainforestTree(HandTreeConfiguration.CODEC, RainforestTree.Style.UNDERSTORY));
    public static final DeferredHolder<Feature<?>, RainforestTree> RF_PALM =
            FEATURES.register("rainforest_palm", () -> new RainforestTree(HandTreeConfiguration.CODEC, RainforestTree.Style.PALM));

    // Karst Jungle dipterocarp trees (update 63, see DipterocarpTree) and Misty Rainforest trees (see MistyTree)
    public static final DeferredHolder<Feature<?>, DipterocarpTree> DIPT_COLUMN =
            FEATURES.register("dipterocarp_column", () -> new DipterocarpTree(HandTreeConfiguration.CODEC, DipterocarpTree.Style.COLUMN));
    public static final DeferredHolder<Feature<?>, DipterocarpTree> DIPT_STRANGLER =
            FEATURES.register("dipterocarp_strangler", () -> new DipterocarpTree(HandTreeConfiguration.CODEC, DipterocarpTree.Style.STRANGLER));

    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.plant.NurseLog> NURSE_LOG =
            FEATURES.register("nurse_log", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.plant.NurseLog(
                    net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration.CODEC));

    /** A shallow pond dug into flat ground (see SurfacePool); replaces the deprecated vanilla lake. */
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.shape.SurfacePool> SURFACE_POOL =
            FEATURES.register("surface_pool", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.shape.SurfacePool(
                    net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration.CODEC));
    /** A frozen patch of ice and single-layer snow for the Mirror Mire (see MireFrost). */
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.shape.MireFrost> MIRE_FROST =
            FEATURES.register("mire_frost", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.shape.MireFrost(
                    net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC));
    /** A winding crack in the ice field (see IceCrevasse). */
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.shape.IceCrevasse> ICE_CREVASSE =
            FEATURES.register("ice_crevasse", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.shape.IceCrevasse(
                    net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC));
    /** A flooded shaft in the rock of a stony shore (see ShoreBlowhole). */
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.shape.ShoreBlowhole> SHORE_BLOWHOLE =
            FEATURES.register("shore_blowhole", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.shape.ShoreBlowhole(
                    net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC));
    /** The mushroom islands' giant mushrooms: dome, parasol, pagoda, crook, cluster and puffball (see GiantMushroom). */
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.plant.GiantMushroom> GIANT_MUSHROOM =
            FEATURES.register("giant_mushroom", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.plant.GiantMushroom(
                    net.candyperfumeboy.novamterram.worldgen.biome.features.plant.GiantMushroomConfiguration.CODEC));
    /** A ruined dry-stone sheepfold and a cairn for the Meadow (see MeadowRuins). */
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.meadow.MeadowRuins.Sheepfold> MEADOW_SHEEPFOLD =
            FEATURES.register("meadow_sheepfold", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.meadow.MeadowRuins.Sheepfold(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.meadow.MeadowRuins.Cairn> MEADOW_CAIRN =
            FEATURES.register("meadow_cairn", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.meadow.MeadowRuins.Cairn(NoneFeatureConfiguration.CODEC));
    /** Cattails standing in shallow water (see ShoreGrowth). */
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.shore.ShoreGrowth.WaterReeds> WATER_REEDS =
            FEATURES.register("water_reeds", net.candyperfumeboy.novamterram.worldgen.biome.features.shore.ShoreGrowth.WaterReeds::new);
    /** A slanted sinkhole from the surface down into a cave below (see CaveEntrance). */
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveEntrance> CAVE_ENTRANCE =
            FEATURES.register("cave_entrance", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveEntrance(
                    net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveEntrance.Config.CODEC));
    /** A grand cavern for the cave biomes: rounded chambers cut out of solid rock and dressed in the biome's rocks (see CaveChamber). */
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveChamber> CAVE_CHAMBER =
            FEATURES.register("cave_chamber", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveChamber(
                    net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveChamberConfiguration.CODEC));
    /** Rock formations for the cave biomes: spikes, leaning spires, columns, curtains, hoodoos and clusters (see CaveFormation). */
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFormation> CAVE_FORMATION =
            FEATURES.register("cave_formation", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFormation(
                    net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFormationConfiguration.CODEC));
    /** A ring of small mushrooms on mushroom ground (see FairyRing). */
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.plant.FairyRing> FAIRY_RING =
            FEATURES.register("fairy_ring", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.plant.FairyRing(
                    net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC));
    /** A mud shoal for the mangrove swamp (see MangroveShoal). */
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.plant.MangroveShoal> MANGROVE_SHOAL =
            FEATURES.register("mangrove_shoal", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.plant.MangroveShoal(NoneFeatureConfiguration.CODEC));

    /** Spanish moss let down from the trees that already stand around (see SpanishMossFeature). */
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.plant.SpanishMossFeature> SPANISH_MOSS =
            FEATURES.register("spanish_moss", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.plant.SpanishMossFeature(
                    net.candyperfumeboy.novamterram.worldgen.biome.features.plant.SpanishMossFeature.Config.CODEC));

    /** A village's own banner on a post (see VillageBanner); the village template pools place it. */
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.structure.village.VillageBanner> VILLAGE_BANNER =
            FEATURES.register("village_banner", () -> new net.candyperfumeboy.novamterram.worldgen.structure.village.VillageBanner(
                    net.candyperfumeboy.novamterram.worldgen.structure.village.VillageBanner.Config.CODEC));

    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.shape.BuriedFind> BURIED_FIND_LAND =
            FEATURES.register("buried_find_land", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.shape.BuriedFind(
                    net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC, false));
    public static final DeferredHolder<Feature<?>, net.candyperfumeboy.novamterram.worldgen.biome.features.shape.BuriedFind> BURIED_FIND_LAKE =
            FEATURES.register("buried_find_lake", () -> new net.candyperfumeboy.novamterram.worldgen.biome.features.shape.BuriedFind(
                    net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC, true));

    // Placement rules we invented (vanilla ones live in the same registry)
    public static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_TYPES =
            DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, NovamTerram.MOD_ID);

    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<BluebellWoodsFeatures.DensityFilter>> BLUEBELL_DENSITY =
            PLACEMENT_TYPES.register("bluebell_density", () -> () -> BluebellWoodsFeatures.DensityFilter.CODEC);

    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<NTPlacementFilter>> PLACEMENT_FILTER =
            PLACEMENT_TYPES.register("placement_filter", () -> () -> NTPlacementFilter.CODEC);

    public static void register(IEventBus eventBus) {
        FEATURES.register(eventBus);
        PLACEMENT_TYPES.register(eventBus);
    }
}