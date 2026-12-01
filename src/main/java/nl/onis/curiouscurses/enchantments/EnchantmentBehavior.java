package nl.onis.curiouscurses.enchantments;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public interface EnchantmentBehavior {

    /**
     * Called once when the mod loads.
     */
    default void registerEvents() {}

    /**
     * Called every tick while the player has the enchantment.
     *
     * @param player The player who has the enchantment
     * @param level The level of the enchantment
     */
    default void tick(
            ServerPlayerEntity player,
            int level
    ) {}

    /**
     * Called every tick while the player does NOT have the enchantment.
     * Use this to clean up anything {@link #tick} applied (e.g. attribute modifiers).
     *
     * @param player The player without the enchantment
     */
    default void tickInactive(
            ServerPlayerEntity player
    ) {}

    /**
     * Called when a custom client packet is received.
     *
     * @param player The player who has the enchantment
     * @param level The level of the enchantment
     * @param action The action to perform
     */
    default void onClientAction(
            ServerPlayerEntity player,
            int level,
            String action
    ) {}

    Identifier getId();
}
