package nl.onis.curiouscurses.curses;

import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;
import nl.onis.curiouscurses.config.ModConfig;

import java.util.List;
import java.util.function.Function;

/**
 * One attribute a curse changes, like "scale" for Curse of Giantism.
 *
 * @param key Short name, used in the modifier ids: "scale" becomes "curse_of_giantism_scale" (enchantment) and "giantism_scale" (potion)
 * @param attribute The attribute to change
 * @param operation How the value is applied (added, or multiplied)
 * @param values Reads this attribute's values from the config
 */
public record CurseAttribute(
        String key,
        RegistryEntry<EntityAttribute> attribute,
        Operation operation,
        Function<ModConfig, List<Double>> values
) {

    /**
     * The three attributes Curse of Giantism and Curse of Diminution share:
     * size, block reach and entity reach.
     */
    public static List<CurseAttribute> sizeAndReach(
            Function<ModConfig, List<Double>> scale,
            Function<ModConfig, List<Double>> blockReach,
            Function<ModConfig, List<Double>> entityReach
    ) {
        return List.of(
                new CurseAttribute("scale", EntityAttributes.GENERIC_SCALE, Operation.ADD_MULTIPLIED_TOTAL, scale),
                new CurseAttribute("block_reach", EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE, Operation.ADD_VALUE, blockReach),
                new CurseAttribute("entity_reach", EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE, Operation.ADD_VALUE, entityReach)
        );
    }

    /** The value for this level (1 = level I). 0 for level 0 or when the config has no values. */
    public double value(int level) {
        List<Double> list = values.apply(ModConfig.get());
        if (level < 1 || list == null || list.isEmpty()) {
            return 0;
        }
        Double value = list.get(Math.min(level, list.size()) - 1);
        return value == null ? 0 : value;
    }

    /**
     * The value that, added on top of {@code baseLevel}'s modifier, gives the
     * same total as {@code targetLevel} on its own. Used so a potion and its
     * curse don't stack: the potion only adds the difference.
     */
    public double topUp(int targetLevel, int baseLevel) {
        double target = value(targetLevel);
        double base = value(baseLevel);
        if (operation == Operation.ADD_MULTIPLIED_TOTAL) {
            // These multiply: (1 + base) * (1 + topUp) = 1 + target
            return (1 + target) / (1 + base) - 1;
        }
        return target - base;
    }

    /** The modifier id for this attribute, e.g. "curiouscurses:curse_of_giantism_scale". */
    public Identifier id(String prefix) {
        return Identifier.of(CuriousCursesMod.MOD_ID, prefix + "_" + key);
    }
}