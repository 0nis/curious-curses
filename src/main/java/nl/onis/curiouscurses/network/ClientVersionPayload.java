package nl.onis.curiouscurses.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;

public record ClientVersionPayload(String version) implements CustomPayload {

    public static final Id<ClientVersionPayload> ID =
            new Id<>(Identifier.of(CuriousCursesMod.MOD_ID, "client_version"));

    public static final PacketCodec<ByteBuf, ClientVersionPayload> CODEC =
            PacketCodecs.STRING.xmap(ClientVersionPayload::new, ClientVersionPayload::version);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }

}