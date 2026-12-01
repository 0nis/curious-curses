package nl.onis.curiouscurses.enchantments.curse;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.enchantments.EnchantmentRegistry;
import nl.onis.curiouscurses.enchantments.EnchantmentBehavior;
import nl.onis.curiouscurses.potions.CursePotionRegistry;

public class CurseOfPacifism implements EnchantmentBehavior {

    private static final int CALM_INTERVAL = 20;
    private static final double CALM_RANGE = 64.0;

    public static boolean hasCurse(LivingEntity entity) {
        if (entity.hasStatusEffect(CursePotionRegistry.PACIFISM.effect())) {
            return true;
        }
        return entity.getWorld()
                .getRegistryManager()
                .get(RegistryKeys.ENCHANTMENT)
                .getEntry(EnchantmentRegistry.CURSE_OF_PACIFISM)
                .map(entry -> EnchantmentHelper.getEquipmentLevel(entry, entity) > 0)
                .orElse(false);
    }

    private static boolean isProtected(Entity entity) {
        return entity instanceof LivingEntity && !(entity instanceof ArmorStandEntity);
    }

    @Override
    public void registerEvents() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) ->
                hasCurse(player) && isProtected(entity) ? ActionResult.FAIL : ActionResult.PASS
        );

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (source.getAttacker() instanceof LivingEntity attacker
                    && isProtected(entity)
                    && hasCurse(attacker)) {
                return false;
            }
            if (entity instanceof PlayerEntity player
                    && source.getAttacker() instanceof MobEntity
                    && hasCurse(player)) {
                return false;
            }
            return true;
        });
    }

    @Override
    public void tick(ServerPlayerEntity player, int level) {
        if (player.age % CALM_INTERVAL != 0) {
            return;
        }

        for (MobEntity mob : player.getServerWorld().getEntitiesByClass(
                MobEntity.class,
                player.getBoundingBox().expand(CALM_RANGE),
                mob -> true
        )) {
            if (mob.getTarget() == player) {
                mob.setTarget(null);
            }
            Brain<?> brain = mob.getBrain();
            if (brain.hasMemoryModule(MemoryModuleType.ATTACK_TARGET)
                    && brain.getOptionalRegisteredMemory(MemoryModuleType.ATTACK_TARGET)
                    .filter(target -> target == player)
                    .isPresent()) {
                brain.forget(MemoryModuleType.ATTACK_TARGET);
            }
        }
    }

    @Override
    public Identifier getId() {
        return Identifier.of("curiouscurses", "curse_of_pacifism");
    }
}
