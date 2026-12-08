package net.candyperfumeboy.novamterram.worldgen.biome;

import net.candyperfumeboy.novamterram.Config;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Biomes that must always generate the same way, whichever TerraBlender patch they are in.
 * Called by NTBiomePlacementMixin after the normal biome has been chosen.
 */
public final class NTSpecialPlacement {

    private NTSpecialPlacement() {}

    // ---- Ocean islands (raised by data/minecraft/worldgen/density_function/overworld/offset.json) ----
    private static final float VANILLA_DEEP_OCEAN_OFFSET = -0.72595F; // flat vanilla sea floor, about y=35
    private static final float ISLAND_C_MIN = -1.0F, ISLAND_C_MAX = -0.48F;
    private static final float ISLAND_SHORE_LIFT = 0.15F;  // islands start in the shallows around the land
    private static final float ISLAND_CENTRE_LIFT = 0.28F; // high ground, about y=71 and up
    // Two kinds of island, kept apart by climate (the matching masks are island_climate.json / island_wet.json):
    //   hot and DRY  -> Aegean and Maquis      hot and WET -> Caldera Grotto and Cloud Forest
    private static final float DRY_MIN_TEMP = 0.17F, DRY_MAX_HUMIDITY = -0.17F;
    private static final float MAQUIS_MIN_HUMIDITY = -0.40F; // lower this to get Maquis centres more often

    // ---- Tropical volcano islands: only on the hottest islands (terrain boosted by tropical_island_boost.json) ----
    private static final float TROPICAL_MIN_TEMP = 0.33F;      // raise for rarer wet islands
    private static final float TROPICAL_MIN_HUMIDITY = 0.15F;  // raise for rarer wet islands (the gap to the dry islands is humidity -0.17 to 0.15)
    private static final float CLOUD_MIN_LIFT = 0.40F;          // the highland core; the Caldera Grotto is the ring below it

    // ---- Andean Hills: warm, inland, uneven ground becomes big rolling highlands (terrain: andean_boost.json) ----
    private static final float ANDEAN_T_MIN = 0.22F, ANDEAN_T_MAX = 0.55F;
    private static final float ANDEAN_C_MIN = 0.20F;
    private static final float ANDEAN_E_MAX = -0.20F;

    // ---- Coastal Chaparral: warm, dry-ish coast and near-coast (terrain: coastal_chaparral_boost.json) ----
    private static final float CHAP_T_MIN = 0.4F, CHAP_T_MAX = 1.0F;   // warm and hot coasts only
    private static final float CHAP_H_MAX = 0.02F;
    private static final float CHAP_C_MIN = -0.12F, CHAP_C_MAX = -0.04F;   // a narrow strip right beside the ocean

    // ---- Blue Grove (a narrow cold, slightly humid pocket) ----
    private static final float GROVE_T_MIN = -0.45F, GROVE_T_MAX = -0.12F;
    private static final float GROVE_H_MIN =  0.02F, GROVE_H_MAX =  0.30F;   // stays well clear of the Autumnal Taiga (humidity 0.37 and up)
    private static final float GROVE_C_MIN = -0.15F;

    // ---- Mirror Mire: strictly inside the Blue Grove box, leaving a ring of grove around it ----
    private static final float MIRE_T_MIN = -0.37F, MIRE_T_MAX = -0.23F;
    private static final float MIRE_H_MIN =  0.14F, MIRE_H_MAX =  0.20F;
    private static final float MIRE_C_MIN =  0.03F;
    private static final float MIRE_E_MIN =  0.05F;   // flat ground only
    private static final float MIRE_W_MIN =  0.27F;   // keeps it away from rivers

    private static final Map<BiomeSource, Map<ResourceKey<Biome>, Holder<Biome>>> CACHE = new ConcurrentHashMap<>();

