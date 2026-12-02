package nl.onis.curiouscurses.utils;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public final class AttributeHelper {

    private AttributeHelper() {}

    /**
     * Makes sure the entity has exactly this modifier, or none if the value is 0.
     */
    public static void set(
            LivingEntity entity,
            RegistryEntry<EntityAttribute> attribute,
            Identifier id,
            double value,
            EntityAttributeModifier.Operation operation
    ) {
        set(entity.getAttributeInstance(attribute), id, value, operation);
    }
    /**
     * Makes sure the entity has exactly this modifier, or none if the value is 0.
     */
    public static void set(
            @Nullable EntityAttributeInstance instance,
            Identifier id,
            double value,
            EntityAttributeModifier.Operation operation
    ) {
        if (instance == null) {
            return;
        }
        EntityAttributeModifier current = instance.getModifier(id);
        if (current != null && current.value() == value && current.operation() == operation) {
            return;
        }
        instance.removeModifier(id);
        if (value != 0) {
            instance.addTemporaryModifier(new EntityAttributeModifier(id, value, operation));
        }
    }

    /**
     * Removes the specified modifier from the entity
     */
    public static void remove(LivingEntity entity, RegistryEntry<EntityAttribute> attribute, Identifier id) {
        remove(entity.getAttributeInstance(attribute), id);
    }
    /**
     * Removes the specified modifier from the entity
     */
    public static void remove(@Nullable EntityAttributeInstance instance, Identifier id) {
        if (instance != null) {
            instance.removeModifier(id);
        }
    }

}
