package net.candyperfumeboy.novamterram.entities;

import net.candyperfumeboy.novamterram.Config;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.entities.custom.bears.BrownBearEntity;
import net.candyperfumeboy.novamterram.entities.custom.seal.SealEntity;
import net.candyperfumeboy.novamterram.entities.custom.bears.SpectacledBearEntity;
import net.candyperfumeboy.novamterram.entities.custom.faun.FaunEntity;
import net.candyperfumeboy.novamterram.entities.custom.foxes.DesertFoxEntity;
import net.candyperfumeboy.novamterram.entities.custom.foxes.SilverFoxEntity;
import net.candyperfumeboy.novamterram.entities.custom.hyena.HyenaEntity;
import net.candyperfumeboy.novamterram.entities.custom.songbird.SongbirdEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

import java.util.function.Predicate;

public class NTEntityEvents {

    @EventBusSubscriber(modid = NovamTerram.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
    public static class ModBusEvents {

        @SubscribeEvent
        public static void registerAttributes(EntityAttributeCreationEvent event) {
            // The foxes have their own attributes (speed boost)
            event.put(NTEntities.SILVER_FOX.get(), SilverFoxEntity.createSilverFoxAttributes().build());
            event.put(NTEntities.DESERT_FOX.get(), DesertFoxEntity.createDesertFoxAttributes().build());
            event.put(NTEntities.HYENA.get(), HyenaEntity.createAttributes().build());
            event.put(NTEntities.FAUN.get(), FaunEntity.createAttributes().build());
            event.put(NTEntities.SONGBIRD.get(), SongbirdEntity.createAttributes().build());
            event.put(NTEntities.SPECTACLED_BEAR.get(), SpectacledBearEntity.createAttributes().build());
            event.put(NTEntities.SUN_BEAR.get(), net.candyperfumeboy.novamterram.entities.custom.bears.SunBearEntity.createAttributes().build());
            event.put(NTEntities.BROWN_BEAR.get(), BrownBearEntity.createAttributes().build());
            event.put(NTEntities.SEAL.get(), SealEntity.createAttributes().build());
        }

        // Which ground each mob can naturally spawn on. All of them also need daylight-level light,
        // and the game already checks there is enough empty space (ON_GROUND).
        @SubscribeEvent
        public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
            spawnOn(event, NTEntities.HYENA.get(), Config.ENABLE_HYENA, ground ->
                    ground.is(BlockTags.ANIMALS_SPAWNABLE_ON) || ground.is(Blocks.COARSE_DIRT));

            spawnOn(event, NTEntities.SILVER_FOX.get(), Config.ENABLE_SILVER_FOX, ground ->
                    isForestFloor(ground) || ground.is(BlockTags.FOXES_SPAWNABLE_ON));

            spawnOn(event, NTEntities.DESERT_FOX.get(), Config.ENABLE_DESERT_FOX, ground ->
                    ground.is(BlockTags.SAND) || ground.is(BlockTags.ANIMALS_SPAWNABLE_ON));

            spawnOn(event, NTEntities.FAUN.get(), Config.ENABLE_FAUN, ModBusEvents::isForestFloor);

            // Leaves only allow ocelots and parrots to spawn on them, so songbirds start on the
            // ground and fly up into the trees
            spawnOn(event, NTEntities.SONGBIRD.get(), Config.ENABLE_SONGBIRD, ModBusEvents::isForestFloor);

            // Vanilla camels and bees are in our biome spawn lists but have no placement of their own, which NeoForge
            // logs as an error. These give them the same rules they would normally have.
            spawnOn(event, EntityType.CAMEL, Config.ENABLE_WILD_CAMELS, ground -> ground.is(BlockTags.SAND) || ground.is(BlockTags.ANIMALS_SPAWNABLE_ON));
            event.register(EntityType.BEE, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING,
                    (entityType, level, spawnType, pos, random) -> true,
                    RegisterSpawnPlacementsEvent.Operation.REPLACE);

            // Wild cats live outside the jungle too, so ocelots may stand on more than grass and leaves (switch: mobs.enable_wild_cats)
            event.register(EntityType.OCELOT, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (entityType, level, spawnType, pos, random) -> {
                        if (!Config.ENABLE_WILD_CATS.get()) {
                            return net.minecraft.world.entity.animal.Ocelot.checkOcelotSpawnRules(entityType, level, spawnType, pos, random);
                        }
                        BlockState ground = level.getBlockState(pos.below());
                        boolean fine = ground.is(BlockTags.ANIMALS_SPAWNABLE_ON) || ground.is(BlockTags.LEAVES) || ground.is(BlockTags.SAND)
                                || ground.is(BlockTags.TERRACOTTA) || ground.is(Blocks.PODZOL) || ground.is(Blocks.COARSE_DIRT)
                                || ground.is(Blocks.SNOW_BLOCK) || ground.is(Blocks.STONE) || ground.is(Blocks.GRAVEL);
                        return fine && random.nextInt(3) != 0 && pos.getY() >= level.getSeaLevel();
                    },
                    RegisterSpawnPlacementsEvent.Operation.REPLACE);

            spawnOn(event, NTEntities.SPECTACLED_BEAR.get(), Config.ENABLE_SPECTACLED_BEAR, ground ->
                    ground.is(BlockTags.ANIMALS_SPAWNABLE_ON) || ground.is(Blocks.STONE)
                            || ground.is(Blocks.ANDESITE) || ground.is(Blocks.TUFF));

            // Sun bears live on the dim jungle floor, so there is no light requirement
            event.register(NTEntities.SUN_BEAR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (entityType, level, spawnType, pos, random) -> {
                        BlockState ground = level.getBlockState(pos.below());
                        return Config.ENABLE_SUN_BEAR.get() && (ground.is(BlockTags.ANIMALS_SPAWNABLE_ON) || ground.is(Blocks.PODZOL)
                                || ground.is(Blocks.MUD) || ground.is(Blocks.MOSS_BLOCK) || ground.is(Blocks.COARSE_DIRT));
                    },
                    RegisterSpawnPlacementsEvent.Operation.REPLACE);

            spawnOn(event, NTEntities.BROWN_BEAR.get(), Config.ENABLE_BROWN_BEAR, ModBusEvents::isForestFloor);

            // Seals haul out on shores: sand, gravel, snow, ice or rock with water close by
            event.register(NTEntities.SEAL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (entityType, level, spawnType, pos, random) -> {
                        if (!Config.ENABLE_SEAL.get()) return false;
                        BlockState ground = level.getBlockState(pos.below());
                        boolean shore = ground.is(BlockTags.SAND) || ground.is(BlockTags.SNOW) || ground.is(BlockTags.ICE)
                                || ground.is(Blocks.GRAVEL) || ground.is(Blocks.STONE) || ground.is(Blocks.COBBLESTONE)
                                || ground.is(Blocks.PACKED_ICE) || ground.is(BlockTags.ANIMALS_SPAWNABLE_ON);
                        if (!shore) return false;
                        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-5, -2, -5), pos.offset(5, 0, 5))) {
                            if (level.getFluidState(near).is(net.minecraft.tags.FluidTags.WATER)) return true;
                        }
                        return false;
                    },
                    RegisterSpawnPlacementsEvent.Operation.REPLACE);
        }

        /** Grass and the other ground blocks found in forests, including the Novam Terram ones. */
        private static boolean isForestFloor(BlockState ground) {
            return ground.is(BlockTags.ANIMALS_SPAWNABLE_ON)
                    || ground.is(Blocks.PODZOL)
                    || ground.is(Blocks.COARSE_DIRT)
                    || ground.is(NTBlocks.BLUE_PODZOL.get())
                    || ground.is(NTBlocks.SAFFRON_MOSS.get());
        }

        private static <T extends Entity> void spawnOn(RegisterSpawnPlacementsEvent event, EntityType<T> type,
                                                       Predicate<BlockState> validGround) {
            event.register(
                    type,
                    SpawnPlacementTypes.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (entityType, level, spawnType, pos, random) ->
                            validGround.test(level.getBlockState(pos.below())) && level.getRawBrightness(pos, 0) > 8,
                    RegisterSpawnPlacementsEvent.Operation.REPLACE
            );
        }

        private static <T extends Entity> void spawnOn(RegisterSpawnPlacementsEvent event, EntityType<T> type,
                                                       net.neoforged.neoforge.common.ModConfigSpec.BooleanValue enabled,
                                                       Predicate<BlockState> validGround) {
            event.register(
                    type,
                    SpawnPlacementTypes.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (entityType, level, spawnType, pos, random) ->
                            enabled.get() && validGround.test(level.getBlockState(pos.below())) && level.getRawBrightness(pos, 0) > 8,
                    RegisterSpawnPlacementsEvent.Operation.REPLACE
            );
        }
    }
}
