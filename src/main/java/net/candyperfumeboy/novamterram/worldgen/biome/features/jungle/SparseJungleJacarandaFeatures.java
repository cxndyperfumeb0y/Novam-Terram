package net.candyperfumeboy.novamterram.worldgen.biome.features.jungle;

import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

/** Jacaranda trees among the vanilla trees of the Sparse Jungle (only that biome has the feature, so no ordering conflicts). */
public final class SparseJungleJacarandaFeatures {
    private SparseJungleJacarandaFeatures() {}

    private static final ResourceKey<BiomeModifier> REMOVE_TREES = NTBiomeModifiers.registerKey("sparse_jungle_remove_trees");
    private static final ResourceKey<BiomeModifier> JACARANDA = NTBiomeModifiers.registerKey("sparse_jungle_jacaranda");

    public static void modifiers(net.minecraft.data.worldgen.BootstrapContext<BiomeModifier> context,
                          HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        // the vanilla trees of the Sparse Jungle give way: only jacarandas grow here, and not many
        context.register(REMOVE_TREES, new net.candyperfumeboy.novamterram.worldgen.NTBiomeModifierTypes.GatedRemove(
                HolderSet.direct(biomes.getOrThrow(Biomes.SPARSE_JUNGLE)),
                HolderSet.direct(features.getOrThrow(net.minecraft.data.worldgen.placement.VegetationPlacements.TREES_SPARSE_JUNGLE)),
                GenerationStep.Decoration.VEGETAL_DECORATION, "jungle"));
        context.register(JACARANDA, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.SPARSE_JUNGLE)),
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.JUNGLE_JACARANDA_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION));
    }
}
