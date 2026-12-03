package nl.onis.curiouscurses.curses.impl;

import net.minecraft.enchantment.EnchantmentHelper;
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
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;
import nl.onis.curiouscurses.curses.CurseRegistry;
import nl.onis.curiouscurses.config.ModConfig;
import nl.onis.curiouscurses.curses.CurseBehavior;
import nl.onis.curiouscurses.holders.TailHolder;
import nl.onis.curiouscurses.potions.CursePotionRegistry;
import nl.onis.curiouscurses.utils.NightVisionHelper;

import java.util.Objects;

public class CurseOfTheDeep implements CurseBehavior {

    private static final Identifier LUCK_MODIFIER_ID =
            Identifier.of("curiouscurses", "curse_of_the_deep_luck");

    private static final String NIGHT_VISION_SOURCE = "curse_of_the_deep";

    // Shared

    public static boolean hasCurse(PlayerEntity player) {
        if (player.hasStatusEffect(CursePotionRegistry.DEEP.effect())) {
            return true;
        }
        return player.getWorld()
                .getRegistryManager()
                .get(RegistryKeys.ENCHANTMENT)
                .getEntry(CurseRegistry.CURSE_OF_THE_DEEP)
                .map(entry -> EnchantmentHelper.getEquipmentLevel(entry, player) > 0)
                .orElse(false);
    }

    /** Forced to crawl: out of water and not doing something that needs another pose. */
    public static boolean shouldCrawl(PlayerEntity player) {
        if (player.isTouchingWater()
                || player.isSpectator()
                || player.hasVehicle()
                || player.isSleeping()
                || player.isFallFlying()
                || player.isUsingRiptide()
                || player.getAbilities().flying) {
            return false;
        }
        return hasCurse(player);
    }

    /** Forced to swim (horizontal, like sprint-swimming) while in water. */
    public static boolean shouldForceSwim(PlayerEntity player) {
        if (player.hasVehicle() || player.getAbilities().flying || player.isSpectator()) {
            return false;
        }
        boolean inWater = player.isSwimming()
                ? player.isTouchingWater()
                : player.isSubmergedInWater();
        return inWater && hasCurse(player);
    }

    /** No gravity while in water, so you don't sink when idle. */
    public static boolean shouldFloat(PlayerEntity player) {
        return player.isTouchingWater()
                && !player.hasVehicle()
                && hasCurse(player);
    }

    /** Drying out: out of water and rain, and not near an active conduit */
    public static boolean isDryingOut(PlayerEntity player) {
        if (player.isTouchingWaterOrRain()
                || player.hasStatusEffect(StatusEffects.CONDUIT_POWER)
                || player.getAbilities().invulnerable
                || player.isSpectator()) {
            return false;
        }
        return hasCurse(player);
    }

    /** Whether this damage is a trident hit (thrown or melee). */
    public static boolean isTridentAttack(DamageSource source) {
        if (source.getSource() instanceof TridentEntity) {
            return true;
        }
        ItemStack weapon = source.getWeaponStack();
        return weapon != null && weapon.isOf(Items.TRIDENT);
    }

    // Server-side

    @Override
    public void tick(ServerPlayerEntity player, int level) {
        ModConfig.Deep config = ModConfig.get().curseOfTheDeep;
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

    @Override
    public Identifier getId() {
        return Identifier.of(
                "curiouscurses",
                "curse_of_the_deep"
        );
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
}
