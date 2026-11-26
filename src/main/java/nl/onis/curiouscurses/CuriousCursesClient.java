package nl.onis.curiouscurses;

import net.fabricmc.api.ClientModInitializer;
import nl.onis.curiouscurses.client.ClientInputHandler;

public class CuriousCursesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientInputHandler.register();
    }
}
