package net.candyperfumeboy.novamterram.worldgen.biome.features.plant;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A fairy ring: one kind of the mod's small mushrooms in an almost closed circle on the mycelium or podzol,
 * with a few gaps, and the odd sprout inside. Only grows where the ground is mushroom ground.
 */
public class FairyRing extends Feature<NoneFeatureConfiguration> {
    public FairyRing(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        Block[] kinds = {NTBlocks.AMBER_CAP.get(), NTBlocks.VIOLET_CAP.get(), NTBlocks.PEARL_CAP.get(), NTBlocks.WISP_CAP.get()};
        Block mushroom = kinds[random.nextInt(kinds.length)];
        int radius = 3 + random.nextInt(3);
        int steps = Math.max(12, radius * 5);
        int placed = 0;
        for (int i = 0; i < steps; i++) {
            if (random.nextFloat() < 0.15F) continue;
            double angle = i * (Math.PI * 2) / steps;
            int x = (int) Math.round(Math.cos(angle) * radius);
            int z = (int) Math.round(Math.sin(angle) * radius);
            if (put(level, origin.offset(x, 0, z), mushroom.defaultBlockState())) placed++;
        }
        if (placed < 6) return false;
        for (int i = 0; i < 3; i++) {
            put(level, origin.offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1), NTBlocks.SPORE_SPROUT.get().defaultBlockState());
        }
        return true;
    }

    /** Sets the plant on the nearest mushroom ground within a few blocks up or down. */
    private static boolean put(WorldGenLevel level, BlockPos around, BlockState state) {
        for (int dy = 3; dy >= -4; dy--) {
            BlockPos pos = around.above(dy);
            if (!level.ensureCanWrite(pos)) continue;
            if (!level.getBlockState(pos).isAir()) continue;
            if (!level.getBlockState(pos.below()).is(BlockTags.MUSHROOM_GROW_BLOCK)) continue;
            if (!level.getFluidState(pos).isEmpty()) return false;
            level.setBlock(pos, state, 2);
            return true;
        }
        return false;
    }
}
