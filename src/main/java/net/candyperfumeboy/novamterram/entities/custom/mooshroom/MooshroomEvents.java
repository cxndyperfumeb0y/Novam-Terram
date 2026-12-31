package net.candyperfumeboy.novamterram.entities.custom.mooshroom;

import net.candyperfumeboy.novamterram.Config;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** The kinds of mooshroom (see {@link MooshroomKinds}): who gets one, what a calf is, and what shears do. */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class MooshroomEvents {

    /**
     * Mooshrooms that appear on the mushroom islands, and every one from a spawn egg (in any biome), roll a kind: one of the mod's
     * four, or a plain red or brown one. Ones from breeding or commands stay as they are.
     */
    @SubscribeEvent
    public static void onSpawn(FinalizeSpawnEvent event) {
        if (!(event.getEntity() instanceof MushroomCow cow) || !Config.improved(Config.ENABLE_MOOSHROOM_KINDS)) return;
        MobSpawnType type = event.getSpawnType();
        boolean egg = type == MobSpawnType.SPAWN_EGG || type == MobSpawnType.SPAWNER || type == MobSpawnType.MOB_SUMMONED;
        if (!egg) {
            if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION) return;
            BlockPos pos = BlockPos.containing(event.getX(), event.getY(), event.getZ());
            if (!event.getLevel().getBiome(pos).is(Biomes.MUSHROOM_FIELDS)) return;
        }
        int kind = MooshroomKinds.roll(cow.getRandom());
        MooshroomKinds.set(cow, kind);
        if (kind < 0 && cow.getRandom().nextInt(3) == 0) {
            // a plain one: one in three is brown (vanilla only gets them from lightning)
            CompoundTag tag = new CompoundTag();
            cow.addAdditionalSaveData(tag);
            tag.putString("Type", "brown");
            cow.readAdditionalSaveData(tag);
        }
    }

    /** A calf is the kind of one of its parents (a plain parent can pass on its plain coat). */
    @SubscribeEvent
    public static void onBaby(BabyEntitySpawnEvent event) {
        if (!(event.getChild() instanceof MushroomCow child) || !Config.improved(Config.ENABLE_MOOSHROOM_KINDS)) return;
        int a = MooshroomKinds.get(event.getParentA());
        int b = MooshroomKinds.get(event.getParentB());
        if (a < 0 && b < 0) return;
        MooshroomKinds.set(child, child.getRandom().nextBoolean() ? a : b);
    }

    /** Shears on one of the mod's kinds: its own mushrooms, not red or brown ones. */
    @SubscribeEvent
    public static void onShear(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof MushroomCow cow) || !MooshroomKinds.isKind(cow) || cow.isBaby()) return;
        ItemStack held = event.getItemStack();
        if (!(held.getItem() instanceof ShearsItem)) return;
        if (!event.getLevel().isClientSide) {
            MooshroomKinds.shear(cow, SoundSource.PLAYERS);
            held.hurtAndBreak(1, event.getEntity(), LivingEntity.getSlotForHand(event.getHand()));
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        event.setCanceled(true);
    }
}
