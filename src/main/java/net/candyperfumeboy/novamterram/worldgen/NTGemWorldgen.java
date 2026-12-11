package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTGem;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomeTags;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.GeodeConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.GeodeBlockSettings;
import net.minecraft.world.level.levelgen.GeodeCrackSettings;
import net.minecraft.world.level.levelgen.GeodeLayerSettings;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Everything underground for the newer gems (see NTGem): their ores in each host rock, the veins of pegmatite
 * that the rarer ores grow in, and the geodes. It loops over NTBlocks.GEMS, so a new gem needs no worldgen code.
 * The three bootstrap methods are called from NTConfiguredFeatures, NTPlacedFeatures and NTBiomeModifiers.
 */
public class NTGemWorldgen {
    private static final String PEGMATITE_VEIN = "pegmatite_ore_vein";

    /** Height range of each gem's ores (min, max). Jet sits in the shallow sedimentary rock. */
    private static final Map<String, int[]> HEIGHTS = new LinkedHashMap<>();
    static {
        HEIGHTS.put("peridot", new int[]{-30, 80});
        HEIGHTS.put("garnet", new int[]{-40, 60});
        HEIGHTS.put("tourmaline", new int[]{-20, 90});
        HEIGHTS.put("moonstone", new int[]{-10, 100});
        HEIGHTS.put("turquoise", new int[]{-20, 70});
        HEIGHTS.put("fluorite", new int[]{-40, 50});
        HEIGHTS.put("jet", new int[]{-10, 90});
    }

