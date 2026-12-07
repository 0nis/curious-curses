package nl.onis.curiouscurses.core;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.entry.RegistryEntry;
import nl.onis.curiouscurses.utils.AttributeHelper;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * The status effect behind a curse potion. You normally don't use this directly:
 * each {@link CursePotion} creates one.
 * <p>
 * Its attribute changes are the curse's own (see {@link Curse#attributes}),
 * with the values from the config, so the potion and the curse always match.
 */
public class CurseEffect extends StatusEffect {

    private final Curse<?> curse;
    private final String name;

    /**
     * @param curse The curse this effect belongs to
     * @param name The potion's name, used for the modifier ids, e.g. "giantism_scale"
     */
    CurseEffect(Curse<?> curse, String name, int color) {
        super(StatusEffectCategory.NEUTRAL, color);
        this.curse = curse;
        this.name = name;
    }

    /** The attributes this effect changes: the same ones as its curse. */
    private List<CurseAttribute> attributes() {
        return curse.attributes();
    }

    /** Whether this potion is turned on in the config. */
    public boolean isEnabled() {
        return curse.settings().potion;
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        return !attributes().isEmpty();
    }

    /**
     * Runs every tick (server side) for effects with attribute changes. Keeps
     * the modifiers up to date with the config, and makes sure only the
     * stronger of the effect and the curse counts.
     */
    @Override
    public boolean applyUpdateEffect(LivingEntity entity, int amplifier) {
        if (entity.getWorld().isClient()) {
            return true;
        }

        int level = amplifier + 1;
        int curseLevel = curse.enchantmentLevel(entity);

        for (CurseAttribute attribute : attributes()) {
            double wanted;
            if (curseLevel <= 0) {
                wanted = attribute.value(level); // No curse: full effect
            } else if (curseLevel >= level) {
                wanted = 0; // Curse is as strong or stronger: effect does nothing
            } else {
                wanted = attribute.topUp(level, curseLevel); // Effect is stronger: add only the difference
            }
            AttributeHelper.set(entity, attribute.attribute(), attribute.id(name), wanted, attribute.operation());
        }
        return true;
    }

    @Override
    public void onApplied(AttributeContainer attributes, int amplifier) {
        for (CurseAttribute attribute : attributes()) {
            AttributeHelper.set(attributes.getCustomInstance(attribute.attribute()), attribute.id(name),
                    attribute.value(amplifier + 1), attribute.operation());
        }
    }

    @Override
    public void onRemoved(AttributeContainer attributes) {
        for (CurseAttribute attribute : attributes()) {
            AttributeHelper.remove(attributes.getCustomInstance(attribute.attribute()), attribute.id(name));
        }
    }

    /** Used for the "When applied:" lines in potion tooltips. */
    @Override
    public void forEachAttributeModifier(
            int amplifier,
            BiConsumer<RegistryEntry<EntityAttribute>, EntityAttributeModifier> consumer
    ) {
        for (CurseAttribute attribute : attributes()) {
            consumer.accept(attribute.attribute(), new EntityAttributeModifier(
                    attribute.id(name), attribute.value(amplifier + 1), attribute.operation()));
        }
    }
}