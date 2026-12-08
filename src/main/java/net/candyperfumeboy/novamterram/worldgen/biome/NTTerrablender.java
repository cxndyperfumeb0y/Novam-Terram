package net.candyperfumeboy.novamterram.worldgen.biome;

import net.candyperfumeboy.novamterram.Config;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.resources.ResourceLocation;
import terrablender.api.Regions;

public class NTTerrablender {

    public static void registerRegions() {
        // Core inland biomes — all standard NT terrain
        Regions.register(new NTOverworldRegion(
                ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "overworld"),
                Config.OVERWORLD_REGION_WEIGHT.get()
        ));

    }
}

