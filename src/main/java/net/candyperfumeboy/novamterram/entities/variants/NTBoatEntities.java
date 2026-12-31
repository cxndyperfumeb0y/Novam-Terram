package net.candyperfumeboy.novamterram.entities.variants;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.Boat;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class NTBoatEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, NovamTerram.MOD_ID);

    // --- BLUE SPRUCE ---
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> BLUE_SPRUCE_BOAT =
            registerBoat("blue_spruce_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> BLUE_SPRUCE_CHEST_BOAT =
            registerChestBoat("blue_spruce_chest_boat");

    // --- TEAK ---
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> TEAK_BOAT =
            registerBoat("teak_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> TEAK_CHEST_BOAT =
            registerChestBoat("teak_chest_boat");

    // --- BALSA ---
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> BALSA_BOAT =
            registerBoat("balsa_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> BALSA_CHEST_BOAT =
            registerChestBoat("balsa_chest_boat");

    // --- MAHOGANY ---
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> MAHOGANY_BOAT =
            registerBoat("mahogany_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> MAHOGANY_CHEST_BOAT =
            registerChestBoat("mahogany_chest_boat");


    // --- ASPEN ---
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> ASPEN_BOAT =
            registerBoat("aspen_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> ASPEN_CHEST_BOAT =
            registerChestBoat("aspen_chest_boat");


    // --- HICKORY ---
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> HICKORY_BOAT =
            registerBoat("hickory_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> HICKORY_CHEST_BOAT =
            registerChestBoat("hickory_chest_boat");

    // --- MAPLE ---
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> MAPLE_BOAT =
            registerBoat("maple_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> MAPLE_CHEST_BOAT =
            registerChestBoat("maple_chest_boat");

    // --- ALMOND ---
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> ALMOND_BOAT =
            registerBoat("almond_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> ALMOND_CHEST_BOAT =
            registerChestBoat("almond_chest_boat");

    // --- PISTACHIO ---
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> PISTACHIO_BOAT =
            registerBoat("pistachio_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> PISTACHIO_CHEST_BOAT =
            registerChestBoat("pistachio_chest_boat");

    // --- RED CEDAR ---
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> RED_CEDAR_BOAT =
            registerBoat("red_cedar_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> RED_CEDAR_CHEST_BOAT =
            registerChestBoat("red_cedar_chest_boat");

    // --- LARCH ---
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> LARCH_BOAT =
            registerBoat("larch_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> LARCH_CHEST_BOAT =
            registerChestBoat("larch_chest_boat");

    // --- RED SPRUCE ---
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> RED_SPRUCE_BOAT =
            registerBoat("red_spruce_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> RED_SPRUCE_CHEST_BOAT =
            registerChestBoat("red_spruce_chest_boat");

    // --- BAOBAB ---
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> BAOBAB_BOAT =
            registerBoat("baobab_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> BAOBAB_CHEST_BOAT =
            registerChestBoat("baobab_chest_boat");

    // --- MIOMBO ---
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> MIOMBO_BOAT =
            registerBoat("miombo_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> MIOMBO_CHEST_BOAT =
            registerChestBoat("miombo_chest_boat");

    // --- WILLOW / ALDER / ROSEWOOD ---
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> WILLOW_BOAT =
            registerBoat("weeping_willow_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> WILLOW_CHEST_BOAT =
            registerChestBoat("weeping_willow_chest_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> ALDER_BOAT =
            registerBoat("alder_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> ALDER_CHEST_BOAT =
            registerChestBoat("alder_chest_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> POPLAR_BOAT =
            registerBoat("poplar_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> POPLAR_CHEST_BOAT =
            registerChestBoat("poplar_chest_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> CYPRESS_BOAT =
            registerBoat("cypress_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> CYPRESS_CHEST_BOAT =
            registerChestBoat("cypress_chest_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> PALM_BOAT =
            registerBoat("palm_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> PALM_CHEST_BOAT =
            registerChestBoat("palm_chest_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> SPOREWOOD_BOAT =
            registerBoat("sporewood_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> SPOREWOOD_CHEST_BOAT =
            registerChestBoat("sporewood_chest_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> ROSEWOOD_BOAT =
            registerBoat("rosewood_boat");
    public static final DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> ROSEWOOD_CHEST_BOAT =
            registerChestBoat("rosewood_chest_boat");


    // ==========================================
    // THE HELPER FOR NTITEMS
    // ==========================================
    // Changed the return type to ? extends Boat to satisfy the compiler without casting
    public static Supplier<? extends EntityType<? extends Boat>> getBoatEntity(String name, boolean isChestBoat) {
        return switch (name) {
            case "blue_spruce" -> isChestBoat ? BLUE_SPRUCE_CHEST_BOAT : BLUE_SPRUCE_BOAT;
            case "teak" -> isChestBoat ? TEAK_CHEST_BOAT : TEAK_BOAT;
            case "balsa" -> isChestBoat ? BALSA_CHEST_BOAT : BALSA_BOAT;
            case "mahogany" -> isChestBoat ? MAHOGANY_CHEST_BOAT : MAHOGANY_BOAT;
            case "aspen" -> isChestBoat ? ASPEN_CHEST_BOAT : ASPEN_BOAT;
            case "hickory" -> isChestBoat ? HICKORY_CHEST_BOAT : HICKORY_BOAT;
            case "maple" -> isChestBoat ? MAPLE_CHEST_BOAT : MAPLE_BOAT;
            case "almond" -> isChestBoat ? ALMOND_CHEST_BOAT : ALMOND_BOAT;
            case "pistachio" -> isChestBoat ? PISTACHIO_CHEST_BOAT : PISTACHIO_BOAT;
            case "red_cedar" -> isChestBoat ? RED_CEDAR_CHEST_BOAT : RED_CEDAR_BOAT;
            case "larch" -> isChestBoat ? LARCH_CHEST_BOAT : LARCH_BOAT;
            case "red_spruce" -> isChestBoat ? RED_SPRUCE_CHEST_BOAT : RED_SPRUCE_BOAT;
            case "baobab" -> isChestBoat ? BAOBAB_CHEST_BOAT : BAOBAB_BOAT;
            case "miombo" -> isChestBoat ? MIOMBO_CHEST_BOAT : MIOMBO_BOAT;
            case "weeping_willow" -> isChestBoat ? WILLOW_CHEST_BOAT : WILLOW_BOAT;
            case "alder" -> isChestBoat ? ALDER_CHEST_BOAT : ALDER_BOAT;
            case "poplar" -> isChestBoat ? POPLAR_CHEST_BOAT : POPLAR_BOAT;
            case "cypress" -> isChestBoat ? CYPRESS_CHEST_BOAT : CYPRESS_BOAT;
            case "palm" -> isChestBoat ? PALM_CHEST_BOAT : PALM_BOAT;
            case "sporewood" -> isChestBoat ? SPOREWOOD_CHEST_BOAT : SPOREWOOD_BOAT;
            case "rosewood" -> isChestBoat ? ROSEWOOD_CHEST_BOAT : ROSEWOOD_BOAT;

            default -> throw new IllegalArgumentException("No boat entity registered for wood type: " + name);
        };
    }

    private static DeferredHolder<EntityType<?>, EntityType<NTBoatEntity>> registerBoat(String name) {
        return ENTITY_TYPES.register(name, () -> EntityType.Builder.<NTBoatEntity>of(NTBoatEntity::new, MobCategory.MISC)
                .sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10).build(name));
    }

    private static DeferredHolder<EntityType<?>, EntityType<NTChestBoatEntity>> registerChestBoat(String name) {
        return ENTITY_TYPES.register(name, () -> EntityType.Builder.<NTChestBoatEntity>of(NTChestBoatEntity::new, MobCategory.MISC)
                .sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10).build(name));
    }
    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
