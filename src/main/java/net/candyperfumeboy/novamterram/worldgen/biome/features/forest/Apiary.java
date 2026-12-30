package net.candyperfumeboy.novamterram.worldgen.biome.features.forest;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.clearAndSet;
import static net.candyperfumeboy.novamterram.worldgen.biome.features.forest.ForestGround.dryDirt;

/**
 * A bee-keeper's meadow: a dense circle of wildflowers with three or four beehives on fence posts around a tall
 * flower in the middle, each hive already holding a few bees.
 */
public class Apiary extends Feature<NoneFeatureConfiguration> {
    public Apiary(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int baseY = FeatureUtil.groundY(level, origin.getX(), origin.getZ());

        // Look first: flat dry soil, and no trunks in the way
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (dx * dx + dz * dz > 18) continue;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int g = FeatureUtil.groundY(level, x, z);
                if (Math.abs(g - baseY) > 1 || !dryDirt(level, x, g, z)
                        || level.getBlockState(new BlockPos(x, baseY, z)).is(BlockTags.LOGS)
                        || level.getBlockState(new BlockPos(x, baseY + 1, z)).is(BlockTags.LOGS)) {
                    return false;
                }
            }
        }

        // The flowers: thick near the middle, thinning out
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 > 17 || random.nextFloat() > 0.8F - d2 * 0.03F) continue;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                BlockPos pos = new BlockPos(x, FeatureUtil.groundY(level, x, z), z);
                if (!level.isEmptyBlock(pos) && !level.getBlockState(pos).canBeReplaced()) continue;
                if (random.nextFloat() < 0.12F && level.isEmptyBlock(pos.above())) {
                    DoublePlantBlock.placeAt(level, ForestGround.TALL_FLOWERS[random.nextInt(ForestGround.TALL_FLOWERS.length)].defaultBlockState(), pos, 2);
                } else {
                    level.setBlock(pos, ForestGround.MEADOW_FLOWERS[random.nextInt(ForestGround.MEADOW_FLOWERS.length)].defaultBlockState(), 2);
                }
            }
        }

        // A sunflower in the middle
        BlockPos centre = new BlockPos(origin.getX(), baseY, origin.getZ());
        if (level.isEmptyBlock(centre.above()) || level.getBlockState(centre).canBeReplaced()) {
            DoublePlantBlock.placeAt(level, Blocks.SUNFLOWER.defaultBlockState(), centre, 2);
        }

        // The hives, evenly spaced round the middle, each on a fence post and facing in
        int hives = 3 + random.nextInt(2);
        double twist = random.nextDouble() * Math.PI * 2;
        for (int k = 0; k < hives; k++) {
            double angle = twist + k * (Math.PI * 2 / hives);
            int dx = (int) Math.round(Math.cos(angle) * 3);
            int dz = (int) Math.round(Math.sin(angle) * 3);
            int x = origin.getX() + dx;
            int z = origin.getZ() + dz;
            BlockPos post = new BlockPos(x, FeatureUtil.groundY(level, x, z), z);
            if (!level.isEmptyBlock(post) && !level.getBlockState(post).canBeReplaced()) continue;
            level.setBlock(post, Blocks.OAK_FENCE.defaultBlockState(), 2);
            BlockPos hive = post.above();
            Direction facing = Direction.getNearest(-dx, 0, -dz);
            clearAndSet(level, hive, Blocks.BEEHIVE.defaultBlockState().setValue(BeehiveBlock.FACING, facing));
            level.getBlockEntity(hive, BlockEntityType.BEEHIVE).ifPresent(entity -> {
                int bees = 2 + random.nextInt(2);
                for (int b = 0; b < bees; b++) {
                    entity.storeBee(BeehiveBlockEntity.Occupant.create(random.nextInt(599)));
                }
            });
        }
        return true;
    }
}
