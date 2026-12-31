package net.candyperfumeboy.novamterram.worldgen.biome;

import net.candyperfumeboy.novamterram.Config;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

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
    private static final float ISLAND_C_MIN = -0.88F, ISLAND_C_MAX = -0.48F;   // the lower end stays well clear of the mushroom islands (continentalness below -0.99)
    private static final float ISLAND_SHORE_LIFT = 0.10F;  // islands start in the shallows around the land (about y=48: the undersea shelf is part of the island)
    private static final float ISLAND_CENTRE_LIFT = 0.285F; // the Maquis hills: about y=71 and up
    // Two kinds of island, kept apart by climate (the matching masks are island_climate.json / island_wet.json):
    //   hot and DRY  -> Aegean and Maquis      hot and WET -> Caldera Grotto and Cloud Forest
    private static final float DRY_MIN_TEMP = 0.17F, DRY_MAX_HUMIDITY = -0.17F;

    // ---- Tropical volcano islands: only on the hottest islands (terrain boosted by tropical_island_boost.json) ----
    private static final float TROPICAL_MIN_TEMP = 0.33F;      // raise for rarer wet islands
    private static final float TROPICAL_MIN_HUMIDITY = 0.15F;  // raise for rarer wet islands (the gap to the dry islands is humidity -0.17 to 0.15)
    // The wet island is a volcano (island_noise profile in tropical_island_boost.json): a white-sand shore, the Cloud Forest hills,
    // a rim, and the crater in the middle. The crater is found from the island noise itself (see islandNoiseAt): the crater floor
    // and the outer slopes are at the same heights, so the height alone cannot tell them apart.
    private static final float SHORE_TOP_LIFT = 0.265F;          // up to about y=69: the beach and the shallows
    // Update 166: the volcano is shaped by volcano_coord.json = 0.7 x island noise + 1.6 x (continentalness + 0.78), so every wet island
    // has a cone: the rim crest is at 0.33, the inner wall falls to 0.50 and the crater floor lies beyond it
    private static final float CRATER_MIN_COORD = 0.44F;
    // Which kind of island a place is (island_kind.json): beyond +KIND_EDGE it is a wet volcano, beyond -KIND_EDGE a dry Aegean island,
    // and in between there is open sea, so the two kinds never touch. KIND_EDGE is where the terrain masks start to rise.
    /** The jungle becomes Cloud Forest where the kind noise is above this (about 8% of the land). */
    private static final float CLOUD_MIN_KIND = 0.38F;
    private static final float KIND_EDGE = 0.14F;
    // The caldera only where the island is wholly a wet volcano: past the kind and climate ramps and inside the full continent band
    private static final float CALDERA_MIN_KIND = 0.24F, CALDERA_MIN_TEMP = 0.28F;
    private static final ResourceKey<NormalNoise.NoiseParameters> KIND_NOISE =
            ResourceKey.create(Registries.NOISE, ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "island_kind"));
    private static final ResourceKey<NormalNoise.NoiseParameters> ISLAND_NOISE =
            ResourceKey.create(Registries.NOISE, ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "island"));

    // ---- Andean Hills: warm, inland, uneven ground becomes big rolling highlands (terrain: andean_boost.json) ----
    private static final float ANDEAN_T_MIN = 0.22F, ANDEAN_T_MAX = 0.55F;
    private static final float ANDEAN_C_MIN = 0.20F;
    // Savanna is the dry end of this temperature band (humidity below -0.10), so Andean Hills and the Saffron Grove
    // only appear where it is at least a little humid. -0.05 leaves a gap so they do not touch savanna country.
    // Raise it to push them further from savannas (rarer); lower it to let them creep closer.
    private static final float ANDEAN_H_MIN = -0.05F;
    private static final float ANDEAN_E_MAX = -0.20F;
    // How high the ground has to be before it counts as Andean Hills (flat ground in this climate stays vanilla).
    // "lift" is the terrain offset above the flat sea floor; height is roughly y = 35 + 128 * lift, so 0.50 is about y=100.
    // Raise it for fewer, higher Andean hills; lower it if too little of the mountain country turns Andean.
    private static final float ANDEAN_MIN_LIFT = 0.56F;
    // The Matorral Hills: the lower, drier slopes around the highlands. The terrain boost fades out between humidity
    // -0.30 and -0.05 (andean_boost.json), so savanna country no longer gets dragged up; the part that still rises
    // (and every lower flank of the Andean Hills) becomes matorral. Lower MATORRAL_MIN_LIFT for wider matorral.
    private static final float MATORRAL_H_MIN = -0.30F;
    // The terrain rises gradually from erosion 0.0 down to -0.30 (andean_boost.json), so the foothills reach this far
    private static final float MATORRAL_E_MAX = -0.02F;
    private static final float MATORRAL_MIN_LIFT = 0.30F;
    // The Saffron Grove is a rare grove in the very middle of the Andean Hills, like the wooded plateaus of the badlands:
    // only the highest ground of the highlands, so it caps the range instead of climbing its flanks and cliffs.

    // ---- Ozark Forest: a big forested highland of rounded ridges and deep hollows (terrain: ozark_plateau_boost.json) ----
    // Cool-mild band only (Andean Hills start at 0.22, the cold highlands are below -0.15), well inland and on sloping ground.
    private static final float OZARK_T_MIN = -0.15F, OZARK_T_MAX = 0.17F;
    private static final float OZARK_C_MIN = 0.20F;
    private static final float OZARK_E_MIN = -0.45F, OZARK_E_MAX = 0.12F;
    private static final float OZARK_MAX_WEIRDNESS = 0.70F;   // the very top of the range stays Royal Forest country
    // Ground at least this high is Ozark (y = 35 + 128 * lift, so 0.34 is about y=78); the hollows between the ridges still
    // clear it. Raise it for fewer, higher Ozarks; lower it to let the foothills become Ozark too.
    private static final float OZARK_MIN_LIFT = 0.34F;
    // The Ozarks are the drier highland (humidity below 0.08); the Appalachians the wetter one (0.15 and up). The gap between
    // them stays ordinary vanilla, so the two ranges never touch (their terrain masks use the same humidity limits).
    private static final float OZARK_H_MAX = 0.08F;

    // ---- Adirondack Highlands: cold, glaciated mountains with lakes (terrain: adirondack_boost.json) ----
    // Between the Blue Grove's snowy band (below -0.50) and the Appalachians (from -0.25), so the three never touch.
    private static final float ADIRONDACK_T_MIN = -0.48F, ADIRONDACK_T_MAX = -0.31F;
    private static final float ADIRONDACK_C_MIN = 0.20F;
    private static final float ADIRONDACK_E_MIN = -0.80F, ADIRONDACK_E_MAX = -0.05F;
    // Ground at least this high is Adirondack (y = 35 + 128 * lift, so 0.45 is about y=93).
    private static final float ADIRONDACK_MIN_LIFT = 0.45F;

    // ---- Appalachian Highlands: old, rounded, humid hardwood mountains (terrain: appalachian_boost.json) ----
    private static final float APPALACHIAN_T_MIN = -0.25F, APPALACHIAN_T_MAX = 0.15F;
    private static final float APPALACHIAN_H_MIN = 0.15F;
    private static final float APPALACHIAN_C_MIN = 0.20F;
    private static final float APPALACHIAN_E_MIN = -0.60F, APPALACHIAN_E_MAX = 0.08F;
    // Ground at least this high is Appalachian (y = 35 + 128 * lift, so 0.40 is about y=86). Lower it for wider foothills.
    private static final float APPALACHIAN_MIN_LIFT = 0.40F;

    // ---- Coastal Chaparral: warm, dry-ish coast and near-coast (terrain: coastal_chaparral_boost.json) ----
    private static final float CHAP_T_MIN = 0.4F, CHAP_T_MAX = 1.0F;   // warm and hot coasts only
    private static final float CHAP_H_MAX = 0.02F;
    private static final float CHAP_C_MIN = -0.12F, CHAP_C_MAX = -0.04F;   // a narrow strip right beside the ocean

    // ---- Blue Grove (rare: only the coldest, snowy climate, slightly humid) ----
    // It used to sit in the common cool band (-0.45 to -0.12); the frozen band is much rarer and snowy.
    // To make it commoner, raise GROVE_T_MAX towards -0.30; to make it rarer, lower it.
    private static final float GROVE_T_MIN = -0.85F, GROVE_T_MAX = -0.50F;
    // The Blue Grove is forest, not mountain country: ground higher than this (about y=105) is left to the vanilla peaks.
    private static final float GROVE_MAX_LIFT = 0.55F;
    private static final float GROVE_H_MIN =  0.05F, GROVE_H_MAX =  0.28F;   // stays well clear of the Autumnal Taiga (humidity 0.37 and up)
    private static final float GROVE_C_MIN = -0.15F;

    // ---- Sahel: the dry belt where savanna meets desert. Vanilla savanna ends at temperature 0.55 and desert starts there,
    // so a band straddling 0.55 (dry side only, humidity under -0.10 is savanna) is exactly where the two would touch.
    // Widen the temperature band for a broader Sahel; raise SAHEL_H_MAX toward 0 to let it creep into wetter ground.
    private static final float SAHEL_T_MIN = 0.47F, SAHEL_T_MAX = 0.63F;
    private static final float SAHEL_H_MAX = -0.08F;
    private static final float SAHEL_C_MIN = 0.0F;        // inland only, so beaches and shores stay vanilla
    private static final float SAHEL_MAX_LIFT = 0.30F;    // low, open ground; mountains in this climate stay as they are

    // ---- Miombo Woodland: the open woodland belt between jungle (humidity above 0.10) and savanna (below -0.10), in the
    // humidity gap where vanilla puts ordinary forest. Widen the humidity band for a broader belt.
    private static final float MIOMBO_T_MIN = 0.22F, MIOMBO_T_MAX = 0.52F;
    private static final float MIOMBO_H_MIN = -0.12F, MIOMBO_H_MAX = 0.08F;
    private static final float MIOMBO_C_MIN = 0.0F;
    private static final float MIOMBO_MAX_LIFT = 0.30F;

    // ---- Prairie Scrub: the dry, warm fringe of the plains, where grassland starts to thin out towards savanna and desert.
    // Widen the temperature band or raise PRAIRIE_H_MAX (towards -0.10) for more of it.
    private static final float PRAIRIE_T_MIN = 0.02F, PRAIRIE_T_MAX = 0.22F;
    private static final float PRAIRIE_H_MAX = -0.22F;
    private static final float PRAIRIE_C_MIN = 0.0F;
    private static final float PRAIRIE_MAX_LIFT = 0.30F;

    // ---- Monsoon Forest: the hot, very wet end of the map, where vanilla puts desert at every humidity ----
    private static final float MONSOON_T_MIN = 0.55F;
    private static final float MONSOON_H_MIN = 0.10F;
    private static final float MONSOON_C_MIN = 0.0F;
    private static final float MONSOON_MAX_LIFT = 0.30F;

    // ---- Foothill tiers: the lower slopes under each highland (same climate and erosion box, but lower ground) ----
    // Moraine Hills sit under the Adirondacks, Piedmont under the Appalachians.
    private static final float FOOTHILL_DEPTH = 0.10F;   // how far below the highland's own limit the foothill tier reaches

    // ---- Mirror Mire: strictly inside the Blue Grove box, leaving a ring of grove around it ----
    private static final float MIRE_T_MIN = -0.77F, MIRE_T_MAX = -0.58F;
    private static final float MIRE_H_MIN =  0.14F, MIRE_H_MAX =  0.20F;
    private static final float MIRE_C_MIN =  0.03F;
    private static final float MIRE_E_MIN =  0.05F;   // flat ground only
    private static final float MIRE_W_MIN =  0.27F;   // keeps it away from rivers

    // ---- Karst Jungle: warm, wet lowland jungle on its weirdness side (terrain: karst_boost.json, whose masks match these limits).
    // It is checked before the Andean and Matorral hills, because the towers lift the ground high enough to qualify for them.
    private static final float KARST_T_MIN = 0.24F, KARST_T_MAX = 0.56F;
    private static final float KARST_H_MIN = 0.28F;
    private static final float KARST_C_MIN = 0.12F;
    private static final float KARST_E_MIN = -0.28F, KARST_E_MAX = 0.50F;
    private static final float KARST_W_MIN = 0.20F;

    // ---- Fjord Coast: the cold coast (terrain: fjord_boost.json). Checked first of the cold special biomes.
    private static final float FJORD_T_MIN = -0.42F, FJORD_T_MAX = -0.27F;   // exactly vanilla's COLD ocean band (-0.45..-0.15); frozen ocean (colder) never gets a fjord
    private static final float FJORD_C_MIN = -0.14F, FJORD_C_MAX = -0.08F;   // a slice of coast only: from the cold ocean edge to just inland of the beach

    // ---- Joshua Tree Mesa: hot, dry, inland; only the flat tops of the mesas (terrain: joshua_boost.json), which the Sahel
    // (low ground, lift at most 0.30) never reaches. Checked before the Sahel.
    // Joshua Tree Mesa: the climate of vanilla's plain badlands (hot, arid, inland), hotter than the Andean band (which ends at 0.55)
    // so the two never compete. Only plain badlands are replaced (see allowed()); eroded and wooded badlands stay vanilla.
    private static final float JOSHUA_T_MIN = 0.58F;
    private static final float JOSHUA_H_MAX = -0.10F;
    private static final float JOSHUA_C_MIN = 0.10F;

    // ---- Cranberry Bog: cool, wet, flat lowland on the plain (negative weirdness) side ----
    private static final float BOG_T_MIN = -0.40F, BOG_T_MAX = -0.12F;
    private static final float BOG_H_MIN = 0.30F;
    private static final float BOG_C_MIN = 0.0F, BOG_C_MAX = 0.45F;
    private static final float BOG_E_MIN = 0.62F;   // the flattest ground only
    private static final float BOG_W_MAX = 0.0F;
    private static final float BOG_MAX_LIFT = 0.22F;

    private static final Map<BiomeSource, Map<ResourceKey<Biome>, Holder<Biome>>> CACHE = new ConcurrentHashMap<>();
    /** The island noise of one world's sampler (found once, by looking through the sampler's density function). */
    private record IslandNoise(Climate.Sampler sampler, DensityFunction.NoiseHolder noise, DensityFunction.NoiseHolder kind) {}
    private static final Map<Integer, IslandNoise> ISLAND_NOISES = new ConcurrentHashMap<>();

    /** Rivers and cave biomes are always kept as they are (checked before the climate is even sampled). */
    public static boolean keeps(Holder<Biome> chosen) {
        return chosen.is(Biomes.RIVER) || chosen.is(Biomes.FROZEN_RIVER) || chosen.is(Biomes.LUSH_CAVES)
                || chosen.is(Biomes.DRIPSTONE_CAVES) || chosen.is(Biomes.DEEP_DARK);
    }

    /** How far the ground was lifted above the flat deep-ocean floor at this climate sample. */
    private static float liftOf(Climate.TargetPoint target, int blockY) {
        // depth = height gradient + terrain offset, so the offset tells us how far the floor was lifted.
        float offset = target.depth() / 10000.0F - (1.5F - (blockY + 64) * 3.0F / 384.0F);
        return offset - VANILLA_DEEP_OCEAN_OFFSET;
    }

    /**
     * The island noise (novamterram:island, as island_noise.json reads it) at a column. The sampler's density function holds the
     * world's own copy of that noise; it is looked up once per sampler. NaN when it cannot be found (nothing then counts as crater).
     */
    private static float islandNoiseAt(Climate.Sampler sampler, int quartX, int quartZ) {
        IslandNoise known = islandNoises(sampler);
        if (known.noise() == null) return Float.NaN;
        return (float) known.noise().getValue(quartX * 4.0D, 0.0D, quartZ * 4.0D);
    }

    /** The island kind (island_kind.json) at a column; NaN when it cannot be found. */
    private static float islandKindAt(Climate.Sampler sampler, int quartX, int quartZ) {
        IslandNoise known = islandNoises(sampler);
        if (known.kind() == null) return Float.NaN;
        return (float) known.kind().getValue(quartX * 4.0D, 0.0D, quartZ * 4.0D);
    }

    private static IslandNoise islandNoises(Climate.Sampler sampler) {
        int id = System.identityHashCode(sampler);
        IslandNoise known = ISLAND_NOISES.get(id);
        if (known == null || known.sampler() != sampler) {
            DensityFunction.NoiseHolder[] found = new DensityFunction.NoiseHolder[2];
            sampler.depth().mapAll(new DensityFunction.Visitor() {
                @Override
                public DensityFunction apply(DensityFunction function) {
                    return function;
                }

                @Override
                public DensityFunction.NoiseHolder visitNoise(DensityFunction.NoiseHolder holder) {
                    if (found[0] == null && holder.noiseData().is(ISLAND_NOISE)) found[0] = holder;
                    if (found[1] == null && holder.noiseData().is(KIND_NOISE)) found[1] = holder;
                    return holder;
                }
            });
            if (ISLAND_NOISES.size() > 16) ISLAND_NOISES.clear();
            known = new IslandNoise(sampler, found[0], found[1]);
            ISLAND_NOISES.put(id, known);
        }
        return known;
    }

    /**
     * Vanilla pairs each ocean with the land of the same temperature band, so temperate land sits beside plain ocean and warm land
     * beside lukewarm. Here the oceans run one step warmer in the two middle bands: temperate land borders lukewarm ocean, warm
     * land borders warm ocean (hot land already did), and cold and frozen land keep cold and frozen ocean.
     */
    private static Holder<Biome> warmerOcean(BiomeSource source, Holder<Biome> chosen) {
        ResourceKey<Biome> warmer = chosen.is(Biomes.OCEAN) ? Biomes.LUKEWARM_OCEAN
                : chosen.is(Biomes.DEEP_OCEAN) ? Biomes.DEEP_LUKEWARM_OCEAN
                : chosen.is(Biomes.LUKEWARM_OCEAN) || chosen.is(Biomes.DEEP_LUKEWARM_OCEAN) ? Biomes.WARM_OCEAN
                : null;
        if (warmer == null) return chosen;
        Holder<Biome> found = lookup(source, warmer);
        return found == null ? chosen : found;
    }

    /**
     * The Ember Caverns lie under every wet volcanic island (the shore, the cloud-forest hills and the caldera): any underground cell
     * (depth at least 0.25, where vanilla's own cave biomes begin at 0.2) below land that is part of such an island. The island is
     * found the way the island biomes are: continentalness in the island band, a wet island kind and island noise above the shelf.
     */
    private static Holder<Biome> emberUnderVolcano(BiomeSource source, Holder<Biome> vanillaChoice, Climate.TargetPoint target,
                                                   Climate.Sampler sampler, int quartX, int quartZ) {
        if (target.depth() / 10000.0F < 0.25F || vanillaChoice.is(Biomes.DEEP_DARK)) return null;
        float c = target.continentalness() / 10000.0F;
        if (c < ISLAND_C_MIN || c > ISLAND_C_MAX || target.temperature() / 10000.0F < DRY_MIN_TEMP) return null;
        if (!Config.ENABLE_CALDERA_GROTTO.get() || !Config.ENABLE_CAVE_BIOMES.get() || !Config.ENABLE_EMBER_CAVERNS.get() || !Config.ENABLE_NEW_BIOMES.get()) return null;
        float kind = islandKindAt(sampler, quartX, quartZ);
        float noise = islandNoiseAt(sampler, quartX, quartZ);
        if (Float.isNaN(kind) || Float.isNaN(noise) || kind < KIND_EDGE || 0.7F * noise + 1.6F * (c + 0.78F) < 0.0F) return null;
        return lookup(source, NTBiomes.EMBER_CAVERNS);
    }

    /** One of the biomes the source can place, or null. */
    /**
     * The Cloud Forest is a very rare variant of the ordinary jungle, the way the windswept savanna is of the savanna: patches of
     * jungle where the (slow) island-kind noise is at its very top, about one jungle in twenty.
     */
    private static Holder<Biome> cloudOverJungle(BiomeSource source, Holder<Biome> vanillaChoice, Climate.Sampler sampler, int quartX, int quartZ) {
        if (!vanillaChoice.is(Biomes.JUNGLE) || !Config.ENABLE_CLOUD_FOREST.get() || !Config.ENABLE_NEW_BIOMES.get()) return null;
        float kind = islandKindAt(sampler, quartX, quartZ);
        if (Float.isNaN(kind) || kind < CLOUD_MIN_KIND) return null;
        return lookup(source, NTBiomes.CLOUD_FOREST);
    }

    private static Holder<Biome> lookup(BiomeSource source, ResourceKey<Biome> key) {
        Map<ResourceKey<Biome>, Holder<Biome>> known = CACHE.computeIfAbsent(source, s -> new ConcurrentHashMap<>());
        Holder<Biome> holder = known.get(key);
        if (holder != null) return holder;
        for (Holder<Biome> candidate : source.possibleBiomes()) {
            if (candidate.is(key)) {
                known.put(key, candidate);
                return candidate;
            }
        }
        return null;
    }

    public static Holder<Biome> apply(BiomeSource source, Holder<Biome> vanillaChoice, Climate.TargetPoint target, int blockY,
                                      Climate.Sampler sampler, int quartX, int quartZ) {
        Holder<Biome> cloud = cloudOverJungle(source, vanillaChoice, sampler, quartX, quartZ);
        if (cloud != null) return cloud;
        Holder<Biome> ember = emberUnderVolcano(source, vanillaChoice, target, sampler, quartX, quartZ);
        if (ember != null) return ember;
        if (keeps(vanillaChoice)) return vanillaChoice;
        Holder<Biome> chosen = Config.ENABLE_OCEAN_CLIMATES.get() ? warmerOcean(source, vanillaChoice) : vanillaChoice;

        float lift = liftOf(target, blockY);
        float continentalness = target.continentalness() / 10000.0F;
        // only the island band needs the island noise (the crater test), so it is read only there
        boolean inBand = continentalness >= ISLAND_C_MIN && continentalness <= ISLAND_C_MAX;
        float island = inBand && lift >= SHORE_TOP_LIFT ? islandNoiseAt(sampler, quartX, quartZ) : Float.NaN;
        float kind = inBand && lift >= ISLAND_SHORE_LIFT ? islandKindAt(sampler, quartX, quartZ) : Float.NaN;

        ResourceKey<Biome> wanted = pick(lift,
                target.temperature() / 10000.0F, target.humidity() / 10000.0F,
                continentalness, target.erosion() / 10000.0F,
                target.weirdness() / 10000.0F, island, kind);
        if (wanted == null) return chosen;
        if (wanted.equals(NTBiomes.JOSHUA_TREE_MESA) && !allowed(wanted, chosen)) {
            // not badlands here: the ground goes to whatever else would have taken it (Sahel, Matorral and so on)
            wanted = pick(false, lift,
                    target.temperature() / 10000.0F, target.humidity() / 10000.0F,
                    target.continentalness() / 10000.0F, target.erosion() / 10000.0F,
                    target.weirdness() / 10000.0F, island, kind);
            if (wanted == null) return chosen;
        }
        // The transitional biomes only ever replace the vanilla biomes they are meant to blend (never swamp, beach, etc.).
        if (!allowed(wanted, chosen)) return chosen;

        // possibleBiomes only holds our biomes in the Overworld, so other dimensions are untouched.
        Holder<Biome> holder = lookup(source, wanted);
        return holder == null ? chosen : holder;
    }

    /** True when the biome vanilla chose is one this special biome is allowed to take over. */
    private static boolean allowed(ResourceKey<Biome> wanted, Holder<Biome> chosen) {
        if (wanted.equals(NTBiomes.SAHEL)) {
            return chosen.is(Biomes.SAVANNA) || chosen.is(Biomes.DESERT) || chosen.is(Biomes.SAVANNA_PLATEAU);
        }
        if (wanted.equals(NTBiomes.MIOMBO_WOODLAND)) {
            return chosen.is(Biomes.FOREST) || chosen.is(Biomes.SAVANNA);
        }
        if (wanted.equals(NTBiomes.MONSOON_FOREST)) {
            return chosen.is(Biomes.DESERT);
        }
        if (wanted.equals(NTBiomes.MORAINE_HILLS) || wanted.equals(NTBiomes.PIEDMONT)) {
            // vanilla woods, taiga and plains only: never another Novam Terram biome, rivers, beaches or swamps
            boolean vanilla = chosen.unwrapKey().map(k -> k.location().getNamespace().equals("minecraft")).orElse(false);
            return vanilla && (chosen.is(net.minecraft.tags.BiomeTags.IS_FOREST) || chosen.is(net.minecraft.tags.BiomeTags.IS_TAIGA)
                    || chosen.is(Biomes.PLAINS) || chosen.is(Biomes.SNOWY_PLAINS) || chosen.is(Biomes.SUNFLOWER_PLAINS));
        }
        if (wanted.equals(NTBiomes.KARST_JUNGLE)) {
            return chosen.is(net.minecraft.tags.BiomeTags.IS_JUNGLE) || chosen.is(NTBiomes.RAINFOREST);
        }
        if (wanted.equals(NTBiomes.JOSHUA_TREE_MESA)) {
            return chosen.is(Biomes.BADLANDS);
        }
        if (wanted.equals(NTBiomes.FJORD_COAST)) {
            // any vanilla land or beach in the thin cold-coast slice (vanilla puts plain beaches, not snowy ones, beside cold ocean),
            // so the terrain and the biome always agree and the channels open straight into the sea
            boolean vanilla = chosen.unwrapKey().map(k -> k.location().getNamespace().equals("minecraft")).orElse(false);
            return vanilla && !chosen.is(net.minecraft.tags.BiomeTags.IS_OCEAN) && !chosen.is(net.minecraft.tags.BiomeTags.IS_DEEP_OCEAN)
                    && !chosen.is(Biomes.MUSHROOM_FIELDS);
        }
        if (wanted.equals(NTBiomes.CRANBERRY_BOG)) {
            // vanilla land (and the cold beaches and shores of the fjord): never our own biomes, rivers or deep water
            boolean vanilla = chosen.unwrapKey().map(k -> k.location().getNamespace().equals("minecraft")).orElse(false);
            return vanilla && !chosen.is(net.minecraft.tags.BiomeTags.IS_OCEAN) && !chosen.is(net.minecraft.tags.BiomeTags.IS_DEEP_OCEAN)
                    && !chosen.is(Biomes.MUSHROOM_FIELDS);
        }
        if (wanted.equals(NTBiomes.PRAIRIE_SCRUB)) {
            return chosen.is(Biomes.PLAINS) || chosen.is(Biomes.SUNFLOWER_PLAINS) || chosen.is(Biomes.SAVANNA)
                    || chosen.is(NTBiomes.MYRTLE_FIELDS);
        }
        return true;
    }

    /** Returns the special biome for this climate, or null to leave the normal choice. */
    static ResourceKey<Biome> pick(float lift, float t, float h, float c, float e, float w, float island, float kind) {
        return pick(true, lift, t, h, c, e, w, island, kind);
    }

    /** @param joshua false leaves out the Joshua Tree Mesa, for ground where vanilla chose something other than plain badlands. */
    static ResourceKey<Biome> pick(boolean joshua, float lift, float t, float h, float c, float e, float w, float island, float kind) {
        if (c >= ISLAND_C_MIN && c <= ISLAND_C_MAX) {
            if (lift < ISLAND_SHORE_LIFT) return null;
            boolean wet, dry;
            if (Float.isNaN(kind)) {   // the kind noise was not found: the old climate rule keeps the islands working
                wet = t >= TROPICAL_MIN_TEMP && h >= TROPICAL_MIN_HUMIDITY;
                dry = t >= DRY_MIN_TEMP && h <= DRY_MAX_HUMIDITY;
            } else {
                wet = t >= DRY_MIN_TEMP && kind >= KIND_EDGE;
                dry = t >= DRY_MIN_TEMP && kind <= -KIND_EDGE;
            }
            if (wet && Config.ENABLE_CALDERA_GROTTO.get()) {
                // the volcano, from the sea inwards: white-sand shore, cloud-forest hills and rim, the caldera in the middle only
                if (lift < SHORE_TOP_LIFT) {
                    return Config.ENABLE_WHITESAND_SHORE.get() ? NTBiomes.WHITESAND_SHORE : NTBiomes.CALDERA_GROTTO;
                }
                if (!Config.ENABLE_VOLCANIC_JUNGLE.get()) return NTBiomes.CALDERA_GROTTO;
                boolean whole = Float.isNaN(kind) || (kind >= CALDERA_MIN_KIND && t >= CALDERA_MIN_TEMP);
                float coord = 0.7F * island + 1.6F * (c + 0.78F);
                if (coord >= CRATER_MIN_COORD && whole) return NTBiomes.CALDERA_GROTTO;
                return NTBiomes.VOLCANIC_JUNGLE;
            }
            // (with the wet islands switched off, they fall back to Aegean so the land is not left bare)
            if (!(dry || wet) || !Config.ENABLE_AEGEAN.get()) return null;
            boolean maquis = lift >= ISLAND_CENTRE_LIFT && Config.ENABLE_MAQUIS.get();
            return maquis ? NTBiomes.MAQUIS : NTBiomes.AEGEAN;
        }

        if (Config.ENABLE_KARST_JUNGLE.get() && c >= KARST_C_MIN && t >= KARST_T_MIN && t <= KARST_T_MAX && h >= KARST_H_MIN
                && e >= KARST_E_MIN && e <= KARST_E_MAX && w >= KARST_W_MIN) {
            return NTBiomes.KARST_JUNGLE;
        }
        if (Config.ENABLE_FJORD_COAST.get() && c >= FJORD_C_MIN && c <= FJORD_C_MAX && t >= FJORD_T_MIN && t <= FJORD_T_MAX) {
            return NTBiomes.FJORD_COAST;
        }
        if (joshua && Config.ENABLE_JOSHUA_TREE_MESA.get() && c >= JOSHUA_C_MIN && t >= JOSHUA_T_MIN && h <= JOSHUA_H_MAX) {
            return NTBiomes.JOSHUA_TREE_MESA;
        }
        if (Config.ENABLE_CRANBERRY_BOG.get() && lift <= BOG_MAX_LIFT && c >= BOG_C_MIN && c <= BOG_C_MAX && e >= BOG_E_MIN
                && t >= BOG_T_MIN && t <= BOG_T_MAX && h >= BOG_H_MIN && w <= BOG_W_MAX) {
            return NTBiomes.CRANBERRY_BOG;
        }

        if (Config.ENABLE_MATORRAL_HILLS.get() && lift >= MATORRAL_MIN_LIFT && c >= ANDEAN_C_MIN && e <= MATORRAL_E_MAX
                && t >= ANDEAN_T_MIN && t <= ANDEAN_T_MAX && h >= MATORRAL_H_MIN
                && !(h >= ANDEAN_H_MIN && e <= ANDEAN_E_MAX && lift >= ANDEAN_MIN_LIFT)) {
            return NTBiomes.MATORRAL_HILLS;
        }

        if (c >= ANDEAN_C_MIN && e <= ANDEAN_E_MAX && t >= ANDEAN_T_MIN && t <= ANDEAN_T_MAX && h >= ANDEAN_H_MIN) {
            if (Config.ENABLE_ANDEAN_HILLS.get() && lift >= ANDEAN_MIN_LIFT) {
                return NTBiomes.ANDEAN_HILLS;
            }
            // lower ground in this climate is left to the vanilla biomes
        }

        if (Config.ENABLE_MONSOON_FOREST.get() && lift <= MONSOON_MAX_LIFT && c >= MONSOON_C_MIN
                && t >= MONSOON_T_MIN && h >= MONSOON_H_MIN) {
            return NTBiomes.MONSOON_FOREST;
        }

        if (Config.ENABLE_SAHEL.get() && lift <= SAHEL_MAX_LIFT && c >= SAHEL_C_MIN
                && t >= SAHEL_T_MIN && t <= SAHEL_T_MAX && h <= SAHEL_H_MAX) {
            return NTBiomes.SAHEL;
        }

        if (Config.ENABLE_MIOMBO_WOODLAND.get() && lift <= MIOMBO_MAX_LIFT && c >= MIOMBO_C_MIN
                && t >= MIOMBO_T_MIN && t <= MIOMBO_T_MAX && h >= MIOMBO_H_MIN && h <= MIOMBO_H_MAX) {
            return NTBiomes.MIOMBO_WOODLAND;
        }

        if (Config.ENABLE_PRAIRIE_SCRUB.get() && lift <= PRAIRIE_MAX_LIFT && c >= PRAIRIE_C_MIN
                && t >= PRAIRIE_T_MIN && t <= PRAIRIE_T_MAX && h <= PRAIRIE_H_MAX) {
            return NTBiomes.PRAIRIE_SCRUB;
        }

        if (Config.ENABLE_ADIRONDACK_HIGHLANDS.get() && lift >= ADIRONDACK_MIN_LIFT
                && c >= ADIRONDACK_C_MIN && e >= ADIRONDACK_E_MIN && e <= ADIRONDACK_E_MAX
                && t >= ADIRONDACK_T_MIN && t <= ADIRONDACK_T_MAX) {
            return NTBiomes.ADIRONDACK_HIGHLANDS;
        }

        if (Config.ENABLE_APPALACHIAN_HIGHLANDS.get() && lift >= APPALACHIAN_MIN_LIFT && w < OZARK_MAX_WEIRDNESS
                && h >= APPALACHIAN_H_MIN && c >= APPALACHIAN_C_MIN && e >= APPALACHIAN_E_MIN && e <= APPALACHIAN_E_MAX
                && t >= APPALACHIAN_T_MIN && t <= APPALACHIAN_T_MAX) {
            return NTBiomes.APPALACHIAN_HIGHLANDS;
        }

        if (Config.ENABLE_OZARK_FOREST.get() && h <= OZARK_H_MAX && lift >= OZARK_MIN_LIFT && w < OZARK_MAX_WEIRDNESS
                && c >= OZARK_C_MIN && e >= OZARK_E_MIN && e <= OZARK_E_MAX && t >= OZARK_T_MIN && t <= OZARK_T_MAX) {
            return NTBiomes.OZARK_FOREST;
        }

        // Foothill tiers: only the slopes of their own range. Each box is the FULL-STRENGTH core of that range's terrain boost
        // (the ramped edges of the boost are just vanilla hills), so the lift band below the highland limit is really its flank.
        if (Config.ENABLE_MORAINE_HILLS.get() && lift >= ADIRONDACK_MIN_LIFT - FOOTHILL_DEPTH && lift < ADIRONDACK_MIN_LIFT
                && c >= 0.22F && e >= -0.70F && e <= -0.20F && t >= -0.46F && t <= -0.34F) {
            return NTBiomes.MORAINE_HILLS;
        }
        if (Config.ENABLE_COASTAL_CHAPARRAL.get() && c >= CHAP_C_MIN && c <= CHAP_C_MAX
                && t >= CHAP_T_MIN && t <= CHAP_T_MAX && h <= CHAP_H_MAX) {
            return NTBiomes.COASTAL_CHAPARRAL;
        }

        if (!Config.ENABLE_BLUE_GROVE.get()) return null; // no grove means no mire either
        if (lift > GROVE_MAX_LIFT || c < GROVE_C_MIN || t < GROVE_T_MIN || t > GROVE_T_MAX || h < GROVE_H_MIN || h > GROVE_H_MAX) return null;

        boolean mire = Config.ENABLE_MIRROR_MIRE.get()
                && t >= MIRE_T_MIN && t <= MIRE_T_MAX && h >= MIRE_H_MIN && h <= MIRE_H_MAX
                && c >= MIRE_C_MIN && e >= MIRE_E_MIN && Math.abs(w) >= MIRE_W_MIN;
        return mire ? NTBiomes.MIRROR_MIRE : NTBiomes.BLUE_GROVE;
    }
}
