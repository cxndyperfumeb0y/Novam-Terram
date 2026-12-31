package net.candyperfumeboy.novamterram.worldgen.biome.features.cave;

import com.mojang.datafixers.util.Pair;
import net.candyperfumeboy.novamterram.worldgen.NTBiomeModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTPlacedFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveFeatureKit.Maker;
import net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome.CrystalHollowsFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome.DustvaultFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome.EmberCavernsFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome.FloodedGrottoFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome.GeneralCaveFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome.GlacialCavernFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome.OssuaryFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome.RootmireFeatures;
import net.candyperfumeboy.novamterram.worldgen.biome.features.cave.biome.SlateGalleriesFeatures;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.AmbientAdditionsSettings;
import net.minecraft.world.level.biome.AmbientMoodSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Update 143: ten cave biomes (the Honeycomb Hollow was removed in update 159, so nine now).
 * <ul>
 *   <li>under their own climates, as the Fungal Reach sits under the mushroom islands: the Glacial Cavern (cold country), the Rootmire
 *       (cool and humid), the Flooded Grotto (middling humidity), the Ossuary (dry, mild country)
 *       and the Dustvault (hot, dry country);</li>
 *   <li>deep down anywhere, told apart by warmth and by how far inland they are: the Crystal Hollows (cold, or temperate and inland),
 *       the Slate Galleries (temperate, near the coast), the Ember Caverns (hot, near the coast) and the Salt Cavern (hot, inland).</li>
 * </ul>
 * The boxes below never overlap each other, and keep clear of vanilla's lush caves (humidity above 0.7) and dripstone caves
 * (continentalness above 0.8), so every point of the underground belongs to exactly one cave biome.
 * Every placed feature belongs to one biome alone, so no feature-order cycle can come from sharing.
 */
public final class CaveBiomes {
    private CaveBiomes() {}

    // ================================================================================================
    // the features of each biome, written once: the same list builds the configured and placed features and the biome's decoration
    // ================================================================================================
    private record Feat(String biome, String name, Maker maker, ResourceKey<ConfiguredFeature<?, ?>> existing, List<PlacementModifier> modifiers, boolean early) {}

    private static final List<Feat> FEATS = new ArrayList<>();

    public static void own(String biome, String name, Maker maker, List<PlacementModifier> modifiers) {
        FEATS.add(new Feat(biome, name, maker, null, modifiers, false));
    }

    public static void vanilla(String biome, String name, ResourceKey<ConfiguredFeature<?, ?>> existing, List<PlacementModifier> modifiers) {
        FEATS.add(new Feat(biome, name, null, existing, modifiers, false));
    }

    /** A feature that runs early (in the underground structures step), before the floors and ceilings are dressed: the grand caverns. */
    public static void early(String biome, String name, Maker maker, List<PlacementModifier> modifiers) {
        FEATS.add(new Feat(biome, name, maker, null, modifiers, true));
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> ckey(Feat f) { return NTConfiguredFeatures.registerKey("cave_" + f.biome + "_" + f.name); }
    private static ResourceKey<PlacedFeature> pkey(Feat f) { return NTPlacedFeatures.registerKey("cave_" + f.biome + "_" + f.name + "_placed"); }

    /** The decoration of one cave biome, in order (read by the biome factory). */
    public static List<ResourceKey<PlacedFeature>> featuresOf(ResourceKey<Biome> biome) {
        return featuresOf(biome.location().getPath(), false);
    }

    /** The grand caverns of one biome (added before the rest). */
    private static List<ResourceKey<PlacedFeature>> earlyOf(ResourceKey<Biome> biome) {
        return featuresOf(biome.location().getPath(), true);
    }

    private static List<ResourceKey<PlacedFeature>> featuresOf(String biome, boolean early) {
        build();
        List<ResourceKey<PlacedFeature>> out = new ArrayList<>();
        for (Feat f : FEATS) {
            if (f.biome.equals(biome) && f.early == early) out.add(pkey(f));
        }
        return out;
    }

    // ================================================================================================
    // the biomes
    // ================================================================================================
    public static final String CRYSTAL = "crystal_hollows", EMBER = "ember_caverns", DUSTVAULT = "dustvault", OSSUARY = "ossuary",
            FLOODED = "flooded_grotto", GLACIAL = "glacial_cavern", SLATE = "slate_galleries", ROOTMIRE = "rootmire",
            GENERAL = "general";

    /** Built on first use (the mod's own blocks are looked up here, so it must not run before they exist). */
    private static void build() {
        if (!FEATS.isEmpty()) return;
        CrystalHollowsFeatures.add();
        EmberCavernsFeatures.add();
        DustvaultFeatures.add();
        OssuaryFeatures.add();
        FloodedGrottoFeatures.add();
        GlacialCavernFeatures.add();
        SlateGalleriesFeatures.add();
        RootmireFeatures.add();
        GeneralCaveFeatures.add();
    }


    // ================================================================================================
    // datagen: configured and placed features
    // ================================================================================================
    public static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        build();
        for (Feat f : FEATS) {
            if (f.maker != null) f.maker.register(context, ckey(f));
        }
    }

