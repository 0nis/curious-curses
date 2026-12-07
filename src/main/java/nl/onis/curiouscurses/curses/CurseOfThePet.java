package nl.onis.curiouscurses.curses;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Leashable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityAttachS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
import nl.onis.curiouscurses.core.Curse;
import nl.onis.curiouscurses.core.CurseSettings;
import nl.onis.curiouscurses.config.Comment;
import nl.onis.curiouscurses.config.ClientSide;
import nl.onis.curiouscurses.core.PotionInfo;
import nl.onis.curiouscurses.holders.PetHolder;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CurseOfThePet extends Curse<CurseOfThePet.Settings> {

    private final Map<UUID, Integer> knownHolders = new HashMap<>();

    public CurseOfThePet() {
        super("curse_of_the_pet", Settings::new, PotionInfo.of("pet", 0xC9A36B));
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

    public void tickLeash(PlayerEntity player) {
        if (((Leashable) player).getLeashData() != null) {
            tickLeashable((Entity & Leashable) player);
        }
    }

    private static final double SLACK = 6.0;
    private static final double PULL_STRENGTH = 0.08;
    private static final double MAX_PULL = 0.2;
    private static final double AIR_FACTOR = 0.3;

    public void pull(PlayerEntity pet, Entity holder, float distance) {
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

    public static final class Settings extends CurseSettings {
        public Settings() {
            super("minecraft:awkward + minecraft:lead");
        }

        @ClientSide
        @Comment("Whether you see your own leash in first person, coming up from below your view."
                + CLIENT_SIDE_COMMENT)
        public boolean firstPersonLeash = true;
    }
}
