package net.candyperfumeboy.novamterram.item;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class NTItemTags {
    /** Any wild berry: the pie and honeyed berries take whichever you have. */
    public static final TagKey<Item> FORAGE_BERRIES = tag("forage_berries");
    /** Plants goats graze: feeding one heals an adult goat and speeds up a kid. */
    public static final TagKey<Item> GOAT_FORAGE = tag("goat_forage");
    /** Plants llamas graze: feeding one heals an adult llama and speeds up a cria. */
    public static final TagKey<Item> LLAMA_FORAGE = tag("llama_forage");

    /** The twelve village banner pattern items. */
    public static final TagKey<Item> VILLAGE_BANNER_PATTERNS = tag("village_banner_patterns");

    private NTItemTags() {}

    private static TagKey<Item> tag(String name) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, name));
    }
}
