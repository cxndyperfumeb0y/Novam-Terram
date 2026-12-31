package net.candyperfumeboy.novamterram.worldgen.biome.features.maquis;

import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.aegean.MediterraneanKit;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement;
import net.minecraft.world.level.levelgen.placement.NoiseThresholdCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/**
 * The Maquis (update 159 overhaul): the dense evergreen scrub of the hills above the Aegean Coast. Thickets of olive-leaf scrub
 * (the same leaves as the olive trees, so the hillside is one colour), dark holm oaks, a few cypresses and wild olives, with
 * lavender, dry grass and wildflowers underneath, and white outcrops. NTBiomeFactory lists these keys.
 */
public final class MaquisFeatures {
    private MaquisFeatures() {}

    private static ResourceKey<PlacedFeature> pkey(String name) { return NTPlacedFeatures.registerKey(name); }

    public static final ResourceKey<PlacedFeature> THICKETS = pkey("maquis_thickets");
    public static final ResourceKey<PlacedFeature> HOLM_OAKS = pkey("maquis_holm_oaks");
    public static final ResourceKey<PlacedFeature> CYPRESSES = pkey("maquis_cypresses");
    public static final ResourceKey<PlacedFeature> WILD_OLIVES = pkey("maquis_wild_olives");
    public static final ResourceKey<PlacedFeature> LAVENDER = pkey("maquis_lavender");
    public static final ResourceKey<PlacedFeature> LAVENDER_PETALS = pkey("maquis_lavender_petals");
    public static final ResourceKey<PlacedFeature> GRASS = pkey("maquis_dry_grass");
    public static final ResourceKey<PlacedFeature> WILDFLOWERS = pkey("maquis_wildflowers");
    public static final ResourceKey<PlacedFeature> OUTCROPS = pkey("calcite_boulder_maquis");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("trees");
        // the noise makes dense stands and open patches, as in a real maquis
        NTPlacedFeatures.register(context, THICKETS, MediterraneanKit.oliveScrub(),
                NTPlacedFeatures.onDryGround(NoiseBasedCountPlacement.of(14, 60.0D, 0.2D)));
        NTPlacedFeatures.register(context, HOLM_OAKS, MediterraneanKit.holmOak(), spaced(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.register(context, CYPRESSES, MediterraneanKit.cypress(), spaced(RarityFilter.onAverageOnceEvery(9)));
        NTPlacedFeatures.register(context, WILD_OLIVES, c.getOrThrow(NTConfiguredFeatures.OLIVE_TREE_KEY), spaced(RarityFilter.onAverageOnceEvery(10)));
        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, LAVENDER, c.getOrThrow(NTConfiguredFeatures.LAVENDER_PATCH), NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.register(context, LAVENDER_PETALS, c.getOrThrow(NTConfiguredFeatures.LAVENDER_PETALS_PATCH), NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(5)));
        NTPlacedFeatures.register(context, GRASS, c.getOrThrow(NTConfiguredFeatures.MEDITERRANEAN_GRASS),
                NTPlacedFeatures.onSurface(NoiseThresholdCountPlacement.of(-0.8D, 5, 10)));
        NTPlacedFeatures.register(context, WILDFLOWERS, MediterraneanKit.wildflowers(), NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.gate("terrain");
        NTPlacedFeatures.register(context, OUTCROPS, c.getOrThrow(NTConfiguredFeatures.CALCITE_BOULDER), NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(12)));
        NTPlacedFeatures.gate(null);
    }
}
