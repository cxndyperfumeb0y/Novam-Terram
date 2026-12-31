package net.candyperfumeboy.novamterram.worldgen.biome;

import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.aegean.AegeanFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.bayou.CypressBayouFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.bottomland.WillowBottomlandFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.carr.AlderCarrFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.cranberrybog.CranberryBogFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.fjord.FjordCoastFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.joshua.JoshuaTreeMesaFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.karst.KarstJungleFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.larchmuskeg.LarchMuskegFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.maquis.MaquisFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.miombo.MiomboFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.monsoon.MonsoonForestFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.moraine.MoraineHillsFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.piedmont.PiedmontFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.prairie.PrairieScrubFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.sahel.SahelFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.silverbirch.SilverbirchTaigaFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.volcanic.VolcanicIslandFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.whitesand.WhiteSandShoreFeatures;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.AquaticPlacements;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class NTBiomeFactory {

    public static void bootstrap(BootstrapContext<Biome> context) {
        HolderGetter<PlacedFeature> features = context.lookup(Registries.PLACED_FEATURE);
        HolderGetter<ConfiguredWorldCarver<?>> carvers = context.lookup(Registries.CONFIGURED_CARVER);

        context.register(NTBiomes.BLUE_GROVE,      createBlueGrove(features, carvers));
        context.register(NTBiomes.AEGEAN,           createAegean(features, carvers));
        context.register(NTBiomes.MAQUIS,           createMaquis(features, carvers));
        context.register(NTBiomes.HEATH,            createHeath(features, carvers));
        context.register(NTBiomes.ANDEAN_HILLS,     createAndeanHills(features, carvers));
        context.register(NTBiomes.MATORRAL_HILLS, createMatorralHills(features, carvers));
        context.register(NTBiomes.SAHEL, createSahel(features, carvers));
        context.register(NTBiomes.PRAIRIE_SCRUB, createPrairieScrub(features, carvers));
        context.register(NTBiomes.KARST_JUNGLE, createKarstJungle(features, carvers));
        context.register(NTBiomes.FJORD_COAST, createFjordCoast(features, carvers));
        context.register(NTBiomes.JOSHUA_TREE_MESA, createJoshuaTreeMesa(features, carvers));
        context.register(NTBiomes.CRANBERRY_BOG, createCranberryBog(features, carvers));
        context.register(NTBiomes.MIOMBO_WOODLAND, createMiomboWoodland(features, carvers));
        context.register(NTBiomes.RAINFOREST,       createRainforest(features, carvers));
        context.register(NTBiomes.CYPRESS_FEN,      createCypressFen(features, carvers));
        context.register(NTBiomes.MIRROR_MIRE,      createMirrorMire(features, carvers));
        context.register(NTBiomes.AUTUMNAL_TAIGA,   createAutumnalTaiga(features, carvers));
        context.register(NTBiomes.MYRTLE_FIELDS,    createMyrtleFields(features, carvers));
        context.register(NTBiomes.ROYAL_FOREST,     createRoyalForest(features, carvers));
        context.register(NTBiomes.SAFFRON_GROVE,    createSaffronGrove(features, carvers));
        context.register(NTBiomes.AMBER_SANDS,      createAmberSands(features, carvers));
        context.register(NTBiomes.FUNGAL_REACH,     createFungalReach(features, carvers));
        net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.registerBiomes(context, features, carvers);
        context.register(NTBiomes.CALDERA_GROTTO,   createCalderaGrotto(features, carvers));
        context.register(NTBiomes.BLUEBELL_WOODS,        createBluebellWoods(features, carvers));

        context.register(NTBiomes.COASTAL_CHAPARRAL,     createCoastalChaparral(features, carvers));

        context.register(NTBiomes.OZARK_FOREST,          createOzarkForest(features, carvers));
        context.register(NTBiomes.APPALACHIAN_HIGHLANDS, createAppalachianHighlands(features, carvers));
        context.register(NTBiomes.ADIRONDACK_HIGHLANDS,  createAdirondackHighlands(features, carvers));
        context.register(NTBiomes.CLOUD_FOREST,          createCloudForest(features, carvers));
        context.register(NTBiomes.VOLCANIC_JUNGLE,       createVolcanicJungle(features, carvers));
        context.register(NTBiomes.WHITESAND_SHORE,       createWhitesandShore(features, carvers));

        context.register(NTBiomes.RIVERINE_OASIS,        createRiverineOasis(features, carvers));
        context.register(NTBiomes.THAW_MEADOWS,          createThawMeadows(features, carvers));
        context.register(NTBiomes.SILVERBIRCH_TAIGA,     createSilverbirchTaiga(features, carvers));
        context.register(NTBiomes.LARCH_MUSKEG,          createLarchMuskeg(features, carvers));
        context.register(NTBiomes.BLACKWOOD_FOREST,      createBlackwoodForest(features, carvers));

        context.register(NTBiomes.MONSOON_FOREST,        createMonsoonForest(features, carvers));
        context.register(NTBiomes.MORAINE_HILLS,         createMoraineHills(features, carvers));
        context.register(NTBiomes.PIEDMONT,              createPiedmont(features, carvers));
        context.register(NTBiomes.WILLOW_BOTTOMLAND,     createWillowBottomland(features, carvers));
        context.register(NTBiomes.ALDER_CARR,            createAlderCarr(features, carvers));
    }

    // -------------------------------------------------------------------------
    // BASE BUILDERS
    // -------------------------------------------------------------------------

    /**
     * Shared generation base: default carvers, lakes, and ores.
     * All NT biomes build on this foundation.
     */
    private static BiomeGenerationSettings.Builder baseGen(
            HolderGetter<PlacedFeature> f,
            HolderGetter<ConfiguredWorldCarver<?>> c) {
        return baseGen(f, c, true);
    }

    /** {@code freeze} false leaves out the vanilla snow-and-ice pass, for a cold biome that places its own patchy snow and ice. */
    private static BiomeGenerationSettings.Builder baseGen(
            HolderGetter<PlacedFeature> f,
            HolderGetter<ConfiguredWorldCarver<?>> c, boolean freeze) {
        BiomeGenerationSettings.Builder gen = new BiomeGenerationSettings.Builder(f, c);
        BiomeDefaultFeatures.addDefaultCarversAndLakes(gen);
        BiomeDefaultFeatures.addDefaultCrystalFormations(gen);
        BiomeDefaultFeatures.addDefaultMonsterRoom(gen);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(gen);
        BiomeDefaultFeatures.addDefaultOres(gen);
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);   // sand, clay and gravel patches under shallow water, as in every vanilla land biome
        BiomeDefaultFeatures.addDefaultSprings(gen);
        if (freeze) {
            BiomeDefaultFeatures.addSurfaceFreezing(gen);
        }
        return gen;
    }

    /**
     * Shared mob spawn base: vanilla hostiles, farm animals, and cave ambient mobs.
     */
    private static MobSpawnSettings.Builder baseSpawns() {
        MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.commonSpawns(spawns);
        BiomeDefaultFeatures.farmAnimals(spawns);
        return spawns;
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    /** Adds features to one generation step, in the order written. */
    @SafeVarargs
    private static void add(BiomeGenerationSettings.Builder gen, Decoration step, ResourceKey<PlacedFeature>... placed) {
        for (ResourceKey<PlacedFeature> key : placed) {
            gen.addFeature(step, key);
        }
    }

    private static void spawn(MobSpawnSettings.Builder spawns, MobCategory category, EntityType<?> type,
                              int weight, int minGroup, int maxGroup) {
        spawns.addSpawn(category, new MobSpawnSettings.SpawnerData(type, weight, minGroup, maxGroup));
    }

    private static Biome.BiomeBuilder climate(boolean precipitation, float temperature, float downfall) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(precipitation)
                .temperature(temperature)
                .downfall(downfall);
    }

    private static BiomeSpecialEffects.Builder colors(int water, int waterFog, int fog, int sky, int grass, int foliage) {
        return new BiomeSpecialEffects.Builder()
                .waterColor(water)
                .waterFogColor(waterFog)
                .fogColor(fog)
                .skyColor(sky)
                .grassColorOverride(grass)
                .foliageColorOverride(foliage)
                .ambientMoodSound(net.minecraft.world.level.biome.AmbientMoodSettings.LEGACY_CAVE_SETTINGS);   // the cave murmurs vanilla biomes have
    }

    private static Music calmMusic(Holder<SoundEvent> sound) {
        return new Music(sound, 6000, 12000, true);
    }

    private static Biome biome(Biome.BiomeBuilder climate, BiomeSpecialEffects.Builder effects,
                               MobSpawnSettings.Builder spawns, BiomeGenerationSettings.Builder gen) {
        return climate
                .specialEffects(effects.build())
                .mobSpawnSettings(spawns.build())
                .generationSettings(gen.build())
                .build();
    }

    // -------------------------------------------------------------------------
    // BIOMES  (colors are: water, water fog, fog, sky, grass, foliage)
    // -------------------------------------------------------------------------

    private static Biome createAutumnalTaiga(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("slate"));
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Still tarns in the hollows between the ridges
        add(gen, Decoration.LAKES, NTPlacedFeatures.AUTUMNAL_TARN_PLACED);

        // Kept light on purpose: a few trees, a tidy floor, no particles
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.AUTUMNAL_FALLEN_LOG_PLACED,
                NTPlacedFeatures.AUTUMNAL_STUMP_PLACED,
                NTPlacedFeatures.AUTUMNAL_DEAD_BUSH,
                NTPlacedFeatures.AUTUMNAL_VEGETATION_PLACED,
                // trees: maples are the canopy, pines a minority, and one rare red giant
                NTPlacedFeatures.RED_MEGA_PLACED,
                NTPlacedFeatures.MAPLE_PLACED,
                NTPlacedFeatures.SMALL_PINE_PLACED,
                // ground cover
                NTPlacedFeatures.AUTUMNAL_LEAF_PILE_PLACED,
                NTPlacedFeatures.MUSHROOM_PATCH_PLACED,
                NTPlacedFeatures.AUTUMNAL_BRAMBLES_PLACED,
                NTPlacedFeatures.CHANTERELLE_PLACED,
                NTPlacedFeatures.AUTUMNAL_FLOWERS_PLACED,
                NTPlacedFeatures.AUTUMNAL_BOULDER_PLACED,
                NTPlacedFeatures.AUTUMNAL_PUMPKIN_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 10, 1, 4);
        spawn(spawns, MobCategory.CREATURE, NTEntities.BROWN_BEAR.get(), 6, 1, 2);
        spawn(spawns, MobCategory.CREATURE, NTEntities.FAUN.get(), 10, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 8, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.WOLF, 5, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 4, 2, 3);

        // Amber haze, a pale smoky sky, golden-olive grass and burnt-orange foliage;
        return biome(climate(true, 0.3f, 0.4f),
                colors(0x5E8E8A, 0x24312C, 0xE3CBA2, 0xC9B795, 0xB59A3A, 0xC97A22)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_OLD_GROWTH_TAIGA)), spawns, gen);
    }

    private static Biome createAmberSands(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();
        BiomeDefaultFeatures.desertSpawns(spawns);

        spawn(spawns, MobCategory.CREATURE, NTEntities.DESERT_FOX.get(), 10, 1, 3);

        add(gen, Decoration.SURFACE_STRUCTURES, NTPlacedFeatures.AMBER_DUNES_PLACED);   // first, so everything else sits on the dunes
        add(gen, Decoration.UNDERGROUND_ORES, NTPlacedFeatures.AMBER_COPPER_PLACED, NTPlacedFeatures.AMBER_GOLD_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.CLIFF_SPIKE_PLACED,
                NTPlacedFeatures.AMBER_HOODOO_PLACED,
                NTPlacedFeatures.AMBER_ARCH_PLACED,
                NTPlacedFeatures.AMBER_OASIS_PLACED,
                NTPlacedFeatures.AMBER_SANDS_VEGETATION_PLACED,
                NTPlacedFeatures.PETRIFIED_CACTUS_PLACED,
                NTPlacedFeatures.AMBER_SCRUB_PLACED,
                NTPlacedFeatures.GIANT_BONES_PLACED);

        return biome(climate(false, 2.0f, 0.0f),
                colors(0x43D5EE, 0x3E2723, 0xE9C58E, 0x8FB4E8, 0xC6A15B, 0xBA8B02)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_BADLANDS)),
                spawns, gen);
    }

    private static Biome createSaffronGrove(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("rhyolite"));
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Warm, dry, golden steppe: rolling terraced hills, crocus fields, hardy wildflowers and loose groves
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.SAFFRON_BOULDER_PLACED);
        add(gen, Decoration.LAKES, MiscOverworldPlacements.SPRING_WATER, NTPlacedFeatures.SAFFRON_OASIS_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.SAFFRON_ALMOND_PLACED,
                NTPlacedFeatures.SAFFRON_PISTACHIO_PLACED,
                NTPlacedFeatures.SAFFRON_POMEGRANATE_PLACED,
                NTPlacedFeatures.SAFFRON_CYPRESS_PLACED,
                NTPlacedFeatures.SAFFRON_VEGETATION_PLACED,
                NTPlacedFeatures.SAFFRON_CROCUS_FIELD_PLACED,
                NTPlacedFeatures.SAFFRON_FLOWERS_PLACED);

        // Steppe animals: wild herds and a few predators (not bears and parrots: this is open dry country)
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 8, 1, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.SHEEP, 12, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.HORSE, 8, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.DONKEY, 6, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.GOAT, 5, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 8, 2, 3);
        spawn(spawns, MobCategory.CREATURE, NTEntities.FAUN.get(), 8, 1, 3);
        spawn(spawns, MobCategory.CREATURE, NTEntities.DESERT_FOX.get(), 6, 1, 3);

        // A high mountain valley: soft golden haze, clear sky, sunlit olive-green grass and foliage
        return biome(climate(true, 0.7f, 0.4f),
                colors(0x4FA3B5, 0x1D3B44, 0xEFE6CC, 0x8FB6E6, 0xA2C45E, 0x86A843)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_FOREST)),
                spawns, gen);
    }

    /**
     * The Fungal Reach is the cave that lies under the mushroom islands (update 140), and only there: mycelium and podzol
     * floors, a ceiling of mycelium and shroomlight hung with roots, and the island mushrooms grown smaller and closer together.
     * Nothing here is placed by sky, so no particles and no surface trees.
     */
    private static Biome createFungalReach(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers, false);
        MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.commonSpawns(spawns);

        for (ResourceKey<PlacedFeature> key : net.candyperfumeboy.novamterram.worldgen.biome.features.mushroomfields.MushroomFieldsFeatures.CAVE_FEATURES) {
            gen.addFeature(Decoration.VEGETAL_DECORATION, key);
        }

        return biome(climate(false, 0.9f, 1.0f),
                colors(0x5B4BA8, 0x1B1236, 0x2A1E4A, 0x7D6FB8, 0x6E5BA0, 0x5B7F5B)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_LUSH_CAVES)),
                spawns, gen);
    }

    private static Biome createMyrtleFields(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("travertine"));
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.MYRTLE_TALL_GRASS,
                NTPlacedFeatures.MYRTLE_MELON,
                NTPlacedFeatures.MYRTLE_GRASS_PLACED,
                NTPlacedFeatures.MYRTLE_FLOWERS_PLACED,
                NTPlacedFeatures.MYRTLE_TREES_PLACED,
                NTPlacedFeatures.MYRTLE_LEAF_PILE_PLACED,
                NTPlacedFeatures.RED_MYRTLE_LEAF_PILE_PLACED,
                NTPlacedFeatures.PURPLE_MYRTLE_LEAF_PILE_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 12, 1, 5);
        spawn(spawns, MobCategory.CREATURE, NTEntities.BROWN_BEAR.get(), 8, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 15, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.BEE, 5, 1, 2);

        return biome(climate(true, 0.6f, 0.85f),
                colors(0x4A90C8, 0x123B5A, 0xDCE4EE, 0x86B3F0, 0x7CC464, 0x6CB85A)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_MEADOW)),
                spawns, gen);
    }

    private static Biome createRoyalForest(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("serpentinite"));
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.ROYAL_TALL_GRASS,
                NTPlacedFeatures.PAULOWNIA_TREE_PLACED,
                NTPlacedFeatures.ROYAL_FLOWER_PATCH_PLACED,
                NTPlacedFeatures.IRIS_PLACED,
                NTPlacedFeatures.BLEEDING_HEART_PLACED,
                NTPlacedFeatures.SILVER_SAGE_PLACED,
                NTPlacedFeatures.PAULOWNIA_LEAF_PILE_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, MiscOverworldPlacements.FOREST_ROCK);
        add(gen, Decoration.LAKES,
                MiscOverworldPlacements.SPRING_WATER,
                NTPlacedFeatures.HEATH_POND_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.BROWN_BEAR.get(), 8, 1, 2);
        spawn(spawns, MobCategory.CREATURE, NTEntities.FAUN.get(), 15, 1, 4);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 15, 1, 6);

        return biome(climate(true, 0.65f, 0.95f),
                colors(0x43D5EE, 0x1F2A38, 0xDDD3F2, 0xAFB5FF, 0x4FA88A, 0x358B78)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_CHERRY_GROVE)),
                spawns, gen);
    }

    /**
     * Update 166: the Caldera is the heart of the volcano. Black basalt and tuff, lava lakes and pools, scoria cones, fumaroles and
     * obsidian; the lush grotto is only a few green oases in the ash (moss, ferns, lush-cave plants and a few trees round the water).
     */
    private static Biome createCalderaGrotto(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("rhyolite"));
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.PERIDOT_SPRING_PLACED);
        add(gen, Decoration.LAKES, VolcanicIslandFeatures.CRATER_LAVA_LAKES, VolcanicIslandFeatures.CRATER_LAKES);
        add(gen, Decoration.LOCAL_MODIFICATIONS, VolcanicIslandFeatures.CRATER_CONES,
                VolcanicIslandFeatures.CRATER_LAVA_POOLS, VolcanicIslandFeatures.CRATER_COLUMNS);
        add(gen, Decoration.VEGETAL_DECORATION,
                VolcanicIslandFeatures.CRATER_LAVA_ROCK,
                NTPlacedFeatures.CALDERA_SPIKE_PLACED,
                NTPlacedFeatures.OBSIDIAN_COLUMN_PLACED,
                NTPlacedFeatures.GEOTHERMAL_VENT_PLACED,
                VolcanicIslandFeatures.CRATER_FUMAROLES,
                NTPlacedFeatures.GROTTO_VEGETATION_PLACED,
                NTPlacedFeatures.GROTTO_TREE_PLACED);
        BiomeDefaultFeatures.addLushCavesVegetationFeatures(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();

        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.TROPICAL_FISH, 30, 4, 8);
        spawn(spawns, MobCategory.CREATURE, EntityType.PARROT, 12, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.OCELOT, 8, 1, 2);

        return biome(climate(true, 1.1f, 0.6f),
                colors(0x2FBFB0, 0x0B3A33, 0xB9856A, 0x9DB8D8, 0x5AA040, 0x4A8F3E)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_JUNGLE)),
                spawns, gen);
    }

    private static Biome createBlueGrove(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("slate"));
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.VEGETAL_DECORATION, NTPlacedFeatures.BLUE_GROVE_LARGE_FERN);
        add(gen, Decoration.LAKES, MiscOverworldPlacements.SPRING_WATER, NTPlacedFeatures.BLUE_POOL_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.SILVER_FOX_DEN_PLACED,   // before the trees, so it gets a clear spot
                NTPlacedFeatures.MEGA_BLUE_ELDER_PLACED_KEY,    // the super rare elder first of all
                NTPlacedFeatures.MEGA_BLUE_SPRUCE_PLACED_KEY,   // the giants first, so they get their space
                NTPlacedFeatures.BLUESPRUCE_TAIGA_PLACED_KEY,
                NTPlacedFeatures.BLUE_SPRUCE_SHRUB_PLACED,
                NTPlacedFeatures.BLUE_SNAG_PLACED,
                NTPlacedFeatures.BLUE_STUMP_PLACED,
                NTPlacedFeatures.BLUE_BOULDER_FIELD_PLACED,
                NTPlacedFeatures.BLUE_MUSHROOM_PLACED,
                NTPlacedFeatures.BLUE_FROST_SPRUCE_PLACED,
                NTPlacedFeatures.BLUE_ASPEN_PLACED,
                NTPlacedFeatures.BLUE_RHODODENDRON_PLACED,
                NTPlacedFeatures.BLUE_FERN_PLACED,
                NTPlacedFeatures.BLUE_GROVE_GRASS_PLACED,
                NTPlacedFeatures.BLUE_GROVE_FLOWER_PATCH_PLACED,
                NTPlacedFeatures.BLUE_GROVE_MEADOW_PLACED,
                NTPlacedFeatures.BLUE_FROST_MEADOW_PLACED,
                NTPlacedFeatures.BLUE_LUPINE_PLACED,
                NTPlacedFeatures.BLUE_GROVE_BERRIES_PLACED,
                NTPlacedFeatures.ASTER_PETALS_PLACED,
                NTPlacedFeatures.OXEYE_DAISY_PLACED);
        add(gen, Decoration.TOP_LAYER_MODIFICATION, NTPlacedFeatures.BLUE_GROVE_SNOW_PLACED_KEY, NTPlacedFeatures.BLUE_SNOW_BOUGHS_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.BLUE_ERRATIC_PLACED, NTPlacedFeatures.BLUE_MOSSY_ROCK_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION, NTPlacedFeatures.FALLEN_BLUE_LOG_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 10, 1, 4);
        spawn(spawns, MobCategory.MONSTER, EntityType.STRAY, 20, 2, 3);
        spawn(spawns, MobCategory.CREATURE, NTEntities.BROWN_BEAR.get(), 8, 1, 2);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SILVER_FOX.get(), 15, 4, 6);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 12, 2, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.WOLF, 10, 4, 4);

        return biome(climate(true, -0.2f, 0.4f),   // snowy: snow falls and ponds freeze
                colors(0x34568B, 0x101820, 0xC9DDEA, 0x8AB9D1, 0x718E82, 0x536D6B)   // a paler, mistier fog
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_GROVE)),
                spawns, gen);
    }

    private static Biome createHeath(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("gneiss"));
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Open, windswept moorland: a few lone trees, gorse and bracken scrub, mossy boulders
        add(gen, Decoration.LOCAL_MODIFICATIONS, MiscOverworldPlacements.FOREST_ROCK);
        add(gen, Decoration.VEGETAL_DECORATION,
                VegetationPlacements.TREES_PLAINS,
                NTPlacedFeatures.HEATH_GRASS_PLAIN,
                NTPlacedFeatures.HEATH_SCRUB_PLACED);
        add(gen, Decoration.LAKES,
                MiscOverworldPlacements.SPRING_WATER,
                NTPlacedFeatures.HEATH_POND_PLACED,
                NTPlacedFeatures.HEATH_BOG_POOL_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.HEATH_TOR_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.HEATH_WILDFLOWERS_PLACED,
                NTPlacedFeatures.HEATHER_PATCH_PLACED,
                NTPlacedFeatures.HEATHER_PETALS_PLACED,
                NTPlacedFeatures.LAVENDER_PATCH_PLACED,
                NTPlacedFeatures.HEATH_GRASS_PLACED,
                NTPlacedFeatures.ALLIUM_PATCH_PLACED,
                NTPlacedFeatures.HEATH_WATERLILY);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 6, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.HORSE, 100, 4, 6);
        spawn(spawns, MobCategory.CREATURE, EntityType.DONKEY, 25, 1, 2);

        return biome(climate(true, 0.5f, 0.5f),
                colors(0x5E7C8C, 0x232323, 0xC0D8FF, 0x78A7FF, 0x86A95A, 0x769B4B)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_MEADOW)),
                spawns, gen);
    }

    private static Biome createAegean(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Update 159: groves, cypresses, olive scrub, lavender and wildflowers, white outcrops and marble ruins (AegeanFeatures)
        add(gen, Decoration.LOCAL_MODIFICATIONS, AegeanFeatures.OUTCROPS, AegeanFeatures.RUINS);
        add(gen, Decoration.LOCAL_MODIFICATIONS, AegeanFeatures.SUNKEN_RUINS);
        add(gen, Decoration.VEGETAL_DECORATION,
                AquaticPlacements.WARM_OCEAN_VEGETATION,
                AegeanFeatures.REEF,
                AquaticPlacements.SEAGRASS_WARM,
                AquaticPlacements.SEA_PICKLE,
                AegeanFeatures.OLIVE_GROVES,
                AegeanFeatures.CYPRESSES,
                AegeanFeatures.SCRUB,
                AegeanFeatures.LAVENDER,
                AegeanFeatures.LAVENDER_PETALS,
                AegeanFeatures.WILDFLOWERS,
                AegeanFeatures.GRASS);

        spawn(spawns, MobCategory.WATER_CREATURE, EntityType.DOLPHIN, 12, 1, 3);
        spawn(spawns, MobCategory.WATER_CREATURE, EntityType.SQUID, 10, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.TURTLE, 18, 2, 4);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.TROPICAL_FISH, 45, 4, 8);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.PUFFERFISH, 14, 1, 3);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.COD, 12, 3, 6);
        spawn(spawns, MobCategory.CREATURE, EntityType.GOAT, 8, 1, 3);

        // the foliage is the grey-green of the olive leaves, so oak-leaved holm oaks and the olive trees read as one landscape
        return biome(climate(true, 0.8f, 0.4f),
                colors(0x3196C9, 0x052D3D, 0xC0D8FF, 0x88BBFF, 0xA0B258, 0x7E9C6B)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_FLOWER_FOREST)),
                spawns, gen);
    }

    private static Biome createMaquis(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Update 159: dense olive-leaf thickets, holm oaks, cypresses, lavender and wildflowers (MaquisFeatures)
        add(gen, Decoration.LOCAL_MODIFICATIONS, MaquisFeatures.OUTCROPS);
        add(gen, Decoration.VEGETAL_DECORATION,
                MaquisFeatures.THICKETS,
                MaquisFeatures.HOLM_OAKS,
                MaquisFeatures.CYPRESSES,
                MaquisFeatures.WILD_OLIVES,
                MaquisFeatures.LAVENDER,
                MaquisFeatures.LAVENDER_PETALS,
                MaquisFeatures.WILDFLOWERS,
                MaquisFeatures.GRASS);

        spawn(spawns, MobCategory.CREATURE, EntityType.OCELOT, 15, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.GOAT, 10, 1, 3);

        return biome(climate(true, 0.9f, 0.3f),
                colors(0x3196C9, 0x050533, 0xE7D9B1, 0x78A7FF, 0x7C9E50, 0x5E8A58)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_GROVE)),
                spawns, gen);
    }

    private static Biome createAndeanHills(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("gneiss"));
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Alpine tarns and fans of fallen rock, then the rest
        add(gen, Decoration.LAKES, NTPlacedFeatures.ANDEAN_TARN_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ANDEAN_TALUS_PLACED);
        add(gen, Decoration.SURFACE_STRUCTURES, NTPlacedFeatures.ANDEAN_SPIRE_PLACED_KEY, NTPlacedFeatures.ANDEAN_NEEDLE_PLACED_KEY,
                NTPlacedFeatures.ANDEAN_STUB_PLACED_KEY, NTPlacedFeatures.ANDEAN_TWIN_PLACED_KEY);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.ANDEAN_BEAR_CAVE_PLACED,
                NTPlacedFeatures.TUFF_BOULDER_PLACED,
                NTPlacedFeatures.ANDEAN_CAIRN_PLACED,
                NTPlacedFeatures.ANDEAN_GRASS_PLACED,
                NTPlacedFeatures.ANDEAN_VEGETATION_PLACED,
                NTPlacedFeatures.ANDEAN_QUENUA_PLACED,
                NTPlacedFeatures.ANDEAN_KRUMMHOLZ_PLACED,
                NTPlacedFeatures.ANDEAN_FLOWERS_PLACED,
                NTPlacedFeatures.ANDEAN_PUYA_PLACED,
                NTPlacedFeatures.ANDEAN_STREAM_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 6, 1, 3);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SPECTACLED_BEAR.get(), 8, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.GOAT, 25, 4, 6);
        spawn(spawns, MobCategory.CREATURE, EntityType.LLAMA, 25, 4, 6);
        // alpine climate — cold, misty highlands with precipitation (snow at elevation).

        return biome(climate(true, 0.25f, 0.3f),
                colors(0x3F76E4, 0x050533, 0xFFE4B5, 0x70B8FF, 0xadd57b, 0x6E914A)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_JAGGED_PEAKS)),
                spawns, gen);
    }

    /** Matorral: dry, aromatic shrubland on the lower slopes around the Andean Hills. Dense low bushes, a few stunted olives, broom, lavender and rosemary, granite tors and banded scarps. */
    private static Biome createMatorralHills(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.MATORRAL_TOR_PLACED, NTPlacedFeatures.MATORRAL_BOULDER_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.MATORRAL_SHRUB_PLACED,
                NTPlacedFeatures.MATORRAL_DOME_PLACED,
                NTPlacedFeatures.MATORRAL_UMBRELLA_PLACED,
                NTPlacedFeatures.MATORRAL_COLUMN_PLACED,
                NTPlacedFeatures.MATORRAL_SCRUB_PLACED,
                NTPlacedFeatures.MATORRAL_GRASS_PLACED,
                NTPlacedFeatures.MATORRAL_TALL_PLACED,
                NTPlacedFeatures.MATORRAL_FLOWERS_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 6, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.GOAT, 12, 3, 5);
        spawn(spawns, MobCategory.CREATURE, EntityType.LLAMA, 12, 3, 5);
        spawn(spawns, MobCategory.CREATURE, EntityType.HORSE, 8, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.DONKEY, 4, 1, 2);

        return biome(climate(false, 0.8f, 0.2f),
                colors(0x3F76E4, 0x050533, 0xF4E6C6, 0x70B8FF, 0xA6CB72, 0x6E914A),
                spawns, gen);
    }

    /** Sahel: the semi-arid belt between savanna and desert. Thin dry grass, drifted sand, scattered umbrella acacias and thorn scrub, rare baobabs. */
    private static Biome createSahel(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.SAHEL_BOULDER_PLACED, NTPlacedFeatures.SAHEL_MOUND_PLACED,
                NTPlacedFeatures.SAHEL_LOG_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.SAHEL_BAOBAB_PLACED,
                NTPlacedFeatures.SAHEL_UMBRELLA_PLACED,
                NTPlacedFeatures.SAHEL_SCRUB_PLACED,
                SahelFeatures.SAHEL_SHRUB_PLACED,
                NTPlacedFeatures.SAHEL_GRASS_PLACED,
                NTPlacedFeatures.SAHEL_TALL_PLACED,
                SahelFeatures.SAHEL_FLOWERS_PLACED);

        spawn(spawns, MobCategory.CREATURE, EntityType.CAMEL, 8, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.ARMADILLO, 8, 2, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.DONKEY, 6, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.HORSE, 5, 2, 4);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 4, 1, 2);

        return biome(climate(false, 1.3f, 0.0f),
                colors(0x4C9FB8, 0x1D4A5C, 0xE6D6A0, 0xA4B9E8, 0xB8B35E, 0xA3A24C),
                spawns, gen);
    }

    /** Prairie Scrub: the dry fringe of the plains. Bright tallgrass and bluestem, coneflowers and prairie clover, low oak thickets, a lone broad oak, potholes and sandstone buttes. */
    private static Biome createPrairieScrub(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.LAKES, PrairieScrubFeatures.PRAIRIE_POTHOLE_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.PRAIRIE_BUTTE_PLACED, NTPlacedFeatures.PRAIRIE_BOULDER_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                PrairieScrubFeatures.PRAIRIE_OAK_PLACED,
                NTPlacedFeatures.PRAIRIE_SHRUB_PLACED,
                NTPlacedFeatures.PRAIRIE_GRASS_PLACED,
                PrairieScrubFeatures.PRAIRIE_TALL_PLACED,
                NTPlacedFeatures.PRAIRIE_FLOWERS_PLACED);

        spawn(spawns, MobCategory.CREATURE, EntityType.HORSE, 8, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.DONKEY, 4, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.SHEEP, 8, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 8, 2, 3);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 5, 1, 3);

        return biome(climate(true, 0.8f, 0.2f),
                colors(0x3F7FD8, 0x0F2F66, 0xD8DCB8, 0x8EB7F5, 0x9BC24B, 0x6FA83F),
                spawns, gen);
    }

    /** Karst Jungle: limestone towers standing out of wet jungle, with sinkholes, mossy boulders and hanging vines. */
    private static Biome createKarstJungle(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();
        add(gen, Decoration.LAKES, KarstJungleFeatures.K_POOL_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, KarstJungleFeatures.K_SINKHOLE_PLACED, KarstJungleFeatures.K_BOULDER_PLACED, KarstJungleFeatures.K_MOSSY_PLACED,
                KarstJungleFeatures.K_ARCH_PLACED, KarstJungleFeatures.K_PINNACLE_PLACED);
        add(gen, Decoration.UNDERGROUND_DECORATION, KarstJungleFeatures.K_DRIPSTONE_PLACED, KarstJungleFeatures.K_LARGE_DRIPSTONE_PLACED, KarstJungleFeatures.K_LICHEN_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                // (the trees are added by KarstJungleFeatures: dipterocarp columns, strangler figs, understory and palms)
                KarstJungleFeatures.K_BUSH_PLACED,
                KarstJungleFeatures.K_TREE_FERN_PLACED,
                KarstJungleFeatures.K_FERNS_PLACED,
                KarstJungleFeatures.K_GRASS_PLACED,
                KarstJungleFeatures.K_BAMBOO_PLACED,
                KarstJungleFeatures.K_UNDERGROWTH_PLACED,
                KarstJungleFeatures.K_VINES_PLACED);
        spawn(spawns, MobCategory.CREATURE, EntityType.PARROT, 30, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.OCELOT, 4, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.PANDA, 2, 1, 2);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 8, 1, 4);
        return biome(climate(true, 0.9f, 0.9f),
                colors(0x2FA6B0, 0x0E4D55, 0xC0D8D0, 0x7FB8E8, 0x5DB82A, 0x3FA020),
                spawns, gen);
    }

    /** Fjord Coast: spruce and pine on steep cold cliffs above long flooded channels; mossy rock, tarns and snow patches. */
    private static Biome createFjordCoast(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();
        add(gen, Decoration.LAKES, FjordCoastFeatures.F_TARN_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, FjordCoastFeatures.F_ERRATIC_PLACED, FjordCoastFeatures.F_ROCK_PLACED,
                FjordCoastFeatures.F_MOSS_PLACED, FjordCoastFeatures.F_SNOW_PLACED, FjordCoastFeatures.F_STACK_PLACED);
        add(gen, Decoration.FLUID_SPRINGS, FjordCoastFeatures.F_WATERFALL_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                FjordCoastFeatures.F_SPRUCE_PLACED,
                FjordCoastFeatures.F_PINE_PLACED,
                FjordCoastFeatures.F_FROST_PLACED,
                FjordCoastFeatures.F_BIRCH_PLACED,
                FjordCoastFeatures.F_GRASS_PLACED,
                FjordCoastFeatures.F_FERNS_PLACED,
                FjordCoastFeatures.F_REEDS_PLACED,
                FjordCoastFeatures.F_KELP_PLACED);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 6, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 6, 2, 3);
        spawn(spawns, MobCategory.WATER_CREATURE, EntityType.SQUID, 4, 1, 3);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.SALMON, 20, 1, 5);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SEAL.get(), 8, 2, 5);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 4, 1, 3);
        return biome(climate(true, 0.2f, 0.7f),
                colors(0x2C7FA8, 0x123B5A, 0xCFE0EA, 0x9CC3E6, 0x7FA860, 0x5E8C55),
                spawns, gen);
    }

    /** Joshua Tree Mesa: flat-topped desert mesas with joshua trees, yucca-like scrub, buttes and a few cacti. */
    private static Biome createJoshuaTreeMesa(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();
        add(gen, Decoration.LOCAL_MODIFICATIONS, JoshuaTreeMesaFeatures.J_BUTTE_PLACED, JoshuaTreeMesaFeatures.J_ROCK_PLACED, JoshuaTreeMesaFeatures.J_BOULDER_PLACED,
                JoshuaTreeMesaFeatures.J_ARCH_PLACED, JoshuaTreeMesaFeatures.J_HOODOO_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                JoshuaTreeMesaFeatures.J_TREE_PLACED,
                JoshuaTreeMesaFeatures.J_TREE_SPARSE_PLACED,
                JoshuaTreeMesaFeatures.J_SAGUARO_PLACED,
                JoshuaTreeMesaFeatures.J_DEAD_BUSH_PLACED,
                JoshuaTreeMesaFeatures.J_CACTUS_PLACED,
                JoshuaTreeMesaFeatures.J_GRASS_PLACED,
                JoshuaTreeMesaFeatures.J_FLOWERS_PLACED,
                JoshuaTreeMesaFeatures.J_YUCCA_PLACED);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 8, 2, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.ARMADILLO, 6, 1, 2);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 3, 1, 3);
        return biome(climate(false, 1.6f, 0.0f),
                colors(0x3F76E4, 0x050533, 0xE8D8B0, 0x6EB1FF, 0xB5B467, 0xA5A855),
                spawns, gen);
    }

    /** Cranberry Bog: a cool, flat peat bog of cranberry mats, bog tea and hummocks, with a few stunted larches and snags. */
    private static Biome createCranberryBog(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();
        add(gen, Decoration.LAKES, CranberryBogFeatures.C_BOG_POOL_PLACED, CranberryBogFeatures.C_FEN_POOL_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, CranberryBogFeatures.C_LOG_PLACED, CranberryBogFeatures.C_MOSS_PLACED, CranberryBogFeatures.C_HUMMOCK_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                CranberryBogFeatures.C_LARCH_PLACED,
                CranberryBogFeatures.C_SNAG_PLACED,
                CranberryBogFeatures.C_CRANBERRY_PLACED,
                CranberryBogFeatures.C_HUCKLEBERRY_PLACED,
                CranberryBogFeatures.C_PLANTS_PLACED,
                CranberryBogFeatures.C_REEDS_PLACED);
        spawn(spawns, MobCategory.CREATURE, EntityType.FROG, 6, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 6, 2, 3);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 5, 1, 3);
        // the bog crawls with spiders, on top of the usual hostile mix
        spawn(spawns, MobCategory.MONSTER, EntityType.SPIDER, 60, 2, 4);
        spawn(spawns, MobCategory.MONSTER, EntityType.CAVE_SPIDER, 12, 1, 2);
        return biome(climate(true, 0.35f, 0.9f),
                colors(0x5A7F6A, 0x2A3A30, 0xB8C4B8, 0x9FB5C8, 0x7A8C4F, 0x5E7A40),
                spawns, gen);
    }

    /** Miombo Woodland: a dense, closed-canopy woodland of broad flat-crowned miombo trees, with granite inselbergs, termite mounds and grassy dambos. */
    private static Biome createMiomboWoodland(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Granite inselbergs and termite mounds stand out of the woodland; dambos (grassy, damp hollows) open up in it
        add(gen, Decoration.LAKES, MiomboFeatures.MIOMBO_DAMBO_POOL_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, MiomboFeatures.MIOMBO_INSELBERG_PLACED,
                NTPlacedFeatures.MIOMBO_LOG_PLACED, NTPlacedFeatures.MIOMBO_MOUND_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.MIOMBO_TREE_PLACED,
                MiomboFeatures.MIOMBO_ACACIA_PLACED,
                MiomboFeatures.MIOMBO_YOUNG_PLACED,
                NTPlacedFeatures.MIOMBO_SCRUB_PLACED,
                NTPlacedFeatures.MIOMBO_GROUND_PLACED,
                MiomboFeatures.MIOMBO_DAMBO_PLACED,
                NTPlacedFeatures.MIOMBO_TALL_PLACED,
                NTPlacedFeatures.MIOMBO_FLOWERS_PLACED);

        spawn(spawns, MobCategory.CREATURE, EntityType.HORSE, 6, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.DONKEY, 6, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 8, 2, 3);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 8, 1, 4);

        return biome(climate(true, 0.95f, 0.4f),
                colors(0x3E9EB5, 0x16465A, 0xDCCFA0, 0x9FC0F0, 0xA3B84A, 0x86A03C),
                spawns, gen);
    }

    private static Biome createRainforest(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("shale"));
        // No hostile mobs here: the thick canopy keeps the floor dark all day, so they would spawn in daylight
        MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder();

        // The trees, ferns, shrubs and blooms are added by RainforestFeatures (biome modifiers); this keeps the water, reeds and vines
        // Reeds along the banks and vines hanging over it all
        // (vines last, the same as the Cloud Forest and Riverine Oasis, or Minecraft refuses to load: "feature order cycle")
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.RAINFOREST_MELON,
                NTPlacedFeatures.RAINFOREST_WATERLILY,
                NTPlacedFeatures.RAINFOREST_GRASS_PLACED,
                NTPlacedFeatures.RAINFOREST_STREAM_PLACED,
                NTPlacedFeatures.RAINFOREST_SUGAR_CANE,
                NTPlacedFeatures.RAINFOREST_VINES_PLACED);

        // The wide rivers need something living in them
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 10, 1, 4);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.TROPICAL_FISH, 25, 4, 8);
        spawn(spawns, MobCategory.WATER_CREATURE, EntityType.SQUID, 8, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.PANDA, 5, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.OCELOT, 25, 3, 6);
        spawn(spawns, MobCategory.CREATURE, EntityType.PARROT, 10, 4, 8);

        return biome(climate(true, 0.95f, 0.9f),
                colors(0x2FA39A, 0x0F4A48, 0xBCD6C4, 0x7FB2F0, 0x6CB43E, 0x52A238)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_BAMBOO_JUNGLE)),
                spawns, gen);
    }

    private static Biome createCypressFen(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.LAKES, MiscOverworldPlacements.SPRING_WATER, NTPlacedFeatures.FEN_POOL_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.SUNKEN_LOG_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.CYPRESS_TREE_PLACED,
                NTPlacedFeatures.FEN_TUPELO_PLACED,
                NTPlacedFeatures.FEN_POND_CYPRESS_PLACED,
                NTPlacedFeatures.FEN_BUTTONBUSH_PLACED,
                NTPlacedFeatures.FEN_GHOST_TREES_PLACED,
                NTPlacedFeatures.FEN_KNEES_PLACED,
                NTPlacedFeatures.FEN_MANGROVE_PLACED,
                NTPlacedFeatures.FEN_MOSS_PLACED,
                NTPlacedFeatures.CYPRESS_WATERLILY,
                NTPlacedFeatures.CYPRESS_LILY_PLACED,
                CypressBayouFeatures.BAYOU_DEATHCAPS,
                CypressBayouFeatures.BAYOU_INKCAPS,
                CypressBayouFeatures.BAYOU_BIG_DEATHCAP,
                NTPlacedFeatures.CYPRESS_GRASS_PLACED,
                NTPlacedFeatures.FEN_REEDS_PLACED,
                NTPlacedFeatures.FEN_TALL_GRASS_PLACED,
                NTPlacedFeatures.FEN_FERN_PLACED,
                NTPlacedFeatures.FEN_FLOWERS_PLACED,
                NTPlacedFeatures.FEN_CANE_PLACED,
                CypressBayouFeatures.BAYOU_MOSS);   // last: the moss hangs from trees that must already stand

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 8, 1, 3);
        spawn(spawns, MobCategory.CREATURE, NTEntities.OWL.get(), 12, 1, 2);
        spawn(spawns, MobCategory.MONSTER, EntityType.BOGGED, 20, 4, 4);
        spawn(spawns, MobCategory.MONSTER, EntityType.SLIME, 15, 1, 1);
        spawn(spawns, MobCategory.CREATURE, EntityType.FROG, 50, 3, 5);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.COD, 15, 3, 5);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.SALMON, 8, 1, 3);

        return biome(climate(true, 0.8f, 0.9f),
                colors(0x5B6B35, 0x252E1A, 0xB5B898, 0xC2BC8F, 0x6C7B35, 0x4F6A2C)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_SWAMP)),
                spawns, gen);
    }

    private static Biome createMirrorMire(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        // no blanket freeze: part of the mire stays open black water, the rest is frozen in patches by MireFrost
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers, false);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("soapstone"));
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.MIRROR_WATERLILY);
        add(gen, Decoration.LAKES,
                MiscOverworldPlacements.SPRING_WATER,
                NTPlacedFeatures.HEATH_POND_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.SUNKEN_LOG_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.BLUE_GROVE_GRASS_PLACED,
                NTPlacedFeatures.BLUE_GROVE_FLOWER_PATCH_PLACED,
                NTPlacedFeatures.MIRROR_ICE_PLACED,
                NTPlacedFeatures.FROSTED_REEDS_PLACED);   // (the trees are now the silver aspens, snags and frost spruce of SwampFeatures's mire modifiers)

        spawn(spawns, MobCategory.MONSTER, EntityType.STRAY, 40, 4, 4);
        spawn(spawns, MobCategory.UNDERGROUND_WATER_CREATURE, EntityType.GLOW_SQUID, 10, 4, 6);
        spawn(spawns, MobCategory.CREATURE, EntityType.FROG, 20, 2, 4);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SILVER_FOX.get(), 10, 1, 2);

        return biome(climate(true, -0.05f, 1.0f).temperatureAdjustment(Biome.TemperatureModifier.FROZEN),
                colors(0x3D5E7A, 0x1A2A36, 0xDAE5EB, 0xA4C0D3, 0x94B0AF, 0x829E9D)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_SWAMP)),
                spawns, gen);
    }

    private static Biome createBluebellWoods(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("chalk"));
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.LOCAL_MODIFICATIONS,
                NTPlacedFeatures.BLUEBELL_BOULDER_PLACED,
                NTPlacedFeatures.BLUEBELL_POND_PLACED,
                NTPlacedFeatures.BLUEBELL_RUIN_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.GREAT_OAK_RING_PLACED,   // first, so the big oak gets its space
                NTPlacedFeatures.BLUEBELL_TREES_PLACED,
                NTPlacedFeatures.BLUEBELL_SHRUBS_PLACED,
                NTPlacedFeatures.BLUEBELL_FALLEN_LOG_PLACED,
                NTPlacedFeatures.FLORAL_FAIRY_RING_PLACED);   // mushroom fairy rings dotted through the woods
        // After everything else, so the flowers grow around the trees, rocks and logs
        add(gen, Decoration.TOP_LAYER_MODIFICATION, NTPlacedFeatures.BLUEBELL_FLOOR_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 20, 2, 5);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 12, 2, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 6, 1, 2);
        spawn(spawns, MobCategory.CREATURE, NTEntities.FAUN.get(), 3, 1, 2); // a rare, lucky sighting

        return biome(climate(true, 0.6f, 0.6f),
                colors(0x3F8FE4, 0x0A2A4A, 0xDCE4F0, 0x9DBFF0, 0x79C05A, 0x59AE30)

                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_FLOWER_FOREST)),
                spawns, gen);
    }

    private static Biome createCoastalChaparral(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("rhyolite"));
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Sun-baked coastal scrub: dense oak chaparral, sage and wildflowers on rolling hills above the sea,
        // with bare granite outcrops and red, dry slopes where the ridges climb
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.CHAPARRAL_ROCK_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.CHAPARRAL_SHRUB_PLACED,
                NTPlacedFeatures.CHAPARRAL_OAK_PLACED,
                NTPlacedFeatures.MANZANITA_PLACED,
                NTPlacedFeatures.CHAPARRAL_SCRUB_PLACED,
                NTPlacedFeatures.CHAPARRAL_POPPY_FIELD_PLACED,
                VegetationPlacements.PATCH_GRASS_PLAIN,
                NTPlacedFeatures.CHAPARRAL_FLOWERS_PLACED,
                VegetationPlacements.PATCH_DEAD_BUSH_2);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 6, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 10, 2, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.ARMADILLO, 6, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 4, 1, 3);

        return biome(climate(true, 0.95f, 0.25f),
                colors(0x3196c9, 0x052d3d, 0xdbcc9f, 0x88bbff, 0x9d9f5a, 0x8c8f4a)
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_BADLANDS)),
                spawns, gen);
    }

    private static Biome createOzarkForest(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("limestone"));
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Mossy boulders; then creeks, the oak and hickory woods with pine on the ridges, and the forest floor.
        // (Only this biome's own placed features here, so there is no feature-order clash with other biomes.)
        // Ground first: sinkholes dug and springs built, then the trees and plants go on top.
        add(gen, Decoration.LOCAL_MODIFICATIONS,
                MiscOverworldPlacements.FOREST_ROCK,
                NTPlacedFeatures.OZARK_SINKHOLE_PLACED,
                NTPlacedFeatures.OZARK_SPRING_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.OZARK_STREAM_PLACED,
                NTPlacedFeatures.OZARK_HICKORY_PLACED,
                NTPlacedFeatures.OZARK_OAK_PLACED,
                NTPlacedFeatures.OZARK_GREAT_OAK_PLACED,
                NTPlacedFeatures.OZARK_SNAG_PLACED,
                NTPlacedFeatures.OZARK_PINE_PLACED,
                NTPlacedFeatures.OZARK_CEDAR_PLACED,
                NTPlacedFeatures.OZARK_FLOWER_PATCH_PLACED,
                NTPlacedFeatures.OZARK_FALLEN_LOG_PLACED,
                NTPlacedFeatures.OZARK_STUMP_PLACED,
                NTPlacedFeatures.OZARK_GRASS_PLACED,
                NTPlacedFeatures.OZARK_FERN_PLACED,
                NTPlacedFeatures.OZARK_WILDFLOWERS_PLACED,
                NTPlacedFeatures.OZARK_SAGE_PLACED,
                NTPlacedFeatures.OZARK_BLEEDING_HEART_PLACED,
                NTPlacedFeatures.OZARK_IRIS_PLACED,
                NTPlacedFeatures.OZARK_BERRY_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 15, 1, 4);
        spawn(spawns, MobCategory.CREATURE, NTEntities.BROWN_BEAR.get(), 6, 1, 2);
        spawn(spawns, MobCategory.CREATURE, NTEntities.FAUN.get(), 12, 1, 3);   // the Ozarks' deer
        spawn(spawns, MobCategory.CREATURE, EntityType.WOLF, 5, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 6, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 8, 2, 3);

        return biome(climate(true, 0.6f, 0.55f),
                colors(0x2f9fc4, 0x0f3d52, 0xcfdbe3, 0x7fb0e8, 0x6F9C4C, 0x5A8A42)
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_FOREST)),
                spawns, gen);
    }

    private static Biome createAppalachianHighlands(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("gneiss"));
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Old, rounded, misty hardwood mountains: springs and mountain streams, maple-led mixed forest with birch and
        // spruce, a thick fern floor. (Only this biome's own placed features, so no feature-order clash with other biomes.)
        add(gen, Decoration.LOCAL_MODIFICATIONS,
                MiscOverworldPlacements.FOREST_ROCK,
                NTPlacedFeatures.APPALACHIAN_BALD_ROCKS_PLACED,
                NTPlacedFeatures.APPALACHIAN_SPRING_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.APPALACHIAN_STREAM_PLACED,
                NTPlacedFeatures.APPALACHIAN_FIR_PLACED,
                NTPlacedFeatures.APPALACHIAN_MAPLE_PLACED,
                NTPlacedFeatures.APPALACHIAN_HICKORY_PLACED,
                NTPlacedFeatures.APPALACHIAN_OAK_PLACED,
                NTPlacedFeatures.APPALACHIAN_BIRCH_PLACED,
                NTPlacedFeatures.APPALACHIAN_SPRUCE_PLACED,
                NTPlacedFeatures.APPALACHIAN_LAUREL_PLACED,
                NTPlacedFeatures.APPALACHIAN_RHODODENDRON_PLACED,
                NTPlacedFeatures.APPALACHIAN_BALD_OAK_PLACED,
                NTPlacedFeatures.APPALACHIAN_LOG_PLACED,
                NTPlacedFeatures.APPALACHIAN_FLOWER_PLACED,
                NTPlacedFeatures.APPALACHIAN_COVE_FLOWERS_PLACED,
                NTPlacedFeatures.APPALACHIAN_GRASS_PLACED,
                NTPlacedFeatures.APPALACHIAN_FERN_PLACED,
                NTPlacedFeatures.APPALACHIAN_BERRY_PLACED,
                // heath balds: only above the tree line, where the trees stop
                NTPlacedFeatures.APPALACHIAN_BALD_SHRUBS_PLACED,
                NTPlacedFeatures.APPALACHIAN_BALD_GRASS_PLACED,
                NTPlacedFeatures.APPALACHIAN_BALD_FLOWERS_PLACED,
                NTPlacedFeatures.APPALACHIAN_BALD_BERRY_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 14, 1, 4);
        spawn(spawns, MobCategory.CREATURE, NTEntities.BROWN_BEAR.get(), 8, 1, 2);
        spawn(spawns, MobCategory.CREATURE, NTEntities.FAUN.get(), 12, 1, 3);   // white-tailed deer country
        spawn(spawns, MobCategory.CREATURE, EntityType.WOLF, 4, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 6, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 8, 2, 3);

        // A humid, cool-mild climate: deep green summer foliage under a pale blue-grey haze
        return biome(climate(true, 0.55f, 0.8f),
                colors(0x3C8FB0, 0x12384A, 0xC3D0D6, 0x86AEDC, 0x5F9A48, 0x4E8A3A)
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_FOREST)),
                spawns, gen);
    }

    private static Biome createAdirondackHighlands(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("gneiss"));
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Glaciated boreal mountains: cold tarns between the domes, spruce and pine with birch and aspen, a berry floor.
        // (Only this biome's own placed features, so no feature-order clash with other biomes.)
        add(gen, Decoration.LAKES, NTPlacedFeatures.ADIRONDACK_TARN_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ADIRONDACK_ERRATIC_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.ADIRONDACK_STREAM_PLACED,
                NTPlacedFeatures.ADIRONDACK_FROST_SPRUCE_PLACED,
                NTPlacedFeatures.ADIRONDACK_SPRUCE_PLACED,
                NTPlacedFeatures.ADIRONDACK_KRUMMHOLZ_PLACED,
                NTPlacedFeatures.ADIRONDACK_PINE_PLACED,
                NTPlacedFeatures.ADIRONDACK_BIRCH_PLACED,
                NTPlacedFeatures.ADIRONDACK_LOG_PLACED,
                NTPlacedFeatures.ADIRONDACK_GRASS_PLACED,
                NTPlacedFeatures.ADIRONDACK_FERN_PLACED,
                NTPlacedFeatures.ADIRONDACK_BERRY_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.BROWN_BEAR.get(), 8, 1, 2);
        spawn(spawns, MobCategory.CREATURE, NTEntities.FAUN.get(), 8, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.WOLF, 8, 3, 5);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 6, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 8, 2, 3);
        spawn(spawns, MobCategory.MONSTER, EntityType.STRAY, 10, 2, 3);

        // Cold: rain in the valleys, snow on the domes (the cold band is where the temperature is about 0.2)
        return biome(climate(true, 0.2f, 0.7f),
                colors(0x3E7CA6, 0x0F3047, 0xC4D6E2, 0x8FB4DA, 0x6C9A5C, 0x55854A)
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_GROVE)),
                spawns, gen);
    }

    /** The white-sand beach and shallows round the wet volcanic island (update 159). */
    private static Biome createWhitesandShore(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("rhyolite"));
        // update 161: a vibrant shore: palms, flowers and beach grass above the tide line, and a coral reef with seagrass and
        // sea pickles under the water (vanilla's warm-ocean vegetation, plus a second, denser pass of coral of our own)
        add(gen, Decoration.VEGETAL_DECORATION,
                WhiteSandShoreFeatures.PALMS,
                WhiteSandShoreFeatures.PALM_GROVES,
                WhiteSandShoreFeatures.SHORE_FLORA,
                WhiteSandShoreFeatures.BEACH_GRASS,
                AquaticPlacements.WARM_OCEAN_VEGETATION,
                WhiteSandShoreFeatures.REEF,
                AquaticPlacements.SEAGRASS_WARM,
                AquaticPlacements.SEA_PICKLE,
                VolcanicIslandFeatures.SHORE_SHINGLE);
        MobSpawnSettings.Builder spawns = baseSpawns();

        spawn(spawns, MobCategory.CREATURE, EntityType.TURTLE, 25, 2, 5);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.TROPICAL_FISH, 60, 4, 8);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.PUFFERFISH, 14, 1, 3);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.COD, 6, 3, 6);
        spawn(spawns, MobCategory.WATER_CREATURE, EntityType.SQUID, 8, 1, 2);
        spawn(spawns, MobCategory.WATER_CREATURE, EntityType.DOLPHIN, 8, 1, 2);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 6, 2, 4);

        // warm, clear, turquoise water over white sand
        return biome(climate(false, 0.95f, 0.8f),
                colors(0x1FD6E0, 0x0A4D55, 0xD6EDF0, 0x78C2FF, 0x6FBF4D, 0x4DAA45)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_JUNGLE)),
                spawns, gen);
    }

    private static Biome createCloudForest(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("serpentinite"));
        // (Update 166: a rare highland jungle of the mainland now; the volcanic island flanks are the Volcanic Jungle)
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Mossy boulders and little mossy pools, then the giants, the gnarled elfin trees and tree ferns under them,
        // then the ferny floor and vines (vines last: the order the other jungle biomes use)
        add(gen, Decoration.LOCAL_MODIFICATIONS, MiscOverworldPlacements.FOREST_ROCK);
        add(gen, Decoration.LAKES, NTPlacedFeatures.CLOUD_POOL_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.CLOUD_GIANT_PLACED,
                NTPlacedFeatures.CLOUD_TREE_PLACED,
                NTPlacedFeatures.CLOUD_ELFIN_PLACED,
                NTPlacedFeatures.CLOUD_TREE_FERN_PLACED,
                NTPlacedFeatures.CLOUD_UNDERGROWTH_PLACED,
                VegetationPlacements.VINES);

        spawn(spawns, MobCategory.CREATURE, EntityType.PARROT, 20, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.OCELOT, 8, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.FROG, 8, 2, 4);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 6, 1, 3);

        // The pale grey-green fog is what makes it feel like standing in cloud
        return biome(climate(true, 0.8f, 1.0f),
                colors(0x2FA8B5, 0x0C3A3F, 0xB8E6EC, 0x58B8F2, 0x78C060, 0x5FAE50)
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_JUNGLE)),
                spawns, gen);
    }

    private static Biome createVolcanicJungle(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("serpentinite"));
        // Update 159: the island is a volcano, so there are scoria cones on the flanks, lava rock in the moss and steaming vents
        add(gen, Decoration.LOCAL_MODIFICATIONS, VolcanicIslandFeatures.CLOUD_CONES,
                VolcanicIslandFeatures.CLOUD_LAVA_POOLS, VolcanicIslandFeatures.CLOUD_COLUMNS);
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Mossy boulders and little mossy pools, then the giants, the gnarled elfin trees and tree ferns under them,
        // then the ferny floor and vines (vines last: the order the other jungle biomes use)
        add(gen, Decoration.LOCAL_MODIFICATIONS, MiscOverworldPlacements.FOREST_ROCK);
        add(gen, Decoration.LAKES, NTPlacedFeatures.CLOUD_POOL_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.CLOUD_GIANT_PLACED,
                NTPlacedFeatures.CLOUD_TREE_PLACED,
                NTPlacedFeatures.CLOUD_ELFIN_PLACED,
                NTPlacedFeatures.CLOUD_TREE_FERN_PLACED,
                NTPlacedFeatures.CLOUD_UNDERGROWTH_PLACED,
                VolcanicIslandFeatures.CLOUD_LAVA_ROCK,
                VolcanicIslandFeatures.CLOUD_FUMAROLES,
                VegetationPlacements.VINES);

        spawn(spawns, MobCategory.CREATURE, EntityType.PARROT, 20, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.OCELOT, 8, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.FROG, 8, 2, 4);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 6, 1, 3);

        // warm, ash-tinged haze over green jungle on black soil
        return biome(climate(true, 0.9f, 0.9f),
                colors(0x2FB2A8, 0x0A3A38, 0xD6C2B0, 0x6FB0EA, 0x62A545, 0x4E9442)
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_JUNGLE)),
                spawns, gen);
    }

    private static Biome createRiverineOasis(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        // A narrow green ribbon through the desert: wide umbrella-crowned acacia-wood figs, almond and pistachio groves,
        // oleander and cattails along the banks, with a few vines. Sandstone boulders and fallen logs lie about.
        // (Deliberately nothing like the Rainforest: no tall jungle trees, no ferns, no dense shrubs.)
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.RIVERINE_ROCK_PLACED, NTPlacedFeatures.RIVERINE_LOG_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.RIVERINE_FIG_PLACED,
                NTPlacedFeatures.RIVERINE_ALMOND_PLACED,
                NTPlacedFeatures.RIVERINE_PISTACHIO_PLACED,
                NTPlacedFeatures.RIVERINE_CROWN_PLACED,
                NTPlacedFeatures.RIVERINE_SHRUB_PLACED,
                NTPlacedFeatures.RIVERINE_UNDERGROWTH_PLACED,
                NTPlacedFeatures.RIVERINE_REEDS_PLACED,
                // Reeds before vines: this is the order the vanilla jungles use, and a different order
                // makes Minecraft refuse to load ("feature order cycle")
                VegetationPlacements.PATCH_SUGAR_CANE,
                VegetationPlacements.VINES);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 10, 1, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.PARROT, 6, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.CAMEL, 5, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.HORSE, 10, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.DONKEY, 5, 1, 3);

        return biome(climate(true, 0.9f, 0.7f),
                colors(0x3d8fb8, 0x0b2f3d, 0xc9e8cf, 0x7fb8f0, 0x6fb84a, 0x4fa83a)
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_SPARSE_JUNGLE)),
                spawns, gen);
    }
    private static Biome createThawMeadows(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Meltwater ponds and pale chalk boulders, then fresh grass, flower drifts and low catkin willows. The old snow
        // goes on last (it skips any flower), so it lies in the hollows while the rest of the ground has melted out.
        // (Each of these is this biome's own feature, so no feature-order clash with other biomes.)
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("chalk"));
        add(gen, Decoration.LAKES, NTPlacedFeatures.THAW_TARN_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.THAW_BIRCH_PLACED,
                NTPlacedFeatures.THAW_SPRUCE_PLACED,
                NTPlacedFeatures.THAW_FROST_SPRUCE_PLACED,
                NTPlacedFeatures.THAW_LARCH_PLACED,
                NTPlacedFeatures.THAW_KRUMMHOLZ_PLACED,
                NTPlacedFeatures.THAW_BIRCH_SHRUB_PLACED,
                NTPlacedFeatures.THAW_FROST_BLOOM_PLACED,
                NTPlacedFeatures.THAW_SHRUB_PLACED,
                NTPlacedFeatures.THAW_GRASS_PLACED,
                NTPlacedFeatures.THAW_TALL_GRASS_PLACED,
                NTPlacedFeatures.THAW_FERN_PLACED,
                NTPlacedFeatures.THAW_BLOOMS_PLACED,
                NTPlacedFeatures.THAW_FLOWERS_PLACED,
                NTPlacedFeatures.THAW_CROCUS_PLACED,
                NTPlacedFeatures.THAW_SQUILL_PLACED);
        add(gen, Decoration.TOP_LAYER_MODIFICATION, NTPlacedFeatures.THAW_SNOW_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 10, 1, 4);
        spawn(spawns, MobCategory.CREATURE, NTEntities.FAUN.get(), 8, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 10, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 4, 1, 2);

        // Mild enough that the snow is only left in patches (no freezing here), with a pale spring sky and fresh green grass
        return biome(climate(true, 0.2f, 0.5f),
                colors(0x4A93D6, 0x123F73, 0xDCE6F0, 0x9CC4F0, 0x8FC155, 0x7DB048)   // fresh spring yellow-green turf and young leaves
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_MEADOW)),
                spawns, gen);
    }

    private static Biome createSilverbirchTaiga(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        // A cool, rainy boreal birch wood: white birches in thick groves and open flowery glades, stands of black spruce,
        // a green floor of ferns, berries and fungus. It rains here instead of snowing.
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("soapstone"));
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.SILVERBIRCH_GROVE_PLACED,
                NTPlacedFeatures.SILVERBIRCH_TREES_PLACED,
                SilverbirchTaigaFeatures.SB_BLACK_PLACED,
                SilverbirchTaigaFeatures.SB_SNAG_PLACED,
                SilverbirchTaigaFeatures.SB_STUMP_PLACED,
                SilverbirchTaigaFeatures.SB_ERRATIC_PLACED,
                SilverbirchTaigaFeatures.SB_MOSS_PLACED,
                SilverbirchTaigaFeatures.SB_BERRY_PLACED,
                SilverbirchTaigaFeatures.SB_CHANTERELLE_PLACED,
                SilverbirchTaigaFeatures.SB_HUCKLEBERRY_PLACED,
                SilverbirchTaigaFeatures.SB_MUSHROOM_PLACED,
                NTPlacedFeatures.SILVERBIRCH_LOG_PLACED,
                NTPlacedFeatures.SILVERBIRCH_SHRUB_PLACED,
                NTPlacedFeatures.SILVERBIRCH_GRASS_PLACED,
                NTPlacedFeatures.SILVERBIRCH_FERN_PLACED,
                NTPlacedFeatures.SILVERBIRCH_GLADE_PLACED,
                NTPlacedFeatures.SILVERBIRCH_MEADOW_PLACED,
                NTPlacedFeatures.SILVERBIRCH_FLOWERS_PLACED,
                NTPlacedFeatures.SILVERBIRCH_RED_PLACED,
                NTPlacedFeatures.SILVERBIRCH_SNOWBELLS_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 10, 1, 4);
        spawn(spawns, MobCategory.CREATURE, NTEntities.FAUN.get(), 10, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 8, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.WOLF, 6, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 6, 2, 3);
        spawn(spawns, MobCategory.CREATURE, NTEntities.BROWN_BEAR.get(), 6, 1, 2);   // the vanilla snowy taiga's bears

        // Cool and rainy (warm enough that water stays liquid and no snow settles), with a pale silver sky and fresh boreal green
        return biome(climate(true, 0.35f, 0.7f),
                colors(0x3F6FD0, 0x0B2257, 0xC4D6E8, 0x8DB8EC, 0x86B565, 0x6FA656)
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_FOREST)),
                spawns, gen);
    }

    private static Biome createLarchMuskeg(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers, false);
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Frozen pools first, then the peat hummocks that stand out of the flat bog, then trees and plants on them
        add(gen, Decoration.LAKES, NTPlacedFeatures.MUSKEG_TARN_PLACED, NTPlacedFeatures.MUSKEG_POOL_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.MUSKEG_HUMMOCK_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.LARCH_PLACED,
                LarchMuskegFeatures.MUSKEG_BLACK_PLACED,
                NTPlacedFeatures.BOG_SNAG_PLACED,
                NTPlacedFeatures.MUSKEG_LOG_PLACED,
                NTPlacedFeatures.MUSKEG_GRASS_PLACED,
                NTPlacedFeatures.MUSKEG_PLANTS_PLACED,
                NTPlacedFeatures.MUSKEG_BERRIES_PLACED);
        // A cold bog that snows: patchy snow on the ground and thin ice on part of the water, not a solid freeze
        add(gen, Decoration.TOP_LAYER_MODIFICATION, NTPlacedFeatures.MUSKEG_SNOW_PLACED, NTPlacedFeatures.MUSKEG_ICE_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 6, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.FROG, 10, 2, 5);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 6, 2, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.WOLF, 4, 2, 3);

        // Cold and wet: peat-brown water, a low grey fog and the olive of sedge and moss
        return biome(climate(true, 0.0f, 0.8f),
                colors(0x4A6B6A, 0x1A2A2A, 0xB8C4C0, 0x8FA9BE, 0x8A9A5B, 0x7C8F55)
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_SWAMP)),
                spawns, gen);
    }

    private static Biome createBlackwoodForest(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Lakes and pools first, then boulders; then a dense wood of red spruce and black pine over a floor of mushrooms, berries and ferns
        add(gen, Decoration.LAKES, NTPlacedFeatures.BLACKWOOD_LAKE_PLACED, NTPlacedFeatures.BLACKWOOD_POOL_PLACED);
        add(gen, Decoration.SURFACE_STRUCTURES, NTPlacedFeatures.BURIED_FIND_LAND_PLACED_KEY, NTPlacedFeatures.BURIED_FIND_LAKE_PLACED_KEY);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("slate"));
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.BLACKWOOD_GREAT_PLACED,
                NTPlacedFeatures.BLACKWOOD_SPRUCE_PLACED,
                NTPlacedFeatures.BLACKWOOD_PINE_PLACED,
                NTPlacedFeatures.BLACKWOOD_SNAG_PLACED,
                NTPlacedFeatures.BLACKWOOD_SHRUB_PLACED,
                NTPlacedFeatures.BLACKWOOD_STUMP_PLACED,
                NTPlacedFeatures.BLACKWOOD_LOG_PLACED,
                NTPlacedFeatures.BLACKWOOD_MOSS_PLACED,
                NTPlacedFeatures.BLACKWOOD_LAKE_REEDS_PLACED,
                NTPlacedFeatures.BLACKWOOD_LAKE_LILIES_PLACED,
                NTPlacedFeatures.BLACKWOOD_FLOOR_PLACED,
                NTPlacedFeatures.BLACKWOOD_MUSHROOMS_PLACED,
                NTPlacedFeatures.BLACKWOOD_HUCKLEBERRY_PLACED,
                NTPlacedFeatures.BLACKWOOD_FERN_PLACED,
                NTPlacedFeatures.BLACKWOOD_GRASS_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 8, 1, 3);
        spawn(spawns, MobCategory.CREATURE, NTEntities.FAUN.get(), 6, 1, 3);
        spawn(spawns, MobCategory.CREATURE, NTEntities.BROWN_BEAR.get(), 6, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.WOLF, 8, 3, 5);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 6, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 5, 2, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.FROG, 6, 2, 4);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.COD, 12, 3, 6);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.SALMON, 8, 1, 4);

        // Cool and wet, under a grey-blue sky: dark teal lake water, a low green-grey fog and the deep olive of spruce needles
        return biome(climate(true, 0.5f, 0.85f),   // temperate on purpose: a colder value let the vanilla freeze pass snow the high ground
                colors(0x2F5A6B, 0x0F2A33, 0x9AA8A0, 0x7C97AE, 0x4F6B3A, 0x3F5A32)
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_GROVE)),
                spawns, gen);
    }

    // -------------------------------------------------------------------------
    // TRANSITIONAL BIOMES (update 16)
    // -------------------------------------------------------------------------

    /** Monsoon Forest: the hot, wet end of the climate map, where vanilla only has desert. Teak and bamboo, ferns, muddy wallows. */
    private static Biome createMonsoonForest(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.LAKES, MonsoonForestFeatures.MONSOON_POOL_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                MonsoonForestFeatures.MONSOON_ROSEWOOD_PLACED,
                MonsoonForestFeatures.MONSOON_SHRUB_PLACED,
                MonsoonForestFeatures.MONSOON_LOG_PLACED,
                MonsoonForestFeatures.MONSOON_MUD_PLACED,
                MonsoonForestFeatures.MONSOON_LILY_PLACED,
                MonsoonForestFeatures.MONSOON_ORCHID_PLACED,
                MonsoonForestFeatures.MONSOON_BAMBOO_PLACED,
                MonsoonForestFeatures.MONSOON_GROUND_PLACED,
                MonsoonForestFeatures.MONSOON_FERN_PLACED,
                MonsoonForestFeatures.MONSOON_FLOWERS_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 8, 1, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.PARROT, 6, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.OCELOT, 4, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.FROG, 8, 2, 4);

        return biome(climate(true, 1.2f, 0.85f),
                colors(0x2FB8A6, 0x145A52, 0xA8CBB0, 0x7CB7F5, 0x6FB82E, 0x4E9E2A),
                spawns, gen);
    }

    /** Moraine Hills: the glacial foothills below the Adirondack Highlands. Spruce, birch and aspen among erratics and blueberry heath. */
    private static Biome createMoraineHills(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.LOCAL_MODIFICATIONS, MoraineHillsFeatures.MORAINE_ERRATIC_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                MoraineHillsFeatures.MORAINE_SPRUCE_PLACED,
                MoraineHillsFeatures.MORAINE_BIRCH_PLACED,
                MoraineHillsFeatures.MORAINE_ASPEN_PLACED,
                MoraineHillsFeatures.MORAINE_GRASS_PLACED,
                MoraineHillsFeatures.MORAINE_BERRY_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.FAUN.get(), 8, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.WOLF, 6, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 6, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 8, 2, 3);

        return biome(climate(true, 0.25f, 0.65f),
                colors(0x3E7CA6, 0x0F3047, 0xC4D6E2, 0x8FB4DA, 0x78A262, 0x5E8E4F)
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_FOREST)),
                spawns, gen);
    }

    /** Piedmont: the rolling oak, hickory and maple foothills below the Appalachian Highlands. */
    private static Biome createPiedmont(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.VEGETAL_DECORATION,
                PiedmontFeatures.PIEDMONT_POPLAR_PLACED,
                PiedmontFeatures.PIEDMONT_OAK_PLACED,
                PiedmontFeatures.PIEDMONT_HICKORY_PLACED,
                PiedmontFeatures.PIEDMONT_MAPLE_PLACED,
                PiedmontFeatures.PIEDMONT_BIRCH_PLACED,
                PiedmontFeatures.PIEDMONT_RHODODENDRON_PLACED,
                PiedmontFeatures.PIEDMONT_LOG_PLACED,
                PiedmontFeatures.PIEDMONT_GRASS_PLACED,
                PiedmontFeatures.PIEDMONT_FERN_PLACED,
                PiedmontFeatures.PIEDMONT_FLOWERS_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 12, 1, 4);
        spawn(spawns, MobCategory.CREATURE, NTEntities.FAUN.get(), 10, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 6, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 8, 2, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.HORSE, 5, 2, 4);

        return biome(climate(true, 0.6f, 0.75f),
                colors(0x3C8FB0, 0x12384A, 0xC3D0D6, 0x86AEDC, 0x93AE47, 0x7FA03A)   // a warm gold-green, unlike the cool green of the neighbouring forests
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_FOREST)),
                spawns, gen);
    }

    /** Willow Bottomland: the lush floodplain along temperate rivers. Oaks, birches, willows, reeds and damp meadow. */
    private static Biome createWillowBottomland(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.VEGETAL_DECORATION,
                WillowBottomlandFeatures.BOTTOM_WILLOW_TREE_PLACED,
                WillowBottomlandFeatures.BOTTOM_OAK_PLACED,
                WillowBottomlandFeatures.BOTTOM_BIRCH_PLACED,
                WillowBottomlandFeatures.BOTTOM_WILLOW_PLACED,
                WillowBottomlandFeatures.BOTTOM_REEDS_PLACED,
                WillowBottomlandFeatures.BOTTOM_GROUND_PLACED,
                WillowBottomlandFeatures.BOTTOM_FLOWERS_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 10, 1, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.FROG, 6, 2, 4);
        spawn(spawns, MobCategory.WATER_CREATURE, EntityType.SQUID, 4, 1, 2);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.SALMON, 10, 1, 3);

        return biome(climate(true, 0.65f, 0.8f),
                colors(0x3E9CB8, 0x14424F, 0xC9D8D0, 0x86B4E8, 0x7BAA48, 0x5E9540),
                spawns, gen);
    }

    /** Alder Carr: wet, mossy woodland along cold rivers. Spruce, birch and willow thickets over ferns, berries and reeds. */
    private static Biome createAlderCarr(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.LAKES, AlderCarrFeatures.CARR_POOL_PLACED);
        add(gen, Decoration.SURFACE_STRUCTURES, NTPlacedFeatures.BURIED_FIND_LAND_PLACED_KEY, NTPlacedFeatures.BURIED_FIND_LAKE_PLACED_KEY);
        add(gen, Decoration.LOCAL_MODIFICATIONS, AlderCarrFeatures.CARR_HUMMOCK_PLACED, AlderCarrFeatures.CARR_MOSS_PLACED, AlderCarrFeatures.CARR_LOG_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                AlderCarrFeatures.CARR_ALDER_PLACED,
                AlderCarrFeatures.CARR_CLUMP_PLACED,
                AlderCarrFeatures.CARR_SALLOW_PLACED,
                AlderCarrFeatures.CARR_SPRUCE_PLACED,
                AlderCarrFeatures.CARR_BIRCH_PLACED,
                AlderCarrFeatures.CARR_REEDS_PLACED,
                AlderCarrFeatures.CARR_GROUND_PLACED,
                AlderCarrFeatures.CARR_TALL_PLACED,
                AlderCarrFeatures.CARR_FUNGUS_PLACED,
                AlderCarrFeatures.CARR_FLOWERS_PLACED,
                AlderCarrFeatures.CARR_BERRY_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 8, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 6, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 6, 2, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.WOLF, 4, 2, 3);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.SALMON, 12, 1, 3);

        return biome(climate(true, 0.2f, 0.7f),
                colors(0x3A82A8, 0x0F3248, 0xC0D0DA, 0x8FB4DA, 0x72A064, 0x5C8C58),
                spawns, gen);
    }
}
