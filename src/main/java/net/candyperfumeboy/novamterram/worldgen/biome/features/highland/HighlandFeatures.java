package net.candyperfumeboy.novamterram.worldgen.biome.features.highland;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Scenery for the mountain biomes (Adirondack and Appalachian Highlands). */
public final class HighlandFeatures {
    private HighlandFeatures() {}

    /**
     * A glacial erratic: a huge rounded boulder left behind by ice, half sunk into the ground, mostly granite with
     * stone and mossy patches, and a cap of snow when it is cold. Bigger than a vanilla forest rock.
     */
    public static class Erratic extends Feature<NoneFeatureConfiguration> {
        private final boolean snowy;

        public Erratic(Codec<NoneFeatureConfiguration> codec, boolean snowy) {
            super(codec);
            this.snowy = snowy;
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource random = context.random();
            BlockPos origin = context.origin();

            int groundY = FeatureUtil.groundY(level, origin.getX(), origin.getZ()) - 1;
            BlockPos ground = new BlockPos(origin.getX(), groundY, origin.getZ());
            if (!FeatureUtil.isTerrain(level.getBlockState(ground))) return false;
            if (!level.getFluidState(ground.above()).isEmpty()) return false;

            double rx = 2.5 + random.nextDouble() * 2.5;
            double rz = 2.5 + random.nextDouble() * 2.5;
            double ry = 2.0 + random.nextDouble() * 1.8;
            int cy = groundY + (int) Math.round(ry * 0.35);
            int reachXZ = (int) Math.ceil(Math.max(rx, rz)) + 1;
            int reachY = (int) Math.ceil(ry) + 1;
            double tilt = random.nextDouble() * Math.PI;
            double cos = Math.cos(tilt), sin = Math.sin(tilt);

            int placed = 0;
            for (int dx = -reachXZ; dx <= reachXZ; dx++) {
                for (int dz = -reachXZ; dz <= reachXZ; dz++) {
                    // turn the boulder so they do not all line up along the same axis
                    double ax = (dx * cos + dz * sin) / rx;
                    double az = (-dx * sin + dz * cos) / rz;
                    for (int dy = -reachY; dy <= reachY; dy++) {
                        double ay = dy / ry;
                        // lumpy surface: a little wobble from the position
                        double wobble = 0.14 * Math.sin((origin.getX() + dx) * 1.3 + (origin.getY() + dy) * 0.7)
                                + 0.10 * Math.cos((origin.getZ() + dz) * 1.1 - dy * 0.9);
                        if (ax * ax + ay * ay + az * az + wobble > 1.0) continue;

                        BlockPos pos = new BlockPos(origin.getX() + dx, cy + dy, origin.getZ() + dz);
                        BlockState existing = level.getBlockState(pos);
                        if (!level.isEmptyBlock(pos) && !FeatureUtil.canReplace(existing) && !FeatureUtil.isTerrain(existing)) continue;
                        if (!level.ensureCanWrite(pos)) continue;

                        float pick = random.nextFloat();
                        BlockState block = pick < 0.50F ? Blocks.GRANITE.defaultBlockState()
                                : pick < 0.78F ? Blocks.STONE.defaultBlockState()
                                : pick < 0.90F ? Blocks.ANDESITE.defaultBlockState()
                                : Blocks.MOSSY_COBBLESTONE.defaultBlockState();
                        level.setBlock(pos, block, 2);
                        placed++;

                        // the top of the rock: snow when it is cold, moss and the odd fern when it is not
                        BlockPos above = pos.above();
                        if (level.isEmptyBlock(above) && !insideBoulder(dx, dy + 1, dz, cos, sin, rx, ry, rz)) {
                            if (snowy) {
                                if (random.nextFloat() < 0.7F) level.setBlock(above, Blocks.SNOW.defaultBlockState(), 2);
                            } else if (random.nextFloat() < 0.35F) {
                                level.setBlock(above, Blocks.MOSS_CARPET.defaultBlockState(), 2);
                            }
                        }
                    }
                }
            }
            return placed > 12;
        }

        private static boolean insideBoulder(int dx, int dy, int dz, double cos, double sin, double rx, double ry, double rz) {
            double ax = (dx * cos + dz * sin) / rx;
            double az = (-dx * sin + dz * cos) / rz;
            double ay = dy / ry;
            return ax * ax + ay * ay + az * az <= 1.0;
        }
    }
}
