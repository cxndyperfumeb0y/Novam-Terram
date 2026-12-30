package net.candyperfumeboy.novamterram.worldgen.biome.features.forest;

import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shared ground rules for the woodland detail features in this package: which log fits the biome, where soil is dry and
 * flat enough to build on, and the wildflower palette. Not a feature itself.
 */
public final class ForestGround {
    private ForestGround() {}

    public static final Block[] MEADOW_FLOWERS = {
            Blocks.DANDELION, Blocks.POPPY, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.AZURE_BLUET, Blocks.ALLIUM,
            Blocks.LILY_OF_THE_VALLEY, Blocks.RED_TULIP, Blocks.PINK_TULIP, Blocks.ORANGE_TULIP, Blocks.WHITE_TULIP,
            Blocks.SHORT_GRASS};
    public static final Block[] TALL_FLOWERS = {Blocks.LILAC, Blocks.PEONY, Blocks.ROSE_BUSH, Blocks.SUNFLOWER};

    /** Birch logs in the birch forests, dark oak in the Dark Forest, oak everywhere else. */
    public static Block logFor(WorldGenLevel level, BlockPos pos) {
        var biome = level.getBiome(pos);
        if (biome.is(Biomes.DARK_FOREST)) return Blocks.DARK_OAK_LOG;
        return biome.is(Biomes.BIRCH_FOREST) || biome.is(Biomes.OLD_GROWTH_BIRCH_FOREST) ? Blocks.BIRCH_LOG : Blocks.OAK_LOG;
    }

    /** Podzol, except in the Dark Forest (update 154), which has none: coarse dirt takes its place there. */
    public static Block podzolFor(WorldGenLevel level, BlockPos pos) {
        return level.getBiome(pos).is(Biomes.DARK_FOREST) ? Blocks.COARSE_DIRT : Blocks.PODZOL;
    }

    /** Soil with nothing wet on top of it. */
    public static boolean dryDirt(WorldGenLevel level, int x, int groundY, int z) {
        return level.getBlockState(new BlockPos(x, groundY - 1, z)).is(BlockTags.DIRT)
                && level.getFluidState(new BlockPos(x, groundY, z)).isEmpty();
    }

    /** Sets a block over air, plants and leaves only: never over anything solid. */
    public static void clearAndSet(WorldGenLevel level, BlockPos pos, BlockState state) {
        BlockState there = level.getBlockState(pos);
        if (FeatureUtil.canReplace(there) || there.is(BlockTags.LEAVES)) {
            level.setBlock(pos, state, 2);
        }
    }

    /** Features may only touch about 8 blocks past the edge of the chunk they start in. */
    public static boolean within(BlockPos origin, int x, int z, int margin) {
        int minX = (origin.getX() >> 4) << 4;
        int minZ = (origin.getZ() >> 4) << 4;
        return x >= minX - margin && x <= minX + 15 + margin && z >= minZ - margin && z <= minZ + 15 + margin;
    }
}
