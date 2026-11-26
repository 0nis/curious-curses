package nl.onis.curiouscurses.utils;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public final class MovementUtils {

    private MovementUtils() {}

    public static Vec3d forward(Entity entity) {
        return entity.getRotationVector()
                .multiply(1, 0, 1)
                .normalize();
    }

    public static Vec3d backward(Entity entity) {
        return forward(entity).multiply(-1);
    }

    public static Vec3d left(Entity entity) {
        return entity.getRotationVector()
                .crossProduct(new Vec3d(0, 1, 0))
                .normalize();
    }

    public static Vec3d right(Entity entity) {
        return entity.getRotationVector()
                .crossProduct(new Vec3d(0, 1, 0))
                .multiply(-1)
                .normalize();
    }
}
