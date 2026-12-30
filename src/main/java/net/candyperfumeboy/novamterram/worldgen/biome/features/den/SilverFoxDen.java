package net.candyperfumeboy.novamterram.worldgen.biome.features.den;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.candyperfumeboy.novamterram.entities.custom.foxes.SilverFoxEntity;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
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
 * A fox den: a low, lumpy mound of earth and roots, grassed over on top, with a small round chamber inside
 * and a tunnel leading out to a mouth framed by a birch log. One or two sleeping silver foxes live in the
 * chamber, and berry bushes and ferns grow near the entrance. The mound is rounded and uneven, not a box:
 * its outline and height are roughed up with noise, and it sits on whatever flat-ish soil it finds.
 */
public class SilverFoxDen extends Feature<NoneFeatureConfiguration> {
    private static final int LENGTH = 5;   // how far the mound reaches from its middle along the tunnel
    private static final int WIDTH = 4;    // and to each side

    public SilverFoxDen(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        Direction into = Direction.Plane.HORIZONTAL.getRandomDirection(random);   // from the mouth towards the chamber
        Direction side = into.getClockWise();

        int floorY = FeatureUtil.groundY(level, origin.getX(), origin.getZ());
        BlockPos centre = new BlockPos(origin.getX(), floorY, origin.getZ());

        // Each column of the mound gets a rough outline and height. Done first so we can check the site before building.
        int w = 2 * LENGTH + 1;
        int d = 2 * WIDTH + 1;
        int[][] height = new int[w][d];
        for (int a = -LENGTH; a <= LENGTH; a++) {
            for (int s = -WIDTH; s <= WIDTH; s++) {
                double ra = a / (LENGTH - 0.5);
                double rs = s / (WIDTH - 0.5);
                double r2 = ra * ra + rs * rs + (random.nextDouble() - 0.5) * 0.28;   // ragged edge
                int h = r2 >= 1.0 ? 0 : (int) Math.round(4.3 * (1.0 - r2) + random.nextDouble() * 0.6 - 0.3);
                height[a + LENGTH][s + WIDTH] = Math.max(0, h);
            }
        }
        // The chamber area always gets full height so the roof is thick enough
        for (int a = -2; a <= 2; a++) {
            for (int s = -1; s <= 1; s++) {
                height[a + LENGTH][s + WIDTH] = Math.max(height[a + LENGTH][s + WIDTH], 4);
            }
        }
        // The tunnel from the mouth to the chamber
        for (int a = -LENGTH + 1; a <= -2; a++) {
            for (int s = -1; s <= 1; s++) {
                height[a + LENGTH][s + WIDTH] = Math.max(height[a + LENGTH][s + WIDTH], 3);   // floor-to-roof walls either side
            }
        }

        // 1. Site check: flat, dry soil under every column that gets a block
        for (int a = -LENGTH; a <= LENGTH; a++) {
            for (int s = -WIDTH; s <= WIDTH; s++) {
                if (height[a + LENGTH][s + WIDTH] == 0) continue;
                BlockPos col = centre.relative(into, a).relative(side, s);
                int g = FeatureUtil.groundY(level, col.getX(), col.getZ());
                BlockState ground = level.getBlockState(new BlockPos(col.getX(), g - 1, col.getZ()));
                boolean core = Math.abs(a) <= 2 && Math.abs(s) <= 1;
                if (Math.abs(g - floorY) > (core ? 1 : 2) || !isSoil(ground)
                        || !level.getFluidState(new BlockPos(col.getX(), g, col.getZ())).isEmpty()) {
                    return false;
                }
            }
        }

        // 2. Build the mound column by column
        for (int a = -LENGTH; a <= LENGTH; a++) {
            for (int s = -WIDTH; s <= WIDTH; s++) {
                int h = height[a + LENGTH][s + WIDTH];
                if (h == 0) continue;
                BlockPos base = centre.relative(into, a).relative(side, s);
                // clear leaves and plants above, and fill any dip below
                for (int dy = 0; dy <= h + 2; dy++) {
                    BlockPos up = base.above(dy);
                    BlockState st = level.getBlockState(up);
                    if (FeatureUtil.canReplace(st) || st.is(BlockTags.LEAVES) || st.is(BlockTags.SNOW)) {
                        level.setBlock(up, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
                for (int dy = 1; dy <= 3; dy++) {
                    BlockPos down = base.below(dy);
                    if (FeatureUtil.canReplace(level.getBlockState(down)) || level.getBlockState(down).is(BlockTags.SNOW)) {
                        level.setBlock(down, Blocks.DIRT.defaultBlockState(), 2);
                    }
                }
                for (int dy = 0; dy < h; dy++) {
                    boolean top = dy == h - 1;
                    level.setBlock(base.above(dy), mound(random, top), 2);
                }
            }
        }

        // 3. Carve the tunnel (two high at the mouth so it can be entered, one high further in) and the chamber
        for (int a = -LENGTH; a <= -2; a++) {
            BlockPos spot = centre.relative(into, a);
            if (height[a + LENGTH][WIDTH] == 0) continue;
            level.setBlock(spot, Blocks.AIR.defaultBlockState(), 2);
            if (a <= -4) {
                level.setBlock(spot.above(), Blocks.AIR.defaultBlockState(), 2);
            }
        }
        for (int a = -1; a <= 2; a++) {
            for (int s = -1; s <= 1; s++) {
                if (Math.abs(s) == 1 && (a == -1 || a == 2) ) continue;   // round off the chamber's corners
                BlockPos spot = centre.relative(into, a).relative(side, s);
                level.setBlock(spot, Blocks.AIR.defaultBlockState(), 2);
                level.setBlock(spot.above(), Blocks.AIR.defaultBlockState(), 2);
                level.setBlock(spot.below(), random.nextFloat() < 0.5F ? Blocks.PODZOL.defaultBlockState() : Blocks.MOSS_BLOCK.defaultBlockState(), 2);
                if (random.nextFloat() < 0.35F) {
                    level.setBlock(spot.above(), Blocks.HANGING_ROOTS.defaultBlockState(), 2);
                    level.setBlock(spot.above(2), Blocks.ROOTED_DIRT.defaultBlockState(), 2);
                }
            }
        }

        // 4. The mouth: a birch log laid across the top of the entrance, with roots dangling from it
        BlockPos mouth = centre.relative(into, -LENGTH + 1);
        BlockState log = Blocks.BIRCH_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, side.getAxis());
        for (int s = -1; s <= 1; s++) {
            level.setBlock(mouth.relative(side, s).above(2), log, 2);
        }
        if (level.isEmptyBlock(mouth.above()) && random.nextBoolean()) {
            level.setBlock(mouth.above(), Blocks.HANGING_ROOTS.defaultBlockState(), 2);
        }

        // 5. Berry bushes and ferns around the mouth
        BlockPos front = centre.relative(into, -LENGTH);
        for (int s = -2; s <= 2; s++) {
            if (s == 0 || random.nextFloat() < 0.35F) continue;
            BlockPos spot = front.relative(side, s).relative(into, -random.nextInt(2));
            int g = FeatureUtil.groundY(level, spot.getX(), spot.getZ());
            spot = new BlockPos(spot.getX(), g, spot.getZ());
            if (level.isEmptyBlock(spot) && isSoil(level.getBlockState(spot.below()))) {
                level.setBlock(spot, random.nextFloat() < 0.6F
                        ? Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 3)
                        : Blocks.FERN.defaultBlockState(), 2);
            }
        }

        // 6. The foxes, asleep in the chamber
        BlockPos bed = centre.relative(into, 1);
        for (int i = 1 + random.nextInt(2); i > 0; i--) {
            SilverFoxEntity fox = NTEntities.SILVER_FOX.get().create(level.getLevel());
            if (fox != null) {
                fox.moveTo(bed.getX() + 0.5, bed.getY(), bed.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
                fox.setPersistenceRequired();
                fox.finalizeSpawn(level, level.getCurrentDifficultyAt(bed), MobSpawnType.CHUNK_GENERATION, null);
                fox.setSleeping(true);   // allowed by the access transformer
                level.addFreshEntity(fox);
            }
        }
        return true;
    }

    /** One block of the mound: grass and moss on top, mostly dirt, coarse dirt and roots below. */
    private static BlockState mound(RandomSource random, boolean top) {
        float roll = random.nextFloat();
        if (top) {
            return (roll < 0.55F ? Blocks.GRASS_BLOCK : roll < 0.72F ? Blocks.MOSS_BLOCK : roll < 0.87F ? Blocks.PODZOL : Blocks.COARSE_DIRT).defaultBlockState();
        }
        return (roll < 0.55F ? Blocks.DIRT : roll < 0.8F ? Blocks.COARSE_DIRT : roll < 0.93F ? Blocks.ROOTED_DIRT : Blocks.PODZOL).defaultBlockState();
    }

    /** Soil the den may sit on: any dirt (grass, podzol, blue podzol, moss...) or snowy ground. */
    private static boolean isSoil(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.SNOW) || state.is(Blocks.POWDER_SNOW);
    }
}
