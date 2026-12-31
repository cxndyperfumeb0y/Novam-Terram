package net.candyperfumeboy.novamterram.datagen;

import javax.annotation.Nullable;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomeTags;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.candyperfumeboy.novamterram.worldgen.structure.StructureCatalog;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

/**
 * Biome tag datagen for Novam Terram.
 *
 * Organisation (top to bottom):
 *   1. IS_OVERWORLD master tag + HAS_STRONGHOLD
 *   2. Vanilla BiomeTags  — type/climate/terrain
 *   3. NeoForge Tags.Biomes — temperature, humidity, vegetation, terrain flavour
 *   4. Structure tags        — vanilla structures that should spawn in NT biomes
 *
 * Temperatures used in NTBiomeFactory (for reference when tagging):
 *   BLUE_GROVE       0.25   cold
 *   AEGEAN           0.8    upper boundary of temperate / not yet hot
 *   MAQUIS           0.85   hot
 *   HEATH            0.6    temperate
 *   ANDEAN_HILLS     0.25   cold
 *   RAINFOREST       0.95   hot
 *   CYPRESS_FEN      0.75   temperate (high)
 *   MIRROR_MIRE      0.3    cold
 *   AUTUMNAL_TAIGA   0.4    cold
 *   MYRTLE_FIELDS    0.7    temperate
 *   ROYAL_FOREST     0.7    temperate
 *   SAFFRON_GROVE    0.9    hot
 *   AMBER_SANDS      1.5    hot (extreme)
 *   FUNGAL_REACH     0.3    cave under the mushroom islands
 *   CALDERA_GROTTO   0.95   hot
 *
 * IS_HOT  = temp > 0.8   | IS_TEMPERATE = 0.5–0.8 incl. | IS_COLD = temp < 0.5
 */
public class NTBiomeTagsProvider extends BiomeTagsProvider {

