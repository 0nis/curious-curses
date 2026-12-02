/*
 * This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0.
 * If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Based on Mermod by ThatPreston: https://github.com/ThatPreston/Mermod
 * Changed for Curious Curses: Yarn mappings, Curse of the Deep instead of the sea necklace, one tail style, and the tail stays on land.
 */

package nl.onis.curiouscurses.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import nl.onis.curiouscurses.client.render.tail.TailFeatureRenderer;
import nl.onis.curiouscurses.client.render.tail.TailModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {

    @Inject(
            method = "setupTransforms(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/util/math/MatrixStack;FFFF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/entity/LivingEntityRenderer;setupTransforms(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/util/math/MatrixStack;FFFF)V",
                    shift = At.Shift.AFTER,
                    ordinal = 1
            ),
            cancellable = true
    )
    private void curiouscurses$mermaidSwimRotation(
            AbstractClientPlayerEntity player, MatrixStack matrices,
            float age, float bodyYaw, float tickDelta, float scale,
            CallbackInfo ci
    ) {
        if (!TailModel.swimAnimationEnabled()
                || !player.isTouchingWater()
                || !TailFeatureRenderer.hasTail(player)) {
            return;
        }
        float swimAmount = player.getLeaningPitch(tickDelta);
        float pos = age * 0.2F + player.limbAnimator.getPos(tickDelta) * 0.8F;
        float swimAngle = -90 - player.getPitch(tickDelta)
                + TailModel.getWaveHeight(pos, -0.1F, 0.035F, 10) + 6;
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.lerp(swimAmount, 0, swimAngle)));
        if (player.isInSwimmingPose()) {
            matrices.translate(0, -1, 0.3F);
        }
        ci.cancel();
    }

    @Inject(method = "setModelPose", at = @At("TAIL"))
    private void curiouscurses$hideLegs(AbstractClientPlayerEntity player, CallbackInfo ci) {
        if (TailFeatureRenderer.hasTail(player)) {
            PlayerEntityModel<AbstractClientPlayerEntity> model = ((PlayerEntityRenderer) (Object) this).getModel();
            model.rightLeg.visible = false;
            model.leftLeg.visible = false;
            model.rightPants.visible = false;
            model.leftPants.visible = false;
        }
    }

}