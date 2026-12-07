package nl.onis.curiouscurses.config;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Writes the config as JSON5, with each option's {@link Comment} above it: first the general
 * options, then every section (like "curseOfTheAvian") with a blank line before it.
 */
final class CommentedJsonWriter {

    private static final String INDENT = "  ";

    private CommentedJsonWriter() {}

    /** One option or section in an object. {@code type} is set for sections. */
    private record Entry(String name, String comment, JsonElement value, Class<?> type) {}

    static String write(Gson gson, ModConfig config, String header) {
        StringBuilder out = new StringBuilder();
        for (String line : header.split("\n")) {
            out.append("// ").append(line).append('\n');
        }

        List<Entry> entries = options(ModConfig.class, gson.toJsonTree(config).getAsJsonObject());
        for (ModConfig.Section section : config.sections()) {
            entries.add(new Entry(section.name(), "", gson.toJsonTree(section.value()), section.value().getClass()));
        }
        writeObject(out, gson, entries, 0);
        out.append('\n');
        return out.toString();
    }

    /** The options of a config class that are in its JSON, in order. */
    private static List<Entry> options(Class<?> type, JsonObject json) {
        List<Entry> entries = new ArrayList<>();
        for (Field field : ConfigFields.of(type)) {
            if (json.has(field.getName())) {
                entries.add(new Entry(field.getName(), ConfigFields.comment(field), json.get(field.getName()), null));
            }
        }
        return entries;
    }

    private static void writeObject(StringBuilder out, Gson gson, List<Entry> entries, int depth) {
        String indent = INDENT.repeat(depth + 1);
        out.append("{\n");

        for (int i = 0; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            boolean section = entry.type() != null && entry.value().isJsonObject();

            // A blank line before each section, to make the file easier to read.
            if (section && i > 0) {
                out.append('\n');
            }
            if (!entry.comment().isEmpty()) {
                for (String line : entry.comment().split("\n")) {
                    out.append(indent).append("// ").append(line).append('\n');
                }
            }

            out.append(indent).append('"').append(entry.name()).append("\": ");
            if (section) {
                writeObject(out, gson, options(entry.type(), entry.value().getAsJsonObject()), depth + 1);
            } else if (entry.value().isJsonArray()) {
                List<String> items = new ArrayList<>();
                entry.value().getAsJsonArray().forEach(item -> items.add(gson.toJson(item)));
                out.append('[').append(String.join(", ", items)).append(']');
            } else {
                out.append(gson.toJson(entry.value()));
            }
            out.append(i < entries.size() - 1 ? ",\n" : "\n");
        }

        out.append(INDENT.repeat(depth)).append('}');
    }
}
