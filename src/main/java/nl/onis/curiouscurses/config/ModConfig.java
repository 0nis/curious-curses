package nl.onis.curiouscurses.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.SerializedName;
import net.fabricmc.loader.api.FabricLoader;
import nl.onis.curiouscurses.CuriousCursesMod;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfig {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    private static final Path PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve(CuriousCursesMod.MOD_ID + ".json");

    public static final class Toggles {
        public boolean enchantment = true;
        public boolean potion = true;
    }

    /**
     * Bump this when an option is renamed, removed or changes meaning, and add
     * a step for it in {@link #migrate()}. Adding a new option doesn't need a
     * bump: missing options are filled in with their defaults automatically.
     */
    public static final int CURRENT_VERSION = 1;

    private static ModConfig instance = new ModConfig();

    /*
     * ┌─────────────────────┐
     * │    Config Values    │
     * └─────────────────────┘
     */

    public int configVersion = 0;

    public int effectDurationTicks = 40;

    public Toggles curseOfGiantism = new Toggles();

    public Toggles curseOfDiminution = new Toggles();

    public Toggles curseOfPacifism = new Toggles();

    public Avian curseOfTheAvian = new Avian();
    public static final class Avian {
        public boolean enchantment = true;
        public boolean potion = true;
        public double flapVerticalStrength = 0.4;
        public double flapHorizontalStrength = 0.4;
        public int flapCooldownTicks = 15;
        public double hopVerticalStrength = 0.15;
        public double hopHorizontalStrength = 0.08;
        public double waterLiftVelocity = 0.2;
        public int waterWeaknessAmplifier = 1;
        public double powderSnowLiftVelocity = 0.1;
        public SneakMode sneakMode = SneakMode.PERCH;
        public boolean perchRegeneration = true;
        public int perchRegenerationAmplifier = 0;
        public boolean preventFallDamage = true;
    }
    public enum SneakMode {
        @SerializedName("perch") PERCH,
        @SerializedName("walk") WALK
    }

    public Deep curseOfTheDeep = new Deep();
    public static final class Deep {
        public boolean enchantment = true;
        public boolean potion = true;
        public int slownessAmplifier = 1;
        public int dryOutDamageIntervalTicks = 40;
        public float dryOutDamage = 1.0F;
        public boolean nightVisionUnderwater = true;
        public double tridentDamageMultiplier = 1.5;
        public double fishingLuck = 2.0;
        public boolean drownedIgnorePlayers = true;
        public boolean conduitProtection = true;
    }

    public static ModConfig get() {
        return instance;
    }

    /*
     * ┌───────────────┐
     * │    Helpers    │
     * └───────────────┘
     */

    public boolean isEnchantmentEnabled(String curse) {
        return switch (curse) {
            case "curse_of_giantism" -> curseOfGiantism.enchantment;
            case "curse_of_diminution" -> curseOfDiminution.enchantment;
            case "curse_of_the_avian" -> curseOfTheAvian.enchantment;
            case "curse_of_the_deep" -> curseOfTheDeep.enchantment;
            case "curse_of_pacifism" -> curseOfPacifism.enchantment;
            default -> true;
        };
    }

    public boolean isPotionEnabled(String curse) {
        return switch (curse) {
            case "curse_of_giantism" -> curseOfGiantism.potion;
            case "curse_of_diminution" -> curseOfDiminution.potion;
            case "curse_of_the_avian" -> curseOfTheAvian.potion;
            case "curse_of_the_deep" -> curseOfTheDeep.potion;
            case "curse_of_pacifism" -> curseOfPacifism.potion;
            default -> true;
        };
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
        ModConfig loaded = null;

        if (Files.exists(PATH)) {
            try (Reader reader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
                loaded = GSON.fromJson(reader, ModConfig.class);
            } catch (IOException | JsonParseException e) {
                CuriousCursesMod.LOGGER.error(
                        "Failed to read config {}, keeping previous values", PATH, e);
                return false;
            }
        }

        if (loaded == null) {
            loaded = new ModConfig();
        }

        if (loaded.configVersion > CURRENT_VERSION) {
            // Written by a newer version of the mod. Use what we understand, but
            // don't save, or we'd delete the options this version doesn't know.
            CuriousCursesMod.LOGGER.warn(
                    "Config {} is version {}, but this version of the mod only knows up to {}. "
                            + "Unknown options are ignored and the file won't be changed.",
                    PATH, loaded.configVersion, CURRENT_VERSION);
            loaded.fillMissing();
            instance = loaded;
            return true;
        }

        loaded.migrate();
        loaded.fillMissing();
        instance = loaded;
        save();
        return true;
    }

    /**
     * Upgrades an older config one version at a time. For example, if version 2
     * renames an option, add:
     * <pre>
     * if (configVersion &lt; 2) {
     *     // copy the old value over to the new option here
     *     configVersion = 2;
     * }
     * </pre>
     */
    private void migrate() {
        if (configVersion < 1) {
            // Version 1 introduced the version number itself; nothing to convert.
            configVersion = 1;
        }
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            CuriousCursesMod.LOGGER.error("Failed to write config {}", PATH, e);
        }
    }

    /** Gson leaves whole sections null if they're removed from the file. */
    private void fillMissing() {
        if (curseOfTheAvian == null) {
            curseOfTheAvian = new Avian();
        }
        if (curseOfTheAvian.sneakMode == null) {
            // Missing or misspelled value
            CuriousCursesMod.LOGGER.warn(
                    "Unknown curseOfTheAvian.sneakMode in config, using \"perch\" (valid: \"perch\", \"walk\")");
            curseOfTheAvian.sneakMode = SneakMode.PERCH;
        }
        if (curseOfTheDeep == null) {
            curseOfTheDeep = new Deep();
        }
    }
}
