package net.candyperfumeboy.novamterram.worldgen.biome.features.volcanic;

import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.DeltaFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.groundedPatch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.inline;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.mix;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.s;

/**
 * The wet volcanic island (update 159): a white-sand shore, the cloud-forest hills and rim, and the caldera in the middle.
 * This class holds what makes all three volcanic: black shingle on the sand, small scoria cones on the flanks and crater floor,
 * lava-rock litter, steaming vents on the rim, and the lakes that fill the crater. NTBiomeFactory lists the keys.
 */
public final class VolcanicIslandFeatures {
    private VolcanicIslandFeatures() {}

    private static ResourceKey<PlacedFeature> pkey(String name) { return NTPlacedFeatures.registerKey(name); }

    // the white-sand shore
    public static final ResourceKey<PlacedFeature> SHORE_SHINGLE = pkey("whitesand_shingle");
    // the Cloud Forest hills
    public static final ResourceKey<PlacedFeature> CLOUD_CONES = pkey("cloud_scoria_cones");
    public static final ResourceKey<PlacedFeature> CLOUD_LAVA_ROCK = pkey("cloud_lava_rock");
    public static final ResourceKey<PlacedFeature> CLOUD_FUMAROLES = pkey("cloud_fumaroles");
    // lava pools (sealed, with a bare-rock apron so nothing flammable is near) and basalt columns
    public static final ResourceKey<PlacedFeature> CLOUD_LAVA_POOLS = pkey("cloud_magma_well");
    public static final ResourceKey<PlacedFeature> CLOUD_COLUMNS = pkey("cloud_basalt_pillars");
    public static final ResourceKey<PlacedFeature> CRATER_LAVA_POOLS = pkey("crater_magma_well");
    public static final ResourceKey<PlacedFeature> CRATER_COLUMNS = pkey("crater_basalt_pillars");
    // the crater
    public static final ResourceKey<PlacedFeature> CRATER_LAKES = pkey("crater_lake");
    public static final ResourceKey<PlacedFeature> CRATER_CONES = pkey("crater_scoria_cones");
    public static final ResourceKey<PlacedFeature> CRATER_LAVA_LAKES = pkey("crater_lava_lake");
    public static final ResourceKey<PlacedFeature> CRATER_FUMAROLES = pkey("crater_fumaroles");
    public static final ResourceKey<PlacedFeature> CRATER_LAVA_ROCK = pkey("crater_lava_rock");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        var lavaRock = inline(Feature.RANDOM_PATCH, groundedPatch(14, 4, 1, mix()
                .add(s(Blocks.BASALT), 5)
                .add(s(Blocks.TUFF), 3)
                .add(s(Blocks.SMOOTH_BASALT), 2)
                .add(s(Blocks.BLACKSTONE), 1)));
        var cone = inline(NTFeatures.SCORIA_CONE.get(), NoneFeatureConfiguration.INSTANCE);

        NTPlacedFeatures.gate("plants");
        NTPlacedFeatures.register(context, SHORE_SHINGLE, inline(Feature.RANDOM_PATCH, groundedPatch(10, 4, 1, mix()
                        .add(s(Blocks.BASALT), 3)
                        .add(s(Blocks.SMOOTH_BASALT), 2)
                        .add(s(Blocks.TUFF), 1))),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, CLOUD_LAVA_ROCK, lavaRock, NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, CRATER_LAVA_ROCK, lavaRock, NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(2)));

        NTPlacedFeatures.gate("terrain");
        // cones are landforms, placed before the trees (decoration step LOCAL_MODIFICATIONS), so no tree stands inside one
        NTPlacedFeatures.register(context, CLOUD_CONES, cone, NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(34)));
        NTPlacedFeatures.register(context, CRATER_CONES, cone, NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(7)));
        var pool = inline(NTFeatures.LAVA_POOL.get(), NoneFeatureConfiguration.INSTANCE);
        var columns = inline(NTFeatures.BASALT_COLUMNS.get(), NoneFeatureConfiguration.INSTANCE);
        NTPlacedFeatures.register(context, CLOUD_LAVA_POOLS, pool, NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(7)));
        NTPlacedFeatures.register(context, CRATER_LAVA_POOLS, pool, NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(3)));
        NTPlacedFeatures.register(context, CLOUD_COLUMNS, columns, NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(18)));
        NTPlacedFeatures.register(context, CRATER_COLUMNS, columns, NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(4)));
        NTPlacedFeatures.register(context, CLOUD_FUMAROLES, c.getOrThrow(NTConfiguredFeatures.GEOTHERMAL_VENT_CONFIGURED),
                NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(40)));
        // the crater lake: a sealed pool of water in a basalt rim, big enough to be a lake
        NTPlacedFeatures.register(context, CRATER_LAKES, inline(NTFeatures.SEALED_POOL.get(),
                        new DeltaFeatureConfiguration(Blocks.WATER.defaultBlockState(), Blocks.BASALT.defaultBlockState(),
                                UniformInt.of(7, 12), UniformInt.of(1, 2))),
                NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(5)));
        // update 166: lakes of lava in the crater (a sealed pool of lava in a basalt rim), and more steam
        NTPlacedFeatures.register(context, CRATER_LAVA_LAKES, inline(NTFeatures.SEALED_POOL.get(),
                        new DeltaFeatureConfiguration(Blocks.LAVA.defaultBlockState(), Blocks.BASALT.defaultBlockState(),
                                UniformInt.of(5, 9), UniformInt.of(1, 2))),
                NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(5)));
        NTPlacedFeatures.register(context, CRATER_FUMAROLES, c.getOrThrow(NTConfiguredFeatures.GEOTHERMAL_VENT_CONFIGURED),
                NTPlacedFeatures.onSurface(RarityFilter.onAverageOnceEvery(9)));
        NTPlacedFeatures.gate(null);
    }
}
