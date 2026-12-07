package nl.onis.curiouscurses.curses;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import nl.onis.curiouscurses.core.Curse;
import nl.onis.curiouscurses.core.CurseSettings;
import nl.onis.curiouscurses.core.PotionInfo;

public class CurseOfPacifism extends Curse<CurseOfPacifism.Settings> {

    private static final int CALM_INTERVAL = 20;
    private static final double CALM_RANGE = 64.0;

    public CurseOfPacifism() {
        super("curse_of_pacifism", Settings::new, PotionInfo.of("pacifism", 0xF4A6C1));
    }

    private static boolean isProtected(Entity entity) {
        return entity instanceof LivingEntity && !(entity instanceof ArmorStandEntity);
    }

    @Override
    public void registerEvents() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) ->
                has(player) && isProtected(entity) ? ActionResult.FAIL : ActionResult.PASS
        );

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (source.getAttacker() instanceof LivingEntity attacker
                    && isProtected(entity)
                    && has(attacker)) {
                return false;
            }
            if (entity instanceof PlayerEntity player
                    && source.getAttacker() instanceof MobEntity
                    && has(player)) {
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

    public static final class Settings extends CurseSettings {
        public Settings() {
            super("minecraft:awkward + minecraft:poppy");
        }
    }
}
