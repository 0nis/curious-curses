package nl.onis.curiouscurses.core;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import nl.onis.curiouscurses.CuriousCursesMod;
import nl.onis.curiouscurses.curses.Curses;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BrewingSettings {

    private static final Gson GSON = new Gson();

    public record PotionSettings(boolean enabled, List<String> recipes) {}

    private static volatile @Nullable Map<String, PotionSettings> fromServer;

    private BrewingSettings() {}

    /** The settings for a curse's potion, by the curse's id (e.g. "curse_of_giantism"). */
    public static PotionSettings forCurse(String curseId) {
        Map<String, PotionSettings> server = fromServer;
        if (server != null && server.containsKey(curseId)) {
            return server.get(curseId);
        }
        Curse<?> curse = Curses.byId(curseId);
        return curse == null ? new PotionSettings(true, List.of()) : ownSettings(curse);
    }

    /** This game's own settings, as text to send to players. */
    public static String toJson() {
        Map<String, PotionSettings> settings = new LinkedHashMap<>();
        for (Curse<?> curse : Curses.ALL) {
            settings.put(curse.id(), ownSettings(curse));
        }
        return GSON.toJson(settings);
    }

    private static PotionSettings ownSettings(Curse<?> curse) {
        return new PotionSettings(curse.settings().potion, curse.settings().recipes);
    }

    /** Use the server's settings, as sent by {@link #toJson()}. */
    public static void useServerSettings(String json) {
        try {
            fromServer = GSON.fromJson(json, new TypeToken<Map<String, PotionSettings>>() {}.getType());
        } catch (JsonParseException e) {
            CuriousCursesMod.LOGGER.warn("Couldn't read the server's brewing settings, using your own", e);
            fromServer = null;
        }
    }

    /** Back to this game's own settings, after leaving a server. */
    public static void forgetServerSettings() {
        fromServer = null;
    }
}