package nl.onis.curiouscurses.config;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import nl.onis.curiouscurses.CuriousCursesMod;
import nl.onis.curiouscurses.curses.CurseAttributeManager;

/** Registers {@code /curiouscurses reload} for operators */
public final class ConfigCommand {

    private ConfigCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(
                        CommandManager.literal(CuriousCursesMod.MOD_ID)
                                .requires(source -> source.hasPermissionLevel(2))
                                .then(CommandManager.literal("reload")
                                        .executes(context -> {
                                            if (ModConfig.load()) {
                                                CurseAttributeManager.updateAll(context.getSource().getServer());
                                                context.getSource().sendFeedback(
                                                        () -> Text.literal("Curious Curses config reloaded."),
                                                        true
                                                );
                                                return 1;
                                            }
                                            context.getSource().sendError(
                                                    Text.literal("Failed to reload config, check the server log.")
                                            );
                                            return 0;
                                        })
                                )
                )
        );
    }
}
