package nl.onis.curiouscurses.core;

import nl.onis.curiouscurses.config.Comment;

import java.util.List;

/**
 * The settings every curse has, at the top of its section in the config file:
 * turning the enchantment and potion off, and how the potion is brewed.
 *
 * Each curse has a {@code Settings} class that extends this, with its own options below.
 * The curse registers it with the config (see {@link Curse}), so the config file and
 * the in-game config screen pick it up automatically.
 */
public abstract class CurseSettings {

    /** Added to options that only change what the player sees. Use together with {@code @ClientSide}. */
    protected static final String CLIENT_SIDE_COMMENT =
            "\nThis only changes what you see. Other players see what they picked in their own config.";
    /** Added to options with one value per level. */
    protected static final String PER_LEVEL =
            "\nOne value per level (the first is level I). The last value counts for any higher level.";
    protected static final String SCALE_COMMENT =
            "How much bigger (+) or smaller (-) you get. 0.33 = 33% bigger, -0.35 = 35% smaller." + PER_LEVEL;
    protected static final String BLOCK_REACH_COMMENT =
            "Change to how far you can reach blocks, in blocks. Normal reach is 4.5." + PER_LEVEL;
    protected static final String ENTITY_REACH_COMMENT =
            "Change to how far you can reach and hit mobs and players, in blocks. Normal reach is 3." + PER_LEVEL;

    @Comment("Set to false to remove this enchantment from the game.\n"
            + "Restart the world after changing this.")
    public boolean enchantment = true;

    @Comment("Set to false to remove this potion's brewing recipes and make it do nothing.\n"
            + "Restart the world after changing this.")
    public boolean potion = true;

    @Comment("How to brew this potion, as \"base potion + ingredient\". Add more lines for more ways to brew it.\n"
            + "Use IDs, like \"minecraft:awkward\" or \"curiouscurses:giantism\" for potions, and \"minecraft:bone_meal\" for items.\n"
            + "Redstone (longer) and glowstone (level II, if the potion has one) are added automatically.\n"
            + "Restart the world after changing this.")
    public List<String> recipes;

    /** @param defaultRecipes How the potion is brewed by default, like "minecraft:awkward + minecraft:bone_meal" */
    protected CurseSettings(String... defaultRecipes) {
        this.recipes = List.of(defaultRecipes);
    }
}
