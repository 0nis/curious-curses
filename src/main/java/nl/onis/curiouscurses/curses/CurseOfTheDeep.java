package nl.onis.curiouscurses.curses;

import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;
import nl.onis.curiouscurses.config.ModConfig;
import nl.onis.curiouscurses.core.Curse;
import nl.onis.curiouscurses.core.CurseSettings;
import nl.onis.curiouscurses.config.Comment;
import nl.onis.curiouscurses.config.ClientSide;
import nl.onis.curiouscurses.core.PotionInfo;
import nl.onis.curiouscurses.holders.TailHolder;
import nl.onis.curiouscurses.utils.NightVisionHelper;

import java.util.Objects;

public class CurseOfTheDeep extends Curse<CurseOfTheDeep.Settings> {

    private static final Identifier LUCK_MODIFIER_ID =
            Identifier.of("curiouscurses", "curse_of_the_deep_luck");

    private static final String NIGHT_VISION_SOURCE = "curse_of_the_deep";

    public CurseOfTheDeep() {
        super("curse_of_the_deep", Settings::new, PotionInfo.of("deep", 0x1F8A8A));
    }

    public boolean shouldCrawl(PlayerEntity player) {
        if (player.isTouchingWater()
                || player.isSpectator()
                || player.hasVehicle()
                || player.isSleeping()
                || player.isFallFlying()
                || player.isUsingRiptide()
                || player.getAbilities().flying) {
            return false;
        }
        return has(player);
    }

    public boolean shouldForceSwim(PlayerEntity player) {
        if (player.hasVehicle() || player.getAbilities().flying || player.isSpectator()) {
            return false;
        }
        boolean inWater = player.isSwimming()
                ? player.isTouchingWater()
                : player.isSubmergedInWater();
        return inWater && has(player);
    }

    public boolean shouldFloat(PlayerEntity player) {
        return player.isTouchingWater()
                && !player.hasVehicle()
                && has(player);
    }

    public boolean isDryingOut(PlayerEntity player) {
        if (player.isTouchingWaterOrRain()
                || player.hasStatusEffect(StatusEffects.CONDUIT_POWER)
                || player.getAbilities().invulnerable
                || player.isSpectator()) {
            return false;
        }
        return has(player);
    }

    public boolean isTridentAttack(DamageSource source) {
        if (source.getSource() instanceof TridentEntity) {
            return true;
        }
        ItemStack weapon = source.getWeaponStack();
        return weapon != null && weapon.isOf(Items.TRIDENT);
    }

    @Override
    public void tick(ServerPlayerEntity player, int level) {
        Settings config = settings();
        int duration = ModConfig.get().effectDurationTicks;

        player.addStatusEffect(hiddenEffect(StatusEffects.WATER_BREATHING, duration, 0));
        player.addStatusEffect(hiddenEffect(StatusEffects.DOLPHINS_GRACE, duration, 0));

        handleNightVision(player, config.nightVisionUnderwater && player.isSubmergedInWater());
        setLuck(player, config.fishingLuck);
        ((TailHolder) player).curiouscurses$setTailColor(config.tail ? tailColor(config.tailColor) : 0);

        if (!player.isTouchingWater()) {
            player.addStatusEffect(hiddenEffect(StatusEffects.SLOWNESS, duration, config.slownessAmplifier));
        }

        int interval = config.dryOutDamageIntervalTicks;
        if (interval > 0
                && player.getAir() <= 0
                && isDryingOut(player)
                && player.age % interval == 0) {
            player.damage(player.getDamageSources().dryOut(), config.dryOutDamage);
        }
    }

    @Override
    public void tickInactive(ServerPlayerEntity player) {
        handleNightVision(player, false);
        setLuck(player, 0);
        ((TailHolder) player).curiouscurses$setTailColor(0);
    }

    private static final int DEFAULT_TAIL_COLOR = 0xFF2A9D8F;
    private static String lastTailColorText;
    private static int lastTailColor = DEFAULT_TAIL_COLOR;
    private static int tailColor(String text) {
        if (!Objects.equals(text, lastTailColorText)) {
            lastTailColorText = text;
            try {
                lastTailColor = 0xFF000000 | Integer.parseInt(text.trim().replace("#", ""), 16);
            } catch (RuntimeException e) {
                CuriousCursesMod.LOGGER.warn("Invalid curseOfTheDeep.tailColor \"{}\", using the default", text);
                lastTailColor = DEFAULT_TAIL_COLOR;
            }
        }
        return lastTailColor;
    }

    private static void handleNightVision(ServerPlayerEntity player, boolean active) {
        if (active) {
            NightVisionHelper.give(player, NIGHT_VISION_SOURCE);
        } else {
            NightVisionHelper.stop(player, NIGHT_VISION_SOURCE);
        }
    }

    private static void setLuck(ServerPlayerEntity player, double luck) {
        EntityAttributeInstance instance = player.getAttributeInstance(EntityAttributes.GENERIC_LUCK);
        if (instance == null) {
            return;
        }

        EntityAttributeModifier current = instance.getModifier(LUCK_MODIFIER_ID);
        if (current != null && current.value() == luck) {
            return;
        }
        if (current != null) {
            instance.removeModifier(LUCK_MODIFIER_ID);
        }
        if (luck != 0) {
            instance.addTemporaryModifier(new EntityAttributeModifier(
                    LUCK_MODIFIER_ID,
                    luck,
                    EntityAttributeModifier.Operation.ADD_VALUE
            ));
        }
    }

    private static StatusEffectInstance hiddenEffect(
            RegistryEntry<StatusEffect> effect,
            int duration,
            int amplifier
    ) {
        return new StatusEffectInstance(effect, duration, amplifier, true, false, false);
    }

    public static final class Settings extends CurseSettings {
        public Settings() {
            super("minecraft:awkward + minecraft:nautilus_shell");
        }

        @Comment("Whether you get a mermaid tail instead of legs. Everyone sees it, also with the potion.")
        public boolean tail = true;
        @Comment("The tail's color, as a hex code like \"#2A9D8F\".")
        public String tailColor = "#2A9D8F";
        @ClientSide
        @Comment("Whether players with a tail swim with a mermaid animation: arms forward, body moving with the tail."
                + CLIENT_SIDE_COMMENT)
        public boolean swimAnimation = true;
        @Comment("Level of the Slowness you get on land. 0 = Slowness I.")
        public int slownessAmplifier = 1;
        @Comment("Ticks between drying-out damage once you've run out of breath on land. 20 ticks = 1 second.\n"
                + "Your breath lasts 15 seconds on land, and refills in water or rain. 0 turns the damage off.")
        public int dryOutDamageIntervalTicks = 40;
        @Comment("Damage from each round of drying out. 1.0 = half a heart.")
        public float dryOutDamage = 1.0F;
        @Comment("Whether you get Night Vision underwater.")
        public boolean nightVisionUnderwater = true;
        @Comment("Trident damage multiplier while you're in water. 1.0 = no bonus.")
        public double tridentDamageMultiplier = 1.5;
        @Comment("Extra luck, like a built-in Luck of the Sea (1 per level). 0 turns it off.")
        public double fishingLuck = 2.0;
        @Comment("Whether drowned leave you alone, unless you attack them.")
        public boolean drownedIgnorePlayers = true;
        @Comment("Whether an active conduit stops you drying out on land within its range.")
        public boolean conduitProtection = true;
    }
}
