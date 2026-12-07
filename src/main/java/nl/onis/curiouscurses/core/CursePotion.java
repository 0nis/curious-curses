package nl.onis.curiouscurses.core;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.recipe.BrewingRecipeRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;
import nl.onis.curiouscurses.curses.Curses;

/**
 * A curse's potion: its status effect, the normal, longer and level II potions, and their
 * brewing recipes. Every {@link Curse} makes one from its {@link PotionInfo}.
 */
public final class CursePotion {

    private static final int NORMAL_DURATION = 3 * 60 * 20;
    private static final int LONG_DURATION = 8 * 60 * 20;
    private static final int STRONG_DURATION = 90 * 20;

    private final Curse<?> curse;
    private final String name;
    private final boolean levelTwo;
    private final CurseEffect effectType;

    private RegistryEntry<StatusEffect> effect;
    private RegistryEntry<Potion> normal;
    private RegistryEntry<Potion> longer;
    private RegistryEntry<Potion> strong;

    CursePotion(Curse<?> curse, PotionInfo info) {
        this.curse = curse;
        this.name = info.name();
        this.levelTwo = info.levelTwo();
        this.effectType = new CurseEffect(curse, info.name(), info.color());
    }

    /** Registers the effect and potions. Called once for every curse, when the mod loads. */
    public void register() {
        effect = Registry.registerReference(Registries.STATUS_EFFECT, id(name), effectType);
        normal = registerPotion(name, NORMAL_DURATION, 0);
        longer = registerPotion("long_" + name, LONG_DURATION, 0);
        if (levelTwo) {
            strong = registerPotion("strong_" + name, STRONG_DURATION, 1);
        }
    }

    /**
     * Adds this potion's brewing recipes: the ones from the config ("recipes"), plus redstone
     * for the longer version and glowstone for the strong one.
     */
    public void registerBrewing(BrewingRecipeRegistry.Builder builder) {
        BrewingSettings.PotionSettings settings = BrewingSettings.forCurse(curse.id());
        if (!settings.enabled()) {
            return;
        }
        for (String recipe : settings.recipes()) {
            BrewingRecipe.parse(recipe, name).ifPresent(parsed -> addRecipe(builder, parsed));
        }
        builder.registerPotionRecipe(normal, Items.REDSTONE, longer);
        if (strong != null) {
            builder.registerPotionRecipe(normal, Items.GLOWSTONE_DUST, strong);
        }
    }

    private void addRecipe(BrewingRecipeRegistry.Builder builder, BrewingRecipe recipe) {
        RegistryEntry<Potion> base = recipe.base();
        CursePotion from = Curses.potionOf(base);

        if (from != null && !BrewingSettings.forCurse(from.curse.id()).enabled()) {
            // The base potion can't be brewed, so fall back to the usual start of every potion.
            CuriousCursesMod.LOGGER.info("The {} potion is turned off, so {} is brewed from an Awkward Potion instead",
                    from.name, name);
            builder.registerPotionRecipe(Potions.AWKWARD, recipe.ingredient(), normal);
            return;
        }

        builder.registerPotionRecipe(base, recipe.ingredient(), normal);
        if (from != null) {
            // Brewed from another curse potion: its longer and stronger versions turn into ours too,
            // like vanilla's Potion of Swiftness turning into Slowness.
            builder.registerPotionRecipe(from.longer, recipe.ingredient(), longer);
            if (from.strong != null && strong != null) {
                builder.registerPotionRecipe(from.strong, recipe.ingredient(), strong);
            }
        }
    }

    public Curse<?> curse() {
        return curse;
    }

    /** The potion's name, like "avian". */
    public String name() {
        return name;
    }

    public RegistryEntry<StatusEffect> effect() {
        return effect;
    }

    public RegistryEntry<Potion> normal() {
        return normal;
    }

    public RegistryEntry<Potion> longer() {
        return longer;
    }

    /** The level II potion, or null if this potion has none. */
    public RegistryEntry<Potion> strong() {
        return strong;
    }

    /** Whether this potion is one of ours: the normal, longer or level II version. */
    public boolean isVersion(RegistryEntry<Potion> potion) {
        return potion.equals(normal) || potion.equals(longer) || potion.equals(strong);
    }

    public boolean isEnabled() {
        return effectType.isEnabled();
    }

    private RegistryEntry<Potion> registerPotion(String id, int duration, int amplifier) {
        Potion potion = new Potion(
                CuriousCursesMod.MOD_ID + "." + name,
                new StatusEffectInstance(effect, duration, amplifier)
        );
        return Registry.registerReference(Registries.POTION, id(id), potion);
    }

    private static Identifier id(String path) {
        return Identifier.of(CuriousCursesMod.MOD_ID, path);
    }
}