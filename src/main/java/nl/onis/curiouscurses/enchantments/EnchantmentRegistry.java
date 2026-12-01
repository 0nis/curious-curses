package nl.onis.curiouscurses.enchantments;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;
import nl.onis.curiouscurses.enchantments.curse.CurseOfPacifism;
import nl.onis.curiouscurses.enchantments.curse.CurseOfTheAvian;
import nl.onis.curiouscurses.enchantments.curse.CurseOfTheDeep;
import nl.onis.curiouscurses.potions.CursePotion;
import nl.onis.curiouscurses.potions.CursePotionRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class EnchantmentRegistry {

    private EnchantmentRegistry() {}

    /* Define keys */

    public static final RegistryKey<Enchantment> CURSE_OF_THE_DEEP =
            key("curse_of_the_deep");

    public static final RegistryKey<Enchantment> CURSE_OF_THE_AVIAN =
            key("curse_of_the_avian");

    public static final RegistryKey<Enchantment> CURSE_OF_PACIFISM =
            key("curse_of_pacifism");

    /* Register behaviors */

    private static final Map<RegistryKey<Enchantment>, EnchantmentBehavior> BEHAVIORS =
            new HashMap<>();

    static {
        register(CURSE_OF_THE_DEEP, new CurseOfTheDeep());
        register(CURSE_OF_THE_AVIAN, new CurseOfTheAvian());
        register(CURSE_OF_PACIFISM, new CurseOfPacifism());
    }

    private static RegistryKey<Enchantment> key(String id) {
        return RegistryKey.of(
                RegistryKeys.ENCHANTMENT,
                Identifier.of(CuriousCursesMod.MOD_ID, id)
        );
    }

    private static void register(
            RegistryKey<Enchantment> key,
            EnchantmentBehavior behavior
    ) {
        BEHAVIORS.put(key, behavior);
    }

    public static @Nullable RegistryEntry<StatusEffect> effectFor(RegistryKey<Enchantment> key) {
        CursePotion potion = CursePotionRegistry.forCurse(key.getValue().getPath());
        return potion == null ? null : potion.effect();
    }

    public static void registerEvents() {
        BEHAVIORS.values().forEach(EnchantmentBehavior::registerEvents);
    }

    public static Map<RegistryKey<Enchantment>, EnchantmentBehavior> behaviors() {
        return Collections.unmodifiableMap(BEHAVIORS);
    }
}
