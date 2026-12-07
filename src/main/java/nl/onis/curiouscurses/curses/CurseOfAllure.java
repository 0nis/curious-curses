package nl.onis.curiouscurses.curses;

import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import nl.onis.curiouscurses.core.Curse;
import nl.onis.curiouscurses.core.CurseSettings;
import nl.onis.curiouscurses.config.Comment;
import nl.onis.curiouscurses.core.PotionInfo;
import nl.onis.curiouscurses.utils.MobHelper;

public class CurseOfAllure extends Curse<CurseOfAllure.Settings> {

    private static final int INTERVAL = 10;

    public CurseOfAllure() {
        super("curse_of_allure", Settings::new, PotionInfo.of("allure", 0xF28CB8));
    }

    @Override
    public void tick(ServerPlayerEntity player, int level) {
        if (player.age % INTERVAL != 0 || player.isSpectator()) {
            return;
        }
        Settings config = settings();
        double stop = config.stopDistance;

        for (PathAwareEntity mob : MobHelper.walkingMobsNear(player, config.range)) {
            mob.getLookControl().lookAt(player);
            if (mob.squaredDistanceTo(player) <= stop * stop) {
                mob.getNavigation().stop();
            } else {
                MobHelper.walkTo(mob, player, config.speed, (int) Math.ceil(stop));
            }
        }
    }

    public static final class Settings extends CurseSettings {
        public Settings() {
            super("minecraft:awkward + minecraft:honey_bottle");
        }

        @Comment("How far away (in blocks) mobs notice you and come over.")
        public double range = 16;
        @Comment("How fast mobs walk to you. 1.0 = their normal walking speed.")
        public double speed = 1.0;
        @Comment("How close (in blocks) mobs come before they stop and stare at you.")
        public double stopDistance = 2.5;
    }
}
