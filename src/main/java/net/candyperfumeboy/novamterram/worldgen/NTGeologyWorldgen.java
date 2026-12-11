package net.candyperfumeboy.novamterram.worldgen;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTGem;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomeTags;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SpringConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.List;

/**
 * Everything underground that is not a rock body: the ores of every gem (see NTGem, one ore feature per gem
 * per host) and the cave and rock shapes of the geology (see CaveFeatures): stalactites and stalagmites,
 * flowstone, travertine terraces, cave springs, natural bridges, contact marble and dikes.
 * The three bootstrap methods are called from NTConfiguredFeatures, NTPlacedFeatures and NTBiomeModifiers.
 * <p>
 * The cave features work anywhere in the overworld, but each one only builds on limestone, travertine, chalk
 * or calcite, so they appear wherever those rocks are underground (the karst biomes, jungles, chalk downs).
 */
public class NTGeologyWorldgen {
    private static final String FORMATIONS = "cave_formations";
    private static final String FLOWSTONE = "flowstone";
    private static final String TERRACES = "travertine_terraces";
    private static final String SPRING = "limestone_cave_spring";
    private static final String BRIDGE = "natural_bridge";
    private static final String CONTACT = "contact_marble";
    private static final String BASALT_DIKE = "basalt_dike";
    private static final String SERPENTINITE_DIKE = "serpentinite_dike";

    private static ResourceKey<ConfiguredFeature<?, ?>> cKey(String name) {
        return NTConfiguredFeatures.registerKey(name);
    }

    private static ResourceKey<PlacedFeature> pKey(String name) {
        return NTPlacedFeatures.registerKey(name + "_placed");
    }

    private static ResourceKey<BiomeModifier> mKey(String name) {
        return NTBiomeModifiers.registerKey(name);
    }

    private static String oreName(NTGem gem, NTGem.Ore spec) {
        return gem.name + "_" + spec.host() + "_ore";
    }

    // ---------------- configured features ----------------
    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        // Gem ores: plain stone makes both the stone and the deepslate ore, a rock only its own
        for (NTGem gem : NTBlocks.GEMS) {
            for (NTGem.Ore spec : gem.specs) {
                OreConfiguration ore;
                if (spec.host().equals("stone")) {
                    ore = new OreConfiguration(List.of(
                            OreConfiguration.target(new BlockMatchTest(Blocks.STONE), gem.ores.get("stone").get().defaultBlockState()),
                            OreConfiguration.target(new BlockMatchTest(Blocks.DEEPSLATE), gem.ores.get("deepslate").get().defaultBlockState())),
                            spec.size());
                } else {
                    ore = new OreConfiguration(new BlockMatchTest(NTBlocks.hostBlock(spec.host())),
                            gem.ores.get(spec.host()).get().defaultBlockState(), spec.size());
                }
                context.register(cKey(oreName(gem, spec)), new ConfiguredFeature<>(Feature.ORE, ore));
            }
        }

        none(context, FORMATIONS, NTFeatures.CAVE_FORMATIONS.get());
        none(context, FLOWSTONE, NTFeatures.FLOWSTONE.get());
        none(context, TERRACES, NTFeatures.TRAVERTINE_TERRACES.get());
        none(context, BRIDGE, NTFeatures.NATURAL_BRIDGE.get());
        none(context, CONTACT, NTFeatures.CONTACT_MARBLE.get());

        // Springs of water trickling out of the cave walls, in the same rock the caves are made of
        context.register(cKey(SPRING), new ConfiguredFeature<>(Feature.SPRING, new SpringConfiguration(
                Fluids.WATER.defaultFluidState(), true, 4, 1, HolderSet.direct(
                Block::builtInRegistryHolder,
                NTBlocks.LIMESTONE.rock.get(), NTBlocks.TRAVERTINE.rock.get(), NTBlocks.CHALK.rock.get(), Blocks.CALCITE))));

