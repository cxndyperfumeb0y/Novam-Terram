package net.candyperfumeboy.novamterram.worldgen.biome.features.cave;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacementFilter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Update 147: cave mouths. A slanted sinkhole is dug from the surface down to a cave that lies below, so the cave biomes can be found
 * by walking in. It is placed only where an open cave really is within reach, on its own widely spaced grid (see NTPlacementFilter.entrance),
 * on dry, level ground inside one biome. The walls are dressed to suit the country (earth, sand or ice) and glow lichen grows on them.
 */
public class CaveEntrance extends Feature<CaveEntrance.Config> {

    /** @param wall what the shaft walls are made of; @param rim the stones around the mouth */
    public record Config(BlockStateProvider wall, BlockStateProvider rim, int minRadius, int maxRadius) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockStateProvider.CODEC.fieldOf("wall").forGetter(Config::wall),
                BlockStateProvider.CODEC.fieldOf("rim").forGetter(Config::rim),
                Codec.INT.fieldOf("min_radius").forGetter(Config::minRadius),
                Codec.INT.fieldOf("max_radius").forGetter(Config::maxRadius)
        ).apply(instance, Config::new));
    }

    /** Nothing is touched further than this from the origin (a feature may only reach the chunks beside its own). */
    private static final int REACH = 14;
    private static final int MIN_DEPTH = 7, MAX_DEPTH = 30;
    /** How far the shaft slants sideways for each block it goes down. */
    private static final double SLANT = 0.3;

    public CaveEntrance(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        Config config = context.config();

        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        double sx = lean.getStepX() * SLANT, sz = lean.getStepZ() * SLANT;

        // 1. find the cave: the first open, dry block on the way down along the slanted line
        int depth = -1;
        for (int d = MIN_DEPTH; d <= MAX_DEPTH; d++) {
            BlockPos at = origin.offset((int) Math.round(sx * d), -d, (int) Math.round(sz * d));
            if (!level.ensureCanWrite(at)) break;
            if (level.getBlockState(at).isAir()) {
                // there must be a block of floor or wall to stand on or against, and no water
                if (level.getFluidState(at.below()).isEmpty()) depth = d;
                break;
            }
            if (!level.getFluidState(at).isEmpty()) return false;
        }
        if (depth < 0) return false;

        // 2. work out what to dig
        double radius = config.minRadius() + random.nextInt(Math.max(1, config.maxRadius() - config.minRadius() + 1));
        Set<BlockPos> cut = new HashSet<>();
        for (int d = -2; d <= depth + 2; d++) {
            double t = Math.max(0.0, Math.min(1.0, (double) d / depth));
            double r = radius * (1.0 - 0.45 * Math.pow(t, 0.8));   // a funnel: wide at the top, narrower below
            int cx = (int) Math.round(sx * Math.max(0, d)), cz = (int) Math.round(sz * Math.max(0, d));
            int reach = (int) Math.ceil(r) + 1;
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    double wobble = 1.0 + 0.15 * Math.sin((origin.getX() + dx) * 1.1 + d * 0.5) + 0.1 * Math.cos((origin.getZ() + dz) * 1.3 - d * 0.4);
                    if (dx * dx + dz * dz > r * r * wobble * wobble) continue;
                    BlockPos pos = origin.offset(cx + dx, -d, cz + dz);
                    if (Math.abs(pos.getX() - origin.getX()) > REACH || Math.abs(pos.getZ() - origin.getZ()) > REACH) continue;
                    cut.add(pos);
                }
            }
        }

        // 3. check: nothing it digs through may be liquid, and it must not open into the sea or a lake
        for (BlockPos pos : cut) {
            if (!level.ensureCanWrite(pos)) return false;
            if (!level.getFluidState(pos).isEmpty() || level.getBlockState(pos).is(Blocks.BEDROCK)) return false;
        }

        // 4. dig, and clear the air above the mouth so nothing hangs over it
        BlockState air = Blocks.AIR.defaultBlockState();
        for (BlockPos pos : cut) {
            level.setBlock(pos, air, 2);
        }

        // 5. walls: dress the rock around the shaft, then lichen on the walls below the daylight
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (BlockPos pos : cut) {
            for (Direction dir : Direction.values()) {
                at.setWithOffset(pos, dir);
                if (cut.contains(at)) continue;
                BlockPos outside = at.immutable();
                if (!level.ensureCanWrite(outside)) continue;
                BlockState state = level.getBlockState(outside);
                if (!state.is(BlockTags.OVERWORLD_CARVER_REPLACEABLES)) continue;
                if (random.nextFloat() < 0.55F) {
                    level.setBlock(outside, config.wall().getState(random, outside), 2);
                }
                // glow lichen on the walls, below the first few blocks
                if (dir.getAxis().isHorizontal() && origin.getY() - pos.getY() > 3 && random.nextInt(9) == 0 && !level.getBlockState(pos).is(Blocks.GLOW_LICHEN)) {
                    level.setBlock(pos, Blocks.GLOW_LICHEN.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(dir), true), 2);
                }
            }
        }

        // 6. a ragged rim of rock around the mouth
        int rimReach = (int) Math.ceil(radius) + 2;
        for (int dx = -rimReach; dx <= rimReach; dx++) {
            for (int dz = -rimReach; dz <= rimReach; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist < radius * 0.9 || dist > radius + 1.8 || random.nextFloat() > 0.55F) continue;
                BlockPos top = origin.offset(dx, -1, dz);
                if (!level.ensureCanWrite(top) || cut.contains(top)) continue;
                if (level.getBlockState(top).is(BlockTags.OVERWORLD_CARVER_REPLACEABLES) || level.getBlockState(top).is(BlockTags.DIRT)) {
                    level.setBlock(top, config.rim().getState(random, top), 2);
                }
            }
        }
        return true;
    }

    // =====================================================================================
    //  Data: configured features, placed features and where they go
    // =====================================================================================
    private static final String[] KINDS = {"earth", "sand", "ice"};

    private static ResourceKey<ConfiguredFeature<?, ?>> cKey(String kind) {
        return NTConfiguredFeatures.registerKey("cave_mouth_" + kind);
    }

    private static ResourceKey<PlacedFeature> pKey(String kind) {
        return NTPlacedFeatures.registerKey("cave_mouth_" + kind + "_placed");
    }

    private static BlockStateProvider mix(Object... pairs) {
        SimpleWeightedRandomList.Builder<BlockState> b = SimpleWeightedRandomList.builder();
        for (int i = 0; i < pairs.length; i += 2) {
            b.add(((net.minecraft.world.level.block.Block) pairs[i]).defaultBlockState(), (Integer) pairs[i + 1]);
        }
        return new WeightedStateProvider(b);
    }

    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        NTConfiguredFeatures.register(context, cKey("earth"), NTFeatures.CAVE_ENTRANCE.get(), new Config(
                mix(Blocks.STONE, 4, Blocks.MOSSY_COBBLESTONE, 2, Blocks.MOSS_BLOCK, 2, Blocks.COBBLESTONE, 1, Blocks.ANDESITE, 1),
                mix(Blocks.MOSSY_COBBLESTONE, 3, Blocks.COBBLESTONE, 2, Blocks.STONE, 2, Blocks.MOSS_BLOCK, 1), 3, 5));
        NTConfiguredFeatures.register(context, cKey("sand"), NTFeatures.CAVE_ENTRANCE.get(), new Config(
                mix(Blocks.SANDSTONE, 4, Blocks.CUT_SANDSTONE, 1, Blocks.SMOOTH_SANDSTONE, 1, Blocks.RED_SANDSTONE, 1),
                mix(Blocks.SANDSTONE, 3, Blocks.SMOOTH_SANDSTONE, 1, Blocks.CUT_SANDSTONE, 1), 3, 5));
        NTConfiguredFeatures.register(context, cKey("ice"), NTFeatures.CAVE_ENTRANCE.get(), new Config(
                mix(Blocks.PACKED_ICE, 3, Blocks.STONE, 2, Blocks.SNOW_BLOCK, 2, Blocks.BLUE_ICE, 1),
                mix(Blocks.PACKED_ICE, 3, Blocks.SNOW_BLOCK, 2, Blocks.STONE, 1), 3, 5));
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        for (String kind : KINDS) {
            // one try-spot per cell, a few attempts in it (most find no cave below and stop at once), on dry level ground in one biome
            NTPlacedFeatures.register(context, pKey(kind), configured.getOrThrow(cKey(kind)), List.of(
                    NTPlacementFilter.entrance(), CountPlacement.of(4), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID,
                    BiomeFilter.biome(), NTPlacementFilter.site()));
        }
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> b = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> f = context.lookup(Registries.PLACED_FEATURE);
        add(context, f, "earth", b, Biomes.PLAINS, Biomes.MEADOW, Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.DARK_FOREST, Biomes.TAIGA,
                Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_FOREST, Biomes.SAVANNA, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE);
        add(context, f, "sand", b, Biomes.DESERT, Biomes.BADLANDS, Biomes.WOODED_BADLANDS);
        add(context, f, "ice", b, Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.GROVE);
    }

    @SafeVarargs
    private static void add(BootstrapContext<BiomeModifier> context, HolderGetter<PlacedFeature> features, String kind,
                            HolderGetter<Biome> biomes, ResourceKey<Biome>... keys) {
        List<Holder<Biome>> list = new java.util.ArrayList<>();
        for (ResourceKey<Biome> key : keys) {
            list.add(biomes.getOrThrow(key));
        }
        context.register(NTBiomeModifiers.registerKey("zzz_cave_mouth_" + kind), new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(list), HolderSet.direct(features.getOrThrow(pKey(kind))), GenerationStep.Decoration.LOCAL_MODIFICATIONS));
    }
}
