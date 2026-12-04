package nl.onis.curiouscurses.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import nl.onis.curiouscurses.CuriousCursesMod;
import nl.onis.curiouscurses.network.BrewingSettingsPayload;
import nl.onis.curiouscurses.network.ClientVersionPayload;
import nl.onis.curiouscurses.network.ServerVersionPayload;
import nl.onis.curiouscurses.network.VersionCheck;
import nl.onis.curiouscurses.potions.BrewingSettings;

public final class ClientVersionCheck {

    private ClientVersionCheck() {}

    public static void register() {
        ClientConfigurationNetworking.registerGlobalReceiver(ServerVersionPayload.ID, (payload, context) ->
                context.responseSender().sendPacket(new ClientVersionPayload(CuriousCursesMod.version()))
        );
        ClientConfigurationNetworking.registerGlobalReceiver(BrewingSettingsPayload.ID, (payload, context) ->
                BrewingSettings.useServerSettings(payload.json())
        );
        ClientConfigurationConnectionEvents.DISCONNECT.register((handler, client) ->
                BrewingSettings.forgetServerSettings()
        );
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                BrewingSettings.forgetServerSettings()
        );
    }
}