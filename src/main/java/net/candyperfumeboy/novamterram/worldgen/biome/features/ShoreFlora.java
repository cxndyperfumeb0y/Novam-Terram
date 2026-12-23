package net.candyperfumeboy.novamterram.worldgen.biome.features;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.minecraft.resources.ResourceKey;

import java.util.List;

/**
 * Update 70: bank plants. Marsh marigold and pickerelweed grow only where the ground touches water (rivers, ponds, lakes, in
 * every land biome). Modifiers are named {@code zzz_shore_*}.
 */
public final class ShoreFlora {
    private ShoreFlora() {}

    private static ResourceKey<ConfiguredFeature<?, ?>> cKey(String name) {
        return NTConfiguredFeatures.registerKey("shore_" + name);
    }

    private static ResourceKey<PlacedFeature> pKey(String name) {
        return NTPlacedFeatures.registerKey("shore_" + name + "_placed");
    }

    /** True when any of the four neighbours one block down holds water, i.e. this is a bank. */
    private static BlockPredicate besideWater() {
        return BlockPredicate.anyOf(
                BlockPredicate.matchesFluids(new BlockPos(1, -1, 0), List.of(Fluids.WATER)),
                BlockPredicate.matchesFluids(new BlockPos(-1, -1, 0), List.of(Fluids.WATER)),
                BlockPredicate.matchesFluids(new BlockPos(0, -1, 1), List.of(Fluids.WATER)),
                BlockPredicate.matchesFluids(new BlockPos(0, -1, -1), List.of(Fluids.WATER)));
    }

    private static void patch(BootstrapContext<ConfiguredFeature<?, ?>> context, String name, net.minecraft.world.level.block.Block block, int tries) {
        context.register(cKey(name), new ConfiguredFeature<>(Feature.RANDOM_PATCH, new RandomPatchConfiguration(tries, 5, 2,
                PlacementUtils.filtered(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(block)),
                        BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE, besideWater())))));
    }

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        patch(context, "marsh_marigold", NTBlocks.MARSH_MARIGOLD.get(), 40);
        patch(context, "pickerelweed", NTBlocks.PICKERELWEED.get(), 40);
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.register(context, pKey("marsh_marigold"), configured.getOrThrow(cKey("marsh_marigold")),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(2)));
        NTPlacedFeatures.register(context, pKey("pickerelweed"), configured.getOrThrow(cKey("pickerelweed")),
                NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(3)));
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> f = context.lookup(Registries.PLACED_FEATURE);
        HolderSet<Biome> where = biomes.getOrThrow(BiomeTags.IS_OVERWORLD);
        for (String name : new String[]{"marsh_marigold", "pickerelweed"}) {
            context.register(NTBiomeModifiers.registerKey("zzz_shore_" + name), new BiomeModifiers.AddFeaturesBiomeModifier(
                    where, HolderSet.direct(f.getOrThrow(pKey(name))), GenerationStep.Decoration.VEGETAL_DECORATION));
        }
    }
}
