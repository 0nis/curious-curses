package nl.onis.curiouscurses;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import nl.onis.curiouscurses.enchantments.EnchantmentBehavior;
import nl.onis.curiouscurses.network.ActionPayload;

import java.util.ArrayList;
import java.util.List;

public final class EnchantmentManager {

    private EnchantmentManager() {}

    private record LoadedBehavior(
            RegistryEntry<Enchantment> enchantment,
            EnchantmentBehavior behavior
    ) {}

    private static final List<LoadedBehavior> LOADED = new ArrayList<>();

    private static boolean initialized = false;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(EnchantmentManager::tickPlayers);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            LOADED.clear();
            initialized = false;
        });
    }

    public static void tickPlayers(MinecraftServer server) {
        if (!initialized) {
            initialize(server);
        }

        for (ServerPlayerEntity player :
                server.getPlayerManager().getPlayerList()) {

            for (LoadedBehavior loaded : LOADED) {

                int level = EnchantmentHelper.getEquipmentLevel(
                        loaded.enchantment(),
                        player
                );

                if (level > 0) {
                    loaded.behavior().tick(player, level);
                } else {
                    loaded.behavior().tickInactive(player);
                }
            }
        }
    }

    public static void handleAction(
            ServerPlayerEntity player,
            ActionPayload payload
    ) {
        for (LoadedBehavior loaded : LOADED) {
            int level = EnchantmentHelper.getEquipmentLevel(
                    loaded.enchantment(),
                    player
            );
            if (level <= 0) {
                continue;
            }

            loaded.behavior().onClientAction(
                    player,
                    level,
                    payload.action()
            );
        }
    }

    private static void initialize(MinecraftServer server) {
        Registry<Enchantment> registry =
                server.getRegistryManager().get(RegistryKeys.ENCHANTMENT);

        LOADED.clear();

        for (var entry : EnchantmentRegistry.behaviors().entrySet()) {
            registry.getEntry(entry.getKey()).ifPresent(enchantment ->
                    LOADED.add(
                            new LoadedBehavior(
                                    enchantment,
                                    entry.getValue()
                            )
                    )
            );
        }

        initialized = true;
    }

}
