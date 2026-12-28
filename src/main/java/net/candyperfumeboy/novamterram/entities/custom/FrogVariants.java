package net.candyperfumeboy.novamterram.entities.custom;

import net.candyperfumeboy.novamterram.Config;
import net.candyperfumeboy.novamterram.entities.NTEntities;
import net.candyperfumeboy.novamterram.worldgen.biome.NTBiomes;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.FrogVariant;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

/**
 * Frogs of the two swamps (update 116). The Cypress Bayou has big olive bullfrogs and a few bright green tree frogs;
 * the cool vanilla Swamp has dark bog frogs and green-brown leopard frogs. Everywhere else frogs stay vanilla
 * (temperate, cold and warm by biome). Called from FrogMixin right after a frog has been given its vanilla variant.
 */
@net.neoforged.fml.common.EventBusSubscriber(modid = net.candyperfumeboy.novamterram.NovamTerram.MOD_ID)
public final class FrogVariants {
    private FrogVariants() {}

    public static void apply(Frog frog, LevelAccessor level) {
        if (!Config.improved(Config.ENABLE_SWAMP_FROGS)) return;
        Holder<Biome> biome = level.getBiome(frog.blockPosition());
        RandomSource random = frog.getRandom();
        Holder<FrogVariant> variant = null;
        if (biome.is(NTBiomes.CYPRESS_FEN)) {
            variant = random.nextFloat() < 0.65F ? NTEntities.BULLFROG : NTEntities.TREEFROG;
        } else if (biome.is(Biomes.SWAMP)) {
            variant = random.nextFloat() < 0.6F ? NTEntities.BOG_FROG : NTEntities.LEOPARD_FROG;
        }
        if (variant != null) {
            frog.setVariant(variant);
        }
    }

    /**
     * The temperature class of a variant, as in vanilla where the variant (warm, temperate or cold) decides the froglight a frog
     * leaves after eating a small magma cube: warm gives pearlescent, temperate ochre, cold verdant.
     * Bullfrogs are warm, tree frogs and leopard frogs temperate, bog frogs cold.
     */
    public static net.minecraft.world.level.block.Block froglightFor(Holder<FrogVariant> variant) {
        if (variant.is(NTEntities.BULLFROG.getId())) return net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
        if (variant.is(NTEntities.BOG_FROG.getId())) return net.minecraft.world.level.block.Blocks.VERDANT_FROGLIGHT;
        if (variant.is(NTEntities.TREEFROG.getId()) || variant.is(NTEntities.LEOPARD_FROG.getId())) return net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
        return null;   // a vanilla variant: vanilla decides
    }

    /** A froglight appearing next to one of our frogs (the one it just made) takes the colour of that frog's variant. */
    @net.neoforged.bus.api.SubscribeEvent
    public static void onFroglightDropped(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof net.minecraft.world.entity.item.ItemEntity drop)) return;
        if (!Config.improved(Config.ENABLE_SWAMP_FROGS)) return;
        net.minecraft.world.item.Item item = drop.getItem().getItem();
        if (item != net.minecraft.world.item.Items.OCHRE_FROGLIGHT && item != net.minecraft.world.item.Items.VERDANT_FROGLIGHT
                && item != net.minecraft.world.item.Items.PEARLESCENT_FROGLIGHT) return;
        Frog nearest = null;
        double best = 4.0D;   // within two blocks
        for (Frog frog : event.getLevel().getEntitiesOfClass(Frog.class, drop.getBoundingBox().inflate(2.0D))) {
            double d = frog.distanceToSqr(drop);
            if (d < best) {
                best = d;
                nearest = frog;
            }
        }
        if (nearest == null) return;
        net.minecraft.world.level.block.Block light = froglightFor(nearest.getVariant());
        if (light != null && light.asItem() != item) {
            drop.setItem(new net.minecraft.world.item.ItemStack(light.asItem(), drop.getItem().getCount()));
        }
    }
}
