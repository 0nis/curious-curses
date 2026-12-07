package nl.onis.curiouscurses.core;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import nl.onis.curiouscurses.curses.Curses;
import nl.onis.curiouscurses.utils.AttributeHelper;

import java.util.List;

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
        for (Curse<?> curse : Curses.ALL) {
            List<CurseAttribute> attributes = curse.attributes();
            if (attributes.isEmpty()) {
                continue;
            }
            // Only armor here: potions handle their own attributes (see CurseEffect).
            int level = curse.enchantmentLevel(entity);
            for (CurseAttribute attribute : attributes) {
                if (level > 0) {
                    AttributeHelper.set(entity, attribute.attribute(), attribute.id(curse.id()),
                            attribute.value(level), attribute.operation());
                } else {
                    AttributeHelper.remove(entity, attribute.attribute(), attribute.id(curse.id()));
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
