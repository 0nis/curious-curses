package nl.onis.curiouscurses.potions.curse;

import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import nl.onis.curiouscurses.potions.CursePotion;

public class PacifismPotion extends CursePotion {

    public PacifismPotion() {
        super("pacifism", "curse_of_pacifism", 0xF4A6C1);
    }

    @Override
    protected void addRecipes(Brewing brewing) {
        brewing.from(Potions.AWKWARD, Items.POPPY);
    }

}
