package nl.onis.curiouscurses.potions;

import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.minecraft.potion.Potion;
import net.minecraft.registry.entry.RegistryEntry;
import nl.onis.curiouscurses.potions.impl.*;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CursePotionRegistry {

    private CursePotionRegistry() {}

    private static final List<CursePotion> ALL = new ArrayList<>();

    public static final GiantismPotion GIANTISM = register(new GiantismPotion());
    public static final DiminutionPotion DIMINUTION = register(new DiminutionPotion());
    public static final AvianPotion AVIAN = register(new AvianPotion());
    public static final DeepPotion DEEP = register(new DeepPotion());
    public static final PacifismPotion PACIFISM = register(new PacifismPotion());
    public static final MountPotion MOUNT = register(new MountPotion());
    public static final PetPotion PET = register(new PetPotion());
    public static final AllurePotion ALLURE = register(new AllurePotion());
    public static final StenchPotion STENCH = register(new StenchPotion());

    public static void init() {
        FabricBrewingRecipeRegistryBuilder.BUILD.register(builder ->
                ALL.forEach(potion -> potion.registerBrewing(builder))
        );
    }

    /** The potion that goes with a curse, by the curse's id (e.g. "curse_of_the_deep"), or null if none. */
    public static @Nullable CursePotion forCurse(String curseId) {
        for (CursePotion potion : ALL) {
            if (potion.curseId().equals(curseId)) {
                return potion;
            }
        }
        return null;
    }

    /** The curse potion that this potion is a version of (normal, longer or strong), or null if none. */
    public static @Nullable CursePotion byPotion(RegistryEntry<Potion> potion) {
        for (CursePotion cursePotion : ALL) {
            if (potion.equals(cursePotion.normal())
                    || potion.equals(cursePotion.longer())
                    || potion.equals(cursePotion.strong())) {
                return cursePotion;
            }
        }
        return null;
    }

    public static List<CursePotion> all() {
        return Collections.unmodifiableList(ALL);
    }

    private static <T extends CursePotion> T register(T potion) {
        potion.register();
        ALL.add(potion);
        return potion;
    }
}
