package net.candyperfumeboy.novamterram.block.custom;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;

import java.util.function.Predicate;

/**
 * A carved gourd or its lit jack-o'-lantern: wearable like a carved pumpkin, and, set on two snow blocks, it brings a
 * snow golem to life exactly as vanilla pumpkins do (the vanilla check only recognises vanilla pumpkins, so this
 * block runs its own).
 */
public class CarvedGourdBlock extends CarvedPumpkinBlock {
    private static final Predicate<BlockState> HEADS = state -> state != null
            && (state.getBlock() instanceof CarvedGourdBlock || state.is(Blocks.CARVED_PUMPKIN) || state.is(Blocks.JACK_O_LANTERN));
    private static BlockPattern snowGolem;

    public CarvedGourdBlock(Properties properties) {
        super(properties);
    }

    private static BlockPattern snowGolemPattern() {
        if (snowGolem == null) {
            snowGolem = BlockPatternBuilder.start()
                    .aisle("^", "#", "#")
                    .where('^', BlockInWorld.hasState(HEADS))
                    .where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.SNOW_BLOCK)))
                    .build();
        }
        return snowGolem;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (oldState.is(state.getBlock()) || !net.candyperfumeboy.novamterram.Config.ENABLE_GOURD_GOLEMS.get()) {
            return;
        }
        BlockPattern.BlockPatternMatch match = snowGolemPattern().find(level, pos);
        if (match == null) {
            return;
        }
        SnowGolem golem = EntityType.SNOW_GOLEM.create(level);
        if (golem == null) {
            return;
        }
        for (int j = 0; j < snowGolemPattern().getHeight(); j++) {
            BlockInWorld part = match.getBlock(0, j, 0);
            level.setBlock(part.getPos(), Blocks.AIR.defaultBlockState(), 2);
            level.levelEvent(2001, part.getPos(), Block.getId(part.getState()));
        }
        BlockPos spawn = match.getBlock(0, 2, 0).getPos();
        golem.moveTo(spawn.getX() + 0.5, spawn.getY() + 0.05, spawn.getZ() + 0.5, 0.0F, 0.0F);
        // it wears this mod's pumpkin instead of the vanilla one (GourdHeadLayer draws it; shears take it off)
        golem.setPumpkin(false);
        golem.setData(net.candyperfumeboy.novamterram.entities.NTAttachments.GOURD_HEAD.get(),
                net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(this).getPath());
        level.addFreshEntity(golem);
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, golem.getBoundingBox().inflate(5.0))) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(player, golem);
        }
        for (int j = 0; j < snowGolemPattern().getHeight(); j++) {
            level.blockUpdated(match.getBlock(0, j, 0).getPos(), Blocks.AIR);
        }
    }
}
