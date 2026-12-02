package nl.onis.curiouscurses.config;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

final class CommentedJsonWriter {

    private static final String INDENT = "  ";

    private CommentedJsonWriter() {}

    static String write(Gson gson, Object config, String header) {
        StringBuilder out = new StringBuilder();
        for (String line : header.split("\n")) {
            out.append("// ").append(line).append('\n');
        }
        writeObject(out, gson, config.getClass(), gson.toJsonTree(config).getAsJsonObject(), 0);
        out.append('\n');
        return out.toString();
    }

    private static void writeObject(StringBuilder out, Gson gson, Class<?> type, JsonObject json, int depth) {
        String indent = INDENT.repeat(depth + 1);
        out.append("{\n");

        List<Field> fields = new ArrayList<>();
        for (Field field : ConfigFields.of(type)) {
            if (json.has(field.getName())) {
                fields.add(field);
            }
        }

        for (int i = 0; i < fields.size(); i++) {
            Field field = fields.get(i);
            JsonElement value = json.get(field.getName());
            boolean section = ConfigFields.isSection(field) && value.isJsonObject();

            // A blank line before each section, to make the file easier to read.
            if (section && i > 0) {
                out.append('\n');
            }
            String comment = ConfigFields.comment(field);
            if (!comment.isEmpty()) {
                for (String line : comment.split("\n")) {
                    out.append(indent).append("// ").append(line).append('\n');
                }
            }

            out.append(indent).append('"').append(field.getName()).append("\": ");
            if (section) {
                writeObject(out, gson, field.getType(), value.getAsJsonObject(), depth + 1);
            } else if (value.isJsonArray()) {
                    List<String> items = new ArrayList<>();
                    value.getAsJsonArray().forEach(item -> items.add(gson.toJson(item)));
                    out.append('[').append(String.join(", ", items)).append(']');
            } else {
                out.append(gson.toJson(value));
            }
            out.append(i < fields.size() - 1 ? ",\n" : "\n");
        }

        out.append(INDENT.repeat(depth)).append('}');
    }

}
