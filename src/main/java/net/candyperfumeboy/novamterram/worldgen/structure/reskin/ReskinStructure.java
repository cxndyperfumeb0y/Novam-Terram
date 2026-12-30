package net.candyperfumeboy.novamterram.worldgen.structure.reskin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.candyperfumeboy.novamterram.worldgen.structure.NTStructureTypes;
import net.candyperfumeboy.novamterram.worldgen.structure.palette.StructurePalette;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.List;
import java.util.Optional;

/**
 * A vanilla structure built of a biome's own materials. The vanilla structure itself decides where and how it is built
 * (rooms, loot, mobs, traps all stay vanilla); each of its pieces is wrapped in a {@link ReskinPiece} that swaps the
 * blocks for the {@link StructurePalette}'s once the piece is placed. JSON:
 * <pre>{"type": "novamterram:reskin", "base": "woodland_mansion", "palette": {"from": ["dark_oak"], "to": "blue_spruce"}, "decor": "none"}</pre>
 * {@code decor} is optional: {@code "hanging_moss"} drapes Spanish moss from the eaves (the bayou witch hut).
 */
public class ReskinStructure extends Structure {
    public static final MapCodec<ReskinStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            ReskinBase.CODEC.fieldOf("base").forGetter(s -> s.base),
            StructurePalette.CODEC.codec().fieldOf("palette").forGetter(s -> s.palette),
            Codec.STRING.optionalFieldOf("decor", "none").forGetter(s -> s.decor)
    ).apply(instance, ReskinStructure::new));

    private final StructureSettings ownSettings;
    private final ReskinBase base;
    private final StructurePalette palette;
    private final String decor;
    private volatile Structure vanilla;

    public ReskinStructure(StructureSettings settings, ReskinBase base, StructurePalette palette, String decor) {
        super(settings);
        this.ownSettings = settings;
        this.base = base;
        this.palette = palette;
        this.decor = decor;
    }

    /** The vanilla structure that does the building, made once from the same settings. */
    private Structure vanilla() {
        Structure made = this.vanilla;
        if (made == null) {
            made = this.base.create(this.ownSettings);
            this.vanilla = made;
        }
        return made;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        StructureStart start = vanilla().generate(context.registryAccess(), context.chunkGenerator(), context.biomeSource(),
                context.randomState(), context.structureTemplateManager(), context.seed(), context.chunkPos(), 0,
                context.heightAccessor(), context.validBiome());
        if (!start.isValid() || start.getPieces().isEmpty()) {
            return Optional.empty();
        }
        List<StructurePiece> pieces = start.getPieces();
        BlockPos where = pieces.get(0).getBoundingBox().getCenter();
        return Optional.of(new GenerationStub(where, builder -> {
            for (StructurePiece piece : pieces) {
                builder.addPiece(new ReskinPiece(piece, this.palette, this.decor, this.base.reachBelow()));
            }
        }));
    }

    @Override
    public StructureType<?> type() {
        return NTStructureTypes.RESKIN.get();
    }
}
