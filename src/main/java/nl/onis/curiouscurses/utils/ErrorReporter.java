package nl.onis.curiouscurses.utils;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import nl.onis.curiouscurses.CuriousCursesMod;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class ErrorReporter {

    public static final String ISSUES_URL = "https://github.com/0nis/curious-curses/issues";
    private static final String PACKAGE = "nl.onis.curiouscurses.";
    private static final String MIXIN_PREFIX = "curiouscurses$";

    private static final Set<String> TURNED_OFF = ConcurrentHashMap.newKeySet();

    private ErrorReporter() {}

    /**
     * Runs part of the mod on the server. If it throws, it's reported and turned off until the world restarts.
     *
     * @param what What's running, for the messages, like "Curse of the Avian"
     */
    public static void guard(String what, MinecraftServer server, Runnable action) {
        if (TURNED_OFF.contains(what)) {
            return;
        }
        try {
            action.run();
        } catch (RuntimeException | LinkageError error) {
            TURNED_OFF.add(what);
            log(what, error);
            tellOperators(server, what);
        }
    }

    /** Whether this part was turned off after an error. */
    public static boolean isTurnedOff(String what) {
        return TURNED_OFF.contains(what);
    }

    /** Turns a part off after an error. For code that handles the error itself. */
    public static void turnOff(String what) {
        TURNED_OFF.add(what);
    }

    /** Turns everything back on, when the world stops. */
    public static void reset() {
        TURNED_OFF.clear();
    }

    public static void log(String what, Throwable error) {
        CuriousCursesMod.LOGGER.error(
                "{} ran into an error and is turned off until the world restarts. "
                        + "This is a bug in Curious Curses {}, please report it at {}",
                what, CuriousCursesMod.version(), ISSUES_URL, error);
    }

    /** The chat message about an error, with a link to the issue tracker. */
    public static Text chatMessage(String what) {
        MutableText link = Text.literal(ISSUES_URL).styled(style -> style
                .withColor(Formatting.AQUA)
                .withUnderline(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, ISSUES_URL)));
        return Text.literal("[Curious Curses] ").formatted(Formatting.RED)
                .append(Text.literal(what + " ran into an error and is turned off until the world restarts. "
                        + "The log has the details. Please report it: ").formatted(Formatting.WHITE))
                .append(link);
    }

    private static void tellOperators(MinecraftServer server, String what) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (server.getPlayerManager().isOperator(player.getGameProfile()) || server.isHost(player.getGameProfile())) {
                player.sendMessage(chatMessage(what), false);
            }
        }
    }

    /** Whether Curious Curses code is anywhere in this error's stack, including its causes. */
    public static boolean involvesMod(@Nullable Throwable error) {
        Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        return involvesMod(error, seen);
    }

    private static boolean involvesMod(@Nullable Throwable error, Set<Throwable> seen) {
        if (error == null || !seen.add(error)) {
            return false;
        }
        for (StackTraceElement frame : error.getStackTrace()) {
            if (frame.getClassName().startsWith(PACKAGE) || frame.getMethodName().contains(MIXIN_PREFIX)) {
                return true;
            }
        }
        for (Throwable suppressed : error.getSuppressed()) {
            if (involvesMod(suppressed, seen)) {
                return true;
            }
        }
        return involvesMod(error.getCause(), seen);
    }
}