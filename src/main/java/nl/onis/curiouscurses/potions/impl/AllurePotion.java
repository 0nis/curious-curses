package nl.onis.curiouscurses.potions.impl;

import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import nl.onis.curiouscurses.potions.CursePotion;

public class AllurePotion extends CursePotion {

    public AllurePotion() {
        super("allure", "curse_of_allure", 0xF28CB8);
    }

    @Override
    protected void addRecipes(Brewing brewing) {
        brewing.from(Potions.AWKWARD, Items.HONEY_BOTTLE);
    }
}