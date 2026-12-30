package net.candyperfumeboy.novamterram.worldgen.structure.village;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * A village's own banner on a two-block post, set among its decorations (village template pools list it as a feature element).
 * Config: the banner pattern id, the banner's base dye, the pattern's dye, and the block the post is made of.
 */
public class VillageBanner extends Feature<VillageBanner.Config> {
    public record Config(ResourceLocation pattern, String base, String color, ResourceLocation post) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("pattern").forGetter(Config::pattern),
                Codec.STRING.fieldOf("base").forGetter(Config::base),
                Codec.STRING.fieldOf("color").forGetter(Config::color),
                ResourceLocation.CODEC.fieldOf("post").forGetter(Config::post)
        ).apply(instance, Config::new));
    }

    public VillageBanner(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        WorldGenLevel level = context.level();
        Config config = context.config();
        BlockPos base = context.origin();
        BlockPos below = base.below();
        if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) return false;
        for (int i = 0; i < 3; i++) {
            BlockState there = level.getBlockState(base.above(i));
            if (!there.isAir() && !there.canBeReplaced()) return false;
        }
        Block post = BuiltInRegistries.BLOCK.get(config.post());
        Block banner = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(config.base() + "_banner"));
        if (post == Blocks.AIR || !(banner instanceof BannerBlock)) return false;

        level.setBlock(base, post.defaultBlockState(), 2);
        level.setBlock(base.above(), post.defaultBlockState(), 2);
        BlockPos top = base.above(2);
        level.setBlock(top, banner.defaultBlockState().setValue(BannerBlock.ROTATION, context.random().nextInt(16)), 2);

        BlockEntity entity = level.getBlockEntity(top);
        if (entity != null) {
            CompoundTag layer = new CompoundTag();
            layer.putString("pattern", config.pattern().toString());
            layer.putString("color", config.color());
            ListTag patterns = new ListTag();
            patterns.add(layer);
            CompoundTag tag = new CompoundTag();
            tag.put("patterns", patterns);
            entity.loadWithComponents(tag, level.registryAccess());
        }
        return true;
    }
}
