package net.candyperfumeboy.novamterram;

import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.client.GourdHeadLayer;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTParticles;
import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.candyperfumeboy.novamterram.entities.NTModelLayers;
import net.candyperfumeboy.novamterram.entities.custom.bears.BrownBearRenderer;
import net.candyperfumeboy.novamterram.entities.custom.seal.SealModel;
import net.candyperfumeboy.novamterram.entities.custom.seal.SealRenderer;
import net.candyperfumeboy.novamterram.entities.custom.bears.NTBearModel;
import net.candyperfumeboy.novamterram.entities.custom.bears.SpectacledBearRenderer;
import net.candyperfumeboy.novamterram.entities.custom.faun.FaunModel;
import net.candyperfumeboy.novamterram.entities.custom.faun.FaunRenderer;
import net.candyperfumeboy.novamterram.entities.custom.foxes.NTFoxRenderer;
import net.candyperfumeboy.novamterram.entities.custom.hyena.HyenaModel;
import net.candyperfumeboy.novamterram.entities.custom.hyena.HyenaRenderer;
import net.candyperfumeboy.novamterram.entities.custom.songbird.SongbirdModel;
import net.candyperfumeboy.novamterram.entities.custom.songbird.SongbirdRenderer;
import net.candyperfumeboy.novamterram.entities.custom.ocelot.NTOcelotRenderer;
import net.candyperfumeboy.novamterram.entities.variants.NTBoatEntities;
import net.candyperfumeboy.novamterram.entities.variants.NTBoatRenderer;
import net.candyperfumeboy.novamterram.entities.variants.NTSignBlockEntities;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.FoxModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.CherryParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;

