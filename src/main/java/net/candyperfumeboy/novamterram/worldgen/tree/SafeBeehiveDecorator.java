package net.candyperfumeboy.novamterram.worldgen.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.feature.treedecorators.BeehiveDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

/**
 * A bee nest decorator that cannot crash world generation: the vanilla one throws when a tree has leaves but no
 * recorded logs, so this one simply skips the nest in that case.
 */
public class SafeBeehiveDecorator extends TreeDecorator {
    public static final MapCodec<SafeBeehiveDecorator> CODEC = Codec.floatRange(0.0F, 1.0F)
            .fieldOf("probability").xmap(SafeBeehiveDecorator::new, d -> d.probability);

    private final float probability;
    private final BeehiveDecorator inner;

    public SafeBeehiveDecorator(float probability) {
        this.probability = probability;
        this.inner = new BeehiveDecorator(probability);
    }

    @Override
    protected TreeDecoratorType<?> type() {
        return NTTreePlacers.SAFE_BEEHIVE.get();
    }

    @Override
    public void place(Context context) {
        if (context.logs().isEmpty()) return;
        inner.place(context);
    }
}
