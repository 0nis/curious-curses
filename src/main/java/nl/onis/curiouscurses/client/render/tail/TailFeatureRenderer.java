/*
 * This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0.
 * If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Based on Mermod by ThatPreston: https://github.com/ThatPreston/Mermod
 * Changed for Curious Curses: Yarn mappings, Curse of the Deep instead of the sea necklace, one tail style, and the tail stays on land.
 */

package nl.onis.curiouscurses.client.render.tail;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;
import nl.onis.curiouscurses.client.ClientErrors;
import nl.onis.curiouscurses.holders.TailHolder;

public class TailFeatureRenderer
        extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

    private static final Identifier TEXTURE =
            Identifier.of(CuriousCursesMod.MOD_ID, "textures/entity/tail.png");

    private final TailModel model;

    public TailFeatureRenderer(
            FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context,
            ModelPart root
    ) {
        super(context);
        this.model = new TailModel(root);
    }

    public static boolean hasTail(AbstractClientPlayerEntity player) {
        return !player.isInvisible()
                && ((TailHolder) player).curiouscurses$getTailColor() != 0
                && !ClientErrors.isTurnedOff(ClientErrors.MERMAID_TAIL);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       AbstractClientPlayerEntity player, float limbSwing, float limbSwingAmount,
                       float tickDelta, float age, float headYaw, float headPitch) {
        if (!hasTail(player)) {
            return;
        }
        matrices.push();
        try {
            ClientErrors.guard(ClientErrors.MERMAID_TAIL, () -> {
                model.copyFrom(getContextModel());
                model.setAngles(player, limbSwing, limbSwingAmount, tickDelta, age);
                model.render(
                        matrices,
                        vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentCull(TEXTURE)),
                        light,
                        OverlayTexture.DEFAULT_UV,
                        ((TailHolder) player).curiouscurses$getTailColor()
                );
            });
        } finally {
            matrices.pop();
        }
    }
}