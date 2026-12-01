package nl.onis.curiouscurses.client.modmenu;

import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import nl.onis.curiouscurses.config.ConfigFields;
import nl.onis.curiouscurses.config.ModConfig;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Locale;

public final class ClothConfigScreen {

    private ClothConfigScreen() {}

    public static Screen create(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.literal("Curious Curses"))
                .setSavingRunnable(ModConfig::save);
        ConfigEntryBuilder entries = builder.entryBuilder();

        ModConfig config = ModConfig.get();
        ModConfig defaults = new ModConfig();

        ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));
        general.addEntry(entries.startTextDescription(Text.literal(
                "These settings are used by the server. In singleplayer, that's you, so changes apply "
                        + "right away. On a multiplayer server, only the server's own config counts, "
                        + "so changing them here does nothing there."
        ).formatted(Formatting.YELLOW)).build());

        try {
            for (Field field : ConfigFields.of(ModConfig.class)) {
                if (ConfigFields.isHidden(field)) {
                    continue;
                }
                if (ConfigFields.isSection(field)) {
                    ConfigCategory category = builder.getOrCreateCategory(
                            Text.literal(ConfigFields.title(field.getName()))
                    );
                    Object section = field.get(config);
                    Object sectionDefaults = field.get(defaults);
                    for (Field option : ConfigFields.of(field.getType())) {
                        if (!ConfigFields.isHidden(option)) {
                            addOption(category, entries, option, section, sectionDefaults);
                        }
                    }
                } else {
                    addOption(general, entries, field, config, defaults);
                }
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Couldn't read the config", e);
        }

        return builder.build();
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

    private static void set(Field field, Object owner, Object value) {
        try {
            field.set(owner, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Couldn't save config option " + field.getName(), e);
        }
    }
}
