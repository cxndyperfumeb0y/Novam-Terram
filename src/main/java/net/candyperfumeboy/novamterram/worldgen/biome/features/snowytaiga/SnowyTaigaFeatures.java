package net.candyperfumeboy.novamterram.worldgen.biome.features.snowytaiga;

import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.taiga.TaigaUnderstory;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

/**
 * The Snowy Taiga, overhauled but keeping its vanilla trees: snow-laden, windswept and black spruces are added among them, with
 * patches of old snow on the ground and the shared understory (see TaigaUnderstory), without the chanterelles, huckleberries and moss
 * of the milder taigas.
 */
public final class SnowyTaigaFeatures {
    private SnowyTaigaFeatures() {}

    private static final String PREFIX = "snowy_taiga_";
    private static final ResourceKey<PlacedFeature> LADEN = NTPlacedFeatures.registerKey("taiga_revamp_snowy_laden_spruce");
    private static final ResourceKey<PlacedFeature> WIND = NTPlacedFeatures.registerKey("taiga_revamp_snowy_windswept_spruce");
    private static final ResourceKey<PlacedFeature> BLACK = NTPlacedFeatures.registerKey("taiga_revamp_snowy_black_spruce");
    private static final ResourceKey<PlacedFeature> SNOW_PATCHES = NTPlacedFeatures.registerKey("taiga_revamp_snow_patches");
    private static final ResourceKey<BiomeModifier> ADD_SNOWY = NTBiomeModifiers.registerKey("taiga_revamp_snowy");
    private static final ResourceKey<BiomeModifier> ADD_SNOW_LITTER = NTBiomeModifiers.registerKey("taiga_revamp_snow_litter");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("trees");
        TaigaUnderstory.tree(context, configured.getOrThrow(NTConfiguredFeatures.SNOWY_SPRUCE_KEY), LADEN, RarityFilter.onAverageOnceEvery(2));
        TaigaUnderstory.tree(context, configured.getOrThrow(NTConfiguredFeatures.WINDSWEPT_SPRUCE_KEY), WIND, RarityFilter.onAverageOnceEvery(8));
        TaigaUnderstory.tree(context, configured.getOrThrow(NTConfiguredFeatures.BLACK_SPRUCE_KEY), BLACK, RarityFilter.onAverageOnceEvery(3));
        NTPlacedFeatures.gate("terrain");
        NTPlacedFeatures.register(context, SNOW_PATCHES, configured.getOrThrow(NTConfiguredFeatures.MUSKEG_SNOW_PATCH),
                NTPlacedFeatures.onGround(CountPlacement.of(3)));
        NTPlacedFeatures.gate(null);
        TaigaUnderstory.placed(context, PREFIX, false);
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        HolderSet<Biome> biome = HolderSet.direct(biomes.getOrThrow(Biomes.SNOWY_TAIGA));
        context.register(ADD_SNOWY, new BiomeModifiers.AddFeaturesBiomeModifier(biome,
                HolderSet.direct(features.getOrThrow(LADEN), features.getOrThrow(WIND), features.getOrThrow(BLACK)),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(ADD_SNOW_LITTER, new BiomeModifiers.AddFeaturesBiomeModifier(biome,
                HolderSet.direct(features.getOrThrow(SNOW_PATCHES)), GenerationStep.Decoration.VEGETAL_DECORATION));
        TaigaUnderstory.modifiers(context, features, biome, "snowy_taiga_", PREFIX, false);
    }
}
