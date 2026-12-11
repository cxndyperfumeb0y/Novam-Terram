package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.worldgen.biome.surface.HeightFilter;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.worldgen.biome.features.*;
import net.candyperfumeboy.novamterram.worldgen.tree.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class NTFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, NovamTerram.MOD_ID);

    // One configurable rock feature for spires, hoodoos and pillars, and one for arches (see SpireConfiguration)
    public static final DeferredHolder<Feature<?>, Spire> SPIRE =
            FEATURES.register("spire", () -> new Spire(SpireConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, NaturalArch> NATURAL_ARCH =
            FEATURES.register("natural_arch", () -> new NaturalArch(SpireConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, AmberOasis> AMBER_OASIS =
            FEATURES.register("amber_oasis", () -> new AmberOasis(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, AmberDunes> AMBER_DUNES =
            FEATURES.register("amber_dunes", () -> new AmberDunes(NoneFeatureConfiguration.CODEC));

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
    public static final DeferredHolder<Feature<?>, FraserFirTree> FRASER_FIR_TREE =
            FEATURES.register("fraser_fir_tree", () -> new FraserFirTree(HandTreeConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, KrummholzBirch> KRUMMHOLZ_BIRCH =
            FEATURES.register("krummholz_birch", () -> new KrummholzBirch(HandTreeConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, RhododendronThicket> RHODODENDRON_THICKET =
            FEATURES.register("rhododendron_thicket", () -> new RhododendronThicket(HandTreeConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, MyrtleTree> MYRTLE_TREE =
            FEATURES.register("myrtle_tree", () -> new MyrtleTree(HandTreeConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, OliveTree> OLIVE_TREE =
            FEATURES.register("olive_tree", () -> new OliveTree(HandTreeConfiguration.CODEC));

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

    public static final DeferredHolder<Feature<?>, BluebellWoods.Floor> BLUEBELL_FLOOR =
            FEATURES.register("bluebell_floor", () -> new BluebellWoods.Floor(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, GreatOakRing> GREAT_OAK_RING =
            FEATURES.register("great_oak_ring", () -> new GreatOakRing(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, BluebellWoods.Pond> BLUEBELL_POND =
            FEATURES.register("bluebell_pond", () -> new BluebellWoods.Pond(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, ForestDetails.HollowLog> FOREST_HOLLOW_LOG =
            FEATURES.register("forest_hollow_log", () -> new ForestDetails.HollowLog(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, ForestDetails.Stump> FOREST_STUMP =
            FEATURES.register("forest_stump", () -> new ForestDetails.Stump(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, ForestDetails.Apiary> FOREST_APIARY =
            FEATURES.register("forest_apiary", () -> new ForestDetails.Apiary(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, ForestDetails.MushroomRing> FOREST_MUSHROOM_RING =
            FEATURES.register("forest_mushroom_ring", () -> new ForestDetails.MushroomRing(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, ForestDetails.Stream> FOREST_STREAM =
            FEATURES.register("forest_stream", () -> new ForestDetails.Stream(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, SealedPool> SEALED_POOL =
            FEATURES.register("sealed_pool", () -> new SealedPool(net.minecraft.world.level.levelgen.feature.configurations.DeltaFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, OzarkFeatures.Sinkhole> OZARK_SINKHOLE =
            FEATURES.register("ozark_sinkhole", () -> new OzarkFeatures.Sinkhole(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, OzarkFeatures.Outcrop> OZARK_OUTCROP =
            FEATURES.register("ozark_outcrop", () -> new OzarkFeatures.Outcrop(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, OzarkFeatures.Spring> OZARK_SPRING =
            FEATURES.register("ozark_spring", () -> new OzarkFeatures.Spring(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, OzarkForestFloor.FallenLog> OZARK_FALLEN_LOG =
            FEATURES.register("ozark_fallen_log", () -> new OzarkForestFloor.FallenLog(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, OzarkForestFloor.Stump> OZARK_STUMP =
            FEATURES.register("ozark_stump", () -> new OzarkForestFloor.Stump(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, OzarkForestFloor.FallenLog> AUTUMNAL_FALLEN_LOG =
            FEATURES.register("autumnal_fallen_log", () -> new OzarkForestFloor.FallenLog(NoneFeatureConfiguration.CODEC, true));
    public static final DeferredHolder<Feature<?>, OzarkForestFloor.Stump> AUTUMNAL_STUMP =
            FEATURES.register("autumnal_stump", () -> new OzarkForestFloor.Stump(NoneFeatureConfiguration.CODEC, true));
    public static final DeferredHolder<Feature<?>, AutumnalFeatures.Tarn> AUTUMNAL_TARN =
            FEATURES.register("autumnal_tarn", () -> new AutumnalFeatures.Tarn(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, AutumnalFeatures.Tarn> BOREAL_TARN =
            FEATURES.register("boreal_tarn", () -> new AutumnalFeatures.Tarn(NoneFeatureConfiguration.CODEC, true));
    public static final DeferredHolder<Feature<?>, HighlandFeatures.Erratic> GLACIAL_ERRATIC =
            FEATURES.register("glacial_erratic", () -> new HighlandFeatures.Erratic(NoneFeatureConfiguration.CODEC, true));
    public static final DeferredHolder<Feature<?>, HighlandFeatures.Erratic> MOSSY_ERRATIC =
            FEATURES.register("mossy_erratic", () -> new HighlandFeatures.Erratic(NoneFeatureConfiguration.CODEC, false));

    public static final DeferredHolder<Feature<?>, SaffronFeatures.Oasis> SAFFRON_OASIS =
            FEATURES.register("saffron_oasis", () -> new SaffronFeatures.Oasis(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, CanopyVines> CANOPY_VINES =
            FEATURES.register("canopy_vines", () -> new CanopyVines(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, ForestDetails.Arch> FOREST_ARCH =
            FEATURES.register("forest_arch", () -> new ForestDetails.Arch(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, BluebellWoods.Ruin> BLUEBELL_RUIN =
            FEATURES.register("bluebell_ruin", () -> new BluebellWoods.Ruin(NoneFeatureConfiguration.CODEC));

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

    // Placement rules we invented (vanilla ones live in the same registry)
    public static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_TYPES =
            DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, NovamTerram.MOD_ID);

    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<BluebellWoods.DensityFilter>> BLUEBELL_DENSITY =
            PLACEMENT_TYPES.register("bluebell_density", () -> () -> BluebellWoods.DensityFilter.CODEC);

    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<HeightFilter>> HEIGHT_FILTER =
            PLACEMENT_TYPES.register("height_filter", () -> () -> HeightFilter.CODEC);

    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<ConfigGate>> CONFIG_GATE =
            PLACEMENT_TYPES.register("config_gate", () -> () -> ConfigGate.CODEC);

    public static void register(IEventBus eventBus) {
        FEATURES.register(eventBus);
        PLACEMENT_TYPES.register(eventBus);
    }
}