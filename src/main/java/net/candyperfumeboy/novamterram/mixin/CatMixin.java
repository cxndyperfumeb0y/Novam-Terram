package net.candyperfumeboy.novamterram.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Gives our coats their own names: a silver tabby is shown as "Silver Tabby Cat" wherever the game uses the
 * entity's type name (death messages, the nameplate of mods like Jade). Vanilla coats keep the name "Cat".
 */
@Mixin(Cat.class)
public abstract class CatMixin extends TamableAnimal {
    protected CatMixin(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
    }

    @Override
    protected Component getTypeName() {
        ResourceLocation id = ((Cat) (Object) this).getVariant().unwrapKey().map(key -> key.location()).orElse(null);
        if (id != null && "novamterram".equals(id.getNamespace())) {
            return Component.translatable("cat_coat.novamterram." + id.getPath());
        }
        return super.getTypeName();
    }
}
