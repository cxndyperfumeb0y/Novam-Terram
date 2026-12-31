package net.candyperfumeboy.novamterram;

import com.mojang.logging.LogUtils;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTParticles;
import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.candyperfumeboy.novamterram.entities.variants.NTBoatEntities;
import net.candyperfumeboy.novamterram.entities.variants.NTSignBlockEntities;
import net.candyperfumeboy.novamterram.item.NTCreativeModTabs;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.candyperfumeboy.novamterram.item.NTLootModifiers;
import net.candyperfumeboy.novamterram.worldgen.NTFeatures;
import net.candyperfumeboy.novamterram.worldgen.NTProcessors;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.candyperfumeboy.novamterram.worldgen.biome.NTTerrablender;
import net.candyperfumeboy.novamterram.worldgen.biome.surface.NTSurfaceRules;
import net.candyperfumeboy.novamterram.worldgen.tree.NTTreePlacers;
import net.minecraft.world.entity.npc.VillagerType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import terrablender.api.SurfaceRuleManager;

@Mod(NovamTerram.MOD_ID)
public class NovamTerram {
    public static final String MOD_ID = "novamterram";
    public static final Logger LOGGER = LogUtils.getLogger();

    public NovamTerram(IEventBus modEventBus, ModContainer modContainer) {
        // Registry Systems
        NTBlocks.register(modEventBus);
        NTItems.register(modEventBus);
        net.candyperfumeboy.novamterram.entities.NTAttachments.register(modEventBus);
        NTEntities.register(modEventBus);
        net.candyperfumeboy.novamterram.entities.NTSounds.register(modEventBus);
        NTBoatEntities.register(modEventBus);
        NTSignBlockEntities.register(modEventBus);
        NTParticles.register(modEventBus);
        net.candyperfumeboy.novamterram.brewing.NTBrewing.register(modEventBus);

        // Worldgen & Biomes
        NTBiomes.register(modEventBus);
        NTFeatures.register(modEventBus);
        NTProcessors.PROCESSORS.register(modEventBus);
        net.candyperfumeboy.novamterram.worldgen.structure.ConfigCondition.CONDITIONS.register(modEventBus);
        net.candyperfumeboy.novamterram.worldgen.structure.NTStructureTypes.register(modEventBus);
        NTTreePlacers.register(modEventBus);

        // Systems
        NTCreativeModTabs.register(modEventBus);
        NTLootModifiers.register(modEventBus);
        net.candyperfumeboy.novamterram.worldgen.NTBiomeModifierTypes.register(modEventBus);

        // Lifecycle Events
        modEventBus.addListener(this::commonSetup);

        // Config
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
            NovamTerramClient.registerConfigScreen(modContainer);
        }
    }

    /**
     * Villagers in our biomes dress for the climate they live in (anything not listed stays plains). Written into the
     * neoforge villager_types data map by NTDataMapProvider, which replaces the deprecated VillagerType.BY_BIOME table.
     */
    public static java.util.Map<VillagerType, java.util.List<net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome>>> villagerTypes() {
        var map = new java.util.LinkedHashMap<VillagerType, java.util.List<net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome>>>();
        map.put(VillagerType.TAIGA, java.util.List.of(NTBiomes.BLUE_GROVE, NTBiomes.AUTUMNAL_TAIGA, NTBiomes.SILVERBIRCH_TAIGA,
                NTBiomes.BLACKWOOD_FOREST, NTBiomes.LARCH_MUSKEG, NTBiomes.ADIRONDACK_HIGHLANDS, NTBiomes.FJORD_COAST,
                NTBiomes.MORAINE_HILLS));
        map.put(VillagerType.SNOW, java.util.List.of(NTBiomes.THAW_MEADOWS));
        map.put(VillagerType.JUNGLE, java.util.List.of(NTBiomes.KARST_JUNGLE, NTBiomes.RAINFOREST, NTBiomes.CLOUD_FOREST, NTBiomes.VOLCANIC_JUNGLE,
                NTBiomes.MONSOON_FOREST, NTBiomes.WHITESAND_SHORE));
        map.put(VillagerType.SAVANNA, java.util.List.of(NTBiomes.MIOMBO_WOODLAND, NTBiomes.SAHEL, NTBiomes.AEGEAN, NTBiomes.MAQUIS,
                NTBiomes.MATORRAL_HILLS, NTBiomes.COASTAL_CHAPARRAL));
        map.put(VillagerType.DESERT, java.util.List.of(NTBiomes.AMBER_SANDS, NTBiomes.JOSHUA_TREE_MESA, NTBiomes.RIVERINE_OASIS));
        map.put(VillagerType.SWAMP, java.util.List.of(NTBiomes.CRANBERRY_BOG, NTBiomes.CYPRESS_FEN, NTBiomes.MIRROR_MIRE,
                NTBiomes.ALDER_CARR, NTBiomes.WILLOW_BOTTOMLAND));
        return map;
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // 1. TerraBlender Setup
            NTTerrablender.registerRegions();
            SurfaceRuleManager.addSurfaceRules(
                    SurfaceRuleManager.RuleCategory.OVERWORLD,
                    MOD_ID,
                    NTSurfaceRules.makeRules()
            );

            // 2. Wood Logic Registration (Axe Stripping & Flammability)
            NTBlocks.registerWoodLogic();

            // 3. Villagers in the Blue Spruce villages wear taiga clothing (not plains)

            LOGGER.info("Novam Terram common setup complete.");
        });
    }
}