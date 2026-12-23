package net.candyperfumeboy.novamterram.mixin;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Locale;
import java.util.Map;

/**
 * Update 83: a cat given one of these names (name tag or the like) wears that cat's own coat, whatever its real variant.
 * It is purely visual and follows the name: rename the cat and the coat goes back to its normal one.
 */
@Mixin(CatRenderer.class)
public abstract class CatRendererMixin {
    private static final Map<String, ResourceLocation> NAMED = Map.of(
            "bulleit", coat("bulleit"),
            "saleem", coat("saleem"),
            "goji", coat("goji"),
            "pickles", coat("pickles"));

    private static ResourceLocation coat(String name) {
        return ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/cat/" + name + ".png");
    }

    @Inject(method = "getTextureLocation(Lnet/minecraft/world/entity/animal/Cat;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void novamterram$namedCoat(Cat cat, CallbackInfoReturnable<ResourceLocation> cir) {
        Component name = cat.getCustomName();
        if (name == null) return;
        ResourceLocation named = NAMED.get(name.getString().trim().toLowerCase(Locale.ROOT));
        if (named != null) cir.setReturnValue(named);
    }
}
