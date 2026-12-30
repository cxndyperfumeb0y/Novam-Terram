package net.candyperfumeboy.novamterram.worldgen.biome.features.cypressfen;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.candyperfumeboy.novamterram.worldgen.biome.features.swamp.WetlandKit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;

/** Ground shapes of the Cypress Fen (the cypress trees themselves are BayouCypress). */
public final class CypressFenFeatures {

    /** The fen's own pools and owl nests (the shapes are WetlandKit's; the names are the fen's). */
    public static final ResourceKey<PlacedFeature> FEN_POOLS = NTPlacedFeatures.registerKey("fen_pools");
    public static final ResourceKey<PlacedFeature> FEN_NESTS = NTPlacedFeatures.registerKey("fen_owl_nests");
    private static final ResourceKey<BiomeModifier> ADD_NESTS = NTBiomeModifiers.registerKey("owl_nests_fen");
    private static final ResourceKey<BiomeModifier> ADD_POOLS = NTBiomeModifiers.registerKey("fen_pools");

    public static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        NTPlacedFeatures.gate("terrain");
        WetlandKit.registerNest(context, c, FEN_NESTS, 14);
        NTPlacedFeatures.register(context, FEN_POOLS, c.getOrThrow(WetlandKit.SWAMP_POOL),
                List.of(CountPlacement.of(1), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));
        NTPlacedFeatures.gate(null);
    }

    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        HolderSet<Biome> fen = HolderSet.direct(biomes.getOrThrow(NTBiomes.CYPRESS_FEN));
        context.register(ADD_NESTS, new BiomeModifiers.AddFeaturesBiomeModifier(fen,
                HolderSet.direct(features.getOrThrow(FEN_NESTS)), GenerationStep.Decoration.TOP_LAYER_MODIFICATION));
        context.register(ADD_POOLS, new BiomeModifiers.AddFeaturesBiomeModifier(fen,
                HolderSet.direct(features.getOrThrow(FEN_POOLS)), GenerationStep.Decoration.LAKES));
    }
    private CypressFenFeatures() {}

    /**
     * A rotting log lying on the bed of the fen, half under the water. It follows the bed and rests on it along its
     * whole length (it never hangs over deeper water), and it is skipped where the bed is too uneven to hold it.
     */
    public static class SunkenLog extends Feature<NoneFeatureConfiguration> {
        public SunkenLog(Codec<NoneFeatureConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            Direction dir = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
            int length = 3 + random.nextInt(4);

            // Work out where every block of the log would sit before placing any of it
            List<BlockPos> cells = new ArrayList<>();
            int lastY = Integer.MIN_VALUE;
            for (int i = 0; i < length; i++) {
                int x = context.origin().getX() + dir.getStepX() * i;
                int z = context.origin().getZ() + dir.getStepZ() * i;
                int y = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);   // the first free block above the bed
                BlockPos pos = new BlockPos(x, y, z);
                boolean bedOk = level.getBlockState(pos.below()).is(BlockTags.DIRT);
                BlockState here = level.getBlockState(pos);
                boolean roomOk = here.isAir() || here.is(Blocks.WATER) || here.canBeReplaced();
                boolean levelOk = lastY == Integer.MIN_VALUE || Math.abs(y - lastY) <= 1;
                if (!bedOk || !roomOk || !levelOk) {
                    break;
                }
                cells.add(pos);
                lastY = y;
            }
            if (cells.size() < 3) {
                return false;
            }
            // the bayou's sunken logs are cypress; the Mirror Mire keeps its stripped oak
            boolean bayou = level.getBiome(context.origin()).is(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.CYPRESS_FEN);
            BlockState log = (bayou ? net.candyperfumeboy.novamterram.block.NTBlocks.CYPRESS.strippedLog.get() : Blocks.STRIPPED_OAK_LOG)
                    .defaultBlockState().setValue(RotatedPillarBlock.AXIS, dir.getAxis());
            for (BlockPos pos : cells) {
                level.setBlock(pos, log, 2);
                BlockPos above = pos.above();
                if (level.getBlockState(above).isAir()) {
                    float roll = random.nextFloat();
                    if (roll < 0.35F) {
                        level.setBlock(above, Blocks.MOSS_CARPET.defaultBlockState(), 2);
                    } else if (roll < 0.45F) {
                        level.setBlock(above, Blocks.BROWN_MUSHROOM.defaultBlockState(), 2);
                    }
                }
            }
            return true;
        }
    }
}
