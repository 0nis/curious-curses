package nl.onis.curiouscurses.enchantments;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class NightVisionHelper {

    private NightVisionHelper() {}

    private static final int DURATION = 220;

    private static final Map<UUID, Set<String>> SOURCES = new HashMap<>();

    public static void give(ServerPlayerEntity player, String source) {
        player.addStatusEffect(new StatusEffectInstance(
                StatusEffects.NIGHT_VISION, DURATION, 0, true, false, false
        ));
        SOURCES.computeIfAbsent(player.getUuid(), uuid -> new HashSet<>()).add(source);
    }

    public static void stop(ServerPlayerEntity player, String source) {
        Set<String> sources = SOURCES.get(player.getUuid());
        if (sources == null || !sources.remove(source)) {
            return;
        }
        if (!sources.isEmpty()) {
            return; // Another enchantment still gives it
        }
        SOURCES.remove(player.getUuid());

        StatusEffectInstance current = player.getStatusEffect(StatusEffects.NIGHT_VISION);
        if (current != null && current.isAmbient() && current.getDuration() <= DURATION) {
            player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }
}
