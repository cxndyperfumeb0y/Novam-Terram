package net.candyperfumeboy.novamterram.worldgen.structure.reskin;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.structures.DesertPyramidStructure;
import net.minecraft.world.level.levelgen.structure.structures.IglooStructure;
import net.minecraft.world.level.levelgen.structure.structures.JungleTempleStructure;
import net.minecraft.world.level.levelgen.structure.structures.SwampHutStructure;
import net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionStructure;

import java.util.function.Function;

/**
 * The vanilla structures that can be re-skinned: the name used in the structure JSON ({@code "base": "desert_pyramid"}),
 * how to build the vanilla structure, and how far below the structure's lowest floor the re-skin has to reach (the swamp hut's stilts, the columns a vanilla temple
 * fills down to the ground) and the block of the foundation built under it (the mansion only: the temples fill their own columns, and have
 * chambers under the floor that a foundation must not fill).
 */
public enum ReskinBase implements StringRepresentable {
    DESERT_PYRAMID("desert_pyramid", DesertPyramidStructure::new, 32, null),
    JUNGLE_TEMPLE("jungle_temple", JungleTempleStructure::new, 32, null),
    WOODLAND_MANSION("woodland_mansion", WoodlandMansionStructure::new, 32, Blocks.COBBLESTONE),
    SWAMP_HUT("swamp_hut", SwampHutStructure::new, 24, null),
    IGLOO("igloo", IglooStructure::new, 0, null);

    public static final Codec<ReskinBase> CODEC = StringRepresentable.fromEnum(ReskinBase::values);

    private final String id;
    private final Function<Structure.StructureSettings, Structure> factory;
    private final int reachBelow;
    private final Block foundation;

    ReskinBase(String id, Function<Structure.StructureSettings, Structure> factory, int reachBelow, Block foundation) {
        this.id = id;
        this.factory = factory;
        this.reachBelow = reachBelow;
        this.foundation = foundation;
    }

    /** The vanilla block of the foundation built under the lowest floor (the palette turns it into the local stone), or null for none. */
    public Block foundation() {
        return this.foundation;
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
