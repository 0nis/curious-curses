package nl.onis.curiouscurses.config;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ConfigFields {

    private ConfigFields() {}

    /** The options of a config class, in the order they're written (the same fields Gson saves). */
    public static List<Field> of(Class<?> type) {
        List<Field> fields = new ArrayList<>();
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

    /** Whether this option is a whole section (like curseOfTheAvian) rather than a single value. */
    public static boolean isSection(Field field) {
        Class<?> type = field.getType();
        return type.getEnclosingClass() == ModConfig.class && !type.isEnum();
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
     * Copies the default for every option that's null in {@code target}, also
     * inside sections. Gson leaves an option null when the file says "null".
     */
    public static void fillNulls(Object target, Object defaults) {
        try {
            for (Field field : of(target.getClass())) {
                Object value = field.get(target);
                Object fallback = field.get(defaults);
                if (value == null) {
                    field.set(target, fallback);
                } else if (isSection(field) && fallback != null) {
                    fillNulls(value, fallback);
                }
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Couldn't fill in config defaults", e);
        }
    }
}