package nl.onis.curiouscurses.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ActionPayload(String action) implements CustomPayload {

    public static final Id<ActionPayload> ID =
            new Id<>(
                    Identifier.of(
                            "curiouscurses",
                            "action"
                    )
            );

    public static final PacketCodec<
                RegistryByteBuf,
            ActionPayload
                > CODEC =
            PacketCodec.tuple(
                    PacketCodecs.STRING,
                    ActionPayload::action,

                    ActionPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}