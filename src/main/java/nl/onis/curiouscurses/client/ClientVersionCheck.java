package nl.onis.curiouscurses.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import nl.onis.curiouscurses.network.ClientVersionPayload;
import nl.onis.curiouscurses.network.ServerVersionPayload;
import nl.onis.curiouscurses.network.VersionCheck;

public final class ClientVersionCheck {

    private ClientVersionCheck() {}

    public static void register() {
        ClientConfigurationNetworking.registerGlobalReceiver(ServerVersionPayload.ID, (payload, context) ->
                context.responseSender().sendPacket(new ClientVersionPayload(VersionCheck.modVersion()))
        );
    }

}