package net.candyperfumeboy.novamterram.entities.custom.dolphin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.level.Level;

/** Update 70: the pink river dolphin (boto) of the rainforest rivers and lakes. A vanilla dolphin in behaviour, with its own pink skin; rare. */
public class RiverDolphinEntity extends Dolphin {
    public RiverDolphinEntity(EntityType<? extends RiverDolphinEntity> type, Level level) {
        super(type, level);
    }
}
