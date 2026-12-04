package nl.onis.curiouscurses.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import nl.onis.curiouscurses.network.ModPackets;

public class ClientInputHandler {

    public static void register() {

        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientErrors.guard(ClientErrors.CURSE_CONTROLS, () -> {

            if (client.player == null) {
                return;
            }

            handleMovement(client);
            handleJump(client);
            handlePunch(client);
        }));
    }

    private static void handleMovement(MinecraftClient client) {
        if (client.options.forwardKey.isPressed()) {
            ModPackets.sendAction("move_forward");
        }

        else if (client.options.backKey.isPressed()) {
            ModPackets.sendAction("move_backward");
        }

        else if (client.options.leftKey.isPressed()) {
            ModPackets.sendAction("move_left");
        }

        else if (client.options.rightKey.isPressed()) {
            ModPackets.sendAction("move_right");
        }
    }

    private static void handleJump(MinecraftClient client) {
        while (client.options.jumpKey.wasPressed()) {
            ModPackets.sendAction("jump");
        }
    }

    private static boolean wasAttackDown = false;
    private static void handlePunch(MinecraftClient client) {
        boolean attackDown = client.options.attackKey.isPressed();
        if (attackDown && !wasAttackDown) {
            ModPackets.sendAction("punch");
        }
        wasAttackDown = attackDown;
    }
}
