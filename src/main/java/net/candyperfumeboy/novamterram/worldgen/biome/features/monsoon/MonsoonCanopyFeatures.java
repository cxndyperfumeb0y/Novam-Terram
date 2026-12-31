package net.candyperfumeboy.novamterram.worldgen.biome.features.monsoon;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedTrees;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.candyperfumeboy.novamterram.worldgen.tree.HandTreeConfiguration;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.List;

/**
 * Update 154: the Monsoon Forest's own features, kept apart from every other biome. The base biome (NTBiomeFactory / MonsoonForestFeatures)
 * still has its pools, mud wallows, flowers, ferns, bamboo and the classic umbrella rosewood; this adds
 * <ul>
 *   <li>rosewood in four forms (the umbrella, an emergent giant on buttresses, a leaning bent tree, a slim young tree), so no two stands look alike;</li>
 *   <li>teak, banana clumps, hanging vines and mossy boulders, and pandas in the bamboo.</li>
 * </ul>
 */
public final class MonsoonCanopyFeatures {
    private MonsoonCanopyFeatures() {}

    private static ResourceKey<ConfiguredFeature<?, ?>> cKey(String name) {
        return NTConfiguredFeatures.registerKey("monsoon_" + name);
    }

    private static ResourceKey<PlacedFeature> pKey(String name) {
        return NTPlacedFeatures.registerKey("monsoon_revamp_" + name);
    }

    private static final ResourceKey<ConfiguredFeature<?, ?>> TALL = cKey("rosewood_tall");
    private static final ResourceKey<ConfiguredFeature<?, ?>> LEANER = cKey("rosewood_leaner");
    private static final ResourceKey<ConfiguredFeature<?, ?>> YOUNG = cKey("rosewood_young");
    private static final ResourceKey<ConfiguredFeature<?, ?>> BANANA = cKey("banana");

    private static final ResourceKey<PlacedFeature> TALL_PLACED = pKey("rosewood_tall");
    private static final ResourceKey<PlacedFeature> LEANER_PLACED = pKey("rosewood_leaner");
    private static final ResourceKey<PlacedFeature> YOUNG_PLACED = pKey("rosewood_young");
    private static final ResourceKey<PlacedFeature> TEAK_PLACED = pKey("teak");
    private static final ResourceKey<PlacedFeature> BANANA_PLACED = pKey("banana");
    private static final ResourceKey<PlacedFeature> VINES_PLACED = pKey("vines");
    private static final ResourceKey<PlacedFeature> BOULDER_PLACED = pKey("boulder");

    private static final ResourceKey<BiomeModifier> ADD_FEATURES = NTBiomeModifiers.registerKey("monsoon_revamp");
    private static final ResourceKey<BiomeModifier> ADD_PANDAS = NTBiomeModifiers.registerKey("monsoon_pandas");

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        NTConfiguredFeatures.register(context, TALL, NTFeatures.ROSEWOOD_TALL_TREE.get(),
                HandTreeConfiguration.of(NTBlocks.ROSEWOOD.log.get(), NTBlocks.ROSEWOOD.leaves.get(), 20, 5.2F, 0F));
        NTConfiguredFeatures.register(context, LEANER, NTFeatures.ROSEWOOD_LEANER_TREE.get(),
                HandTreeConfiguration.of(NTBlocks.ROSEWOOD.log.get(), NTBlocks.ROSEWOOD.leaves.get(), 11, 3.8F, 0F));
        NTConfiguredFeatures.register(context, YOUNG, NTFeatures.ROSEWOOD_YOUNG_TREE.get(),
                HandTreeConfiguration.of(NTBlocks.ROSEWOOD.log.get(), NTBlocks.ROSEWOOD.leaves.get(), 7, 2.8F, 0F));
        NTConfiguredFeatures.register(context, BANANA, NTFeatures.BANANA_TREE.get(),
                HandTreeConfiguration.of(NTBlocks.BANANA_STEM.get(), NTBlocks.BANANA_LEAVES.get(), 5, 4F, 0F));
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("trees");
        NTPlacedFeatures.register(context, TALL_PLACED, c.getOrThrow(TALL), NTPlacedTrees.spacedTallDryGround(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, LEANER_PLACED, c.getOrThrow(LEANER), NTPlacedTrees.spacedDryGround(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, YOUNG_PLACED, c.getOrThrow(YOUNG), NTPlacedTrees.spacedDryGround(CountPlacement.of(UniformInt.of(1, 2))));
        NTPlacedFeatures.register(context, TEAK_PLACED, c.getOrThrow(NTConfiguredFeatures.ROSEWOOD_TREE_KEY),
                NTPlacedTrees.spacedDryGround(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, BANANA_PLACED, c.getOrThrow(BANANA), NTPlacedTrees.spacedDryGround(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.gate("plants");
        // vines hanging from the trunks and crowns (vanilla jungle's own placement)
        NTPlacedFeatures.register(context, VINES_PLACED, c.getOrThrow(VegetationFeatures.VINES), List.of(
                CountPlacement.of(40), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(64), VerticalAnchor.absolute(110)), BiomeFilter.biome()));
        NTPlacedFeatures.gate("terrain");
        NTPlacedFeatures.register(context, BOULDER_PLACED, c.getOrThrow(NTConfiguredFeatures.MOSSY_COBBLESTONE_BOULDER),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(8)));
        NTPlacedFeatures.gate(null);
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> f = context.lookup(Registries.PLACED_FEATURE);
        HolderSet<Biome> monsoon = HolderSet.direct(biomes.getOrThrow(NTBiomes.MONSOON_FOREST));
        context.register(ADD_FEATURES, new BiomeModifiers.AddFeaturesBiomeModifier(monsoon, HolderSet.direct(
                f.getOrThrow(BOULDER_PLACED), f.getOrThrow(TALL_PLACED), f.getOrThrow(LEANER_PLACED), f.getOrThrow(YOUNG_PLACED),
                f.getOrThrow(TEAK_PLACED), f.getOrThrow(BANANA_PLACED), f.getOrThrow(VINES_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        // pandas in the bamboo (the vanilla panda)
        context.register(ADD_PANDAS, new BiomeModifiers.AddSpawnsBiomeModifier(monsoon,
                List.of(new MobSpawnSettings.SpawnerData(EntityType.PANDA, 1, 1, 2))));
    }
}
