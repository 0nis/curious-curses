package nl.onis.curiouscurses.potions;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.recipe.BrewingRecipeRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;

public abstract class CursePotion {

    private static final int NORMAL_DURATION = 3 * 60 * 20;
    private static final int LONG_DURATION = 8 * 60 * 20;
    private static final int STRONG_DURATION = 90 * 20;

    private final String name;
    private final String curseId;
    private final CurseEffect effectType;

    private RegistryEntry<StatusEffect> effect;
    private RegistryEntry<Potion> normal;
    private RegistryEntry<Potion> longer;
    private RegistryEntry<Potion> strong;

    /**
     * @param name The potion's name (used for effect ID, potion IDs ("NAME", "long_NAME", "strong_NAME"), and lang keys
     * @param curseId The matching curse's ID
     * @param color The potion and particle color, e.g., 0x6B8E23
     */
    protected CursePotion(String name, String curseId, int color) {
        this.name = name;
        this.curseId = curseId;
        this.effectType = new CurseEffect(name, curseId, color);
    }

    /**
     * Whether this potion has a level II version (brewed with glowstone).
     * Override and return true for curses with more than one level.
     */
    protected boolean hasStrongVersion() {
        return false;
    }

    final void register() {
        effect = Registry.registerReference(Registries.STATUS_EFFECT, id(name), effectType);
        normal = registerPotion(name, NORMAL_DURATION, 0);
        longer = registerPotion("long_" + name, LONG_DURATION, 0);
        if (hasStrongVersion()) {
            strong = registerPotion("strong_" + name, STRONG_DURATION, 1);
        }
    }

    /**
     * Adds this potion's brewing recipes: the ones from the config ("recipes"), plus redstone
     * for the longer version and glowstone for the strong one.
     */
    final void registerBrewing(BrewingRecipeRegistry.Builder builder) {
        BrewingSettings.PotionSettings settings = BrewingSettings.forCurse(curseId);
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
        CursePotion from = CursePotionRegistry.byPotion(base);

        if (from != null && !BrewingSettings.forCurse(from.curseId).enabled()) {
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

    public String curseId() {
        return curseId;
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

    public RegistryEntry<Potion> strong() {
        return strong;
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