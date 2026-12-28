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
import net.candyperfumeboy.novamterram.block.custom.CarvableGourdBlock;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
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

    @EventBusSubscriber(modid = NovamTerram.MOD_ID)
    public static class ModBusEvents {

        /** Dispensers with shears carve our gourds and take a mod pumpkin or squash off snow golems; everything else stays vanilla. */
        @SubscribeEvent
        public static void onCommonSetup(FMLCommonSetupEvent event) {
            event.enqueueWork(() -> {
                DispenseItemBehavior vanilla = DispenserBlock.DISPENSER_REGISTRY.get(Items.SHEARS);
                DispenserBlock.registerBehavior(Items.SHEARS, (source, stack) -> {
                    if (Config.ENABLE_DISPENSER_SHEARS.get() && GameBusEvents.dispenseShears(source, stack)) {
                        return stack;
                    }
                    return vanilla != null ? vanilla.dispense(source, stack) : stack;
                });
            });
        }

        @SubscribeEvent
        public static void registerAttributes(EntityAttributeCreationEvent event) {
            // The foxes have their own attributes (speed boost)
            event.put(NTEntities.SILVER_FOX.get(), SilverFoxEntity.createSilverFoxAttributes().build());
            event.put(NTEntities.DESERT_FOX.get(), DesertFoxEntity.createDesertFoxAttributes().build());
            event.put(NTEntities.HYENA.get(), HyenaEntity.createAttributes().build());
            event.put(NTEntities.FAUN.get(), FaunEntity.createAttributes().build());
            event.put(NTEntities.SONGBIRD.get(), SongbirdEntity.createAttributes().build());
            event.put(NTEntities.OWL.get(), net.candyperfumeboy.novamterram.entities.custom.owl.OwlEntity.createAttributes().build());
            event.put(NTEntities.SPECTACLED_BEAR.get(), SpectacledBearEntity.createAttributes().build());
            event.put(NTEntities.SUN_BEAR.get(), net.candyperfumeboy.novamterram.entities.custom.bears.SunBearEntity.createAttributes().build());
            event.put(NTEntities.BROWN_BEAR.get(), BrownBearEntity.createAttributes().build());
            event.put(NTEntities.SEAL.get(), SealEntity.createAttributes().build());
            event.put(NTEntities.DAPPLED_MOOSHROOM.get(), net.minecraft.world.entity.animal.Cow.createAttributes().build());
            event.put(NTEntities.RIVER_DOLPHIN.get(), net.minecraft.world.entity.animal.Dolphin.createAttributes().build());
            event.put(NTEntities.DOLPHIN_CALF.get(), net.minecraft.world.entity.animal.Dolphin.createAttributes().build());
            for (net.candyperfumeboy.novamterram.entities.custom.fish.NTFish.Species fish : net.candyperfumeboy.novamterram.entities.custom.fish.NTFish.ALL) {
                event.put(fish.type.get(), net.candyperfumeboy.novamterram.entities.custom.fish.NTFishEntity.createAttributes(fish.health).build());
            }
        }

        // Which ground each mob can naturally spawn on. All of them also need daylight-level light,
        // and the game already checks there is enough empty space (ON_GROUND).
        @SubscribeEvent
        public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
            spawnOn(event, NTEntities.HYENA.get(), () -> Config.newMob(Config.ENABLE_HYENA), ground ->
                    ground.is(BlockTags.ANIMALS_SPAWNABLE_ON) || ground.is(Blocks.COARSE_DIRT));

            spawnOn(event, NTEntities.SILVER_FOX.get(), () -> Config.newMob(Config.ENABLE_SILVER_FOX), ground ->
                    isForestFloor(ground) || ground.is(BlockTags.FOXES_SPAWNABLE_ON));

            spawnOn(event, NTEntities.DESERT_FOX.get(), () -> Config.newMob(Config.ENABLE_DESERT_FOX), ground ->
                    ground.is(BlockTags.SAND) || ground.is(BlockTags.ANIMALS_SPAWNABLE_ON));

            spawnOn(event, NTEntities.FAUN.get(), () -> Config.newMob(Config.ENABLE_FAUN), ModBusEvents::isForestFloor);

            // Leaves only allow ocelots and parrots to spawn on them, so songbirds start on the
            // ground and fly up into the trees
            spawnOn(event, NTEntities.SONGBIRD.get(), () -> Config.newMob(Config.ENABLE_SONGBIRD), ModBusEvents::isForestFloor);

            // Owls spawn after dark as well as by day, on the ground, in the canopy or on mud, so they use their own rule
            event.register(NTEntities.OWL.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING,
                    (entityType, level, spawnType, pos, random) -> {
                        if (!Config.newMob(Config.ENABLE_OWL)) return false;
                        BlockState ground = level.getBlockState(pos.below());
                        return ground.is(BlockTags.ANIMALS_SPAWNABLE_ON) || ground.is(BlockTags.LEAVES) || ground.is(BlockTags.LOGS)
                                || ground.is(Blocks.MUD) || ground.is(Blocks.MOSS_BLOCK);
                    },
                    RegisterSpawnPlacementsEvent.Operation.REPLACE);

            // Vanilla camels and bees are in our biome spawn lists but have no placement of their own, which NeoForge
            // logs as an error. These give them the same rules they would normally have.
            spawnOn(event, EntityType.CAMEL, () -> Config.improved(Config.ENABLE_WILD_CAMELS), ground -> ground.is(BlockTags.SAND) || ground.is(BlockTags.ANIMALS_SPAWNABLE_ON));
            event.register(EntityType.BEE, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING,
                    (entityType, level, spawnType, pos, random) -> true,
                    RegisterSpawnPlacementsEvent.Operation.REPLACE);

            // Wild cats live outside the jungle too, so ocelots may stand on more than grass and leaves (switch: mobs.enable_wild_cats)
            event.register(EntityType.OCELOT, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (entityType, level, spawnType, pos, random) -> {
                        if (!Config.improved(Config.ENABLE_WILD_CATS)) {
                            return net.minecraft.world.entity.animal.Ocelot.checkOcelotSpawnRules(entityType, level, spawnType, pos, random);
                        }
                        BlockState ground = level.getBlockState(pos.below());
                        boolean fine = ground.is(BlockTags.ANIMALS_SPAWNABLE_ON) || ground.is(BlockTags.LEAVES) || ground.is(BlockTags.SAND)
                                || ground.is(BlockTags.TERRACOTTA) || ground.is(Blocks.PODZOL) || ground.is(Blocks.COARSE_DIRT)
                                || ground.is(Blocks.SNOW_BLOCK) || ground.is(Blocks.STONE) || ground.is(Blocks.GRAVEL);
                        return fine && random.nextInt(3) != 0 && pos.getY() >= seaLevel(level);
                    },
                    RegisterSpawnPlacementsEvent.Operation.REPLACE);

            spawnOn(event, NTEntities.SPECTACLED_BEAR.get(), () -> Config.newMob(Config.ENABLE_SPECTACLED_BEAR), ground ->
                    ground.is(BlockTags.ANIMALS_SPAWNABLE_ON) || ground.is(Blocks.STONE)
                            || ground.is(Blocks.ANDESITE) || ground.is(Blocks.TUFF));

            // Sun bears live on the dim jungle floor, so there is no light requirement
            event.register(NTEntities.SUN_BEAR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (entityType, level, spawnType, pos, random) -> {
                        BlockState ground = level.getBlockState(pos.below());
                        return Config.newMob(Config.ENABLE_SUN_BEAR) && (ground.is(BlockTags.ANIMALS_SPAWNABLE_ON) || ground.is(Blocks.PODZOL)
                                || ground.is(Blocks.MUD) || ground.is(Blocks.MOSS_BLOCK) || ground.is(Blocks.COARSE_DIRT));
                    },
                    RegisterSpawnPlacementsEvent.Operation.REPLACE);

            spawnOn(event, NTEntities.BROWN_BEAR.get(), () -> Config.newMob(Config.ENABLE_BROWN_BEAR), ModBusEvents::isForestFloor);

            // Dappled mooshrooms graze on mycelium (any light: they are as happy in the mushroom caves)
            event.register(NTEntities.DAPPLED_MOOSHROOM.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (entityType, level, spawnType, pos, random) -> Config.newMob(Config.ENABLE_DAPPLED_MOOSHROOM)
                            && level.getBlockState(pos.below()).is(Blocks.MYCELIUM),
                    RegisterSpawnPlacementsEvent.Operation.REPLACE);

            // Seals haul out on shores: sand, gravel, snow, ice or rock with water close by
            event.register(NTEntities.SEAL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (entityType, level, spawnType, pos, random) -> {
                        if (!Config.newMob(Config.ENABLE_SEAL)) return false;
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
            // Pink river dolphins: deep fresh water in the jungles and rainforests (three blocks of water, any height)
            event.register(NTEntities.RIVER_DOLPHIN.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                    (entityType, level, spawnType, pos, random) -> Config.newMob(Config.ENABLE_RIVER_DOLPHIN)
                            && level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER)
                            && level.getBlockState(pos.above()).is(Blocks.WATER)
                            && level.getBlockState(pos.above(2)).is(Blocks.WATER)
                            && (level.getBiome(pos).is(net.minecraft.tags.BiomeTags.IS_JUNGLE)
                            || level.getBiome(pos).is(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.RAINFOREST)
                            || level.getBiome(pos).is(net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes.KARST_JUNGLE)),
                    RegisterSpawnPlacementsEvent.Operation.REPLACE);

            // Fish: freshwater ones live in rivers and in ponds and lakes at any height, sea ones only in the ocean
            // the table of extra fish: where each lives is set by its biome spawns (NTFish), here only the water is checked
            for (net.candyperfumeboy.novamterram.entities.custom.fish.NTFish.Species fish : net.candyperfumeboy.novamterram.entities.custom.fish.NTFish.ALL) {
                fishSpawn(event, fish.type.get(), (level, pos) -> true);
            }
        }

        private static boolean freshwater(net.minecraft.world.level.LevelAccessor level, BlockPos pos) {
            return !level.getBiome(pos).is(net.minecraft.tags.BiomeTags.IS_OCEAN);
        }

        /** Fish need two blocks of water (so they are not stranded in a puddle); unlike vanilla fish they are not tied to sea level, because our ponds and lakes sit higher. */
        private static void fishSpawn(RegisterSpawnPlacementsEvent event,
                                      EntityType<net.candyperfumeboy.novamterram.entities.custom.fish.NTFishEntity> type,
                                      java.util.function.BiPredicate<net.minecraft.world.level.LevelAccessor, BlockPos> biomeRule) {
            event.register(type, SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                    (entityType, level, spawnType, pos, random) -> Config.newMob(Config.ENABLE_NEW_FISH)
                            && level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER)
                            && level.getBlockState(pos.above()).is(Blocks.WATER)
                            && pos.getY() > seaLevel(level) - 45
                            && biomeRule.test(level, pos),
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
                                                       java.util.function.BooleanSupplier enabled,
                                                       Predicate<BlockState> validGround) {
            event.register(
                    type,
                    SpawnPlacementTypes.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (entityType, level, spawnType, pos, random) ->
                            enabled.getAsBoolean() && validGround.test(level.getBlockState(pos.below())) && level.getRawBrightness(pos, 0) > 8,
                    RegisterSpawnPlacementsEvent.Operation.REPLACE
            );
        }
    }

    /** Game-bus events: daylight spawns in the dense jungles, and shears on a snow golem's gourd head. */
    @EventBusSubscriber(modid = NovamTerram.MOD_ID)
    public static class GameBusEvents {

        /**
         * The dense jungle-type forests (Rainforest, Karst Jungle) keep the floor dim even at noon, so vanilla's light rule lets
         * zombies, skeletons and the like spawn there in broad daylight. Hostile mobs that would spawn naturally on the surface of
         * these biomes during the day are stopped; caves and the night are unaffected.
         */
        @SubscribeEvent
        public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
            if (event.getSpawnType() != MobSpawnType.NATURAL || !(event.getEntity() instanceof Enemy)) return;
            ServerLevelAccessor level = event.getLevel();
            if (!level.getLevel().isDay()) return;
            BlockPos pos = BlockPos.containing(event.getX(), event.getY(), event.getZ());
            if (pos.getY() < seaLevel(level) - 6) return;   // caves are still dark and dangerous
            var biome = level.getBiome(pos);
            if (biome.is(NTBiomes.RAINFOREST) || biome.is(NTBiomes.KARST_JUNGLE)) {
                event.setSpawnCancelled(true);
            }
        }

        /** Shears take a pumpkin or squash off a snow golem that wears one of this mod's. */
        @SubscribeEvent
        public static void onInteract(PlayerInteractEvent.EntityInteract event) {
            if (event.getHand() != InteractionHand.MAIN_HAND) return;
            ItemStack held = event.getItemStack();
            if (event.getTarget() instanceof SnowGolem snow && held.is(Items.SHEARS) && snow.hasData(NTAttachments.GOURD_HEAD.get())) {
                event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
                event.setCanceled(true);
                if (!event.getLevel().isClientSide) {
                    removeGourd(snow);
                    held.hurtAndBreak(1, event.getEntity(), LivingEntity.getSlotForHand(InteractionHand.MAIN_HAND));
                }
            }
        }

        /** A snow golem that dies drops the pumpkin or squash it wore. */
        @SubscribeEvent
        public static void onDrops(LivingDropsEvent event) {
            var entity = event.getEntity();
            if (entity.level().isClientSide) return;
            if (entity instanceof SnowGolem snow && snow.hasData(NTAttachments.GOURD_HEAD.get())) {
                event.getDrops().add(new ItemEntity(snow.level(), snow.getX(), snow.getY() + 1.0, snow.getZ(), new ItemStack(gourdOf(snow))));
            }
        }

        /** Takes a mod pumpkin or squash off a snow golem's head (it drops as an item). */
        static void removeGourd(SnowGolem snow) {
            Block head = gourdOf(snow);
            snow.removeData(NTAttachments.GOURD_HEAD.get());
            snow.spawnAtLocation(new ItemStack(head));
            snow.level().playSound(null, snow.blockPosition(), SoundEvents.SNOW_GOLEM_SHEAR, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }

        private static Block gourdOf(SnowGolem snow) {
            return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, snow.getData(NTAttachments.GOURD_HEAD.get())));
        }

        /** Shears in a dispenser: carve the gourd in front, or take the gourd off a snow golem there. */
        static boolean dispenseShears(BlockSource source, ItemStack shears) {
            ServerLevel level = source.level();
            Direction facing = source.state().getValue(DispenserBlock.FACING);
            BlockPos front = source.pos().relative(facing);
            boolean done = false;
            if (level.getBlockState(front).getBlock() instanceof CarvableGourdBlock gourd) {
                Direction face = facing.getAxis() == Direction.Axis.Y ? Direction.NORTH : facing.getOpposite();
                gourd.carve(level, front, face);
                done = true;
            } else {
                for (SnowGolem snow : level.getEntitiesOfClass(SnowGolem.class, new AABB(front), g -> g.hasData(NTAttachments.GOURD_HEAD.get()))) {
                    removeGourd(snow);
                    done = true;
                    break;
                }
            }
            if (done) {
                shears.hurtAndBreak(1, level, null, item -> { });   // a broken pair removes itself from the stack
            }
            return done;
        }
    }

    /** The world's sea level, from the chunk generator (the level's own getSeaLevel is deprecated). */
    private static int seaLevel(net.minecraft.world.level.ServerLevelAccessor level) {
        return level.getLevel().getChunkSource().getGenerator().getSeaLevel();
    }
}
