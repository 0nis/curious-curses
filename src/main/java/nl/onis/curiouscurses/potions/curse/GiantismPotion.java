package nl.onis.curiouscurses.potions.curse;

import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import nl.onis.curiouscurses.potions.CurseEffect;
import nl.onis.curiouscurses.potions.CursePotion;

public class GiantismPotion extends CursePotion {

    public GiantismPotion() {
        super("giantism", "curse_of_giantism", 0x6B8E23);
    }

    @Override
    protected void addModifiers(CurseEffect effect) {
        effect.modifier(EntityAttributes.GENERIC_SCALE, "scale", Operation.ADD_MULTIPLIED_TOTAL, 0.33, 0.66)
                .modifier(EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE, "block_reach", Operation.ADD_VALUE, 1.5, 3.0)
                .modifier(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE, "entity_reach", Operation.ADD_VALUE, 1.0, 2.0);
    }

    @Override
    protected void addRecipes(Brewing brewing) {
        brewing.from(Potions.AWKWARD, Items.BONE_MEAL);
    }
}
