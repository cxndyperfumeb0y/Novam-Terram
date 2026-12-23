package net.candyperfumeboy.novamterram.worldgen.biome.features;

import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Revamps the vanilla savannas in place: the acacia trees give way to rare giant baobabs, tall umbrella trees and
 * low thorn scrub, with termite mounds, waterholes, granite kopjes, fallen logs, long grass and warm flowers.
 * <p>
 * Savanna uses the base placed features. Savanna Plateau and Windswept Savanna each get their own copies (see
 * {@link #variants}), so the three biomes share no placed feature and a "feature order cycle" cannot happen.
 */
public final class SavannaRevamp {
    private SavannaRevamp() {}

    private static final ResourceKey<BiomeModifier> REMOVE_VANILLA_TREES = NTBiomeModifiers.registerKey("savanna_remove_vanilla_trees");

    private static final List<ResourceKey<PlacedFeature>> BASE = List.of(
            NTPlacedFeatures.SAVANNA_BAOBAB_PLACED, NTPlacedFeatures.SAVANNA_UMBRELLA_PLACED,
            NTPlacedFeatures.SAVANNA_SCRUB_PLACED, NTPlacedFeatures.SAVANNA_GRASS_PLACED,
            NTPlacedFeatures.SAVANNA_TALL_PLACED, NTPlacedFeatures.SAVANNA_FLOWERS_PLACED, NTPlacedFeatures.SAVANNA_LOG_PLACED,
            NTPlacedFeatures.SAVANNA_MOUND_PLACED, NTPlacedFeatures.SAVANNA_POOL_PLACED,
            NTPlacedFeatures.SAVANNA_BOULDER_PLACED);

    private static final List<ResourceKey<PlacedFeature>> FULL = List.of(
            NTPlacedFeatures.SAVANNA_BAOBAB_PLACED, NTPlacedFeatures.SAVANNA_UMBRELLA_PLACED,
            NTPlacedFeatures.SAVANNA_SCRUB_PLACED, NTPlacedFeatures.SAVANNA_GRASS_PLACED,
            NTPlacedFeatures.SAVANNA_TALL_PLACED, NTPlacedFeatures.SAVANNA_FLOWERS_PLACED, NTPlacedFeatures.SAVANNA_LOG_PLACED,
            NTPlacedFeatures.SAVANNA_MOUND_PLACED);

    private static final List<ResourceKey<PlacedFeature>> WINDSWEPT = List.of(
            NTPlacedFeatures.SAVANNA_SCRUB_PLACED, NTPlacedFeatures.SAVANNA_GRASS_PLACED,
            NTPlacedFeatures.SAVANNA_TALL_PLACED, NTPlacedFeatures.SAVANNA_FLOWERS_PLACED, NTPlacedFeatures.SAVANNA_LOG_PLACED);

    private static ResourceKey<PlacedFeature> variantKey(ResourceKey<PlacedFeature> base, String biome) {
        return NTPlacedFeatures.registerKey(biome + "_" + base.location().getPath());
    }

    private static ResourceKey<PlacedFeature> forBiome(ResourceKey<PlacedFeature> base, String biome) {
        return biome.equals("savanna") ? base : variantKey(base, biome);
    }

    /** Copies for the plateau (one extra harmless count of 1) and the windswept savanna (two). */
    public static void variants(BootstrapContext<PlacedFeature> context) {
        for (ResourceKey<PlacedFeature> base : BASE) {
            PlacedFeature built = NTPlacedFeatures.BUILT.get(base);
            for (int i = 1; i <= 2; i++) {
                List<PlacementModifier> placement = new ArrayList<>(built.placement());
                for (int n = 0; n < i; n++) placement.add(CountPlacement.of(1));
                context.register(variantKey(base, i == 1 ? "plateau" : "windswept"), new PlacedFeature(built.feature(), placement));
            }
        }
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        context.register(REMOVE_VANILLA_TREES, new net.candyperfumeboy.novamterram.worldgen.NTBiomeModifierTypes.GatedRemove(
                HolderSet.direct(biomes.getOrThrow(Biomes.SAVANNA), biomes.getOrThrow(Biomes.SAVANNA_PLATEAU)),
                HolderSet.direct(features.getOrThrow(VegetationPlacements.TREES_SAVANNA)),
                GenerationStep.Decoration.VEGETAL_DECORATION, "savanna"));

        add(context, biomes, features, "savanna", Biomes.SAVANNA, FULL);
        add(context, biomes, features, "plateau", Biomes.SAVANNA_PLATEAU, FULL);
        add(context, biomes, features, "windswept", Biomes.WINDSWEPT_SAVANNA, WINDSWEPT);
    }

    private static void add(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features,
                            String name, ResourceKey<Biome> biome, List<ResourceKey<PlacedFeature>> vegetal) {
        HolderSet<Biome> where = HolderSet.direct(biomes.getOrThrow(biome));
        context.register(NTBiomeModifiers.registerKey(name + "_savanna_vegetation"), new BiomeModifiers.AddFeaturesBiomeModifier(where,
                HolderSet.direct(vegetal.stream().map(k -> features.getOrThrow(forBiome(k, name))).toList()),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        // the waterholes and kopjes (not on the windswept savanna's slopes)
        if (!name.equals("windswept")) {
            context.register(NTBiomeModifiers.registerKey(name + "_savanna_waterholes"), new BiomeModifiers.AddFeaturesBiomeModifier(where,
                    HolderSet.direct(features.getOrThrow(forBiome(NTPlacedFeatures.SAVANNA_POOL_PLACED, name))),
                    GenerationStep.Decoration.LAKES));
        }
        context.register(NTBiomeModifiers.registerKey(name + "_savanna_kopjes"), new BiomeModifiers.AddFeaturesBiomeModifier(where,
                HolderSet.direct(features.getOrThrow(forBiome(NTPlacedFeatures.SAVANNA_BOULDER_PLACED, name))),
                GenerationStep.Decoration.LOCAL_MODIFICATIONS));
    }
}
