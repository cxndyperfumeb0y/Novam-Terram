package net.candyperfumeboy.novamterram.worldgen.structure.village;

import com.mojang.serialization.MapCodec;
import net.candyperfumeboy.novamterram.worldgen.NTProcessors;
import net.candyperfumeboy.novamterram.worldgen.structure.palette.StructurePalette;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import javax.annotation.Nullable;

/**
 * Builds a village out of our woods, rocks and sandstones: every block the {@link StructurePalette} names is swapped in a
 * village piece as it is placed, keeping facing, axis, half, waterlogged and so on. The village JSON is the palette itself:
 * {@code "from": ["oak"], "to": "poplar", "rock": "gneiss"}. Flower pots are replaced by the palette's own potted plants.
 */
public class VillageWoodProcessor extends StructureProcessor {
    public static final MapCodec<VillageWoodProcessor> CODEC = StructurePalette.CODEC.xmap(VillageWoodProcessor::new, p -> p.palette);

    private final StructurePalette palette;

    public VillageWoodProcessor(StructurePalette palette) {
        this.palette = palette;
    }

    @Nullable
    @Override
    public StructureTemplate.StructureBlockInfo process(LevelReader level, BlockPos pos, BlockPos pivot,
                                                        StructureTemplate.StructureBlockInfo originalBlockInfo,
                                                        StructureTemplate.StructureBlockInfo nextBlockInfo,
                                                        StructurePlaceSettings settings,
                                                        @Nullable StructureTemplate template) {
        BlockState state = nextBlockInfo.state();
        BlockPos at = nextBlockInfo.pos();
        BlockState pot = this.palette.potFor(state, at);
        if (pot != null) {
            return new StructureTemplate.StructureBlockInfo(at, pot, null);
        }
        BlockState swapped = this.palette.swap(state);
        return swapped == state ? nextBlockInfo : new StructureTemplate.StructureBlockInfo(at, swapped, nextBlockInfo.nbt());
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return NTProcessors.VILLAGE_WOOD_PROCESSOR_TYPE.get();
    }
}
