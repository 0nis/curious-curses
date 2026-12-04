package nl.onis.curiouscurses.client;

import net.minecraft.client.MinecraftClient;
import nl.onis.curiouscurses.utils.ErrorReporter;

public final class ClientErrors {

    public static final String PARROT_FORM = "The parrot form";
    public static final String MERMAID_TAIL = "The mermaid tail";
    public static final String PET_LEASH = "The Pet leash";
    public static final String MOUNT_CONTROLS = "Riding with the Curse of the Mount";
    public static final String CURSE_CONTROLS = "Curse controls";

    private ClientErrors() {}

    /**
     * Runs a part of the mod. Returns false if it's turned off or just threw an error,
     * so the caller can fall back to vanilla.
     */
    public static boolean guard(String what, Runnable action) {
        if (ErrorReporter.isTurnedOff(what)) {
            return false;
        }
        try {
            action.run();
            return true;
        } catch (RuntimeException | LinkageError error) {
            ErrorReporter.turnOff(what);
            ErrorReporter.log(what, error);
            MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(ErrorReporter.chatMessage(what));
            return false;
        }
    }

    public static boolean isTurnedOff(String what) {
        return ErrorReporter.isTurnedOff(what);
    }
}