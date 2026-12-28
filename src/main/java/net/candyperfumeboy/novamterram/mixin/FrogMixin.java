package net.candyperfumeboy.novamterram.mixin;

import net.candyperfumeboy.novamterram.entities.custom.FrogVariants;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Gives frogs born or spawned in the Cypress Bayou and the cool Swamp their own variants, after vanilla has picked one. */
@Mixin(Frog.class)
public class FrogMixin {

    // require = 0: if the game code doesn't match, this is skipped instead of crashing
    @Inject(method = "finalizeSpawn", at = @At("RETURN"), require = 0)
    private void novamterram$swampVariants(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
                                           SpawnGroupData spawnGroupData, CallbackInfoReturnable<SpawnGroupData> cir) {
        FrogVariants.apply((Frog) (Object) this, level);
    }
}
