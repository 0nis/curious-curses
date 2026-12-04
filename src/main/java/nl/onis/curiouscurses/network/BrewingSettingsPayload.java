package nl.onis.curiouscurses.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;

public record BrewingSettingsPayload(String json) implements CustomPayload {

    public static final Id<BrewingSettingsPayload> ID =
            new Id<>(Identifier.of(CuriousCursesMod.MOD_ID, "brewing_settings"));

    public static final PacketCodec<ByteBuf, BrewingSettingsPayload> CODEC =
            PacketCodecs.string(262144).xmap(BrewingSettingsPayload::new, BrewingSettingsPayload::json);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}