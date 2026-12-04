package nl.onis.curiouscurses.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.ParrotEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import nl.onis.curiouscurses.client.ClientErrors;
import nl.onis.curiouscurses.client.render.parrot.ParrotForm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class ParrotFormRendererMixin {

    @Unique
    private ParrotEntityModel curiouscurses$parrotModel;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void curiouscurses$createParrotModel(EntityRendererFactory.Context context, boolean slim, CallbackInfo ci) {
        curiouscurses$parrotModel = new ParrotEntityModel(context.getPart(EntityModelLayers.PARROT));
    }

    @Inject(
            method = "render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void curiouscurses$renderAsParrot(
            AbstractClientPlayerEntity player, float yaw, float tickDelta,
            MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
            CallbackInfo ci
    ) {
        if (!ParrotForm.isParrot(player)) {
            return;
        }
        boolean drawn = ClientErrors.guard(ClientErrors.PARROT_FORM, () ->
                ParrotForm.render(curiouscurses$parrotModel, player, tickDelta, matrices, vertexConsumers, light));
        if (!drawn) {
            return; // Draw the normal player instead.
        }

        EntityRendererInvoker renderer = (EntityRendererInvoker) this;
        if (renderer.curiouscurses$hasLabel(player)) {
            renderer.curiouscurses$renderLabelIfPresent(
                    player, player.getDisplayName(), matrices, vertexConsumers, light, tickDelta);
        }
        ci.cancel();
    }
}