package net.candyperfumeboy.novamterram.worldgen.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTRockSet;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.worldgen.NTProcessors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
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
import java.util.List;
import java.util.Map;

/**
 * Builds a village out of one of our woods: every block of the named vanilla woods (oak, spruce, acacia...) in a
 * village piece is swapped for the matching block of one of our wood sets, keeping facing, axis, half, waterlogged
 * and so on. The village JSON picks the woods: {@code "from": ["oak"], "to": "poplar"}.
 * It works like the Blue Spruce village, but is driven entirely by the data files.
 */
public class VillageWoodProcessor extends StructureProcessor {
    public static final MapCodec<VillageWoodProcessor> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.listOf().fieldOf("from").forGetter(p -> p.from),
            Codec.STRING.fieldOf("to").forGetter(p -> p.to),
            Codec.STRING.optionalFieldOf("frame", "").forGetter(p -> p.frame),
            Codec.STRING.optionalFieldOf("trim", "").forGetter(p -> p.trim),
            Codec.STRING.optionalFieldOf("rock", "").forGetter(p -> p.rock),
            Codec.STRING.optionalFieldOf("sandstone", "").forGetter(p -> p.sandstone),
            Codec.STRING.listOf().optionalFieldOf("pots", List.of()).forGetter(p -> p.pots)
    ).apply(instance, VillageWoodProcessor::new));

    /** Flower pots a village house can hold in vanilla; the "pots" list replaces them with the village's own. */
    private static final List<String> VANILLA_POTS = List.of("potted_poppy", "potted_dandelion", "potted_blue_orchid", "potted_allium",
            "potted_azure_bluet", "potted_red_tulip", "potted_orange_tulip", "potted_white_tulip", "potted_pink_tulip",
            "potted_oxeye_daisy", "potted_cornflower", "potted_lily_of_the_valley", "potted_oak_sapling", "potted_spruce_sapling",
            "potted_birch_sapling", "potted_acacia_sapling", "potted_fern", "potted_cactus");

    private final List<String> from;
    private final String to;
    private final String frame;
    private final String trim;
    private final String rock;
    private final String sandstone;
    private final List<String> pots;
    private volatile Map<Block, Block> swaps;
    private volatile List<Block> potBlocks;

    /**
     * @param to        the wood of planks, stairs, slabs and leaves
     * @param frame     the wood of logs and stripped logs (defaults to {@code to})
     * @param trim      the wood of fences, gates, doors, trapdoors, buttons and plates (defaults to {@code to})
     * @param rock      one of our rocks: cobblestone, stone bricks and stone in the village become that rock
     * @param sandstone one of our sandstones ("amber", "white", "olivine") for the desert villages
     * @param pots      our potted plants, placed where the village would have a flower pot
     */
    public VillageWoodProcessor(List<String> from, String to, String frame, String trim, String rock, String sandstone, List<String> pots) {
        this.from = from;
        this.to = to;
        this.frame = frame;
        this.trim = trim;
        this.rock = rock;
        this.sandstone = sandstone;
        this.pots = pots;
    }

    private static NTWoodSet woodSet(String name) {
        return NTBlocks.WOOD_SETS.stream().filter(s -> s.name.equals(name)).findFirst().orElse(null);
    }

    /** The vanilla block -> our block table, built the first time a piece is placed. */
    private Map<Block, Block> swaps() {
        Map<Block, Block> map = this.swaps;
        if (map == null) {
            map = new IdentityHashMap<>();
            NTWoodSet body = woodSet(this.to);
            NTWoodSet frameSet = this.frame.isEmpty() ? body : woodSet(this.frame);
            NTWoodSet trimSet = this.trim.isEmpty() ? body : woodSet(this.trim);
            if (body != null) {
                for (String wood : this.from) {
                    if (frameSet != null) {
                        add(map, wood + "_log", frameSet.log.get());
                        add(map, wood + "_wood", frameSet.wood.get());
                        add(map, "stripped_" + wood + "_log", frameSet.strippedLog.get());
                        add(map, "stripped_" + wood + "_wood", frameSet.strippedWood.get());
                    }
                    add(map, wood + "_planks", body.planks.get());
                    add(map, wood + "_stairs", body.stairs.get());
                    add(map, wood + "_slab", body.slab.get());
                    add(map, wood + "_leaves", body.leaves.get());
                    if (trimSet != null) {
                        add(map, wood + "_fence", trimSet.fence.get());
                        add(map, wood + "_fence_gate", trimSet.fenceGate.get());
                        add(map, wood + "_door", trimSet.door.get());
                        add(map, wood + "_trapdoor", trimSet.trapdoor.get());
                        add(map, wood + "_button", trimSet.button.get());
                        add(map, wood + "_pressure_plate", trimSet.pressurePlate.get());
                    }
                }
            }
            if (!this.rock.isEmpty()) {
                NTRockSet r = NTBlocks.ROCK_SETS.stream().filter(x -> x.name.equals(this.rock)).findFirst().orElse(null);
                if (r != null) {
                    add(map, "cobblestone", r.cobble.get());
                    add(map, "cobblestone_stairs", r.cobbleStairs.get());
                    add(map, "cobblestone_slab", r.cobbleSlab.get());
                    add(map, "cobblestone_wall", r.cobbleWall.get());
                    add(map, "mossy_cobblestone", r.mossyCobble.get());
                    add(map, "mossy_cobblestone_stairs", r.mossyStairs.get());
                    add(map, "mossy_cobblestone_slab", r.mossySlab.get());
                    add(map, "mossy_cobblestone_wall", r.mossyWall.get());
                    add(map, "stone_bricks", r.bricks.get());
                    add(map, "stone_brick_stairs", r.brickStairs.get());
                    add(map, "stone_brick_slab", r.brickSlab.get());
                    add(map, "stone_brick_wall", r.brickWall.get());
                    add(map, "mossy_stone_bricks", r.mossyBricks.get());
                    add(map, "cracked_stone_bricks", r.crackedBricks.get());
                    add(map, "chiseled_stone_bricks", r.chiseled.get());
                    add(map, "stone", r.rock.get());
                    add(map, "stone_stairs", r.stairs.get());
                    add(map, "stone_slab", r.slab.get());
                    add(map, "smooth_stone", r.polished.get());
                    add(map, "smooth_stone_slab", r.polishedSlab.get());
                }
            }
            if (!this.sandstone.isEmpty()) {
                String n = this.sandstone;
                addOurs(map, "sandstone", n + "_sandstone");
                addOurs(map, "sandstone_stairs", n + "_sandstone_stairs");
                addOurs(map, "sandstone_slab", n + "_sandstone_slab");
                addOurs(map, "sandstone_wall", n + "_sandstone_wall");
                addOurs(map, "cut_sandstone", "cut_" + n + "_sandstone");
                addOurs(map, "cut_sandstone_slab", "cut_" + n + "_sandstone_slab");
                addOurs(map, "chiseled_sandstone", "chiseled_" + n + "_sandstone");
                addOurs(map, "smooth_sandstone", "smooth_" + n + "_sandstone");
                addOurs(map, "smooth_sandstone_stairs", "smooth_" + n + "_sandstone_stairs");
                addOurs(map, "smooth_sandstone_slab", "smooth_" + n + "_sandstone_slab");
            }
            this.swaps = map;
        }
        return map;
    }

    private static void addOurs(Map<Block, Block> map, String vanillaName, String ourName) {
        Block ours = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("novamterram", ourName));
        if (ours != Blocks.AIR) add(map, vanillaName, ours);
    }

    private List<Block> potBlocks() {
        List<Block> list = this.potBlocks;
        if (list == null) {
            list = new java.util.ArrayList<>();
            for (String id : this.pots) {
                Block b = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
                if (b != Blocks.AIR) list.add(b);
            }
            this.potBlocks = list;
        }
        return list;
    }

    private static void add(Map<Block, Block> map, String vanillaName, Block ours) {
        Block vanilla = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(vanillaName));
        if (vanilla != Blocks.AIR) map.put(vanilla, ours);
    }

    @Nullable
    @Override
    public StructureTemplate.StructureBlockInfo process(LevelReader level, BlockPos pos, BlockPos pivot,
                                                             StructureTemplate.StructureBlockInfo originalBlockInfo,
                                                             StructureTemplate.StructureBlockInfo nextBlockInfo,
                                                             StructurePlaceSettings settings,
                                                             @Nullable StructureTemplate template) {
        BlockState state = nextBlockInfo.state();
        if (!this.pots.isEmpty() && VANILLA_POTS.contains(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath())
                && BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals("minecraft")) {
            List<Block> ours = potBlocks();
            if (!ours.isEmpty()) {
                BlockPos at = nextBlockInfo.pos();
                Block pot = ours.get(Math.floorMod(at.getX() * 31 + at.getY() * 17 + at.getZ() * 7, ours.size()));
                return new StructureTemplate.StructureBlockInfo(at, pot.defaultBlockState(), null);
            }
        }
        Block replacement = swaps().get(state.getBlock());
        if (replacement == null) return nextBlockInfo;
        BlockState swapped = copyProperties(state, replacement.defaultBlockState());
        if (swapped.hasProperty(LeavesBlock.PERSISTENT)) {
            swapped = swapped.setValue(LeavesBlock.PERSISTENT, true);   // village trees must not decay
        }
        return new StructureTemplate.StructureBlockInfo(nextBlockInfo.pos(), swapped, nextBlockInfo.nbt());
    }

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
        return NTProcessors.VILLAGE_WOOD_PROCESSOR_TYPE.get();
    }
}
