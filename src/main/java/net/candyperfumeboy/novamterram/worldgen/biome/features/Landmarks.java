package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;

/**
 * Update 45: landmarks. Big, readable shapes in the land that you can navigate by, none of them arches
 * (those are in {@link NaturalArch}), and none of them built from a template. Every feature reads the same
 * {@link SpireConfiguration} as the spires, so a new variety is only a new configuration.
 * <ul>
 *   <li>{@link StandingStones}: a ring of leaning stones, or a single lone menhir</li>
 *   <li>{@link BalancedRock}: a boulder resting on a thin pedestal</li>
 *   <li>{@link Butte}: a flat-topped, banded hill with a skirt of rubble</li>
 *   <li>{@link RockFin}: a long thin ridge of rock (or of ice in the cold)</li>
 *   <li>{@link Crater}: a bowl in the ground with a raised rim</li>
 *   <li>{@link Cleft}: a narrow winding crack in the ground</li>
 *   <li>{@link Playa}: a flat dry lakebed of cracked clay</li>
 * </ul>
 * Nothing here reaches further than 15 blocks from where it starts, so a landmark never writes outside the chunks
 * that are being generated. Each one refuses to start on or beside water.
 */
public final class Landmarks {
    private Landmarks() {}

    // =====================================================================================
    //  Shared helpers
    // =====================================================================================

    /** The block above the ground, or Integer.MIN_VALUE when the ground there is not natural dry terrain. */
    private static int surface(WorldGenLevel level, int x, int z) {
        int y = FeatureUtil.groundY(level, x, z);
        BlockPos below = new BlockPos(x, y - 1, z);
        BlockState state = level.getBlockState(below);
        if (!FeatureUtil.isTerrain(state) || !state.getFluidState().isEmpty()) {
            return Integer.MIN_VALUE;
        }
        return y;
    }

