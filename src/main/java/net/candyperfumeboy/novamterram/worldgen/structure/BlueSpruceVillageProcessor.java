package net.candyperfumeboy.novamterram.worldgen.structure;

import com.mojang.serialization.MapCodec;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.worldgen.NTProcessors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import javax.annotation.Nullable;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Turns the vanilla taiga village pieces into Blue Spruce villages: every spruce block is swapped for
 * its Blue Spruce twin (keeping facing, axis, half, waterlogged and so on), and the buried part of each
 * building is filled so nothing floats on a slope.
 * <p>
 * The swap table is built once and looked up per block, because a village places many thousands of blocks.
 */
public class BlueSpruceVillageProcessor extends StructureProcessor {
    public static final MapCodec<BlueSpruceVillageProcessor> CODEC = MapCodec.unit(() -> BlueSpruceVillageProcessor.INSTANCE);
    public static final BlueSpruceVillageProcessor INSTANCE = new BlueSpruceVillageProcessor();

    /** Vanilla spruce block -> Blue Spruce block. Filled the first time a village is built. */
    private static volatile Map<Block, Block> swaps;

    private static Map<Block, Block> swaps() {
        Map<Block, Block> map = swaps;
        if (map == null) {
            NTWoodSet set = NTBlocks.BLUE_SPRUCE;
            map = new IdentityHashMap<>();
            map.put(Blocks.SPRUCE_LOG, set.log.get());
            map.put(Blocks.SPRUCE_WOOD, set.wood.get());
            map.put(Blocks.STRIPPED_SPRUCE_LOG, set.strippedLog.get());
            map.put(Blocks.STRIPPED_SPRUCE_WOOD, set.strippedWood.get());
            map.put(Blocks.SPRUCE_PLANKS, set.planks.get());
            map.put(Blocks.SPRUCE_STAIRS, set.stairs.get());
            map.put(Blocks.SPRUCE_SLAB, set.slab.get());
            map.put(Blocks.SPRUCE_FENCE, set.fence.get());
            map.put(Blocks.SPRUCE_FENCE_GATE, set.fenceGate.get());
            map.put(Blocks.SPRUCE_DOOR, set.door.get());
            map.put(Blocks.SPRUCE_TRAPDOOR, set.trapdoor.get());
            map.put(Blocks.SPRUCE_BUTTON, set.button.get());
            map.put(Blocks.SPRUCE_PRESSURE_PLATE, set.pressurePlate.get());
            map.put(Blocks.SPRUCE_LEAVES, set.leaves.get());
            swaps = map;
        }
        return map;
    }

    @Nullable
    @Override
    public StructureTemplate.StructureBlockInfo process(LevelReader level, BlockPos pos, BlockPos pivot,
                                                             StructureTemplate.StructureBlockInfo originalBlockInfo,
                                                             StructureTemplate.StructureBlockInfo nextBlockInfo,
                                                             StructurePlaceSettings settings,
                                                             @Nullable StructureTemplate template) {
        BlockState state = nextBlockInfo.state();
        BlockPos blockPos = nextBlockInfo.pos();

        // 1. Clear loose grass and ferns baked into the pieces
        if (state.is(Blocks.SHORT_GRASS) || state.is(Blocks.FERN)) {
            return new StructureTemplate.StructureBlockInfo(blockPos, Blocks.AIR.defaultBlockState(), nextBlockInfo.nbt());
        }

        // 2. Fill empty space under the building: grass at ground level, dirt below it
        int pieceY = originalBlockInfo.pos().getY();
        if (pieceY <= 0 && state.isAir()) {
            BlockState fill = pieceY == 0 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState();
            return new StructureTemplate.StructureBlockInfo(blockPos, fill, nextBlockInfo.nbt());
        }

        // 3. Swap spruce for Blue Spruce
        Block replacement = swaps().get(state.getBlock());
        if (replacement != null) {
            BlockState swapped = copyProperties(state, replacement.defaultBlockState());
            if (swapped.hasProperty(LeavesBlock.PERSISTENT)) {
                swapped = swapped.setValue(LeavesBlock.PERSISTENT, true); // village trees must not decay
            }
            return new StructureTemplate.StructureBlockInfo(blockPos, swapped, nextBlockInfo.nbt());
        }

        return nextBlockInfo;
    }

    /** Copies facing, axis, half, waterlogged and every other shared property to the new block. */
    private static BlockState copyProperties(BlockState from, BlockState to) {
        BlockState result = to;
        for (Property<?> property : from.getProperties()) {
            if (result.hasProperty(property)) {
                result = copyProperty(from, result, property);
            }
        }
        return result;
    }

    private static <T extends Comparable<T>> BlockState copyProperty(BlockState from, BlockState to, Property<T> property) {
        return to.setValue(property, from.getValue(property));
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return NTProcessors.BLUE_SPRUCE_PROCESSOR_TYPE.get();
    }
}
