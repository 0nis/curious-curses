package nl.onis.curiouscurses.core;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import nl.onis.curiouscurses.curses.Curses;
import nl.onis.curiouscurses.network.ActionPayload;
import nl.onis.curiouscurses.utils.ErrorReporter;

/**
 * Runs every curse for every player, every tick: {@link Curse#tick} while they have it,
 * {@link Curse#tickInactive} while they don't.
 */
public final class CurseManager {

    private CurseManager() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(CurseManager::tickPlayers);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ErrorReporter.reset());
    }

    public static void tickPlayers(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            for (Curse<?> curse : Curses.ALL) {
                // A bug in one curse turns that curse off, instead of crashing the server.
                ErrorReporter.guard(curse.displayName(), server, () -> {
                    int level = curse.level(player);
                    if (level > 0) {
                        curse.tick(player, level);
                    } else {
                        curse.tickInactive(player);
                    }
                });
            }
        }
    }

    public static void handleAction(ServerPlayerEntity player, ActionPayload payload) {
        for (Curse<?> curse : Curses.ALL) {
            int level = curse.level(player);
            if (level > 0) {
                ErrorReporter.guard(curse.displayName(), player.server, () ->
                        curse.onClientAction(player, level, payload.action()));
            }
        }
    }
}
