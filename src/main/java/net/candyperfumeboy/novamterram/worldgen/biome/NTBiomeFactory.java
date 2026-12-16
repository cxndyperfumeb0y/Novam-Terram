package net.candyperfumeboy.novamterram.worldgen.biome;

import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.NTTransitional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.candyperfumeboy.novamterram.worldgen.biome.features.NewBiomeFeatures;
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
        context.register(NTBiomes.MELTWATER_BASIN, createMeltwaterBasin(features, carvers));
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
        context.register(NTBiomes.CALDERA_GROTTO,   createCalderaGrotto(features, carvers));
        context.register(NTBiomes.BLUEBELL_WOODS,        createBluebellWoods(features, carvers));

        context.register(NTBiomes.COASTAL_CHAPARRAL,     createCoastalChaparral(features, carvers));

        context.register(NTBiomes.OZARK_FOREST,          createOzarkForest(features, carvers));
        context.register(NTBiomes.APPALACHIAN_HIGHLANDS, createAppalachianHighlands(features, carvers));
        context.register(NTBiomes.ADIRONDACK_HIGHLANDS,  createAdirondackHighlands(features, carvers));
        context.register(NTBiomes.CLOUD_FOREST,          createCloudForest(features, carvers));

        context.register(NTBiomes.RIVERINE_OASIS,        createRiverineOasis(features, carvers));
        context.register(NTBiomes.THAW_MEADOWS,          createThawMeadows(features, carvers));
        context.register(NTBiomes.SILVERBIRCH_TAIGA,     createSilverbirchTaiga(features, carvers));
        context.register(NTBiomes.LARCH_MUSKEG,          createLarchMuskeg(features, carvers));
        context.register(NTBiomes.BLACKWOOD_FOREST,      createBlackwoodForest(features, carvers));

        context.register(NTBiomes.MONSOON_FOREST,        createMonsoonForest(features, carvers));
        context.register(NTBiomes.MORAINE_HILLS,         createMoraineHills(features, carvers));
        context.register(NTBiomes.PIEDMONT,              createPiedmont(features, carvers));
        context.register(NTBiomes.COASTAL_DUNES,         createCoastalDunes(features, carvers));
        context.register(NTBiomes.TIDAL_FLATS,           createTidalFlats(features, carvers));
        context.register(NTBiomes.WILLOW_BOTTOMLAND,     createWillowBottomland(features, carvers));
        context.register(NTBiomes.ALDER_CARR,            createAlderCarr(features, carvers));
        context.register(NTBiomes.SEAGRASS_SHELF,        createSeagrassShelf(features, carvers));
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
                .foliageColorOverride(foliage);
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
                NTPlacedFeatures.AMBER_CACTUS_PLACED,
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

    private static Biome createFungalReach(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.FUNGAL_REACH_VEGETATION_PLACED,
                NTPlacedFeatures.FUNGAL_CANOPY_TREE_PLACED,
                NTPlacedFeatures.FEN_MUSHROOM_PLACED,
                NTPlacedFeatures.HUGE_MUSHROOM_COMMON_PLACED,
                NTPlacedFeatures.RAINFOREST_MELON,
                NTPlacedFeatures.HEATH_WATERLILY,
                NTPlacedFeatures.BLEEDING_HEART_PLACED,
                NTPlacedFeatures.MUSHROOM_PATCH_PLACED,
                NTPlacedFeatures.RARE_ANCIENT_OAK_PLACED);

        spawn(spawns, MobCategory.CREATURE, EntityType.MOOSHROOM, 8, 2, 4);

        return biome(climate(true, 0.3f, 0.9f),
                colors(0x2F346F, 0x0C0514, 0x7878D9, 0x69A5BF, 0x436B54, 0x14662D)
                        .ambientParticle(new AmbientParticleSettings(ParticleTypes.SPORE_BLOSSOM_AIR, 0.01f))
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_SWAMP)),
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
                colors(0x4A90C8, 0x123B5A, 0xDCE4EE, 0x86B3F0, 0x6BC26F, 0x5EB86A)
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

    private static Biome createCalderaGrotto(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("rhyolite"));

        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.PERIDOT_SPRING_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.CALDERA_SPIKE_PLACED,
                NTPlacedFeatures.OBSIDIAN_COLUMN_PLACED,
                NTPlacedFeatures.GEOTHERMAL_VENT_PLACED,
                NTPlacedFeatures.GROTTO_VEGETATION_PLACED,
                NTPlacedFeatures.RAINFOREST_GRASS_PLACED,
                NTPlacedFeatures.AEGEAN_SUNFLOWER,
                NTPlacedFeatures.GROTTO_TREE_PLACED);
        BiomeDefaultFeatures.addLushCavesVegetationFeatures(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();

        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.TROPICAL_FISH, 30, 4, 8);
        spawn(spawns, MobCategory.CREATURE, EntityType.PARROT, 40, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.OCELOT, 15, 1, 2);

        return biome(climate(true, 0.95f, 0.9f),
                colors(0x11FFCC, 0x053322, 0xDBF0E5, 0x75CDFF, 0x33CC33, 0x22AA55)
                        .ambientParticle(new AmbientParticleSettings(ParticleTypes.ASH, 0.005f))
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_JUNGLE)),
                spawns, gen);
    }

    private static Biome createBlueGrove(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("slate"));
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.VEGETAL_DECORATION, NTPlacedFeatures.BLUE_GROVE_LARGE_FERN);
        add(gen, Decoration.LAKES, MiscOverworldPlacements.SPRING_WATER, NTPlacedFeatures.BLUE_POOL_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.SILVER_FOX_DEN_PLACED,   // before the trees, so it gets a clear spot
                NTPlacedFeatures.BLUESPRUCE_TAIGA_PLACED_KEY,
                NTPlacedFeatures.BLUE_SNAG_PLACED,
                NTPlacedFeatures.BLUE_STUMP_PLACED,
                NTPlacedFeatures.HANGING_BLUE_LICHEN_PLACED,
                NTPlacedFeatures.BLUE_BOULDER_FIELD_PLACED,
                NTPlacedFeatures.BLUE_MUSHROOM_PLACED,
                NTPlacedFeatures.MEGA_BLUE_SPRUCE_PLACED_KEY,
                NTPlacedFeatures.BLUE_GROVE_GRASS_PLACED,
                NTPlacedFeatures.BLUE_GROVE_FLOWER_PATCH_PLACED,
                NTPlacedFeatures.BLUE_GROVE_MEADOW_PLACED,
                NTPlacedFeatures.BLUE_FROST_MEADOW_PLACED,
                NTPlacedFeatures.BLUE_LUPINE_PLACED,
                NTPlacedFeatures.BLUE_LICHEN_PLACED,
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
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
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
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.AEGEAN_SUNFLOWER,
                NTPlacedFeatures.AEGEAN_SUGAR_CANE,
                NTPlacedFeatures.LAVENDER_PATCH_PLACED,
                NTPlacedFeatures.LAVENDER_PETALS_PLACED,
                NTPlacedFeatures.CALCITE_BOULDER_PLACED,
                NTPlacedFeatures.MEDITERRANEAN_GRASS_PLACED,
                VegetationPlacements.FLOWER_MEADOW,
                NTPlacedFeatures.OLIVE_TREE_PLACED_KEY);

        spawn(spawns, MobCategory.WATER_CREATURE, EntityType.DOLPHIN, 12, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.TURTLE, 18, 2, 4);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.TROPICAL_FISH, 25, 4, 8);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.PUFFERFISH, 10, 1, 3);

        return biome(climate(true, 0.8f, 0.4f),
                colors(0x3196C9, 0x052D3D, 0xC0D8FF, 0x88BBFF, 0x6AB25C, 0x558C50)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_FLOWER_FOREST)),
                spawns, gen);
    }

    private static Biome createMaquis(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.MAQUIS_SUNFLOWER,
                NTPlacedFeatures.MAQUIS_SUGAR_CANE,
                NTPlacedFeatures.LAVENDER_PATCH_PLACED,
                NTPlacedFeatures.LAVENDER_PETALS_PLACED,
                NTPlacedFeatures.CALCITE_BOULDER_PLACED,
                NTPlacedFeatures.MEDITERRANEAN_GRASS_PLACED,
                NTPlacedFeatures.OLIVE_TREE_PLACED_KEY,
                NTPlacedFeatures.MAQUIS_SHRUB_PLACED_KEY);

        spawn(spawns, MobCategory.CREATURE, EntityType.OCELOT, 15, 2, 4);

        return biome(climate(true, 0.9f, 0.3f),
                colors(0x3196C9, 0x050533, 0xE7D9B1, 0x78A7FF, 0x91BD59, 0x77AB2F)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_GROVE)),
                spawns, gen);
    }

    private static Biome createAndeanHills(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("gneiss"));
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Alpine tarns and fans of fallen rock, then the rest
        add(gen, Decoration.LAKES, NTPlacedFeatures.ANDEAN_TARN_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ANDEAN_TALUS_PLACED);
        add(gen, Decoration.SURFACE_STRUCTURES, NTPlacedFeatures.ANDEAN_SPIRE_PLACED_KEY);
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
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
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
                colors(0x4FA0C8, 0x123F55, 0xF2DDB0, 0x8FB4F2, 0x98B458, 0x7FA64B),
                spawns, gen);
    }

    /** Sahel: the semi-arid belt between savanna and desert. Thin dry grass, drifted sand, scattered umbrella acacias and thorn scrub, rare baobabs. */
    private static Biome createSahel(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.SAHEL_BOULDER_PLACED, NTPlacedFeatures.SAHEL_MOUND_PLACED,
                NTPlacedFeatures.SAHEL_LOG_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.SAHEL_BAOBAB_PLACED,
                NTPlacedFeatures.SAHEL_UMBRELLA_PLACED,
                NTPlacedFeatures.SAHEL_SCRUB_PLACED,
                NTTransitional.SAHEL_SHRUB_PLACED,
                NTPlacedFeatures.SAHEL_GRASS_PLACED,
                NTPlacedFeatures.SAHEL_TALL_PLACED,
                NTTransitional.SAHEL_FLOWERS_PLACED);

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
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.LAKES, NTTransitional.PRAIRIE_POTHOLE_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.PRAIRIE_BUTTE_PLACED, NTPlacedFeatures.PRAIRIE_BOULDER_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTTransitional.PRAIRIE_OAK_PLACED,
                NTPlacedFeatures.PRAIRIE_SHRUB_PLACED,
                NTPlacedFeatures.PRAIRIE_GRASS_PLACED,
                NTTransitional.PRAIRIE_TALL_PLACED,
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
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();
        add(gen, Decoration.LAKES, NewBiomeFeatures.K_POOL_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NewBiomeFeatures.K_SINKHOLE_PLACED, NewBiomeFeatures.K_BOULDER_PLACED, NewBiomeFeatures.K_MOSSY_PLACED,
                NewBiomeFeatures.K_ARCH_PLACED, NewBiomeFeatures.K_PINNACLE_PLACED);
        add(gen, Decoration.UNDERGROUND_DECORATION, NewBiomeFeatures.K_DRIPSTONE_PLACED, NewBiomeFeatures.K_LARGE_DRIPSTONE_PLACED, NewBiomeFeatures.K_LICHEN_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NewBiomeFeatures.K_JUNGLE_PLACED,
                NewBiomeFeatures.K_TOWER_PLACED,
                NewBiomeFeatures.K_TERRACE_PLACED,
                NewBiomeFeatures.K_LEANER_PLACED,
                NewBiomeFeatures.K_MEGA_PLACED,
                NewBiomeFeatures.K_BUSH_PLACED,
                NewBiomeFeatures.K_TEAK_PLACED,
                NewBiomeFeatures.K_TREE_FERN_PLACED,
                NewBiomeFeatures.K_FERNS_PLACED,
                NewBiomeFeatures.K_GRASS_PLACED,
                NewBiomeFeatures.K_BAMBOO_PLACED,
                NewBiomeFeatures.K_UNDERGROWTH_PLACED,
                NewBiomeFeatures.K_VINES_PLACED);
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
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();
        add(gen, Decoration.LAKES, NewBiomeFeatures.F_TARN_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NewBiomeFeatures.F_ERRATIC_PLACED, NewBiomeFeatures.F_ROCK_PLACED,
                NewBiomeFeatures.F_MOSS_PLACED, NewBiomeFeatures.F_SNOW_PLACED, NewBiomeFeatures.F_STACK_PLACED);
        add(gen, Decoration.FLUID_SPRINGS, NewBiomeFeatures.F_WATERFALL_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NewBiomeFeatures.F_SPRUCE_PLACED,
                NewBiomeFeatures.F_PINE_PLACED,
                NewBiomeFeatures.F_FROST_PLACED,
                NewBiomeFeatures.F_BIRCH_PLACED,
                NewBiomeFeatures.F_GRASS_PLACED,
                NewBiomeFeatures.F_FERNS_PLACED,
                NewBiomeFeatures.F_LINGONBERRY_PLACED,
                NewBiomeFeatures.F_REEDS_PLACED,
                NewBiomeFeatures.F_KELP_PLACED);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 6, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 6, 2, 3);
        spawn(spawns, MobCategory.WATER_CREATURE, EntityType.SQUID, 4, 1, 3);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.SALMON, 20, 1, 5);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SEAL.get(), 8, 2, 5);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 4, 1, 3);
        return biome(climate(true, 0.1f, 0.7f),
                colors(0x2C7FA8, 0x123B5A, 0xCFE0EA, 0x9CC3E6, 0x7FA860, 0x5E8C55),
                spawns, gen);
    }

    /** Meltwater Basin: a flat, cold outwash plain of glacial tarns, gravel bars, erratics and the first thaw flowers. */
    private static Biome createMeltwaterBasin(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers, false);
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();
        add(gen, Decoration.LAKES, NewBiomeFeatures.M_POOL_PLACED, NewBiomeFeatures.M_TARN_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NewBiomeFeatures.M_ERRATIC_PLACED, NewBiomeFeatures.M_ICE_PLACED, NewBiomeFeatures.M_SNOW_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NewBiomeFeatures.M_SPRUCE_PLACED,
                NewBiomeFeatures.M_BIRCH_PLACED,
                NewBiomeFeatures.M_WILLOW_PLACED,
                NewBiomeFeatures.M_GRASS_PLACED,
                NewBiomeFeatures.M_FLOWERS_PLACED,
                NewBiomeFeatures.M_CROCUS_PLACED,
                NewBiomeFeatures.M_REEDS_PLACED);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 8, 2, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 4, 1, 2);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.SALMON, 10, 1, 4);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SEAL.get(), 3, 1, 3);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 5, 1, 3);
        return biome(climate(true, 0.2f, 0.6f),
                colors(0x4BB8D4, 0x1E6A80, 0xDCEAF0, 0xA8CCF0, 0x8DB86A, 0x6FA060),
                spawns, gen);
    }

    /** Joshua Tree Mesa: flat-topped desert mesas with joshua trees, yucca-like scrub, buttes and a few cacti. */
    private static Biome createJoshuaTreeMesa(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();
        add(gen, Decoration.LOCAL_MODIFICATIONS, NewBiomeFeatures.J_BUTTE_PLACED, NewBiomeFeatures.J_ROCK_PLACED, NewBiomeFeatures.J_BOULDER_PLACED,
                NewBiomeFeatures.J_ARCH_PLACED, NewBiomeFeatures.J_HOODOO_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NewBiomeFeatures.J_TREE_PLACED,
                NewBiomeFeatures.J_TREE_SPARSE_PLACED,
                NewBiomeFeatures.J_SAGUARO_PLACED,
                NewBiomeFeatures.J_DEAD_BUSH_PLACED,
                NewBiomeFeatures.J_CACTUS_PLACED,
                NewBiomeFeatures.J_GRASS_PLACED,
                NewBiomeFeatures.J_FLOWERS_PLACED,
                NewBiomeFeatures.J_YUCCA_PLACED);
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
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();
        add(gen, Decoration.LAKES, NewBiomeFeatures.C_BOG_POOL_PLACED, NewBiomeFeatures.C_FEN_POOL_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NewBiomeFeatures.C_LOG_PLACED, NewBiomeFeatures.C_MOSS_PLACED, NewBiomeFeatures.C_HUMMOCK_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NewBiomeFeatures.C_LARCH_PLACED,
                NewBiomeFeatures.C_SNAG_PLACED,
                NewBiomeFeatures.C_SPRUCE_PLACED,
                NewBiomeFeatures.C_CRANBERRY_PLACED,
                NewBiomeFeatures.C_SPHAGNUM_PLACED,
                NewBiomeFeatures.C_HUCKLEBERRY_PLACED,
                NewBiomeFeatures.C_PLANTS_PLACED,
                NewBiomeFeatures.C_TEA_PLACED,
                NewBiomeFeatures.C_REEDS_PLACED);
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
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();

        // Granite inselbergs and termite mounds stand out of the woodland; dambos (grassy, damp hollows) open up in it
        add(gen, Decoration.LAKES, NTTransitional.MIOMBO_DAMBO_POOL_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTTransitional.MIOMBO_INSELBERG_PLACED,
                NTPlacedFeatures.MIOMBO_LOG_PLACED, NTPlacedFeatures.MIOMBO_MOUND_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.MIOMBO_TREE_PLACED,
                NTTransitional.MIOMBO_GOLD_PLACED,
                NTTransitional.MIOMBO_COPPER_PLACED,
                NTTransitional.MIOMBO_ACACIA_PLACED,
                NTTransitional.MIOMBO_YOUNG_PLACED,
                NTPlacedFeatures.MIOMBO_SCRUB_PLACED,
                NTPlacedFeatures.MIOMBO_GROUND_PLACED,
                NTTransitional.MIOMBO_DAMBO_PLACED,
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
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        // No hostile mobs here: the thick canopy keeps the floor dark all day, so they would spawn in daylight
        MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder();

        // Giants first, then the canopy, the undergrowth, reeds along the banks and vines hanging over it all
        // (vines last, the same as the Cloud Forest and Riverine Oasis, or Minecraft refuses to load: "feature order cycle")
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.RAINFOREST_MELON,
                NTPlacedFeatures.RAINFOREST_WATERLILY,
                NTPlacedFeatures.RAINFOREST_GIANT_PLACED,
                NTPlacedFeatures.TEAK_PLACED_KEY,
                NTPlacedFeatures.BALSA_PLACED_KEY,
                NTPlacedFeatures.MAHOGANY_SHRUB_PLACED_KEY,
                NTPlacedFeatures.RAINFOREST_GRASS_PLACED,
                VegetationPlacements.FLOWER_MEADOW,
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
                colors(0x1B9E77, 0x0E4D3B, 0x2E4D2E, 0x77ADFF, 0x288028, 0x1E691E)
                        .backgroundMusic(calmMusic(SoundEvents.MUSIC_BIOME_BAMBOO_JUNGLE)),
                spawns, gen);
    }

    private static Biome createCypressFen(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.LAKES, MiscOverworldPlacements.SPRING_WATER, NTPlacedFeatures.FEN_POOL_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.SUNKEN_LOG_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.CYPRESS_TREE_PLACED,
                NTPlacedFeatures.FEN_GHOST_TREES_PLACED,
                NTPlacedFeatures.FEN_KNEES_PLACED,
                NTPlacedFeatures.FEN_MANGROVE_PLACED,
                NTPlacedFeatures.FEN_MOSS_PLACED,
                NTPlacedFeatures.CYPRESS_WATERLILY,
                NTPlacedFeatures.CYPRESS_LILY_PLACED,
                NTPlacedFeatures.FEN_MUSHROOM_PLACED,
                NTPlacedFeatures.CYPRESS_GRASS_PLACED,
                NTPlacedFeatures.FEN_REEDS_PLACED,
                NTPlacedFeatures.FEN_TALL_GRASS_PLACED,
                NTPlacedFeatures.FEN_FERN_PLACED,
                NTPlacedFeatures.FEN_FLOWERS_PLACED,
                NTPlacedFeatures.FEN_CANE_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 8, 1, 3);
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
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("soapstone"));
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.MIRROR_WATERLILY,
                NTPlacedFeatures.MIRROR_DEAD_BUSH);
        add(gen, Decoration.LAKES,
                MiscOverworldPlacements.SPRING_WATER,
                NTPlacedFeatures.HEATH_POND_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.SUNKEN_LOG_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.BLUE_GROVE_GRASS_PLACED,
                NTPlacedFeatures.BLUE_GROVE_FLOWER_PATCH_PLACED,
                NTPlacedFeatures.MIRROR_ICE_PLACED,
                NTPlacedFeatures.FROSTED_REEDS_PLACED,
                NTPlacedFeatures.MIRROR_MIRE_TREES);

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
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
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
                NTPlacedFeatures.ADIRONDACK_BUNCHBERRY_PLACED,
                NTPlacedFeatures.ADIRONDACK_LINGONBERRY_PLACED,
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

    private static Biome createCloudForest(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("serpentinite"));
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
                colors(0x2f5a5a, 0x0c1a1a, 0x7ea3a3, 0x94b8b8, 0x4d8a5a, 0x3b7546)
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
                NTPlacedFeatures.THAW_GRASS_PLACED,
                NTPlacedFeatures.THAW_WILLOW_PLACED,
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
                colors(0x4A93D6, 0x123F73, 0xDCE6F0, 0x9CC4F0, 0x6FB47A, 0x5FA66A)
                        .grassColorModifier(BiomeSpecialEffects.GrassColorModifier.SWAMP)   // patchy two-tone grass, like a swamp
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_MEADOW)),
                spawns, gen);
    }

    private static Biome createSilverbirchTaiga(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        MobSpawnSettings.Builder spawns = baseSpawns();

        // White birches in three outlines, over a snowy floor of ferns, white flowers and frost plants
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTPlacedFeatures.ROCK_BOULDERS.get("soapstone"));
        add(gen, Decoration.VEGETAL_DECORATION,
                NTPlacedFeatures.SILVERBIRCH_TREES_PLACED,
                NTPlacedFeatures.SILVERBIRCH_LOG_PLACED,
                NTPlacedFeatures.SILVERBIRCH_SHRUB_PLACED,
                NTPlacedFeatures.SILVERBIRCH_GRASS_PLACED,
                NTPlacedFeatures.SILVERBIRCH_FERN_PLACED,
                NTPlacedFeatures.SILVERBIRCH_FLOWERS_PLACED,
                NTPlacedFeatures.SILVERBIRCH_RED_PLACED,
                NTPlacedFeatures.SILVERBIRCH_SNOWBELLS_PLACED,
                NTPlacedFeatures.SILVERBIRCH_BUNCHBERRY_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 10, 1, 4);
        spawn(spawns, MobCategory.CREATURE, NTEntities.FAUN.get(), 10, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 8, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.WOLF, 6, 2, 4);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 6, 2, 3);
        spawn(spawns, MobCategory.CREATURE, NTEntities.BROWN_BEAR.get(), 6, 1, 2);   // the vanilla snowy taiga's bears

        // Snowing, with cold clear air, a pale silver-blue sky and the muted sage of grass under snow
        return biome(climate(true, 0.0f, 0.6f),
                colors(0x4466D0, 0x0B2257, 0xC8D8F0, 0x8DB0E8, 0x7FB08C, 0x6BA27C)
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_GROVE)),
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
                NTPlacedFeatures.BOG_SNAG_PLACED,
                NTPlacedFeatures.MUSKEG_LOG_PLACED,
                NTPlacedFeatures.MUSKEG_GRASS_PLACED,
                NTPlacedFeatures.MUSKEG_PLANTS_PLACED,
                NTPlacedFeatures.MUSKEG_TEA_PLACED,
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
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.LAKES, NTTransitional.MONSOON_POOL_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTTransitional.MONSOON_ROSEWOOD_PLACED,
                NTTransitional.MONSOON_SHRUB_PLACED,
                NTTransitional.MONSOON_LOG_PLACED,
                NTTransitional.MONSOON_MUD_PLACED,
                NTTransitional.MONSOON_LILY_PLACED,
                NTTransitional.MONSOON_ORCHID_PLACED,
                NTTransitional.MONSOON_BAMBOO_PLACED,
                NTTransitional.MONSOON_GROUND_PLACED,
                NTTransitional.MONSOON_FERN_PLACED,
                NTTransitional.MONSOON_FLOWERS_PLACED);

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

        add(gen, Decoration.LOCAL_MODIFICATIONS, NTTransitional.MORAINE_ERRATIC_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTTransitional.MORAINE_SPRUCE_PLACED,
                NTTransitional.MORAINE_BIRCH_PLACED,
                NTTransitional.MORAINE_ASPEN_PLACED,
                NTTransitional.MORAINE_GRASS_PLACED,
                NTTransitional.MORAINE_BERRY_PLACED,
                NTTransitional.MORAINE_BUNCHBERRY_PLACED);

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
                NTTransitional.PIEDMONT_OAK_PLACED,
                NTTransitional.PIEDMONT_HICKORY_PLACED,
                NTTransitional.PIEDMONT_MAPLE_PLACED,
                NTTransitional.PIEDMONT_BIRCH_PLACED,
                NTTransitional.PIEDMONT_POPLAR_PLACED,
                NTTransitional.PIEDMONT_RHODODENDRON_PLACED,
                NTTransitional.PIEDMONT_LOG_PLACED,
                NTTransitional.PIEDMONT_GRASS_PLACED,
                NTTransitional.PIEDMONT_FERN_PLACED,
                NTTransitional.PIEDMONT_FLOWERS_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 12, 1, 4);
        spawn(spawns, MobCategory.CREATURE, NTEntities.FAUN.get(), 10, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 6, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.RABBIT, 8, 2, 3);

        return biome(climate(true, 0.6f, 0.75f),
                colors(0x3C8FB0, 0x12384A, 0xC3D0D6, 0x86AEDC, 0x93AE47, 0x7FA03A)   // a warm gold-green, unlike the cool green of the neighbouring forests
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_FOREST)),
                spawns, gen);
    }

    /** Coastal Dunes: the warm beach. Sand mounds, dead scrub, grassy crests, driftwood and cane by the water. */
    private static Biome createCoastalDunes(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.commonSpawns(spawns);

        add(gen, Decoration.LOCAL_MODIFICATIONS, NTTransitional.DUNE_MOUND_PLACED, NTTransitional.DUNE_DRIFTWOOD_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTTransitional.DUNE_SCRUB_PLACED,
                NTTransitional.DUNE_GRASS_PLACED,
                NTTransitional.DUNE_CANE_PLACED);

        spawn(spawns, MobCategory.CREATURE, EntityType.TURTLE, 5, 2, 5);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 4, 1, 3);

        return biome(climate(true, 0.9f, 0.3f),
                colors(0x43D5EE, 0x045F6E, 0xE8DDB0, 0x8FC0F5, 0xB4B860, 0x9FA650),
                spawns, gen);
    }

    /** Tidal Flats: the temperate, muddy shore. Mud and clay flats, shallow pools, cattails and driftwood. */
    private static Biome createTidalFlats(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.commonSpawns(spawns);

        add(gen, Decoration.LAKES, NTTransitional.FLATS_POOL_PLACED);
        add(gen, Decoration.LOCAL_MODIFICATIONS, NTTransitional.FLATS_DRIFTWOOD_PLACED);
        add(gen, Decoration.VEGETAL_DECORATION,
                NTTransitional.FLATS_REEDS_PLACED,
                NTTransitional.FLATS_GRASS_PLACED);

        spawn(spawns, MobCategory.CREATURE, EntityType.TURTLE, 5, 2, 5);
        spawn(spawns, MobCategory.CREATURE, EntityType.FROG, 8, 2, 4);
        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 6, 1, 3);

        return biome(climate(true, 0.6f, 0.7f),
                colors(0x4A9FA8, 0x1A4A52, 0xBFC8C2, 0x84B4E8, 0x8CAA5A, 0x6C9448),
                spawns, gen);
    }

    /** Willow Bottomland: the lush floodplain along temperate rivers. Oaks, birches, willows, reeds and damp meadow. */
    private static Biome createWillowBottomland(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.VEGETAL_DECORATION,
                NTTransitional.BOTTOM_WILLOW_TREE_PLACED,
                NTTransitional.BOTTOM_OAK_PLACED,
                NTTransitional.BOTTOM_BIRCH_PLACED,
                NTTransitional.BOTTOM_WILLOW_PLACED,
                NTTransitional.BOTTOM_REEDS_PLACED,
                NTTransitional.BOTTOM_GROUND_PLACED,
                NTTransitional.BOTTOM_FLOWERS_PLACED);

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
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = baseSpawns();

        add(gen, Decoration.VEGETAL_DECORATION,
                NTTransitional.CARR_ALDER_PLACED,
                NTTransitional.CARR_SPRUCE_PLACED,
                NTTransitional.CARR_BIRCH_PLACED,
                NTTransitional.CARR_WILLOW_PLACED,
                NTTransitional.CARR_REEDS_PLACED,
                NTTransitional.CARR_GROUND_PLACED,
                NTTransitional.CARR_BERRY_PLACED);

        spawn(spawns, MobCategory.CREATURE, NTEntities.SONGBIRD.get(), 8, 1, 3);
        spawn(spawns, MobCategory.CREATURE, EntityType.FOX, 6, 1, 2);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.SALMON, 12, 1, 3);

        return biome(climate(true, 0.2f, 0.7f),
                colors(0x3A82A8, 0x0F3248, 0xC0D0DA, 0x8FB4DA, 0x72A064, 0x5C8C58),
                spawns, gen);
    }

    /** Seagrass Shelf: the shallow sea near the coast: seagrass meadows, kelp and sea pickles over sand. */
    private static Biome createSeagrassShelf(HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder gen = baseGen(features, carvers);
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.commonSpawns(spawns);

        add(gen, Decoration.VEGETAL_DECORATION,
                NTTransitional.SHELF_SEAGRASS_PLACED,
                NTTransitional.SHELF_TALL_SEAGRASS_PLACED,
                NTTransitional.SHELF_KELP_PLACED,
                NTTransitional.SHELF_PICKLE_PLACED);

        spawn(spawns, MobCategory.WATER_CREATURE, EntityType.SQUID, 4, 1, 3);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.COD, 20, 3, 6);
        spawn(spawns, MobCategory.WATER_AMBIENT, EntityType.SALMON, 8, 1, 3);
        spawn(spawns, MobCategory.WATER_CREATURE, EntityType.DOLPHIN, 3, 1, 2);
        spawn(spawns, MobCategory.CREATURE, EntityType.TURTLE, 4, 2, 4);

        return biome(climate(true, 0.7f, 0.5f),
                colors(0x45B8D0, 0x1B6A80, 0xC0D8F0, 0x7EB6F5, 0x79C05A, 0x71A74D),
                spawns, gen);
    }
}
