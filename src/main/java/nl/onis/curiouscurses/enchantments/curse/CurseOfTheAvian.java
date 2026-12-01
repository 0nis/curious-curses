package nl.onis.curiouscurses.enchantments.curse;

import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import nl.onis.curiouscurses.config.ModConfig;
import nl.onis.curiouscurses.enchantments.EnchantmentBehavior;
import nl.onis.curiouscurses.utils.MovementUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CurseOfTheAvian implements EnchantmentBehavior {

    private final Map<UUID, Integer> flapCooldowns = new HashMap<>();

    private static final Identifier PERCH_MODIFIER_ID =
            Identifier.of("curiouscurses", "curse_of_the_avian_perch");

    private static final List<RegistryEntry<EntityAttribute>> PERCH_ATTRIBUTES = List.of(
            EntityAttributes.GENERIC_MOVEMENT_SPEED,
            EntityAttributes.GENERIC_JUMP_STRENGTH
    );

    @Override
    public void tick(ServerPlayerEntity player, int level) {
        UUID uuid = player.getUuid();

        int cooldown = flapCooldowns.getOrDefault(uuid, 0);
        if (cooldown > 0) {
            flapCooldowns.put(uuid, cooldown - 1);
        }

        if (config().preventFallDamage) {
            preventFallDamage(player);
        }
        handleWater(player);
        handlePowderedSnow(player);
        handlePerch(player);
    }

    @Override
    public void tickInactive(ServerPlayerEntity player) {
        // Armor taken off (or enchantment gone) mid-perch: don't leave them frozen.
        setPerching(player, false);
    }

    @Override
    public void onClientAction(ServerPlayerEntity player, int level, String action) {
        switch (action) {
            case "jump" -> flap(player);
            case "move_forward" -> hop(player, MovementUtils.forward(player));
            case "move_backward" -> hop(player, MovementUtils.backward(player));
            case "move_left" -> hop(player, MovementUtils.left(player));
            case "move_right" -> hop(player, MovementUtils.right(player));
            default -> {}
        }
    }

    @Override
    public Identifier getId() {
        return Identifier.of(
                "curiouscurses",
                "curse_of_the_avian"
        );
    }

    private static ModConfig.Avian config() {
        return ModConfig.get().curseOfTheAvian;
    }

    private void flap(ServerPlayerEntity player) {
        if (player.isOnGround() || player.isSubmergedInWater()) {
            return;
        }

        UUID uuid = player.getUuid();
        if (flapCooldowns.getOrDefault(uuid, 0) > 0) {
            return;
        }

        ModConfig.Avian config = config();
        Vec3d current = player.getVelocity();
        Vec3d look = player.getRotationVector();

        player.setVelocity(
                current.x + look.x * config.flapHorizontalStrength,
                config.flapVerticalStrength,
                current.z + look.z * config.flapHorizontalStrength
        );

        player.velocityModified = true;

        flapCooldowns.put(
                uuid,
                config.flapCooldownTicks
        );
    }

    private void hop(ServerPlayerEntity player, Vec3d direction) {
        if (!player.isOnGround() || player.isSneaking()) {
            return;
        }

        ModConfig.Avian config = config();
        direction = direction
                .normalize()
                .multiply(config.hopHorizontalStrength);

        player.setVelocity(
                direction.x,
                config.hopVerticalStrength,
                direction.z
        );

        player.velocityModified = true;
    }

    private void preventFallDamage(ServerPlayerEntity player) {
        player.fallDistance = 0;
    }

    private void handlePerch(ServerPlayerEntity player) {
        boolean perching = config().sneakMode == ModConfig.SneakMode.PERCH
                && player.isSneaking()
                && player.isOnGround();
        setPerching(player, perching);

        if (!perching) {
            return;
        }

        if (!config().perchRegeneration) {
            return;
        }

        player.addStatusEffect(
                new StatusEffectInstance(
                        StatusEffects.REGENERATION,
                        ModConfig.get().effectDurationTicks,
                        config().perchRegenerationAmplifier,
                        true,
                        false,
                        false
                )
        );
    }

    private static void setPerching(ServerPlayerEntity player, boolean perching) {
        for (RegistryEntry<EntityAttribute> attribute : PERCH_ATTRIBUTES) {
            EntityAttributeInstance instance = player.getAttributeInstance(attribute);
            if (instance == null) {
                continue;
            }

            boolean applied = instance.hasModifier(PERCH_MODIFIER_ID);
            if (perching && !applied) {
                // Temporary = not saved with the player, so it can't get stuck after a relog.
                instance.addTemporaryModifier(new EntityAttributeModifier(
                        PERCH_MODIFIER_ID,
                        -1.0,
                        EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                ));
            } else if (!perching && applied) {
                instance.removeModifier(PERCH_MODIFIER_ID);
            }
        }
    }

    private void handleWater(ServerPlayerEntity player) {
        if (!player.isSubmergedInWater()) {
            return;
        }

        player.addStatusEffect(
                new StatusEffectInstance(
                        StatusEffects.WEAKNESS,
                        ModConfig.get().effectDurationTicks,
                        config().waterWeaknessAmplifier,
                        true,
                        false,
                        false
                )
        );

        player.setVelocity(
                player.getVelocity().x,
                config().waterLiftVelocity,
                player.getVelocity().z
        );
        player.velocityModified = true;
    }

    private void handlePowderedSnow(ServerPlayerEntity player) {
        if (!player.inPowderSnow) {
            return;
        }

        Vec3d velocity = player.getVelocity();
        player.setVelocity(
                velocity.x,
                config().powderSnowLiftVelocity,
                velocity.z
        );
        player.velocityModified = true;
    }

}
