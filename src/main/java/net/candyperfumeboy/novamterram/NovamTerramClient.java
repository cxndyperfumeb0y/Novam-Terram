package net.candyperfumeboy.novamterram;

import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.client.GolemTrimLayer;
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
        // trimmed golem plating: the pattern overlay layer takes the material's colour
        event.register((stack, tintIndex) -> {
            net.candyperfumeboy.novamterram.golemtrim.GolemTrim trim = stack.get(net.candyperfumeboy.novamterram.golemtrim.NTGolemTrims.TRIM_COMPONENT.get());
            return tintIndex == 1 && trim != null
                    ? 0xFF000000 | net.candyperfumeboy.novamterram.golemtrim.NTGolemTrims.colourOf(trim.material()) : -1;
        }, net.candyperfumeboy.novamterram.item.NTItems.GOLEM_PLATING.get());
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
            // the pattern picks the golem plating's icon model (0.1 per pattern, in the order of NTGolemTrims.PATTERNS)
            net.minecraft.client.renderer.item.ItemProperties.register(net.candyperfumeboy.novamterram.item.NTItems.GOLEM_PLATING.get(),
                    ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "golem_pattern"), (stack, level, entity, seed) -> {
                        net.candyperfumeboy.novamterram.golemtrim.GolemTrim trim = stack.get(net.candyperfumeboy.novamterram.golemtrim.NTGolemTrims.TRIM_COMPONENT.get());
                        return trim == null ? 0.0F
                                : (net.candyperfumeboy.novamterram.golemtrim.NTGolemTrims.PATTERNS.indexOf(trim.pattern()) + 1) * 0.1F;
                    });
        });
    }

    /** Golem trims on iron golems, and this mod's pumpkins and squashes on snow golems' heads. */
    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        if (event.getRenderer(EntityType.IRON_GOLEM) instanceof net.minecraft.client.renderer.entity.IronGolemRenderer renderer) {
            renderer.addLayer(new GolemTrimLayer(renderer, event.getEntityModels()));
        }
        if (event.getRenderer(EntityType.LLAMA) instanceof net.minecraft.client.renderer.entity.LlamaRenderer renderer) {
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.herd.HerdMarkingLayer<>(renderer, "llama"));
        }
        if ((Object) event.getRenderer(EntityType.TRADER_LLAMA) instanceof net.minecraft.client.renderer.entity.LlamaRenderer renderer) {
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.herd.HerdMarkingLayer<>(renderer, "llama"));
        }
        if (event.getRenderer(EntityType.PIG) instanceof net.minecraft.client.renderer.entity.PigRenderer renderer) {
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.coats.VanillaCoatLayer<>(renderer,
                    e -> net.minecraft.resources.ResourceLocation.withDefaultNamespace("textures/entity/pig/pig.png"),
                    net.candyperfumeboy.novamterram.entities.custom.coats.MobCoats.PIG, net.minecraft.world.entity.animal.Pig::isSaddled));
        }
        if (event.getRenderer(EntityType.COW) instanceof net.minecraft.client.renderer.entity.CowRenderer renderer) {
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.coats.VanillaCoatLayer<>(renderer,
                    e -> net.minecraft.resources.ResourceLocation.withDefaultNamespace("textures/entity/cow/cow.png"),
                    net.candyperfumeboy.novamterram.entities.custom.coats.MobCoats.COW, e -> false));
        }
        if (event.getRenderer(EntityType.CHICKEN) instanceof net.minecraft.client.renderer.entity.ChickenRenderer renderer) {
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.coats.VanillaCoatLayer<>(renderer,
                    e -> net.minecraft.resources.ResourceLocation.withDefaultNamespace("textures/entity/chicken.png"),
                    net.candyperfumeboy.novamterram.entities.custom.coats.MobCoats.CHICKEN, e -> false));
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
        if (event.getRenderer(EntityType.GOAT) instanceof net.minecraft.client.renderer.entity.GoatRenderer renderer) {
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.herd.GoatCoatLayer<>(renderer));
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.herd.GoatBellLayer(renderer, event.getEntityModels()));
            renderer.addLayer(new net.candyperfumeboy.novamterram.entities.custom.herd.HerdMarkingLayer<>(renderer, "goat"));
        }
        if (event.getRenderer(EntityType.SNOW_GOLEM) instanceof net.minecraft.client.renderer.entity.SnowGolemRenderer renderer) {
            renderer.addLayer(new GourdHeadLayer(renderer));
        }
    }


    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(NTEntities.SILVER_FOX.get(), context -> new NTFoxRenderer(context, "silver_fox"));
        event.registerEntityRenderer(NTEntities.DESERT_FOX.get(), context -> new NTFoxRenderer(context, "warm_fox"));
        event.registerEntityRenderer(NTEntities.SPECTACLED_BEAR.get(), SpectacledBearRenderer::new);
        event.registerEntityRenderer(NTEntities.BROWN_BEAR.get(), BrownBearRenderer::new);
        event.registerEntityRenderer(NTEntities.SEAL.get(), SealRenderer::new);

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
        event.registerLayerDefinition(NTModelLayers.SILVER_FOX_LAYER, FoxModel::createBodyLayer);
        event.registerLayerDefinition(NTModelLayers.DESERT_FOX_LAYER, FoxModel::createBodyLayer);
        event.registerLayerDefinition(NTModelLayers.SONGBIRD_LAYER, SongbirdModel::createBodyLayer);
        event.registerLayerDefinition(NTModelLayers.FAUN_LAYER, FaunModel::createBodyLayer);
        event.registerLayerDefinition(NTModelLayers.BROWN_BEAR_LAYER, NTBearModel::createBodyLayer);
        event.registerLayerDefinition(NTModelLayers.SEAL_LAYER, SealModel::createBodyLayer);
        event.registerLayerDefinition(NTModelLayers.GOAT_BELL_LAYER, net.candyperfumeboy.novamterram.entities.custom.herd.GoatBellLayer::createLayer);
        event.registerLayerDefinition(NTModelLayers.SPECTACLED_BEAR_LAYER, NTBearModel::createBodyLayer);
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
