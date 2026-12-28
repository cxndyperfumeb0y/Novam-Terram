package net.candyperfumeboy.novamterram.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.candyperfumeboy.novamterram.Config;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Our own biome modifier type. {@link GatedRemove} takes vanilla features out of vanilla biomes (the vanilla trees our
 * tree revamps replace), but only while our additions to that biome family are switched on in the config, so that turning
 * a family off gives back the vanilla trees along with it.
 */
public final class NTBiomeModifierTypes {
    private NTBiomeModifierTypes() {}

    public static final DeferredRegister<MapCodec<? extends BiomeModifier>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, NovamTerram.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends BiomeModifier>, MapCodec<GatedRemove>> GATED_REMOVE =
            TYPES.register("gated_remove_features", () -> GatedRemove.CODEC);

    public static final DeferredHolder<MapCodec<? extends BiomeModifier>, MapCodec<SwampLook>> SWAMP_LOOK =
            TYPES.register("swamp_look", () -> SwampLook.CODEC);

    public static void register(IEventBus bus) {
        TYPES.register(bus);
    }

    public record GatedRemove(HolderSet<Biome> biomes, HolderSet<PlacedFeature> features,
                              GenerationStep.Decoration step, String family) implements BiomeModifier {
        public static final MapCodec<GatedRemove> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Biome.LIST_CODEC.fieldOf("biomes").forGetter(GatedRemove::biomes),
                PlacedFeature.LIST_CODEC.fieldOf("features").forGetter(GatedRemove::features),
                GenerationStep.Decoration.CODEC.fieldOf("step").forGetter(GatedRemove::step),
                Codec.STRING.fieldOf("family").forGetter(GatedRemove::family)
        ).apply(instance, GatedRemove::new));

        @Override
        public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
            if (phase == Phase.REMOVE && this.biomes.contains(biome) && Config.vanillaAdditionsEnabled(this.family)) {
                builder.getGenerationSettings().getFeatures(this.step).removeIf(this.features::contains);
            }
        }

        @Override
        public MapCodec<? extends BiomeModifier> codec() {
            return GATED_REMOVE.get();
        }
    }

    /** Gives the vanilla Swamp its own water, foliage and grass colours (update 124). */
    public record SwampLook(HolderSet<Biome> biomes, int water, int waterFog, int foliage, int grass) implements BiomeModifier {
        public static final MapCodec<SwampLook> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Biome.LIST_CODEC.fieldOf("biomes").forGetter(SwampLook::biomes),
                Codec.INT.fieldOf("water").forGetter(SwampLook::water),
                Codec.INT.fieldOf("water_fog").forGetter(SwampLook::waterFog),
                Codec.INT.fieldOf("foliage").forGetter(SwampLook::foliage),
                Codec.INT.fieldOf("grass").forGetter(SwampLook::grass)
        ).apply(instance, SwampLook::new));

        @Override
        public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
            if (phase == Phase.MODIFY && this.biomes.contains(biome)) {
                var effects = builder.getSpecialEffects();
                effects.waterColor(this.water);
                effects.waterFogColor(this.waterFog);
                effects.foliageColorOverride(this.foliage);
                effects.grassColorOverride(this.grass);
                effects.grassColorModifier(net.minecraft.world.level.biome.BiomeSpecialEffects.GrassColorModifier.NONE);   // the swamp's own muddy noise is replaced by one livelier green
            }
        }

        @Override
        public MapCodec<? extends BiomeModifier> codec() {
            return SWAMP_LOOK.get();
        }
    }
}
