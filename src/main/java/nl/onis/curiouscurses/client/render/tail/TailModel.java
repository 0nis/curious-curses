/*
 * This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0.
 * If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Based on Mermod by ThatPreston: https://github.com/ThatPreston/Mermod
 * Changed for Curious Curses: Yarn mappings, Curse of the Deep instead of the sea necklace, one tail style, and the tail stays on land.
 */

package nl.onis.curiouscurses.client.render.tail;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import nl.onis.curiouscurses.config.ModConfig;

import java.util.function.BiConsumer;

public class TailModel {

    private static final BiConsumer<ModelPart, Float> SET_PITCH = (part, value) -> part.pitch = value;
    private static final BiConsumer<ModelPart, Float> SET_ROLL = (part, value) -> part.roll = value;
    private static final BiConsumer<ModelPart, Float> ADD_PITCH = (part, value) -> part.pitch += value;

    private final ModelPart main;
    private final ModelPart waist;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;
    private final ModelPart tail4;
    private final ModelPart tail5;
    private final ModelPart tail6;
    private final ModelPart tail7;
    private final ModelPart fin;
    private final ModelPart[] tailParts;

    public TailModel(ModelPart root) {
        main = root.getChild("main");
        waist = main.getChild("waist");
        tail1 = waist.getChild("tail1");
        tail2 = tail1.getChild("tail2");
        tail3 = tail2.getChild("tail3");
        tail4 = tail3.getChild("tail4");
        tail5 = tail4.getChild("tail5");
        tail6 = tail5.getChild("tail6");
        tail7 = tail6.getChild("tail7");
        fin = tail7.getChild("fin");
        tailParts = new ModelPart[]{tail1, tail2, tail3, tail4, tail5, tail6, tail7};
    }

    public void copyFrom(BipedEntityModel<?> model) {
        main.copyTransform(model.body);
    }

    public static boolean swimAnimationEnabled() {
        return ModConfig.get().curseOfTheDeep.swimAnimation;
    }

    public static float getWaveHeight(float pos, float offset, float speed, float scale) {
        return MathHelper.sin(MathHelper.TAU * (pos * speed + offset)) * scale;
    }

    private void animateWave(float pos, float speed, float scale, BiConsumer<ModelPart, Float> consumer) {
        for (int index = 0; index < tailParts.length; index++) {
            consumer.accept(tailParts[index], getWaveHeight(pos, -0.1F * index, speed, scale));
        }
    }

    public void setAngles(PlayerEntity player, float limbSwing, float limbSwingAmount, float tickDelta, float age) {
        for (ModelPart part : tailParts) {
            part.resetTransform();
        }
        float swimAmount = player.getLeaningPitch(tickDelta);

        if (player.hasVehicle()) {
            tail1.pitch = -MathHelper.PI / 2;
            tail2.pitch = tail3.pitch = tail4.pitch = tail5.pitch = tail6.pitch = tail7.pitch = fin.pitch = MathHelper.PI / 90;
            animateWave(age, 0.01F, MathHelper.PI / 60, ADD_PITCH);
            fin.pitch = MathHelper.PI / 60;
        } else if (player.isOnGround()) {
            float walkScale = MathHelper.PI / 24 * limbSwingAmount * (1 - swimAmount);
            tail1.pitch = tail2.pitch = tail3.pitch = tail4.pitch = tail5.pitch = tail6.pitch = tail7.pitch = fin.pitch =
                    player.isInSneakingPose() ? MathHelper.PI / 16 : MathHelper.PI / 14;
            animateWave(limbSwing, 0.06F, walkScale, SET_ROLL);
        } else {
            float idlePos = age * 0.2F + limbSwing * 0.6F;
            if (!player.isFallFlying()) {
                tail1.pitch = tail2.pitch = tail3.pitch = tail4.pitch = tail5.pitch = MathHelper.PI / 16;
                tail6.pitch = MathHelper.PI / 32;
            }
            animateWave(idlePos, 0.07F, MathHelper.PI / 20, ADD_PITCH);
            fin.pitch = tail7.pitch * 2;
        }

        if (swimAmount > 0) {
            if (player.isTouchingWater()) {
                float swimPos = age * 0.2F + limbSwing * 0.8F;
                animateWave(swimPos, 0.035F, MathHelper.PI / 12,
                        (part, value) -> part.pitch = MathHelper.lerp(swimAmount, part.pitch, value));
                fin.pitch = MathHelper.lerp(swimAmount, fin.pitch, tail7.pitch * 2);
            } else {
                for (ModelPart part : tailParts) {
                    part.pitch = MathHelper.lerp(swimAmount, part.pitch, 0);
                }
                fin.pitch = MathHelper.lerp(swimAmount, fin.pitch, 0);
                animateWave(limbSwing, 0.06F, MathHelper.PI / 32 * limbSwingAmount, SET_ROLL);
            }
        }
    }

    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        main.rotate(matrices);
        waist.render(matrices, vertices, light, overlay, color);
    }
}