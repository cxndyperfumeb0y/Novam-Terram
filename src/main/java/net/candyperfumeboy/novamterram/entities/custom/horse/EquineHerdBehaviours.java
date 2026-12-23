package net.candyperfumeboy.novamterram.entities.custom.horse;

import net.candyperfumeboy.novamterram.Config;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.entity.animal.horse.Variant;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.List;

/**
 * Wild horses, donkeys and mules (the ones nobody has tamed) live in herds like the wild camels:
 *  - a herd's leader is the adult of the same kind with the lowest UUID within 24 blocks, and the others gather round it;
 *  - when one is hurt by something, the whole herd within 24 blocks bolts away from the attacker for about eight seconds;
 *  - naturally spawned horses get a coat that suits the land: pale and grey in the cold, creamy and chestnut in the heat,
 *    dark in the forests and grey-brown in the hills.
 * Tamed animals, ridden ones and leashed ones are left alone.
 */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class EquineHerdBehaviours {
    private static final String SPOOK_UNTIL = "NTEquineSpookUntil";
    private static final String SPOOK_X = "NTEquineSpookX";
    private static final String SPOOK_Z = "NTEquineSpookZ";
    private static final String COAT_PENDING = "NTEquineCoatPending";
    private static final double HERD_RANGE = 24.0D;

    private static boolean isEquine(Entity e) {
        return e instanceof Horse || e instanceof Donkey || e instanceof Mule;
    }

    private static boolean wild(AbstractHorse horse) {
        return !horse.isTamed() && !horse.isVehicle() && !horse.isLeashed();
    }

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        if (!Config.improved(Config.ENABLE_EQUINE_BEHAVIOURS)) return;
        Entity entity = event.getEntity();
        if (!isEquine(entity) || entity.level().isClientSide) return;
        AbstractHorse horse = (AbstractHorse) entity;
        int t = horse.tickCount;
        long now = horse.level().getGameTime();
        CompoundTag data = horse.getPersistentData();
        if (data.getLong(SPOOK_UNTIL) > now) {
            if (t % 8 == 0) {
                Vec3 from = new Vec3(data.getDouble(SPOOK_X), horse.getY(), data.getDouble(SPOOK_Z));
                Vec3 away = LandRandomPos.getPosAway(horse, 18, 7, from);
                if (away != null) horse.getNavigation().moveTo(away.x, away.y, away.z, 1.5D);
            }
            return;
        }
        if (t % 60 != 0 || horse.isBaby() || !wild(horse) || !horse.getNavigation().isDone()) return;
        List<AbstractHorse> herd = horse.level().getEntitiesOfClass(AbstractHorse.class, horse.getBoundingBox().inflate(HERD_RANGE),
                c -> c != horse && c.getType() == horse.getType() && !c.isBaby() && wild(c));
        if (herd.isEmpty()) return;
        AbstractHorse leader = horse;
        for (AbstractHorse c : herd) {
            if (c.getUUID().compareTo(leader.getUUID()) < 0) leader = c;
        }
        if (leader != horse && horse.distanceToSqr(leader) > 100.0D) {
            horse.getNavigation().moveTo(leader.getX(), leader.getY(), leader.getZ(), 0.9D);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingIncomingDamageEvent event) {
        if (!Config.improved(Config.ENABLE_EQUINE_BEHAVIOURS)) return;
        Entity hurt = event.getEntity();
        if (!isEquine(hurt) || hurt.level().isClientSide) return;
        Entity attacker = event.getSource().getEntity();
        if (attacker == null) return;
        long until = hurt.level().getGameTime() + 160L;
        for (AbstractHorse c : hurt.level().getEntitiesOfClass(AbstractHorse.class, hurt.getBoundingBox().inflate(HERD_RANGE),
                c -> isEquine(c) && c.getType() == hurt.getType() && wild(c))) {
            CompoundTag data = c.getPersistentData();
            data.putLong(SPOOK_UNTIL, until);
            data.putDouble(SPOOK_X, attacker.getX());
            data.putDouble(SPOOK_Z, attacker.getZ());
        }
    }

    // ---- biome coats for naturally spawned horses ----
    // Vanilla picks the colour while it finishes the spawn, which is after this event, so the wish is noted here and
    // carried out when the horse joins the world.
    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (!Config.improved(Config.ENABLE_EQUINE_BEHAVIOURS) || !(event.getEntity() instanceof Horse horse)) return;
        MobSpawnType type = event.getSpawnType();
        if (type == MobSpawnType.NATURAL || type == MobSpawnType.CHUNK_GENERATION) {
            horse.getPersistentData().putBoolean(COAT_PENDING, true);
        }
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof Horse horse)) return;
        CompoundTag data = horse.getPersistentData();
        if (!data.getBoolean(COAT_PENDING)) return;
        data.remove(COAT_PENDING);
        BlockPos pos = horse.blockPosition();
        var biome = event.getLevel().getBiome(pos);
        Variant[] choices;
        if (biome.value().coldEnoughToSnow(pos)) {
            choices = new Variant[]{Variant.WHITE, Variant.WHITE, Variant.GRAY, Variant.GRAY, Variant.GRAY, Variant.BLACK, Variant.DARK_BROWN};
        } else if (biome.value().getBaseTemperature() >= 1.0F) {
            choices = new Variant[]{Variant.CREAMY, Variant.CREAMY, Variant.CREAMY, Variant.CHESTNUT, Variant.CHESTNUT, Variant.CHESTNUT, Variant.BROWN, Variant.BROWN, Variant.WHITE};
        } else if (biome.is(BiomeTags.IS_MOUNTAIN) || biome.is(BiomeTags.IS_HILL)) {
            choices = new Variant[]{Variant.GRAY, Variant.GRAY, Variant.GRAY, Variant.DARK_BROWN, Variant.DARK_BROWN, Variant.DARK_BROWN, Variant.BLACK, Variant.BLACK, Variant.BROWN};
        } else if (biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_TAIGA)) {
            choices = new Variant[]{Variant.DARK_BROWN, Variant.DARK_BROWN, Variant.DARK_BROWN, Variant.BROWN, Variant.BROWN, Variant.BROWN, Variant.BLACK, Variant.BLACK, Variant.CHESTNUT, Variant.CHESTNUT};
        } else {
            return;   // everywhere else the vanilla random colour stays
        }
        horse.setVariant(choices[horse.getRandom().nextInt(choices.length)]);
    }
}
