package net.candyperfumeboy.novamterram.entities.custom.coats;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;

/** Rolls a coat for animals that have none yet; young ones take after a parent. Natural sheep get a wool that suits the biome. */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class MobCoatEvents {

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_MOB_COATS))) return;
        if (event.getLevel().isClientSide || !MobCoats.hasCoats(event.getEntity()) || MobCoats.get(event.getEntity()) != MobCoats.UNSET) return;
        BlockPos pos = event.getEntity().blockPosition();
        MobCoats.set(event.getEntity(), Math.max(0, MobCoats.rollFor(event.getEntity(), event.getLevel().getBiome(pos), pos, event.getEntity().level().random)));
    }

    @SubscribeEvent
    public static void onBaby(BabyEntitySpawnEvent event) {
        if (!(net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_MOB_COATS))) return;
        AgeableMob child = event.getChild();
        if (child == null || !MobCoats.hasCoats(child)) return;
        int a = MobCoats.get(event.getParentA());
        int b = MobCoats.get(event.getParentB());
        if (a < 0 && b < 0) return;
        int pick = a < 0 ? b : b < 0 ? a : (child.getRandom().nextBoolean() ? a : b);
        MobCoats.set(child, pick);
    }

    /** Wild sheep: dark wool in the dark and wet places, grey and brown in the hills, white in the cold. */
    @SubscribeEvent
    public static void onSheep(FinalizeSpawnEvent event) {
        if (!(net.candyperfumeboy.novamterram.Config.improved(net.candyperfumeboy.novamterram.Config.ENABLE_MOB_COATS))) return;
        if (!(event.getEntity() instanceof Sheep sheep)) return;
        MobSpawnType type = event.getSpawnType();
        if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION) return;
        BlockPos pos = BlockPos.containing(event.getX(), event.getY(), event.getZ());
        var biome = event.getLevel().getBiome(pos);
        var random = sheep.getRandom();
        int roll = random.nextInt(100);
        if (biome.value().coldEnoughToSnow(pos)) {
            if (roll < 20) sheep.setColor(DyeColor.LIGHT_GRAY);
        } else if (biome.is(net.minecraft.tags.BiomeTags.IS_MOUNTAIN) || biome.is(net.minecraft.tags.BiomeTags.IS_HILL)) {
            if (roll < 20) sheep.setColor(DyeColor.GRAY);
            else if (roll < 40) sheep.setColor(DyeColor.BROWN);
        } else if (biome.is(net.minecraft.tags.BiomeTags.IS_JUNGLE) || biome.is(Biomes.SWAMP) || biome.is(Biomes.DARK_FOREST)) {
            if (roll < 25) sheep.setColor(DyeColor.BLACK);
            else if (roll < 45) sheep.setColor(DyeColor.BROWN);
        } else if (biome.is(net.minecraft.tags.BiomeTags.IS_SAVANNA) || biome.is(net.minecraft.tags.BiomeTags.IS_BADLANDS) || biome.is(Biomes.DESERT)) {
            if (roll < 30) sheep.setColor(DyeColor.BROWN);
            else if (roll < 40) sheep.setColor(DyeColor.LIGHT_GRAY);
        }
    }
}
