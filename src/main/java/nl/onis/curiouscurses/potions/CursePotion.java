package nl.onis.curiouscurses.potions;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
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
    private final String curseName;
    private final CurseEffect effectType;

    private RegistryEntry<StatusEffect> effect;
    private RegistryEntry<Potion> normal;
    private RegistryEntry<Potion> longer;
    private RegistryEntry<Potion> strong;

    /**
     * @param name The potion's name (used for effect ID, potion IDs ("NAME", "long_NAME", "strong_NAME"), and lang keys
     * @param curseName The matching curse's ID
     * @param color The potion and particle color, e.g., 0x6B8E23
     */
    protected CursePotion(String name, String curseName, int color) {
        this.name = name;
        this.curseName = curseName;
        this.effectType = new CurseEffect(name, curseName, color);
        addModifiers(effectType);
    }

    /**
     * Add the attribute changes this potion gives
     * Leave empty for potions that work through code instead.
     */
    protected void addModifiers(CurseEffect effect) {}

    /**
     * Add the recipe(s) that brew the normal potion.
     * The redstone and glowstone recipes are added automatically.
     */
    protected abstract void addRecipes(Brewing brewing);

    /**
     * Whether this potion has a level II version (brewed with glowstone).
     * By default: if its effect has more than one level.
     */
    protected boolean hasStrongVersion() {
        return effectType.maxLevel() > 1;
    }

    final void register() {
        effect = Registry.registerReference(Registries.STATUS_EFFECT, id(name), effectType);
        normal = registerPotion(name, NORMAL_DURATION, 0);
        longer = registerPotion("long_" + name, LONG_DURATION, 0);
        if (hasStrongVersion()) {
            strong = registerPotion("strong_" + name, STRONG_DURATION, 1);
        }
    }

    final void registerBrewing(BrewingRecipeRegistry.Builder builder) {
        if (!isEnabled()) {
            return;
        }
        addRecipes(new Brewing(builder, this));
        builder.registerPotionRecipe(normal, Items.REDSTONE, longer);
        if (strong != null) {
            builder.registerPotionRecipe(normal, Items.GLOWSTONE_DUST, strong);
        }
    }

    public String curseName() {
        return curseName;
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

    /** Passed to {@link #addRecipes}, to add the recipes that brew this potion. */
    public static final class Brewing {

        private final BrewingRecipeRegistry.Builder builder;
        private final CursePotion potion;

        private Brewing(BrewingRecipeRegistry.Builder builder, CursePotion potion) {
            this.builder = builder;
            this.potion = potion;
        }

        /** Brew this potion from {@code base} (e.g. Potions.AWKWARD) with {@code ingredient}. */
        public void from(RegistryEntry<Potion> base, Item ingredient) {
            builder.registerPotionRecipe(base, ingredient, potion.normal);
        }

        /**
         * Brew every version of this potion from the same version of another curse potion,
         * like vanilla's "opposite" potions (usually with a fermented spider eye).
         */
        public void corruptFrom(CursePotion other, Item ingredient) {
            builder.registerPotionRecipe(other.normal, ingredient, potion.normal);
            builder.registerPotionRecipe(other.longer, ingredient, potion.longer);
            if (other.strong != null && potion.strong != null) {
                builder.registerPotionRecipe(other.strong, ingredient, potion.strong);
            }
        }
    }
}