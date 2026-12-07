package nl.onis.curiouscurses.core;

/**
 * What a curse's potion looks like.
 *
 * @param name The potion's name, used for its ids ("avian", "long_avian", "strong_avian") and lang keys
 * @param color The potion and particle color, e.g. 0xD9D2C0
 * @param levelTwo Whether it has a level II version, brewed with glowstone
 */
public record PotionInfo(String name, int color, boolean levelTwo) {

    public static PotionInfo of(String name, int color) {
        return new PotionInfo(name, color, false);
    }

    public PotionInfo withLevelTwo() {
        return new PotionInfo(name, color, true);
    }
}
