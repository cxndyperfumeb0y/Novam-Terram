package net.candyperfumeboy.novamterram.worldgen.biome.features;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * Long, rolling ridges of amber sand across Amber Sands. Dunes come in fields with wide flat
 * stretches between them, and those flat stretches are where oases and formations fit best.
 * The shape comes from world-position noise, so it lines up across chunk borders.
 */
public class AmberDunes extends Feature<NoneFeatureConfiguration> {
    // ---- Numbers you can play with ----
    private static final double RIDGE_SPACING = 42;   // distance between dune crests (bigger = wider dunes)
    private static final double RIDGE_LENGTH = 110;   // how far a crest runs before it fades (bigger = longer dunes)
    private static final double FIELD_SIZE = 150;     // size of the dune fields and the flats between them
    private static final double FIELD_CUTOFF = -0.2;  // raise for more flats (and room for oases), lower for more dunes
    private static final int MAX_HEIGHT = 7;          // tallest dune, in blocks
    private static final double ANGLE = 0.45;         // direction the dunes run, in radians

    private record Noises(long seed, SimplexNoise ridges, SimplexNoise fields) {}
    private static volatile Noises cache;

    private static Noises noises(long seed) {
        Noises n = cache;
        if (n == null || n.seed != seed) {
            n = new Noises(seed, new SimplexNoise(RandomSource.create(seed + 808)),
                    new SimplexNoise(RandomSource.create(seed + 909)));
            cache = n;
        }
        return n;
    }

    public AmberDunes(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    /** How tall the dune is at this spot (0 = flat ground). */
    public static int duneHeight(long seed, int x, int z) {
        Noises n = noises(seed);
        double field = n.fields.getValue(x / FIELD_SIZE, z / FIELD_SIZE);
        double strength = smooth((field - FIELD_CUTOFF) / 0.4);
        if (strength <= 0) {
            return 0;
        }
        double across = x * Math.cos(ANGLE) + z * Math.sin(ANGLE);
        double along = -x * Math.sin(ANGLE) + z * Math.cos(ANGLE);
        double crest = 1.0 - Math.abs(n.ridges.getValue(across / RIDGE_SPACING, along / RIDGE_LENGTH));
        return (int) Math.round(strength * Math.pow(Math.max(crest, 0.0), 1.8) * MAX_HEIGHT);
    }

    private static double smooth(double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        return t * t * (3 - 2 * t);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos corner = context.origin();
        long seed = level.getSeed();
        BlockState sand = NTBlocks.AMBER_SAND.get().defaultBlockState();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        // Biomes are stored in 4x4 blocks, so ask once per 4x4 square. 0 = not asked yet, 1 = Amber Sands, 2 = other.
        byte[] inAmber = new byte[16];
        boolean placed = false;
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = corner.getX() + dx;
                int z = corner.getZ() + dz;
                int height = duneHeight(seed, x, z);
                if (height <= 0) {
                    continue;
                }
                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                pos.set(x, top - 1, z);
                // Only on sand (not rock, water or trees), and only inside Amber Sands
                if (!level.getBlockState(pos).is(BlockTags.SAND)) {
                    continue;
                }
                int square = (dx >> 2) * 4 + (dz >> 2);
                if (inAmber[square] == 0) {
                    inAmber[square] = (byte) (level.getBiome(pos).is(NTBiomes.AMBER_SANDS) ? 1 : 2);
                }
                if (inAmber[square] != 1) {
                    continue;
                }
                for (int i = 0; i < height; i++) {
                    pos.set(x, top + i, z);
                    if (!level.isEmptyBlock(pos)) {
                        break;
                    }
                    level.setBlock(pos, sand, 2);
                    placed = true;
                }
            }
        }
        return placed;
    }
}
