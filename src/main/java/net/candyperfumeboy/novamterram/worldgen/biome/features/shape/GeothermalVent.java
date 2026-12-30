package net.candyperfumeboy.novamterram.worldgen.biome.features.shape;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A small volcanic chimney of basalt with a glowing top, scorched ground around it and a few
 * dripstone "teeth". Safe to place beside forest: the top is only lava when no trees are close
 * (lava can start fires), otherwise it is a magma block, and plants right around it are cleared.
 */
public class GeothermalVent extends Feature<NoneFeatureConfiguration> {
    public GeothermalVent(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos pos = context.origin();
        RandomSource random = context.random();

        BlockState ground = level.getBlockState(pos.below());
        if (!FeatureUtil.isTerrain(ground) && !ground.is(Blocks.MOSS_BLOCK)) {
            return false;
        }

        int height = 2 + random.nextInt(2);

        // 1. Scorched ground and cleared plants around the base
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz > 5) {
                    continue;
                }
                BlockPos floor = pos.offset(dx, -1, dz);
                if (FeatureUtil.isTerrain(level.getBlockState(floor)) || level.getBlockState(floor).is(Blocks.MOSS_BLOCK)) {
                    if (random.nextFloat() < 0.4F) {
                        level.setBlock(floor, random.nextBoolean() ? Blocks.MAGMA_BLOCK.defaultBlockState() : Blocks.OBSIDIAN.defaultBlockState(), 2);
                    }
                    BlockPos plant = floor.above();
                    if (level.getBlockState(plant).canBeReplaced() && !level.getBlockState(plant).isAir()) {
                        level.setBlock(plant, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }

        // 2. Lava only if nothing flammable is close
        boolean flammableNearby = false;
        for (int dx = -3; dx <= 3 && !flammableNearby; dx++) {
            for (int dz = -3; dz <= 3 && !flammableNearby; dz++) {
                for (int dy = 0; dy <= height + 2; dy++) {
                    BlockState state = level.getBlockState(pos.offset(dx, dy, dz));
                    if (state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)) {
                        flammableNearby = true;
                        break;
                    }
                }
            }
        }
        BlockState core = (flammableNearby ? Blocks.MAGMA_BLOCK : Blocks.LAVA).defaultBlockState();

        // 3. The chimney
        for (int i = 0; i <= height; i++) {
            BlockPos center = pos.above(i);
            level.setBlock(center, i == height ? core : Blocks.SMOOTH_BASALT.defaultBlockState(), 2);

            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos shell = center.relative(dir);
                BlockState existing = level.getBlockState(shell);
                if (!FeatureUtil.canReplace(existing) && !FeatureUtil.isTerrain(existing)) {
                    continue;
                }
                // Mineral build-up: some calcite mixed into the basalt
                level.setBlock(shell, (random.nextFloat() < 0.2F ? Blocks.CALCITE : Blocks.POLISHED_BASALT).defaultBlockState(), 2);

                // Build the base of the shell down so it never hangs over a gap
                if (i == 0) {
                    for (int d = 1; d <= 4 && FeatureUtil.canReplace(level.getBlockState(shell.below(d))); d++) {
                        level.setBlock(shell.below(d), Blocks.POLISHED_BASALT.defaultBlockState(), 2);
                    }
                }

                // Jagged top
                if (i == height && random.nextFloat() < 0.7F && level.isEmptyBlock(shell.above())) {
                    level.setBlock(shell.above(), Blocks.POINTED_DRIPSTONE.defaultBlockState()
                            .setValue(PointedDripstoneBlock.TIP_DIRECTION, Direction.UP), 2);
                }
            }
        }
        return true;
    }
}
