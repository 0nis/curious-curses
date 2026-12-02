package nl.onis.curiouscurses.potions.impl;

import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import nl.onis.curiouscurses.potions.CursePotion;

public class AvianPotion extends CursePotion {

    public AvianPotion() {
        super("avian", "curse_of_the_avian", 0xD9D2C0);
    }

    @Override
    protected void addRecipes(Brewing brewing) {
        brewing.from(Potions.AWKWARD, Items.FEATHER);
    }
}
