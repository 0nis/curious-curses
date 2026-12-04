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
import java.util.List;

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

    private static final String CLIENT_SIDE_COMMENT =
            "\nThis only changes what you see. Other players see what they picked in their own config.";
    private static final String ENCHANTMENT_COMMENT =
            "Set to false to remove this enchantment from the game.\n"
                    + "Restart the world after changing this.";
    private static final String POTION_COMMENT =
            "Set to false to remove this potion's brewing recipes and make it do nothing.\n"
                    + "Restart the world after changing this.";
    private static final String RECIPES_COMMENT =
            "How to brew this potion, as \"base potion + ingredient\". Add more lines for more ways to brew it.\n"
                    + "Use IDs, like \"minecraft:awkward\" or \"curiouscurses:giantism\" for potions, and \"minecraft:bone_meal\" for items.\n"
                    + "Redstone (longer) and glowstone (level II, if the potion has one) are added automatically.\n"
                    + "Restart the world after changing this.";
    private static final String PER_LEVEL =
            "\nOne value per level (the first is level I). The last value counts for any higher level.";
    private static final String SCALE_COMMENT =
            "How much bigger (+) or smaller (-) you get. 0.33 = 33% bigger, -0.35 = 35% smaller." + PER_LEVEL;
    private static final String BLOCK_REACH_COMMENT =
            "Change to how far you can reach blocks, in blocks. Normal reach is 4.5." + PER_LEVEL;
    private static final String ENTITY_REACH_COMMENT =
            "Change to how far you can reach and hit mobs and players, in blocks. Normal reach is 3." + PER_LEVEL;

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

    @Hidden
    @Comment("DO NOT CHANGE THIS!")
    public int configVersion = 0;

    @Comment("How long (in ticks) the effects that curses keep refreshing last. 20 ticks = 1 second.")
    public int effectDurationTicks = 40;

    public Allure curseOfAllure = new Allure();
    public static final class Allure {
        @Comment(ENCHANTMENT_COMMENT)
        public boolean enchantment = true;
        @Comment(POTION_COMMENT)
        public boolean potion = true;
        @Comment(RECIPES_COMMENT)
        public List<String> recipes = List.of("minecraft:awkward + minecraft:honey_bottle");
        @Comment("How far away (in blocks) mobs notice you and come over.")
        public double range = 16;
        @Comment("How fast mobs walk to you. 1.0 = their normal walking speed.")
        public double speed = 1.0;
        @Comment("How close (in blocks) mobs come before they stop and stare at you.")
        public double stopDistance = 2.5;
    }

    public Avian curseOfTheAvian = new Avian();
    public static final class Avian {
        @Comment(ENCHANTMENT_COMMENT)
        public boolean enchantment = true;
        @Comment(POTION_COMMENT)
        public boolean potion = true;
        @Comment(RECIPES_COMMENT)
        public List<String> recipes = List.of("minecraft:awkward + minecraft:feather");
        @Comment("Whether you turn into a parrot. Everyone sees it, also with the potion.")
        public boolean parrotForm = true;
        @ClientSide
        @Comment("Whether parrot players are made from their own skin. If false, they're normal parrots in a random color."
                + CLIENT_SIDE_COMMENT)
        public boolean parrotSkin = true;
        @ClientSide
        @Comment("What the faces of parrot players look like. Only used when parrotSkin is true.\n"
                + "\"parrot\": parrot eyes and a beak. \"skin\": the player's own face, stretched to fit."
                + CLIENT_SIDE_COMMENT)
        public ParrotFace parrotFace = ParrotFace.PARROT;
        @Comment(SCALE_COMMENT)
        public List<Double> scale = List.of(-0.6);
        @Comment(BLOCK_REACH_COMMENT)
        public List<Double> blockReach = List.of(-1.5);
        @Comment(ENTITY_REACH_COMMENT)
        public List<Double> entityReach = List.of(-0.75);
        @Comment("Change to your max health. 2 = one heart. Normal health is 20." + PER_LEVEL)
        public List<Double> maxHealth = List.of(-8.0);
        @Comment("Change to gravity, which makes you fall more slowly. Normal gravity is 0.08." + PER_LEVEL)
        public List<Double> gravity = List.of(-0.03);
        @Comment("Change to walking speed. -0.5 = half as fast." + PER_LEVEL)
        public List<Double> movementSpeed = List.of(-0.5);
        @Comment("Change to how high you can step up without jumping. Normal is 0.6 blocks." + PER_LEVEL)
        public List<Double> stepHeight = List.of(-0.1);
        @Comment("How strongly flapping (jumping in mid-air) pushes you up.")
        public double flapVerticalStrength = 0.4;
        @Comment("How strongly flapping pushes you in the direction you're looking.")
        public double flapHorizontalStrength = 0.4;
        @Comment("Minimum ticks between flaps. 20 ticks = 1 second.")
        public int flapCooldownTicks = 15;
        @Comment("How high you hop when walking on the ground.")
        public double hopVerticalStrength = 0.15;
        @Comment("How far you hop when walking on the ground.")
        public double hopHorizontalStrength = 0.08;
        @Comment("How strongly water pushes you up to the surface.")
        public double waterLiftVelocity = 0.2;
        @Comment("Level of the Weakness you get in water. 0 = Weakness I.")
        public int waterWeaknessAmplifier = 1;
        @Comment("How strongly powder snow pushes you up.")
        public double powderSnowLiftVelocity = 0.1;
        @Comment("What sneaking on the ground does.\n"
                + "\"perch\": stand completely still and heal. \"walk\": normal slow sneaking, without hopping.")
        public SneakMode sneakMode = SneakMode.PERCH;
        @Comment("Whether perching gives Regeneration. Only used when sneakMode is \"perch\".")
        public boolean perchRegeneration = true;
        @Comment("Level of the Regeneration from perching. 0 = Regeneration I.")
        public int perchRegenerationAmplifier = 0;
        @Comment("Whether you take no fall damage.")
        public boolean preventFallDamage = true;
    }
    public enum SneakMode {
        @SerializedName("perch") PERCH,
        @SerializedName("walk") WALK
    }
    public enum ParrotFace {
        @SerializedName("parrot") PARROT,
        @SerializedName("skin") SKIN
    }

    public Deep curseOfTheDeep = new Deep();
    public static final class Deep {
        @Comment(ENCHANTMENT_COMMENT)
        public boolean enchantment = true;
        @Comment(POTION_COMMENT)
        public boolean potion = true;
        @Comment(RECIPES_COMMENT)
        public List<String> recipes = List.of("minecraft:awkward + minecraft:nautilus_shell");
        @Comment("Whether you get a mermaid tail instead of legs. Everyone sees it, also with the potion.")
        public boolean tail = true;
        @Comment("The tail's color, as a hex code like \"#2A9D8F\".")
        public String tailColor = "#2A9D8F";
        @ClientSide
        @Comment("Whether players with a tail swim with a mermaid animation: arms forward, body moving with the tail."
                + CLIENT_SIDE_COMMENT)
        public boolean swimAnimation = true;
        @Comment("Level of the Slowness you get on land. 0 = Slowness I.")
        public int slownessAmplifier = 1;
        @Comment("Ticks between drying-out damage once you've run out of breath on land. 20 ticks = 1 second.\n"
                + "Your breath lasts 15 seconds on land, and refills in water or rain. 0 turns the damage off.")
        public int dryOutDamageIntervalTicks = 40;
        @Comment("Damage from each round of drying out. 1.0 = half a heart.")
        public float dryOutDamage = 1.0F;
        @Comment("Whether you get Night Vision underwater.")
        public boolean nightVisionUnderwater = true;
        @Comment("Trident damage multiplier while you're in water. 1.0 = no bonus.")
        public double tridentDamageMultiplier = 1.5;
        @Comment("Extra luck, like a built-in Luck of the Sea (1 per level). 0 turns it off.")
        public double fishingLuck = 2.0;
        @Comment("Whether drowned leave you alone, unless you attack them.")
        public boolean drownedIgnorePlayers = true;
        @Comment("Whether an active conduit stops you drying out on land within its range.")
        public boolean conduitProtection = true;
    }

    public Diminution curseOfDiminution = new Diminution();
    public static final class Diminution {
        @Comment(ENCHANTMENT_COMMENT)
        public boolean enchantment = true;
        @Comment(POTION_COMMENT)
        public boolean potion = true;
        @Comment(RECIPES_COMMENT)
        public List<String> recipes = List.of("curiouscurses:giantism + minecraft:fermented_spider_eye");
        @Comment(SCALE_COMMENT)
        public List<Double> scale = List.of(-0.35, -0.45);
        @Comment(BLOCK_REACH_COMMENT)
        public List<Double> blockReach = List.of(-1.0, -1.5);
        @Comment(ENTITY_REACH_COMMENT)
        public List<Double> entityReach = List.of(-0.5, -0.75);
    }

    public Giantism curseOfGiantism = new Giantism();
    public static final class Giantism {
        @Comment(ENCHANTMENT_COMMENT)
        public boolean enchantment = true;
        @Comment(POTION_COMMENT)
        public boolean potion = true;
        @Comment(RECIPES_COMMENT)
        public List<String> recipes = List.of("minecraft:awkward + minecraft:bone_meal");
        @Comment(SCALE_COMMENT)
        public List<Double> scale = List.of(0.33, 0.66);
        @Comment(BLOCK_REACH_COMMENT)
        public List<Double> blockReach = List.of(1.5, 3.0);
        @Comment(ENTITY_REACH_COMMENT)
        public List<Double> entityReach = List.of(1.0, 2.0);
    }

    public Mount curseOfTheMount = new Mount();
    public static final class Mount {
        @Comment(ENCHANTMENT_COMMENT)
        public boolean enchantment = true;
        @Comment(POTION_COMMENT)
        public boolean potion = true;
        @Comment(RECIPES_COMMENT)
        public List<String> recipes = List.of("minecraft:awkward + minecraft:hay_block");
        @Comment("Whether your rider steers you with their movement keys. If false, they just sit on you.")
        public boolean riderCanSteer = true;
        @Comment("Whether you can still move yourself while your rider steers. Your keys and theirs are added together,\n"
                + "so you can fight over where to go. If false, only the rider decides.")
        public boolean mountCanMove = false;
        @Comment("What you press to throw your rider off: \"sneak\", \"jump\", \"punch\" (attack), or \"none\".\n"
                + "Riders can always get off by sneaking themselves.")
        public ThrowOffMode throwOffWith = ThrowOffMode.SNEAK;
        @Comment("How high a thrown-off rider is launched. 0 = they just drop off.")
        public double throwOffStrength = 0.5;
    }
    public enum ThrowOffMode {
        @SerializedName("sneak") SNEAK,
        @SerializedName("jump") JUMP,
        @SerializedName("punch") PUNCH,
        @SerializedName("none") NONE
    }

    public Pacifism curseOfPacifism = new Pacifism();
    public static final class Pacifism {
        @Comment(ENCHANTMENT_COMMENT)
        public boolean enchantment = true;
        @Comment(POTION_COMMENT)
        public boolean potion = true;
        @Comment(RECIPES_COMMENT)
        public List<String> recipes = List.of("minecraft:awkward + minecraft:poppy");
    }

    public Pet curseOfThePet = new Pet();
    public static final class Pet {
        @Comment(ENCHANTMENT_COMMENT)
        public boolean enchantment = true;
        @Comment(POTION_COMMENT)
        public boolean potion = true;
        @Comment(RECIPES_COMMENT)
        public List<String> recipes = List.of("minecraft:awkward + minecraft:lead");
        @ClientSide
        @Comment("Whether you see your own leash in first person, coming up from below your view."
                + CLIENT_SIDE_COMMENT)
        public boolean firstPersonLeash = true;
    }

    public Stench curseOfTheStench = new Stench();
    public static final class Stench {
        @Comment(ENCHANTMENT_COMMENT)
        public boolean enchantment = true;
        @Comment(POTION_COMMENT)
        public boolean potion = true;
        @Comment(RECIPES_COMMENT)
        public List<String> recipes = List.of("minecraft:awkward + minecraft:rotten_flesh");
        @Comment("How far away (in blocks) mobs smell you and run.")
        public double range = 10;
        @Comment("How fast mobs run away. 1.0 = their normal walking speed.")
        public double fleeSpeed = 1.3;
        @Comment("Whether hostile mobs also flee (and won't attack you).")
        public boolean hostileMobsFlee = false;
    }

    public static ModConfig get() {
        return instance;
    }

    /*
     * ┌───────────────┐
     * │    Helpers    │
     * └───────────────┘
     */

    public boolean isEnchantmentEnabled(String curseId) {
        return switch (curseId) {
            case "curse_of_allure" -> curseOfAllure.enchantment;
            case "curse_of_the_avian" -> curseOfTheAvian.enchantment;
            case "curse_of_the_deep" -> curseOfTheDeep.enchantment;
            case "curse_of_diminution" -> curseOfDiminution.enchantment;
            case "curse_of_giantism" -> curseOfGiantism.enchantment;
            case "curse_of_the_mount" -> curseOfTheMount.enchantment;
            case "curse_of_pacifism" -> curseOfPacifism.enchantment;
            case "curse_of_the_pet" -> curseOfThePet.enchantment;
            case "curse_of_the_stench" -> curseOfTheStench.enchantment;
            default -> true;
        };
    }

    public boolean isPotionEnabled(String curseId) {
        return switch (curseId) {
            case "curse_of_allure" -> curseOfAllure.potion;
            case "curse_of_the_avian" -> curseOfTheAvian.potion;
            case "curse_of_the_deep" -> curseOfTheDeep.potion;
            case "curse_of_diminution" -> curseOfDiminution.potion;
            case "curse_of_giantism" -> curseOfGiantism.potion;
            case "curse_of_the_mount" -> curseOfTheMount.potion;
            case "curse_of_pacifism" -> curseOfPacifism.potion;
            case "curse_of_the_pet" -> curseOfThePet.potion;
            case "curse_of_the_stench" -> curseOfTheStench.potion;
            default -> true;
        };
    }

    public List<String> potionRecipes(String curseId) {
        return switch (curseId) {
            case "curse_of_allure" -> curseOfAllure.recipes;
            case "curse_of_the_avian" -> curseOfTheAvian.recipes;
            case "curse_of_the_deep" -> curseOfTheDeep.recipes;
            case "curse_of_diminution" -> curseOfDiminution.recipes;
            case "curse_of_giantism" -> curseOfGiantism.recipes;
            case "curse_of_the_mount" -> curseOfTheMount.recipes;
            case "curse_of_pacifism" -> curseOfPacifism.recipes;
            case "curse_of_the_pet" -> curseOfThePet.recipes;
            case "curse_of_the_stench" -> curseOfTheStench.recipes;
            default -> List.of();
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

        // Older versions saved the config as .json, without comments.
        boolean moving = !Files.exists(PATH) && Files.exists(OLD_PATH);
        Path readFrom = moving ? OLD_PATH : PATH;

        if (Files.exists(readFrom)) {
            try (Reader reader = Files.newBufferedReader(readFrom, StandardCharsets.UTF_8)) {
                loaded = GSON.fromJson(reader, ModConfig.class);
            } catch (IOException | JsonParseException e) {
                CuriousCursesMod.LOGGER.error(
                        "Failed to read config {}, keeping previous values", readFrom, e);
                return false;
            }
        }

        if (loaded == null) {
            loaded = new ModConfig();
        }

        if (loaded.configVersion > CURRENT_VERSION) {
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
        if (save() && moving) {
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
            configVersion = 1;
        }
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

    /** Gson leaves whole sections null if they're removed from the file. */
    private void fillMissing() {
        if (curseOfAllure == null) curseOfAllure = new Allure();

        if (curseOfTheAvian == null) curseOfTheAvian = new Avian();
        if (curseOfTheAvian.sneakMode == null) {
            CuriousCursesMod.LOGGER.warn(
                    "Unknown curseOfTheAvian.sneakMode in config, using \"perch\" (valid: \"perch\", \"walk\")");
            curseOfTheAvian.sneakMode = SneakMode.PERCH;
        }
        if (curseOfTheAvian.parrotFace == null) {
            CuriousCursesMod.LOGGER.warn(
                    "Unknown curseOfTheAvian.parrotFace in config, using \"parrot\" (valid: \"parrot\", \"skin\")");
            curseOfTheAvian.parrotFace = ParrotFace.PARROT;
        }

        if (curseOfTheDeep == null) curseOfTheDeep = new Deep();

        if (curseOfDiminution == null) curseOfDiminution = new Diminution();

        if (curseOfGiantism == null) curseOfGiantism = new Giantism();

        if (curseOfTheMount == null) curseOfTheMount = new Mount();
        if (curseOfTheMount.throwOffWith == null) {
            CuriousCursesMod.LOGGER.warn(
                    "Unknown curseOfTheMount.throwOffWith in config, using \"sneak\" (valid: \"sneak\", \"jump\", \"punch\", \"none\")");
            curseOfTheMount.throwOffWith = ThrowOffMode.SNEAK;
        }

        if (curseOfPacifism == null) curseOfPacifism = new Pacifism();

        if (curseOfThePet == null) curseOfThePet = new Pet();

        if (curseOfTheStench == null) curseOfTheStench = new Stench();

        ConfigFields.fillNulls(this, new ModConfig());
    }
}
