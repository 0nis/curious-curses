package nl.onis.curiouscurses.config;

import nl.onis.curiouscurses.core.Curse;
import nl.onis.curiouscurses.curses.Curses;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;
import org.jetbrains.annotations.Nullable;

public record CurseEnabledCondition(String curseId) implements ResourceCondition {

    public static final MapCodec<CurseEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.STRING.fieldOf("curse").forGetter(CurseEnabledCondition::curseId)
            ).apply(instance, CurseEnabledCondition::new)
    );

    public static final ResourceConditionType<CurseEnabledCondition> TYPE = ResourceConditionType.create(
            Identifier.of(CuriousCursesMod.MOD_ID, "curse_enabled"),
            CODEC
    );

    public static void register() {
        ResourceConditions.register(TYPE);
    }

    @Override
    public ResourceConditionType<?> getType() {
        return TYPE;
    }

    @Override
    public boolean test(RegistryWrapper.@Nullable WrapperLookup registryLookup) {
        Curse<?> curse = Curses.byId(curseId);
        return curse == null || curse.settings().enchantment;
    }
}
