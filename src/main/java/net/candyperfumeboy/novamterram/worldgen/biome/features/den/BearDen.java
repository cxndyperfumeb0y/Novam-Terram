package net.candyperfumeboy.novamterram.worldgen.biome.features.den;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.candyperfumeboy.novamterram.entities.custom.bears.SpectacledBearEntity;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A bear's den dug into a solid cliff face: a 3 wide, 2 high, 3 deep room with a stony floor, hay
 * bedding and a few bones, and one spectacled bear living in it.
 * <p>
 * It only digs where there is a solid block of rock all around the room (5 wide, 5 high, 4 deep),
 * so it never opens into the sky or into a cave, and it tries all four directions.
 */
public class BearDen extends Feature<NoneFeatureConfiguration> {
    public BearDen(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos pos = context.origin();
        RandomSource random = context.random();

        if (!FeatureUtil.isTerrain(level.getBlockState(pos.below())) || !FeatureUtil.canReplace(level.getBlockState(pos))) {
            return false;
        }

        List<Direction> directions = new ArrayList<>(Direction.Plane.HORIZONTAL.stream().toList());
        Collections.shuffle(directions, new java.util.Random(random.nextLong()));
        for (Direction into : directions) {
            if (tryDen(level, random, pos, into)) {
                return true;
            }
        }
        return false;
    }

    private boolean tryDen(WorldGenLevel level, RandomSource random, BlockPos mouth, Direction into) {
        Direction side = into.getClockWise();

        // 1. The mouth must be open, and the rock behind it solid all around the room
        for (int w = -1; w <= 1; w++) {
            for (int y = 0; y <= 1; y++) {
                if (!FeatureUtil.canReplace(level.getBlockState(mouth.relative(side, w).above(y)))) {
                    return false;
                }
            }
        }
        for (int w = -2; w <= 2; w++) {
            for (int y = -1; y <= 3; y++) {
                for (int d = 1; d <= 4; d++) {
                    if (!FeatureUtil.isTerrain(level.getBlockState(mouth.relative(into, d).relative(side, w).above(y)))) {
                        return false;
                    }
                }
            }
        }

        // 2. Dig the room and lay a floor
        for (int w = -1; w <= 1; w++) {
            for (int d = 0; d <= 3; d++) {
                BlockPos column = mouth.relative(into, d).relative(side, w);
                float roll = random.nextFloat();
                level.setBlock(column.below(), (roll < 0.55F ? Blocks.ANDESITE : roll < 0.8F ? Blocks.COARSE_DIRT : Blocks.GRAVEL).defaultBlockState(), 2);
                if (d > 0) {
                    level.setBlock(column, Blocks.AIR.defaultBlockState(), 2);
                    level.setBlock(column.above(), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        // 3. Bedding at the back, and a bone or two
        for (int w = -1; w <= 1; w += 2) {
            BlockState hay = Blocks.HAY_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, into.getAxis());
            level.setBlock(mouth.relative(into, 3).relative(side, w), hay, 2);
        }
        level.setBlock(mouth.relative(into, 2).relative(side, random.nextBoolean() ? 1 : -1), Blocks.BONE_BLOCK.defaultBlockState(), 2);

        // 4. The bear
        BlockPos bed = mouth.relative(into, 2);
        SpectacledBearEntity bear = NTEntities.SPECTACLED_BEAR.get().create(level.getLevel());
        if (bear != null) {
            bear.moveTo(bed.getX() + 0.5, bed.getY(), bed.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
            bear.setPersistenceRequired();
            bear.finalizeSpawn(level, level.getCurrentDifficultyAt(bed), MobSpawnType.CHUNK_GENERATION, null);
            level.addFreshEntity(bear);
        }
        return true;
    }
}
