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
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Everything underground for the newer gems (see NTGem): their ores in each host rock. It loops over NTBlocks.GEMS.
 * The three bootstrap methods are called from NTConfiguredFeatures, NTPlacedFeatures and NTBiomeModifiers.
 */
public class NTGemWorldgen {
    /** Height range of each gem's ores (min, max). */
    private static final Map<String, int[]> HEIGHTS = new LinkedHashMap<>();
    static {
        HEIGHTS.put("peridot", new int[]{-30, 80});
        HEIGHTS.put("garnet", new int[]{-40, 60});
        HEIGHTS.put("tourmaline", new int[]{-20, 90});
        HEIGHTS.put("moonstone", new int[]{-10, 100});
        HEIGHTS.put("turquoise", new int[]{-20, 70});
        HEIGHTS.put("fluorite", new int[]{-40, 50});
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

    // ---------------- configured features ----------------
    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        for (NTGem gem : NTBlocks.GEMS) {
            gem.ores.forEach((host, ore) -> context.register(cKey(oreName(gem, host)), new ConfiguredFeature<>(Feature.ORE,
                    new OreConfiguration(new BlockMatchTest(NTBlocks.hostBlock(host)), ore.get().defaultBlockState(),
                            7))));
        }
    }

    // ---------------- placed features ----------------
    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        for (NTGem gem : NTBlocks.GEMS) {
            int[] range = HEIGHTS.get(gem.name);
            for (String host : gem.ores.keySet()) {
                int count = 8;
                NTPlacedFeatures.register(context, pKey(oreName(gem, host)), configured.getOrThrow(cKey(oreName(gem, host))),
                        NTOrePlacement.commonOrePlacement(count, height(range[0], range[1])));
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
        for (NTGem gem : NTBlocks.GEMS) {
            for (String host : gem.ores.keySet()) {
                add(context, "rock_30_" + gem.name + "_" + host, hostBiomes(biomes, host),
                        features.getOrThrow(pKey(oreName(gem, host))), GenerationStep.Decoration.UNDERGROUND_ORES);
            }
        }
    }

    /**
     * Where each host rock is. The rocks that have no biome tag of their own (chalk, shale and soapstone are put in
     * the ground by the surface rules,) use every overworld biome: the ore only replaces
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
