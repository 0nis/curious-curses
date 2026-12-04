package nl.onis.curiouscurses;

import net.fabricmc.api.ClientModInitializer;
import nl.onis.curiouscurses.client.ClientInputHandler;
import nl.onis.curiouscurses.client.ClientVersionCheck;
import nl.onis.curiouscurses.client.MountControl;
import nl.onis.curiouscurses.client.PetLeashClient;
import nl.onis.curiouscurses.client.render.parrot.ParrotForm;
import nl.onis.curiouscurses.client.render.tail.TailRendering;

public class CuriousCursesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientVersionCheck.register();
        ClientInputHandler.register();
        TailRendering.register();
        MountControl.register();
        PetLeashClient.register();
        ParrotForm.register();
    }
}
