package net.candyperfumeboy.novamterram.worldgen.biome.features.whitesand;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.AquaticFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import java.util.List;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.inline;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.mix;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.s;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.spaced;

/**
 * Update 161: what makes the White Sand Shore vibrant. Above the water, palms (scattered, and in groves where the noise gathers
 * them), beach grass and the small tropical flowers; under it a second, denser pass of coral on top of vanilla's warm-ocean
 * vegetation. (The black shingle of the volcanic coast is in {@code VolcanicIslandFeatures}.) NTBiomeFactory lists the keys.
 */
public final class WhiteSandShoreFeatures {
    private WhiteSandShoreFeatures() {}

    private static ResourceKey<PlacedFeature> pkey(String name) { return NTPlacedFeatures.registerKey(name); }

    public static final ResourceKey<PlacedFeature> PALMS = pkey("whitesand_palms");
    public static final ResourceKey<PlacedFeature> PALM_GROVES = pkey("whitesand_palm_groves");
    public static final ResourceKey<PlacedFeature> SHORE_FLORA = pkey("whitesand_flora");
    public static final ResourceKey<PlacedFeature> BEACH_GRASS = pkey("whitesand_beach_grass");
    public static final ResourceKey<PlacedFeature> REEF = pkey("whitesand_reef");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);

        NTPlacedFeatures.gate("trees");
        NTPlacedFeatures.register(context, PALMS, c.getOrThrow(NTConfiguredFeatures.PALM_TREE_KEY),
                spaced(PlacementUtils.countExtra(2, 0.25F, 1)));
        NTPlacedFeatures.register(context, PALM_GROVES, c.getOrThrow(NTConfiguredFeatures.PALM_TREE_KEY),
                spaced(NoiseBasedCountPlacement.of(5, 60.0D, 0.0D)));

        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, SHORE_FLORA, inline(Feature.RANDOM_PATCH, patch(16, 5, 2, mix()
                        .add(s(NTBlocks.BROMELIAD.get()), 3)
                        .add(s(NTBlocks.PROTEA.get()), 2)
                        .add(s(NTBlocks.BEACH_GRASS.get()), 4))),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, BEACH_GRASS, inline(Feature.RANDOM_PATCH, patch(24, 6, 1, mix()
                        .add(s(NTBlocks.BEACH_GRASS.get()), 1))),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(1)));
        // a second coral pass: vanilla's own warm-ocean vegetation (corals, coral trees, claws and mushrooms) in thick reefs
        NTPlacedFeatures.register(context, REEF, c.getOrThrow(AquaticFeatures.WARM_OCEAN_VEGETATION),
                List.of(NoiseBasedCountPlacement.of(14, 120.0D, 0.0D), InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome()));
        NTPlacedFeatures.gate(null);
    }
}
