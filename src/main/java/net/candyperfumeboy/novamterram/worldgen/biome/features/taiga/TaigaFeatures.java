package net.candyperfumeboy.novamterram.worldgen.biome.features.taiga;

import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.taiga.TaigaUnderstory;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

/**
 * The vanilla Taiga, overhauled but keeping its vanilla trees: fraser firs, spire and windswept spruces and black spruces are added
 * among them, with grassy clearings (grass and flowers) and the shared understory (see TaigaUnderstory). Podzol is rare in the
 * plain taiga's ground (see NTSurfaceRules). The other three taigas have their own classes.
 */
public final class TaigaFeatures {
    private TaigaFeatures() {}

    private static final String PREFIX = "taiga_revamp_";
    private static final ResourceKey<PlacedFeature> TAIGA_FIR = NTPlacedFeatures.registerKey(PREFIX + "taiga_fir");
    private static final ResourceKey<PlacedFeature> TAIGA_SPIRE = NTPlacedFeatures.registerKey(PREFIX + "taiga_spire_spruce");
    private static final ResourceKey<PlacedFeature> TAIGA_WIND = NTPlacedFeatures.registerKey(PREFIX + "taiga_windswept_spruce");
    private static final ResourceKey<PlacedFeature> TAIGA_BLACK = NTPlacedFeatures.registerKey(PREFIX + "taiga_black_spruce");
    private static final ResourceKey<PlacedFeature> CLEARING_GRASS = NTPlacedFeatures.registerKey(PREFIX + "clearing_grass");
    private static final ResourceKey<PlacedFeature> CLEARING_FLOWERS = NTPlacedFeatures.registerKey(PREFIX + "clearing_flowers");
    private static final ResourceKey<BiomeModifier> ADD_TAIGA = NTBiomeModifiers.registerKey("taiga_revamp_taiga");
    private static final ResourceKey<BiomeModifier> ADD_CLEARINGS = NTBiomeModifiers.registerKey("taiga_revamp_clearings");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("trees");
        TaigaUnderstory.tree(context, configured.getOrThrow(NTConfiguredFeatures.FRASER_FIR_KEY), TAIGA_FIR, RarityFilter.onAverageOnceEvery(3));
        TaigaUnderstory.tree(context, configured.getOrThrow(NTConfiguredFeatures.SPIRE_SPRUCE_KEY), TAIGA_SPIRE, RarityFilter.onAverageOnceEvery(5));
        TaigaUnderstory.tree(context, configured.getOrThrow(NTConfiguredFeatures.WINDSWEPT_SPRUCE_KEY), TAIGA_WIND, RarityFilter.onAverageOnceEvery(6));
        TaigaUnderstory.tree(context, configured.getOrThrow(NTConfiguredFeatures.BLACK_SPRUCE_KEY), TAIGA_BLACK, RarityFilter.onAverageOnceEvery(3));
        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, CLEARING_GRASS, configured.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, CLEARING_FLOWERS, configured.getOrThrow(VegetationFeatures.FLOWER_DEFAULT),
                NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.gate(null);
        TaigaUnderstory.placed(context, PREFIX, true);
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        HolderSet<Biome> biome = HolderSet.direct(biomes.getOrThrow(Biomes.TAIGA));
        context.register(ADD_TAIGA, new BiomeModifiers.AddFeaturesBiomeModifier(biome,
                HolderSet.direct(features.getOrThrow(TAIGA_FIR), features.getOrThrow(TAIGA_SPIRE), features.getOrThrow(TAIGA_WIND),
                        features.getOrThrow(TAIGA_BLACK)),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(ADD_CLEARINGS, new BiomeModifiers.AddFeaturesBiomeModifier(biome,
                HolderSet.direct(features.getOrThrow(CLEARING_GRASS), features.getOrThrow(CLEARING_FLOWERS)),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        TaigaUnderstory.modifiers(context, features, biome, "taiga_revamp_", PREFIX, true);
    }
}
