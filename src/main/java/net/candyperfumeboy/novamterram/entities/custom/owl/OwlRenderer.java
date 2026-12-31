package net.candyperfumeboy.novamterram.entities.custom.owl;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.entities.NTModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class OwlRenderer extends MobRenderer<OwlEntity, OwlModel> {
    private static final ResourceLocation BARRED = tex("owl_barred");
    private static final ResourceLocation BARRED_ASLEEP = tex("owl_barred_asleep");
    private static final ResourceLocation SCREECH = tex("owl_screech");
    private static final ResourceLocation SCREECH_ASLEEP = tex("owl_screech_asleep");

    public OwlRenderer(EntityRendererProvider.Context context) {
        super(context, new OwlModel(context.bakeLayer(NTModelLayers.OWL_LAYER)), 0.3F);
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(NovamTerram.MOD_ID, "textures/entity/" + name + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(OwlEntity owl) {
        boolean asleep = owl.isAsleepForRender();
        if (owl.getKind() == OwlEntity.SCREECH) {
            return asleep ? SCREECH_ASLEEP : SCREECH;
        }
        return asleep ? BARRED_ASLEEP : BARRED;
    }
}
