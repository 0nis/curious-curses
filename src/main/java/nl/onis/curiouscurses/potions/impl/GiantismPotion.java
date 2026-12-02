package nl.onis.curiouscurses.potions.impl;

import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import nl.onis.curiouscurses.potions.CursePotion;

public class GiantismPotion extends CursePotion {

    public GiantismPotion() {
        super("giantism", "curse_of_giantism", 0x6B8E23);
    }

    protected boolean hasStrongVersion() {
        return true;
    }

    @Override
    protected void addRecipes(Brewing brewing) {
        brewing.from(Potions.AWKWARD, Items.BONE_MEAL);
    }
}
