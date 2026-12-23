package net.candyperfumeboy.novamterram.entities;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;

/**
 * The dense jungle-type forests (Rainforest, Karst Jungle) keep the floor dim even at noon, so vanilla's light rule lets
 * zombies, skeletons and the like spawn there in broad daylight. Hostile mobs that would spawn naturally on the surface of these biomes
 * during the day are stopped; caves and the night are unaffected.
 */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class NTDaylightSpawnEvents {
    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL || !(event.getEntity() instanceof Enemy)) return;
        ServerLevelAccessor level = event.getLevel();
        if (!level.getLevel().isDay()) return;
        BlockPos pos = BlockPos.containing(event.getX(), event.getY(), event.getZ());
        if (pos.getY() < level.getLevel().getSeaLevel() - 6) return;   // caves are still dark and dangerous
        var biome = level.getBiome(pos);
        if (biome.is(NTBiomes.RAINFOREST) || biome.is(NTBiomes.KARST_JUNGLE)) {
            event.setSpawnCancelled(true);
        }
    }
}
