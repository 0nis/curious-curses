package nl.onis.curiouscurses.curses;

import net.minecraft.entity.ai.NoPenaltyTargeting;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
import nl.onis.curiouscurses.core.Curse;
import nl.onis.curiouscurses.core.CurseSettings;
import nl.onis.curiouscurses.config.Comment;
import nl.onis.curiouscurses.core.PotionInfo;
import nl.onis.curiouscurses.utils.MobHelper;

public class CurseOfTheStench extends Curse<CurseOfTheStench.Settings> {

    private static final int INTERVAL = 5;

    public CurseOfTheStench() {
        super("curse_of_the_stench", Settings::new, PotionInfo.of("stench", 0x7D8B3A));
    }

    public boolean repelsHostiles(PlayerEntity player) {
        return settings().hostileMobsFlee && has(player);
    }

    @Override
    public void tick(ServerPlayerEntity player, int level) {
        if (player.age % INTERVAL != 0 || player.isSpectator()) {
            return;
        }
        Settings config = settings();
        Vec3d playerPos = player.getPos();

        for (PathAwareEntity mob : MobHelper.walkingMobsNear(player, config.range)) {
            if (mob instanceof Monster && !config.hostileMobsFlee) {
                continue;
            }
            if (mob.getTarget() == player) {
                mob.setTarget(null);
            }
            Vec3d away = NoPenaltyTargeting.findFrom(mob, 16, 7, playerPos);
            if (away != null && away.squaredDistanceTo(playerPos) > mob.squaredDistanceTo(playerPos)) {
                MobHelper.walkTo(mob, away, config.fleeSpeed);
            }
        }
    }

    public static final class Settings extends CurseSettings {
        public Settings() {
            super("minecraft:awkward + minecraft:rotten_flesh");
        }

        @Comment("How far away (in blocks) mobs smell you and run.")
        public double range = 10;
        @Comment("How fast mobs run away. 1.0 = their normal walking speed.")
        public double fleeSpeed = 1.3;
        @Comment("Whether hostile mobs also flee (and won't attack you).")
        public boolean hostileMobsFlee = false;
    }
}