    public static void placed(BootstrapContext<PlacedFeature> context) {
        build();
        HolderGetter<ConfiguredFeature<?, ?>> c = context.lookup(Registries.CONFIGURED_FEATURE);
        for (Feat f : FEATS) {
            // the cave biomes are what the config switch turns off, so their features are always on with them;
            // the plain formations that go into every cave follow the landform switch instead
            NTPlacedFeatures.gate(f.biome.equals(GENERAL) ? "landforms" : null);
            Holder<ConfiguredFeature<?, ?>> holder = c.getOrThrow(f.existing != null ? f.existing : ckey(f));
            NTPlacedFeatures.register(context, pkey(f), holder, f.modifiers);
        }
        NTPlacedFeatures.gate(null);
    }

    /** The plain stone formations that every overworld cave gets, so no part of the underground is left bare. */
    public static void modifiers(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes, HolderGetter<PlacedFeature> features) {
        List<Holder<PlacedFeature>> holders = new ArrayList<>();
        for (ResourceKey<PlacedFeature> key : featuresOf(GENERAL, false)) {
            holders.add(features.getOrThrow(key));
        }
        context.register(NTBiomeModifiers.registerKey("cave_formations_everywhere"), new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD), HolderSet.direct(holders), Decoration.UNDERGROUND_DECORATION));
    }

    // ================================================================================================
    // the biomes themselves
    // ================================================================================================
    /** One cave biome's look: water, water fog, fog, sky, grass, foliage, and its warmth and rain. */
    private record Look(int water, int waterFog, int fog, int sky, int grass, int foliage, float temperature) {}

    public static void registerBiomes(BootstrapContext<Biome> context, HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        make(context, features, carvers, NTBiomes.CRYSTAL_HOLLOWS, CRYSTAL, new Look(0x6B5BD6, 0x2A1E5A, 0x2E2150, 0x8A78D8, 0x7D6FB8, 0x6E5BA0, 0.2F), s -> {});
        make(context, features, carvers, NTBiomes.EMBER_CAVERNS, EMBER, new Look(0xD35A1B, 0x4A1A0A, 0x3A1208, 0xA14A24, 0x8A5A2A, 0x7A4A1A, 1.5F),
                s -> spawn(s, MobCategory.MONSTER, EntityType.MAGMA_CUBE, 8, 1, 2));
        make(context, features, carvers, NTBiomes.DUSTVAULT, DUSTVAULT, new Look(0x43D5EE, 0x3E2723, 0xC9A96E, 0xC9B795, 0xB59A3A, 0xA89A3A, 1.6F),
                s -> spawn(s, MobCategory.MONSTER, EntityType.HUSK, 30, 1, 3));
        make(context, features, carvers, NTBiomes.OSSUARY, OSSUARY, new Look(0x5A6B64, 0x222A28, 0x6F6A5E, 0x9A9A90, 0x8A8A5A, 0x7A7A4A, 0.7F),
                s -> {
                    spawn(s, MobCategory.MONSTER, EntityType.SKELETON, 40, 2, 4);
                    spawn(s, MobCategory.MONSTER, EntityType.ZOMBIE, 25, 2, 3);
                    spawn(s, MobCategory.MONSTER, EntityType.SPIDER, 20, 1, 3);
                    spawn(s, MobCategory.MONSTER, EntityType.CAVE_SPIDER, 12, 2, 3);
                });
        make(context, features, carvers, NTBiomes.FLOODED_GROTTO, FLOODED, new Look(0x2EA6C8, 0x0B3A4A, 0x1B4A5A, 0x5FA8C8, 0x5B8F5B, 0x4B7F4B, 0.6F), s -> {
            spawn(s, MobCategory.UNDERGROUND_WATER_CREATURE, EntityType.GLOW_SQUID, 14, 3, 5);
            spawn(s, MobCategory.AXOLOTLS, EntityType.AXOLOTL, 8, 1, 3);
        });
        make(context, features, carvers, NTBiomes.GLACIAL_CAVERN, GLACIAL, new Look(0x3D9CFF, 0x0B2A5A, 0xA8D4F0, 0xB8E0FF, 0x80B497, 0x60A17B, -0.4F),
                s -> spawn(s, MobCategory.MONSTER, EntityType.STRAY, 40, 2, 4));
        make(context, features, carvers, NTBiomes.SLATE_GALLERIES, SLATE, new Look(0x3F5F78, 0x15222B, 0x2B3138, 0x6E7C88, 0x6F7F6F, 0x5F6F5F, 0.3F),
                s -> spawn(s, MobCategory.MONSTER, EntityType.SILVERFISH, 12, 2, 4));
        make(context, features, carvers, NTBiomes.ROOTMIRE, ROOTMIRE, new Look(0x4A6B3A, 0x1B2A14, 0x2F3A1F, 0x7A8F5A, 0x5A7F3A, 0x4A6F2A, 0.7F),
                s -> {
                    spawn(s, MobCategory.CREATURE, EntityType.FROG, 6, 2, 3);
                    spawn(s, MobCategory.MONSTER, EntityType.SLIME, 20, 1, 2);
                });
    }

    private static void make(BootstrapContext<Biome> context, HolderGetter<PlacedFeature> features, HolderGetter<ConfiguredWorldCarver<?>> carvers,
                             ResourceKey<Biome> key, String id, Look look, Consumer<MobSpawnSettings.Builder> extraSpawns) {
        BiomeGenerationSettings.Builder gen = new BiomeGenerationSettings.Builder(features, carvers);
        // the same defaults as the other biomes, in the same order, so the feature order stays consistent
        BiomeDefaultFeatures.addDefaultCarversAndLakes(gen);
        BiomeDefaultFeatures.addDefaultCrystalFormations(gen);
        BiomeDefaultFeatures.addDefaultMonsterRoom(gen);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(gen);
        BiomeDefaultFeatures.addDefaultOres(gen);
        BiomeDefaultFeatures.addDefaultSoftDisks(gen);
        BiomeDefaultFeatures.addDefaultSprings(gen);
        for (ResourceKey<PlacedFeature> placed : earlyOf(key)) {
            gen.addFeature(Decoration.UNDERGROUND_STRUCTURES, placed);
        }
        for (ResourceKey<PlacedFeature> placed : featuresOf(key)) {
            gen.addFeature(Decoration.VEGETAL_DECORATION, placed);
        }

        MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.commonSpawns(spawns);
        extraSpawns.accept(spawns);

        BiomeSpecialEffects.Builder effects = new BiomeSpecialEffects.Builder()
                .waterColor(look.water).waterFogColor(look.waterFog).fogColor(look.fog).skyColor(look.sky)
                .grassColorOverride(look.grass).foliageColorOverride(look.foliage)
                .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS);
        // each biome has its own sound: a quiet background bed, now and then an extra sound, and its own music
        switch (id) {
            case EMBER -> effects.ambientLoopSound(SoundEvents.AMBIENT_BASALT_DELTAS_LOOP)
                    .ambientAdditionsSound(new AmbientAdditionsSettings(SoundEvents.AMBIENT_BASALT_DELTAS_ADDITIONS, 0.0111))
                    .backgroundMusic(new Music(SoundEvents.AMBIENT_BASALT_DELTAS_ADDITIONS, 6000, 12000, true));
            case GLACIAL -> effects.ambientLoopSound(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_LOOP)
                    .ambientAdditionsSound(new AmbientAdditionsSettings(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_ADDITIONS, 0.0052))
                    .backgroundMusic(new Music(SoundEvents.MUSIC_BIOME_FROZEN_PEAKS, 6000, 12000, true));
            case CRYSTAL -> effects.ambientAdditionsSound(new AmbientAdditionsSettings(SoundEvents.AMBIENT_WARPED_FOREST_ADDITIONS, 0.0111))
                    .backgroundMusic(new Music(SoundEvents.MUSIC_BIOME_LUSH_CAVES, 6000, 12000, true));
            case OSSUARY -> effects.ambientAdditionsSound(new AmbientAdditionsSettings(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_ADDITIONS, 0.0111))
                    .backgroundMusic(new Music(SoundEvents.MUSIC_BIOME_DEEP_DARK, 6000, 12000, true));
            case SLATE -> effects.backgroundMusic(new Music(SoundEvents.MUSIC_BIOME_DEEP_DARK, 6000, 12000, true));
            case ROOTMIRE -> effects.backgroundMusic(new Music(SoundEvents.MUSIC_BIOME_SWAMP, 6000, 12000, true));
            default -> effects.backgroundMusic(new Music(SoundEvents.MUSIC_BIOME_DRIPSTONE_CAVES, 6000, 12000, true));
        }

        context.register(key, new Biome.BiomeBuilder()
                .hasPrecipitation(false).temperature(look.temperature).downfall(0.4F)
                .specialEffects(effects.build()).mobSpawnSettings(spawns.build()).generationSettings(gen.build()).build());
    }

    private static void spawn(MobSpawnSettings.Builder spawns, MobCategory category, EntityType<?> type, int weight, int min, int max) {
        spawns.addSpawn(category, new MobSpawnSettings.SpawnerData(type, weight, min, max));
    }

    // ================================================================================================
    // where they are: climate boxes (temperature, humidity, continentalness, erosion, depth, weirdness)
    // ================================================================================================
    private static final float SHALLOW_LO = 0.2F, SPLIT = 0.55F, DEEP_HI = 0.9F;

    private static void box(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper, ResourceKey<Biome> biome,
                            float t0, float t1, float h0, float h1, float c0, float c1, float d0, float d1) {
        Climate.Parameter any = Climate.Parameter.span(-1.0F, 1.0F);
        mapper.accept(Pair.of(Climate.parameters(Climate.Parameter.span(t0, t1), Climate.Parameter.span(h0, h1), Climate.Parameter.span(c0, c1),
                any, Climate.Parameter.span(d0, d1), any, 0.0F), biome));
    }

    /**
     * Adds every cave biome's climate points. Two layers: the shallow caves (depth {@value #SHALLOW_LO} to {@value #SPLIT}) are
     * told apart by temperature and humidity, the deep ones ({@value #SPLIT} to {@value #DEEP_HI}) by temperature and
     * how far inland they are. Humidity stops short of 0.7 (lush caves) and continentalness of 0.8 (dripstone caves) and starts
     * just above -0.99, where the Fungal Reach under the mushroom islands ends.
     */
    public static void addPoints(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        float c0 = -0.98F, h1 = 0.69F, c1 = 0.8F, lo = SHALLOW_LO, sp = SPLIT, hi = DEEP_HI;
        // shallow: cold, then (mild) by humidity, then warm by humidity
        if (net.candyperfumeboy.novamterram.Config.ENABLE_GLACIAL_CAVERN.get()) box(mapper, NTBiomes.GLACIAL_CAVERN, -1.0F, -0.4F, -1.0F, h1, c0, c1, lo, sp);
        if (net.candyperfumeboy.novamterram.Config.ENABLE_OSSUARY.get()) box(mapper, NTBiomes.OSSUARY, -0.4F, 0.3F, -1.0F, -0.2F, c0, c1, lo, sp);
        if (net.candyperfumeboy.novamterram.Config.ENABLE_FLOODED_GROTTO.get()) box(mapper, NTBiomes.FLOODED_GROTTO, -0.4F, 0.3F, -0.2F, 0.3F, c0, c1, lo, sp);
        if (net.candyperfumeboy.novamterram.Config.ENABLE_ROOTMIRE.get()) box(mapper, NTBiomes.ROOTMIRE, -0.4F, 0.3F, 0.3F, h1, c0, c1, lo, sp);
        if (net.candyperfumeboy.novamterram.Config.ENABLE_DUSTVAULT.get()) box(mapper, NTBiomes.DUSTVAULT, 0.3F, 1.0F, -1.0F, h1, c0, c1, lo, sp);   // all of the hot country, whatever the humidity
        // deep: by temperature alone, so each one is a big region
        if (net.candyperfumeboy.novamterram.Config.ENABLE_CRYSTAL_HOLLOWS.get()) box(mapper, NTBiomes.CRYSTAL_HOLLOWS, -1.0F, -0.1F, -1.0F, h1, c0, c1, sp, hi);
        if (net.candyperfumeboy.novamterram.Config.ENABLE_SLATE_GALLERIES.get()) box(mapper, NTBiomes.SLATE_GALLERIES, -0.1F, 0.3F, -1.0F, h1, c0, c1, sp, hi);
        if (net.candyperfumeboy.novamterram.Config.ENABLE_EMBER_CAVERNS.get()) box(mapper, NTBiomes.EMBER_CAVERNS, 0.3F, 1.0F, -1.0F, h1, c0, c1, sp, hi);
    }
}