    public NTBiomeTagsProvider(PackOutput output,
                               CompletableFuture<HolderLookup.Provider> lookupProvider,
                               @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, NovamTerram.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {

        // ============================================================
        // 1. MASTER OVERWORLD TAG
        //    Every NT biome must be here — compasses, maps, and many
        //    vanilla systems gate on BiomeTags.IS_OVERWORLD.
        //    We also add HAS_STRONGHOLD so strongholds are not lost
        //    in worlds that generate mostly NT biomes.
        // ============================================================

        this.tag(BiomeTags.IS_OVERWORLD)
                .addOptional(NTBiomes.MIOMBO_WOODLAND.location())
                .addOptional(NTBiomes.PRAIRIE_SCRUB.location())
                .addOptional(NTBiomes.SAHEL.location())
                .addOptional(NTBiomes.BLUEBELL_WOODS.location())

                .addOptional(NTBiomes.COASTAL_CHAPARRAL.location())

                .addOptional(NTBiomes.OZARK_FOREST.location())
                .addOptional(NTBiomes.APPALACHIAN_HIGHLANDS.location())
                .addOptional(NTBiomes.CLOUD_FOREST.location())
                .addOptional(NTBiomes.VOLCANIC_JUNGLE.location())

                .addOptional(NTBiomes.RIVERINE_OASIS.location())
                .addOptional(NTBiomes.BLUE_GROVE.location())
                .addOptional(NTBiomes.ADIRONDACK_HIGHLANDS.location())
                .addOptional(NTBiomes.AEGEAN.location())
                .addOptional(NTBiomes.MAQUIS.location())
                .addOptional(NTBiomes.HEATH.location())
                .addOptional(NTBiomes.ANDEAN_HILLS.location())
                .addOptional(NTBiomes.MATORRAL_HILLS.location())
                .addOptional(NTBiomes.RAINFOREST.location())
                .addOptional(NTBiomes.CYPRESS_FEN.location())
                .addOptional(NTBiomes.MIRROR_MIRE.location())
                .addOptional(NTBiomes.AUTUMNAL_TAIGA.location())
                .addOptional(NTBiomes.MYRTLE_FIELDS.location())
                .addOptional(NTBiomes.ROYAL_FOREST.location())
                .addOptional(NTBiomes.SAFFRON_GROVE.location())
                .addOptional(NTBiomes.AMBER_SANDS.location())
                .addOptional(NTBiomes.FUNGAL_REACH.location())
                .addOptional(NTBiomes.CALDERA_GROTTO.location())
                .addOptional(NTBiomes.CLOUD_FOREST.location())
                .addOptional(NTBiomes.VOLCANIC_JUNGLE.location());

        // Required when adding to BiomeTags.IS_OVERWORLD — prevents strongholds
        // from under-generating in worlds heavy with NT biomes.
        this.tag(BiomeTags.HAS_STRONGHOLD)
                .addTag(BiomeTags.IS_OVERWORLD);

        // ============================================================
        // TAG CLEAN-UP (gaps found in an audit of every biome)
        // ============================================================
        this.tag(BiomeTags.HAS_RUINED_PORTAL_SWAMP)
                .addOptional(NTBiomes.CYPRESS_FEN.location())
                .addOptional(NTBiomes.MIRROR_MIRE.location());

        this.tag(BiomeTags.SPAWNS_COLD_VARIANT_FROGS)
                .addOptional(NTBiomes.MIRROR_MIRE.location());

        this.tag(Tags.Biomes.IS_DENSE_VEGETATION_OVERWORLD)
                .addOptional(NTBiomes.CYPRESS_FEN.location())
                .addOptional(NTBiomes.CLOUD_FOREST.location())
                .addOptional(NTBiomes.VOLCANIC_JUNGLE.location())
                .addOptional(NTBiomes.BLUEBELL_WOODS.location())
                .addOptional(NTBiomes.MIRROR_MIRE.location());

        this.tag(Tags.Biomes.IS_LUSH)
                .addOptional(NTBiomes.CYPRESS_FEN.location())
                .addOptional(NTBiomes.CLOUD_FOREST.location())
                .addOptional(NTBiomes.VOLCANIC_JUNGLE.location())
                .addOptional(NTBiomes.BLUEBELL_WOODS.location())
                .addOptional(NTBiomes.ROYAL_FOREST.location())
                .addOptional(NTBiomes.MYRTLE_FIELDS.location());

        this.tag(Tags.Biomes.IS_WET_OVERWORLD)
                .addOptional(NTBiomes.CLOUD_FOREST.location())
                .addOptional(NTBiomes.VOLCANIC_JUNGLE.location())
                .addOptional(NTBiomes.BLUEBELL_WOODS.location());

        this.tag(Tags.Biomes.IS_JUNGLE_TREE)
                .addOptional(NTBiomes.CLOUD_FOREST.location())
                .addOptional(NTBiomes.VOLCANIC_JUNGLE.location());

        this.tag(Tags.Biomes.IS_FLORAL)
                .addOptional(NTBiomes.BLUEBELL_WOODS.location())
                .addOptional(NTBiomes.ROYAL_FOREST.location());

        this.tag(Tags.Biomes.IS_DRY_OVERWORLD)
                .addOptional(NTBiomes.COASTAL_CHAPARRAL.location())
                .addOptional(NTBiomes.RIVERINE_OASIS.location());

        this.tag(Tags.Biomes.IS_SPARSE_VEGETATION_OVERWORLD)
                .addOptional(NTBiomes.PRAIRIE_SCRUB.location())
                .addOptional(NTBiomes.COASTAL_CHAPARRAL.location())
                .addOptional(NTBiomes.RIVERINE_OASIS.location());

        this.tag(Tags.Biomes.IS_MOUNTAIN)
                .addOptional(NTBiomes.CLOUD_FOREST.location())
                .addOptional(NTBiomes.VOLCANIC_JUNGLE.location());

        this.tag(BiomeTags.IS_FOREST)
                .addOptional(NTBiomes.BLUE_GROVE.location())
                .addOptional(NTBiomes.ADIRONDACK_HIGHLANDS.location());

        this.tag(Tags.Biomes.IS_SPOOKY)
                .addOptional(NTBiomes.CYPRESS_FEN.location());


        // ============================================================
        // 1b. GEOLOGY: where each type of rock forms (see NTBiomeTags)
        // ============================================================
        // Each rock has a few home biomes and nowhere else (see NTSurfaceRules.deepRock, which fills the ground
        // there with the rock; these tags decide where the underground blobs generate).
        this.tag(NTBiomeTags.HAS_MARBLE)
                .addOptional(NTBiomes.AEGEAN.location())
                .addOptional(NTBiomes.MAQUIS.location());

        this.tag(NTBiomeTags.HAS_LIMESTONE)
                .addOptional(NTBiomes.OZARK_FOREST.location())
                .addOptional(NTBiomes.CYPRESS_FEN.location());

        this.tag(NTBiomeTags.HAS_SLATE)
                .addOptional(NTBiomes.BLUE_GROVE.location())
                .addOptional(NTBiomes.AUTUMNAL_TAIGA.location())
                .addOptional(NTBiomes.FUNGAL_REACH.location());

        this.tag(NTBiomeTags.HAS_SERPENTINITE)
                .addOptional(NTBiomes.CLOUD_FOREST.location())
                .addOptional(NTBiomes.VOLCANIC_JUNGLE.location())
                .addOptional(NTBiomes.ROYAL_FOREST.location());

        this.tag(NTBiomeTags.HAS_RHYOLITE)
                .addOptional(NTBiomes.SAFFRON_GROVE.location())
                .addOptional(NTBiomes.CALDERA_GROTTO.location());

        this.tag(NTBiomeTags.HAS_GNEISS)
                .addOptional(NTBiomes.HEATH.location())
                .addOptional(NTBiomes.ANDEAN_HILLS.location());

        this.tag(NTBiomeTags.HAS_TRAVERTINE)
                .addOptional(NTBiomes.AMBER_SANDS.location())
                .addOptional(NTBiomes.RIVERINE_OASIS.location())
                .addOptional(NTBiomes.MYRTLE_FIELDS.location());


        // ============================================================
        // 2. VANILLA BIOMETAGS — BIOME TYPE / TERRAIN CLASS
        //    These drive vanilla behaviour: raid-map icons, mob caps,
        //    structure eligibility, and inter-mod compat.
        //    Be conservative — only tag where the fit is genuine.
        // ============================================================

        // --- Taiga-class (coniferous, cold forest) ---
        this.tag(BiomeTags.IS_TAIGA)

                .addOptional(NTBiomes.BLUE_GROVE.location())
                .addOptional(NTBiomes.ADIRONDACK_HIGHLANDS.location())      // cold spruce-like grove
                .addOptional(NTBiomes.AUTUMNAL_TAIGA.location()); // classic cool forest

        // --- Jungle-class ---
        this.tag(BiomeTags.IS_JUNGLE)
                .addOptional(NTBiomes.CLOUD_FOREST.location())
                .addOptional(NTBiomes.VOLCANIC_JUNGLE.location())
                .addOptional(NTBiomes.RAINFOREST.location());     // hot, dense, tropical

        // --- Forest-class (deciduous / mixed woodland) ---
        this.tag(BiomeTags.IS_FOREST)
                .addOptional(NTBiomes.BLUEBELL_WOODS.location())

                .addOptional(NTBiomes.OZARK_FOREST.location())
                .addOptional(NTBiomes.APPALACHIAN_HIGHLANDS.location())
                .addOptional(NTBiomes.RIVERINE_OASIS.location())
                .addOptional(NTBiomes.ROYAL_FOREST.location())    // dense temperate woodland
                .addOptional(NTBiomes.AUTUMNAL_TAIGA.location())  // forested, mixed
                .addOptional(NTBiomes.SAFFRON_GROVE.location());  // open warm grove

        // --- Savanna-class ---
        // Saffron Grove is warm and open with sparse trees — savanna is the
        // closest vanilla archetype. Myrtle Fields is meadow-like, not savanna.
        this.tag(BiomeTags.IS_SAVANNA)
                .addOptional(NTBiomes.MIOMBO_WOODLAND.location())
                .addOptional(NTBiomes.SAHEL.location())
                .addOptional(NTBiomes.SAFFRON_GROVE.location());

        // --- Hills / Extreme Hills ---
        this.tag(BiomeTags.IS_HILL)
                .addOptional(NTBiomes.MATORRAL_HILLS.location())
                .addOptional(NTBiomes.ROYAL_FOREST.location())    // rolling forest terrain
                .addOptional(NTBiomes.HEATH.location())           // open rolling upland
                .addOptional(NTBiomes.MAQUIS.location())          // scrubby Mediterranean hills
                .addOptional(NTBiomes.OZARK_FOREST.location())
                .addOptional(NTBiomes.APPALACHIAN_HIGHLANDS.location());   // the Ozark highlands

        // --- Mountain-class ---
        this.tag(BiomeTags.IS_MOUNTAIN)
                .addOptional(NTBiomes.ANDEAN_HILLS.location())
                .addOptional(NTBiomes.ADIRONDACK_HIGHLANDS.location());   // high-altitude alpine biome

        // --- Badlands-class ---
        // AMBER_SANDS only — layered sedimentary sands fit the badlands archetype.
        // CALDERA_GROTTO removed: it is a volcanic jungle grotto, not badlands.
        this.tag(BiomeTags.IS_BADLANDS)
                .addOptional(NTBiomes.AMBER_SANDS.location());

        // --- Beach-class ---
        // AEGEAN is a coastal land biome, not a beach biome in the vanilla sense
        // (beaches are narrow strips between ocean and land). Removing both.
        // If you add a dedicated NT beach biome later, tag it here.

        // --- Ocean-class ---
        // AEGEAN is a coastal/island LAND biome, not an ocean biome.
        // Tagging it IS_OCEAN / IS_DEEP_OCEAN causes ocean monument and
        // guardian/elder-guardian spawner logic to fire incorrectly.
        // Removed. Tag a future dedicated ocean biome here instead.

        // --- Swamp-class ---
        // All three wetland biomes qualify structurally as swamps.
        // Note: this grants swamp hut eligibility — see structure section below.
        // Warm frogs live in the warm fen; the cold biomes get cold frogs (see the clean-up section above)
        this.tag(BiomeTags.SPAWNS_WARM_VARIANT_FROGS)
                .addOptional(NTBiomes.CYPRESS_FEN.location());
        this.tag(Tags.Biomes.IS_SWAMP).addOptional(NTBiomes.CYPRESS_FEN.location())
                .addOptional(NTBiomes.MIRROR_MIRE.location());

        // ============================================================
        // 3. NEOFORGE TAGS.BIOMES — TEMPERATURE, HUMIDITY, VEGETATION
        //    These are the convention tags used by other mods (Farmer's
        //    Delight, Oh The Biomes We've Gone, etc.) for crop growth,
        //    animal spawning overrides, and biome-sensitive tools.
        //    Follow the temperature thresholds: hot >0.8, cold <0.5.
        // ============================================================

        // --- TEMPERATURE ---

        // Hot (temp > 0.8): MAQUIS 0.85, RAINFOREST 0.95, SAFFRON_GROVE 0.9,
        //                   AMBER_SANDS 1.5, CALDERA_GROTTO 0.95
        this.tag(Tags.Biomes.IS_HOT_OVERWORLD)
                .addOptional(NTBiomes.MIOMBO_WOODLAND.location())
                .addOptional(NTBiomes.SAHEL.location())
                .addOptional(NTBiomes.COASTAL_CHAPARRAL.location())
                .addOptional(NTBiomes.RIVERINE_OASIS.location())
                .addOptional(NTBiomes.MAQUIS.location())
                .addOptional(NTBiomes.RAINFOREST.location())
                .addOptional(NTBiomes.SAFFRON_GROVE.location())
                .addOptional(NTBiomes.AMBER_SANDS.location())
                .addOptional(NTBiomes.CALDERA_GROTTO.location());

        // Temperate (0.5–0.8 incl.): AEGEAN 0.8, HEATH 0.6, CYPRESS_FEN 0.75,
        //                            MYRTLE_FIELDS 0.7, ROYAL_FOREST 0.7
        this.tag(Tags.Biomes.IS_TEMPERATE_OVERWORLD)
                .addOptional(NTBiomes.BLUEBELL_WOODS.location())

                .addOptional(NTBiomes.OZARK_FOREST.location())
                .addOptional(NTBiomes.APPALACHIAN_HIGHLANDS.location())
                .addOptional(NTBiomes.CLOUD_FOREST.location())
                .addOptional(NTBiomes.VOLCANIC_JUNGLE.location())
                .addOptional(NTBiomes.AEGEAN.location())
                .addOptional(NTBiomes.HEATH.location())
                .addOptional(NTBiomes.CYPRESS_FEN.location())
                .addOptional(NTBiomes.MYRTLE_FIELDS.location())
                .addOptional(NTBiomes.ROYAL_FOREST.location());

        // Cold (temp < 0.5): BLUE_GROVE 0.25, ANDEAN_HILLS 0.25,
        //                    MIRROR_MIRE 0.3, AUTUMNAL_TAIGA 0.4, FUNGAL_REACH 0.3
        this.tag(Tags.Biomes.IS_COLD_OVERWORLD)

                .addOptional(NTBiomes.BLUE_GROVE.location())
                .addOptional(NTBiomes.ADIRONDACK_HIGHLANDS.location())
                .addOptional(NTBiomes.ANDEAN_HILLS.location())
                .addOptional(NTBiomes.MIRROR_MIRE.location())
                .addOptional(NTBiomes.AUTUMNAL_TAIGA.location());

        // --- HUMIDITY ---

        // Wet (high downfall, frequent water/mud features)
        this.tag(Tags.Biomes.IS_WET_OVERWORLD)
                .addOptional(NTBiomes.RAINFOREST.location())
                .addOptional(NTBiomes.CYPRESS_FEN.location())
                .addOptional(NTBiomes.MIRROR_MIRE.location())
                .addOptional(NTBiomes.CALDERA_GROTTO.location()); // geothermal moisture

        // Dry (low downfall, arid or mediterranean)
        // The Saffron Grove is a dry steppe now (downfall 0.25), so it counts as dry again.
        this.tag(Tags.Biomes.IS_DRY_OVERWORLD)
                .addOptional(NTBiomes.PRAIRIE_SCRUB.location())
                .addOptional(NTBiomes.SAHEL.location())
                .addOptional(NTBiomes.SAFFRON_GROVE.location())
                .addOptional(NTBiomes.MAQUIS.location())
                .addOptional(NTBiomes.AMBER_SANDS.location());

        // Sandy (sand-dominant surface — amber sand counts)
        this.tag(Tags.Biomes.IS_SANDY)
                .addOptional(NTBiomes.AMBER_SANDS.location())
                .addOptional(NTBiomes.AEGEAN.location()); // calcite/sand coastal surface

        // --- VEGETATION DENSITY ---

        // Dense vegetation (more than a standard forest)
        this.tag(Tags.Biomes.IS_DENSE_VEGETATION_OVERWORLD)
                .addOptional(NTBiomes.RAINFOREST.location())
                .addOptional(NTBiomes.ROYAL_FOREST.location());

        // Sparse vegetation (trees present but infrequent)
        this.tag(Tags.Biomes.IS_SPARSE_VEGETATION_OVERWORLD)
                .addOptional(NTBiomes.SAHEL.location())
                .addOptional(NTBiomes.MATORRAL_HILLS.location())
                .addOptional(NTBiomes.HEATH.location())
                .addOptional(NTBiomes.MAQUIS.location())
                .addOptional(NTBiomes.ANDEAN_HILLS.location())
                .addOptional(NTBiomes.SAFFRON_GROVE.location())
                .addOptional(NTBiomes.AEGEAN.location());

        // --- TREE TYPE ---

        // Coniferous (spruce/pine-dominant)
        this.tag(Tags.Biomes.IS_CONIFEROUS_TREE)
                .addOptional(NTBiomes.BLUE_GROVE.location())
                .addOptional(NTBiomes.ADIRONDACK_HIGHLANDS.location())
                .addOptional(NTBiomes.AUTUMNAL_TAIGA.location())
                .addOptional(NTBiomes.CYPRESS_FEN.location())
                .addOptional(NTBiomes.OZARK_FOREST.location());   // shortleaf pine and red cedar

        // Deciduous (oak/birch/broad-leaf dominant)
        this.tag(Tags.Biomes.IS_DECIDUOUS_TREE)
                .addOptional(NTBiomes.ROYAL_FOREST.location())
                .addOptional(NTBiomes.AUTUMNAL_TAIGA.location()) // mixed
                .addOptional(NTBiomes.MYRTLE_FIELDS.location())
                .addOptional(NTBiomes.OZARK_FOREST.location())
                .addOptional(NTBiomes.APPALACHIAN_HIGHLANDS.location())   // oak and hickory
                .addOptional(NTBiomes.BLUEBELL_WOODS.location())
                .addOptional(NTBiomes.RIVERINE_OASIS.location());

        // Jungle trees (large, tropical)
        this.tag(Tags.Biomes.IS_JUNGLE_TREE)
                .addOptional(NTBiomes.RAINFOREST.location());

        // Savanna trees (acacia-like, sparse)
        this.tag(Tags.Biomes.IS_SAVANNA_TREE)
                .addOptional(NTBiomes.SAFFRON_GROVE.location());

        // --- TERRAIN FLAVOUR ---

        // Plains-like (open, flat-ish, grassy)
        this.tag(Tags.Biomes.IS_PLAINS)
                .addOptional(NTBiomes.PRAIRIE_SCRUB.location())
                .addOptional(NTBiomes.MYRTLE_FIELDS.location())
                .addOptional(NTBiomes.HEATH.location());

        // Desert-like (arid, sandy, no passive mob spawns by default)
        this.tag(Tags.Biomes.IS_DESERT)
                .addOptional(NTBiomes.AMBER_SANDS.location());

        // Swamp-like (waterlogged, dark, muddy)
        this.tag(Tags.Biomes.IS_SWAMP)
                .addOptional(NTBiomes.CYPRESS_FEN.location())
                .addOptional(NTBiomes.MIRROR_MIRE.location());
        // FUNGAL_REACH removed from IS_SWAMP — it is a dense mushroom forest,
        // not a swamp. Swamp tag brings undesired witch/hut logic.

        // Windswept (exposed, rocky, high altitude)
        this.tag(Tags.Biomes.IS_WINDSWEPT)
                .addOptional(NTBiomes.ANDEAN_HILLS.location())
                .addOptional(NTBiomes.HEATH.location());          // exposed upland moor

        // Aquatic (water-primary biome)
        this.tag(Tags.Biomes.IS_AQUATIC)
                .addOptional(NTBiomes.AEGEAN.location());         // coastal, water-adjacent

        // Mountainous terrain
        this.tag(Tags.Biomes.IS_MOUNTAIN)
                .addOptional(NTBiomes.ANDEAN_HILLS.location());

        this.tag(Tags.Biomes.IS_MOUNTAIN_SLOPE)
                .addOptional(NTBiomes.ANDEAN_HILLS.location());

        // Lush (vibrant, wet, pool-heavy — think lush caves above ground)
        this.tag(Tags.Biomes.IS_LUSH)
                .addOptional(NTBiomes.RAINFOREST.location());

        // Floral (high flower density)
        this.tag(Tags.Biomes.IS_FLORAL)
                .addOptional(NTBiomes.MYRTLE_FIELDS.location())
                .addOptional(NTBiomes.HEATH.location())           // heather/wildflowers
                .addOptional(NTBiomes.SAFFRON_GROVE.location());  // saffron flowers

        // Magical (otherworldly theme)
        this.tag(Tags.Biomes.IS_MAGICAL)
                .addOptional(NTBiomes.BLUE_GROVE.location())      // ethereal blue-lit grove
                .addOptional(NTBiomes.FUNGAL_REACH.location());   // fungal cave under the mushroom islands

        // Mushroom biomes
        this.tag(Tags.Biomes.IS_MUSHROOM)
                .addOptional(NTBiomes.FUNGAL_REACH.location());
        // The Fungal Reach is the cave under the mushroom islands, not a surface biome
        this.tag(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME,
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "is_cave")))
                .addOptional(NTBiomes.FUNGAL_REACH.location());

