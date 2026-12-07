package nl.onis.curiouscurses.curses;

import nl.onis.curiouscurses.core.CurseAttribute;
import nl.onis.curiouscurses.core.Curse;
import nl.onis.curiouscurses.core.CurseSettings;
import nl.onis.curiouscurses.config.Comment;
import nl.onis.curiouscurses.core.PotionInfo;

import java.util.List;

public class CurseOfGiantism extends Curse<CurseOfGiantism.Settings> {

    private final List<CurseAttribute> attributes = CurseAttribute.sizeAndReach(
            () -> settings().scale,
            () -> settings().blockReach,
            () -> settings().entityReach
    );

    public CurseOfGiantism() {
        super("curse_of_giantism", Settings::new, PotionInfo.of("giantism", 0x6B8E23).withLevelTwo());
    }

    @Override
    public List<CurseAttribute> attributes() {
        return attributes;
    }

    public static final class Settings extends CurseSettings {
        public Settings() {
            super("minecraft:awkward + minecraft:bone_meal");
        }

        @Comment(SCALE_COMMENT)
        public List<Double> scale = List.of(0.33, 0.66);
        @Comment(BLOCK_REACH_COMMENT)
        public List<Double> blockReach = List.of(1.5, 3.0);
        @Comment(ENTITY_REACH_COMMENT)
        public List<Double> entityReach = List.of(1.0, 2.0);
    }
}