    public static Holder<Biome> apply(BiomeSource source, Holder<Biome> chosen,
                                      Climate.TargetPoint target, int blockY) {
        // Keep rivers and cave biomes as they are.
        if (chosen.is(Biomes.RIVER) || chosen.is(Biomes.FROZEN_RIVER) || chosen.is(Biomes.LUSH_CAVES)
                || chosen.is(Biomes.DRIPSTONE_CAVES) || chosen.is(Biomes.DEEP_DARK)) {
            return chosen;
        }

        // depth = height gradient + terrain offset, so the offset tells us how far the floor was lifted.
        float offset = target.depth() / 10000.0F - (1.5F - (blockY + 64) * 3.0F / 384.0F);

        ResourceKey<Biome> wanted = pick(offset - VANILLA_DEEP_OCEAN_OFFSET,
                target.temperature() / 10000.0F, target.humidity() / 10000.0F,
                target.continentalness() / 10000.0F, target.erosion() / 10000.0F,
                target.weirdness() / 10000.0F);
        if (wanted == null) return chosen;

        // possibleBiomes only holds our biomes in the Overworld, so other dimensions are untouched.
        Map<ResourceKey<Biome>, Holder<Biome>> known = CACHE.computeIfAbsent(source, s -> new ConcurrentHashMap<>());
        Holder<Biome> holder = known.get(wanted);
        if (holder == null) {
            for (Holder<Biome> candidate : source.possibleBiomes()) {
                if (candidate.is(wanted)) {
                    known.put(wanted, candidate);
                    return candidate;
                }
            }
            return chosen;
        }
        return holder;
    }

    /** Returns the special biome for this climate, or null to leave the normal choice. */
    static ResourceKey<Biome> pick(float lift, float t, float h, float c, float e, float w) {
        if (c >= ISLAND_C_MIN && c <= ISLAND_C_MAX) {
            if (lift < ISLAND_SHORE_LIFT) return null;
            boolean wet = t >= TROPICAL_MIN_TEMP && h >= TROPICAL_MIN_HUMIDITY;
            boolean dry = t >= DRY_MIN_TEMP && h <= DRY_MAX_HUMIDITY;
            if (wet && Config.ENABLE_CALDERA_GROTTO.get()) {
                if (lift >= CLOUD_MIN_LIFT && Config.ENABLE_CLOUD_FOREST.get()) return NTBiomes.CLOUD_FOREST;
                return NTBiomes.CALDERA_GROTTO;
            }
            // (with the wet islands switched off, they fall back to Aegean so the land is not left bare)
            if (!(dry || wet) || !Config.ENABLE_AEGEAN.get()) return null;
            boolean maquis = lift >= ISLAND_CENTRE_LIFT && h >= MAQUIS_MIN_HUMIDITY && Config.ENABLE_MAQUIS.get();
            return maquis ? NTBiomes.MAQUIS : NTBiomes.AEGEAN;
        }

        if (Config.ENABLE_ANDEAN_HILLS.get() && c >= ANDEAN_C_MIN && e <= ANDEAN_E_MAX
                && t >= ANDEAN_T_MIN && t <= ANDEAN_T_MAX) {
            return NTBiomes.ANDEAN_HILLS;
        }

        if (Config.ENABLE_COASTAL_CHAPARRAL.get() && c >= CHAP_C_MIN && c <= CHAP_C_MAX
                && t >= CHAP_T_MIN && t <= CHAP_T_MAX && h <= CHAP_H_MAX) {
            return NTBiomes.COASTAL_CHAPARRAL;
        }

        if (!Config.ENABLE_BLUE_GROVE.get()) return null; // no grove means no mire either
        if (c < GROVE_C_MIN || t < GROVE_T_MIN || t > GROVE_T_MAX || h < GROVE_H_MIN || h > GROVE_H_MAX) return null;

        boolean mire = Config.ENABLE_MIRROR_MIRE.get()
                && t >= MIRE_T_MIN && t <= MIRE_T_MAX && h >= MIRE_H_MIN && h <= MIRE_H_MAX
                && c >= MIRE_C_MIN && e >= MIRE_E_MIN && Math.abs(w) >= MIRE_W_MIN;
        return mire ? NTBiomes.MIRROR_MIRE : NTBiomes.BLUE_GROVE;
    }
}
