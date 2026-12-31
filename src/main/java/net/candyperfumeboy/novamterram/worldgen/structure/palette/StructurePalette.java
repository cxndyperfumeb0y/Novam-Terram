package net.candyperfumeboy.novamterram.worldgen.structure.palette;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTRockSet;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * What a structure is built of in one biome: the single place that knows how a vanilla block becomes ours. Villages
 * (through {@code VillageWoodProcessor}) and re-skinned vanilla structures (mansions, temples, huts: see {@code ReskinStructure})
 * both read the same data, so a wood, rock or sandstone is described once and means the same everywhere.
 * <ul>
 *   <li>{@code from}: vanilla woods to replace ("oak", "spruce", "dark_oak"...); {@code to}: our wood set for planks, stairs,
 *       slabs and leaves; {@code frame}: wood of logs (default {@code to}); {@code trim}: wood of fences, gates, doors,
 *       trapdoors, buttons and plates (default {@code to})</li>
 *   <li>{@code other_from} / {@code other_to}: vanilla woods that become ANOTHER VANILLA wood, set by set (planks, stairs, slabs, logs,
 *       fences, doors, trapdoors, buttons, plates), for the structure's secondary woods ("birch" and "oak" become "spruce" in a
 *       mansion whose main wood is a blue spruce)</li>
 *   <li>{@code rock}: one of our rocks; cobblestone, stone bricks and stone become that rock</li>
 *   <li>{@code sandstone}: one of our sandstones ("amber", "white", "olivine") or a vanilla one ("red")</li>
 *   <li>{@code pots}: our potted plants, placed where a village would have a flower pot</li>
 *   <li>{@code weather}: per-position random substitutions applied to the vanilla block before the swap, so a wall can be
 *       a mix ("sandstone" becomes mostly sandstone with some coarse dirt). Only used by re-skinned structures</li>
 * </ul>
 */
