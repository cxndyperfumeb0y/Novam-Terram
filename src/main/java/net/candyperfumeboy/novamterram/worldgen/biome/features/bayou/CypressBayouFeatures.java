package net.candyperfumeboy.novamterram.worldgen.biome.features.bayou;

import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.swamp.WetlandKit;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/**
 * The Cypress Bayou's own plants: heavy Spanish moss, deathcaps, inkcaps and the giant deathcap. (Its cypresses and its
 * look belong to the biome itself: NTBiomeFactory lists these keys, moss last, because the moss hangs from trees that must
 * already stand.) The bayou's witch huts are a reskin structure: see worldgen/structure.
 */
public final class CypressBayouFeatures {
    private CypressBayouFeatures() {}

    private static ResourceKey<PlacedFeature> pkey(String name) { return NTPlacedFeatures.registerKey(name); }

    public static final ResourceKey<PlacedFeature> BAYOU_MOSS = pkey("bayou_spanish_moss");
    public static final ResourceKey<PlacedFeature> BAYOU_DEATHCAPS = pkey("bayou_deathcaps");
    public static final ResourceKey<PlacedFeature> BAYOU_INKCAPS = pkey("bayou_inkcaps");
    public static final ResourceKey<PlacedFeature> BAYOU_BIG_DEATHCAP = pkey("bayou_big_deathcap");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("trees");
        NTPlacedFeatures.register(context, BAYOU_BIG_DEATHCAP, c.getOrThrow(WetlandKit.BIG_DEATHCAP), spaced(RarityFilter.onAverageOnceEvery(9)));
        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, BAYOU_MOSS, c.getOrThrow(WetlandKit.MOSS_HEAVY), WetlandKit.mossAt(2));
        NTPlacedFeatures.register(context, BAYOU_DEATHCAPS, c.getOrThrow(WetlandKit.DEATHCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, BAYOU_INKCAPS, c.getOrThrow(WetlandKit.INKCAP_PATCH), NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(7)));
        NTPlacedFeatures.gate(null);
    }
}