@EventBusSubscriber(modid = NovamTerram.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class NovamTerramClient {

    /** Adds the "Config" button to this mod in the Mods screen, so the on/off switches can be changed in game. */
    public static void registerConfigScreen(net.neoforged.fml.ModContainer container) {
        container.registerExtensionPoint(net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,
                net.neoforged.neoforge.client.gui.ConfigurationScreen::new);
    }

    // ---- Myrtle leaves and carpets follow the biome's foliage colour (only the grey leaf layer is tinted; the blossoms keep their own colour) ----

    private static int whiten(int rgb, float amount) {
        int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
        r += (int) ((255 - r) * amount);
        g += (int) ((255 - g) * amount);
        b += (int) ((255 - b) * amount);
        return (r << 16) | (g << 8) | b;
    }

    private static int myrtleTint(net.minecraft.world.level.BlockAndTintGetter level, net.minecraft.core.BlockPos pos, float whiten) {
        int foliage = (level != null && pos != null)
                ? net.minecraft.client.renderer.BiomeColors.getAverageFoliageColor(level, pos)
                : net.minecraft.world.level.FoliageColor.getDefaultColor();
        return whiten(foliage, whiten);
    }

    @SubscribeEvent
    public static void onBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> level != null && pos != null
                        ? net.minecraft.client.renderer.BiomeColors.getAverageFoliageColor(level, pos)
                        : net.minecraft.world.level.FoliageColor.getDefaultColor(),
                NTBlocks.BAOBAB.leaves.get());
        event.register((state, level, pos, tint) -> myrtleTint(level, pos, 0.0F),
                NTBlocks.WHITE_MYRTLE_LEAVES.get(), NTBlocks.MYRTLE_LEAF_CARPET.get());
        event.register((state, level, pos, tint) -> myrtleTint(level, pos, 0.0F),
                NTBlocks.RED_MYRTLE_LEAVES.get(), NTBlocks.RED_MYRTLE_LEAF_CARPET.get());
        event.register((state, level, pos, tint) -> myrtleTint(level, pos, 0.0F),
                NTBlocks.PURPLE_MYRTLE_LEAVES.get(), NTBlocks.PURPLE_MYRTLE_LEAF_CARPET.get());
    }

    @SubscribeEvent
    public static void onItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tint) -> net.minecraft.world.level.FoliageColor.getDefaultColor(), NTBlocks.BAOBAB.leaves.get());
        event.register((stack, tint) -> whiten(net.minecraft.world.level.FoliageColor.getDefaultColor(), 0.0F),
                NTBlocks.WHITE_MYRTLE_LEAVES.get(), NTBlocks.MYRTLE_LEAF_CARPET.get());
        event.register((stack, tint) -> whiten(net.minecraft.world.level.FoliageColor.getDefaultColor(), 0.0F),
                NTBlocks.RED_MYRTLE_LEAVES.get(), NTBlocks.RED_MYRTLE_LEAF_CARPET.get(),
                NTBlocks.PURPLE_MYRTLE_LEAVES.get(), NTBlocks.PURPLE_MYRTLE_LEAF_CARPET.get());
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (NTWoodSet wood : NTBlocks.WOOD_SETS) {
                Sheets.addWoodType(wood.woodType);
            }
        });
    }

    /** This mod's pumpkins and squashes on snow golems' heads. */
    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        if (event.getRenderer(EntityType.LLAMA) instanceof net.minecraft.client.renderer.entity.LlamaRenderer renderer) {
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.herd.HerdMarkingLayer<>(renderer, "llama"));
        }
        if ((Object) event.getRenderer(EntityType.TRADER_LLAMA) instanceof net.minecraft.client.renderer.entity.LlamaRenderer renderer) {
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.herd.HerdMarkingLayer<>(renderer, "llama"));
        }
        if (event.getRenderer(EntityType.TURTLE) instanceof net.minecraft.client.renderer.entity.TurtleRenderer renderer) {
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.coats.VanillaCoatLayer<>(renderer,
                    e -> net.minecraft.resources.ResourceLocation.withDefaultNamespace("textures/entity/turtle/big_sea_turtle.png"),
                    net.candyperfumeboy.novamterram.entities.custom.coats.MobCoats.TURTLE, e -> false));
        }
        if (event.getRenderer(EntityType.WOLF) instanceof net.minecraft.client.renderer.entity.WolfRenderer renderer) {
            // tamed wolves keep their own vanilla coat so the collar and armour show; angry wild wolves use the angry texture
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.coats.VanillaCoatLayer<>(renderer,
                    e -> net.minecraft.resources.ResourceLocation.withDefaultNamespace(e.isAngry() ? "textures/entity/wolf/wolf_angry.png" : "textures/entity/wolf/wolf.png"),
                    net.candyperfumeboy.novamterram.entities.custom.coats.MobCoats.WOLF, net.minecraft.world.entity.animal.Wolf::isTame));
        }
        if (event.getRenderer(EntityType.CAMEL) instanceof net.minecraft.client.renderer.entity.CamelRenderer renderer) {
            // the coat is a whole redrawn camel texture; the saddle and bridle in it are left as in vanilla
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.coats.VanillaCoatLayer<>(renderer,
                    e -> ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/camel/camel_"
                            + net.candyperfumeboy.novamterram.entities.custom.coats.MobCoats.CAMEL_NAMES[net.candyperfumeboy.novamterram.entities.custom.coats.MobCoats.get(e)] + ".png"),
                    net.candyperfumeboy.novamterram.entities.custom.coats.MobCoats.CAMEL, e -> false));
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.herd.HerdMarkingLayer<>(renderer, "camel"));
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.camel.CamelArmorLayer(renderer));
        }
        if (event.getRenderer(EntityType.DONKEY) instanceof net.minecraft.client.renderer.entity.ChestedHorseRenderer<?> renderer) {
            equineCoats(renderer, "donkey", net.candyperfumeboy.novamterram.entities.custom.coats.MobCoats.DONKEY,
                    net.candyperfumeboy.novamterram.entities.custom.coats.MobCoats.DONKEY_NAMES);
        }
        if (event.getRenderer(EntityType.MULE) instanceof net.minecraft.client.renderer.entity.ChestedHorseRenderer<?> renderer) {
            equineCoats(renderer, "mule", net.candyperfumeboy.novamterram.entities.custom.coats.MobCoats.MULE,
                    net.candyperfumeboy.novamterram.entities.custom.coats.MobCoats.MULE_NAMES);
        }
        if (event.getRenderer(EntityType.GOAT) instanceof net.minecraft.client.renderer.entity.GoatRenderer renderer) {
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.herd.GoatCoatLayer<>(renderer));
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.herd.GoatBellLayer(renderer, event.getEntityModels()));
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.herd.HerdMarkingLayer<>(renderer, "goat"));
        }
        if (event.getRenderer(EntityType.SNOW_GOLEM) instanceof net.minecraft.client.renderer.entity.SnowGolemRenderer renderer) {
            renderer.addLayer(new GourdHeadLayer(renderer));
        }
    }


    /** Donkey and mule coats are drawn over the vanilla texture; their saddle is a separate, slightly larger model and stays visible. */
    private static <T extends net.minecraft.world.entity.animal.horse.AbstractChestedHorse> void equineCoats(
            net.minecraft.client.renderer.entity.ChestedHorseRenderer<T> renderer, String kind, int[] tints, String[] names) {
        renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.coats.VanillaCoatLayer<>(renderer,
                e -> ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/horse/" + kind + "_"
                        + names[net.candyperfumeboy.novamterram.entities.custom.coats.MobCoats.get(e)] + ".png"),
                tints, e -> false));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(NTEntities.SILVER_FOX.get(), context -> new NTFoxRenderer(context, "silver_fox"));
        event.registerEntityRenderer(NTEntities.DESERT_FOX.get(), context -> new NTFoxRenderer(context, "warm_fox"));
        event.registerEntityRenderer(NTEntities.SPECTACLED_BEAR.get(), SpectacledBearRenderer::new);
        event.registerEntityRenderer(NTEntities.BROWN_BEAR.get(), BrownBearRenderer::new);
        event.registerEntityRenderer(NTEntities.SUN_BEAR.get(), net.candyperfumeboy.novamterram.entities.custom.bears.SunBearRenderer::new);
        event.registerEntityRenderer(NTEntities.SEAL.get(), SealRenderer::new);
        event.registerEntityRenderer(NTEntities.OTTER.get(), net.candyperfumeboy.novamterram.entities.custom.otter.OtterRenderer::new);
        // every dolphin gets the varied skins; the river dolphin its pink one
        event.<net.minecraft.world.entity.animal.Dolphin>registerEntityRenderer(EntityType.DOLPHIN, net.candyperfumeboy.novamterram.entities.custom.dolphin.NTDolphinRenderer::new);
        event.<net.minecraft.world.entity.animal.Dolphin>registerEntityRenderer(NTEntities.RIVER_DOLPHIN.get(), net.candyperfumeboy.novamterram.entities.custom.dolphin.NTDolphinRenderer::new);
        event.<net.minecraft.world.entity.animal.Dolphin>registerEntityRenderer(NTEntities.DOLPHIN_CALF.get(), net.candyperfumeboy.novamterram.entities.custom.dolphin.NTDolphinRenderer::new);
        event.registerEntityRenderer(NTEntities.PIKE.get(), c -> new net.candyperfumeboy.novamterram.entities.custom.fish.NTFishRenderer(c, "pike", true, 1.2F));
        event.registerEntityRenderer(NTEntities.PERCH.get(), c -> new net.candyperfumeboy.novamterram.entities.custom.fish.NTFishRenderer(c, "perch", false, 1.0F));
        event.registerEntityRenderer(NTEntities.ARAPAIMA.get(), c -> new net.candyperfumeboy.novamterram.entities.custom.fish.NTFishRenderer(c, "arapaima", true, 1.7F));
        event.registerEntityRenderer(NTEntities.SARDINE.get(), c -> new net.candyperfumeboy.novamterram.entities.custom.fish.NTFishRenderer(c, "sardine", false, 0.7F));
        event.registerEntityRenderer(NTEntities.CLOWNFISH.get(), c -> new net.candyperfumeboy.novamterram.entities.custom.fish.NTFishRenderer(c, "clownfish", false, 0.7F));
        for (net.candyperfumeboy.novamterram.entities.custom.fish.NTFish.Species fish : net.candyperfumeboy.novamterram.entities.custom.fish.NTFish.ALL) {
            event.registerEntityRenderer(fish.type.get(), c -> new net.candyperfumeboy.novamterram.entities.custom.fish.NTFishRenderer(c, fish.name, fish.salmonBody, fish.scale));
        }

        // This renderer now handles its own OcelotCollarLayer internally!
        event.registerEntityRenderer(EntityType.OCELOT, NTOcelotRenderer::new);
        event.registerEntityRenderer(NTEntities.HYENA.get(), HyenaRenderer::new);

        event.registerEntityRenderer(NTEntities.SONGBIRD.get(), SongbirdRenderer::new);
        event.registerEntityRenderer(NTEntities.FAUN.get(), FaunRenderer::new);
        // --- Boats ---
        for (NTWoodSet wood : NTBlocks.WOOD_SETS) {
            String name = wood.name;
            event.registerEntityRenderer(NTBoatEntities.getBoatEntity(name, false).get(),
                    context -> new NTBoatRenderer(context, false, getBoatLayer(name, false), name));
            event.registerEntityRenderer(NTBoatEntities.getBoatEntity(name, true).get(),
                    context -> new NTBoatRenderer(context, true, getBoatLayer(name, true), name));
        }

        event.registerBlockEntityRenderer(NTSignBlockEntities.SIGN.get(), SignRenderer::new);
        event.registerBlockEntityRenderer(NTSignBlockEntities.HANGING_SIGN.get(), HangingSignRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (String fishName : net.candyperfumeboy.novamterram.entities.custom.fish.NTFishModels.NAMES) {
            event.registerLayerDefinition(net.candyperfumeboy.novamterram.entities.custom.fish.NTFishModels.layer(fishName),
                    () -> net.candyperfumeboy.novamterram.entities.custom.fish.NTFishModels.create(fishName));
        }
        event.registerLayerDefinition(NTModelLayers.SILVER_FOX_LAYER, FoxModel::createBodyLayer);
        event.registerLayerDefinition(NTModelLayers.DESERT_FOX_LAYER, FoxModel::createBodyLayer);
        event.registerLayerDefinition(NTModelLayers.SONGBIRD_LAYER, SongbirdModel::createBodyLayer);
        event.registerLayerDefinition(NTModelLayers.FAUN_LAYER, FaunModel::createBodyLayer);
        event.registerLayerDefinition(NTModelLayers.BROWN_BEAR_LAYER, NTBearModel::createBrownBodyLayer);
        event.registerLayerDefinition(NTModelLayers.SEAL_LAYER, SealModel::createBodyLayer);
        event.registerLayerDefinition(NTModelLayers.OTTER_LAYER, net.candyperfumeboy.novamterram.entities.custom.otter.OtterModel::createBodyLayer);
        event.registerLayerDefinition(NTModelLayers.GOAT_BELL_LAYER, net.candyperfumeboy.novamterram.entities.custom.herd.GoatBellLayer::createLayer);
        event.registerLayerDefinition(NTModelLayers.SPECTACLED_BEAR_LAYER, NTBearModel::createBodyLayer);
        event.registerLayerDefinition(NTModelLayers.SPECTACLED_SADDLE_LAYER, NTBearModel::createSaddleLayer);
        event.registerLayerDefinition(NTModelLayers.SUN_BEAR_LAYER, NTBearModel::createSunBodyLayer);
        event.registerLayerDefinition(NTModelLayers.HYENA_LAYER, HyenaModel::createBodyLayer);

        // --- Boats ---
        for (NTWoodSet wood : NTBlocks.WOOD_SETS) {
            event.registerLayerDefinition(getBoatLayer(wood.name, false), BoatModel::createBodyModel);
            event.registerLayerDefinition(getBoatLayer(wood.name, true), ChestBoatModel::createBodyModel);
        }
    }

    // --- Helpers ---

    public static ModelLayerLocation getBoatLayer(String wood, boolean chest) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, (chest ? "chest_boat/" : "boat/") + wood), "main");
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        // Every falling leaf drifts the same way as vanilla cherry petals, only the picture differs
        for (DeferredHolder<ParticleType<?>, SimpleParticleType> particle : List.of(
                NTParticles.BLUE_SPRUCE_LEAF, NTParticles.ORANGE_LEAF, NTParticles.YELLOW_LEAF, NTParticles.RED_LEAF,
                NTParticles.PAULOWNIA_LEAF, NTParticles.MYRTLE_LEAF, NTParticles.RED_MYRTLE_LEAF,
                NTParticles.PURPLE_MYRTLE_LEAF)) {
            event.registerSpriteSet(particle.get(), sprites ->
                    (type, level, x, y, z, dx, dy, dz) -> new FallingLeafParticle(level, x, y, z, sprites));
        }
    }

    /** CherryParticle's constructor is protected, so it needs this small subclass to be created from here. */
    private static class FallingLeafParticle extends CherryParticle {
        FallingLeafParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
            super(level, x, y, z, sprites);
        }
    }
}