public final class StructurePalette {
    /** One block of a weathering mix and its weight. */
    public record Choice(String block, int weight) {
        public static final Codec<Choice> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("block").forGetter(Choice::block),
                Codec.INT.optionalFieldOf("weight", 1).forGetter(Choice::weight)).apply(i, Choice::new));
    }

    /** A vanilla block that is replaced by a weighted mix. */
    public record Weather(String from, List<Choice> to) {
        public static final Codec<Weather> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("from").forGetter(Weather::from),
                Choice.CODEC.listOf().fieldOf("to").forGetter(Weather::to)).apply(i, Weather::new));
    }

    public static final MapCodec<StructurePalette> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.listOf().optionalFieldOf("from", List.of()).forGetter(p -> p.from),
            Codec.STRING.optionalFieldOf("to", "").forGetter(p -> p.to),
            Codec.STRING.optionalFieldOf("frame", "").forGetter(p -> p.frame),
            Codec.STRING.optionalFieldOf("trim", "").forGetter(p -> p.trim),
            Codec.STRING.listOf().optionalFieldOf("other_from", List.of()).forGetter(p -> p.otherFrom),
            Codec.STRING.optionalFieldOf("other_to", "").forGetter(p -> p.otherTo),
            Codec.STRING.optionalFieldOf("rock", "").forGetter(p -> p.rock),
            Codec.STRING.optionalFieldOf("sandstone", "").forGetter(p -> p.sandstone),
            Codec.STRING.listOf().optionalFieldOf("pots", List.of()).forGetter(p -> p.pots),
            Weather.CODEC.listOf().optionalFieldOf("weather", List.of()).forGetter(p -> p.weather)
    ).apply(i, StructurePalette::new));

    /** Flower pots a village house can hold in vanilla; the "pots" list replaces them with the village's own. */
    private static final List<String> VANILLA_POTS = List.of("potted_poppy", "potted_dandelion", "potted_blue_orchid", "potted_allium",
            "potted_azure_bluet", "potted_red_tulip", "potted_orange_tulip", "potted_white_tulip", "potted_pink_tulip",
            "potted_oxeye_daisy", "potted_cornflower", "potted_lily_of_the_valley", "potted_oak_sapling", "potted_spruce_sapling",
            "potted_birch_sapling", "potted_acacia_sapling", "potted_fern", "potted_cactus");

    private final List<String> from;
    private final String to;
    private final String frame;
    private final String trim;
    private final List<String> otherFrom;
    private final String otherTo;
    private final String rock;
    private final String sandstone;
    private final List<String> pots;
    private final List<Weather> weather;
    private volatile Map<Block, Block> swaps;
    private volatile Map<Block, Mix> mixes;
    private volatile List<Block> potBlocks;

    public StructurePalette(List<String> from, String to, String frame, String trim, List<String> otherFrom, String otherTo, String rock, String sandstone,
                            List<String> pots, List<Weather> weather) {
        this.from = from;
        this.to = to;
        this.frame = frame;
        this.trim = trim;
        this.otherFrom = otherFrom;
        this.otherTo = otherTo;
        this.rock = rock;
        this.sandstone = sandstone;
        this.pots = pots;
        this.weather = weather;
    }

    /** A weighted list of replacement blocks. */
    private record Mix(Block[] blocks, int[] weights, int total) {}

    public static NTWoodSet woodSet(String name) {
        return NTBlocks.WOOD_SETS.stream().filter(s -> s.name.equals(name)).findFirst().orElse(null);
    }

    /** The wood set of planks, stairs and slabs, or null when the palette changes no wood. */
    public NTWoodSet body() {
        return this.to.isEmpty() ? null : woodSet(this.to);
    }

    /** True when the palette changes nothing at all (no swaps and no weathering). */
    public boolean isEmpty() {
        return swaps().isEmpty() && mixes().isEmpty();
    }

    // ------------------------------------------------------------------------------------------------------------
    //  The vanilla block -> our block table, built the first time it is needed
    // ------------------------------------------------------------------------------------------------------------

    private Map<Block, Block> swaps() {
        Map<Block, Block> map = this.swaps;
        if (map == null) {
            map = new IdentityHashMap<>();
            addWoods(map);
            addOtherWoods(map);
            addRock(map);
            addSandstone(map);
            this.swaps = map;
        }
        return map;
    }

    private void addWoods(Map<Block, Block> map) {
        NTWoodSet body = woodSet(this.to);
        if (body == null) {
            return;
        }
        NTWoodSet frameSet = this.frame.isEmpty() ? body : woodSet(this.frame);
        NTWoodSet trimSet = this.trim.isEmpty() ? body : woodSet(this.trim);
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

    /** Vanilla wood to vanilla wood, set by set: every block the first has, the second's block of the same kind. */
    private void addOtherWoods(Map<Block, Block> map) {
        if (this.otherTo.isEmpty()) {
            return;
        }
        String[] kinds = {"planks", "stairs", "slab", "log", "wood", "fence", "fence_gate", "door", "trapdoor", "button", "pressure_plate"};
        for (String wood : this.otherFrom) {
            for (String kind : kinds) {
                add(map, wood + "_" + kind, vanilla(this.otherTo + "_" + kind));
                if (kind.equals("log") || kind.equals("wood")) {
                    add(map, "stripped_" + wood + "_" + kind, vanilla("stripped_" + this.otherTo + "_" + kind));
                }
            }
        }
    }

    private static Block vanilla(String name) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(name));
    }

    private void addRock(Map<Block, Block> map) {
        if (this.rock.isEmpty()) {
            return;
        }
        NTRockSet r = NTBlocks.ROCK_SETS.stream().filter(x -> x.name.equals(this.rock)).findFirst().orElse(null);
        if (r == null) {
            return;
        }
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

    private void addSandstone(Map<Block, Block> map) {
        if (this.sandstone.isEmpty()) {
            return;
        }
        String n = this.sandstone;
        addNamed(map, "sandstone", n + "_sandstone");
        addNamed(map, "sandstone_stairs", n + "_sandstone_stairs");
        addNamed(map, "sandstone_slab", n + "_sandstone_slab");
        addNamed(map, "sandstone_wall", n + "_sandstone_wall");
        addNamed(map, "cut_sandstone", "cut_" + n + "_sandstone");
        addNamed(map, "cut_sandstone_slab", "cut_" + n + "_sandstone_slab");
        addNamed(map, "chiseled_sandstone", "chiseled_" + n + "_sandstone");
        addNamed(map, "smooth_sandstone", "smooth_" + n + "_sandstone");
        addNamed(map, "smooth_sandstone_stairs", "smooth_" + n + "_sandstone_stairs");
        addNamed(map, "smooth_sandstone_slab", "smooth_" + n + "_sandstone_slab");
    }

    private static void add(Map<Block, Block> map, String vanillaName, Block ours) {
        Block vanilla = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(vanillaName));
        if (vanilla != Blocks.AIR && ours != Blocks.AIR) map.put(vanilla, ours);
    }

    /** Our block of that name, or the vanilla one ("red_sandstone" is vanilla, "amber_sandstone" is ours). */
    private static void addNamed(Map<Block, Block> map, String vanillaName, String targetName) {
        Block target = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("novamterram", targetName));
        if (target == Blocks.AIR) {
            target = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(targetName));
        }
        if (target != Blocks.AIR) add(map, vanillaName, target);
    }

    private Map<Block, Mix> mixes() {
        Map<Block, Mix> map = this.mixes;
        if (map == null) {
            map = new IdentityHashMap<>();
            for (Weather w : this.weather) {
                Block from = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(w.from()));
                if (from == Blocks.AIR) continue;
                List<Block> blocks = new ArrayList<>();
                List<Integer> weights = new ArrayList<>();
                for (Choice c : w.to()) {
                    Block b = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(c.block()));
                    if (b != Blocks.AIR && c.weight() > 0) {
                        blocks.add(b);
                        weights.add(c.weight());
                    }
                }
                if (blocks.isEmpty()) continue;
                int[] ws = weights.stream().mapToInt(Integer::intValue).toArray();
                map.put(from, new Mix(blocks.toArray(new Block[0]), ws, java.util.Arrays.stream(ws).sum()));
            }
            this.mixes = map;
        }
        return map;
    }

    // ------------------------------------------------------------------------------------------------------------
    //  Applying it
    // ------------------------------------------------------------------------------------------------------------

    /** The state with its block swapped for ours (properties kept), or the same instance when nothing applies. */
    public BlockState swap(BlockState state) {
        Block replacement = swaps().get(state.getBlock());
        if (replacement == null) {
            return state;
        }
        BlockState swapped = copyProperties(state, replacement.defaultBlockState());
        if (swapped.hasProperty(LeavesBlock.PERSISTENT)) {
            swapped = swapped.setValue(LeavesBlock.PERSISTENT, true);   // structure trees must not decay
        }
        return swapped;
    }

    /**
     * Weathers the vanilla block by position, then swaps it. A gravity block is never put over air, so a sand wall cannot
     * fall away. Natural stone is left alone. The same instance comes back when nothing changed.
     */
    public BlockState apply(LevelReader level, BlockPos pos, BlockState state) {
        if (state.is(Blocks.STONE)) {
            return state;   // a piece is embedded in the hillside it stands on: natural stone is not part of the structure
        }
        BlockState current = state;
        Mix mix = mixes().get(state.getBlock());
        if (mix != null) {
            Block pick = mix.blocks()[pickIndex(mix, pos)];
            if (pick != state.getBlock() && !(pick instanceof FallingBlock && FallingBlock.isFree(level.getBlockState(pos.below())))) {
                current = copyProperties(state, pick.defaultBlockState());
            }
        }
        return swap(current);
    }

    private static int pickIndex(Mix mix, BlockPos pos) {
        int h = pos.getX() * 73428767 ^ pos.getY() * 912931 ^ pos.getZ() * 42317861;
        h ^= h >>> 13;
        h *= 0x5bd1e995;
        h ^= h >>> 15;
        int roll = Math.floorMod(h, mix.total());
        for (int i = 0; i < mix.blocks().length; i++) {
            roll -= mix.weights()[i];
            if (roll < 0) return i;
        }
        return 0;
    }

    /** One of our potted plants for this spot when the state is a vanilla flower pot, else null. Used by villages. */
    public BlockState potFor(BlockState state, BlockPos at) {
        if (this.pots.isEmpty()) {
            return null;
        }
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (!"minecraft".equals(id.getNamespace()) || !VANILLA_POTS.contains(id.getPath())) {
            return null;
        }
        List<Block> ours = this.potBlocks;
        if (ours == null) {
            ours = new ArrayList<>();
            for (String pot : this.pots) {
                Block b = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(pot));
                if (b != Blocks.AIR) ours.add(b);
            }
            this.potBlocks = ours;
        }
        if (ours.isEmpty()) {
            return null;
        }
        return ours.get(Math.floorMod(at.getX() * 31 + at.getY() * 17 + at.getZ() * 7, ours.size())).defaultBlockState();
    }

    /** Copies facing, axis, half, waterlogged and every other shared property to the new block. */
    public static BlockState copyProperties(BlockState from, BlockState to) {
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
}
