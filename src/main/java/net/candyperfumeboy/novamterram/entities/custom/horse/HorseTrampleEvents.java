package net.candyperfumeboy.novamterram.entities.custom.horse;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Horses and donkeys wear tracks into the Heath: grass they run over slowly turns to dirt, then coarse dirt, then mud.
 */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class HorseTrampleEvents {

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        if (!(net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_HORSE_TRAMPLING))) return;
        if (!(event.getEntity() instanceof AbstractHorse horse)) return;
        if (!(horse.level() instanceof ServerLevel level)) return;
        if (horse.tickCount % 10 != 0 || !horse.onGround()) return;
        if (horse.getDeltaMovement().horizontalDistanceSqr() < 0.003D) return;   // only when actually moving

        BlockPos below = horse.blockPosition().below();
        if (!level.getBiome(below).is(NTBiomes.HEATH)) return;

        BlockState state = level.getBlockState(below);
        Block block = state.getBlock();
        Block next = null;
        int chance = 4;                                    // roughly one in N visits
        if (block == Blocks.GRASS_BLOCK) {
            next = Blocks.DIRT;
        } else if (block == Blocks.DIRT || block == Blocks.ROOTED_DIRT || block == Blocks.PODZOL) {
            next = Blocks.COARSE_DIRT;
            chance = 6;
        } else if (block == Blocks.COARSE_DIRT) {
            next = Blocks.MUD;
            chance = 8;
        }
        if (next == null || level.random.nextInt(chance) != 0) return;

        level.setBlockAndUpdate(below, next.defaultBlockState());
        // flatten any small plant that was growing on it
        BlockPos above = below.above();
        BlockState plant = level.getBlockState(above);
        if (plant.canBeReplaced() && !plant.isAir() && plant.getFluidState().isEmpty()) {
            level.destroyBlock(above, false);
        }
    }
}
