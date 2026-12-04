package nl.onis.curiouscurses.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Leashable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import nl.onis.curiouscurses.config.ModConfig;
import nl.onis.curiouscurses.curses.impl.CurseOfThePet;
import org.joml.Matrix4f;

public final class PetLeashClient {

    private PetLeashClient() {}

    private static final int SEGMENTS = 24;
    private static final float HALF_WIDTH = 0.025F;
    private static final double TAUT_DISTANCE = 6.0;

    public static void register() {
        ClientTickEvents.END_WORLD_TICK.register(world -> ClientErrors.guard(ClientErrors.PET_LEASH, () -> {
            for (PlayerEntity player : world.getPlayers()) {
                ((Leashable) player).getLeashHolder();
                CurseOfThePet.tickLeash(player);
            }
        }));
        WorldRenderEvents.AFTER_ENTITIES.register(context ->
                ClientErrors.guard(ClientErrors.PET_LEASH, () -> renderFirstPersonLeash(context)));
    }

    private static void renderFirstPersonLeash(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        VertexConsumerProvider consumers = context.consumers();
        if (player == null
                || consumers == null
                || !client.options.getPerspective().isFirstPerson()
                || !ModConfig.get().curseOfThePet.firstPersonLeash) {
            return;
        }
        Entity holder = ((Leashable) player).getLeashHolder();
        if (holder == null) {
            return;
        }

        float tickDelta = context.tickCounter().getTickDelta(false);

        float scale = player.getScale();
        Vec3d look = player.getRotationVec(tickDelta);
        Vec3d forward = new Vec3d(look.x, 0, look.z);
        forward = forward.lengthSquared() < 1.0E-4 ? Vec3d.ZERO : forward.normalize();
        Vec3d start = player.getCameraPosVec(tickDelta)
                .add(forward.multiply(0.35 * scale))
                .add(0, -0.6 * scale, 0);
        Vec3d end = holder.getLeashPos(tickDelta);

        Vec3d camera = context.camera().getPos();
        MatrixStack matrices = context.matrixStack();
        matrices.push();
        try {
            matrices.translate(start.x - camera.x, start.y - camera.y, start.z - camera.z);
            drawRope(matrices.peek().getPositionMatrix(),
                    consumers.getBuffer(RenderLayer.getLeash()),
                    context.world(), start, end.subtract(start));
        } finally {
            matrices.pop();
        }
    }

    private static void drawRope(Matrix4f matrix, VertexConsumer vertices, World world, Vec3d start, Vec3d offset) {
        double length = offset.length();
        if (length < 1.0E-3) {
            return;
        }
        double sag = 0.05 + 0.5 * MathHelper.clamp((TAUT_DISTANCE - length) / TAUT_DISTANCE, 0, 1);

        Vec3d horizontal = new Vec3d(-offset.z, 0, offset.x);
        horizontal = horizontal.lengthSquared() < 1.0E-6 ? new Vec3d(1, 0, 0) : horizontal.normalize();
        Vec3d across = offset.crossProduct(horizontal).normalize();

        drawStrip(matrix, vertices, world, start, offset, sag, horizontal.multiply(HALF_WIDTH));
        drawStrip(matrix, vertices, world, start, offset, sag, across.multiply(HALF_WIDTH));
    }

    private static void drawStrip(Matrix4f matrix, VertexConsumer vertices, World world,
                                  Vec3d start, Vec3d offset, double sag, Vec3d width) {
        for (int i = 0; i <= SEGMENTS; i++) {
            float t = (float) i / SEGMENTS;
            Vec3d point = offset.multiply(t).add(0, -4 * sag * t * (1 - t), 0);
            int light = lightAt(world, start.add(point));
            float shade = i % 2 == 0 ? 1.0F : 0.7F;
            float r = 0.5F * shade;
            float g = 0.4F * shade;
            float b = 0.3F * shade;

            if (i == 0) {
                vertex(matrix, vertices, point.subtract(width), r, g, b, light);
            }
            vertex(matrix, vertices, point.subtract(width), r, g, b, light);
            vertex(matrix, vertices, point.add(width), r, g, b, light);
            if (i == SEGMENTS) {
                vertex(matrix, vertices, point.add(width), r, g, b, light);
            }
        }
    }

    private static void vertex(Matrix4f matrix, VertexConsumer vertices, Vec3d pos,
                               float r, float g, float b, int light) {
        vertices.vertex(matrix, (float) pos.x, (float) pos.y, (float) pos.z)
                .color(r, g, b, 1.0F)
                .light(light);
    }

    private static int lightAt(World world, Vec3d pos) {
        BlockPos blockPos = BlockPos.ofFloored(pos);
        return LightmapTextureManager.pack(
                world.getLightLevel(LightType.BLOCK, blockPos),
                world.getLightLevel(LightType.SKY, blockPos)
        );
    }
}
