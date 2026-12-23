package net.candyperfumeboy.novamterram.item;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.candyperfumeboy.novamterram.item.custom.ContainerFoodItem;
import net.candyperfumeboy.novamterram.item.custom.OliveItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * Standalone items. Block items are registered automatically in NTBlocks,
 * and wood items (signs, boats) are in NTWoodSet.
 */
public class NTItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NovamTerram.MOD_ID);

    // --- MINERALS ---
    public static final DeferredItem<Item> LIGNITE_COAL = ITEMS.registerSimpleItem("lignite_coal");
    /** Cut turf from peat blocks; a slow fuel. Four make a peat block. (Not named "peat": the block's own item already is.) */
    public static final DeferredItem<Item> PEAT_TURF = ITEMS.registerSimpleItem("peat_turf");

    // --- MOB DROPS ---
    public static final DeferredItem<Item> BEAR_CLAW = ITEMS.registerSimpleItem("bear_claw");

    // --- FOOD ---
    /** Worn by a goat: it follows its keeper, rings as it walks and never wanders off for good. */
    public static final DeferredItem<Item> GOAT_BELL = ITEMS.register("goat_bell",
            () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> OLIVE = ITEMS.register("olive",
            () -> new OliveItem(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(1)               // Half a drumstick
                            .saturationModifier(0.1f)   // Very low saturation
                            .fast()                     // Eat it quickly like dried kelp
                            .build())));

    public static final DeferredItem<Item> HICKORY_NUT = ITEMS.register("hickory_nut",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3f).fast().build())));
    public static final DeferredItem<Item> SAUTEED_CHANTERELLE = ITEMS.register("sauteed_chanterelle",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6f).build())));

    // ---- Flower honeys (honey bottle + two flowers) and foraged food ----
    public static final DeferredItem<Item> LAVENDER_HONEY = flowerHoney("lavender_honey", MobEffects.REGENERATION, 160, 0);
    public static final DeferredItem<Item> HEATHER_HONEY = flowerHoney("heather_honey", MobEffects.FIRE_RESISTANCE, 1200, 0);
    public static final DeferredItem<Item> GOLDENROD_HONEY = flowerHoney("goldenrod_honey", MobEffects.MOVEMENT_SPEED, 900, 0);
    public static final DeferredItem<Item> COLUMBINE_HONEY = flowerHoney("columbine_honey", MobEffects.JUMP, 900, 1);
    public static final DeferredItem<Item> BERRY_PIE = ITEMS.register("berry_pie",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.5f).build())));
    public static final DeferredItem<Item> HONEYED_BERRIES = ITEMS.register("honeyed_berries",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.5f).fast().build())));
    public static final DeferredItem<Item> FORAGERS_STEW = ITEMS.register("foragers_stew",
            () -> new ContainerFoodItem(new Item.Properties().stacksTo(1)
                    .food(new FoodProperties.Builder().nutrition(9).saturationModifier(0.8f)
                            .effect(() -> new MobEffectInstance(MobEffects.SATURATION, 40, 0), 1.0F).build()), Items.BOWL));

    // --- BLUE GROVE ---
    public static final DeferredItem<Item> SPRUCE_CONE = ITEMS.register("spruce_cone", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> BLUEBERRY = ITEMS.register("blueberry",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).fast().build())));
    public static final DeferredItem<Item> CRANBERRY = ITEMS.register("cranberry",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).fast().build())));
    public static final DeferredItem<Item> HUCKLEBERRY = ITEMS.register("huckleberry",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).fast().build())));

    // --- SAFFRON GROVE ---
    public static final DeferredItem<Item> SAFFRON_THREADS = ITEMS.register("saffron_threads",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SAFFRON_STEW = ITEMS.register("saffron_stew",
            () -> new ContainerFoodItem(new Item.Properties().stacksTo(1)
                    .food(new FoodProperties.Builder().nutrition(10).saturationModifier(0.9f).build()), Items.BOWL));
    // --- AUTUMNAL TAIGA GOURDS ---
    public static final DeferredItem<Item> WHITE_PUMPKIN_SOUP = ITEMS.register("white_pumpkin_soup",
            () -> new ContainerFoodItem(new Item.Properties().stacksTo(1)
                    .food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.8f).build()), Items.BOWL));
    public static final DeferredItem<Item> STRIPED_SQUASH_SOUP = ITEMS.register("striped_squash_soup",
            () -> new ContainerFoodItem(new Item.Properties().stacksTo(1)
                    .food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.8f).build()), Items.BOWL));
    public static final DeferredItem<Item> ROASTED_SQUASH_SEEDS = ITEMS.register("roasted_squash_seeds",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4f).fast().build())));
    public static final DeferredItem<Item> POMEGRANATE = ITEMS.register("pomegranate",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4f).build())));
    // --- TROPICAL FRUIT AND CACAO (update 54) ---
    public static final DeferredItem<Item> PINEAPPLE = ITEMS.register("pineapple",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4f).build())));
    public static final DeferredItem<Item> BANANA = ITEMS.register("banana",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4f).fast().build())));
    public static final DeferredItem<Item> PAPAYA = ITEMS.register("papaya",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4f).build())));
    public static final DeferredItem<Item> PASSION_FRUIT = ITEMS.register("passion_fruit",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).fast().build())));
    /** Chocolate: a quick sweet that gives a short burst of speed. */
    public static final DeferredItem<Item> CHOCOLATE_BAR = ITEMS.register("chocolate_bar",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.5f).fast()
                    .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0), 1.0F).build())));
    public static final DeferredItem<Item> CHOCOLATE_BANANA = ITEMS.register("chocolate_banana",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.7f).build())));
    public static final DeferredItem<Item> TROPICAL_FRUIT_BOWL = ITEMS.register("tropical_fruit_bowl",
            () -> new ContainerFoodItem(new Item.Properties().stacksTo(1)
                    .food(new FoodProperties.Builder().nutrition(9).saturationModifier(0.8f).build()), Items.BOWL));
    public static final DeferredItem<Item> HOT_CHOCOLATE = tea("hot_chocolate", MobEffects.DIG_SPEED, 1200, false);
    public static final DeferredItem<Item> PINEAPPLE_JUICE = tea("pineapple_juice", MobEffects.JUMP, 1200, false);
    public static final DeferredItem<Item> ALMOND = ITEMS.register("almond",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).fast().build())));
    public static final DeferredItem<Item> PISTACHIO = ITEMS.register("pistachio",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).fast().build())));

    // --- HERBAL TEAS (a glass bottle of water, sugar and herbs; see NTRecipeProvider) ---
    public static final DeferredItem<Item> LAVENDER_TEA   = tea("lavender_tea",   MobEffects.REGENERATION, 300, false);
    public static final DeferredItem<Item> HEATHER_TEA    = tea("heather_tea",    MobEffects.FIRE_RESISTANCE, 2400, false);
    public static final DeferredItem<Item> GOLDENROD_TEA  = tea("goldenrod_tea",  MobEffects.MOVEMENT_SPEED, 1800, false);
    public static final DeferredItem<Item> CONEFLOWER_TEA = tea("coneflower_tea", MobEffects.DAMAGE_RESISTANCE, 1200, false);
    public static final DeferredItem<Item> COLUMBINE_TEA  = tea("columbine_tea",  MobEffects.JUMP, 1800, false);
    public static final DeferredItem<Item> FROSTBELL_TEA  = tea("frostbell_tea",  MobEffects.WATER_BREATHING, 2400, false);
    public static final DeferredItem<Item> SAFFRON_TEA    = tea("saffron_tea",    MobEffects.LUCK, 3600, false);
    /** Sage tea also clears harmful effects (poison, wither, hunger and so on). */
    public static final DeferredItem<Item> SAGE_TEA       = tea("sage_tea",       MobEffects.ABSORPTION, 1200, true);


    // --- Teas that only the kettle makes (update 83); every herbal tea is brewed in the copper kettle, see NTTeas ---
    public static final DeferredItem<Item> LABRADOR_INFUSION = tea("labrador_infusion", MobEffects.NIGHT_VISION, 3600, false);
    public static final DeferredItem<Item> WINTERGREEN_TEA   = tea("wintergreen_tea",   MobEffects.DIG_SPEED, 1800, false);
    public static final DeferredItem<Item> ROSEMARY_TEA      = tea("rosemary_tea",      MobEffects.SATURATION, 1, false);
    public static final DeferredItem<Item> GENTIAN_TEA       = tea("gentian_tea",       MobEffects.DAMAGE_BOOST, 1200, false);
    public static final DeferredItem<Item> POPPY_TEA         = tea("poppy_tea",         MobEffects.SLOW_FALLING, 1800, false);
    /** Thistle tea clears harmful effects, like sage tea. */
    public static final DeferredItem<Item> THISTLE_TEA       = tea("thistle_tea",       MobEffects.REGENERATION, 100, true);
    public static final DeferredItem<Item> SPRUCE_TIP_TEA    = tea("spruce_tip_tea",    MobEffects.ABSORPTION, 600, false);
    public static final DeferredItem<Item> MARSH_TEA         = tea("marsh_tea",         MobEffects.DOLPHINS_GRACE, 1800, false);
    public static final DeferredItem<Item> BERRY_TEA         = tea("berry_tea",         MobEffects.REGENERATION, 200, false);
    public static final DeferredItem<Item> MEADOW_BLEND      = blend("meadow_blend", false,
            () -> new MobEffectInstance(MobEffects.REGENERATION, 200, 0), () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 900, 0),
            () -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 0));
    public static final DeferredItem<Item> HIGHLAND_BLEND    = blend("highland_blend", false,
            () -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200, 0), () -> new MobEffectInstance(MobEffects.NIGHT_VISION, 1800, 0),
            () -> new MobEffectInstance(MobEffects.DIG_SPEED, 900, 0));

    // --- MYRTLE ---
    public static final DeferredItem<Item> MYRTLE_BERRY = ITEMS.register("myrtle_berry",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).fast().build())));
    public static final DeferredItem<Item> MYRTLE_TEA = tea("myrtle_tea", MobEffects.HEALTH_BOOST, 2400, false);
    /** Myrtle honey: honey steeped with myrtle berries, a sweet drink that gives a short shield of absorption. */
    public static final DeferredItem<Item> MYRTLE_HONEY = ITEMS.register("myrtle_honey",
            () -> ContainerFoodItem.tea(new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)
                    .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.5f).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 600, 0), 1.0F).build()), false));

    private static DeferredItem<Item> tea(String name, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,
                                          int ticks, boolean cleansing) {
        return blend(name, cleansing, () -> new MobEffectInstance(effect, ticks, 0));
    }

    /** A tea with one or more effects (blends of several herbs have several). Shown with a description line in its tooltip. */
    @SafeVarargs
    private static DeferredItem<Item> blend(String name, boolean cleansing, Supplier<MobEffectInstance>... effects) {
        return ITEMS.register(name, () -> {
            FoodProperties.Builder food = new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).alwaysEdible();
            for (Supplier<MobEffectInstance> effect : effects) food.effect(effect, 1.0F);
            return ContainerFoodItem.tea(new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE).food(food.build()), cleansing);
        });
    }

    // --- SPAWN EGGS (name, mob, base colour, spot colour) ---
    public static final DeferredItem<DeferredSpawnEggItem> SILVER_FOX_SPAWN_EGG =
            spawnEgg("silver_fox_spawn_egg", NTEntities.SILVER_FOX, 0x2E3033, 0x9BA5AF);
    public static final DeferredItem<DeferredSpawnEggItem> DESERT_FOX_SPAWN_EGG =
            spawnEgg("desert_fox_spawn_egg", NTEntities.DESERT_FOX, 0xEBD1A6, 0xB88B5B);
    public static final DeferredItem<DeferredSpawnEggItem> SUN_BEAR_SPAWN_EGG =
            spawnEgg("sun_bear_spawn_egg", NTEntities.SUN_BEAR, 0x1B1B1B, 0xE0A030);
    public static final DeferredItem<DeferredSpawnEggItem> SPECTACLED_BEAR_SPAWN_EGG =
            spawnEgg("spectacled_bear_spawn_egg", NTEntities.SPECTACLED_BEAR, 0x111111, 0xE8D7B5);
    public static final DeferredItem<DeferredSpawnEggItem> BROWN_BEAR_SPAWN_EGG =
            spawnEgg("brown_bear_spawn_egg", NTEntities.BROWN_BEAR, 0x4B3621, 0xA68B6D);
    public static final DeferredItem<DeferredSpawnEggItem> SEAL_SPAWN_EGG =
            spawnEgg("seal_spawn_egg", NTEntities.SEAL, 0x8E979E, 0x3B4248);
    public static final DeferredItem<DeferredSpawnEggItem> OTTER_SPAWN_EGG = spawnEgg("otter_spawn_egg", NTEntities.OTTER, 0x6B4A2F, 0xD9C3A0);
    public static final DeferredItem<DeferredSpawnEggItem> RIVER_DOLPHIN_SPAWN_EGG = spawnEgg("river_dolphin_spawn_egg", NTEntities.RIVER_DOLPHIN, 0xE59AAB, 0xF7D7D5);
    public static final DeferredItem<DeferredSpawnEggItem> PIKE_SPAWN_EGG = spawnEgg("pike_spawn_egg", NTEntities.PIKE, 0x5E7A3C, 0xC9C27A);
    public static final DeferredItem<DeferredSpawnEggItem> PERCH_SPAWN_EGG = spawnEgg("perch_spawn_egg", NTEntities.PERCH, 0x6E8B3D, 0xE0832F);
    public static final DeferredItem<DeferredSpawnEggItem> ARAPAIMA_SPAWN_EGG = spawnEgg("arapaima_spawn_egg", NTEntities.ARAPAIMA, 0x4F5A45, 0xC24A2E);
    public static final DeferredItem<DeferredSpawnEggItem> SARDINE_SPAWN_EGG = spawnEgg("sardine_spawn_egg", NTEntities.SARDINE, 0x7E94A8, 0xD9DEE2);
    public static final DeferredItem<DeferredSpawnEggItem> CLOWNFISH_SPAWN_EGG = spawnEgg("clownfish_spawn_egg", NTEntities.CLOWNFISH, 0xF07A1E, 0xF4F1EA);

    public static final DeferredItem<Item> PIKE_BUCKET = fishBucket("pike_bucket", NTEntities.PIKE);
    public static final DeferredItem<Item> PERCH_BUCKET = fishBucket("perch_bucket", NTEntities.PERCH);
    public static final DeferredItem<Item> ARAPAIMA_BUCKET = fishBucket("arapaima_bucket", NTEntities.ARAPAIMA);
    public static final DeferredItem<Item> SARDINE_BUCKET = fishBucket("sardine_bucket", NTEntities.SARDINE);
    public static final DeferredItem<Item> CLOWNFISH_BUCKET = fishBucket("clownfish_bucket", NTEntities.CLOWNFISH);

    public static DeferredItem<Item> fishBucket(String name, Supplier<? extends EntityType<? extends Mob>> fish) {
        return ITEMS.register(name, () -> new net.minecraft.world.item.MobBucketItem(fish.get(),
                net.minecraft.world.level.material.Fluids.WATER, net.minecraft.sounds.SoundEvents.BUCKET_EMPTY_FISH,
                new Item.Properties().stacksTo(1)));
    }

    public static final DeferredItem<DeferredSpawnEggItem> HYENA_SPAWN_EGG =
            spawnEgg("hyena_spawn_egg", NTEntities.HYENA, 0xBA9F7B, 0x3E2E24);
    public static final DeferredItem<DeferredSpawnEggItem> FAUN_SPAWN_EGG =
            spawnEgg("faun_spawn_egg", NTEntities.FAUN, 0x5D4037, 0xD7CCC8);
    public static final DeferredItem<DeferredSpawnEggItem> SONGBIRD_SPAWN_EGG =
            spawnEgg("songbird_spawn_egg", NTEntities.SONGBIRD, 0x3498DB, 0xECF0F1);

    private static DeferredItem<Item> flowerHoney(String name, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, int ticks, int level) {
        return ITEMS.register(name, () -> ContainerFoodItem.syrup(new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)
                .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.1f)
                        .effect(() -> new MobEffectInstance(effect, ticks, level), 1.0F).build())));
    }

    public static DeferredItem<DeferredSpawnEggItem> spawnEgg(
            String name, Supplier<? extends EntityType<? extends Mob>> mob, int baseColor, int spotColor) {
        return ITEMS.register(name, () -> new DeferredSpawnEggItem(mob, baseColor, spotColor, new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        net.candyperfumeboy.novamterram.entities.custom.fish.NTFish.registerItems();
        ITEMS.register(eventBus);
    }
}
