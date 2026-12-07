package nl.onis.curiouscurses.curses;

import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.minecraft.potion.Potion;
import net.minecraft.registry.entry.RegistryEntry;
import nl.onis.curiouscurses.core.Curse;
import nl.onis.curiouscurses.core.CursePotion;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class Curses {

    public static final CurseOfAllure ALLURE = new CurseOfAllure();
    public static final CurseOfTheAvian AVIAN = new CurseOfTheAvian();
    public static final CurseOfTheDeep DEEP = new CurseOfTheDeep();
    public static final CurseOfDiminution DIMINUTION = new CurseOfDiminution();
    public static final CurseOfGiantism GIANTISM = new CurseOfGiantism();
    public static final CurseOfTheMount MOUNT = new CurseOfTheMount();
    public static final CurseOfPacifism PACIFISM = new CurseOfPacifism();
    public static final CurseOfThePet PET = new CurseOfThePet();
    public static final CurseOfTheStench STENCH = new CurseOfTheStench();

    public static final List<Curse<?>> ALL = List.of(
            ALLURE, AVIAN, DEEP, DIMINUTION, GIANTISM, MOUNT, PACIFISM, PET, STENCH
    );

    private Curses() {}

    public static void register() {
        ALL.forEach(curse -> curse.potion().register());
        FabricBrewingRecipeRegistryBuilder.BUILD.register(builder ->
                ALL.forEach(curse -> curse.potion().registerBrewing(builder))
        );
    }

    public static void registerEvents() {
        ALL.forEach(Curse::registerEvents);
    }

    public static @Nullable Curse<?> byId(String id) {
        for (Curse<?> curse : ALL) {
            if (curse.id().equals(id)) {
                return curse;
            }
        }
        return null;
    }

    public static @Nullable CursePotion potionOf(RegistryEntry<Potion> potion) {
        for (Curse<?> curse : ALL) {
            if (curse.potion().isVersion(potion)) {
                return curse.potion();
            }
        }
        return null;
    }
}
