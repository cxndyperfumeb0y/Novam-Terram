package net.candyperfumeboy.novamterram.lapidary;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class NTMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(BuiltInRegistries.MENU, NovamTerram.MOD_ID);

    public static final Supplier<MenuType<LapidaryMenu>> LAPIDARY = MENUS.register("lapidary",
            () -> IMenuTypeExtension.create((id, inventory, buf) -> new LapidaryMenu(id, inventory)));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
