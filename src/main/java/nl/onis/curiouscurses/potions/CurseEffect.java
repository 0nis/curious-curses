package nl.onis.curiouscurses.potions;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;
import nl.onis.curiouscurses.config.ModConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class CurseEffect extends StatusEffect {

    private record LevelModifier(
            RegistryEntry<EntityAttribute> attribute,
            Identifier id,
            EntityAttributeModifier.Operation operation,
            double[] values
    ) {
        double value(int amplifier) {
            return values[Math.min(Math.max(amplifier, 0), values.length - 1)];
        }

        EntityAttributeModifier create(int amplifier) {
            return new EntityAttributeModifier(id, value(amplifier), operation);
        }

        /**
         * The value that, on top of the curse's own modifier, adds up to this
         * effect's full value. Used when the effect is stronger than the curse.
         */
        double topUp(int amplifier, int curseLevel) {
            double effect = value(amplifier);
            double curse = value(curseLevel - 1);
            if (operation == EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) {
                // These multiply: (1 + curse) * (1 + topUp) = 1 + effect
                return (1 + effect) / (1 + curse) - 1;
            }
            return effect - curse;
        }
    }

    private final String name;
    private final String curseName;
    private final RegistryKey<Enchantment> curse;
    private final List<LevelModifier> modifiers = new ArrayList<>();

    /**
     * @param name The potion's name, used for the modifier ids
     * @param curseName The curse's id, used for the config and to find the matching enchantment
     */
    CurseEffect(String name, String curseName, int color) {
        super(StatusEffectCategory.NEUTRAL, color);
        this.name = name;
        this.curseName = curseName;
        this.curse = RegistryKey.of(
                RegistryKeys.ENCHANTMENT,
                Identifier.of(CuriousCursesMod.MOD_ID, curseName)
        );
    }

    /**
     * Adds an attribute change with an exact value for each level
     * (first value = level I, second = level II, ...). The last value is used
     * for any higher level. The modifier id becomes "NAME_KEY", e.g. "giantism_scale".
     */
    public CurseEffect modifier(
            RegistryEntry<EntityAttribute> attribute,
            String key,
            EntityAttributeModifier.Operation operation,
            double... valuesPerLevel
    ) {
        Identifier id = Identifier.of(CuriousCursesMod.MOD_ID, name + "_" + key);
        modifiers.add(new LevelModifier(attribute, id, operation, valuesPerLevel));
        // Also register it the vanilla way, so vanilla removes it when the effect ends.
        addAttributeModifier(attribute, id, valuesPerLevel[0], operation);
        return this;
    }

    /** The highest level any of this effect's attribute changes has a value for (at least 1). */
    public int maxLevel() {
        return modifiers.stream().mapToInt(m -> m.values().length).max().orElse(1);
    }

    /** Whether this potion is turned on in the config. */
    public boolean isEnabled() {
        return ModConfig.get().isPotionEnabled(curseName);
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        return !modifiers.isEmpty();
    }

    /**
     * Runs every tick (server side) for effects with attribute changes,
     * and adjusts our modifiers so only the stronger of the effect and the curse counts.
     */
    @Override
    public boolean applyUpdateEffect(LivingEntity entity, int amplifier) {
        if (entity.getWorld().isClient()) {
            return true;
        }

        int curseLevel = entity.getWorld()
                .getRegistryManager()
                .get(RegistryKeys.ENCHANTMENT)
                .getEntry(curse)
                .map(entry -> EnchantmentHelper.getEquipmentLevel(entry, entity))
                .orElse(0);

        for (LevelModifier modifier : modifiers) {
            EntityAttributeInstance instance = entity.getAttributeInstance(modifier.attribute());
            if (instance == null) {
                continue;
            }

            double wanted;
            if (curseLevel <= 0) {
                wanted = modifier.value(amplifier);
            } else if (curseLevel >= amplifier + 1) {
                wanted = 0;
            } else {
                wanted = modifier.topUp(amplifier, curseLevel);
            }

            EntityAttributeModifier current = instance.getModifier(modifier.id());
            double currentValue = current == null ? 0 : current.value();
            if (Math.abs(currentValue - wanted) < 1.0E-6) {
                continue;
            }

            instance.removeModifier(modifier.id());
            if (wanted != 0) {
                instance.addPersistentModifier(
                        new EntityAttributeModifier(modifier.id(), wanted, modifier.operation())
                );
            }
        }
        return true;
    }

    @Override
    public void onApplied(AttributeContainer attributes, int amplifier) {
        for (LevelModifier modifier : modifiers) {
            EntityAttributeInstance instance = attributes.getCustomInstance(modifier.attribute());
            if (instance != null) {
                instance.removeModifier(modifier.id());
                instance.addPersistentModifier(modifier.create(amplifier));
            }
        }
    }

    /** Used for the "When applied:" lines in potion tooltips. */
    @Override
    public void forEachAttributeModifier(
            int amplifier,
            BiConsumer<RegistryEntry<EntityAttribute>, EntityAttributeModifier> consumer
    ) {
        for (LevelModifier modifier : modifiers) {
            consumer.accept(modifier.attribute(), modifier.create(amplifier));
        }
    }
}