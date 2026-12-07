package nl.onis.curiouscurses.curses;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityPassengersSetS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import nl.onis.curiouscurses.core.Curse;
import com.google.gson.annotations.SerializedName;
import nl.onis.curiouscurses.core.CurseSettings;
import nl.onis.curiouscurses.config.Comment;
import nl.onis.curiouscurses.core.PotionInfo;
import nl.onis.curiouscurses.mixin.LivingEntityAccessor;
import nl.onis.curiouscurses.network.MountInputPayload;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CurseOfTheMount extends Curse<CurseOfTheMount.Settings> {

    private final Map<UUID, List<UUID>> knownRiders = new HashMap<>();

    public CurseOfTheMount() {
        super("curse_of_the_mount", Settings::new, PotionInfo.of("mount", 0x8B5A2B));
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

    private boolean canClimbOn(PlayerEntity rider, PlayerEntity mount) {
        return rider != mount
                && rider.getMainHandStack().isEmpty()
                && !rider.isSneaking()
                && !rider.hasVehicle()
                && !rider.isSpectator()
                && !mount.isSpectator()
                && !mount.hasPassengers()
                && !mount.hasVehicle()
                && has(mount);
    }

    @Override
    public void tick(ServerPlayerEntity mount, int level) {
        Settings config = settings();
        trackRiders(mount);

        if (!mount.hasPassengers()) {
            return;
        }

        if (config.throwOffWith == ThrowOffMode.SNEAK && mount.isSneaking()) {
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
        Settings config = settings();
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

    public static final class Settings extends CurseSettings {
        public Settings() {
            super("minecraft:awkward + minecraft:hay_block");
        }

        @Comment("Whether your rider steers you with their movement keys. If false, they just sit on you.")
        public boolean riderCanSteer = true;
        @Comment("Whether you can still move yourself while your rider steers. Your keys and theirs are added together,\n"
                + "so you can fight over where to go. If false, only the rider decides.")
        public boolean mountCanMove = false;
        @Comment("What you press to throw your rider off: \"sneak\", \"jump\", \"punch\" (attack), or \"none\".\n"
                + "Riders can always get off by sneaking themselves.")
        public ThrowOffMode throwOffWith = ThrowOffMode.SNEAK;
        @Comment("How high a thrown-off rider is launched. 0 = they just drop off.")
        public double throwOffStrength = 0.5;
    }

    public enum ThrowOffMode {
        @SerializedName("sneak") SNEAK,
        @SerializedName("jump") JUMP,
        @SerializedName("punch") PUNCH,
        @SerializedName("none") NONE
    }
}
