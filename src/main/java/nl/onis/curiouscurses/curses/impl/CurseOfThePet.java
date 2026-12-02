package nl.onis.curiouscurses.curses.impl;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Leashable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.EntityAttachS2CPacket;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.curses.CurseBehavior;
import nl.onis.curiouscurses.curses.CurseRegistry;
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
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (hand != Hand.MAIN_HAND || !(entity instanceof PlayerEntity pet) || pet == player) {
                return ActionResult.PASS;
            }
            Leashable leashable = (Leashable) pet;

            // The holder takes the lead off again (like with mobs).
            if (leashable.getLeashHolder() == player) {
                if (!world.isClient()) {
                    leashable.detachLeash(true, !player.isInCreativeMode());
                }
                return ActionResult.SUCCESS;
            }

            ItemStack stack = player.getMainHandStack();
            if (stack.isOf(Items.LEAD) && !leashable.isLeashed() && hasCurse(pet)) {
                if (!world.isClient()) {
                    leashable.attachLeash(player, true);
                    stack.decrementUnlessCreative(1, player);
                }
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> dropLeash(entity));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> dropLeash(handler.getPlayer()));
    }

    @Override
    public void tick(ServerPlayerEntity pet, int level) {
        tickLeash(pet);
        syncOwnView(pet);
    }

    @Override
    public void tickInactive(ServerPlayerEntity player) {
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

    /** Runs vanilla's leash logic for a player: resolving the holder, pulling, snapping. */
    public static void tickLeash(PlayerEntity player) {
        if (((Leashable) player).getLeashData() != null) {
            tickLeashable((Entity & Leashable) player);
        }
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
