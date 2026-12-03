package nl.onis.curiouscurses.curses.impl;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Leashable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityAttachS2CPacket;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import nl.onis.curiouscurses.curses.CurseBehavior;
import nl.onis.curiouscurses.curses.CurseRegistry;
import nl.onis.curiouscurses.holders.PetHolder;
import nl.onis.curiouscurses.potions.CursePotionRegistry;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CurseOfThePet implements CurseBehavior {

    private final Map<UUID, Integer> knownHolders = new HashMap<>();

    public static boolean hasCurse(LivingEntity entity) {
        if (entity.hasStatusEffect(CursePotionRegistry.PET.effect())) {
            return true;
        }
        return entity.getWorld()
                .getRegistryManager()
                .get(RegistryKeys.ENCHANTMENT)
                .getEntry(CurseRegistry.CURSE_OF_THE_PET)
                .map(entry -> EnchantmentHelper.getEquipmentLevel(entry, entity) > 0)
                .orElse(false);
    }

    @Override
    public void registerEvents() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> dropLeash(entity));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> dropLeash(handler.getPlayer()));
    }

    @Override
    public void tick(ServerPlayerEntity pet, int level) {
        ((PetHolder) pet).curiouscurses$setCanBeLeashed(true);
        tickLeash(pet);
        syncOwnView(pet);
    }

    @Override
    public void tickInactive(ServerPlayerEntity player) {
        ((PetHolder) player).curiouscurses$setCanBeLeashed(false);
        if (((Leashable) player).isLeashed()) {
            ((Leashable) player).detachLeash(true, true);
        }
        if (knownHolders.containsKey(player.getUuid())) {
            syncOwnView(player);
        }
    }

    @Override
    public Identifier getId() {
        return Identifier.of("curiouscurses", "curse_of_the_pet");
    }

    public static void tickLeash(PlayerEntity player) {
        if (((Leashable) player).getLeashData() != null) {
            tickLeashable((Entity & Leashable) player);
        }
    }

    private static final double SLACK = 6.0;
    private static final double PULL_STRENGTH = 0.08;
    private static final double MAX_PULL = 0.2;
    private static final double AIR_FACTOR = 0.3;

    public static void pull(PlayerEntity pet, Entity holder, float distance) {
        double stretch = distance - SLACK;
        if (stretch <= 0) {
            return;
        }
        Vec3d direction = holder.getPos().subtract(pet.getPos()).normalize();
        double strength = Math.min(stretch * PULL_STRENGTH, MAX_PULL);
        if (!pet.isOnGround()) {
            strength *= AIR_FACTOR;
        }
        pet.setVelocity(pet.getVelocity().add(
                direction.x * strength,
                Math.max(0, direction.y) * strength * 0.5,
                direction.z * strength
        ));
    }

    private static <E extends Entity & Leashable> void tickLeashable(E entity) {
        Leashable.tickLeash(entity);
    }

    private static void dropLeash(Entity entity) {
        if (entity instanceof PlayerEntity player && ((Leashable) player).isLeashed()) {
            ((Leashable) player).detachLeash(true, true);
        }
    }

    private void syncOwnView(ServerPlayerEntity pet) {
        Entity holder = ((Leashable) pet).getLeashHolder();
        int holderId = holder == null ? 0 : holder.getId();
        Integer known = knownHolders.get(pet.getUuid());
        if (known != null && known == holderId) {
            return;
        }
        pet.networkHandler.sendPacket(new EntityAttachS2CPacket(pet, holder));
        if (holder == null) {
            knownHolders.remove(pet.getUuid());
        } else {
            knownHolders.put(pet.getUuid(), holderId);
        }
    }

}
