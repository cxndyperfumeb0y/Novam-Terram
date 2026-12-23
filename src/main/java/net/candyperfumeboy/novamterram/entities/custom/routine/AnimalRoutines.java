package net.candyperfumeboy.novamterram.entities.custom.routine;

import net.candyperfumeboy.novamterram.Config;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * The daily rhythm of wild herds, so the countryside is not just standing around:
 * <ul>
 *   <li>when it rains they walk to cover: under trees, overhangs, any roof of rock;</li>
 *   <li>at dusk some of them leave the pasture and walk to the nearest water to drink;</li>
 *   <li>at dawn goats climb to the highest rock they can reach, such as buttes, fins, standing stones and cliffs.</li>
 * </ul>
 * Only the animals that have been left to themselves are affected: leashed, named, tamed and ridden ones are not.
 * Nothing is placed or broken. The whole thing is switched off with {@code mobs.enable_animal_routines}.
 */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class AnimalRoutines {
    private static final int SEARCH = 12;

    private static boolean herdAnimal(Entity e) {
        return e instanceof Cow || e instanceof Sheep || e instanceof Goat || e instanceof Pig
                || e instanceof AbstractHorse || e instanceof Camel;
    }

    private static boolean free(Mob mob) {
        if (mob.isLeashed() || mob.hasCustomName() || mob.isVehicle() || mob.isPassenger() || mob.isInWater()) {
            return false;
        }
        return !(mob instanceof AbstractHorse horse) || !horse.isTamed();
    }

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide || !(entity instanceof Animal animal) || !herdAnimal(entity)) return;
        if (!Config.improved(Config.ENABLE_ANIMAL_ROUTINES)) return;
        // Each animal looks up once every five seconds, at a moment of its own, so a herd never moves as one
        if ((animal.tickCount + animal.getId()) % 100 != 0 || !animal.getNavigation().isDone() || !free(animal)) return;

        Level level = animal.level();
        RandomSource random = animal.getRandom();
        long dayTime = level.getDayTime() % 24000L;
        BlockPos here = animal.blockPosition();

        if (level.isRainingAt(here)) {
            if (!covered(level, here) && random.nextInt(3) != 0) {
                goTo(animal, shelter(level, here, random), 1.1D);
            }
        } else if (dayTime >= 11500L && dayTime < 13500L) {
            if (random.nextInt(2) == 0 && nearestWater(level, here, 4) == null) {
                goTo(animal, nearestWater(level, here, SEARCH + 4), 1.0D);
            }
        } else if (animal instanceof Goat && (dayTime < 1500L || dayTime > 23500L)) {
            if (random.nextInt(5) < 2) {
                goTo(animal, highGround(level, here, random), 1.0D);
            }
        }
    }

    private static void goTo(Mob mob, BlockPos target, double speed) {
        if (target != null) {
            mob.getNavigation().moveTo(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D, speed);
        }
    }

    /** True when something other than open sky is overhead: leaves, a roof, rock. */
    private static boolean covered(Level level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) return true;
        int roof = level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ());
        int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
        return roof > ground + 1 && roof > pos.getY() + 1;
    }

    private static BlockPos shelter(Level level, BlockPos from, RandomSource random) {
        for (int i = 0; i < 12; i++) {
            int x = from.getX() + random.nextInt(2 * SEARCH + 1) - SEARCH;
            int z = from.getZ() + random.nextInt(2 * SEARCH + 1) - SEARCH;
            BlockPos probe = new BlockPos(x, from.getY(), z);
            if (!level.hasChunkAt(probe)) continue;
            int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos stand = new BlockPos(x, ground, z);
            if (covered(level, stand) && level.getFluidState(stand.below()).isEmpty()
                    && Math.abs(ground - from.getY()) <= 6) {
                return stand;
            }
        }
        return null;
    }

    /** The nearest bank where an animal can stand beside open water, or null. */
    private static BlockPos nearestWater(Level level, BlockPos from, int range) {
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        RandomSource random = level.getRandom();
        for (int i = 0; i < 40; i++) {
            int x = from.getX() + random.nextInt(2 * range + 1) - range;
            int z = from.getZ() + random.nextInt(2 * range + 1) - range;
            if (!level.hasChunkAt(new BlockPos(x, from.getY(), z))) continue;
            int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos water = new BlockPos(x, surface - 1, z);
            if (!level.getFluidState(water).is(FluidTags.WATER) || Math.abs(surface - from.getY()) > 6) continue;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos bank = water.relative(d).above();
                BlockState air = level.getBlockState(bank);
                BlockState floor = level.getBlockState(bank.below());
                if (air.isAir() && floor.isSolid() && level.getFluidState(bank.below()).isEmpty()) {
                    double dist = bank.distSqr(from);
                    if (dist < bestDist) {
                        bestDist = dist;
                        best = bank;
                    }
                    break;
                }
            }
        }
        return best;
    }

    /** The highest solid stone-like spot in reach that is a decent climb above where the goat stands. */
    private static BlockPos highGround(Level level, BlockPos from, RandomSource random) {
        BlockPos best = null;
        for (int i = 0; i < 16; i++) {
            int x = from.getX() + random.nextInt(2 * SEARCH + 1) - SEARCH;
            int z = from.getZ() + random.nextInt(2 * SEARCH + 1) - SEARCH;
            if (!level.hasChunkAt(new BlockPos(x, from.getY(), z))) continue;
            int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (ground < from.getY() + 3 || ground > from.getY() + 16) continue;
            BlockPos stand = new BlockPos(x, ground, z);
            BlockState floor = level.getBlockState(stand.below());
            boolean rocky = floor.is(BlockTags.BASE_STONE_OVERWORLD) || floor.is(BlockTags.TERRACOTTA)
                    || floor.is(BlockTags.SAND) || floor.is(BlockTags.DIRT);
            if (rocky && (best == null || ground > best.getY())) {
                best = stand;
            }
        }
        return best;
    }
}
