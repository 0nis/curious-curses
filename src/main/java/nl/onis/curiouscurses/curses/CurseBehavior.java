package nl.onis.curiouscurses.curses;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.List;

public interface CurseBehavior {

    /**
     * The attributes this curse changes, like size or reach. They're applied
     * automatically by CurseAttributeManager, to players and mobs, and the
     * matching potion uses the same list. Leave empty if it changes none.
     */
    default List<CurseAttribute> attributes() {
        return List.of();
    }

    /**
     * Called once when the mod loads.
     */
    default void registerEvents() {}

    /**
     * Called every tick while the player has the curse.
     *
     * @param player The player who has the curse
     * @param level The level of the curse
     */
    default void tick(
            ServerPlayerEntity player,
            int level
    ) {}

    /**
     * Called every tick while the player does NOT have the curse.
     * Use this to clean up anything {@link #tick} applied (e.g. attribute modifiers).
     *
     * @param player The player without the curse
     */
    default void tickInactive(
            ServerPlayerEntity player
    ) {}

    /**
     * Called when a custom client packet is received.
     *
     * @param player The player who has the curse
     * @param level The level of the curse
     * @param action The action to perform
     */
    default void onClientAction(
            ServerPlayerEntity player,
            int level,
            String action
    ) {}

    Identifier getId();
}
