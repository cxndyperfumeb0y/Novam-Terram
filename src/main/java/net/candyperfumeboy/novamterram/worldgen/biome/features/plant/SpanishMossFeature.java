package net.candyperfumeboy.novamterram.worldgen.biome.features.plant;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.custom.SpanishMossBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * Hangs Spanish moss from trees that already stand there, whatever they are (cypress, oak, mangrove...).
 * It picks random columns around the spot it is placed at, looks down each one from above the canopy for leaves or
 * branches with open air underneath, and lets a strand of moss down from some of them. Place it after the trees.
 */
public class SpanishMossFeature extends Feature<SpanishMossFeature.Config> {
    public record Config(int tries, int spread, int minLength, int maxLength, float chance) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.intRange(1, 256).fieldOf("tries").forGetter(Config::tries),
                Codec.intRange(1, 8).fieldOf("spread").forGetter(Config::spread),
                Codec.intRange(1, 16).fieldOf("min_length").forGetter(Config::minLength),
                Codec.intRange(1, 16).fieldOf("max_length").forGetter(Config::maxLength),
                Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(Config::chance)
        ).apply(instance, Config::new));
    }

    /** How far above the ground the search starts: higher than any tree of the swamps. */
    private static final int SEARCH_HEIGHT = 26;

    public SpanishMossFeature(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        Config config = context.config();
        BlockPos origin = context.origin();
        int top = Math.min(level.getMaxBuildHeight() - 2, origin.getY() + SEARCH_HEIGHT);
        int bottom = Math.max(level.getMinBuildHeight() + 1, origin.getY() + 1);
        boolean placedAny = false;

        for (int attempt = 0; attempt < config.tries(); attempt++) {
            int x = origin.getX() + random.nextInt(config.spread() * 2 + 1) - config.spread();
            int z = origin.getZ() + random.nextInt(config.spread() * 2 + 1) - config.spread();
            List<BlockPos> anchors = new ArrayList<>();
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(x, top, z);
            for (int y = top; y >= bottom; y--) {
                cursor.setY(y);
                BlockState state = level.getBlockState(cursor);
                if ((state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)) && level.isEmptyBlock(cursor.below())) {
                    anchors.add(cursor.immutable());
                }
            }
            for (BlockPos anchor : anchors) {
                if (random.nextFloat() < config.chance()) {
                    int length = config.minLength() + random.nextInt(config.maxLength() - config.minLength() + 1);
                    placedAny |= hang(level, anchor, length);
                }
            }
        }
        return placedAny;
    }

    /** Lets one strand down from the block above the first moss block. */
    private static boolean hang(WorldGenLevel level, BlockPos anchor, int length) {
        int open = 0;
        while (open < length && level.isEmptyBlock(anchor.below(open + 1))) {
            open++;
        }
        if (open == 0) {
            return false;
        }
        BlockState moss = NTBlocks.SPANISH_MOSS.get().defaultBlockState();
        for (int i = 0; i < open; i++) {
            level.setBlock(anchor.below(i + 1), moss.setValue(SpanishMossBlock.TIP, i == open - 1), 2);
        }
        return true;
    }
}
