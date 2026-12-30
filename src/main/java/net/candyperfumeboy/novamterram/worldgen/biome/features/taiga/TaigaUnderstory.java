package net.candyperfumeboy.novamterram.worldgen.biome.features.taiga;

import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/**
 * The understory every vanilla taiga gets: berry thickets, fallen logs, hollow stumps, snags, mossy boulders, ferns, grass,
 * berry bushes, mushrooms, a berry glade, a mushroom ring and a giant stump, plus (everywhere except the snowy taiga)
 * chanterelles, huckleberries and moss. Each taiga's own class (TaigaFeatures, SnowyTaigaFeatures, OldGrowthPineTaigaFeatures,
 * OldGrowthSpruceTaigaFeatures) calls this with its own name prefix, so every biome gets placed features of its own and
 * the shared list is always in the same order: no "feature order cycle" can come from it.
 */
public final class TaigaUnderstory {
    private TaigaUnderstory() {}

    private static ResourceKey<PlacedFeature> key(String prefix, String name) {
        return NTPlacedFeatures.registerKey(prefix + name);
    }

    /** Registers the understory's placed features, named {@code prefix + name}. mild = also chanterelles, huckleberries and moss. */
    public static void placed(BootstrapContext<PlacedFeature> context, String prefix, boolean mild) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("plants");
        plant(context, prefix, "berries", configured.getOrThrow(NTConfiguredFeatures.BLUEBERRY_PATCH), RarityFilter.onAverageOnceEvery(2));
        plant(context, prefix, "ferns", configured.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN), CountPlacement.of(3));
        plant(context, prefix, "grass", configured.getOrThrow(VegetationFeatures.PATCH_GRASS), CountPlacement.of(2));
        plant(context, prefix, "berry_bushes", configured.getOrThrow(VegetationFeatures.PATCH_BERRY_BUSH), RarityFilter.onAverageOnceEvery(3));
        plant(context, prefix, "mushrooms", configured.getOrThrow(NTConfiguredFeatures.BLACKWOOD_MUSHROOMS_KEY), RarityFilter.onAverageOnceEvery(3));
        plant(context, prefix, "berry_glade", configured.getOrThrow(NTConfiguredFeatures.BLUEBERRY_PATCH), RarityFilter.onAverageOnceEvery(14));
        plant(context, prefix, "mushroom_ring", configured.getOrThrow(NTConfiguredFeatures.FOREST_MUSHROOM_RING), RarityFilter.onAverageOnceEvery(22));
        if (mild) {
            plant(context, prefix, "chanterelles", configured.getOrThrow(NTConfiguredFeatures.CHANTERELLE_PATCH), RarityFilter.onAverageOnceEvery(4));
            plant(context, prefix, "huckleberry", configured.getOrThrow(NTConfiguredFeatures.HUCKLEBERRY_PATCH), RarityFilter.onAverageOnceEvery(3));
        }
        NTPlacedFeatures.gate("terrain");
        ground(context, prefix, "mossy_erratic", configured.getOrThrow(NTConfiguredFeatures.MOSSY_ERRATIC), RarityFilter.onAverageOnceEvery(24));
        ground(context, prefix, "giant_stump", configured.getOrThrow(NTConfiguredFeatures.HOLLOW_STUMP_KEY), RarityFilter.onAverageOnceEvery(16));
        ground(context, prefix, "fallen_logs_more", configured.getOrThrow(NTConfiguredFeatures.FALLEN_SPRUCE_KEY), RarityFilter.onAverageOnceEvery(3));
        ground(context, prefix, "fallen_logs", configured.getOrThrow(NTConfiguredFeatures.FALLEN_SPRUCE_KEY), RarityFilter.onAverageOnceEvery(2));
        ground(context, prefix, "hollow_stumps", configured.getOrThrow(NTConfiguredFeatures.HOLLOW_STUMP_KEY), RarityFilter.onAverageOnceEvery(4));
        ground(context, prefix, "snags", configured.getOrThrow(NTConfiguredFeatures.TAIGA_SNAG_KEY), RarityFilter.onAverageOnceEvery(5));
        ground(context, prefix, "boulders", configured.getOrThrow(NTConfiguredFeatures.MOSSY_COBBLESTONE_BOULDER), RarityFilter.onAverageOnceEvery(6));
        if (mild) {
            ground(context, prefix, "moss", configured.getOrThrow(NTConfiguredFeatures.SHORE_MOSS_KEY), CountPlacement.of(5));
        }
        NTPlacedFeatures.gate(null);
    }

    /** The three shared modifiers for one taiga, named {@code modifierPrefix + extras / understory / mild_understory}. */
    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<PlacedFeature> features, HolderSet<Biome> biome,
                                 String modifierPrefix, String prefix, boolean mild) {
        add(context, features, modifierPrefix + "extras", biome, prefix, "berry_glade", "mushroom_ring", "mossy_erratic", "giant_stump");
        add(context, features, modifierPrefix + "understory", biome, prefix, "berries", "fallen_logs", "hollow_stumps", "snags", "boulders",
                "ferns", "grass", "berry_bushes", "mushrooms", "fallen_logs_more");
        if (mild) {
            add(context, features, modifierPrefix + "mild_understory", biome, prefix, "chanterelles", "huckleberry", "moss");
        }
    }

    private static void add(BootstrapContext<BiomeModifier> context, HolderGetter<PlacedFeature> features, String modifier,
                            HolderSet<Biome> biome, String prefix, String... names) {
        List<Holder<PlacedFeature>> list = new ArrayList<>();
        for (String name : names) {
            list.add(features.getOrThrow(key(prefix, name)));
        }
        context.register(NTBiomeModifiers.registerKey(modifier), new BiomeModifiers.AddFeaturesBiomeModifier(
                biome, HolderSet.direct(list), GenerationStep.Decoration.VEGETAL_DECORATION));
    }

    /** One tree placed feature on dry, spaced ground. */
    public static void tree(BootstrapContext<PlacedFeature> context, Holder<ConfiguredFeature<?, ?>> feature,
                            ResourceKey<PlacedFeature> key, PlacementModifier howMany) {
        NTPlacedFeatures.register(context, key, feature, spaced(howMany));
    }

    private static void plant(BootstrapContext<PlacedFeature> context, String prefix, String name,
                              Holder<ConfiguredFeature<?, ?>> feature, PlacementModifier howOften) {
        NTPlacedFeatures.register(context, key(prefix, name), feature, NTPlacedFeatures.onSurface(howOften));
    }

    private static void ground(BootstrapContext<PlacedFeature> context, String prefix, String name,
                               Holder<ConfiguredFeature<?, ?>> feature, PlacementModifier howOften) {
        NTPlacedFeatures.register(context, key(prefix, name), feature, NTPlacedFeatures.onGround(howOften));
    }
}
