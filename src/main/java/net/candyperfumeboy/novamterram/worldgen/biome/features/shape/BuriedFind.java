package net.candyperfumeboy.novamterram.worldgen.biome.features.shape;

import com.mojang.serialization.Codec;
import net.candyperfumeboy.novamterram.worldgen.biome.features.util.FeatureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * A single suspicious gravel or sand block in the ground with archaeology loot to brush out. The land kind is set into
 * dry ground beside pools; the lake kind is set into the floor of shallow water (brushing works underwater).
 */
public class BuriedFind extends Feature<NoneFeatureConfiguration> {
    private static final ResourceKey<LootTable> LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("novamterram", "archaeology/landmark_stones"));
    private static final ResourceKey<LootTable> SAND_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace("archaeology/desert_well"));
    private final boolean lake;

    /** A suspicious sand or gravel block in the ground at the foot of a rock formation, with archaeology loot to brush out. */
    public static void buriedFind(WorldGenLevel level, RandomSource random, BlockPos pos) {
        BlockState ground = level.getBlockState(pos);
        if (!FeatureUtil.isTerrain(ground) || !level.getBlockState(pos.above()).isAir()) {
            return;
        }
        boolean sandy = ground.is(BlockTags.SAND) || ground.is(Blocks.SANDSTONE) || ground.is(Blocks.RED_SANDSTONE);
        level.setBlock(pos, (sandy ? Blocks.SUSPICIOUS_SAND : Blocks.SUSPICIOUS_GRAVEL).defaultBlockState(), 2);
        if (level.getBlockEntity(pos) instanceof BrushableBlockEntity brushable) {
            brushable.setLootTable(sandy ? SAND_LOOT : LOOT, random.nextLong());
        }
    }


    public BuriedFind(Codec<NoneFeatureConfiguration> codec, boolean lake) {
        super(codec);
        this.lake = lake;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos at = context.origin();
        BlockPos ground = at.below();
        BlockState state = level.getBlockState(ground);
        if (!(state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(Blocks.GRAVEL) || state.is(Blocks.CLAY) || state.is(Blocks.MUD))) {
            return false;
        }
        if (lake) {
            // water above, and not deep (it is meant to be found)
            if (!level.getFluidState(at).is(net.minecraft.tags.FluidTags.WATER) || level.getFluidState(at.above(4)).is(net.minecraft.tags.FluidTags.WATER)) {
                return false;
            }
        } else if (!level.getBlockState(at).isAir() || !level.getFluidState(at).isEmpty()) {
            return false;
        }
        boolean sandy = state.is(BlockTags.SAND);
        level.setBlock(ground, (sandy ? Blocks.SUSPICIOUS_SAND : Blocks.SUSPICIOUS_GRAVEL).defaultBlockState(), 2);
        if (level.getBlockEntity(ground) instanceof BrushableBlockEntity brushable) {
            brushable.setLootTable(LOOT, random.nextLong());
        }
        return true;
    }
}
