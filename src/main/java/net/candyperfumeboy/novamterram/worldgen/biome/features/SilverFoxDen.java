package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.candyperfumeboy.novamterram.entities.custom.foxes.SilverFoxEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A fox den: a shelter of three birch logs side by side with a hollow tunnel through the middle, on a
 * bed of podzol, with berry bushes at the entrances and one or two sleeping silver foxes inside.
 * Finds the true ground through trees, levels small bumps, and only needs reasonably flat dry soil.
 */
public class SilverFoxDen extends Feature<NoneFeatureConfiguration> {
    public SilverFoxDen(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos pos = context.origin();
        RandomSource random = context.random();

        Direction along = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
        Direction side = along.getClockWise();

        // 1. Find the real ground (looking through trees) and check it is soil that can be levelled.
        int floorY = FeatureUtil.groundY(level, pos.getX(), pos.getZ());
        pos = new BlockPos(pos.getX(), floorY, pos.getZ());
        for (int a = -2; a <= 2; a++) {
            for (int s = -2; s <= 2; s++) {
                if (Math.abs(a) == 2 && Math.abs(s) == 2) continue;
                int x = pos.getX() + along.getStepX() * a + side.getStepX() * s;
                int z = pos.getZ() + along.getStepZ() * a + side.getStepZ() * s;
                int g = FeatureUtil.groundY(level, x, z);
                BlockState ground = level.getBlockState(new BlockPos(x, g - 1, z));
                if (Math.abs(g - floorY) > 2 || !isSoil(ground) || !level.getFluidState(new BlockPos(x, g, z)).isEmpty()) {
                    return false;
                }
            }
        }
        // Level the 3x3 footprint: clear leaves, snow and plants above it, and fill gaps below it
        for (int a = -1; a <= 1; a++) {
            for (int s = -1; s <= 1; s++) {
                BlockPos spot = pos.relative(along, a).relative(side, s);
                for (int dy = 0; dy <= 3; dy++) {
                    BlockPos up = spot.above(dy);
                    BlockState st = level.getBlockState(up);
                    if (FeatureUtil.canReplace(st) || st.is(BlockTags.LEAVES) || st.is(BlockTags.SNOW)) {
                        level.setBlock(up, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
                for (int dy = 1; dy <= 3; dy++) {
                    BlockPos down = spot.below(dy);
                    if (FeatureUtil.canReplace(level.getBlockState(down)) || level.getBlockState(down).is(BlockTags.SNOW)) {
                        level.setBlock(down, Blocks.DIRT.defaultBlockState(), 2);
                    }
                }
            }
        }

        // 2. The bed of the den
        for (int a = -3; a <= 3; a++) {
            for (int s = -3; s <= 3; s++) {
                if (a * a + s * s > 8) {
                    continue;
                }
                BlockPos floor = pos.relative(along, a).relative(side, s).below();
                if (isSoil(level.getBlockState(floor))) {
                    float roll = random.nextFloat();
                    level.setBlock(floor, (roll < 0.55F ? Blocks.PODZOL : roll < 0.8F ? Blocks.COARSE_DIRT : Blocks.ROOTED_DIRT).defaultBlockState(), 2);
                }
            }
        }

        // 3. The log shelter: two logs on the ground, one row across the top, a hollow tunnel between
        BlockState log = Blocks.BIRCH_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, along.getAxis());
        for (int a = -1; a <= 1; a++) {
            for (int s = -1; s <= 1; s++) {
                BlockPos spot = pos.relative(along, a).relative(side, s);
                if (s != 0) {
                    level.setBlock(spot, log, 2);
                }
                level.setBlock(spot.above(), log, 2);
                // A little moss on the roof
                if (random.nextFloat() < 0.4F && level.isEmptyBlock(spot.above(2))) {
                    level.setBlock(spot.above(2), Blocks.MOSS_CARPET.defaultBlockState(), 2);
                }
            }
        }

        // 4. Berry bushes and ferns at both entrances
        for (int end = -1; end <= 1; end += 2) {
            for (int s = -1; s <= 1; s++) {
                BlockPos spot = pos.relative(along, 2 * end).relative(side, s);
                if (s == 0 || !level.isEmptyBlock(spot) || !isSoil(level.getBlockState(spot.below()))) {
                    continue;   // keep the tunnel mouth clear
                }
                level.setBlock(spot, random.nextFloat() < 0.7F
                        ? Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 3)
                        : Blocks.FERN.defaultBlockState(), 2);
            }
        }

        // 5. The foxes, asleep in the tunnel
        for (int i = 1 + random.nextInt(2); i > 0; i--) {
            SilverFoxEntity fox = NTEntities.SILVER_FOX.get().create(level.getLevel());
            if (fox != null) {
                fox.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
                fox.setPersistenceRequired();
                fox.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.CHUNK_GENERATION, null);
                fox.setSleeping(true);   // allowed by the access transformer
                level.addFreshEntity(fox);
            }
        }
        return true;
    }

    /** Soil the den may sit on: any dirt (grass, podzol, blue podzol, moss...) or snowy ground. */
    private static boolean isSoil(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.SNOW) || state.is(Blocks.POWDER_SNOW);
    }
}
