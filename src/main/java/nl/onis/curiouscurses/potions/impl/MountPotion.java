package nl.onis.curiouscurses.potions.impl;

import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import nl.onis.curiouscurses.potions.CursePotion;

public class MountPotion extends CursePotion {

    public MountPotion() {
        super("mount", "curse_of_the_mount", 0x8B5A2B);
    }

    @Override
    protected void addRecipes(Brewing brewing) {
        brewing.from(Potions.AWKWARD, Items.HAY_BLOCK);
    }
}