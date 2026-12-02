package nl.onis.curiouscurses.potions.impl;

import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import nl.onis.curiouscurses.potions.CursePotion;

public class StenchPotion extends CursePotion {

    public StenchPotion() {
        super("stench", "curse_of_the_stench", 0x7D8B3A);
    }

    @Override
    protected void addRecipes(Brewing brewing) {
        brewing.from(Potions.AWKWARD, Items.ROTTEN_FLESH);
    }
}