        // the cave biomes (update 143): caves, not surface biomes
        var caveTag = this.tag(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "is_cave")));
        for (var caveBiome : java.util.List.of(NTBiomes.CRYSTAL_HOLLOWS, NTBiomes.EMBER_CAVERNS, NTBiomes.DUSTVAULT, NTBiomes.OSSUARY,
                NTBiomes.FLOODED_GROTTO, NTBiomes.GLACIAL_CAVERN, NTBiomes.SLATE_GALLERIES, NTBiomes.ROOTMIRE)) {
            caveTag.addOptional(caveBiome.location());
            this.tag(Tags.Biomes.IS_UNDERGROUND).addOptional(caveBiome.location());
        }
        caveTag.addOptional(NTBiomes.FUNGAL_REACH.location());
        this.tag(Tags.Biomes.IS_UNDERGROUND).addOptional(NTBiomes.FUNGAL_REACH.location());
        this.tag(Tags.Biomes.IS_COLD_OVERWORLD).addOptional(NTBiomes.GLACIAL_CAVERN.location());
        this.tag(Tags.Biomes.IS_HOT_OVERWORLD).addOptional(NTBiomes.EMBER_CAVERNS.location()).addOptional(NTBiomes.DUSTVAULT.location());
        this.tag(Tags.Biomes.IS_DRY_OVERWORLD).addOptional(NTBiomes.DUSTVAULT.location()).addOptional(NTBiomes.OSSUARY.location());
        this.tag(Tags.Biomes.IS_WET_OVERWORLD).addOptional(NTBiomes.FLOODED_GROTTO.location()).addOptional(NTBiomes.ROOTMIRE.location());
        this.tag(Tags.Biomes.IS_MAGICAL).addOptional(NTBiomes.CRYSTAL_HOLLOWS.location());
        this.tag(Tags.Biomes.IS_SPOOKY).addOptional(NTBiomes.OSSUARY.location());

        // Rare biomes (hard to find, unusual)
        this.tag(Tags.Biomes.IS_RARE)
                .addOptional(NTBiomes.CALDERA_GROTTO.location())
                .addOptional(NTBiomes.CLOUD_FOREST.location())
                .addOptional(NTBiomes.BLUE_GROVE.location())
                .addOptional(NTBiomes.FUNGAL_REACH.location());

        // Spooky (dark, unsettling atmosphere)
        this.tag(Tags.Biomes.IS_SPOOKY)
                .addOptional(NTBiomes.MIRROR_MIRE.location())
                .addOptional(NTBiomes.FUNGAL_REACH.location());

        // Snowy (prominent natural snow)
        this.tag(Tags.Biomes.IS_SNOWY)
                .addOptional(NTBiomes.BLUE_GROVE.location())
                .addOptional(NTBiomes.ANDEAN_HILLS.location());   // alpine snowpack


        // ============================================================
        // 4. STRUCTURE TAGS
        //    Controls which vanilla structures generate in NT biomes.
        //    Structures are ordered by: global → biome-type → specific.
        // ============================================================

        // --- GLOBAL OVERWORLD STRUCTURES ---
        // Every overworld biome should be eligible for these.
        this.tag(BiomeTags.HAS_MINESHAFT)
                .addTag(BiomeTags.IS_OVERWORLD);

        this.tag(BiomeTags.HAS_RUINED_PORTAL_STANDARD)
                .addTag(BiomeTags.IS_OVERWORLD);

        // Pillager outposts — sensible in open, non-waterlogged biomes.
        // Excluded: Aegean (coastal water), Mirror Mire, Cypress Fen, Fungal Reach
        // (all too waterlogged/swampy for a tower structure to feel right).
        this.tag(BiomeTags.HAS_PILLAGER_OUTPOST)
                .addOptional(NTBiomes.BLUEBELL_WOODS.location())

                .addOptional(NTBiomes.OZARK_FOREST.location())
                .addOptional(NTBiomes.BLUE_GROVE.location())
                .addOptional(NTBiomes.MAQUIS.location())
                .addOptional(NTBiomes.HEATH.location())
                .addOptional(NTBiomes.ANDEAN_HILLS.location())
                .addOptional(NTBiomes.RAINFOREST.location())
                .addOptional(NTBiomes.AUTUMNAL_TAIGA.location())
                .addOptional(NTBiomes.MYRTLE_FIELDS.location())
                .addOptional(NTBiomes.ROYAL_FOREST.location())
                .addOptional(NTBiomes.SAFFRON_GROVE.location())
                .addOptional(NTBiomes.AMBER_SANDS.location())
                .addOptional(NTBiomes.CALDERA_GROTTO.location());

        // --- VILLAGE TYPES ---
        // Match village style to biome aesthetic.

        // Plains village (thatched, pastoral)
        this.tag(BiomeTags.HAS_VILLAGE_PLAINS)
                .addOptional(NTBiomes.PRAIRIE_SCRUB.location())
                .addOptional(NTBiomes.MYRTLE_FIELDS.location())
                .addOptional(NTBiomes.HEATH.location());

        // Taiga village (log cabins)
        this.tag(BiomeTags.HAS_VILLAGE_TAIGA)
                .addOptional(NTBiomes.AUTUMNAL_TAIGA.location());
        // cold forest = taiga aesthetic

        // Desert village (sandstone)
        this.tag(BiomeTags.HAS_VILLAGE_DESERT)
                .addOptional(NTBiomes.AMBER_SANDS.location());

        // Savanna village (acacia wood, open layout)
        this.tag(BiomeTags.HAS_VILLAGE_SAVANNA)
                .addOptional(NTBiomes.MIOMBO_WOODLAND.location())
                .addOptional(NTBiomes.SAHEL.location())
                .addOptional(NTBiomes.SAFFRON_GROVE.location())
                .addOptional(NTBiomes.ANDEAN_HILLS.location());   // open highland

        // Snowy village — none of our biomes are fully snow-covered enough to warrant this.

        // --- BIOME-SPECIFIC STRUCTURES ---

        // Swamp hut — only genuine wetland biomes.
        // FUNGAL_REACH excluded: it is a mushroom forest, not a swamp.
        // The Cypress Fen and the cool Swamp have their own wooden huts (novamterram:swamp_witch_hut and bayou_witch_hut), so the vanilla hut tag is
        // replaced: only the mangrove swamp, the Mirror Mire and the muskeg keep the vanilla hut.
        this.tag(BiomeTags.HAS_SWAMP_HUT).replace()
                .add(net.minecraft.world.level.biome.Biomes.MANGROVE_SWAMP)
                .addOptional(NTBiomes.MIRROR_MIRE.location());

        // Desert pyramid and jungle temple: vanilla's own tags no longer list any of our biomes. Amber Sands, the Sahel, the Joshua
        // Tree Mesa, the Monsoon Forest, the Rainforest and karst jungles have temples of their own stone (the "desert_temple_*" and
        // "jungle_temple_*" structures in StructureCatalog), so a vanilla temple would stand beside ours.

        // Our own structures (villages, mansions, temples, witch huts): one biome tag per structure, "novamterram:has_structure/<id>",
        // from StructureCatalog. The structure files name these tags, so this list and the data cannot drift apart.
        for (StructureCatalog.Entry structure : StructureCatalog.ALL) {
            var tag = this.tag(TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, structure.tagPath())));
            for (String biome : structure.biomes()) {
                tag.addOptional(ResourceLocation.parse(biome));
            }
        }

        // Igloo (cold forested areas)
        this.tag(BiomeTags.HAS_IGLOO)
                .addOptional(NTBiomes.BLUE_GROVE.location());

        // Trail ruins (overgrown, archaeological — suits old, lush biomes)
        this.tag(BiomeTags.HAS_TRAIL_RUINS)
                .addOptional(NTBiomes.ROYAL_FOREST.location())
                .addOptional(NTBiomes.AUTUMNAL_TAIGA.location())
                .addOptional(NTBiomes.RAINFOREST.location())
                .addOptional(NTBiomes.CALDERA_GROTTO.location());

        // Ancient city — only in deep, dark, spooky underground.
        // None of our biomes are underground so we leave this unset.

        // Buried treasure
        this.tag(BiomeTags.HAS_BURIED_TREASURE)
                .addOptional(NTBiomes.AEGEAN.location()); // coastal = shipwreck treasure territory

        addColdBiomeTags();
    }

    /**
     * Thaw Meadows (open, mild, snow in patches), Silverbirch Taiga (snowy birch forest) and Larch Muskeg (cold bog).
     * Kept in one place; a tag can be filled from more than one place, so these add to the lists above.
     */
    private void addColdBiomeTags() {
        var thaw = NTBiomes.THAW_MEADOWS.location();
        var birch = NTBiomes.SILVERBIRCH_TAIGA.location();
        var muskeg = NTBiomes.LARCH_MUSKEG.location();
        var blackwood = NTBiomes.BLACKWOOD_FOREST.location();

        this.tag(BiomeTags.IS_OVERWORLD).addOptional(thaw).addOptional(birch).addOptional(muskeg);
        this.tag(Tags.Biomes.IS_COLD_OVERWORLD).addOptional(thaw).addOptional(birch).addOptional(muskeg);
        this.tag(Tags.Biomes.IS_SNOWY).addOptional(muskeg);   // the Silverbirch Taiga is no longer snowy
        this.tag(BiomeTags.IS_OVERWORLD).addOptional(blackwood);
        this.tag(Tags.Biomes.IS_COLD_OVERWORLD).addOptional(blackwood);
        this.tag(Tags.Biomes.IS_WET_OVERWORLD).addOptional(blackwood);
        this.tag(Tags.Biomes.IS_DENSE_VEGETATION_OVERWORLD).addOptional(blackwood);
        this.tag(BiomeTags.IS_TAIGA).addOptional(blackwood);
        this.tag(BiomeTags.IS_FOREST).addOptional(blackwood);
        this.tag(Tags.Biomes.IS_CONIFEROUS_TREE).addOptional(blackwood);
        this.tag(BiomeTags.HAS_MINESHAFT).addOptional(blackwood);

        // ---- Transitional biomes (update 16) ----
        var monsoon = NTBiomes.MONSOON_FOREST.location();
        var moraine = NTBiomes.MORAINE_HILLS.location();
        var piedmont = NTBiomes.PIEDMONT.location();
        var bottom = NTBiomes.WILLOW_BOTTOMLAND.location();
        var carr = NTBiomes.ALDER_CARR.location();
        for (var id : new net.minecraft.resources.ResourceLocation[]{monsoon, moraine, piedmont, bottom, carr}) {
            this.tag(BiomeTags.IS_OVERWORLD).addOptional(id);
            this.tag(BiomeTags.HAS_STRONGHOLD).addOptional(id);
        }
        // Monsoon Forest: hot, wet, dense, jungle-like
        this.tag(Tags.Biomes.IS_HOT_OVERWORLD).addOptional(monsoon);
        this.tag(Tags.Biomes.IS_WET_OVERWORLD).addOptional(monsoon).addOptional(bottom).addOptional(carr);
        this.tag(Tags.Biomes.IS_DENSE_VEGETATION_OVERWORLD).addOptional(monsoon);
        this.tag(BiomeTags.IS_FOREST).addOptional(monsoon).addOptional(piedmont).addOptional(moraine).addOptional(bottom).addOptional(carr);
        this.tag(Tags.Biomes.IS_DECIDUOUS_TREE).addOptional(piedmont).addOptional(bottom);
        this.tag(Tags.Biomes.IS_CONIFEROUS_TREE).addOptional(moraine).addOptional(carr);
        this.tag(Tags.Biomes.IS_COLD_OVERWORLD).addOptional(moraine).addOptional(carr);
        this.tag(Tags.Biomes.IS_TEMPERATE_OVERWORLD).addOptional(piedmont).addOptional(bottom);
        this.tag(BiomeTags.IS_HILL).addOptional(moraine).addOptional(piedmont);
        this.tag(BiomeTags.HAS_MINESHAFT).addOptional(moraine).addOptional(piedmont).addOptional(monsoon).addOptional(bottom).addOptional(carr);
        this.tag(BiomeTags.HAS_RUINED_PORTAL_STANDARD).addOptional(moraine).addOptional(piedmont).addOptional(monsoon).addOptional(bottom).addOptional(carr);
        this.tag(BiomeTags.SPAWNS_WARM_VARIANT_FROGS).addOptional(monsoon);
        this.tag(BiomeTags.HAS_RUINED_PORTAL_STANDARD).addOptional(blackwood);
        this.tag(BiomeTags.SPAWNS_COLD_VARIANT_FROGS).addOptional(blackwood);
        this.tag(NTBiomeTags.HAS_SLATE).addOptional(blackwood);
        this.tag(BiomeTags.IS_TAIGA).addOptional(birch);
        this.tag(BiomeTags.IS_TAIGA).addOptional(NTBiomes.ALDER_CARR.location());   // cool, wet spruce-and-alder country beside the taiga
        this.tag(BiomeTags.SPAWNS_COLD_VARIANT_FROGS).addOptional(birch).addOptional(NTBiomes.ALDER_CARR.location());
        this.tag(BiomeTags.IS_FOREST).addOptional(birch);
        this.tag(Tags.Biomes.IS_CONIFEROUS_TREE).addOptional(muskeg);
        this.tag(Tags.Biomes.IS_DECIDUOUS_TREE).addOptional(birch);
        this.tag(Tags.Biomes.IS_DENSE_VEGETATION_OVERWORLD).addOptional(birch);
        this.tag(Tags.Biomes.IS_SPARSE_VEGETATION_OVERWORLD).addOptional(thaw);
        this.tag(Tags.Biomes.IS_PLAINS).addOptional(thaw);
        this.tag(Tags.Biomes.IS_FLORAL).addOptional(thaw);
        this.tag(Tags.Biomes.IS_SWAMP).addOptional(muskeg);
        this.tag(Tags.Biomes.IS_WET_OVERWORLD).addOptional(muskeg);

        // Structures and variants
        this.tag(BiomeTags.HAS_MINESHAFT).addOptional(thaw).addOptional(birch).addOptional(muskeg);
        this.tag(BiomeTags.HAS_RUINED_PORTAL_STANDARD).addOptional(thaw).addOptional(birch);
        this.tag(BiomeTags.HAS_RUINED_PORTAL_SWAMP).addOptional(muskeg);
        this.tag(BiomeTags.HAS_SWAMP_HUT).addOptional(muskeg);
        this.tag(BiomeTags.HAS_IGLOO).addOptional(thaw).addOptional(birch);
        this.tag(BiomeTags.SPAWNS_COLD_VARIANT_FROGS).addOptional(muskeg);

        // Geology: the rock bodies under each biome (see NTSurfaceRules.deepRock for the ground itself)
        // Every biome whose deepRock is one of these rocks is listed, so the bridge features match the ground.
        this.tag(NTBiomeTags.HAS_GNEISS).addOptional(NTBiomes.APPALACHIAN_HIGHLANDS.location()).addOptional(NTBiomes.ADIRONDACK_HIGHLANDS.location())
                .addOptional(NTBiomes.PIEDMONT.location());
        this.tag(NTBiomeTags.HAS_RHYOLITE).addOptional(NTBiomes.COASTAL_CHAPARRAL.location());
        this.tag(NTBiomeTags.HAS_MARBLE).addOptional(NTBiomes.MATORRAL_HILLS.location());
        this.tag(NTBiomeTags.HAS_TRAVERTINE).addOptional(NTBiomes.SAHEL.location());
        this.tag(NTBiomeTags.HAS_SERPENTINITE).addOptional(NTBiomes.MIOMBO_WOODLAND.location());
        this.tag(NTBiomeTags.HAS_SLATE).addOptional(NTBiomes.MORAINE_HILLS.location()).addOptional(NTBiomes.ALDER_CARR.location());
        this.tag(NTBiomeTags.HAS_LIMESTONE).addOptional(NTBiomes.RAINFOREST.location()).addOptional(NTBiomes.PRAIRIE_SCRUB.location())
                .addOptional(NTBiomes.MONSOON_FOREST.location())
                .addOptional(NTBiomes.WILLOW_BOTTOMLAND.location());
        this.tag(NTBiomeTags.HAS_LIMESTONE).addOptional(thaw).addOptional(muskeg);
        this.tag(NTBiomeTags.HAS_SLATE).addOptional(birch).addOptional(muskeg);

        // ---- Karst Jungle, Fjord Coast, Meltwater Basin, Joshua Tree Mesa, Cranberry Bog ----
        var karst = NTBiomes.KARST_JUNGLE.location();
        var fjord = NTBiomes.FJORD_COAST.location();
        var joshua = NTBiomes.JOSHUA_TREE_MESA.location();
        var bog = NTBiomes.CRANBERRY_BOG.location();
        this.tag(BiomeTags.IS_OVERWORLD).addOptional(karst).addOptional(fjord).addOptional(joshua).addOptional(bog);
        this.tag(BiomeTags.IS_JUNGLE).addOptional(karst);
        this.tag(BiomeTags.IS_BADLANDS).addOptional(joshua);          // it now grows on the mesa climate, so it counts as badlands
        this.tag(BiomeTags.HAS_MINESHAFT_MESA).addOptional(joshua);
        this.tag(BiomeTags.IS_TAIGA).addOptional(fjord);
        this.tag(Tags.Biomes.IS_HOT_OVERWORLD).addOptional(karst).addOptional(joshua);
        this.tag(Tags.Biomes.IS_COLD_OVERWORLD).addOptional(fjord);
        this.tag(Tags.Biomes.IS_TEMPERATE_OVERWORLD).addOptional(bog);
        this.tag(Tags.Biomes.IS_WET_OVERWORLD).addOptional(karst).addOptional(bog);
        this.tag(Tags.Biomes.IS_DRY_OVERWORLD).addOptional(joshua);
        this.tag(Tags.Biomes.IS_SANDY).addOptional(joshua);
        this.tag(Tags.Biomes.IS_DENSE_VEGETATION_OVERWORLD).addOptional(karst);
        this.tag(Tags.Biomes.IS_SPARSE_VEGETATION_OVERWORLD).addOptional(joshua);
        this.tag(Tags.Biomes.IS_CONIFEROUS_TREE).addOptional(fjord);
        this.tag(Tags.Biomes.IS_SWAMP).addOptional(bog);
        this.tag(BiomeTags.HAS_RUINED_PORTAL_SWAMP).addOptional(bog);
        this.tag(NTBiomeTags.HAS_LIMESTONE).addOptional(karst); // not Joshua: it is in HAS_TRAVERTINE, and the two tags must share no biome (bridges would be added twice = feature order cycle)
        this.tag(NTBiomeTags.HAS_MARBLE).addOptional(karst);
        this.tag(NTBiomeTags.HAS_TRAVERTINE).addOptional(joshua);
        // ---- White Sand Shore: the beach ring of the wet volcanic island (update 159) ----
        var whiteShore = NTBiomes.WHITESAND_SHORE.location();
        this.tag(BiomeTags.IS_BEACH).addOptional(whiteShore);
        this.tag(Tags.Biomes.IS_BEACH).addOptional(whiteShore);
        this.tag(Tags.Biomes.IS_HOT_OVERWORLD).addOptional(whiteShore);
        this.tag(Tags.Biomes.IS_SANDY).addOptional(whiteShore);
        // Structures: every one of our biomes can hold a stronghold, and every land biome a mineshaft and a ruined portal
        // (the beaches and the Joshua Tree Mesa, which has its own mesa mineshaft, are the exceptions).
        for (var biomeKey : NTBiomes.ALL) {
            var id = biomeKey.location();
            this.tag(BiomeTags.IS_OVERWORLD).addOptional(id);
            this.tag(BiomeTags.HAS_STRONGHOLD).addOptional(id);
            this.tag(BiomeTags.HAS_RUINED_PORTAL_STANDARD).addOptional(id);
            if (biomeKey.equals(NTBiomes.JOSHUA_TREE_MESA) || biomeKey.equals(NTBiomes.WHITESAND_SHORE)) continue;
            this.tag(BiomeTags.HAS_MINESHAFT).addOptional(id);
        }
        // the woods and shores that had no rock home yet (the fjord, meltwater basin and bog are covered above)
        this.tag(NTBiomeTags.HAS_LIMESTONE).addOptional(NTBiomes.BLUEBELL_WOODS.location());
        this.tag(NTBiomeTags.HAS_SLATE).addOptional(NTBiomes.MIRROR_MIRE.location());
        this.tag(NTBiomeTags.HAS_GNEISS).addOptional(fjord);
        this.tag(NTBiomeTags.HAS_SLATE).addOptional(fjord).addOptional(bog);

        // ---- climate and tree-type tags that were missing, so other mods and vanilla logic can classify every biome ----
        this.tag(Tags.Biomes.IS_TEMPERATE_OVERWORLD).addOptional(NTBiomes.PRAIRIE_SCRUB.location()).addOptional(NTBiomes.MATORRAL_HILLS.location());
        this.tag(Tags.Biomes.IS_DRY_OVERWORLD).addOptional(NTBiomes.MATORRAL_HILLS.location()).addOptional(NTBiomes.PRAIRIE_SCRUB.location());
        this.tag(Tags.Biomes.IS_JUNGLE_TREE).addOptional(karst).addOptional(monsoon);
        this.tag(Tags.Biomes.IS_SAVANNA_TREE).addOptional(NTBiomes.MIOMBO_WOODLAND.location()).addOptional(NTBiomes.SAHEL.location());
        this.tag(Tags.Biomes.IS_DECIDUOUS_TREE).addOptional(NTBiomes.MIOMBO_WOODLAND.location());
        this.tag(Tags.Biomes.IS_DENSE_VEGETATION_OVERWORLD).addOptional(NTBiomes.AUTUMNAL_TAIGA.location()).addOptional(NTBiomes.APPALACHIAN_HIGHLANDS.location())
                .addOptional(NTBiomes.OZARK_FOREST.location()).addOptional(NTBiomes.BLUE_GROVE.location()).addOptional(NTBiomes.MORAINE_HILLS.location())
                .addOptional(NTBiomes.PIEDMONT.location()).addOptional(NTBiomes.WILLOW_BOTTOMLAND.location()).addOptional(NTBiomes.ALDER_CARR.location())
                .addOptional(fjord).addOptional(NTBiomes.MIOMBO_WOODLAND.location());
        this.tag(Tags.Biomes.IS_SPARSE_VEGETATION_OVERWORLD).addOptional(NTBiomes.AMBER_SANDS.location()).addOptional(NTBiomes.MYRTLE_FIELDS.location()).addOptional(NTBiomes.LARCH_MUSKEG.location());
    }
}