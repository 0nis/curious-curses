package nl.onis.curiouscurses.curses.impl;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.NoPenaltyTargeting;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import nl.onis.curiouscurses.config.ModConfig;
import nl.onis.curiouscurses.curses.CurseBehavior;
import nl.onis.curiouscurses.curses.CurseRegistry;
import nl.onis.curiouscurses.potions.CursePotionRegistry;
import nl.onis.curiouscurses.utils.MobHelper;

public class CurseOfTheStench implements CurseBehavior {

    private static final int INTERVAL = 5;

    public static boolean hasCurse(LivingEntity entity) {
        if (entity.hasStatusEffect(CursePotionRegistry.STENCH.effect())) {
            return true;
        }
        return entity.getWorld()
                .getRegistryManager()
                .get(RegistryKeys.ENCHANTMENT)
                .getEntry(CurseRegistry.CURSE_OF_THE_STENCH)
                .map(entry -> EnchantmentHelper.getEquipmentLevel(entry, entity) > 0)
                .orElse(false);
    }

    public static boolean repelsHostiles(PlayerEntity player) {
        return ModConfig.get().curseOfTheStench.hostileMobsFlee && hasCurse(player);
    }

    @Override
    public void tick(ServerPlayerEntity player, int level) {
        if (player.age % INTERVAL != 0 || player.isSpectator()) {
            return;
        }
        ModConfig.Stench config = ModConfig.get().curseOfTheStench;
        Vec3d playerPos = player.getPos();

        for (PathAwareEntity mob : MobHelper.walkingMobsNear(player, config.range)) {
            if (mob instanceof Monster && !config.hostileMobsFlee) {
                continue;
            }
            if (mob.getTarget() == player) {
                mob.setTarget(null);
            }
            Vec3d away = NoPenaltyTargeting.findFrom(mob, 16, 7, playerPos);
            if (away != null && away.squaredDistanceTo(playerPos) > mob.squaredDistanceTo(playerPos)) {
                MobHelper.walkTo(mob, away, config.fleeSpeed);
            }
        }
    }

    @Override
    public Identifier getId() {
        return Identifier.of("curiouscurses", "curse_of_the_stench");
    }

}
