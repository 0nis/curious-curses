package nl.onis.curiouscurses.config;

import com.google.gson.annotations.SerializedName;
import nl.onis.curiouscurses.CuriousCursesMod;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ConfigFields {

    private ConfigFields() {}

    /**
     * The options of a config class, in the order they're written (the same fields Gson saves).
     * Options from a parent class (like CurseSettings) come first.
     */
    public static List<Field> of(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        Class<?> parent = type.getSuperclass();
        if (parent != null && parent != Object.class) {
            fields.addAll(of(parent));
        }
        for (Field field : type.getDeclaredFields()) {
            int modifiers = field.getModifiers();
            if (Modifier.isStatic(modifiers) || Modifier.isTransient(modifiers)) {
                continue;
            }
            field.setAccessible(true);
            fields.add(field);
        }
        return fields;
    }

    /** The option's comment, or an empty string if it has none. */
    public static String comment(Field field) {
        Comment comment = field.getAnnotation(Comment.class);
        return comment == null ? "" : comment.value();
    }

    public static boolean isHidden(Field field) {
        return field.isAnnotationPresent(Hidden.class);
    }

    /** Whether the option only changes what this player sees (see {@link ClientSide}). */
    public static boolean isClientSide(Field field) {
        return field.isAnnotationPresent(ClientSide.class);
    }

    /** Turns an id into a config name: "curse_of_the_avian" becomes "curseOfTheAvian". */
    public static String camelCase(String id) {
        StringBuilder name = new StringBuilder();
        for (String word : id.split("_")) {
            name.append(name.isEmpty() ? word : Character.toUpperCase(word.charAt(0)) + word.substring(1));
        }
        return name.toString();
    }

    /** Turns an option name into a label: "flapCooldownTicks" becomes "Flap cooldown ticks". */
    public static String label(String name) {
        String spaced = name.replaceAll("([a-z0-9])([A-Z])", "$1 $2").toLowerCase(Locale.ROOT);
        return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }

    /** Turns a section name into a title: "curseOfTheAvian" becomes "Curse of the Avian". */
    public static String title(String name) {
        String[] words = label(name).split(" ");
        StringBuilder title = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            boolean small = i > 0 && (word.equals("of") || word.equals("the") || word.equals("and"));
            if (!small) {
                word = Character.toUpperCase(word.charAt(0)) + word.substring(1);
            }
            title.append(i == 0 ? "" : " ").append(word);
        }
        return title.toString();
    }

    /**
     * Copies the default for every option that's null in {@code target}.
     *
     * @param path Put in front of option names in the warning, like "curseOfTheAvian."
     */
    public static void fillNulls(Object target, Object defaults, String path) {
        try {
            for (Field field : of(target.getClass())) {
                Object fallback = field.get(defaults);
                if (field.get(target) == null) {
                    if (fallback instanceof Enum<?> choice) {
                        CuriousCursesMod.LOGGER.warn("Unknown {} in config, using \"{}\" (valid: {})",
                                path + field.getName(), choiceName(choice), validChoices(choice.getDeclaringClass()));
                    }
                    field.set(target, fallback);
                }
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Couldn't fill in config defaults", e);
        }
    }

    /** How a choice is written in the config: its @SerializedName, like "perch". */
    private static String choiceName(Enum<?> choice) {
        try {
            SerializedName name = choice.getDeclaringClass().getField(choice.name()).getAnnotation(SerializedName.class);
            return name != null ? name.value() : choice.name().toLowerCase(Locale.ROOT);
        } catch (NoSuchFieldException e) {
            return choice.name().toLowerCase(Locale.ROOT);
        }
    }

    private static String validChoices(Class<? extends Enum<?>> type) {
        StringBuilder valid = new StringBuilder();
        for (Enum<?> choice : type.getEnumConstants()) {
            valid.append(valid.isEmpty() ? "" : ", ").append('"').append(choiceName(choice)).append('"');
        }
        return valid.toString();
    }
}