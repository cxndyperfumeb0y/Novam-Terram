package net.candyperfumeboy.novamterram.brewing;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.item.NTItemTags;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Every tea the kettle makes, in one table that datagen turns into recipes and item tags.
 * <ul>
 *   <li>A {@link Herb} is a tag (novamterram:tea_herbs/NAME) of the plants that make the same tea, so a wild lavender works as
 *       well as a garden lavender. Other mods and packs can add to these tags.</li>
 *   <li>A {@link Brew} is one kettle recipe: how many of each herb one cup needs, and how long it takes.</li>
 * </ul>
 * Adding a tea: register the item in NTItems, add its herb here, add a Brew, add its description to NTLanguageProvider,
 * its texture and its item model.
 */
public final class NTTeas {
    private NTTeas() {}

    public record Herb(String name, List<Supplier<? extends ItemLike>> members) {
        public TagKey<Item> tag() {
            return TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                    ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "tea_herbs/" + name));
        }
    }

    /** One part of a brew: any item of the tag, this many per cup. */
    public record Part(TagKey<Item> tag, int perCup) {}

    public record Brew(String id, Supplier<? extends ItemLike> tea, List<Part> parts, int brewTime) {}

    public static final List<Herb> HERBS = new ArrayList<>();
    public static final List<Brew> BREWS = new ArrayList<>();

    @SafeVarargs
    private static Herb herb(String name, Supplier<? extends ItemLike>... members) {
        Herb herb = new Herb(name, List.of(members));
        HERBS.add(herb);
        return herb;
    }

    private static Part part(Herb herb, int perCup) {
        return new Part(herb.tag(), perCup);
    }

    private static void brew(String id, Supplier<? extends ItemLike> tea, int brewTime, Part... parts) {
        BREWS.add(new Brew(id, tea, List.of(parts), brewTime));
    }

    static {
        Herb lavender = herb("lavender", NTBlocks.LAVENDER, NTBlocks.WILD_LAVENDER);
        Herb heather = herb("heather", NTBlocks.HEATHER);
        Herb goldenrod = herb("goldenrod", NTBlocks.GOLDENROD, NTBlocks.GOLDEN_BROOM);
        Herb coneflower = herb("coneflower", NTBlocks.PURPLE_CONEFLOWER, NTBlocks.PRAIRIE_CLOVER);
        Herb columbine = herb("columbine", NTBlocks.WILD_COLUMBINE);
        Herb frostbell = herb("frostbell", NTBlocks.FROSTBELL, NTBlocks.GLACIER_LILY);
        Herb saffron = herb("saffron", NTItems.SAFFRON_THREADS);
        Herb sage = herb("sage", NTBlocks.SILVER_SAGE, NTBlocks.SAGEBRUSH);
        Herb myrtle = herb("myrtle", NTItems.MYRTLE_BERRY);
        Herb labrador = herb("labrador", NTBlocks.LABRADOR_TEA);
        Herb wintergreen = herb("wintergreen", NTBlocks.WINTERGREEN);
        Herb rosemary = herb("rosemary", NTBlocks.ROSEMARY);
        Herb gentian = herb("gentian", NTBlocks.ALPINE_GENTIAN);
        Herb poppy = herb("poppy", NTBlocks.CALIFORNIA_POPPY);
        Herb thistle = herb("thistle", NTBlocks.THISTLE);
        Herb spruce = herb("spruce", NTItems.SPRUCE_CONE);
        Herb marsh = herb("marsh", NTBlocks.PICKERELWEED, NTBlocks.CATTAIL);
        Herb cocoa = herb("cocoa", () -> Items.COCOA_BEANS);
        Herb pineapple = herb("pineapple", NTItems.PINEAPPLE);

        // Single herbs: two of the herb per cup
        brew("lavender_tea", NTItems.LAVENDER_TEA, 200, part(lavender, 2));
        brew("heather_tea", NTItems.HEATHER_TEA, 200, part(heather, 2));
        brew("goldenrod_tea", NTItems.GOLDENROD_TEA, 200, part(goldenrod, 2));
        brew("coneflower_tea", NTItems.CONEFLOWER_TEA, 200, part(coneflower, 2));
        brew("columbine_tea", NTItems.COLUMBINE_TEA, 200, part(columbine, 2));
        brew("frostbell_tea", NTItems.FROSTBELL_TEA, 200, part(frostbell, 2));
        brew("saffron_tea", NTItems.SAFFRON_TEA, 240, part(saffron, 2));
        brew("sage_tea", NTItems.SAGE_TEA, 200, part(sage, 2));
        brew("myrtle_tea", NTItems.MYRTLE_TEA, 200, part(myrtle, 2));
        brew("labrador_infusion", NTItems.LABRADOR_INFUSION, 240, part(labrador, 2));
        brew("wintergreen_tea", NTItems.WINTERGREEN_TEA, 200, part(wintergreen, 2));
        brew("rosemary_tea", NTItems.ROSEMARY_TEA, 200, part(rosemary, 2));
        brew("gentian_tea", NTItems.GENTIAN_TEA, 240, part(gentian, 2));
        brew("poppy_tea", NTItems.POPPY_TEA, 200, part(poppy, 2));
        brew("thistle_tea", NTItems.THISTLE_TEA, 200, part(thistle, 2));
        brew("spruce_tip_tea", NTItems.SPRUCE_TIP_TEA, 240, part(spruce, 2));
        brew("marsh_tea", NTItems.MARSH_TEA, 200, part(marsh, 2));
        brew("berry_tea", NTItems.BERRY_TEA, 200, new Part(NTItemTags.FORAGE_BERRIES, 3));
        brew("hot_chocolate", NTItems.HOT_CHOCOLATE, 160, part(cocoa, 2));
        brew("pineapple_juice", NTItems.PINEAPPLE_JUICE, 160, part(pineapple, 2));

        // Blends: one of each herb per cup, brewed longer, with more than one effect
        brew("meadow_blend", NTItems.MEADOW_BLEND, 300, part(lavender, 1), part(goldenrod, 1), part(coneflower, 1));
        brew("highland_blend", NTItems.HIGHLAND_BLEND, 300, part(heather, 1), part(wintergreen, 1), part(labrador, 1));
    }

    /** Called from the datagen to make sure the table above has been built. */
    public static void init() {}
}
