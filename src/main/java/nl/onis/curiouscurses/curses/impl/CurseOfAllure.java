package nl.onis.curiouscurses.curses.impl;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.config.ModConfig;
import nl.onis.curiouscurses.curses.CurseBehavior;
import nl.onis.curiouscurses.curses.CurseRegistry;
import nl.onis.curiouscurses.potions.CursePotionRegistry;
import nl.onis.curiouscurses.utils.MobHelper;

public class CurseOfAllure implements CurseBehavior {

    private static final int INTERVAL = 10;

    public static boolean hasCurse(LivingEntity entity) {
        if (entity.hasStatusEffect(CursePotionRegistry.ALLURE.effect())) {
            return true;
        }
        return entity.getWorld()
                .getRegistryManager()
                .get(RegistryKeys.ENCHANTMENT)
                .getEntry(CurseRegistry.CURSE_OF_ALLURE)
                .map(entry -> EnchantmentHelper.getEquipmentLevel(entry, entity) > 0)
                .orElse(false);
    }

    @Override
    public void tick(ServerPlayerEntity player, int level) {
        if (player.age % INTERVAL != 0 || player.isSpectator()) {
            return;
        }
        ModConfig.Allure config = ModConfig.get().curseOfAllure;
        double stop = config.stopDistance;

        for (PathAwareEntity mob : MobHelper.walkingMobsNear(player, config.range)) {
            mob.getLookControl().lookAt(player);
            if (mob.squaredDistanceTo(player) <= stop * stop) {
                mob.getNavigation().stop();
            } else {
                MobHelper.walkTo(mob, player, config.speed, (int) Math.ceil(stop));
            }
        }
    }

    @Override
    public Identifier getId() {
        return Identifier.of("curiouscurses", "curse_of_allure");
    }

}
