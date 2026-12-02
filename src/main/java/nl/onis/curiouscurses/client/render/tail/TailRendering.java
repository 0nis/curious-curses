package nl.onis.curiouscurses.client.render.tail;

import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.PlayerEntityRenderer;

public final class TailRendering {

    private TailRendering() {}

    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(TailModelData.LAYER, TailModelData::create);

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer playerRenderer) {
                helper.register(new TailFeatureRenderer(playerRenderer, context.getPart(TailModelData.LAYER)));
            }
        });
    }
}