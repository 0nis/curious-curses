package nl.onis.curiouscurses.potions;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;
import nl.onis.curiouscurses.config.ModConfig;
import nl.onis.curiouscurses.curses.CurseAttribute;
import nl.onis.curiouscurses.curses.CurseRegistry;
import nl.onis.curiouscurses.utils.AttributeHelper;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * The status effect behind a curse potion. You normally don't use this directly:
 * each {@link CursePotion} creates one.
 * <p>
 * Its attribute changes are the curse's own (see CurseBehavior#attributes),
 * with the values from the config, so the potion and the curse always match.
 */
public class CurseEffect extends StatusEffect {

    private final String name;
    private final String curseId;
    private final RegistryKey<Enchantment> curseKey;

    /**
     * @param name The potion's name, used for the modifier ids, e.g. "giantism_scale"
     * @param curseName The curse's id, used for the config and to find the matching curse
     */
    CurseEffect(String name, String curseName, int color) {
        super(StatusEffectCategory.NEUTRAL, color);
        this.name = name;
        this.curseId = curseName;
        this.curseKey = RegistryKey.of(
                RegistryKeys.ENCHANTMENT,
                Identifier.of(CuriousCursesMod.MOD_ID, curseName)
        );
    }

    /** The attributes this effect changes: the same ones as its curse. */
    private List<CurseAttribute> attributes() {
        return CurseRegistry.attributesFor(curseId);
    }

    /** Whether this potion is turned on in the config. */
    public boolean isEnabled() {
        return ModConfig.get().isPotionEnabled(curseId);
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
        int curseLevel = entity.getWorld()
                .getRegistryManager()
                .get(RegistryKeys.ENCHANTMENT)
                .getEntry(curseKey)
                .map(entry -> EnchantmentHelper.getEquipmentLevel(entry, entity))
                .orElse(0);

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