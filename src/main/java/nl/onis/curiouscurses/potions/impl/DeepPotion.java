package nl.onis.curiouscurses.potions.impl;

import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import nl.onis.curiouscurses.potions.CursePotion;

public class DeepPotion extends CursePotion {

    public DeepPotion() {
        super("deep", "curse_of_the_deep", 0x1F8A8A);
    }

    @Override
    protected void addRecipes(Brewing brewing) {
        brewing.from(Potions.AWKWARD, Items.NAUTILUS_SHELL);
    }
}
