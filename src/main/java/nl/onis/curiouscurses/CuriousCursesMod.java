package nl.onis.curiouscurses;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import nl.onis.curiouscurses.config.ConfigCommand;
import nl.onis.curiouscurses.config.CurseEnabledCondition;
import nl.onis.curiouscurses.config.ModConfig;
import nl.onis.curiouscurses.curses.CurseAttributeManager;
import nl.onis.curiouscurses.curses.CurseManager;
import nl.onis.curiouscurses.curses.CurseRegistry;
import nl.onis.curiouscurses.network.ActionPayload;
import nl.onis.curiouscurses.network.ModPackets;
import nl.onis.curiouscurses.network.VersionCheck;
import nl.onis.curiouscurses.potions.CursePotionRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CuriousCursesMod implements ModInitializer {

    public static final String MOD_ID = "curiouscurses";

    public static final Logger LOGGER =
            LoggerFactory.getLogger("Curious Curses");

    public static String version() {
        return FabricLoader.getInstance().getModContainer(MOD_ID)
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }

    @Override
    public void onInitialize() {
        LOGGER.info("Loading Curious Curses...");

        ModConfig.load();
        ConfigCommand.register();

        CursePotionRegistry.init();
        CurseEnabledCondition.register();

        PayloadTypeRegistry.playC2S().register(
                ActionPayload.ID,
                ActionPayload.CODEC
        );

        ModPackets.registerServer();
        VersionCheck.register();

        CurseManager.register();
        CurseAttributeManager.register();
        CurseRegistry.registerEvents();

        LOGGER.info("Curious Curses loaded.");
    }
}
