package nl.onis.curiouscurses.curses;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;
import nl.onis.curiouscurses.curses.impl.*;
import nl.onis.curiouscurses.potions.CursePotion;
import nl.onis.curiouscurses.potions.CursePotionRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class CurseRegistry {

    private CurseRegistry() {}

    /* Define keys */

    public static final RegistryKey<Enchantment> CURSE_OF_GIANTISM =
            key("curse_of_giantism");

    public static final RegistryKey<Enchantment> CURSE_OF_DIMINUTION =
            key("curse_of_diminution");

    public static final RegistryKey<Enchantment> CURSE_OF_THE_DEEP =
            key("curse_of_the_deep");

    public static final RegistryKey<Enchantment> CURSE_OF_THE_AVIAN =
            key("curse_of_the_avian");

    public static final RegistryKey<Enchantment> CURSE_OF_PACIFISM =
            key("curse_of_pacifism");

    public static final RegistryKey<Enchantment> CURSE_OF_THE_MOUNT =
            key("curse_of_the_mount");

    public static final RegistryKey<Enchantment> CURSE_OF_THE_PET =
            key("curse_of_the_pet");

    public static final RegistryKey<Enchantment> CURSE_OF_ALLURE =
            key("curse_of_allure");

    public static final RegistryKey<Enchantment> CURSE_OF_THE_STENCH =
            key("curse_of_the_stench");

    /* Register behaviors */

    private static final Map<RegistryKey<Enchantment>, CurseBehavior> BEHAVIORS =
            new HashMap<>();

    static {
        register(CURSE_OF_GIANTISM, new CurseOfGiantism());
        register(CURSE_OF_DIMINUTION, new CurseOfDiminution());
        register(CURSE_OF_THE_DEEP, new CurseOfTheDeep());
        register(CURSE_OF_THE_AVIAN, new CurseOfTheAvian());
        register(CURSE_OF_PACIFISM, new CurseOfPacifism());
        register(CURSE_OF_THE_MOUNT, new CurseOfTheMount());
        register(CURSE_OF_THE_PET, new CurseOfThePet());
        register(CURSE_OF_ALLURE, new CurseOfAllure());
        register(CURSE_OF_THE_STENCH, new CurseOfTheStench());
    }

    private static RegistryKey<Enchantment> key(String id) {
        return RegistryKey.of(
                RegistryKeys.ENCHANTMENT,
                Identifier.of(CuriousCursesMod.MOD_ID, id)
        );
    }

    private static void register(
            RegistryKey<Enchantment> key,
            CurseBehavior behavior
    ) {
        BEHAVIORS.put(key, behavior);
    }

    public static @Nullable RegistryEntry<StatusEffect> effectFor(RegistryKey<Enchantment> key) {
        CursePotion potion = CursePotionRegistry.forCurse(key.getValue().getPath());
        return potion == null ? null : potion.effect();
    }

    public static List<CurseAttribute> attributesFor(String curseId) {
        CurseBehavior behavior = BEHAVIORS.get(key(curseId));
        return behavior == null ? List.of() : behavior.attributes();
    }

    public static void registerEvents() {
        BEHAVIORS.values().forEach(CurseBehavior::registerEvents);
    }

    public static Map<RegistryKey<Enchantment>, CurseBehavior> behaviors() {
        return Collections.unmodifiableMap(BEHAVIORS);
    }
}
