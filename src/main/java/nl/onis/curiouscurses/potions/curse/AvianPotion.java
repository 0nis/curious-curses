package nl.onis.curiouscurses.potions.curse;

import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import nl.onis.curiouscurses.potions.CurseEffect;
import nl.onis.curiouscurses.potions.CursePotion;

public class AvianPotion extends CursePotion {

    public AvianPotion() {
        super("avian", "curse_of_the_avian", 0xD9D2C0);
    }

    @Override
    protected void addModifiers(CurseEffect effect) {
        effect.modifier(EntityAttributes.GENERIC_SCALE, "scale", Operation.ADD_MULTIPLIED_TOTAL, -0.6)
                .modifier(EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE, "block_reach", Operation.ADD_VALUE, -1.5)
                .modifier(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE, "entity_reach", Operation.ADD_VALUE, -0.75)
                .modifier(EntityAttributes.GENERIC_MAX_HEALTH, "health", Operation.ADD_VALUE, -8)
                .modifier(EntityAttributes.GENERIC_GRAVITY, "gravity", Operation.ADD_VALUE, -0.03)
                .modifier(EntityAttributes.GENERIC_MOVEMENT_SPEED, "movement_speed", Operation.ADD_MULTIPLIED_TOTAL, -0.5)
                .modifier(EntityAttributes.GENERIC_STEP_HEIGHT, "step_height", Operation.ADD_VALUE, -0.1);
    }

    @Override
    protected void addRecipes(Brewing brewing) {
        brewing.from(Potions.AWKWARD, Items.FEATHER);
    }
}
