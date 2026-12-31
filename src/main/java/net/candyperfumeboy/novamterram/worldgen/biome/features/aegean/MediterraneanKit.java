package net.candyperfumeboy.novamterram.worldgen.biome.features.aegean;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.tree.HandTreeConfiguration;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.inline;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.mix;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.patch;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.s;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.BiomeFeatureKit.shrub;

/**
 * What the two Mediterranean biomes (the Aegean Coast and the Maquis) share: the cypress, the olive-leaf scrub that matches the
 * olive trees, the holm oak, the wildflowers of the hills and the marble ruin. Each biome's own class makes its own placed
 * features from these, with its own names and rates.
 */
public final class MediterraneanKit {
    private MediterraneanKit() {}

    /** A slim dark cypress, 11 blocks tall: the exclamation marks of a Mediterranean skyline. */
    public static Holder<ConfiguredFeature<?, ?>> cypress() {
        return inline(NTFeatures.MATORRAL_COLUMN_TREE.get(),
                HandTreeConfiguration.of(NTBlocks.CYPRESS.log.get(), NTBlocks.CYPRESS.leaves.get(), 11, 2.4F, 0F));
    }

    /**
     * Low scrub of olive leaves: the same leaves (and so the same grey-green) as the olive trees, never the tinted oak leaf that
     * took the biome's foliage colour and did not match.
     */
    public static Holder<ConfiguredFeature<?, ?>> oliveScrub() {
        return inline(Feature.TREE, shrub(Blocks.OAK_LOG, NTBlocks.OLIVE_LEAVES.get()));
    }

    /** A broad, dark holm oak: a round crown on a short trunk. */
    public static Holder<ConfiguredFeature<?, ?>> holmOak() {
        return inline(NTFeatures.MATORRAL_DOME_TREE.get(),
                HandTreeConfiguration.of(Blocks.DARK_OAK_LOG, Blocks.OAK_LEAVES, 5, 3.4F, 0F));
    }

    /** The wildflowers of a dry hillside: poppies, cornflowers, daisies, bluets and the odd white tulip. */
    public static Holder<ConfiguredFeature<?, ?>> wildflowers() {
        RandomPatchConfiguration config = patch(32, 6, 2, mix()
                .add(s(Blocks.POPPY), 4)
                .add(s(Blocks.CORNFLOWER), 3)
                .add(s(Blocks.OXEYE_DAISY), 3)
                .add(s(Blocks.AZURE_BLUET), 2)
                .add(s(Blocks.WHITE_TULIP), 1));
        return inline(Feature.RANDOM_PATCH, config);
    }

    public static Holder<ConfiguredFeature<?, ?>> ruin() {
        return inline(NTFeatures.MARBLE_RUIN.get(), NoneFeatureConfiguration.INSTANCE);
    }
}
