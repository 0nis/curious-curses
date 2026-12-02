package nl.onis.curiouscurses.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.entity.Leashable;
import net.minecraft.entity.player.PlayerEntity;
import nl.onis.curiouscurses.curses.impl.CurseOfThePet;

public final class PetLeashClient {

    private PetLeashClient() {}

    public static void register() {
        ClientTickEvents.END_WORLD_TICK.register(world -> {
            for (PlayerEntity player : world.getPlayers()) {
                ((Leashable) player).getLeashHolder();
                CurseOfThePet.tickLeash(player);
            }
        });
    }

}
