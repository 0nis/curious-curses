package nl.onis.curiouscurses.core;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;
import nl.onis.curiouscurses.config.ConfigFields;
import nl.onis.curiouscurses.config.ModConfig;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * One curse: its enchantment, its potion, and what it does.
 *
 * Every curse extends this and is listed once in {@link nl.onis.curiouscurses.curses.Curses}.
 * Everything else (the potion, its brewing, the ticking, the attributes and its config section)
 * is set up from there. Override only what the curse needs.
 *
 * @param <S> The curse's settings, a class that extends {@link CurseSettings}
 */
public abstract class Curse<S extends CurseSettings> {

    private final String id;
    private final String configName;
    private final RegistryKey<Enchantment> key;
    private final CursePotion potion;

    /**
     * @param id The curse's id, like "curse_of_the_avian". Must match its file in data/curiouscurses/enchantment.
     * @param settings Makes the default settings, like {@code Settings::new}
     * @param potion What its potion looks like
     */
    protected Curse(String id, Supplier<S> settings, PotionInfo potion) {
        this.id = id;
        this.configName = ConfigFields.camelCase(id);
        this.key = RegistryKey.of(RegistryKeys.ENCHANTMENT, Identifier.of(CuriousCursesMod.MOD_ID, id));
        this.potion = new CursePotion(this, potion);
        ModConfig.addSection(configName, settings);
    }

    /** This curse's current settings, from the config file. */
    @SuppressWarnings("unchecked")
    public S settings() {
        return (S) ModConfig.get().section(configName);
    }

    /*
     * ┌──────────────┐
     * │ What it does │
     * └──────────────┘
     */

    /**
     * The attributes this curse changes, like size or reach. They're applied automatically
     * (see {@link CurseAttributeManager}), and the potion uses the same list.
     */
    public List<CurseAttribute> attributes() {
        return List.of();
    }

    /**
     * Called once when the mod loads. Register event listeners here.
     */
    public void registerEvents() {}

    /**
     * Called every tick while the player has the curse.
     *
     * @param level The curse's level, from armor or a potion, whichever is higher
     */
    public void tick(ServerPlayerEntity player, int level) {}

    /**
     * Called every tick while the player does NOT have the curse.
     * Use this to clean up anything {@link #tick} applied.
     */
    public void tickInactive(ServerPlayerEntity player) {}

    /**
     * Called when the player's game sends an action, like "jump" (see ClientInputHandler).
     */
    public void onClientAction(ServerPlayerEntity player, int level, String action) {}

    /*
     * ┌───────────────────┐
     * │ Who has the curse │
     * └───────────────────┘
     */

    /**
     * Whether this entity has the curse, from armor or a potion.
     */
    public boolean has(LivingEntity entity) {
        return level(entity) > 0;
    }

    /**
     * The curse's level: from armor or a potion, whichever is higher. 0 if it doesn't have it.
     */
    public int level(LivingEntity entity) {
        return Math.max(enchantmentLevel(entity), potionLevel(entity));
    }

    /**
     * The level from enchanted armor. 0 if the enchantment is turned off in the config.
     */
    public int enchantmentLevel(LivingEntity entity) {
        return entity.getWorld().getRegistryManager()
                .get(RegistryKeys.ENCHANTMENT)
                .getEntry(key)
                .map(enchantment -> EnchantmentHelper.getEquipmentLevel(enchantment, entity))
                .orElse(0);
    }

    /**
     * The level from the potion. 0 if the potion is turned off in the config.
     */
    public int potionLevel(LivingEntity entity) {
        if (!potion.isEnabled()) {
            return 0;
        }
        StatusEffectInstance effect = entity.getStatusEffect(potion.effect());
        return effect == null ? 0 : effect.getAmplifier() + 1;
    }

    /*
     * ┌─────────┐
     * │ Details │
     * └─────────┘
     */

    /**
     * The curse's id, like "curse_of_the_avian".
     */
    public String id() {
        return id;
    }

    /**
     * The curse's section in the config file, like "curseOfTheAvian".
     */
    public String configName() {
        return configName;
    }

    /**
     * The enchantment's registry key.
     */
    public RegistryKey<Enchantment> key() {
        return key;
    }

    public CursePotion potion() {
        return potion;
    }

    /**
     * The curse's name for messages: "curse_of_the_avian" becomes "Curse of the Avian".
     */
    public String displayName() {
        StringBuilder name = new StringBuilder();
        for (String word : id.split("_")) {
            boolean small = !name.isEmpty() && (word.equals("of") || word.equals("the"));
            name.append(name.isEmpty() ? "" : " ")
                    .append(small ? word : word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1));
        }
        return name.toString();
    }
}