    // ---------------- keys ----------------
    private static ResourceKey<ConfiguredFeature<?, ?>> cKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, name));
    }

    private static ResourceKey<PlacedFeature> pKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, name + "_placed"));
    }

    private static ResourceKey<BiomeModifier> mKey(String name) {
        return ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, name));
    }

    private static String oreName(NTGem gem, String host) {
        return gem.name + "_" + host + "_ore";
    }

    private static String geodeName(NTGem gem) {
        return gem.name + "_geode";
    }

    // ---------------- configured features ----------------
    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        // Pegmatite veins cut through any stone-like rock, ours included
        context.register(cKey(PEGMATITE_VEIN), new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(List.of(
                OreConfiguration.target(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), NTBlocks.PEGMATITE.get().defaultBlockState()),
                OreConfiguration.target(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), NTBlocks.PEGMATITE.get().defaultBlockState())), 40)));

        for (NTGem gem : NTBlocks.GEMS) {
            gem.ores.forEach((host, ore) -> context.register(cKey(oreName(gem, host)), new ConfiguredFeature<>(Feature.ORE,
                    new OreConfiguration(new BlockMatchTest(NTBlocks.hostBlock(host)), ore.get().defaultBlockState(),
                            host.equals("pegmatite") ? 6 : 7))));

            if (gem.geode) {
                String outerHost = gem.ores.keySet().iterator().next();
                GeodeBlockSettings blocks = new GeodeBlockSettings(
                        BlockStateProvider.simple(Blocks.AIR),
                        BlockStateProvider.simple(gem.block.get()),
                        BlockStateProvider.simple(gem.budding.get()),
                        BlockStateProvider.simple(Blocks.CALCITE),
                        BlockStateProvider.simple(NTBlocks.hostBlock(outerHost)),
                        List.of(gem.smallBud.get().defaultBlockState(), gem.mediumBud.get().defaultBlockState(),
                                gem.largeBud.get().defaultBlockState(), gem.cluster.get().defaultBlockState()),
                        BlockTags.FEATURES_CANNOT_REPLACE, BlockTags.GEODE_INVALID_BLOCKS);
                context.register(cKey(geodeName(gem)), new ConfiguredFeature<>(Feature.GEODE, new GeodeConfiguration(
                        blocks, new GeodeLayerSettings(1.7, 2.2, 3.2, 4.2), new GeodeCrackSettings(0.95, 2.0, 2),
                        0.35, 0.083, true, UniformInt.of(4, 6), UniformInt.of(3, 4), UniformInt.of(1, 2),
                        -16, 16, 0.05, 1)));
            }
        }
    }

    // ---------------- placed features ----------------
    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        NTPlacedFeatures.register(context, pKey(PEGMATITE_VEIN), configured.getOrThrow(cKey(PEGMATITE_VEIN)),
                NTOrePlacement.commonOrePlacement(3, height(-30, 90)));

        for (NTGem gem : NTBlocks.GEMS) {
            int[] range = HEIGHTS.get(gem.name);
            for (String host : gem.ores.keySet()) {
                int count = host.equals("pegmatite") ? 18 : 7;
                NTPlacedFeatures.register(context, pKey(oreName(gem, host)), configured.getOrThrow(cKey(oreName(gem, host))),
                        NTOrePlacement.commonOrePlacement(count, height(range[0], range[1])));
            }
            if (gem.geode) {
                // One geode per gem roughly every 60 chunks (vanilla amethyst is one every 24)
                NTPlacedFeatures.register(context, pKey(geodeName(gem)), configured.getOrThrow(cKey(geodeName(gem))),
                        List.<PlacementModifier>of(RarityFilter.onAverageOnceEvery(60), InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(6), VerticalAnchor.absolute(30)),
                                BiomeFilter.biome()));
            }
        }
    }

    private static PlacementModifier height(int min, int max) {
        return HeightRangePlacement.uniform(VerticalAnchor.absolute(min), VerticalAnchor.absolute(max));
    }

    // ---------------- biome modifiers ----------------
    public static void modifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> features = context.lookup(Registries.PLACED_FEATURE);
        HolderSet<Biome> overworld = biomes.getOrThrow(BiomeTags.IS_OVERWORLD);

        // The vein comes before the gems that grow in it (modifiers run in name order: rock_07 before rock_3x)
        add(context, "rock_07_pegmatite", overworld, features.getOrThrow(pKey(PEGMATITE_VEIN)), GenerationStep.Decoration.UNDERGROUND_ORES);

        for (NTGem gem : NTBlocks.GEMS) {
            for (String host : gem.ores.keySet()) {
                add(context, "rock_30_" + gem.name + "_" + host, hostBiomes(biomes, host),
                        features.getOrThrow(pKey(oreName(gem, host))), GenerationStep.Decoration.UNDERGROUND_ORES);
            }
            if (gem.geode) {
                add(context, "rock_50_geode_" + gem.name, overworld,
                        features.getOrThrow(pKey(geodeName(gem))), GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
            }
        }
    }

    /**
     * Where each host rock is. The rocks that have no biome tag of their own (chalk, shale and soapstone are put in
     * the ground by the surface rules, and pegmatite is in veins) use every overworld biome: the ore only replaces
     * its own host block, so where there is none, nothing generates.
     */
    private static HolderSet<Biome> hostBiomes(HolderGetter<Biome> biomes, String host) {
        return switch (host) {
            case "marble" -> biomes.getOrThrow(NTBiomeTags.HAS_MARBLE);
            case "limestone" -> biomes.getOrThrow(NTBiomeTags.HAS_LIMESTONE);
            case "slate" -> biomes.getOrThrow(NTBiomeTags.HAS_SLATE);
            case "serpentinite" -> biomes.getOrThrow(NTBiomeTags.HAS_SERPENTINITE);
            case "rhyolite" -> biomes.getOrThrow(NTBiomeTags.HAS_RHYOLITE);
            case "gneiss" -> biomes.getOrThrow(NTBiomeTags.HAS_GNEISS);
            case "travertine" -> biomes.getOrThrow(NTBiomeTags.HAS_TRAVERTINE);
            default -> biomes.getOrThrow(BiomeTags.IS_OVERWORLD);
        };
    }

    private static void add(BootstrapContext<BiomeModifier> context, String name, HolderSet<Biome> biomes,
                            Holder<PlacedFeature> feature, GenerationStep.Decoration step) {
        context.register(mKey(name), new BiomeModifiers.AddFeaturesBiomeModifier(biomes, HolderSet.direct(feature), step));
    }
}
