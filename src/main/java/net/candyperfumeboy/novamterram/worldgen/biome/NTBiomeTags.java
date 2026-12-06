package net.candyperfumeboy.novamterram.worldgen.biome;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

/**
 * Biome tags that say where each type of rock forms. The biomes in each tag are listed in NTBiomeTagsProvider,
 * so changing where a rock appears is a matter of editing that list and running datagen.
 */
public class NTBiomeTags {
    /** Mountains and hills: metamorphic marble. */
    public static final TagKey<Biome> HAS_MARBLE = tag("has_marble");
    /** Coasts, rivers, swamps, jungles and the Mediterranean biomes: sedimentary limestone. */
    public static final TagKey<Biome> HAS_LIMESTONE = tag("has_limestone");
    /** Cold forests and taigas: dark slate. */
    public static final TagKey<Biome> HAS_SLATE = tag("has_slate");
    /** Deserts, savannas, badlands and volcanic ground: green serpentinite. */
    public static final TagKey<Biome> HAS_SERPENTINITE = tag("has_serpentinite");

    /** Volcanic ground: pink-red rhyolite. */
    public static final TagKey<Biome> HAS_RHYOLITE = tag("has_rhyolite");
    /** Old forests and windswept hills: banded gneiss. */
    public static final TagKey<Biome> HAS_GNEISS = tag("has_gneiss");
    /** Dry, hot ground and springs: cream travertine. */
    public static final TagKey<Biome> HAS_TRAVERTINE = tag("has_travertine");

    private static TagKey<Biome> tag(String name) {
        return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, name));
    }
}
