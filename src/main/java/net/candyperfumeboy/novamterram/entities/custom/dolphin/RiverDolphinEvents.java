package net.candyperfumeboy.novamterram.entities.custom.dolphin;

import net.candyperfumeboy.novamterram.Config;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.entities.NTAttachments;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;

import java.util.List;

/**
 * The pink river dolphin is not a mob of its own: it is the vanilla dolphin with a flag (see {@link NTAttachments#RIVER_DOLPHIN}).
 * Dolphins that spawn in the river, or in the jungles and mangrove swamps (where the spawn is very rare), are pink; ocean dolphins never are.
 */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class RiverDolphinEvents {
    private static final List<ResourceKey<Biome>> FRESH = List.of(Biomes.RIVER, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE,
            Biomes.MANGROVE_SWAMP, NTBiomes.RAINFOREST, NTBiomes.MONSOON_FOREST, NTBiomes.KARST_JUNGLE);

    @SubscribeEvent
    public static void onSpawn(FinalizeSpawnEvent event) {
        if (!(event.getEntity() instanceof Dolphin dolphin) || dolphin instanceof DolphinCalfEntity) return;
        MobSpawnType type = event.getSpawnType();
        if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION) return;
        BlockPos pos = BlockPos.containing(event.getX(), event.getY(), event.getZ());
        var biome = event.getLevel().getBiome(pos);
        for (ResourceKey<Biome> key : FRESH) {
            if (biome.is(key)) {
                if (!Config.newMob(Config.ENABLE_RIVER_DOLPHIN)) {
                    event.setSpawnCancelled(true);
                    return;
                }
                dolphin.setData(NTAttachments.RIVER_DOLPHIN, true);
                return;
            }
        }
    }
}
