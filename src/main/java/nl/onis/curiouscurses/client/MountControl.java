package nl.onis.curiouscurses.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.input.Input;
import net.minecraft.util.math.MathHelper;
import nl.onis.curiouscurses.network.MountInputPayload;

public final class MountControl {

    private MountControl() {}

    private static final int TIMEOUT_TICKS = 10;

    private static boolean active;
    private static float forward;
    private static float sideways;
    private static boolean jumping;
    private static float riderYaw;
    private static boolean mountCanMove;
    private static int ticksSinceUpdate;

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(MountInputPayload.ID, (payload, context) -> {
            active = payload.active();
            forward = payload.forward();
            sideways = payload.sideways();
            jumping = payload.jumping();
            riderYaw = payload.riderYaw();
            mountCanMove = payload.mountCanMove();
            ticksSinceUpdate = 0;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientErrors.guard(ClientErrors.MOUNT_CONTROLS, () -> {
            if (active && ++ticksSinceUpdate > TIMEOUT_TICKS) {
                active = false;
            }
        }));

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> active = false);
    }

    public static void apply(Input input, float mountYaw) {
        if (!active) {
            return;
        }

        float angle = (riderYaw - mountYaw) * MathHelper.RADIANS_PER_DEGREE;
        float cos = MathHelper.cos(angle);
        float sin = MathHelper.sin(angle);
        float newSideways = sideways * cos - forward * sin;
        float newForward = forward * cos + sideways * sin;

        if (mountCanMove) {
            newSideways += input.movementSideways;
            newForward += input.movementForward;
        }

        input.movementSideways = MathHelper.clamp(newSideways, -1.0F, 1.0F);
        input.movementForward = MathHelper.clamp(newForward, -1.0F, 1.0F);
        input.jumping = jumping || (mountCanMove && input.jumping);
    }

}
