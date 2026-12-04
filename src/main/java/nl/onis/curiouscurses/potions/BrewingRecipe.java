package nl.onis.curiouscurses.potions;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;

import java.util.Optional;

/**
 * One brewing recipe from the config, like "minecraft:awkward + minecraft:bone_meal":
 * a base potion, and the ingredient that turns it into a curse potion.
 */
public record BrewingRecipe(RegistryEntry<Potion> base, Item ingredient) {

    /**
     * Reads a recipe. "minecraft:" can be left out, so "awkward + bone_meal" works too.
     * Mistakes are logged and skipped, so one typo doesn't break the other recipes.
     *
     * @param text The recipe, as written in the config
     * @param potionName Which potion it's for, for the log
     */
    public static Optional<BrewingRecipe> parse(String text, String potionName) {
        String[] parts = text.split("\\+");
        if (parts.length != 2) {
            return skip(text, potionName, "it should look like \"minecraft:awkward + minecraft:bone_meal\"");
        }

        Identifier baseId = Identifier.tryParse(parts[0].trim());
        Optional<RegistryEntry.Reference<Potion>> base =
                baseId == null ? Optional.empty() : Registries.POTION.getEntry(baseId);
        if (base.isEmpty()) {
            return skip(text, potionName, "there's no potion called \"" + parts[0].trim() + "\"");
        }

        Identifier ingredientId = Identifier.tryParse(parts[1].trim());
        Optional<Item> ingredient =
                ingredientId == null ? Optional.empty() : Registries.ITEM.getOrEmpty(ingredientId);
        if (ingredient.isEmpty() || ingredient.get() == Items.AIR) {
            return skip(text, potionName, "there's no item called \"" + parts[1].trim() + "\"");
        }

        return Optional.of(new BrewingRecipe(base.get(), ingredient.get()));
    }

    private static Optional<BrewingRecipe> skip(String text, String potionName, String reason) {
        CuriousCursesMod.LOGGER.warn("Skipping brewing recipe \"{}\" for the {} potion: {}", text, potionName, reason);
        return Optional.empty();
    }
}