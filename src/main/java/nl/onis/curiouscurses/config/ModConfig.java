package nl.onis.curiouscurses.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import nl.onis.curiouscurses.CuriousCursesMod;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The config file: the general options below, plus one section per curse.
 * The curse sections live in the curse classes themselves (their {@code Settings})/
 */
public final class ModConfig {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .setLenient()
            .create();

    private static final Path PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve(CuriousCursesMod.MOD_ID + ".json5");

    private static final Path OLD_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve(CuriousCursesMod.MOD_ID + ".json");

    private static final String HEADER = """
            Curious Curses config. Lines starting with // are comments.
            Only the server's config is used. In singleplayer, that's this file!
            Apply changes in-game with /curiouscurses reload (operators only).""";

    /**
     * Bump this when an option is renamed, removed or changes meaning, and add
     * a step for it in {@link #migrate}. Adding a new option doesn't need a
     * bump: missing options are filled in with their defaults automatically.
     */
    public static final int CURRENT_VERSION = 1;

    /** Every section, by name, with how to make its defaults. In the order they're written. */
    private static final Map<String, Supplier<?>> SECTIONS = new LinkedHashMap<>();

    private static ModConfig instance = new ModConfig();

    /*
     * ┌─────────────────────┐
     * │    Config Values    │
     * └─────────────────────┘
     */

    @Hidden
    @Comment("DO NOT CHANGE THIS!")
    public int configVersion = 0;

    @Comment("How long (in ticks) the effects that curses keep refreshing last. 20 ticks = 1 second.")
    public int effectDurationTicks = 40;

    /** The sections' current values, by name. Not saved by Gson itself: see {@link #save}. */
    private final transient Map<String, Object> sections = new LinkedHashMap<>();

    public static ModConfig get() {
        return instance;
    }

    /*
     * ┌────────────────┐
     * │    Sections    │
     * └────────────────┘
     */

    /**
     * Adds a section to the config, like a curse's settings. Call before the config loads.
     *
     * @param name The section's name in the file, like "curseOfTheAvian"
     * @param defaults Makes the section with its default values
     */
    public static void addSection(String name, Supplier<?> defaults) {
        SECTIONS.put(name, defaults);
    }

    /** A section's current values. Defaults if it hasn't been loaded (yet). */
    public Object section(String name) {
        return sections.computeIfAbsent(name, missing -> {
            Supplier<?> defaults = SECTIONS.get(missing);
            if (defaults == null) {
                throw new IllegalArgumentException("No config section called " + missing);
            }
            return defaults.get();
        });
    }

    /** One section, with its current and default values. */
    public record Section(String name, Object value, Object defaults) {}

    /** Every section, in the order they're written. */
    public List<Section> sections() {
        List<Section> list = new ArrayList<>();
        SECTIONS.forEach((name, defaults) -> list.add(new Section(name, section(name), defaults.get())));
        return list;
    }

    /*
     * ┌───────────────┐
     * │    Loading    │
     * └───────────────┘
     */

    /**
     * Loads the config from disk, creating it with defaults if it doesn't exist.
     * Missing options are filled in with defaults and written back.
     *
     * @return true if the file was read successfully
     */
    public static boolean load() {
        // Older versions saved the config as .json, without comments.
        boolean moving = !Files.exists(PATH) && Files.exists(OLD_PATH);
        Path readFrom = moving ? OLD_PATH : PATH;

        JsonObject json = new JsonObject();
        if (Files.exists(readFrom)) {
            try (Reader reader = Files.newBufferedReader(readFrom, StandardCharsets.UTF_8)) {
                JsonObject read = GSON.fromJson(reader, JsonObject.class);
                if (read != null) {
                    json = read;
                }
            } catch (IOException | JsonParseException e) {
                CuriousCursesMod.LOGGER.error(
                        "Failed to read config {}, keeping previous values", readFrom, e);
                return false;
            }
        }

        int version = json.has("configVersion") ? json.get("configVersion").getAsInt() : 0;
        boolean fromNewerMod = version > CURRENT_VERSION;
        if (fromNewerMod) {
            CuriousCursesMod.LOGGER.warn(
                    "Config {} is version {}, but this version of the mod only knows up to {}. "
                            + "Unknown options are ignored and the file won't be changed.",
                    PATH, version, CURRENT_VERSION);
        } else {
            migrate(json, version);
        }

        ModConfig loaded = GSON.fromJson(json, ModConfig.class);
        for (Map.Entry<String, Supplier<?>> section : SECTIONS.entrySet()) {
            JsonElement value = json.get(section.getKey());
            if (value != null && value.isJsonObject()) {
                loaded.sections.put(section.getKey(), GSON.fromJson(value, section.getValue().get().getClass()));
            }
        }
        loaded.fillMissing();
        instance = loaded;

        if (!fromNewerMod && save() && moving) {
            try {
                Files.delete(OLD_PATH);
                CuriousCursesMod.LOGGER.info("Moved config {} to {}", OLD_PATH, PATH);
            } catch (IOException e) {
                CuriousCursesMod.LOGGER.warn("Couldn't delete old config {}", OLD_PATH, e);
            }
        }
        return true;
    }

    /**
     * Upgrades an older config, one version at a time, by changing the file's contents
     * before they're read. For example, if version 2 renames an Avian option:
     * <pre>
     * if (version &lt; 2) {
     *     JsonObject avian = json.getAsJsonObject("curseOfTheAvian");
     *     if (avian != null &amp;&amp; avian.has("oldName")) {
     *         avian.add("newName", avian.remove("oldName"));
     *     }
     * }
     * </pre>
     */
    private static void migrate(JsonObject json, int version) {
        json.addProperty("configVersion", CURRENT_VERSION);
    }

    /**
     * Writes the config to disk, with a comment above each option.
     *
     * @return true if it was written successfully
     */
    public static boolean save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, CommentedJsonWriter.write(GSON, instance, HEADER), StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            CuriousCursesMod.LOGGER.error("Failed to write config {}", PATH, e);
            return false;
        }
    }

    /**
     * Fills in defaults for missing sections and options, and for ones Gson couldn't read
     * (like a typo in a choice), with a warning for those.
     */
    private void fillMissing() {
        ConfigFields.fillNulls(this, new ModConfig(), "");
        for (Section section : sections()) {
            ConfigFields.fillNulls(section.value(), section.defaults(), section.name() + ".");
        }
    }
}