    /** Places one block of the configured rock (with its stripes), but only over air, plants and plain ground. */
    private static void rock(WorldGenLevel level, RandomSource random, SpireConfiguration config, BlockPos pos) {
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

    private static void rock(WorldGenLevel level, RandomSource random, SpireConfiguration config, int x, int y, int z) {
        rock(level, random, config, new BlockPos(x, y, z));
    }

    private static int between(RandomSource random, int min, int max) {
        return min + random.nextInt(Math.max(1, max - min + 1));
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
    private static void buriedChest(WorldGenLevel level, RandomSource random, BlockPos pos) {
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

    // =====================================================================================
    //  Balanced rock
    // =====================================================================================

    /** A flattened boulder sitting on a narrow neck. Height is the neck; radiusRatio is not used. */
    public static class BalancedRock extends Feature<SpireConfiguration> {
        public BalancedRock(Codec<SpireConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<SpireConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            SpireConfiguration config = context.config();
            BlockPos origin = context.origin();

            int y = surface(level, origin.getX(), origin.getZ());
            if (y == Integer.MIN_VALUE) {
                return false;
            }
            int neck = between(random, config.minHeight(), config.maxHeight());
            int x = origin.getX();
            int z = origin.getZ();

            for (int k = -config.foundation() / 2; k < neck; k++) {
                rock(level, random, config, x, y + k, z);
                if (k < 2) {                                   // the foot is a little wider
                    for (Direction d : Direction.Plane.HORIZONTAL) {
                        rock(level, random, config, new BlockPos(x, y + k, z).relative(d));
                    }
                }
            }

            if (random.nextFloat() < 0.5F) {
                buriedChest(level, random, new BlockPos(x, y - 3, z));    // under the neck, a few blocks down
            }

            int r = 3 + random.nextInt(2);
            double ry = r * 0.55;
            int cx = x + random.nextInt(3) - 1;                // not quite centred, so it looks precarious
            int cz = z + random.nextInt(3) - 1;
            int cy = y + neck + (int) Math.round(ry) - 1;
            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -(int) Math.ceil(ry); dy <= (int) Math.ceil(ry); dy++) {
                    for (int dz = -r; dz <= r; dz++) {
                        double d = FeatureUtil.sq(dx / (double) r) + FeatureUtil.sq(dy / ry) + FeatureUtil.sq(dz / (double) r);
                        if (d <= 1.0 && (d < 0.85 || random.nextFloat() < 0.6F)) {
                            rock(level, random, config, cx + dx, cy + dy, cz + dz);
                        }
                    }
                }
            }
            return true;
        }
    }

    // =====================================================================================
    //  Butte
    // =====================================================================================

    /**
     * A flat-topped hill with steep sides, a skirt of rubble round the foot and stripes of colour up the face.
     * Height is the height of the cliff; the crown is the top layer (with its plant, now and then).
     */
    public static class Butte extends Feature<SpireConfiguration> {
        private static final int SKIRT = 4;

        public Butte(Codec<SpireConfiguration> codec) {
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
            int height = between(random, config.minHeight(), config.maxHeight());
            int radius = 5 + random.nextInt(4);                  // 5 to 8, plus the skirt, never more than 12
            double p1 = random.nextDouble() * 6.28;
            double p2 = random.nextDouble() * 6.28;
            int top = baseY + height;
            int placed = 0;

            int reach = radius + SKIRT;
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    double angle = Math.atan2(dz, dx);
                    double edge = radius * (1.0 + 0.12 * Math.sin(angle * 3 + p1) + 0.08 * Math.sin(angle * 5 + p2));
                    int x = origin.getX() + dx;
                    int z = origin.getZ() + dz;

                    int colTop;
                    boolean flat = false;
                    if (dist <= edge) {
                        colTop = top - (dist > edge - 1.5 && random.nextFloat() < 0.35F ? 1 : 0);
                        flat = true;
                    } else if (dist <= edge + SKIRT) {
                        double t = 1.0 - (dist - edge) / SKIRT;
                        colTop = baseY + (int) Math.round(height * 0.4 * t * t);
                    } else {
                        continue;
                    }
                    int ground = surface(level, x, z);
                    if (ground == Integer.MIN_VALUE || colTop < ground) {
                        continue;
                    }
                    for (int y = ground; y <= colTop; y++) {
                        if (flat && y == colTop && config.crown().isPresent()) {
                            level.setBlock(new BlockPos(x, y, z), config.crown().get(), 2);
                        } else {
                            rock(level, random, config, x, y, z);
                        }
                    }
                    if (flat && config.crownPlant().isPresent() && dist < edge - 1 && random.nextFloat() < 0.12F) {
                        BlockPos above = new BlockPos(x, colTop + 1, z);
                        if (level.getBlockState(above).isAir()) {
                            level.setBlock(above, config.crownPlant().get(), 2);
                        }
                    }
                    placed++;
                }
            }
            if (placed > 30 && random.nextFloat() < 0.4F) {
                int fx = origin.getX() + radius + SKIRT - 1;
                int fy = surface(level, fx, origin.getZ());
                if (fy != Integer.MIN_VALUE) {
                    buriedFind(level, random, new BlockPos(fx, fy - 1, origin.getZ()));   // at the foot, past the rubble
                }
            }
            return placed > 30;
        }
    }

    // =====================================================================================
    //  Rock fin
    // =====================================================================================

    /** A long thin wall of rock that rises in the middle and sinks at both ends. Height is the tallest point. */
    public static class RockFin extends Feature<SpireConfiguration> {
        public RockFin(Codec<SpireConfiguration> codec) {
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
            boolean alongX = random.nextBoolean();
            int half = 7 + random.nextInt(6);                    // 7 to 12
            int thickness = 2 + random.nextInt(2);
            int peak = between(random, config.minHeight(), config.maxHeight());
            double phase = random.nextDouble() * 6.28;
            double drift = random.nextDouble() * 6.28;
            int placed = 0;

            for (int u = -half; u <= half; u++) {
                double t = Math.abs(u) / (double) half;
                double profile = (1.0 - t * t) * (0.8 + 0.2 * Math.sin(u * 0.8 + phase));
                int h = Math.max(1, (int) Math.round(peak * profile));
                int sideways = (int) Math.round(2.0 * Math.sin(u * 0.22 + drift));
                for (int w = 0; w < thickness; w++) {
                    int along = origin.getX() + (alongX ? u : sideways + w);
                    int across = origin.getZ() + (alongX ? sideways + w : u);
                    int ground = surface(level, along, across);
                    if (ground == Integer.MIN_VALUE) {
                        continue;
                    }
                    int colTop = Math.max(ground, baseY + h - ((w == 0 || w == thickness - 1) && thickness > 2 ? 1 : 0));
                    for (int y = ground - 1; y <= colTop; y++) {
                        if (y == colTop && config.crown().isPresent() && random.nextFloat() < 0.6F) {
                            level.setBlock(new BlockPos(along, y, across), config.crown().get(), 2);
                        } else {
                            rock(level, random, config, along, y, across);
                        }
                    }
                    placed++;
                }
            }
            return placed > 10;
        }
    }

    // =====================================================================================
    //  Crater
    // =====================================================================================

    /**
     * A shallow bowl with a raised rim. Min and max height are the radius range. The body is the floor; the crown is
     * the rim.
     */
    public static class Crater extends Feature<SpireConfiguration> {
        public Crater(Codec<SpireConfiguration> codec) {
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
            int radius = between(random, config.minHeight(), config.maxHeight());
            int depth = Math.max(2, radius / 3);
            double rimWidth = 2.5;

            // Every point round the edge has to be dry ground at about the same height, or the bowl would drain or float
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI / 6.0;
                int ey = surface(level, origin.getX() + (int) Math.round(Math.cos(a) * (radius + 2)),
                        origin.getZ() + (int) Math.round(Math.sin(a) * (radius + 2)));
                if (ey == Integer.MIN_VALUE || Math.abs(ey - baseY) > 2) {
                    return false;
                }
            }

            int reach = (int) Math.ceil(radius + rimWidth);
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    int x = origin.getX() + dx;
                    int z = origin.getZ() + dz;
                    int ground = surface(level, x, z);
                    if (ground == Integer.MIN_VALUE || Math.abs(ground - baseY) > 3) {
                        continue;
                    }
                    if (dist <= radius) {
                        double t = dist / radius;
                        int cut = (int) Math.round(depth * (1.0 - t * t));
                        for (int y = ground - cut; y <= ground + 1; y++) {
                            BlockPos pos = new BlockPos(x, y, z);
                            BlockState here = level.getBlockState(pos);
                            if (!here.isAir() && here.getFluidState().isEmpty()
                                    && (FeatureUtil.canReplace(here) || FeatureUtil.isTerrain(here))) {
                                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                            }
                        }
                        BlockPos floor = new BlockPos(x, ground - cut - 1, z);
                        if (random.nextFloat() < 0.9F && FeatureUtil.isTerrain(level.getBlockState(floor))) {
                            level.setBlock(floor, config.body().getState(random, floor), 2);
                        }
                    } else if (dist <= radius + rimWidth) {
                        double t = 1.0 - (dist - radius) / rimWidth;
                        int rise = Math.max(1, (int) Math.round(2 * t));
                        for (int k = 0; k < rise; k++) {
                            BlockPos pos = new BlockPos(x, ground + k, z);
                            BlockState rim = config.crown().orElse(config.body().getState(random, pos));
                            if (FeatureUtil.canReplace(level.getBlockState(pos))) {
                                level.setBlock(pos, rim, 2);
                            }
                        }
                    }
                }
            }
            return true;
        }
    }

    // =====================================================================================
    //  Cleft
    // =====================================================================================

    /**
     * A narrow winding crack in the ground, deepest in the middle. Min and max height are its depth. It checks the whole
     * path first and gives up if it would touch water, lava or a cave, so it never floods or leaks.
     */
    public static class Cleft extends Feature<SpireConfiguration> {
        public Cleft(Codec<SpireConfiguration> codec) {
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
            boolean alongX = random.nextBoolean();
            int half = 7 + random.nextInt(6);
            int depthMax = between(random, config.minHeight(), config.maxHeight());
            double phase = random.nextDouble() * 6.28;
            double widthPhase = random.nextDouble() * 6.28;

            List<BlockPos> cells = new ArrayList<>();
            List<Integer> depths = new ArrayList<>();
            for (int u = -half; u <= half; u++) {
                double t = Math.abs(u) / (double) half;
                int depth = Math.max(2, (int) Math.round(depthMax * (1.0 - Math.pow(t, 1.6))));
                int sideways = (int) Math.round(3.0 * Math.sin(u * 0.25 + phase));
                int width = Math.sin(u * 0.5 + widthPhase) > 0.4 ? 3 : 2;
                for (int w = 0; w < width; w++) {
                    int x = origin.getX() + (alongX ? u : sideways + w);
                    int z = origin.getZ() + (alongX ? sideways + w : u);
                    int ground = surface(level, x, z);
                    if (ground == Integer.MIN_VALUE || Math.abs(ground - baseY) > 3) {
                        return false;
                    }
                    cells.add(new BlockPos(x, ground, z));
                    depths.add(depth);
                }
            }

            // Look before cutting: nothing wet or hollow beside or under the path
            for (int i = 0; i < cells.size(); i++) {
                BlockPos cell = cells.get(i);
                int depth = depths.get(i);
                for (int k = 1; k <= depth + 1; k++) {
                    BlockPos probe = cell.below(k);
                    if (!level.getBlockState(probe).getFluidState().isEmpty() || level.getBlockState(probe).isAir()) {
                        return false;
                    }
                    for (Direction d : Direction.Plane.HORIZONTAL) {
                        BlockPos side = probe.relative(d);
                        if (!level.getBlockState(side).getFluidState().isEmpty()) {
                            return false;
                        }
                    }
                }
            }

            for (int i = 0; i < cells.size(); i++) {
                BlockPos cell = cells.get(i);
                int depth = depths.get(i);
                for (int k = 0; k < depth; k++) {
                    level.setBlock(cell.below(k), Blocks.AIR.defaultBlockState(), 2);
                }
                BlockPos floor = cell.below(depth);
                level.setBlock(floor, config.body().getState(random, floor), 2);
                // no plant left hanging over the edge
                BlockPos above = cell.above();
                if (!level.getBlockState(above).isAir() && level.getBlockState(above).canBeReplaced()) {
                    level.setBlock(above, Blocks.AIR.defaultBlockState(), 2);
                }
            }
            return true;
        }
    }

    // =====================================================================================
    //  Playa
    // =====================================================================================

    /**
     * A dry lakebed: a flat oval of cracked clay a block lower than the land round it. Min and max height are the radius range.
     * The body is the clay, the crown is the pale ring at the edge.
     */
    public static class Playa extends Feature<SpireConfiguration> {
        public Playa(Codec<SpireConfiguration> codec) {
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
            int rx = between(random, config.minHeight(), config.maxHeight());
            int rz = Math.max(5, (int) Math.round(rx * (0.6 + random.nextDouble() * 0.4)));
            if (random.nextBoolean()) {
                int swap = rx;
                rx = rz;
                rz = swap;
            }
            int placed = 0;
            for (int dx = -rx - 1; dx <= rx + 1; dx++) {
                for (int dz = -rz - 1; dz <= rz + 1; dz++) {
                    double d = FeatureUtil.sq(dx / (double) rx) + FeatureUtil.sq(dz / (double) rz);
                    if (d > 1.1) {
                        continue;
                    }
                    int x = origin.getX() + dx;
                    int z = origin.getZ() + dz;
                    int ground = surface(level, x, z);
                    if (ground == Integer.MIN_VALUE || Math.abs(ground - baseY) > 1) {
                        continue;
                    }
                    BlockPos top = new BlockPos(x, ground - 1, z);
                    if (d > 0.8 + random.nextDouble() * 0.2) {
                        level.setBlock(top, config.crown().orElse(config.body().getState(random, top)), 2);
                    } else {
                        if (d < 0.35 && FeatureUtil.isTerrain(level.getBlockState(top.below()))) {
                            level.setBlock(top, Blocks.AIR.defaultBlockState(), 2);        // the middle sinks a block
                            top = top.below();
                        }
                        level.setBlock(top, config.body().getState(random, top), 2);
                    }
                    BlockPos above = new BlockPos(x, ground, z);
                    if (!level.getBlockState(above).isAir() && level.getBlockState(above).canBeReplaced()) {
                        level.setBlock(above, Blocks.AIR.defaultBlockState(), 2);
                    }
                    placed++;
                }
            }
            return placed > 25;
        }
    }

    // =====================================================================================
    //  Configured features
    // =====================================================================================

    private static BlockStateProvider mix(Object... pairs) {
        SimpleWeightedRandomList.Builder<BlockState> builder = SimpleWeightedRandomList.builder();
        for (int i = 0; i < pairs.length; i += 2) {
            builder.add(((net.minecraft.world.level.block.Block) pairs[i]).defaultBlockState(), (Integer) pairs[i + 1]);
        }
        return new WeightedStateProvider(builder.build());
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> cKey(String name) {
        return NTConfiguredFeatures.registerKey(name);
    }

    private static ResourceKey<PlacedFeature> pKey(String name) {
        return NTPlacedFeatures.registerKey(name + "_placed");
    }

    private static void configure(BootstrapContext<ConfiguredFeature<?, ?>> context, String name, Feature<SpireConfiguration> feature,
                                  SpireConfiguration config) {
        context.register(cKey(name), new ConfiguredFeature<>(feature, config));
    }

    /** The landmarks and how often each tries to start in a chunk (once every N chunks). */
    private static final String[] NAMES = {
            "standing_stones", "lone_menhir",
            "balanced_rock_sand", "balanced_rock_red", "balanced_rock_grey",
            "butte_red", "butte_sand", "butte_grass",
            "rock_fin_grey", "rock_fin_ice",
            "crater_earth", "crater_sand",
            "cleft_mossy", "cleft_dry",
            "playa_pale", "playa_clay",
            "standing_stones_dark", "lone_menhir_mossy", "balanced_rock_pale", "butte_banded", "rock_fin_slate", "cleft_ice"};
    // Every landmark is this many times rarer than the table below says.
    private static final int RARITY_SCALE = 7;
    private static final int[] RARITY = {
            70, 45,
            30, 26, 34,
            46, 52, 60,
            36, 30,
            85, 70,
            28, 32,
            40, 38,
            55, 48, 60, 50, 42, 56};

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        BlockStateProvider gray = mix(Blocks.STONE, 5, Blocks.ANDESITE, 2, Blocks.MOSSY_COBBLESTONE, 1, Blocks.GRANITE, 1);
        configure(context, "standing_stones", NTFeatures.STANDING_STONES.get(),
                SpireConfiguration.builder(gray).height(3, 6).satellites(4).foundation(3).build());
        configure(context, "lone_menhir", NTFeatures.STANDING_STONES.get(),
                SpireConfiguration.builder(gray).height(4, 8).foundation(3).build());

        configure(context, "balanced_rock_sand", NTFeatures.BALANCED_ROCK.get(),
                SpireConfiguration.builder(mix(Blocks.SANDSTONE, 6, Blocks.SMOOTH_SANDSTONE, 2, Blocks.CUT_SANDSTONE, 1))
                        .height(4, 7).foundation(6).build());
        configure(context, "balanced_rock_red", NTFeatures.BALANCED_ROCK.get(),
                SpireConfiguration.builder(mix(Blocks.RED_SANDSTONE, 5, Blocks.TERRACOTTA, 2, Blocks.ORANGE_TERRACOTTA, 1))
                        .band(Blocks.TERRACOTTA.defaultBlockState(), 5, 1).height(4, 7).foundation(6).build());
        configure(context, "balanced_rock_grey", NTFeatures.BALANCED_ROCK.get(),
                SpireConfiguration.builder(mix(Blocks.GRANITE, 4, Blocks.ANDESITE, 3, Blocks.STONE, 2, Blocks.MOSSY_COBBLESTONE, 1))
                        .height(3, 6).foundation(6).build());

        configure(context, "butte_red", NTFeatures.BUTTE.get(),
                SpireConfiguration.builder(mix(Blocks.TERRACOTTA, 4, Blocks.ORANGE_TERRACOTTA, 3, Blocks.RED_SANDSTONE, 2))
                        .band(Blocks.YELLOW_TERRACOTTA.defaultBlockState(), 7, 2).height(12, 20)
                        .crown(Blocks.RED_SAND.defaultBlockState(), Blocks.DEAD_BUSH.defaultBlockState()).build());
        configure(context, "butte_sand", NTFeatures.BUTTE.get(),
                SpireConfiguration.builder(mix(Blocks.SANDSTONE, 6, Blocks.SMOOTH_SANDSTONE, 2))
                        .band(Blocks.CUT_SANDSTONE.defaultBlockState(), 6, 1).height(9, 15)
                        .crown(Blocks.SAND.defaultBlockState(), Blocks.DEAD_BUSH.defaultBlockState()).build());
        configure(context, "butte_grass", NTFeatures.BUTTE.get(),
                SpireConfiguration.builder(mix(Blocks.STONE, 4, Blocks.ANDESITE, 3, Blocks.GRANITE, 2, Blocks.DIORITE, 1))
                        .height(8, 13)
                        .crown(Blocks.GRASS_BLOCK.defaultBlockState(), Blocks.SHORT_GRASS.defaultBlockState()).build());

        configure(context, "rock_fin_grey", NTFeatures.ROCK_FIN.get(),
                SpireConfiguration.builder(mix(Blocks.STONE, 4, Blocks.ANDESITE, 3, Blocks.GRANITE, 2, Blocks.TUFF, 1))
                        .height(5, 9).build());
        configure(context, "rock_fin_ice", NTFeatures.ROCK_FIN.get(),
                SpireConfiguration.builder(mix(Blocks.PACKED_ICE, 5, Blocks.SNOW_BLOCK, 2, Blocks.BLUE_ICE, 1))
                        .height(4, 8).crown(Blocks.SNOW_BLOCK.defaultBlockState(), null).build());

        configure(context, "crater_earth", NTFeatures.CRATER.get(),
                SpireConfiguration.builder(mix(Blocks.COARSE_DIRT, 4, Blocks.GRAVEL, 3, Blocks.STONE, 2, Blocks.TUFF, 1))
                        .height(5, 8).crown(Blocks.COARSE_DIRT.defaultBlockState(), null).build());
        configure(context, "crater_sand", NTFeatures.CRATER.get(),
                SpireConfiguration.builder(mix(Blocks.SMOOTH_SANDSTONE, 3, Blocks.SAND, 3, Blocks.SANDSTONE, 2))
                        .height(5, 8).crown(Blocks.SAND.defaultBlockState(), null).build());

        configure(context, "cleft_mossy", NTFeatures.CLEFT.get(),
                SpireConfiguration.builder(mix(Blocks.MOSS_BLOCK, 3, Blocks.COARSE_DIRT, 2, Blocks.GRAVEL, 2, Blocks.STONE, 1))
                        .height(6, 11).build());
        configure(context, "cleft_dry", NTFeatures.CLEFT.get(),
                SpireConfiguration.builder(mix(Blocks.GRAVEL, 3, Blocks.COARSE_DIRT, 2, Blocks.STONE, 2))
                        .height(6, 10).build());

        configure(context, "playa_pale", NTFeatures.PLAYA.get(),
                SpireConfiguration.builder(mix(Blocks.PACKED_MUD, 5, Blocks.COARSE_DIRT, 3, Blocks.TERRACOTTA, 1, Blocks.GRAVEL, 1))
                        .height(7, 12).crown(Blocks.SAND.defaultBlockState(), null).build());
        configure(context, "playa_clay", NTFeatures.PLAYA.get(),
                SpireConfiguration.builder(mix(Blocks.TERRACOTTA, 3, Blocks.WHITE_TERRACOTTA, 3, Blocks.PACKED_MUD, 2))
                        .height(7, 11).crown(Blocks.RED_SAND.defaultBlockState(), null).build());

        // Variations on the same shapes
        configure(context, "standing_stones_dark", NTFeatures.STANDING_STONES.get(),
                SpireConfiguration.builder(mix(Blocks.TUFF, 4, Blocks.DEEPSLATE, 3, Blocks.COBBLED_DEEPSLATE, 2, Blocks.CALCITE, 1))
                        .height(3, 7).satellites(5).foundation(3).build());
        configure(context, "lone_menhir_mossy", NTFeatures.STANDING_STONES.get(),
                SpireConfiguration.builder(mix(Blocks.MOSSY_COBBLESTONE, 4, Blocks.COBBLESTONE, 3, Blocks.STONE, 2, Blocks.MOSS_BLOCK, 1))
                        .height(5, 9).foundation(3).build());
        configure(context, "balanced_rock_pale", NTFeatures.BALANCED_ROCK.get(),
                SpireConfiguration.builder(mix(Blocks.DIORITE, 4, Blocks.CALCITE, 2, Blocks.STONE, 2, Blocks.ANDESITE, 1))
                        .height(3, 6).foundation(6).build());
        configure(context, "butte_banded", NTFeatures.BUTTE.get(),
                SpireConfiguration.builder(mix(Blocks.BROWN_TERRACOTTA, 3, Blocks.TERRACOTTA, 3, Blocks.WHITE_TERRACOTTA, 2, Blocks.RED_SANDSTONE, 1))
                        .band(Blocks.WHITE_TERRACOTTA.defaultBlockState(), 5, 1).height(10, 17)
                        .crown(Blocks.RED_SAND.defaultBlockState(), Blocks.DEAD_BUSH.defaultBlockState()).build());
        configure(context, "rock_fin_slate", NTFeatures.ROCK_FIN.get(),
                SpireConfiguration.builder(mix(Blocks.DEEPSLATE, 4, Blocks.TUFF, 3, Blocks.COBBLED_DEEPSLATE, 2, Blocks.STONE, 1))
                        .height(5, 10).build());
        configure(context, "cleft_ice", NTFeatures.CLEFT.get(),
                SpireConfiguration.builder(mix(Blocks.SNOW_BLOCK, 3, Blocks.PACKED_ICE, 2, Blocks.STONE, 2, Blocks.GRAVEL, 1))
                        .height(6, 10).build());
    }

    // =====================================================================================
    //  Placed features
    // =====================================================================================

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        for (int i = 0; i < NAMES.length; i++) {
            NTPlacedFeatures.register(context, pKey(NAMES[i]), configured.getOrThrow(cKey(NAMES[i])),
                    NTPlacedFeatures.onGround(RarityFilter.onAverageOnceEvery(RARITY[i] * RARITY_SCALE)));
        }
    }

    // =====================================================================================
    //  Biomes
    // =====================================================================================

    @SafeVarargs
    private static HolderSet<Biome> set(HolderGetter<Biome> biomes, ResourceKey<Biome>... keys) {
        List<Holder<Biome>> list = new ArrayList<>();
        for (ResourceKey<Biome> key : keys) {
            list.add(biomes.getOrThrow(key));
        }
        return HolderSet.direct(list);
    }

    private static void add(BootstrapContext<BiomeModifier> context, HolderGetter<PlacedFeature> features, String name, HolderSet<Biome> where) {
        // "zzz_" keeps these modifiers last (they run in name order), so every biome lists them after its other features
        context.register(NTBiomeModifiers.registerKey("zzz_landmark_" + name), new BiomeModifiers.AddFeaturesBiomeModifier(
                where, HolderSet.direct(features.getOrThrow(pKey(name))), GenerationStep.Decoration.LOCAL_MODIFICATIONS));
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> b = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> f = context.lookup(Registries.PLACED_FEATURE);

        add(context, f, "standing_stones", set(b, Biomes.SPARSE_JUNGLE, Biomes.JUNGLE, Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW, Biomes.WINDSWEPT_HILLS,
                NTBiomes.HEATH, NTBiomes.PRAIRIE_SCRUB, NTBiomes.MORAINE_HILLS, NTBiomes.MYRTLE_FIELDS, NTBiomes.THAW_MEADOWS));
        add(context, f, "lone_menhir", set(b, Biomes.PLAINS, Biomes.MEADOW, Biomes.SNOWY_PLAINS, Biomes.WINDSWEPT_HILLS,
                Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.TAIGA, Biomes.GROVE, NTBiomes.HEATH, NTBiomes.ANDEAN_HILLS,
                NTBiomes.APPALACHIAN_HIGHLANDS, NTBiomes.ADIRONDACK_HIGHLANDS, NTBiomes.PIEDMONT));

        add(context, f, "balanced_rock_sand", set(b, Biomes.DESERT, NTBiomes.AMBER_SANDS, NTBiomes.SAHEL));
        add(context, f, "balanced_rock_red", set(b, Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS, NTBiomes.JOSHUA_TREE_MESA));
        add(context, f, "balanced_rock_grey", set(b, Biomes.SPARSE_JUNGLE, Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA, NTBiomes.MATORRAL_HILLS));

        add(context, f, "butte_red", set(b, Biomes.BADLANDS, Biomes.WOODED_BADLANDS, NTBiomes.JOSHUA_TREE_MESA));
        add(context, f, "butte_sand", set(b, Biomes.DESERT, NTBiomes.AMBER_SANDS));
        add(context, f, "butte_grass", set(b, Biomes.SAVANNA_PLATEAU, NTBiomes.MATORRAL_HILLS, NTBiomes.PRAIRIE_SCRUB));

        add(context, f, "rock_fin_grey", set(b, Biomes.SPARSE_JUNGLE, Biomes.JUNGLE, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.SAVANNA,
                NTBiomes.ANDEAN_HILLS, NTBiomes.MATORRAL_HILLS, NTBiomes.APPALACHIAN_HIGHLANDS, NTBiomes.ADIRONDACK_HIGHLANDS, NTBiomes.PIEDMONT));
        add(context, f, "rock_fin_ice", set(b, Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.GROVE, NTBiomes.THAW_MEADOWS));

        add(context, f, "crater_earth", set(b, Biomes.PLAINS, Biomes.SAVANNA, Biomes.TAIGA, Biomes.SNOWY_PLAINS, NTBiomes.HEATH, NTBiomes.PRAIRIE_SCRUB));
        add(context, f, "crater_sand", set(b, Biomes.DESERT, NTBiomes.SAHEL, NTBiomes.AMBER_SANDS));

        add(context, f, "cleft_mossy", set(b, Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.DARK_FOREST, Biomes.TAIGA,
                Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.WINDSWEPT_FOREST, Biomes.SPARSE_JUNGLE, Biomes.JUNGLE, NTBiomes.OZARK_FOREST,
                NTBiomes.APPALACHIAN_HIGHLANDS, NTBiomes.ADIRONDACK_HIGHLANDS, NTBiomes.ROYAL_FOREST, NTBiomes.BLUEBELL_WOODS,
                NTBiomes.MONSOON_FOREST, NTBiomes.MORAINE_HILLS));
        add(context, f, "cleft_dry", set(b, Biomes.BADLANDS, Biomes.WOODED_BADLANDS, Biomes.SAVANNA, Biomes.DESERT,
                NTBiomes.MATORRAL_HILLS, NTBiomes.JOSHUA_TREE_MESA));

        add(context, f, "playa_pale", set(b, Biomes.DESERT, Biomes.SAVANNA, NTBiomes.SAHEL, NTBiomes.AMBER_SANDS, NTBiomes.PRAIRIE_SCRUB));
        add(context, f, "playa_clay", set(b, Biomes.BADLANDS, Biomes.ERODED_BADLANDS, NTBiomes.JOSHUA_TREE_MESA));

        add(context, f, "standing_stones_dark", set(b, Biomes.TAIGA, Biomes.SNOWY_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.WINDSWEPT_FOREST,
                NTBiomes.BLACKWOOD_FOREST, NTBiomes.BLUE_GROVE, NTBiomes.LARCH_MUSKEG, NTBiomes.ADIRONDACK_HIGHLANDS));
        add(context, f, "lone_menhir_mossy", set(b, Biomes.FOREST, Biomes.DARK_FOREST, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST,
                NTBiomes.SILVERBIRCH_TAIGA, NTBiomes.BLUEBELL_WOODS, NTBiomes.OZARK_FOREST, NTBiomes.ALDER_CARR));
        add(context, f, "balanced_rock_pale", set(b, Biomes.PLAINS, Biomes.MEADOW, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_SAVANNA,
                NTBiomes.HEATH, NTBiomes.ANDEAN_HILLS, NTBiomes.PRAIRIE_SCRUB));
        add(context, f, "butte_banded", set(b, Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS));
        add(context, f, "rock_fin_slate", set(b, Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.WINDSWEPT_HILLS, Biomes.STONY_SHORE,
                NTBiomes.BLACKWOOD_FOREST, NTBiomes.ADIRONDACK_HIGHLANDS, NTBiomes.FJORD_COAST));
        add(context, f, "cleft_ice", set(b, Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.GROVE, NTBiomes.BLUE_GROVE, NTBiomes.THAW_MEADOWS));
    }
}
