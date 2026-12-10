package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

/** Gives the foot of a big trunk bark on every side (see {@link TrunkBase}). */
public class TrunkBaseDecorator extends TreeDecorator {
    public static final MapCodec<TrunkBaseDecorator> CODEC = MapCodec.unit(TrunkBaseDecorator::new);

    @Override
    protected TreeDecoratorType<?> type() {
        return NTTreePlacers.TRUNK_BASE.get();
    }

    @Override
    public void place(Context context) {
        if (context.logs().isEmpty() || !(context.level() instanceof LevelReader reader)) return;
        TrunkBase.bark(reader, context.logs(), context::setBlock);
    }
}
