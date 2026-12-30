package net.candyperfumeboy.novamterram.worldgen.biome.features.landmark;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.shape.SpireConfiguration;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.storage.loot.LootTable;

import static net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil.between;

/**
 * Shared ground rules for the landmark features in this package: where the natural dry surface is, how one block of the
 * configured rock (with its stripes) is set, and the buried finds and chests that sit beneath some landmarks.
 * Not a feature itself.
 */
public final class LandmarkGround {
    private LandmarkGround() {}

    /** The block above the ground, or Integer.MIN_VALUE when the ground there is not natural dry terrain. */
    public static int surface(WorldGenLevel level, int x, int z) {
        int y = FeatureUtil.groundY(level, x, z);
        BlockPos below = new BlockPos(x, y - 1, z);
        BlockState state = level.getBlockState(below);
        if (!FeatureUtil.isTerrain(state) || !state.getFluidState().isEmpty()) {
            return Integer.MIN_VALUE;
        }
        return y;
    }

    /** Places one block of the configured rock (with its stripes), but only over air, plants and plain ground. */
    public static void rock(WorldGenLevel level, RandomSource random, SpireConfiguration config, BlockPos pos) {
        BlockState existing = level.getBlockState(pos);
        if (!existing.getFluidState().isEmpty()) {
            return;
        }
        if (!FeatureUtil.canReplace(existing) && !FeatureUtil.isTerrain(existing)) {
            return;
        }
        BlockState state = config.body().getState(random, pos);
        if (config.band().isPresent() && Math.floorMod(pos.getY(), config.bandPeriod()) < config.bandThickness()) {
            state = config.band().get();
        }
        level.setBlock(pos, state, 2);
    }

    public static void rock(WorldGenLevel level, RandomSource random, SpireConfiguration config, int x, int y, int z) {
        rock(level, random, config, new BlockPos(x, y, z));
    }

    // =====================================================================================
    //  Standing stones
    // =====================================================================================

    private static final ResourceKey<LootTable> STONES_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("novamterram", "archaeology/landmark_stones"));
    private static final ResourceKey<LootTable> ROCK_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("novamterram", "chests/landmark_rock"));

    private static final ResourceKey<LootTable> SAND_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace("archaeology/desert_well"));

    /** A suspicious sand or gravel block in the ground at the foot of a landmark, with archaeology loot to brush out. */
    public static void buriedFind(WorldGenLevel level, RandomSource random, BlockPos pos) {
        BlockState ground = level.getBlockState(pos);
        if (!FeatureUtil.isTerrain(ground) || !level.getBlockState(pos.above()).isAir()) {
            return;
        }
        boolean sandy = ground.is(net.minecraft.tags.BlockTags.SAND) || ground.is(Blocks.SANDSTONE) || ground.is(Blocks.RED_SANDSTONE);
        level.setBlock(pos, (sandy ? Blocks.SUSPICIOUS_SAND : Blocks.SUSPICIOUS_GRAVEL).defaultBlockState(), 2);
        if (level.getBlockEntity(pos) instanceof BrushableBlockEntity brushable) {
            brushable.setLootTable(sandy ? SAND_LOOT : STONES_LOOT, random.nextLong());
        }
    }

    /** A chest buried in the ground beneath a landmark, a few blocks down, with a loot table. */
    public static void buriedChest(WorldGenLevel level, RandomSource random, BlockPos pos) {
        if (!FeatureUtil.isTerrain(level.getBlockState(pos))) {
            return;
        }
        Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        level.setBlock(pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing), 2);
        RandomizableContainer.setBlockEntityLootTable(level, random, pos, ROCK_LOOT);
    }

    /**
     * With satellites > 0 this is a ring of 5 to (5 + satellites) stones around the start; with 0 it is one
     * lone menhir. Stones lean a little, a few are broken short, and each is wider at the foot than the top.
     */
    public static class StandingStones extends Feature<SpireConfiguration> {
        public StandingStones(Codec<SpireConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<SpireConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            SpireConfiguration config = context.config();
            BlockPos origin = context.origin();

            int baseY = surface(level, origin.getX(), origin.getZ());
            if (baseY == Integer.MIN_VALUE) {
                return false;
            }
            boolean ring = config.satellites() > 0;
            int count = ring ? 5 + random.nextInt(config.satellites() + 1) : 1;
            double radius = ring ? 4.5 + random.nextDouble() * 2.0 : 0.0;
            double phase = random.nextDouble() * Math.PI * 2.0;

            int standing = 0;
            for (int i = 0; i < count; i++) {
                double angle = phase + i * Math.PI * 2.0 / count;
                int x = origin.getX() + (int) Math.round(Math.cos(angle) * radius);
                int z = origin.getZ() + (int) Math.round(Math.sin(angle) * radius);
                int y = surface(level, x, z);
                if (y == Integer.MIN_VALUE || Math.abs(y - baseY) > 2) {
                    continue;
                }
                int height = between(random, config.minHeight(), config.maxHeight());
                if (ring && random.nextFloat() < 0.25F) {
                    height = Math.max(2, height / 2);     // a broken stump
                }
                stone(level, random, config, x, y, z, height);
                standing++;
            }
            if (standing >= (ring ? 3 : 1) && random.nextFloat() < (ring ? 0.45F : 0.2F)) {
                buriedFind(level, random, new BlockPos(origin.getX(), baseY - 1, origin.getZ()));   // the middle of the ring
            }
            return standing >= (ring ? 3 : 1);
        }

        private void stone(WorldGenLevel level, RandomSource random, SpireConfiguration config, int x, int y, int z, int height) {
            Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            Direction broad = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
            boolean leans = height >= 4 && random.nextFloat() < 0.5F;
            for (int k = -2; k < height; k++) {
                int shift = leans ? (k * 1) / Math.max(3, height / 2 + 1) : 0;
                BlockPos at = new BlockPos(x, y + k, z).relative(lean, Math.max(0, shift));
                rock(level, random, config, at);
                if (k < height * 0.6F) {
                    rock(level, random, config, at.relative(broad));
                }
            }
        }
    }
}
