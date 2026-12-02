package nl.onis.curiouscurses.potions.impl;

import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import nl.onis.curiouscurses.potions.CursePotion;

public class PetPotion extends CursePotion {

    public PetPotion() {
        super("pet", "curse_of_the_pet", 0xC9A36B);
    }

    @Override
    protected void addRecipes(Brewing brewing) {
        brewing.from(Potions.AWKWARD, Items.LEAD);
    }
}
