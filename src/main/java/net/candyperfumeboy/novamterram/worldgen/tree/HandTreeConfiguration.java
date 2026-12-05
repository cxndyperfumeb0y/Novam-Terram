package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * The settings shared by the hand-built trees: which blocks to use, how tall the tree is
 * and how wide its crown is. The same tree shape can then be reused for several species.
 */
public record HandTreeConfiguration(BlockState log, BlockState leaves, int baseHeight, float radius, float beeChance)
        implements FeatureConfiguration {

    public static final Codec<HandTreeConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockState.CODEC.fieldOf("log").forGetter(HandTreeConfiguration::log),
            BlockState.CODEC.fieldOf("leaves").forGetter(HandTreeConfiguration::leaves),
            Codec.intRange(1, 40).fieldOf("base_height").forGetter(HandTreeConfiguration::baseHeight),
            Codec.floatRange(1.0F, 12.0F).fieldOf("radius").forGetter(HandTreeConfiguration::radius),
            Codec.floatRange(0.0F, 1.0F).fieldOf("bee_chance").forGetter(HandTreeConfiguration::beeChance)
    ).apply(instance, HandTreeConfiguration::new));

    public static HandTreeConfiguration of(Block log, Block leaves, int baseHeight, float radius, float beeChance) {
        return new HandTreeConfiguration(log.defaultBlockState(), leaves.defaultBlockState(), baseHeight, radius, beeChance);
    }

    public Block logBlock() {
        return log.getBlock();
    }

    public Block leavesBlock() {
        return leaves.getBlock();
    }
}
