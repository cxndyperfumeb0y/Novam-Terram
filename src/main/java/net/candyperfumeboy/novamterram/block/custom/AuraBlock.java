package net.candyperfumeboy.novamterram.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * A gem block with an aura. Every gem does something different to the players standing within six blocks:
 *   Opal: pulls experience orbs towards it
 *   Iolite: night vision (the old sailors' sunstone)
 *   Kyanite: haste, for miners
 *   Jadeite: luck
 *   Rhodochrosite: regeneration (the heart stone)
 * The effects are short and refreshed every two seconds, so they fade soon after you walk away.
 */
public class AuraBlock extends Block {

    public enum GemAura {
        OPAL(null, 2),
        IOLITE(MobEffects.NIGHT_VISION, 40),
        KYANITE(MobEffects.DIG_SPEED, 40),
        JADEITE(MobEffects.LUCK, 40),
        RHODOCHROSITE(MobEffects.REGENERATION, 40);

        final Holder<MobEffect> effect;
        final int tickDelay;

        GemAura(Holder<MobEffect> effect, int tickDelay) {
            this.effect = effect;
            this.tickDelay = tickDelay;
        }
    }

    private static final int RADIUS = 6;
    /** Night vision flickers when it is shorter than 10 seconds, so it lasts longer than the others. */
    private static final int NIGHT_VISION_TICKS = 260;
    private static final int OTHER_EFFECT_TICKS = 120;

    private final GemAura aura;

    public AuraBlock(Properties properties, GemAura aura) {
        super(properties);
        this.aura = aura;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide) {
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (aura.effect == null) {
            Aura.apply(level, pos);   // experience pull
        } else {
            AABB box = new AABB(pos).inflate(RADIUS);
            int duration = aura.effect == MobEffects.NIGHT_VISION ? NIGHT_VISION_TICKS : OTHER_EFFECT_TICKS;
            for (Player player : level.getEntitiesOfClass(Player.class, box)) {
                player.addEffect(new MobEffectInstance(aura.effect, duration, 0, true, false, true));
            }
        }
        level.scheduleTick(pos, this, aura.tickDelay);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) != 0) return;
        double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 1.2;
        double y = pos.getY() + 0.7 + random.nextDouble() * 0.5;
        double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 1.2;
        level.addParticle(ParticleTypes.ENCHANT, x, y, z, 0, 0.05, 0);
    }
}
