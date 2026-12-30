package net.candyperfumeboy.novamterram.worldgen.biome.features.forest;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.clearAndSet;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.dryDirt;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.logFor;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.podzolFor;

/**
 * A giant fallen log, three blocks wide and three high, with a tunnel through it that can be walked into.
 * Moss and mushrooms grow on top, and its ends are broken and crumbling.
 */
public class HollowLog extends Feature<NoneFeatureConfiguration> {
    public HollowLog(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        Direction along = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
        Direction side = along.getClockWise();
        int length = 6 + random.nextInt(4);
        int start = -length / 2;
        int baseY = FeatureUtil.groundY(level, origin.getX(), origin.getZ());

        // Look first: flat dry soil under the whole log, and no tree trunks where it would lie
        for (int i = 0; i < length; i++) {
            for (int s = -1; s <= 1; s++) {
                BlockPos col = origin.relative(along, start + i).relative(side, s);
                int g = FeatureUtil.groundY(level, col.getX(), col.getZ());
                if (Math.abs(g - baseY) > 1 || !dryDirt(level, col.getX(), g, col.getZ())) {
                    return false;
                }
                for (int up = 0; up <= 3; up++) {
                    if (level.getBlockState(new BlockPos(col.getX(), baseY + up, col.getZ())).is(BlockTags.LOGS)) {
                        return false;
                    }
                }
            }
        }

        BlockState log = logFor(level, origin).defaultBlockState().setValue(RotatedPillarBlock.AXIS, along.getAxis());
        for (int i = 0; i < length; i++) {
            boolean end = i == 0 || i == length - 1;
            boolean nearEnd = i == 1 || i == length - 2;
            for (int s = -1; s <= 1; s++) {
                BlockPos base = new BlockPos(origin.getX(), baseY, origin.getZ()).relative(along, start + i).relative(side, s);
                if (FeatureUtil.canReplace(level.getBlockState(base.below()))) {
                    level.setBlock(base.below(), Blocks.DIRT.defaultBlockState(), 2);
                }
                for (int up = 0; up <= 2; up++) {
                    BlockPos p = base.above(up);
                    boolean tunnel = s == 0 && up < 2;
                    if (tunnel) {
                        clearAndSet(level, p, Blocks.AIR.defaultBlockState());
                        continue;
                    }
                    // The ends are broken: some of the wall is missing
                    if ((end && random.nextFloat() < 0.35F) || (nearEnd && random.nextFloat() < 0.08F)) {
                        continue;
                    }
                    clearAndSet(level, p, log);
                }
                if (s == 0) {   // the floor inside: damp earth and moss
                    float roll = random.nextFloat();
                    level.setBlock(base.below(), (roll < 0.4F ? Blocks.MOSS_BLOCK : roll < 0.7F ? podzolFor(level, base) : Blocks.ROOTED_DIRT).defaultBlockState(), 2);
                }
                // Moss and the odd mushroom on the roof
                BlockPos top = base.above(3);
                if (level.isEmptyBlock(top)) {
                    float roll = random.nextFloat();
                    if (roll < 0.35F) {
                        FeatureUtil.setGrounded(level, top, Blocks.MOSS_CARPET.defaultBlockState(), 2);
                    } else if (roll < 0.45F) {
                        level.setBlock(top, (random.nextBoolean() ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM).defaultBlockState(), 2);
                    }
                }
            }
        }
        return true;
    }
}
