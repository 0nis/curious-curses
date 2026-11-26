package nl.onis.curiouscurses;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import nl.onis.curiouscurses.config.ConfigCommand;
import nl.onis.curiouscurses.config.ModConfig;
import nl.onis.curiouscurses.network.ActionPayload;
import nl.onis.curiouscurses.network.ModPackets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CuriousCursesMod implements ModInitializer {

    public static final String MOD_ID = "curiouscurses";

    public static final Logger LOGGER =
            LoggerFactory.getLogger("curiouscurses");

    @Override
    public void onInitialize() {
        LOGGER.info("Loading Curious Curses...");

        ModConfig.load();
        ConfigCommand.register();

        PayloadTypeRegistry.playC2S().register(
                ActionPayload.ID,
                ActionPayload.CODEC
        );

        ModPackets.registerServer();

        ServerTickEvents.END_SERVER_TICK.register(EnchantmentManager::tickPlayers);

        LOGGER.info("Curious Curses loaded.");
    }
}
