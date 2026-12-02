package nl.onis.curiouscurses.curses.impl;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityPassengersSetS2CPacket;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.config.ModConfig;
import nl.onis.curiouscurses.curses.CurseBehavior;
import nl.onis.curiouscurses.curses.CurseRegistry;
import nl.onis.curiouscurses.mixin.LivingEntityAccessor;
import nl.onis.curiouscurses.network.MountInputPayload;
import nl.onis.curiouscurses.potions.CursePotionRegistry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CurseOfTheMount implements CurseBehavior {

    private final Map<UUID, List<UUID>> knownRiders = new HashMap<>();

    public static boolean hasCurse(LivingEntity entity) {
        if (entity.hasStatusEffect(CursePotionRegistry.MOUNT.effect())) {
            return true;
        }
        return entity.getWorld()
                .getRegistryManager()
                .get(RegistryKeys.ENCHANTMENT)
                .getEntry(CurseRegistry.CURSE_OF_THE_MOUNT)
                .map(entry -> EnchantmentHelper.getEquipmentLevel(entry, entity) > 0)
                .orElse(false);
    }

    @Override
    public void registerEvents() {
        PayloadTypeRegistry.playS2C().register(MountInputPayload.ID, MountInputPayload.CODEC);

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (hand != Hand.MAIN_HAND
                    || !(entity instanceof PlayerEntity mount)
                    || !canClimbOn(player, mount)) {
                return ActionResult.PASS;
            }
            if (player instanceof ServerPlayerEntity rider && mount instanceof ServerPlayerEntity serverMount) {
                if (rider.startRiding(serverMount, true)) {
                    syncRiders(serverMount);
                }
            }
            return ActionResult.SUCCESS;
        });
    }

    private static boolean canClimbOn(PlayerEntity rider, PlayerEntity mount) {
        return rider != mount
                && rider.getMainHandStack().isEmpty()
                && !rider.isSneaking()
                && !rider.hasVehicle()
                && !rider.isSpectator()
                && !mount.isSpectator()
                && !mount.hasPassengers()
                && !mount.hasVehicle()
                && hasCurse(mount);
    }

    @Override
    public void tick(ServerPlayerEntity mount, int level) {
        ModConfig.Mount config = ModConfig.get().curseOfTheMount;
        trackRiders(mount);

        if (!mount.hasPassengers()) {
            return;
        }

        if (config.throwOffWith == ModConfig.ThrowOffMode.SNEAK && mount.isSneaking()) {
            throwOff(mount, config.throwOffStrength);
            return;
        }

        if (config.riderCanSteer && mount.getFirstPassenger() instanceof ServerPlayerEntity rider) {
            ServerPlayNetworking.send(mount, new MountInputPayload(
                    true,
                    rider.forwardSpeed,
                    rider.sidewaysSpeed,
                    ((LivingEntityAccessor) rider).curiouscurses$isJumping(),
                    rider.getYaw(),
                    config.mountCanMove
            ));
        }
    }

    @Override
    public void onClientAction(ServerPlayerEntity mount, int level, String action) {
        if (!mount.hasPassengers()) {
            return;
        }
        ModConfig.Mount config = ModConfig.get().curseOfTheMount;
        boolean throwOff = switch (config.throwOffWith) {
            case JUMP -> action.equals("jump");
            case PUNCH -> action.equals("punch");
            default -> false;
        };
        if (throwOff) {
            throwOff(mount, config.throwOffStrength);
        }
    }

    @Override
    public void tickInactive(ServerPlayerEntity player) {
        // The curse wore off (armor off, potion ended) while someone was riding.
        if (knownRiders.containsKey(player.getUuid())) {
            throwOff(player, 0);
            trackRiders(player);
        }
    }

    @Override
    public Identifier getId() {
        return Identifier.of("curiouscurses", "curse_of_the_mount");
    }

    private void throwOff(ServerPlayerEntity mount, double strength) {
        for (Entity passenger : new ArrayList<>(mount.getPassengerList())) {
            if (passenger instanceof PlayerEntity rider) {
                rider.stopRiding();
                if (strength > 0) {
                    rider.setVelocity(rider.getVelocity().add(0, strength, 0));
                    rider.velocityModified = true;
                }
            }
        }
        trackRiders(mount);
    }

    private void trackRiders(ServerPlayerEntity mount) {
        List<UUID> riders = mount.getPassengerList().stream().map(Entity::getUuid).toList();
        List<UUID> before = knownRiders.getOrDefault(mount.getUuid(), List.of());
        if (riders.equals(before)) {
            return;
        }

        syncRiders(mount);
        if (riders.isEmpty()) {
            knownRiders.remove(mount.getUuid());
            ServerPlayNetworking.send(mount, MountInputPayload.STOP);
        } else {
            knownRiders.put(mount.getUuid(), riders);
        }
    }

    private static void syncRiders(ServerPlayerEntity mount) {
        mount.networkHandler.sendPacket(new EntityPassengersSetS2CPacket(mount));
    }

}
