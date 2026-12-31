package net.candyperfumeboy.novamterram.worldgen.biome;

import com.mojang.datafixers.util.Pair;
import net.candyperfumeboy.novamterram.Config;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

/** Main set. Weirdness below 0 is one side of a river, above 0 the other. */
public class NTOverworldRegion extends Region {

    public NTOverworldRegion(ResourceLocation name, int weight) {
        super(name, RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        // Biome switches are read here, every time a world's biome layout is built. After editing
        // novamterram-common.toml, restart the game and make a NEW world (existing chunks keep what they have).
        net.candyperfumeboy.novamterram.NovamTerram.LOGGER.info(
                "Novam Terram biome switches: aegean={} maquis={} caldera={} cloud={} blueGrove={} mire={} chaparral={} andean={} saffron={} "
                        + "ozark={} appalachian={} adirondack={} bluebell={} royal={} taiga={} heath={} myrtle={} rainforest={} amber={} cypress={} fungal={} riverine={}",
                Config.ENABLE_AEGEAN.get(), Config.ENABLE_MAQUIS.get(), Config.ENABLE_CALDERA_GROTTO.get(), Config.ENABLE_CLOUD_FOREST.get(),
                Config.ENABLE_BLUE_GROVE.get(), Config.ENABLE_MIRROR_MIRE.get(), Config.ENABLE_COASTAL_CHAPARRAL.get(), Config.ENABLE_ANDEAN_HILLS.get(),
                Config.ENABLE_SAFFRON_GROVE.get(), Config.ENABLE_OZARK_FOREST.get(), Config.ENABLE_APPALACHIAN_HIGHLANDS.get(),
                Config.ENABLE_ADIRONDACK_HIGHLANDS.get(), Config.ENABLE_BLUEBELL_WOODS.get(), Config.ENABLE_ROYAL_FOREST.get(),
                Config.ENABLE_AUTUMNAL_TAIGA.get(), Config.ENABLE_HEATH.get(), Config.ENABLE_MYRTLE_FIELDS.get(), Config.ENABLE_RAINFOREST.get(),
                Config.ENABLE_AMBER_SANDS.get(), Config.ENABLE_CYPRESS_FEN.get(), Config.ENABLE_FUNGAL_REACH.get(), Config.ENABLE_RIVERINE_OASIS.get());
        net.candyperfumeboy.novamterram.NovamTerram.LOGGER.info("Novam Terram cold biome switches: thawMeadows={} silverbirch={} larchMuskeg={}",
                Config.ENABLE_THAW_MEADOWS.get(), Config.ENABLE_SILVERBIRCH_TAIGA.get(), Config.ENABLE_LARCH_MUSKEG.get());
        net.candyperfumeboy.novamterram.NovamTerram.LOGGER.info("Novam Terram blackwood switch: blackwood={}", Config.ENABLE_BLACKWOOD_FOREST.get());
        NTSlotRules slots = new NTSlotRules();

        // ---- Uncommon and shape-specific first (earlier rules win) ----
        // The Riverine Oasis is a narrow green ribbon of groves along warm rivers, through desert country
        // and desert country (in wet jungle country everything is forest anyway). Widen the bands to make
        // the ribbon wider.
        // Desert only (not savanna or forest), and only the strip right beside the river valley.
        slots.give(NTBiomes.RIVERINE_OASIS, Config.ENABLE_RIVERINE_OASIS::get, Biomes.DESERT)
                .temperature(0.2F, 1.0F)
                .continentalness(-0.19F, 1.0F)   // not out at sea
                .erosion(-1.0F, 0.55F)           // rivers only run through erosion 0 to 5; flatter valleys are swamp, not river
                .weirdness(-0.12F, -0.05F);
        slots.give(NTBiomes.RIVERINE_OASIS, Config.ENABLE_RIVERINE_OASIS::get, Biomes.DESERT)
                .temperature(0.2F, 1.0F)
                .continentalness(-0.19F, 1.0F)
                .erosion(-1.0F, 0.55F)
                .weirdness(0.05F, 0.12F);
        // ---- River valleys: the banks of temperate and cold rivers (the same narrow band beside the river as the Riverine Oasis) ----
        for (float[] band : new float[][]{{-0.095F, -0.05F}, {0.05F, 0.095F}}) {
            slots.give(NTBiomes.WILLOW_BOTTOMLAND, Config.ENABLE_WILLOW_BOTTOMLAND::get,
                            Biomes.PLAINS, Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.DARK_FOREST)
                    .temperature(-0.3F, 0.2F)
                    .continentalness(-0.11F, 1.0F)
                    .erosion(-1.0F, 0.55F)
                    .weirdness(band[0], band[1]);
            slots.give(NTBiomes.ALDER_CARR, Config.ENABLE_ALDER_CARR::get,
                            Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA)
                    .temperature(-0.45F, -0.1F)   // the cool band only: its rivers are ordinary rivers, never frozen ones
                    .continentalness(-0.11F, 1.0F)
                    .erosion(-1.0F, 0.55F)
                    .weirdness(band[0], band[1]);
        }
        // The Piedmont is a biome in its own right: the rolling hardwood countryside that takes the inland, mild-climate part of
        // ordinary forest (not just a slope below the Appalachians).
        slots.give(NTBiomes.PIEDMONT, Config.ENABLE_PIEDMONT::get, Biomes.FOREST)
                .temperature(-0.15F, 0.2F)
                .continentalness(0.1F, 1.0F)
                .erosion(-0.4F, 0.5F)
                .weirdness(-1.0F, 0.35F);
        // The Royal Forest is a grove in the valleys, placed the way the cherry grove is: it takes the mild-climate part of
        // the cherry grove and meadow slots (the low, sheltered ground between the mountains), so it never replaces ordinary forest.
        slots.give(NTBiomes.ROYAL_FOREST, Config.ENABLE_ROYAL_FOREST::get, Biomes.CHERRY_GROVE, Biomes.MEADOW)
                .temperature(-0.15F, 0.2F);
        // The Saffron Grove lives only on the wooded plateau badlands (the badlands' tree-covered tablelands). It comes before
        // the Amber Sands rules so it wins there; the Amber Sands keep the bare badlands.
        slots.give(NTBiomes.SAFFRON_GROVE, Config.ENABLE_SAFFRON_GROVE::get, Biomes.WOODED_BADLANDS);
        // Windswept savanna's ragged terrain is vanilla and rough near the coast; only far inland does it stay.
        slots.give(Biomes.SAVANNA, () -> true, Biomes.WINDSWEPT_SAVANNA)
                .continentalness(-1.0F, 0.35F);
        // (Coastal Chaparral has no slot here: it is placed by NTSpecialPlacement, along warm coasts only.)

        // ---- Common: roughly half of a similar vanilla biome ----
        // Bluebell Woods only grow inside Flower Forest country: the deeper-inland part of every flower forest
        slots.give(NTBiomes.BLUEBELL_WOODS, Config.ENABLE_BLUEBELL_WOODS::get, Biomes.FLOWER_FOREST)
                .continentalness(0.25F, 1.0F);

        // (The Ozark Forest has no slot here: it is the big forested highland, placed by NTSpecialPlacement on high ground.)

        // Humidity from 0.37 up: the Blue Grove sits at 0.11 to 0.23, so the band in between stays ordinary
        // vanilla taiga and the two never touch.
        slots.give(NTBiomes.AUTUMNAL_TAIGA, Config.ENABLE_AUTUMNAL_TAIGA::get, Biomes.OLD_GROWTH_SPRUCE_TAIGA)
                .humidity(0.37F, 1.0F)
                .continentalness(0.03F, 1.0F);
        slots.give(NTBiomes.AUTUMNAL_TAIGA, Config.ENABLE_AUTUMNAL_TAIGA::get, Biomes.OLD_GROWTH_PINE_TAIGA)
                .humidity(0.37F, 1.0F)
                .weirdness(0.4F, 1.0F);

        // Cool plains become rolling heath (terrain: heath_boost.json); the windswept highlands below stay heath too
        slots.give(NTBiomes.HEATH, Config.ENABLE_HEATH::get, Biomes.PLAINS)
                .temperature(-0.45F, -0.15F)
                .continentalness(0.03F, 1.0F);
        slots.give(NTBiomes.MYRTLE_FIELDS, Config.ENABLE_MYRTLE_FIELDS::get, Biomes.PLAINS)
                .temperature(-0.15F, 0.2F)
                .weirdness(-1.0F, 0.0F);
        slots.give(NTBiomes.MYRTLE_FIELDS, Config.ENABLE_MYRTLE_FIELDS::get, Biomes.SUNFLOWER_PLAINS)
                .weirdness(0.4F, 1.0F);
        // All the wet jungle country is rainforest, on both sides of its rivers (rivers are widened by
        // rainforest_river_boost.json). Only the drier fringe stays vanilla jungle.
        // Rainforest is the LOWLAND jungle (erosion -0.2 and up): wet, flat and partly flooded (lowland_adjust.json caps and
        // dips that ground). The hilly jungle (low erosion) stays vanilla jungle.
        slots.give(NTBiomes.RAINFOREST, Config.ENABLE_RAINFOREST::get, Biomes.JUNGLE)
                .humidity(0.3F, 1.0F)
                .erosion(-0.2F, 1.0F);
        slots.give(NTBiomes.RAINFOREST, Config.ENABLE_RAINFOREST::get, Biomes.BAMBOO_JUNGLE)
                .humidity(0.3F, 1.0F)
                .erosion(-0.2F, 1.0F)
                .weirdness(-1.0F, 0.0F);
        slots.give(NTBiomes.RAINFOREST, Config.ENABLE_RAINFOREST::get, Biomes.BAMBOO_JUNGLE)
                .erosion(-0.2F, 1.0F)
                .weirdness(0.4F, 1.0F);
        slots.give(NTBiomes.HEATH, Config.ENABLE_HEATH::get, Biomes.WINDSWEPT_FOREST, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_HILLS)
                .weirdness(-1.0F, 0.0F);
        slots.give(NTBiomes.AMBER_SANDS, Config.ENABLE_AMBER_SANDS::get, Biomes.BADLANDS)
                .weirdness(-1.0F, 0.0F);
        slots.give(NTBiomes.AMBER_SANDS, Config.ENABLE_AMBER_SANDS::get, Biomes.ERODED_BADLANDS)
                .weirdness(0.4F, 1.0F);
        // Andean Hills: all of the warm peaks, plateaus and shattered highlands (the extra height for
        // these comes from andean_boost.json)
        // Only the peaks are handed over here. Plateaus and windswept savanna sit at ground level, so they stay
        // vanilla; the rest of the Andean country is picked by NTSpecialPlacement, and only on high ground.
        slots.give(NTBiomes.ANDEAN_HILLS, Config.ENABLE_ANDEAN_HILLS::get, Biomes.STONY_PEAKS);

        // ---- Cold biomes ----
        // The Larch Muskeg is the flat, wet lowland of the snowy taiga (high erosion = flat), so it sits inside snowy
        // country and is bordered by snowy biomes. It comes first (earlier rules win), so the Silverbirch Taiga below
        // gets the rest of the snowy taiga.
        slots.give(NTBiomes.LARCH_MUSKEG, Config.ENABLE_LARCH_MUSKEG::get, Biomes.SNOWY_TAIGA)
                .continentalness(-0.11F, 0.30F)   // low, near-coast ground: never the high inland country
                .erosion(0.72F, 1.0F)             // only the very flattest of it
                .weirdness(-0.5F, 0.5F);          // and a middle band, so it is a rare, restrained biome (it used to flood whole regions)
        // Climate ladder: snowy tier (below -0.45: snowy taiga, Larch Muskeg, Blue Grove, Thaw Meadows, frozen rivers) and the cool
        // tier (-0.45 to -0.15: taiga, Blackwood, Silverbirch, Alder Carr, ordinary rivers). The rainy biomes never take the snowy tier.
        // The Blackwood Forest takes the flatter, calmer side of the ordinary taiga (lakes need level ground); the rest stays vanilla
        slots.give(NTBiomes.BLACKWOOD_FOREST, Config.ENABLE_BLACKWOOD_FOREST::get, Biomes.TAIGA)
                .erosion(0.1F, 1.0F)
                .weirdness(-1.0F, 0.2F);
        // It is a mild birch wood now, so it also takes the hillier part of the ordinary taiga (listed after the Blackwood, which wins the flat part)
        slots.give(NTBiomes.SILVERBIRCH_TAIGA, Config.ENABLE_SILVERBIRCH_TAIGA::get, Biomes.TAIGA)
                .erosion(-1.0F, 0.1F)
                .weirdness(-1.0F, 0.3F);
        // Snowy plains inland, on the plain (negative weirdness) side only: ice spikes and the coast stay vanilla
        slots.give(NTBiomes.THAW_MEADOWS, Config.ENABLE_THAW_MEADOWS::get, Biomes.SNOWY_PLAINS)
                .continentalness(0.03F, 1.0F)
                .weirdness(-1.0F, -0.1F);

        // ---- Wetlands ----
        ;
        // The swamp climate is split by temperature (update 116): the warm half (from -0.15 up) is the Cypress Bayou, and the cool half
        // stays the vanilla Swamp, which has its own overhaul (SwampFeatures / DarkForestFeatures). The mangrove swamp (warmer still) is untouched.
        // bayou_channel_boost.json carves the bayou's channels over the same temperatures.
        slots.give(NTBiomes.CYPRESS_FEN, Config.ENABLE_CYPRESS_FEN::get, Biomes.SWAMP)
                .temperature(-0.15F, 1.0F);


        // Mushroom islands (update 140): a little more common than vanilla. Vanilla's band is continentalness -1.2 to -1.05; the
        // part of the deep ocean right beside it (-1.05 to -1.025) becomes mushroom fields too, and vanilla_offset.json lifts the
        // island's land to match, so the islands are slightly wider. The Fungal Reach is the cave under them (added below).
        slots.give(Biomes.MUSHROOM_FIELDS, Config.ENABLE_MUSHROOM_OVERHAUL::get,
                        Biomes.DEEP_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.DEEP_COLD_OCEAN, Biomes.DEEP_FROZEN_OCEAN, Biomes.WARM_OCEAN)
                .continentalness(-1.05F, -0.99F);

        // Start from the full vanilla layout and hand over only the parts named above.
        this.addModifiedVanillaOverworldBiomes(
                pair -> slots.apply(mapper, pair.getFirst(), pair.getSecond()),
                builder -> {});

        // Aegean, Maquis, Caldera Grotto, Cloud Forest, Blue Grove, Mirror Mire, Coastal Chaparral, Andean Hills, Saffron Grove and Ozark Forest, Appalachian Highlands and Adirondack Highlands are placed by NTSpecialPlacement. These entries only
        // register them with the biome source: the offset of 1.0 means they never win here.
        Climate.Parameter any = Climate.Parameter.span(-1.0F, 1.0F);
        Climate.ParameterPoint never = Climate.parameters(any, any, any, any,
                Climate.Parameter.point(0.0F), any, 1.0F);
        // The Fungal Reach: the cave biome under the mushroom islands only. Vanilla's underground biomes cover continentalness -1 to 1,
        // so below -1 (the islands) this point is the nearest on every axis and wins wherever the depth is that of a cave.
        if (Config.ENABLE_FUNGAL_REACH.get() && Config.ENABLE_NEW_BIOMES.get()) {
            mapper.accept(Pair.of(Climate.parameters(any, any, Climate.Parameter.span(-1.2F, -0.99F), any,
                    Climate.Parameter.span(0.2F, 0.9F), any, 0.0F), NTBiomes.FUNGAL_REACH));
        }
        // The ten cave biomes (update 143): see CaveBiomes for where each one sits.
        if (Config.ENABLE_CAVE_BIOMES.get() && Config.ENABLE_NEW_BIOMES.get()) {
            net.candyperfumeboy.novamterram.worldgen.biome.features.cave.CaveBiomes.addPoints(mapper);
        }
        if (Config.ENABLE_AEGEAN.get()) mapper.accept(Pair.of(never, NTBiomes.AEGEAN));
        if (Config.ENABLE_MAQUIS.get()) mapper.accept(Pair.of(never, NTBiomes.MAQUIS));
        if (Config.ENABLE_CALDERA_GROTTO.get()) mapper.accept(Pair.of(never, NTBiomes.CALDERA_GROTTO));
        if (Config.ENABLE_CLOUD_FOREST.get()) mapper.accept(Pair.of(never, NTBiomes.CLOUD_FOREST));
        if (Config.ENABLE_VOLCANIC_JUNGLE.get()) mapper.accept(Pair.of(never, NTBiomes.VOLCANIC_JUNGLE));
        if (Config.ENABLE_WHITESAND_SHORE.get()) mapper.accept(Pair.of(never, NTBiomes.WHITESAND_SHORE));
        if (Config.ENABLE_BLUE_GROVE.get()) mapper.accept(Pair.of(never, NTBiomes.BLUE_GROVE));
        if (Config.ENABLE_MIRROR_MIRE.get()) mapper.accept(Pair.of(never, NTBiomes.MIRROR_MIRE));
        if (Config.ENABLE_COASTAL_CHAPARRAL.get()) mapper.accept(Pair.of(never, NTBiomes.COASTAL_CHAPARRAL));
        if (Config.ENABLE_ANDEAN_HILLS.get()) mapper.accept(Pair.of(never, NTBiomes.ANDEAN_HILLS));
        if (Config.ENABLE_MATORRAL_HILLS.get()) mapper.accept(Pair.of(never, NTBiomes.MATORRAL_HILLS));
        if (Config.ENABLE_PRAIRIE_SCRUB.get()) mapper.accept(Pair.of(never, NTBiomes.PRAIRIE_SCRUB));
        if (Config.ENABLE_KARST_JUNGLE.get()) mapper.accept(Pair.of(never, NTBiomes.KARST_JUNGLE));
        if (Config.ENABLE_FJORD_COAST.get()) mapper.accept(Pair.of(never, NTBiomes.FJORD_COAST));
        if (Config.ENABLE_JOSHUA_TREE_MESA.get()) mapper.accept(Pair.of(never, NTBiomes.JOSHUA_TREE_MESA));
        if (Config.ENABLE_CRANBERRY_BOG.get()) mapper.accept(Pair.of(never, NTBiomes.CRANBERRY_BOG));
        if (Config.ENABLE_MIOMBO_WOODLAND.get()) mapper.accept(Pair.of(never, NTBiomes.MIOMBO_WOODLAND));
        if (Config.ENABLE_SAHEL.get()) mapper.accept(Pair.of(never, NTBiomes.SAHEL));
        if (Config.ENABLE_MONSOON_FOREST.get()) mapper.accept(Pair.of(never, NTBiomes.MONSOON_FOREST));
        if (Config.ENABLE_MORAINE_HILLS.get()) mapper.accept(Pair.of(never, NTBiomes.MORAINE_HILLS));
        if (Config.ENABLE_PIEDMONT.get()) mapper.accept(Pair.of(never, NTBiomes.PIEDMONT));
        if (Config.ENABLE_OZARK_FOREST.get()) mapper.accept(Pair.of(never, NTBiomes.OZARK_FOREST));
        if (Config.ENABLE_ADIRONDACK_HIGHLANDS.get()) mapper.accept(Pair.of(never, NTBiomes.ADIRONDACK_HIGHLANDS));
        if (Config.ENABLE_APPALACHIAN_HIGHLANDS.get()) mapper.accept(Pair.of(never, NTBiomes.APPALACHIAN_HIGHLANDS));
    }
}
