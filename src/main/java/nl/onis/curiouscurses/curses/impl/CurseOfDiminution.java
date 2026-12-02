package nl.onis.curiouscurses.curses.impl;

import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.curses.CurseAttribute;
import nl.onis.curiouscurses.curses.CurseBehavior;

import java.util.List;

public class CurseOfDiminution implements CurseBehavior {

    private static final List<CurseAttribute> ATTRIBUTES = CurseAttribute.sizeAndReach(
            config -> config.curseOfDiminution.scale,
            config -> config.curseOfDiminution.blockReach,
            config -> config.curseOfDiminution.entityReach
    );

    @Override
    public List<CurseAttribute> attributes() {
        return ATTRIBUTES;
    }

    @Override
    public Identifier getId() {
        return Identifier.of("curiouscurses", "curse_of_diminution");
    }

}
