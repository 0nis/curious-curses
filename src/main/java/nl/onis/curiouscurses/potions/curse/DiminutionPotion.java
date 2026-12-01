package nl.onis.curiouscurses.potions.curse;

import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import nl.onis.curiouscurses.potions.CurseEffect;
import nl.onis.curiouscurses.potions.CursePotion;
import nl.onis.curiouscurses.potions.CursePotionRegistry;

public class DiminutionPotion extends CursePotion {

    public DiminutionPotion() {
        super("diminution", "curse_of_diminution", 0xB57EDC);
    }

    @Override
    protected void addModifiers(CurseEffect effect) {
        effect.modifier(EntityAttributes.GENERIC_SCALE, "scale", Operation.ADD_MULTIPLIED_TOTAL, -0.35, -0.45)
                .modifier(EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE, "block_reach", Operation.ADD_VALUE, -1.0, -1.5)
                .modifier(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE, "entity_reach", Operation.ADD_VALUE, -0.5, -0.75);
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
