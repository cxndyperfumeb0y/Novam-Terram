package net.candyperfumeboy.novamterram.worldgen.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * A witch's hut built of one of our woods (update 116): the vanilla swamp hut, with its spruce and oak swapped for
 * cypress (the Cypress Bayou) or alder (the cool Swamp). JSON: {@code "wood": "cypress", "moss": true}.
 * Witch and cat come from the vanilla hut itself, and the structure JSON gives the same spawn overrides.
 */
public class WoodenWitchHut extends Structure {
    public static final MapCodec<WoodenWitchHut> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            Codec.STRING.fieldOf("wood").forGetter(hut -> hut.wood),
            Codec.BOOL.optionalFieldOf("moss", false).forGetter(hut -> hut.moss)
    ).apply(instance, WoodenWitchHut::new));

    private final String wood;
    private final boolean moss;

    public WoodenWitchHut(StructureSettings settings, String wood, boolean moss) {
        super(settings);
        this.wood = wood;
        this.moss = moss;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        return onTopOfChunkCenter(context, Heightmap.Types.WORLD_SURFACE_WG, builder ->
                builder.addPiece(new WoodenWitchHutPiece(context.random(),
                        context.chunkPos().getMinBlockX(), context.chunkPos().getMinBlockZ(), this.wood, this.moss)));
    }

    @Override
    public StructureType<?> type() {
        return NTStructureTypes.WITCH_HUT.get();
    }
}
