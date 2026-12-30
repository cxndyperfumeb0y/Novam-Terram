package net.candyperfumeboy.novamterram.worldgen.biome.features.sprucetaiga;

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
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

/**
 * The Old Growth Spruce Taiga, overhauled but keeping its vanilla trees: spire spruces are added among them, with the shared
 * understory (see TaigaUnderstory).
 */
public final class OldGrowthSpruceTaigaFeatures {
    private OldGrowthSpruceTaigaFeatures() {}

    private static final String PREFIX = "old_growth_spruce_taiga_";
    private static final ResourceKey<PlacedFeature> SPIRE = NTPlacedFeatures.registerKey("taiga_revamp_spruce_spire_spruce");
    private static final ResourceKey<BiomeModifier> ADD_TREES = NTBiomeModifiers.registerKey("taiga_revamp_old_growth_spruce");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("trees");
        TaigaUnderstory.tree(context, configured.getOrThrow(NTConfiguredFeatures.SPIRE_SPRUCE_KEY), SPIRE, RarityFilter.onAverageOnceEvery(4));
        NTPlacedFeatures.gate(null);
        TaigaUnderstory.placed(context, PREFIX, true);
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        HolderSet<Biome> biome = HolderSet.direct(biomes.getOrThrow(Biomes.OLD_GROWTH_SPRUCE_TAIGA));
        context.register(ADD_TREES, new BiomeModifiers.AddFeaturesBiomeModifier(biome,
                HolderSet.direct(features.getOrThrow(SPIRE)), GenerationStep.Decoration.VEGETAL_DECORATION));
        TaigaUnderstory.modifiers(context, features, biome, PREFIX, PREFIX, true);
    }
}
