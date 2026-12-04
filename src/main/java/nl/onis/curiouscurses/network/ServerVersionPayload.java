package nl.onis.curiouscurses.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;

public record ServerVersionPayload(String version) implements CustomPayload {

    public static final Id<ServerVersionPayload> ID =
            new Id<>(Identifier.of(CuriousCursesMod.MOD_ID, "server_version"));

    public static final PacketCodec<ByteBuf, ServerVersionPayload> CODEC =
            PacketCodecs.STRING.xmap(ServerVersionPayload::new, ServerVersionPayload::version);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }

}