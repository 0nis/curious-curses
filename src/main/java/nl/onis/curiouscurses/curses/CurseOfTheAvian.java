package nl.onis.curiouscurses.curses;

import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import nl.onis.curiouscurses.config.ModConfig;
import nl.onis.curiouscurses.core.CurseAttribute;
import nl.onis.curiouscurses.core.Curse;
import com.google.gson.annotations.SerializedName;
import nl.onis.curiouscurses.core.CurseSettings;
import nl.onis.curiouscurses.config.Comment;
import nl.onis.curiouscurses.config.ClientSide;
import nl.onis.curiouscurses.core.PotionInfo;
import nl.onis.curiouscurses.holders.ParrotHolder;
import nl.onis.curiouscurses.utils.MovementUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CurseOfTheAvian extends Curse<CurseOfTheAvian.Settings> {

    private final Map<UUID, Integer> flapCooldowns = new HashMap<>();

    private static final Identifier PERCH_MODIFIER_ID =
            Identifier.of("curiouscurses", "curse_of_the_avian_perch");

    private static final List<RegistryEntry<EntityAttribute>> PERCH_ATTRIBUTES = List.of(
            EntityAttributes.GENERIC_MOVEMENT_SPEED,
            EntityAttributes.GENERIC_JUMP_STRENGTH
    );

    private final List<CurseAttribute> attributes = List.of(
            new CurseAttribute("scale", EntityAttributes.GENERIC_SCALE,
                    Operation.ADD_MULTIPLIED_TOTAL, () -> settings().scale),
            new CurseAttribute("block_reach", EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE,
                    Operation.ADD_VALUE, () -> settings().blockReach),
            new CurseAttribute("entity_reach", EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE,
                    Operation.ADD_VALUE, () -> settings().entityReach),
            new CurseAttribute("health", EntityAttributes.GENERIC_MAX_HEALTH,
                    Operation.ADD_VALUE, () -> settings().maxHealth),
            new CurseAttribute("gravity", EntityAttributes.GENERIC_GRAVITY,
                    Operation.ADD_VALUE, () -> settings().gravity),
            new CurseAttribute("movement_speed", EntityAttributes.GENERIC_MOVEMENT_SPEED,
                    Operation.ADD_MULTIPLIED_TOTAL, () -> settings().movementSpeed),
            new CurseAttribute("step_height", EntityAttributes.GENERIC_STEP_HEIGHT,
                    Operation.ADD_VALUE, () -> settings().stepHeight)
    );

    public CurseOfTheAvian() {
        super("curse_of_the_avian", Settings::new, PotionInfo.of("avian", 0xD9D2C0));
    }

    @Override
    public List<CurseAttribute> attributes() {
        return attributes;
    }

    @Override
    public void tick(ServerPlayerEntity player, int level) {
        UUID uuid = player.getUuid();

        int cooldown = flapCooldowns.getOrDefault(uuid, 0);
        if (cooldown > 0) {
            flapCooldowns.put(uuid, cooldown - 1);
        }

        if (settings().preventFallDamage) {
            preventFallDamage(player);
        }
        handleWater(player);
        handlePowderedSnow(player);
        handlePerch(player);
        ((ParrotHolder) player).curiouscurses$setParrot(settings().parrotForm);
    }

    @Override
    public void tickInactive(ServerPlayerEntity player) {
        setPerching(player, false);
        ((ParrotHolder) player).curiouscurses$setParrot(false);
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

    private void flap(ServerPlayerEntity player) {
        if (player.isOnGround() || player.isSubmergedInWater()) {
            return;
        }

        UUID uuid = player.getUuid();
        if (flapCooldowns.getOrDefault(uuid, 0) > 0) {
            return;
        }

        Settings config = settings();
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

        Settings config = settings();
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
        boolean perching = settings().sneakMode == SneakMode.PERCH
                && player.isSneaking()
                && player.isOnGround();
        setPerching(player, perching);

        if (!perching) {
            return;
        }

        if (!settings().perchRegeneration) {
            return;
        }

        player.addStatusEffect(
                new StatusEffectInstance(
                        StatusEffects.REGENERATION,
                        ModConfig.get().effectDurationTicks,
                        settings().perchRegenerationAmplifier,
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
                        settings().waterWeaknessAmplifier,
                        true,
                        false,
                        false
                )
        );

        player.setVelocity(
                player.getVelocity().x,
                settings().waterLiftVelocity,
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
                settings().powderSnowLiftVelocity,
                velocity.z
        );
        player.velocityModified = true;
    }

    public static final class Settings extends CurseSettings {
        public Settings() {
            super("minecraft:awkward + minecraft:feather");
        }

        @Comment("Whether you turn into a parrot. Everyone sees it, also with the potion.")
        public boolean parrotForm = true;
        @ClientSide
        @Comment("Whether parrot players are made from their own skin. If false, they're normal parrots in a random color."
                + CLIENT_SIDE_COMMENT)
        public boolean parrotSkin = true;
        @ClientSide
        @Comment("What the faces of parrot players look like. Only used when parrotSkin is true.\n"
                + "\"parrot\": parrot eyes and a beak. \"skin\": the player's own face, stretched to fit."
                + CLIENT_SIDE_COMMENT)
        public ParrotFace parrotFace = ParrotFace.PARROT;
        @Comment(SCALE_COMMENT)
        public List<Double> scale = List.of(-0.6);
        @Comment(BLOCK_REACH_COMMENT)
        public List<Double> blockReach = List.of(-1.5);
        @Comment(ENTITY_REACH_COMMENT)
        public List<Double> entityReach = List.of(-0.75);
        @Comment("Change to your max health. 2 = one heart. Normal health is 20." + PER_LEVEL)
        public List<Double> maxHealth = List.of(-8.0);
        @Comment("Change to gravity, which makes you fall more slowly. Normal gravity is 0.08." + PER_LEVEL)
        public List<Double> gravity = List.of(-0.03);
        @Comment("Change to walking speed. -0.5 = half as fast." + PER_LEVEL)
        public List<Double> movementSpeed = List.of(-0.5);
        @Comment("Change to how high you can step up without jumping. Normal is 0.6 blocks." + PER_LEVEL)
        public List<Double> stepHeight = List.of(-0.1);
        @Comment("How strongly flapping (jumping in mid-air) pushes you up.")
        public double flapVerticalStrength = 0.4;
        @Comment("How strongly flapping pushes you in the direction you're looking.")
        public double flapHorizontalStrength = 0.4;
        @Comment("Minimum ticks between flaps. 20 ticks = 1 second.")
        public int flapCooldownTicks = 15;
        @Comment("How high you hop when walking on the ground.")
        public double hopVerticalStrength = 0.15;
        @Comment("How far you hop when walking on the ground.")
        public double hopHorizontalStrength = 0.08;
        @Comment("How strongly water pushes you up to the surface.")
        public double waterLiftVelocity = 0.2;
        @Comment("Level of the Weakness you get in water. 0 = Weakness I.")
        public int waterWeaknessAmplifier = 1;
        @Comment("How strongly powder snow pushes you up.")
        public double powderSnowLiftVelocity = 0.1;
        @Comment("What sneaking on the ground does.\n"
                + "\"perch\": stand completely still and heal. \"walk\": normal slow sneaking, without hopping.")
        public SneakMode sneakMode = SneakMode.PERCH;
        @Comment("Whether perching gives Regeneration. Only used when sneakMode is \"perch\".")
        public boolean perchRegeneration = true;
        @Comment("Level of the Regeneration from perching. 0 = Regeneration I.")
        public int perchRegenerationAmplifier = 0;
        @Comment("Whether you take no fall damage.")
        public boolean preventFallDamage = true;
    }

    public enum SneakMode {
        @SerializedName("perch") PERCH,
        @SerializedName("walk") WALK
    }

    public enum ParrotFace {
        @SerializedName("parrot") PARROT,
        @SerializedName("skin") SKIN
    }
}
