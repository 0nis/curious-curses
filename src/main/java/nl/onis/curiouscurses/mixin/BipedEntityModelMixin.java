/*
 * This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0.
 * If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Based on Mermod by ThatPreston: https://github.com/ThatPreston/Mermod
 * Changed for Curious Curses: Yarn mappings, Curse of the Deep instead of the sea necklace, one tail style, and the tail stays on land.
 */

package nl.onis.curiouscurses.mixin;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import nl.onis.curiouscurses.client.render.tail.TailFeatureRenderer;
import nl.onis.curiouscurses.client.render.tail.TailModel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
public abstract class BipedEntityModelMixin<T extends LivingEntity> {

    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart hat;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow public float leaningPitch;

    @Shadow
    private Arm getPreferredArm(T entity) {
        throw new AssertionError();
    }

    @Shadow
    protected abstract float lerpAngle(float angleOne, float angleTwo, float magnitude);

    @Inject(
            method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/entity/model/BipedEntityModel;getPreferredArm(Lnet/minecraft/entity/LivingEntity;)Lnet/minecraft/util/Arm;",
                    shift = At.Shift.AFTER
            ),
            cancellable = true
    )
    private void curiouscurses$mermaidSwimming(
            T entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch,
            CallbackInfo ci
    ) {
        if (!TailModel.swimAnimationEnabled()
                || !entity.isTouchingWater()
                || !(entity instanceof AbstractClientPlayerEntity player)
                || !TailFeatureRenderer.hasTail(player)) {
            return;
        }

        float swingProgress = ((BipedEntityModel<?>) (Object) this).handSwingProgress;
        Arm arm = getPreferredArm(entity);
        float right = arm == Arm.RIGHT && swingProgress > 0 ? 0 : leaningPitch;
        float left = arm == Arm.LEFT && swingProgress > 0 ? 0 : leaningPitch;

        if (!entity.isUsingItem()) {
            float pos = age * 0.2F + limbSwing * 0.8F;
            float pitch = (-MathHelper.PI * 0.9F) + TailModel.getWaveHeight(pos, 0.7F, 0.035F, MathHelper.PI / 10);
            float roll = MathHelper.PI / 10;
            rightArm.pitch = MathHelper.lerp(right, rightArm.pitch, pitch);
            leftArm.pitch = MathHelper.lerp(left, leftArm.pitch, pitch);
            rightArm.roll = MathHelper.lerp(right, rightArm.roll, roll);
            leftArm.roll = MathHelper.lerp(left, leftArm.roll, -roll);
        }

        head.pitch = lerpAngle(leaningPitch, headPitch * MathHelper.RADIANS_PER_DEGREE, -MathHelper.PI / 3);
        head.yaw *= MathHelper.lerp(leaningPitch, 1, 0.5F);
        hat.copyTransform(head);
        ci.cancel();
    }
}