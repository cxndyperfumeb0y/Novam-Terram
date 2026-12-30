package net.candyperfumeboy.novamterram.worldgen.tree;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class NTTreePlacers {
    public static final DeferredRegister<TrunkPlacerType<?>> TRUNK_PLACERS =
            DeferredRegister.create(Registries.TRUNK_PLACER_TYPE, NovamTerram.MOD_ID);

    public static final DeferredRegister<FoliagePlacerType<?>> FOLIAGE_PLACERS =
            DeferredRegister.create(Registries.FOLIAGE_PLACER_TYPE, NovamTerram.MOD_ID);

    public static final DeferredRegister<TreeDecoratorType<?>> DECORATORS =
            DeferredRegister.create(Registries.TREE_DECORATOR_TYPE, NovamTerram.MOD_ID);

    // A bee-nest decorator that cannot crash on trees with no logs
    public static final DeferredHolder<TreeDecoratorType<?>, TreeDecoratorType<SafeBeehiveDecorator>> SAFE_BEEHIVE =
            DECORATORS.register("safe_beehive", () -> new TreeDecoratorType<>(SafeBeehiveDecorator.CODEC));

    // Bark on every side for the foot of big trunks
    public static final DeferredHolder<TreeDecoratorType<?>, TreeDecoratorType<TrunkBaseDecorator>> TRUNK_BASE =
            DECORATORS.register("trunk_base", () -> new TreeDecoratorType<>(TrunkBaseDecorator.CODEC));

    // Glowing mushrooms around the foot of the Blue Grove's giant trees
    public static final DeferredHolder<TreeDecoratorType<?>, TreeDecoratorType<GlowGardenTreeDecorator>> GLOW_GARDEN =
            DECORATORS.register("glow_garden", () -> new TreeDecoratorType<>(GlowGardenTreeDecorator.CODEC));

    // --- TRUNKS ---
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<CypressTrunkPlacer>> CYPRESS_TRUNK_PLACER =
            TRUNK_PLACERS.register("cypress_trunk_placer", () -> new TrunkPlacerType<>(CypressTrunkPlacer.CODEC));

    // Maples
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<MapleTrunkPlacer>> MAPLE_TRUNK_PLACER =
            TRUNK_PLACERS.register("maple_trunk_placer", () -> new TrunkPlacerType<>(MapleTrunkPlacer.CODEC));

    // The mega autumn trees
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<AutumnMegaTrunkPlacer>> AUTUMN_MEGA_TRUNK_PLACER =
            TRUNK_PLACERS.register("autumn_mega_trunk_placer", () -> new TrunkPlacerType<>(AutumnMegaTrunkPlacer.CODEC));

    // Ancient Oak
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<AncientOakTrunkPlacer>> ANCIENT_OAK_TRUNK_PLACER =
            TRUNK_PLACERS.register("ancient_oak_trunk_placer", () -> new TrunkPlacerType<>(AncientOakTrunkPlacer.CODEC));

    // Aspen
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<AspenTrunkPlacer>> ASPEN_TRUNK_PLACER =
            TRUNK_PLACERS.register("aspen_trunk_placer", () -> new TrunkPlacerType<>(AspenTrunkPlacer.CODEC));

    // Ozark hickory and red cedar
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<HickoryTrunkPlacer>> HICKORY_TRUNK_PLACER =
            TRUNK_PLACERS.register("hickory_trunk_placer", () -> new TrunkPlacerType<>(HickoryTrunkPlacer.CODEC));
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<RedCedarTrunkPlacer>> RED_CEDAR_TRUNK_PLACER =
            TRUNK_PLACERS.register("red_cedar_trunk_placer", () -> new TrunkPlacerType<>(RedCedarTrunkPlacer.CODEC));

    // --- FOLIAGE ---
    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<AutumnMegaFoliagePlacer>> AUTUMN_MEGA_FOLIAGE_PLACER =
            FOLIAGE_PLACERS.register("autumn_mega_foliage_placer", () -> new FoliagePlacerType<>(AutumnMegaFoliagePlacer.CODEC));

    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<AncientOakFoliagePlacer>> ANCIENT_OAK_FOLIAGE_PLACER =
            FOLIAGE_PLACERS.register("ancient_oak_foliage_placer", () -> new FoliagePlacerType<>(AncientOakFoliagePlacer.CODEC));


    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<AspenFoliagePlacer>> ASPEN_FOLIAGE_PLACER =
            FOLIAGE_PLACERS.register("aspen_foliage_placer", () -> new FoliagePlacerType<>(AspenFoliagePlacer.CODEC));

    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<HickoryFoliagePlacer>> HICKORY_FOLIAGE_PLACER =
            FOLIAGE_PLACERS.register("hickory_foliage_placer", () -> new FoliagePlacerType<>(HickoryFoliagePlacer.CODEC));
    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<RedCedarFoliagePlacer>> RED_CEDAR_FOLIAGE_PLACER =
            FOLIAGE_PLACERS.register("red_cedar_foliage_placer", () -> new FoliagePlacerType<>(RedCedarFoliagePlacer.CODEC));

    public static void register(IEventBus eventBus) {
        TRUNK_PLACERS.register(eventBus);
        FOLIAGE_PLACERS.register(eventBus);
        DECORATORS.register(eventBus);
    }}
