package net.candyperfumeboy.novamterram.golemtrim;

import net.candyperfumeboy.novamterram.Config;
import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.custom.CarvableGourdBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * Dispensers with shears: they carve our gourds, take trim plating off iron golems and take a mod pumpkin or squash off snow
 * golems. Anything else is left to the vanilla shears behaviour, which is kept and called first-class.
 */
@EventBusSubscriber(modid = NovamTerram.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class GolemDispenser {
    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            DispenseItemBehavior vanilla = DispenserBlock.DISPENSER_REGISTRY.get(Items.SHEARS);
            DispenserBlock.registerBehavior(Items.SHEARS, (source, stack) -> {
                if (Config.ENABLE_DISPENSER_SHEARS.get() && tryHere(source, stack)) {
                    return stack;
                }
                return vanilla != null ? vanilla.dispense(source, stack) : stack;
            });
        });
    }

    private static boolean tryHere(BlockSource source, ItemStack shears) {
        ServerLevel level = source.level();
        Direction facing = source.state().getValue(DispenserBlock.FACING);
        BlockPos front = source.pos().relative(facing);
        boolean done = false;
        if (level.getBlockState(front).getBlock() instanceof CarvableGourdBlock gourd) {
            Direction face = facing.getAxis() == Direction.Axis.Y ? Direction.NORTH : facing.getOpposite();
            gourd.carve(level, front, face);
            done = true;
        } else {
            AABB box = new AABB(front);
            for (IronGolem golem : level.getEntitiesOfClass(IronGolem.class, box, g -> g.hasData(NTGolemTrims.TRIM.get()))) {
                GolemTrimEvents.removeTrim(golem);
                done = true;
                break;
            }
            if (!done) {
                for (SnowGolem snow : level.getEntitiesOfClass(SnowGolem.class, box, g -> g.hasData(NTGolemTrims.GOURD_HEAD.get()))) {
                    GolemTrimEvents.removeGourd(snow);
                    done = true;
                    break;
                }
            }
        }
        if (done) {
            shears.hurtAndBreak(1, level, null, item -> { });   // a broken pair removes itself from the stack
        }
        return done;
    }
}
