package nl.onis.curiouscurses.curses;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import nl.onis.curiouscurses.utils.AttributeHelper;

import java.util.List;
import java.util.Map;

public final class CurseAttributeManager {

    private CurseAttributeManager() {}

    /** Called once from the mod initializer. */
    public static void register() {
        ServerEntityEvents.EQUIPMENT_CHANGE.register((entity, slot, previous, current) -> update(entity));
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof LivingEntity living) {
                update(living);
            }
        });
    }

    /** Sets or removes every curse attribute on this entity, based on what it's wearing now. */
    public static void update(LivingEntity entity) {
        if (entity.getWorld().isClient()) {
            return;
        }
        Registry<Enchantment> registry = entity.getWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT);

        for (Map.Entry<RegistryKey<Enchantment>, CurseBehavior> entry : CurseRegistry.behaviors().entrySet()) {
            List<CurseAttribute> attributes = entry.getValue().attributes();
            if (attributes.isEmpty()) {
                continue;
            }

            // 0 if the enchantment is turned off in the config (it doesn't exist then).
            int level = registry.getEntry(entry.getKey())
                    .map(enchantment -> EnchantmentHelper.getEquipmentLevel(enchantment, entity))
                    .orElse(0);
            String curseId = entry.getKey().getValue().getPath();

            for (CurseAttribute attribute : attributes) {
                if (level > 0) {
                    AttributeHelper.set(entity, attribute.attribute(), attribute.id(curseId),
                            attribute.value(level), attribute.operation());
                } else {
                    AttributeHelper.remove(entity, attribute.attribute(), attribute.id(curseId));
                }
            }
        }
    }

    /** Updates every loaded entity in every world. Used after reloading the config. */
    public static void updateAll(MinecraftServer server) {
        for (ServerWorld world : server.getWorlds()) {
            for (Entity entity : world.iterateEntities()) {
                if (entity instanceof LivingEntity living) {
                    update(living);
                }
            }
        }
    }
}
