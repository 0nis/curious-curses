package nl.onis.curiouscurses.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.ServerPlayerConfigurationTask;
import net.minecraft.text.Text;
import nl.onis.curiouscurses.CuriousCursesMod;

import java.util.function.Consumer;

/** Checks that a joining player has the same Curious Curses version as the server, before the world loads. */
public final class VersionCheck {

    private static final ServerPlayerConfigurationTask.Key KEY =
            new ServerPlayerConfigurationTask.Key(CuriousCursesMod.MOD_ID + ":version_check");

    private VersionCheck() {}

    /** Call from the main (common) initializer, so both sides know the payloads. */
    public static void register() {
        PayloadTypeRegistry.configurationS2C().register(ServerVersionPayload.ID, ServerVersionPayload.CODEC);
        PayloadTypeRegistry.configurationC2S().register(ClientVersionPayload.ID, ClientVersionPayload.CODEC);

        ServerConfigurationConnectionEvents.CONFIGURE.register((handler, server) -> {
            if (ServerConfigurationNetworking.canSend(handler, ServerVersionPayload.ID)) {
                handler.addTask(new Task());
            } else {
                handler.disconnect(Text.literal("This server needs the Curious Curses mod (version "
                        + modVersion() + ") to join.\nYou can find it on Modrinth and CurseForge."));
            }
        });

        ServerConfigurationNetworking.registerGlobalReceiver(ClientVersionPayload.ID, (payload, context) -> {
            String serverVersion = modVersion();
            context.server().execute(() -> {
                if (serverVersion.equals(payload.version())) {
                    context.networkHandler().completeTask(KEY);
                } else {
                    context.networkHandler().disconnect(Text.literal("This server uses Curious Curses "
                            + serverVersion + ", but you have " + payload.version()
                            + ".\nInstall the same version to join."));
                }
            });
        });
    }

    /** This game's Curious Curses version, like "1.0.0". */
    public static String modVersion() {
        return FabricLoader.getInstance().getModContainer(CuriousCursesMod.MOD_ID)
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }

    /** Sends the server's version and waits for the player's game to answer. */
    private static final class Task implements ServerPlayerConfigurationTask {
        @Override
        public void sendPacket(Consumer<Packet<?>> sender) {
            sender.accept(ServerConfigurationNetworking.createS2CPacket(new ServerVersionPayload(modVersion())));
        }

        @Override
        public Key getKey() {
            return KEY;
        }
    }

}