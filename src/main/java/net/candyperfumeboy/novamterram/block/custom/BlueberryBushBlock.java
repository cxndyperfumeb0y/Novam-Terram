package net.candyperfumeboy.novamterram.block.custom;

import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.world.item.Item;

/** A blueberry bush: grows like the pomegranate shrub, and gives blueberries when ripe. */
public class BlueberryBushBlock extends PomegranateShrubBlock {
    public BlueberryBushBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected Item fruit() {
        return NTItems.BLUEBERRY.get();
    }
}
