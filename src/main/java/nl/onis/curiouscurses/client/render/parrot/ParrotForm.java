package nl.onis.curiouscurses.client.render.parrot;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.ParrotEntityRenderer;
import net.minecraft.client.render.entity.model.ParrotEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import nl.onis.curiouscurses.client.ClientErrors;
import nl.onis.curiouscurses.config.ModConfig;
import nl.onis.curiouscurses.holders.ParrotHolder;
import nl.onis.curiouscurses.mixin.ParrotEntityModelInvoker;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ParrotForm {

    /** A parrot at normal size fits a player at this scale. Avian players are 0.4 by default. */
    private static final float PARROT_SCALE = 0.4F;

    private static final Map<UUID, Wings> WINGS = new HashMap<>();

    private ParrotForm() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientErrors.guard(ClientErrors.PARROT_FORM, () -> {
            if (client.world == null) {
                WINGS.clear();
                return;
            }
            boolean useSkin = ModConfig.get().curseOfTheAvian.parrotSkin;
            Set<UUID> parrots = new HashSet<>();
            for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
                if (!isParrot(player)) {
                    continue;
                }
                parrots.add(player.getUuid());
                WINGS.computeIfAbsent(player.getUuid(), uuid -> new Wings()).tick(player);
                if (useSkin) {
                    ParrotSkinBaker.prepare(player);
                }
            }
            WINGS.keySet().retainAll(parrots);
        }));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(ParrotSkinBaker::clear));
    }

    public static boolean isParrot(PlayerEntity player) {
        return player != null
                && ((ParrotHolder) player).curiouscurses$isParrot()
                && !ClientErrors.isTurnedOff(ClientErrors.PARROT_FORM);
    }

    public static void render(ParrotEntityModel model, AbstractClientPlayerEntity player, float tickDelta,
                              MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, player.prevBodyYaw, player.bodyYaw);
        float headYaw = MathHelper.lerpAngleDegrees(tickDelta, player.prevHeadYaw, player.headYaw) - bodyYaw;
        float headPitch = player.getPitch(tickDelta);

        boolean riding = player.hasVehicle();
        float limbDistance = 0;
        float limbAngle = 0;
        if (!riding && player.isAlive()) {
            limbDistance = Math.min(1, player.limbAnimator.getSpeed(tickDelta));
            limbAngle = player.limbAnimator.getPos(tickDelta);
        }

        ParrotEntityModel.Pose pose;
        if (riding || (player.isInSneakingPose() && player.isOnGround())) {
            pose = ParrotEntityModel.Pose.SITTING;
        } else if (!player.isOnGround()) {
            pose = ParrotEntityModel.Pose.FLYING;
        } else {
            pose = ParrotEntityModel.Pose.STANDING;
        }

        Wings wings = WINGS.get(player.getUuid());
        float wingFlap = wings == null ? 0 : wings.flap(tickDelta);

        matrices.push();
        try {
            renderModel(model, player, tickDelta, matrices, vertexConsumers, light,
                    pose, bodyYaw, headYaw, headPitch, limbAngle, limbDistance, wingFlap);
        } finally {
            matrices.pop();
        }
    }

    private static void renderModel(ParrotEntityModel model, AbstractClientPlayerEntity player, float tickDelta,
                                    MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                                    ParrotEntityModel.Pose pose, float bodyYaw, float headYaw, float headPitch,
                                    float limbAngle, float limbDistance, float wingFlap) {
        float scale = player.getScale() / PARROT_SCALE;
        matrices.scale(scale, scale, scale);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - bodyYaw));
        if (player.deathTime > 0) {
            // Fall over, like every mob does when it dies.
            float fall = MathHelper.sqrt((player.deathTime + tickDelta - 1.0F) / 20.0F * 1.6F);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(Math.min(fall, 1.0F) * 90.0F));
        }
        matrices.scale(-1.0F, -1.0F, 1.0F);
        matrices.translate(0.0F, -1.501F, 0.0F);

        ParrotEntityModelInvoker poser = (ParrotEntityModelInvoker) model;
        poser.curiouscurses$animateModel(pose);
        poser.curiouscurses$setAngles(pose, player.age, limbAngle, limbDistance, wingFlap, headYaw, headPitch);

        if (!player.isInvisible()) {
            model.render(
                    matrices,
                    vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(texture(player))),
                    light,
                    LivingEntityRenderer.getOverlay(player, 0.0F)
            );
        }
    }

    private static Identifier texture(AbstractClientPlayerEntity player) {
        if (ModConfig.get().curseOfTheAvian.parrotSkin) {
            Identifier fromSkin = ParrotSkinBaker.get(player);
            if (fromSkin != null) {
                return fromSkin;
            }
        }
        // A normal parrot, always the same color for the same player.
        int variant = Math.floorMod(player.getUuid().hashCode(), ParrotEntity.Variant.values().length);
        return ParrotEntityRenderer.getTexture(ParrotEntity.Variant.byIndex(variant));
    }

    /** Wing flapping, worked out the same way a real parrot does it. */
    private static final class Wings {
        private float flapProgress;
        private float prevFlapProgress;
        private float maxWingDeviation;
        private float prevMaxWingDeviation;
        private float flapSpeed = 1.0F;

        void tick(PlayerEntity player) {
            prevFlapProgress = flapProgress;
            prevMaxWingDeviation = maxWingDeviation;

            boolean inAir = !player.isOnGround() && !player.hasVehicle();
            maxWingDeviation = MathHelper.clamp(maxWingDeviation + (inAir ? 4 : -1) * 0.3F, 0.0F, 1.0F);
            if (inAir && flapSpeed < 1.0F) {
                flapSpeed = 1.0F;
            }
            // Going up fast means the player just flapped: flap harder.
            if (inAir && player.getY() - player.prevY > 0.15) {
                flapSpeed = Math.max(flapSpeed, 2.0F);
            }
            flapSpeed *= 0.9F;
            flapProgress += flapSpeed * 2.0F;
        }

        float flap(float tickDelta) {
            float progress = MathHelper.lerp(tickDelta, prevFlapProgress, flapProgress);
            float deviation = MathHelper.lerp(tickDelta, prevMaxWingDeviation, maxWingDeviation);
            return (MathHelper.sin(progress) + 1.0F) * deviation;
        }
    }
}