        context.register(cKey(BASALT_DIKE), new ConfiguredFeature<>(NTFeatures.DIKE.get(),
                new BlockStateConfiguration(Blocks.SMOOTH_BASALT.defaultBlockState())));
        context.register(cKey(SERPENTINITE_DIKE), new ConfiguredFeature<>(NTFeatures.DIKE.get(),
                new BlockStateConfiguration(NTBlocks.SERPENTINITE.rock.get().defaultBlockState())));
    }

    private static <F extends Feature<NoneFeatureConfiguration>> void none(BootstrapContext<ConfiguredFeature<?, ?>> context,
                                                                           String name, F feature) {
        context.register(cKey(name), new ConfiguredFeature<>(feature, NoneFeatureConfiguration.INSTANCE));
    }

    // ---------------- placed features ----------------
    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        for (NTGem gem : NTBlocks.GEMS) {
            for (NTGem.Ore spec : gem.specs) {
                place(context, configured, oreName(gem, spec), NTPlacedFeatures.commonOrePlacement(spec.count(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(spec.minY()), VerticalAnchor.absolute(spec.maxY()))));
            }
        }

        // Cave features start at a random point and look for the ceiling or floor themselves, so they only need
        // many tries at random heights; a try that starts in rock is thrown away at once
        place(context, configured, FORMATIONS, cave(70, -50, 60));
        place(context, configured, FLOWSTONE, cave(22, -50, 60));
        place(context, configured, TERRACES, cave(14, -40, 50));
        place(context, configured, SPRING, cave(26, 0, 100));

        place(context, configured, BRIDGE, NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(10)));

        // No placement rules on purpose: the feature walks over every block of the chunk itself
        place(context, configured, CONTACT, List.of(BiomeFilter.biome()));

        place(context, configured, BASALT_DIKE, dike(3));
        place(context, configured, SERPENTINITE_DIKE, dike(5));
    }

    private static void place(BootstrapContext<PlacedFeature> context, HolderGetter<ConfiguredFeature<?, ?>> configured,
                              String name, List<PlacementModifier> modifiers) {
        NTPlacedFeatures.register(context, pKey(name), configured.getOrThrow(cKey(name)), modifiers);
    }

    private static List<PlacementModifier> cave(int tries, int minY, int maxY) {
        return List.of(CountPlacement.of(tries), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(minY), VerticalAnchor.absolute(maxY)), BiomeFilter.biome());
    }

    private static List<PlacementModifier> dike(int onceEvery) {
        return List.of(RarityFilter.onAverageOnceEvery(onceEvery), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-50), VerticalAnchor.absolute(70)), BiomeFilter.biome());
    }

    // ---------------- biome modifiers ----------------
    public static void modifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> features = context.lookup(Registries.PLACED_FEATURE);
        HolderSet<Biome> overworld = biomes.getOrThrow(BiomeTags.IS_OVERWORLD);

        for (NTGem gem : NTBlocks.GEMS) {
            for (NTGem.Ore spec : gem.specs) {
                add(context, "rock_30_" + gem.name + "_" + spec.host(), oreBiomes(biomes, spec.biomes()), features,
                        oreName(gem, spec), GenerationStep.Decoration.UNDERGROUND_ORES);
            }
        }

        add(context, "rock_60_cave_formations", overworld, features, FORMATIONS, GenerationStep.Decoration.UNDERGROUND_DECORATION);
        add(context, "rock_61_flowstone", overworld, features, FLOWSTONE, GenerationStep.Decoration.UNDERGROUND_DECORATION);
        add(context, "rock_62_travertine_terraces", overworld, features, TERRACES, GenerationStep.Decoration.UNDERGROUND_DECORATION);
        add(context, "rock_63_limestone_cave_spring", overworld, features, SPRING, GenerationStep.Decoration.FLUID_SPRINGS);

        // Bridges stand in the limestone and travertine countries (the two tags share no biome, so nothing is doubled)
        add(context, "rock_64_natural_bridge_limestone", biomes.getOrThrow(NTBiomeTags.HAS_LIMESTONE), features, BRIDGE,
                GenerationStep.Decoration.LOCAL_MODIFICATIONS);
        add(context, "rock_64_natural_bridge_travertine", biomes.getOrThrow(NTBiomeTags.HAS_TRAVERTINE), features, BRIDGE,
                GenerationStep.Decoration.LOCAL_MODIFICATIONS);

        // After the ores and the lava lakes, so the rock beside the lava is already in place
        add(context, "rock_65_contact_marble", overworld, features, CONTACT, GenerationStep.Decoration.UNDERGROUND_DECORATION);

        add(context, "rock_08_basalt_dike", overworld, features, BASALT_DIKE, GenerationStep.Decoration.UNDERGROUND_ORES);
        add(context, "rock_08_serpentinite_dike", overworld, features, SERPENTINITE_DIKE, GenerationStep.Decoration.UNDERGROUND_ORES);
    }

    /**
     * Where an ore forms: a rock's name means the biomes that rock is in, "opal" the swamp, taiga and lush caves,
     * anything else every overworld biome. The ore only replaces its host block, so where there is none, nothing generates.
     */
    private static HolderSet<Biome> oreBiomes(HolderGetter<Biome> biomes, String where) {
        return switch (where) {
            case "marble" -> biomes.getOrThrow(NTBiomeTags.HAS_MARBLE);
            case "limestone" -> biomes.getOrThrow(NTBiomeTags.HAS_LIMESTONE);
            case "slate" -> biomes.getOrThrow(NTBiomeTags.HAS_SLATE);
            case "serpentinite" -> biomes.getOrThrow(NTBiomeTags.HAS_SERPENTINITE);
            case "rhyolite" -> biomes.getOrThrow(NTBiomeTags.HAS_RHYOLITE);
            case "gneiss" -> biomes.getOrThrow(NTBiomeTags.HAS_GNEISS);
            case "travertine" -> biomes.getOrThrow(NTBiomeTags.HAS_TRAVERTINE);
            case "opal" -> HolderSet.direct(biomes.getOrThrow(Biomes.SWAMP), biomes.getOrThrow(Biomes.TAIGA),
                    biomes.getOrThrow(Biomes.LUSH_CAVES));
            default -> biomes.getOrThrow(BiomeTags.IS_OVERWORLD);
        };
    }

    private static void add(BootstrapContext<BiomeModifier> context, String name, HolderSet<Biome> biomes,
                            HolderGetter<PlacedFeature> features, String feature, GenerationStep.Decoration step) {
        Holder<PlacedFeature> holder = features.getOrThrow(pKey(feature));
        context.register(mKey(name), new BiomeModifiers.AddFeaturesBiomeModifier(biomes, HolderSet.direct(holder), step));
    }
}
