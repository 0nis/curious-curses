package nl.onis.curiouscurses.curses;

import nl.onis.curiouscurses.core.CurseAttribute;
import nl.onis.curiouscurses.core.Curse;
import nl.onis.curiouscurses.core.CurseSettings;
import nl.onis.curiouscurses.config.Comment;
import nl.onis.curiouscurses.core.PotionInfo;

import java.util.List;

public class CurseOfDiminution extends Curse<CurseOfDiminution.Settings> {

    private final List<CurseAttribute> attributes = CurseAttribute.sizeAndReach(
            () -> settings().scale,
            () -> settings().blockReach,
            () -> settings().entityReach
    );

    public CurseOfDiminution() {
        super("curse_of_diminution", Settings::new, PotionInfo.of("diminution", 0xB57EDC).withLevelTwo());
    }

    @Override
    public List<CurseAttribute> attributes() {
        return attributes;
    }

    public static final class Settings extends CurseSettings {
        public Settings() {
            super("curiouscurses:giantism + minecraft:fermented_spider_eye");
        }

        @Comment(SCALE_COMMENT)
        public List<Double> scale = List.of(-0.35, -0.45);
        @Comment(BLOCK_REACH_COMMENT)
        public List<Double> blockReach = List.of(-1.0, -1.5);
        @Comment(ENTITY_REACH_COMMENT)
        public List<Double> entityReach = List.of(-0.5, -0.75);
    }
}
