package net.candyperfumeboy.novamterram.worldgen.biome.features.desert;

import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

/**
 * Overhauls the vanilla desert in place (no oasis: the Riverine Oasis covers that): tall sandstone buttes and pillars,
 * sandstone boulders, and marigolds and prickly pears among the dead bushes. The ground itself (sand and
 * gravel pavement) comes from the desert surface rule in NTSurfaceRules.
 * <p>
 * Every placed feature here is used by the desert alone, so no "feature order cycle" can come from it.
 */
public final class DesertFeatures {
    private DesertFeatures() {}

    private static final ResourceKey<BiomeModifier> VEGETATION = NTBiomeModifiers.registerKey("desert_vegetation");
    private static final ResourceKey<BiomeModifier> LANDFORMS = NTBiomeModifiers.registerKey("desert_landforms");

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        HolderSet<Biome> desert = HolderSet.direct(biomes.getOrThrow(Biomes.DESERT));
        context.register(VEGETATION, new BiomeModifiers.AddFeaturesBiomeModifier(desert,
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.DESERT_FLOWERS_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(LANDFORMS, new BiomeModifiers.AddFeaturesBiomeModifier(desert,
                HolderSet.direct(features.getOrThrow(NTPlacedFeatures.DESERT_BUTTE_PLACED),
                        features.getOrThrow(NTPlacedFeatures.DESERT_ROCK_PLACED)),
                GenerationStep.Decoration.LOCAL_MODIFICATIONS));
    }
}
