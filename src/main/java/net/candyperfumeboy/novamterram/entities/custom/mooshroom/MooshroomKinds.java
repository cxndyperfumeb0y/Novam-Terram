package net.candyperfumeboy.novamterram.entities.custom.mooshroom;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.entities.NTAttachments;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The kinds of the vanilla mooshroom (update 161, replacing the separate dappled mooshroom mob): the same animal, with a coat and
 * mushrooms taken from the mushroom islands' new mushrooms. The kind is an attachment on the vanilla mooshroom; -1 is a plain red
 * or brown one.
 * <ul>
 *   <li>amber: russet and cream, with amber caps;</li>
 *   <li>violet: heather-grey with a dusky violet saddle;</li>
 *   <li>pearl: pale and soft, with white puffballs;</li>
 *   <li>wisp: dark teal and faintly glowing, with the glowing wisp caps (rare).</li>
 * </ul>
 * Shear one and it turns into an ordinary cow and drops five of its mushrooms; a bowl gives mushroom stew; milk works as for any
 * mooshroom. Calves take the kind of one of their parents.
 */
public final class MooshroomKinds {
    private MooshroomKinds() {}

    public static final int NONE = -1, AMBER = 0, VIOLET = 1, PEARL = 2, WISP = 3;
    public static final int COUNT = 4;

    public static int get(Entity mooshroom) {
        return mooshroom.getData(NTAttachments.MOOSHROOM_KIND.get());
    }

    public static void set(Entity mooshroom, int kind) {
        mooshroom.setData(NTAttachments.MOOSHROOM_KIND.get(), kind < 0 ? NONE : Math.floorMod(kind, COUNT));
    }

    public static boolean isKind(Entity mooshroom) {
        int kind = get(mooshroom);
        return kind >= 0 && kind < COUNT;
    }

    public static Block blockOf(int kind) {
        return switch (Math.floorMod(kind, COUNT)) {
            case VIOLET -> NTBlocks.VIOLET_CAP.get();
            case PEARL -> NTBlocks.PEARL_CAP.get();
            case WISP -> NTBlocks.WISP_CAP.get();
            default -> NTBlocks.AMBER_CAP.get();
        };
    }

    public static BlockState mushroomOf(int kind) {
        return blockOf(kind).defaultBlockState();
    }

    /** The kind a mooshroom born on the mushroom islands gets: most are one of the mod's kinds, the rest stay red or brown. */
    public static int roll(RandomSource random) {
        int roll = random.nextInt(100);
        if (roll < 35) return NONE;
        if (roll < 56) return AMBER;
        if (roll < 76) return VIOLET;
        if (roll < 94) return PEARL;
        return WISP;
    }

    /** Becomes an ordinary cow and drops five of its mushrooms (server side). */
    public static void shear(MushroomCow mooshroom, SoundSource source) {
        mooshroom.level().playSound(null, mooshroom, SoundEvents.MOOSHROOM_SHEAR, source, 1.0F, 1.0F);
        if (!(mooshroom.level() instanceof ServerLevel server)) return;
        int kind = get(mooshroom);
        server.sendParticles(ParticleTypes.EXPLOSION, mooshroom.getX(), mooshroom.getY(0.5), mooshroom.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        mooshroom.discard();
        Cow cow = EntityType.COW.create(server);
        if (cow == null) return;
        cow.moveTo(mooshroom.getX(), mooshroom.getY(), mooshroom.getZ(), mooshroom.getYRot(), mooshroom.getXRot());
        cow.setHealth(mooshroom.getHealth());
        cow.yBodyRot = mooshroom.yBodyRot;
        if (mooshroom.hasCustomName()) {
            cow.setCustomName(mooshroom.getCustomName());
            cow.setCustomNameVisible(mooshroom.isCustomNameVisible());
        }
        if (mooshroom.isPersistenceRequired()) {
            cow.setPersistenceRequired();
        }
        cow.setInvulnerable(mooshroom.isInvulnerable());
        server.addFreshEntity(cow);
        for (int i = 0; i < 5; i++) {
            server.addFreshEntity(new ItemEntity(server, mooshroom.getX(), mooshroom.getY(1.0), mooshroom.getZ(),
                    new ItemStack(blockOf(kind).asItem())));
        }
    }
}
