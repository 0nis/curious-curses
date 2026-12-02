package nl.onis.curiouscurses.potions.impl;

import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import nl.onis.curiouscurses.potions.CursePotion;
import nl.onis.curiouscurses.potions.CursePotionRegistry;

public class DiminutionPotion extends CursePotion {

    public DiminutionPotion() {
        super("diminution", "curse_of_diminution", 0xB57EDC);
    }

    @Override
    protected boolean hasStrongVersion() {
        return true;
    }

    @Override
    protected void addRecipes(Brewing brewing) {
        if (CursePotionRegistry.GIANTISM.isEnabled()) {
            brewing.corruptFrom(CursePotionRegistry.GIANTISM, Items.FERMENTED_SPIDER_EYE);
        } else {
            brewing.from(Potions.AWKWARD, Items.FERMENTED_SPIDER_EYE);
        }
    }
}
