package nl.onis.curiouscurses.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import nl.onis.curiouscurses.enchantments.EnchantmentManager;

public class ModPackets {
    public static void registerServer() {

        ServerPlayNetworking.registerGlobalReceiver(
                ActionPayload.ID,
                (payload, context) -> {

                    ServerPlayerEntity player =
                            context.player();

                    context.server().execute(() -> {

                        EnchantmentManager.handleAction(
                                player,
                                payload
                        );

                    });

                }
        );
    }

    public static void sendAction(String action) {
        ClientPlayNetworking.send(new ActionPayload(action));
    }
}
