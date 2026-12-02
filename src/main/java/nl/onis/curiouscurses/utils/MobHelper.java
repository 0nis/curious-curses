package nl.onis.curiouscurses.utils;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleState;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.WalkTarget;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public final class MobHelper {

    private MobHelper() {}

    public static List<PathAwareEntity> walkingMobsNear(ServerPlayerEntity player, double range) {
        return player.getServerWorld().getEntitiesByClass(
                PathAwareEntity.class,
                player.getBoundingBox().expand(range),
                mob -> mob.isAlive()
                        && !mob.isAiDisabled()
                        && !mob.isLeashed()
                        && !mob.hasVehicle()
                        && !(mob instanceof TameableEntity tameable && tameable.isSitting())
        );
    }

    public static void walkTo(PathAwareEntity mob, Entity target, double speed, int completionRange) {
        Brain<?> brain = mob.getBrain();
        if (brain.isMemoryInState(MemoryModuleType.WALK_TARGET, MemoryModuleState.REGISTERED)) {
            brain.remember(MemoryModuleType.WALK_TARGET, new WalkTarget(target, (float) speed, completionRange));
        } else {
            mob.getNavigation().startMovingTo(target, speed);
        }
    }

    public static void walkTo(PathAwareEntity mob, Vec3d pos, double speed) {
        Brain<?> brain = mob.getBrain();
        if (brain.isMemoryInState(MemoryModuleType.WALK_TARGET, MemoryModuleState.REGISTERED)) {
            brain.remember(MemoryModuleType.WALK_TARGET, new WalkTarget(pos, (float) speed, 0));
        } else {
            mob.getNavigation().startMovingTo(pos.x, pos.y, pos.z, speed);
        }
    }

}
