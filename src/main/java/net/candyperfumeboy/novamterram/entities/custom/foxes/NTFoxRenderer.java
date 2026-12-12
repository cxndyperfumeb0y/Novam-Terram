package net.candyperfumeboy.novamterram.entities.custom.foxes;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.FoxRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Fox;

/**
 * One renderer for all our foxes. Each fox gets two textures in textures/entity/fox/: {name}.png and {name}_sleep.png
 * (silver_fox, warm_fox). Anything that is not one of our foxes is drawn by vanilla.
 */
public class NTFoxRenderer extends FoxRenderer {
    private final ResourceLocation awake;
    private final ResourceLocation sleeping;

    public NTFoxRenderer(EntityRendererProvider.Context context, String textureName) {
        super(context);
        this.awake = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/fox/" + textureName + ".png");
        this.sleeping = ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/fox/" + textureName + "_sleep.png");
    }

    @Override
    public ResourceLocation getTextureLocation(Fox entity) {
        if (entity instanceof AbstractNTFox) {
            return entity.isSleeping() ? this.sleeping : this.awake;
        }
        return super.getTextureLocation(entity);
    }
}
