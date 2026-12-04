package nl.onis.curiouscurses.client.modmenu;

import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import nl.onis.curiouscurses.config.ConfigFields;
import nl.onis.curiouscurses.config.ModConfig;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class ClothConfigScreen {

    private static final Text SERVER_NOTE = Text.literal(
            "You're playing on someone else's world, so only the settings for what you see are shown here. "
                    + "Everything else is decided by the server. If it's your server, change them in "
                    + "config/curiouscurses.json5 on the server and run /curiouscurses reload. "
                    + "On a LAN world, ask the host to change them."
    ).formatted(Formatting.YELLOW);

    private ClothConfigScreen() {}

    private static boolean onSomeoneElsesWorld() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.world != null && !client.isIntegratedServerRunning();
    }

    private static boolean shown(Field field, boolean clientSideOnly) {
        return !ConfigFields.isHidden(field) && (!clientSideOnly || ConfigFields.isClientSide(field));
    }

    public static Screen create(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.literal("Curious Curses"))
                .setSavingRunnable(ModConfig::save);
        ConfigEntryBuilder entries = builder.entryBuilder();

        ModConfig config = ModConfig.get();
        ModConfig defaults = new ModConfig();
        boolean clientSideOnly = onSomeoneElsesWorld();

        try {
            for (Field field : ConfigFields.of(ModConfig.class)) {
                if (ConfigFields.isHidden(field)) {
                    continue;
                }
                if (ConfigFields.isSection(field)) {
                    List<Field> options = ConfigFields.of(field.getType()).stream()
                            .filter(option -> shown(option, clientSideOnly))
                            .toList();
                    if (options.isEmpty()) {
                        continue;
                    }
                    ConfigCategory category = category(builder, entries, ConfigFields.title(field.getName()), clientSideOnly);
                    Object section = field.get(config);
                    Object sectionDefaults = field.get(defaults);
                    for (Field option : options) {
                        addOption(category, entries, option, section, sectionDefaults);
                    }
                } else if (shown(field, clientSideOnly)) {
                    addOption(category(builder, entries, "General", clientSideOnly), entries, field, config, defaults);
                }
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Couldn't read the config", e);
        }

        return builder.build();
    }

    private static ConfigCategory category(ConfigBuilder builder, ConfigEntryBuilder entries,
                                           String title, boolean clientSideOnly) {
        Text name = Text.literal(title);
        boolean isNew = !builder.hasCategory(name);
        ConfigCategory category = builder.getOrCreateCategory(name);
        if (isNew && clientSideOnly) {
            category.addEntry(entries.startTextDescription(SERVER_NOTE).build());
        }
        return category;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void addOption(
            ConfigCategory category,
            ConfigEntryBuilder entries,
            Field field,
            Object owner,
            Object defaults
    ) throws IllegalAccessException {
        Text label = Text.literal(ConfigFields.label(field.getName()));
        Text[] tooltip = Arrays.stream(ConfigFields.comment(field).split("\n"))
                .filter(line -> !line.isEmpty())
                .map(Text::literal)
                .toArray(Text[]::new);
        Class<?> type = field.getType();

        AbstractConfigListEntry<?> entry;
        if (type == boolean.class) {
            entry = entries.startBooleanToggle(label, field.getBoolean(owner))
                    .setDefaultValue(field.getBoolean(defaults))
                    .setTooltip(tooltip)
                    .setSaveConsumer(value -> set(field, owner, value))
                    .build();
        } else if (type == int.class) {
            entry = entries.startIntField(label, field.getInt(owner))
                    .setDefaultValue(field.getInt(defaults))
                    .setTooltip(tooltip)
                    .setSaveConsumer(value -> set(field, owner, value))
                    .build();
        } else if (type == double.class) {
            entry = entries.startDoubleField(label, field.getDouble(owner))
                    .setDefaultValue(field.getDouble(defaults))
                    .setTooltip(tooltip)
                    .setSaveConsumer(value -> set(field, owner, value))
                    .build();
        } else if (type == float.class) {
            entry = entries.startFloatField(label, field.getFloat(owner))
                    .setDefaultValue(field.getFloat(defaults))
                    .setTooltip(tooltip)
                    .setSaveConsumer(value -> set(field, owner, value))
                    .build();
        } else if (type.isEnum()) {
            entry = entries.startEnumSelector(label, (Class) type, (Enum) field.get(owner))
                    .setDefaultValue((Enum) field.get(defaults))
                    .setEnumNameProvider(value -> Text.literal(((Enum<?>) value).name().toLowerCase(Locale.ROOT)))
                    .setTooltip(tooltip)
                    .setSaveConsumer(value -> set(field, owner, value))
                    .build();
        } else if (isDoubleList(field)) {
            entry = entries.startDoubleList(label, (List<Double>) field.get(owner))
                    .setDefaultValue((List<Double>) field.get(defaults))
                    .setTooltip(tooltip)
                    .setExpanded(true)
                    .setSaveConsumer(value -> set(field, owner, new ArrayList<>(value)))
                    .build();
        } else if (isStringList(field)) {
            entry = entries.startStrList(label, (List<String>) field.get(owner))
                    .setDefaultValue((List<String>) field.get(defaults))
                    .setTooltip(tooltip)
                    .setExpanded(true)
                    .setSaveConsumer(value -> set(field, owner, new ArrayList<>(value)))
                    .build();
        } else if (type == String.class) {
            entry = entries.startStrField(label, (String) field.get(owner))
                    .setDefaultValue((String) field.get(defaults))
                    .setTooltip(tooltip)
                    .setSaveConsumer(value -> set(field, owner, value))
                    .build();
        } else {
            return;
        }
        category.addEntry(entry);
    }

    /** Whether the option is a List<Double>, like the per-level values of an attribute. */
    private static boolean isDoubleList(Field field) {
        return field.getType() == List.class
                && field.getGenericType() instanceof ParameterizedType generic
                && generic.getActualTypeArguments()[0] == Double.class;
    }

    /** Whether the option is a List<String>, like a potion's brewing recipes. */
    private static boolean isStringList(Field field) {
        return field.getType() == List.class
                && field.getGenericType() instanceof ParameterizedType generic
                && generic.getActualTypeArguments()[0] == String.class;
    }

    private static void set(Field field, Object owner, Object value) {
        try {
            field.set(owner, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Couldn't save config option " + field.getName(), e);
        }
    }
}
