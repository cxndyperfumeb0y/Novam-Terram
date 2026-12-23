package net.candyperfumeboy.novamterram.entities.custom.coats;

import net.candyperfumeboy.novamterram.entities.NTAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

/**
 * Biome coats for turtles, wolves, camels, donkeys and mules (pigs, cows and chickens keep their vanilla look). Vanilla has a single coat for each, so the variants are the
 * vanilla texture redrawn with a tint (see {@link VanillaCoatLayer}). Index 0 is always the vanilla coat; -1 means
 * "not rolled yet". The number is a synced attachment, so it is saved with the animal and the client can see it.
 */
public final class MobCoats {
    private MobCoats() {
    }

    public static final int UNSET = -1;

    // 0xAARRGGBB tints; index 0 (vanilla) has no entry
    public static final int[] PIG = {0, 0xFF76625C, 0xFFD6B59A, 0xFFF3E8E4, 0xFF8F6B59};          // sooty, sandy, pale, wild boar
    public static final int[] COW = {0, 0xFFF0E8DC, 0xFFB08E6C, 0xFF5E5650, 0xFFC27A52};          // cream, dun, dark, red
    public static final int[] CHICKEN = {0, 0xFFC9925E, 0xFF55504C, 0xFFF0E3BC, 0xFF9AA0A8};      // brown, black, cream, slate
    public static final int[] TURTLE = {0, 0xFFB7C27F, 0xFFE2D1A2, 0xFF6E8A72, 0xFFD4A07A};       // olive, sandy, dark green, rusty
    public static final int[] WOLF = {0, 0xFFF6F6FB, 0xFF4A4A50, 0xFFD2A27A, 0xFFBFC2C8};         // snowy, black, rust, grey

    /** Camel coats are whole redrawn textures (textures/entity/camel/camel_NAME.png), not tints, so every tint is white. */
    public static final int[] CAMEL = {0, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF};
    public static final String[] CAMEL_NAMES = {"", "cream", "chestnut", "dark", "grey"};

    /** Donkey and mule coats are whole redrawn textures (textures/entity/horse/donkey_NAME.png and mule_NAME.png). */
    public static final int[] DONKEY = {0, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF};
    public static final String[] DONKEY_NAMES = {"", "brown", "dark", "white", "sorrel"};
    public static final int[] MULE = {0, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF};
    public static final String[] MULE_NAMES = {"", "chestnut", "dark", "grey", "bay"};

    private enum Climate { COLD, HOT, WET, FOREST, MOUNTAIN, OTHER }

    private static Climate climate(Holder<Biome> biome, BlockPos pos) {
        if (biome.value().coldEnoughToSnow(pos)) return Climate.COLD;
        if (biome.is(BiomeTags.IS_BADLANDS) || biome.is(BiomeTags.IS_SAVANNA) || biome.is(Biomes.DESERT)) return Climate.HOT;
        if (biome.is(BiomeTags.IS_JUNGLE) || biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP)) return Climate.WET;
        if (biome.is(BiomeTags.IS_MOUNTAIN) || biome.is(BiomeTags.IS_HILL)) return Climate.MOUNTAIN;
        if (biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_TAIGA)) return Climate.FOREST;
        return Climate.OTHER;
    }

    /** Weights per coat index, in the order COLD, HOT, WET, FOREST, MOUNTAIN, OTHER. */
    private static final int[][] PIG_W = {
            {40, 20, 0, 40, 0}, {35, 0, 45, 0, 20}, {30, 40, 0, 0, 30}, {40, 25, 0, 0, 35}, {35, 25, 0, 0, 40}, {60, 0, 10, 15, 15}};
    private static final int[][] COW_W = {
            {40, 50, 0, 10, 0}, {35, 0, 35, 10, 20}, {30, 0, 20, 40, 10}, {40, 10, 20, 0, 30}, {35, 0, 45, 10, 10}, {60, 10, 15, 0, 15}};
    private static final int[][] CHICKEN_W = {
            {40, 0, 10, 30, 20}, {30, 35, 10, 25, 0}, {25, 20, 40, 0, 15}, {35, 35, 15, 0, 15}, {30, 25, 15, 0, 30}, {45, 25, 10, 20, 0}};
    private static final int[][] TURTLE_W = {
            {30, 0, 0, 50, 20}, {25, 15, 45, 0, 15}, {25, 35, 0, 30, 10}, {30, 25, 10, 20, 15}, {30, 25, 10, 20, 15}, {30, 20, 25, 10, 15}};
    private static final int[][] WOLF_W = {
            {25, 50, 0, 0, 25}, {35, 0, 0, 55, 10}, {40, 0, 45, 0, 15}, {40, 0, 25, 0, 35}, {35, 0, 20, 0, 45}, {55, 0, 10, 15, 20}};

    private static final int[][] CAMEL_W = {
            {20, 0, 10, 40, 30}, {40, 25, 20, 5, 10}, {40, 10, 20, 20, 10}, {40, 10, 25, 15, 10}, {30, 10, 15, 25, 20}, {40, 20, 20, 10, 10}};

    private static final int[][] DONKEY_W = {
            {20, 10, 20, 50, 0}, {40, 25, 10, 0, 25}, {40, 30, 10, 0, 20}, {40, 20, 30, 0, 10}, {40, 20, 20, 0, 20}, {40, 20, 15, 10, 15}};
    private static final int[][] MULE_W = {
            {30, 0, 30, 40, 0}, {30, 25, 5, 0, 40}, {30, 20, 20, 0, 30}, {30, 15, 35, 0, 20}, {30, 15, 25, 0, 30}, {30, 20, 20, 10, 20}};

    private static int roll(int[][] table, Holder<Biome> biome, BlockPos pos, RandomSource random) {
        int[] w = table[climate(biome, pos).ordinal()];
        int total = 0;
        for (int v : w) total += v;
        int r = random.nextInt(Math.max(1, total));
        for (int i = 0; i < w.length; i++) {
            r -= w[i];
            if (r < 0) return i;
        }
        return 0;
    }

    /** Returns the coat for a new animal of this type, or UNSET when the type has no coats. */
    public static int rollFor(Entity entity, Holder<Biome> biome, BlockPos pos, RandomSource random) {
        EntityType<?> type = entity.getType();
        if (type == EntityType.TURTLE) return roll(TURTLE_W, biome, pos, random);
        if (type == EntityType.WOLF) return roll(WOLF_W, biome, pos, random);
        if (type == EntityType.CAMEL) return roll(CAMEL_W, biome, pos, random);
        if (type == EntityType.DONKEY) return roll(DONKEY_W, biome, pos, random);
        if (type == EntityType.MULE) return roll(MULE_W, biome, pos, random);
        return UNSET;
    }

    public static boolean hasCoats(Entity entity) {
        EntityType<?> t = entity.getType();
        return t == EntityType.TURTLE || t == EntityType.WOLF || t == EntityType.CAMEL
                || t == EntityType.DONKEY || t == EntityType.MULE;
    }

    public static int get(Entity entity) {
        return entity.getData(NTAttachments.MOB_COAT.get());
    }

    public static void set(Entity entity, int coat) {
        entity.setData(NTAttachments.MOB_COAT.get(), coat);
    }
}
