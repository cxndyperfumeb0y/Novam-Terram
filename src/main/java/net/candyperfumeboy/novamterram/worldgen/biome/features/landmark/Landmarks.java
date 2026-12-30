package net.candyperfumeboy.novamterram.worldgen.biome.features.landmark;

import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.SpireConfiguration;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * The landmarks: big, readable landforms you can navigate by, none of them built from a template. Seven feature classes
 * ({@link StandingStones}, {@link BalancedRock}, {@link Butte}, {@link RockFin}, {@link Crater}, {@link Cleft},
 * {@link Playa}) all read the same {@link SpireConfiguration}, so a new variety is just one more row in
 * {@link #variants()}: its name, feature, rock and the biomes it may stand in. That one table drives the configured
 * feature, the placed feature and the biome modifier, so the three can never drift apart.
 * <p>
 * They are rare on purpose (update 155): one landmark at most per 16x16-chunk cell of the world, and only in about a
 * quarter of the cells (see {@code NTPlacementFilter.landmark}). The table order is the landmark's index on that grid.
 */
public final class Landmarks {
    private Landmarks() {}

    /** One landmark variety. */
    private record Variant(String name, Supplier<? extends Feature<SpireConfiguration>> feature, SpireConfiguration config,
                           List<ResourceKey<Biome>> biomes) {}

    @SafeVarargs
    private static Variant v(String name, Supplier<? extends Feature<SpireConfiguration>> feature, SpireConfiguration config,
                             ResourceKey<Biome>... biomes) {
        return new Variant(name, feature, config, List.of(biomes));
    }

    private static BlockStateProvider mix(Object... pairs) {
        SimpleWeightedRandomList.Builder<BlockState> builder = SimpleWeightedRandomList.builder();
        for (int i = 0; i < pairs.length; i += 2) {
            builder.add(((Block) pairs[i]).defaultBlockState(), (Integer) pairs[i + 1]);
        }
        return new WeightedStateProvider(builder.build());
    }

    private static BlockStateProvider gray() {
        return mix(Blocks.STONE, 5, Blocks.ANDESITE, 2, Blocks.MOSSY_COBBLESTONE, 1, Blocks.GRANITE, 1);
    }

    /** Every landmark. Built on demand because the rocks need the registered blocks. */
    private static List<Variant> variants() {
        return List.of(
        v("standing_stones", NTFeatures.STANDING_STONES, SpireConfiguration.builder(gray()).height(3, 6).satellites(4).foundation(3).build(),
                Biomes.SPARSE_JUNGLE, Biomes.JUNGLE, Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW, Biomes.WINDSWEPT_HILLS, NTBiomes.HEATH, NTBiomes.PRAIRIE_SCRUB, NTBiomes.MORAINE_HILLS, NTBiomes.MYRTLE_FIELDS, NTBiomes.THAW_MEADOWS),
        v("lone_menhir", NTFeatures.STANDING_STONES, SpireConfiguration.builder(gray()).height(4, 8).foundation(3).build(),
                Biomes.PLAINS, Biomes.MEADOW, Biomes.SNOWY_PLAINS, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.TAIGA, Biomes.GROVE, NTBiomes.HEATH, NTBiomes.ANDEAN_HILLS, NTBiomes.APPALACHIAN_HIGHLANDS, NTBiomes.ADIRONDACK_HIGHLANDS, NTBiomes.PIEDMONT),
        v("balanced_rock_sand", NTFeatures.BALANCED_ROCK, SpireConfiguration.builder(mix(Blocks.SANDSTONE, 6, Blocks.SMOOTH_SANDSTONE, 2, Blocks.CUT_SANDSTONE, 1))
                .height(4, 7).foundation(6).build(),
                Biomes.DESERT, NTBiomes.AMBER_SANDS, NTBiomes.SAHEL),
        v("balanced_rock_red", NTFeatures.BALANCED_ROCK, SpireConfiguration.builder(mix(Blocks.RED_SANDSTONE, 5, Blocks.TERRACOTTA, 2, Blocks.ORANGE_TERRACOTTA, 1))
                .band(Blocks.TERRACOTTA.defaultBlockState(), 5, 1).height(4, 7).foundation(6).build(),
                Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS, NTBiomes.JOSHUA_TREE_MESA),
        v("balanced_rock_grey", NTFeatures.BALANCED_ROCK, SpireConfiguration.builder(mix(Blocks.GRANITE, 4, Blocks.ANDESITE, 3, Blocks.STONE, 2, Blocks.MOSSY_COBBLESTONE, 1))
                .height(3, 6).foundation(6).build(),
                Biomes.SPARSE_JUNGLE, Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA, NTBiomes.MATORRAL_HILLS),
        v("butte_red", NTFeatures.BUTTE, SpireConfiguration.builder(mix(Blocks.TERRACOTTA, 4, Blocks.ORANGE_TERRACOTTA, 3, Blocks.RED_SANDSTONE, 2))
                .band(Blocks.YELLOW_TERRACOTTA.defaultBlockState(), 7, 2).height(12, 20)
                .crown(Blocks.RED_SAND.defaultBlockState(), Blocks.DEAD_BUSH.defaultBlockState()).build(),
                Biomes.BADLANDS, Biomes.WOODED_BADLANDS, NTBiomes.JOSHUA_TREE_MESA),
        v("butte_sand", NTFeatures.BUTTE, SpireConfiguration.builder(mix(Blocks.SANDSTONE, 6, Blocks.SMOOTH_SANDSTONE, 2))
                .band(Blocks.CUT_SANDSTONE.defaultBlockState(), 6, 1).height(9, 15)
                .crown(Blocks.SAND.defaultBlockState(), Blocks.DEAD_BUSH.defaultBlockState()).build(),
                Biomes.DESERT, NTBiomes.AMBER_SANDS),
        v("butte_grass", NTFeatures.BUTTE, SpireConfiguration.builder(mix(Blocks.STONE, 4, Blocks.ANDESITE, 3, Blocks.GRANITE, 2, Blocks.DIORITE, 1))
                .height(8, 13)
                .crown(Blocks.GRASS_BLOCK.defaultBlockState(), Blocks.SHORT_GRASS.defaultBlockState()).build(),
                Biomes.SAVANNA_PLATEAU, NTBiomes.MATORRAL_HILLS, NTBiomes.PRAIRIE_SCRUB),
        v("rock_fin_grey", NTFeatures.ROCK_FIN, SpireConfiguration.builder(mix(Blocks.STONE, 4, Blocks.ANDESITE, 3, Blocks.GRANITE, 2, Blocks.TUFF, 1))
                .height(5, 9).build(),
                Biomes.SPARSE_JUNGLE, Biomes.JUNGLE, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.SAVANNA, NTBiomes.ANDEAN_HILLS, NTBiomes.MATORRAL_HILLS, NTBiomes.APPALACHIAN_HIGHLANDS, NTBiomes.ADIRONDACK_HIGHLANDS, NTBiomes.PIEDMONT),
        v("rock_fin_ice", NTFeatures.ROCK_FIN, SpireConfiguration.builder(mix(Blocks.PACKED_ICE, 5, Blocks.SNOW_BLOCK, 2, Blocks.BLUE_ICE, 1))
                .height(4, 8).crown(Blocks.SNOW_BLOCK.defaultBlockState(), null).build(),
                Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.GROVE, NTBiomes.THAW_MEADOWS),
        v("crater_earth", NTFeatures.CRATER, SpireConfiguration.builder(mix(Blocks.COARSE_DIRT, 4, Blocks.GRAVEL, 3, Blocks.STONE, 2, Blocks.TUFF, 1))
                .height(5, 8).crown(Blocks.COARSE_DIRT.defaultBlockState(), null).build(),
                Biomes.PLAINS, Biomes.SAVANNA, Biomes.TAIGA, Biomes.SNOWY_PLAINS, NTBiomes.HEATH, NTBiomes.PRAIRIE_SCRUB),
        v("crater_sand", NTFeatures.CRATER, SpireConfiguration.builder(mix(Blocks.SMOOTH_SANDSTONE, 3, Blocks.SAND, 3, Blocks.SANDSTONE, 2))
                .height(5, 8).crown(Blocks.SAND.defaultBlockState(), null).build(),
                Biomes.DESERT, NTBiomes.SAHEL, NTBiomes.AMBER_SANDS),
        v("cleft_mossy", NTFeatures.CLEFT, SpireConfiguration.builder(mix(Blocks.MOSS_BLOCK, 3, Blocks.COARSE_DIRT, 2, Blocks.GRAVEL, 2, Blocks.STONE, 1))
                .height(6, 11).build(),
                Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.DARK_FOREST, Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.WINDSWEPT_FOREST, Biomes.SPARSE_JUNGLE, Biomes.JUNGLE, NTBiomes.OZARK_FOREST, NTBiomes.APPALACHIAN_HIGHLANDS, NTBiomes.ADIRONDACK_HIGHLANDS, NTBiomes.ROYAL_FOREST, NTBiomes.BLUEBELL_WOODS, NTBiomes.MONSOON_FOREST, NTBiomes.MORAINE_HILLS),
        v("cleft_dry", NTFeatures.CLEFT, SpireConfiguration.builder(mix(Blocks.GRAVEL, 3, Blocks.COARSE_DIRT, 2, Blocks.STONE, 2))
                .height(6, 10).build(),
                Biomes.BADLANDS, Biomes.WOODED_BADLANDS, Biomes.SAVANNA, Biomes.DESERT, NTBiomes.MATORRAL_HILLS, NTBiomes.JOSHUA_TREE_MESA),
        v("playa_pale", NTFeatures.PLAYA, SpireConfiguration.builder(mix(Blocks.PACKED_MUD, 5, Blocks.COARSE_DIRT, 3, Blocks.TERRACOTTA, 1, Blocks.GRAVEL, 1))
                .height(7, 12).crown(Blocks.SAND.defaultBlockState(), null).build(),
                Biomes.DESERT, Biomes.SAVANNA, NTBiomes.SAHEL, NTBiomes.AMBER_SANDS, NTBiomes.PRAIRIE_SCRUB),
        v("playa_clay", NTFeatures.PLAYA, SpireConfiguration.builder(mix(Blocks.TERRACOTTA, 3, Blocks.WHITE_TERRACOTTA, 3, Blocks.PACKED_MUD, 2))
                .height(7, 11).crown(Blocks.RED_SAND.defaultBlockState(), null).build(),
                Biomes.BADLANDS, Biomes.ERODED_BADLANDS, NTBiomes.JOSHUA_TREE_MESA),
        v("standing_stones_dark", NTFeatures.STANDING_STONES, SpireConfiguration.builder(mix(Blocks.TUFF, 4, Blocks.DEEPSLATE, 3, Blocks.COBBLED_DEEPSLATE, 2, Blocks.CALCITE, 1))
                .height(3, 7).satellites(5).foundation(3).build(),
                Biomes.TAIGA, Biomes.SNOWY_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.WINDSWEPT_FOREST, NTBiomes.BLACKWOOD_FOREST, NTBiomes.BLUE_GROVE, NTBiomes.LARCH_MUSKEG, NTBiomes.ADIRONDACK_HIGHLANDS),
        v("lone_menhir_mossy", NTFeatures.STANDING_STONES, SpireConfiguration.builder(mix(Blocks.MOSSY_COBBLESTONE, 4, Blocks.COBBLESTONE, 3, Blocks.STONE, 2, Blocks.MOSS_BLOCK, 1))
                .height(5, 9).foundation(3).build(),
                Biomes.FOREST, Biomes.DARK_FOREST, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST, NTBiomes.SILVERBIRCH_TAIGA, NTBiomes.BLUEBELL_WOODS, NTBiomes.OZARK_FOREST, NTBiomes.ALDER_CARR),
        v("balanced_rock_pale", NTFeatures.BALANCED_ROCK, SpireConfiguration.builder(mix(Blocks.DIORITE, 4, Blocks.CALCITE, 2, Blocks.STONE, 2, Blocks.ANDESITE, 1))
                .height(3, 6).foundation(6).build(),
                Biomes.PLAINS, Biomes.MEADOW, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_SAVANNA, NTBiomes.HEATH, NTBiomes.ANDEAN_HILLS, NTBiomes.PRAIRIE_SCRUB),
        v("butte_banded", NTFeatures.BUTTE, SpireConfiguration.builder(mix(Blocks.BROWN_TERRACOTTA, 3, Blocks.TERRACOTTA, 3, Blocks.WHITE_TERRACOTTA, 2, Blocks.RED_SANDSTONE, 1))
                .band(Blocks.WHITE_TERRACOTTA.defaultBlockState(), 5, 1).height(10, 17)
                .crown(Blocks.RED_SAND.defaultBlockState(), Blocks.DEAD_BUSH.defaultBlockState()).build(),
                Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS),
        v("rock_fin_slate", NTFeatures.ROCK_FIN, SpireConfiguration.builder(mix(Blocks.DEEPSLATE, 4, Blocks.TUFF, 3, Blocks.COBBLED_DEEPSLATE, 2, Blocks.STONE, 1))
                .height(5, 10).build(),
                Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.WINDSWEPT_HILLS, Biomes.STONY_SHORE, NTBiomes.BLACKWOOD_FOREST, NTBiomes.ADIRONDACK_HIGHLANDS, NTBiomes.FJORD_COAST),
        v("cleft_ice", NTFeatures.CLEFT, SpireConfiguration.builder(mix(Blocks.SNOW_BLOCK, 3, Blocks.PACKED_ICE, 2, Blocks.STONE, 2, Blocks.GRAVEL, 1))
                .height(6, 10).build(),
                Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.GROVE, NTBiomes.BLUE_GROVE, NTBiomes.THAW_MEADOWS)
        );
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> cKey(String name) {
        return NTConfiguredFeatures.registerKey(name);
    }

    private static ResourceKey<PlacedFeature> pKey(String name) {
        return NTPlacedFeatures.registerKey(name + "_placed");
    }

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        for (Variant v : variants()) {
            Feature<SpireConfiguration> feature = v.feature().get();
            context.register(cKey(v.name()), new ConfiguredFeature<>(feature, v.config()));
        }
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        List<Variant> all = variants();
        for (int i = 0; i < all.size(); i++) {
            String name = all.get(i).name();
            NTPlacedFeatures.register(context, pKey(name), configured.getOrThrow(cKey(name)), NTPlacedFeatures.landmarkSpot(i, all.size()));
        }
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> features = context.lookup(Registries.PLACED_FEATURE);
        for (Variant v : variants()) {
            List<Holder<Biome>> where = new ArrayList<>();
            for (ResourceKey<Biome> key : v.biomes()) {
                where.add(biomes.getOrThrow(key));
            }
            // "zzz_" keeps these modifiers last (they run in name order), so every biome lists them after its other features
            context.register(NTBiomeModifiers.registerKey("zzz_landmark_" + v.name()), new BiomeModifiers.AddFeaturesBiomeModifier(
                    HolderSet.direct(where), HolderSet.direct(features.getOrThrow(pKey(v.name()))), GenerationStep.Decoration.LOCAL_MODIFICATIONS));
        }
    }
}
