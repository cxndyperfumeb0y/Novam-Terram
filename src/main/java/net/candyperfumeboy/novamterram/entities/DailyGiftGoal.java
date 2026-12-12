package net.candyperfumeboy.novamterram.entities;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/**
 * A mob that brings a player a present once a day. The limit is per player (stored on the player under the given key),
 * so more mobs never mean more presents. Fauns and songbirds use it: each one says who it would give to
 * ({@link #findReceiver()}), what to do on the way ({@link #approach}) and what the present is ({@link #giveGift}).
 */
public abstract class DailyGiftGoal extends Goal {
    protected final Mob giver;
    private final String dayKey;
    private final double speed;
    private ServerPlayer receiver;
    private int nextCheck;
    private int timeLeft;

    protected DailyGiftGoal(Mob giver, String dayKey, double speed) {
        this.giver = giver;
        this.dayKey = dayKey;
        this.speed = speed;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    /** The player this mob would give to right now (the once-a-day limit is checked here, not by you), or null. */
    protected abstract ServerPlayer findReceiver();

    /** Extra reasons to give up on the walk (the mob was told to sit, for example). */
    protected boolean shouldGiveUp() {
        return false;
    }

    /** Called every tick while walking to the player. */
    protected void approach(ServerPlayer player) {
    }

    /** Hand over the present: drop an item, make a sound, show the message. */
    protected abstract void giveGift(ServerPlayer player);

    private long today(ServerPlayer player) {
        return player.level().getGameTime() / 24000L;
    }

    private boolean hasHadGift(ServerPlayer player) {
        var saved = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        return saved.contains(this.dayKey) && saved.getLong(this.dayKey) == today(player);
    }

    @Override
    public boolean canUse() {
        if (this.giver.tickCount < this.nextCheck) return false;
        // A random wait, so the present turns up at some point rather than straight away
        this.nextCheck = this.giver.tickCount + 600 + this.giver.getRandom().nextInt(1200);
        ServerPlayer player = findReceiver();
        if (player == null || player.isSpectator() || hasHadGift(player)) return false;
        this.receiver = player;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.timeLeft > 0 && this.receiver != null && this.receiver.isAlive() && !shouldGiveUp()
                && this.giver.distanceToSqr(this.receiver) < 256.0D && !hasHadGift(this.receiver);
    }

    @Override
    public void start() {
        this.timeLeft = this.adjustedTickDelay(200);
    }

    @Override
    public void stop() {
        this.receiver = null;
        this.giver.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.timeLeft--;
        approach(this.receiver);
        this.giver.getNavigation().moveTo(this.receiver, this.speed);
        if (this.giver.distanceToSqr(this.receiver) > 6.25D) return;

        var data = this.receiver.getPersistentData();
        var saved = data.getCompound(Player.PERSISTED_NBT_TAG);
        saved.putLong(this.dayKey, today(this.receiver));
        data.put(Player.PERSISTED_NBT_TAG, saved);
        giveGift(this.receiver);
    }
}
