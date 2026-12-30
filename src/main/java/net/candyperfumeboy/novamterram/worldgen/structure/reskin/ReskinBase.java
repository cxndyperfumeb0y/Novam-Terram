package net.candyperfumeboy.novamterram.worldgen.structure.reskin;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.structures.DesertPyramidStructure;
import net.minecraft.world.level.levelgen.structure.structures.IglooStructure;
import net.minecraft.world.level.levelgen.structure.structures.JungleTempleStructure;
import net.minecraft.world.level.levelgen.structure.structures.SwampHutStructure;
import net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionStructure;

import java.util.function.Function;

/**
 * The vanilla structures that can be re-skinned: the name used in the structure JSON ({@code "base": "desert_pyramid"}),
 * how to build the vanilla structure, and how far below a piece's box the re-skin has to reach (the swamp hut's stilts
 * stand under it).
 */
public enum ReskinBase implements StringRepresentable {
    DESERT_PYRAMID("desert_pyramid", DesertPyramidStructure::new, 0),
    JUNGLE_TEMPLE("jungle_temple", JungleTempleStructure::new, 0),
    WOODLAND_MANSION("woodland_mansion", WoodlandMansionStructure::new, 0),
    SWAMP_HUT("swamp_hut", SwampHutStructure::new, 24),
    IGLOO("igloo", IglooStructure::new, 0);

    public static final Codec<ReskinBase> CODEC = StringRepresentable.fromEnum(ReskinBase::values);

    private final String id;
    private final Function<Structure.StructureSettings, Structure> factory;
    private final int reachBelow;

    ReskinBase(String id, Function<Structure.StructureSettings, Structure> factory, int reachBelow) {
        this.id = id;
        this.factory = factory;
        this.reachBelow = reachBelow;
    }

    public Structure create(Structure.StructureSettings settings) {
        return this.factory.apply(settings);
    }

    public int reachBelow() {
        return this.reachBelow;
    }

    @Override
    public String getSerializedName() {
        return this.id;
    }
}
