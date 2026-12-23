package net.candyperfumeboy.novamterram.entities.custom.camel;

import net.candyperfumeboy.novamterram.Config;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.List;

/**
 * Wild camels live in herds:
 *  - the herd has a leader (the adult with the lowest UUID within 24 blocks) and the others drift back to it when they stray;
 *  - when a camel is hurt by something, every wild camel within 24 blocks bolts away from the attacker for about eight seconds;
 *  - in hot biomes the herd beds down around midday and stands again at the end of the heat, when something comes close or
 *    when one is hurt;
 *  - they drop a little leather, which vanilla camels do not.
 * Saddled, ridden or leashed camels are left alone. The coats and markings are drawn in the client layers.
 */
@EventBusSubscriber(modid = NovamTerram.MOD_ID)
public class CamelBehaviours {
    private static final String SPOOK_UNTIL = "NTCamelSpookUntil";
    private static final String SPOOK_X = "NTCamelSpookX";
    private static final String SPOOK_Z = "NTCamelSpookZ";
    private static final String REST_UNTIL = "NTCamelRestUntil";
    private static final double HERD_RANGE = 24.0D;

    private static boolean wild(Camel camel) {
        return !camel.isSaddled() && !camel.isVehicle() && !camel.isLeashed();
    }

    private static void walkTo(Camel camel, Vec3 pos, float speed) {
        camel.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(pos, speed, 2));
    }

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        if (!Config.improved(Config.ENABLE_CAMEL_BEHAVIOURS)) return;
        if (!(event.getEntity() instanceof Camel camel) || camel.level().isClientSide) return;
        int t = camel.tickCount;
        long now = camel.level().getGameTime();
        CompoundTag data = camel.getPersistentData();

        if (data.getLong(SPOOK_UNTIL) > now) {
            if (camel.isCamelSitting()) camel.standUp();
            if (t % 8 == 0 && !camel.isCamelSitting()) {
                Vec3 from = new Vec3(data.getDouble(SPOOK_X), camel.getY(), data.getDouble(SPOOK_Z));
                Vec3 away = LandRandomPos.getPosAway(camel, 18, 7, from);
                if (away != null) walkTo(camel, away, 1.6F);
            }
            return;
        }
        if (!wild(camel) || camel.isBaby()) return;
        if (t % 40 == 0) rest(camel, data, now);
        if (t % 60 == 0 && !camel.isCamelSitting()) follow(camel);
    }

    /** The herd gathers round its leader. */
    private static void follow(Camel camel) {
        List<Camel> herd = camel.level().getEntitiesOfClass(Camel.class, camel.getBoundingBox().inflate(HERD_RANGE),
                c -> c != camel && !c.isBaby() && wild(c));
        if (herd.isEmpty()) return;
        Camel leader = camel;
        for (Camel c : herd) {
            if (c.getUUID().compareTo(leader.getUUID()) < 0) leader = c;
        }
        if (leader == camel) return;
        if (camel.distanceToSqr(leader) > 100.0D && !camel.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)) {
            walkTo(camel, leader.position(), 0.9F);
        }
    }

    /** Midday rest in hot biomes. */
    private static void rest(Camel camel, CompoundTag data, long now) {
        Level level = camel.level();
        long day = level.getDayTime() % 24000L;
        boolean hot = day >= 4000L && day <= 9500L && !level.isRaining()
                && level.getBiome(camel.blockPosition()).value().getBaseTemperature() >= 1.0F;
        if (camel.isCamelSitting()) {
            if (!hot || now >= data.getLong(REST_UNTIL) || camel.hurtTime > 0 || level.getNearestPlayer(camel, 6.0D) != null) {
                camel.standUp();
            }
            return;
        }
        if (!hot || !camel.onGround() || camel.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)) return;
        if (level.getNearestPlayer(camel, 10.0D) != null) return;
        boolean mateResting = !level.getEntitiesOfClass(Camel.class, camel.getBoundingBox().inflate(12.0D),
                c -> c != camel && c.isCamelSitting()).isEmpty();
        if (camel.getRandom().nextInt(mateResting ? 3 : 12) == 0) {
            camel.sitDown();
            data.putLong(REST_UNTIL, now + 1200L + camel.getRandom().nextInt(1200));
        }
    }

    /** A hurt camel alarms the herd. */
    @SubscribeEvent
    public static void onHurt(LivingIncomingDamageEvent event) {
        if (!Config.improved(Config.ENABLE_CAMEL_BEHAVIOURS)) return;
        if (!(event.getEntity() instanceof Camel hurt) || hurt.level().isClientSide) return;
        Entity attacker = event.getSource().getEntity();
        if (attacker == null) return;   // falls, fire and the like are not an enemy to run from
        long until = hurt.level().getGameTime() + 160L;
        for (Camel c : hurt.level().getEntitiesOfClass(Camel.class, hurt.getBoundingBox().inflate(HERD_RANGE), CamelBehaviours::wild)) {
            CompoundTag data = c.getPersistentData();
            data.putLong(SPOOK_UNTIL, until);
            data.putDouble(SPOOK_X, attacker.getX());
            data.putDouble(SPOOK_Z, attacker.getZ());
        }
    }

    /** Camels leave a little leather behind. */
    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (!Config.improved(Config.ENABLE_CAMEL_BEHAVIOURS)) return;
        if (!(event.getEntity() instanceof Camel camel) || camel.level().isClientSide || camel.isBaby()) return;
        int count = camel.getRandom().nextInt(3);
        if (count > 0) {
            event.getDrops().add(new ItemEntity(camel.level(), camel.getX(), camel.getY() + 0.5, camel.getZ(), new ItemStack(Items.LEATHER, count)));
        }
    }
}
