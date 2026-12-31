package net.candyperfumeboy.novamterram.worldgen.tree;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.worldgen.NTConfiguredFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.Optional;

/**
 * What each sapling grows into. A grower picks a tree shape by its configured-feature key
 * (the keys live in NTConfiguredFeatures; the shapes are in NTConfiguredTrees).
 */
public final class NTTreeGrowers {
    private NTTreeGrowers() {}

    // ---- Single trees (one sapling grows one shape) ----
    public static final TreeGrower TEAK = single("teak", NTConfiguredFeatures.TEAK_TREE_KEY);
    public static final TreeGrower PALM = single("palm", NTConfiguredFeatures.PALM_TREE_KEY);
    public static final TreeGrower SPOREWOOD = single("sporewood", NTConfiguredFeatures.SPOREWOOD_TREE_KEY);
    public static final TreeGrower BALSA = single("balsa", NTConfiguredFeatures.BALSA_TREE_KEY);
    public static final TreeGrower MAHOGANY = single("mahogany", NTConfiguredFeatures.MAHOGANY_SHRUB_KEY);
    public static final TreeGrower ASPEN = single("aspen", NTConfiguredFeatures.SILVER_ASPEN_KEY);
    public static final TreeGrower HICKORY = single("hickory", NTConfiguredFeatures.HICKORY_TREE_KEY);
    public static final TreeGrower RED_CEDAR = single("red_cedar", NTConfiguredFeatures.RED_CEDAR_TREE_KEY);
    public static final TreeGrower OLIVE = single("olive", NTConfiguredFeatures.OLIVE_TREE_KEY);
    public static final TreeGrower PAULOWNIA = single("paulownia", NTConfiguredFeatures.PAULOWNIA_TREE_KEY);

    public static final TreeGrower WHITE_PAULOWNIA = single("white_paulownia", NTConfiguredFeatures.WHITE_PAULOWNIA_TREE_KEY);
    public static final TreeGrower VIOLET_PAULOWNIA = single("violet_paulownia", NTConfiguredFeatures.VIOLET_PAULOWNIA_TREE_KEY);
    public static final TreeGrower JOSHUA = single("joshua", NTConfiguredFeatures.JOSHUA_TREE_KEY);
    public static final TreeGrower JACARANDA = single("jacaranda", NTConfiguredFeatures.JACARANDA_TREE_KEY);
    public static final TreeGrower BAOBAB = single("baobab", NTConfiguredFeatures.SAVANNA_BAOBAB_KEY);
    public static final TreeGrower MIOMBO = single("miombo", NTConfiguredFeatures.MIOMBO_TREE_KEY);
    public static final TreeGrower WILLOW = single("weeping_willow", NTConfiguredFeatures.WILLOW_TREE_KEY);
    public static final TreeGrower ALDER = single("alder", NTConfiguredFeatures.ALDER_TREE_KEY);
    public static final TreeGrower POPLAR = single("poplar", NTConfiguredFeatures.POPLAR_TREE_KEY);
    public static final TreeGrower CYPRESS = single("cypress", NTConfiguredFeatures.CYPRESS_TREE_KEY);
    public static final TreeGrower ROSEWOOD = single("rosewood", NTConfiguredFeatures.ROSEWOOD_TREE_KEY);
    public static final TreeGrower WISTERIA = single("wisteria", NTConfiguredFeatures.WISTERIA_TREE_KEY);

    // ---- Flowering myrtles ----
    public static final TreeGrower WHITE_MYRTLE = single("white_myrtle", NTConfiguredFeatures.WHITE_MYRTLE_TREE_KEY);
    public static final TreeGrower RED_MYRTLE = single("red_myrtle", NTConfiguredFeatures.RED_MYRTLE_TREE_KEY);
    public static final TreeGrower PURPLE_MYRTLE = single("purple_myrtle", NTConfiguredFeatures.PURPLE_MYRTLE_TREE_KEY);

    // ---- Trees with a big 2x2 version ----
    /** Blue spruce: grows a blue fir (tiered spire) from one sapling. */
    public static final TreeGrower BLUE_SPRUCE = single("blue_spruce", NTConfiguredFeatures.BLUE_FIR_KEY);
    /** The autumnal pines grow a tall pine from four saplings, or a small one from one. */
    public static final TreeGrower ORANGE_AUTUMNAL_PINE = withMega("orange_autumnal_pine",
            NTConfiguredFeatures.ORANGE_AUTUMNAL_PINE, NTConfiguredFeatures.SMALL_ORANGE_PINE);
    public static final TreeGrower YELLOW_AUTUMNAL_PINE = withMega("yellow_autumnal_pine",
            NTConfiguredFeatures.YELLOW_AUTUMNAL_PINE, NTConfiguredFeatures.SMALL_YELLOW_PINE);

    public static final TreeGrower ALMOND = single("almond", NTConfiguredFeatures.ALMOND_TREE_KEY);
    public static final TreeGrower PISTACHIO = single("pistachio", NTConfiguredFeatures.PISTACHIO_TREE_KEY);

    /** Maple: a red maple from one sapling, the rare giant red mega tree from four. */
    public static final TreeGrower MAPLE = withMega("maple",
            NTConfiguredFeatures.RED_MEGA_TREE, NTConfiguredFeatures.RED_MAPLE_TREE);

    /** Larch grows the lacy cone; silverbirch saplings grow the weeping form (the others are placed by the world, not planted). */
    public static final TreeGrower LARCH = single("larch", NTConfiguredFeatures.LARCH_TREE_KEY);
    /** Red spruce: the dark Blackwood spruce from one sapling, the giant from four. */
    public static final TreeGrower RED_SPRUCE = withMega("red_spruce",
            NTConfiguredFeatures.GREAT_RED_SPRUCE_KEY, NTConfiguredFeatures.RED_SPRUCE_TREE_KEY);
    public static final TreeGrower SILVERBIRCH = single("silverbirch", NTConfiguredFeatures.SILVERBIRCH_WEEPING_KEY);

    private static TreeGrower single(String name, ResourceKey<ConfiguredFeature<?, ?>> tree) {
        return new TreeGrower(NovamTerram.MOD_ID + ":" + name, Optional.empty(), Optional.of(tree), Optional.empty());
    }

    private static TreeGrower withMega(String name, ResourceKey<ConfiguredFeature<?, ?>> mega, ResourceKey<ConfiguredFeature<?, ?>> tree) {
        return new TreeGrower(NovamTerram.MOD_ID + ":" + name, Optional.of(mega), Optional.of(tree), Optional.empty());
    }
}
