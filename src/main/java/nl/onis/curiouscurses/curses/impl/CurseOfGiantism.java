package nl.onis.curiouscurses.curses.impl;

import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.curses.CurseAttribute;
import nl.onis.curiouscurses.curses.CurseBehavior;

import java.util.List;

public class CurseOfGiantism implements CurseBehavior {

    private static final List<CurseAttribute> ATTRIBUTES = CurseAttribute.sizeAndReach(
            config -> config.curseOfGiantism.scale,
            config -> config.curseOfGiantism.blockReach,
            config -> config.curseOfGiantism.entityReach
    );

    @Override
    public List<CurseAttribute> attributes() {
        return ATTRIBUTES;
    }

    @Override
    public Identifier getId() {
        return Identifier.of("curiouscurses", "curse_of_giantism");
    }

}
