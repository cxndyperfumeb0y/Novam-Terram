package net.candyperfumeboy.novamterram.worldgen.biome.features.den;

import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.Holder;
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

import java.util.ArrayList;
import java.util.List;

/** Rabbit burrows in every biome where vanilla rabbits live. One modifier, one placed feature. */
public final class BurrowFeatures {
    private BurrowFeatures() {}

    private static final ResourceKey<PlacedFeature> BURROW = NTPlacedFeatures.registerKey("rabbit_burrow_placed");
    private static final ResourceKey<BiomeModifier> ADD_BURROWS = NTBiomeModifiers.registerKey("rabbit_burrows");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("landforms");
        NTPlacedFeatures.register(context, BURROW, c.getOrThrow(NTConfiguredFeatures.RABBIT_BURROW_KEY),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(4)));
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        List<Holder<Biome>> where = new ArrayList<>();
        for (ResourceKey<Biome> b : List.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW, Biomes.FLOWER_FOREST, Biomes.TAIGA,
                Biomes.SNOWY_TAIGA, Biomes.SNOWY_PLAINS, Biomes.DESERT, Biomes.FOREST, Biomes.BIRCH_FOREST)) {
            where.add(biomes.getOrThrow(b));
        }
        context.register(ADD_BURROWS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(where), HolderSet.direct(features.getOrThrow(BURROW)), GenerationStep.Decoration.LOCAL_MODIFICATIONS));
    }
}
