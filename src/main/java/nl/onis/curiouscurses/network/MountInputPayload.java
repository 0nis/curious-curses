package nl.onis.curiouscurses.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;

/**
 * Curse of the Mount: sent from the server to a ridden player's game,
 * with what their rider is pressing. The mount's game then moves as if the mount pressed those keys.
 *
 * @param active Whether there's a rider steering right now
 * @param forward The rider's forward/backward input, -1 to 1
 * @param sideways The rider's left/right input, -1 to 1
 * @param jumping Whether the rider is holding jump
 * @param riderYaw The direction the rider is looking, so the mount walks that way
 */
public record MountInputPayload(
        boolean active,
        float forward,
        float sideways,
        boolean jumping,
        float riderYaw,
        boolean mountCanMove
) implements CustomPayload {

    public static final Id<MountInputPayload> ID =
            new Id<>(Identifier.of(CuriousCursesMod.MOD_ID, "mount_input"));

    public static final PacketCodec<RegistryByteBuf, MountInputPayload> CODEC = PacketCodec.of(
            (payload, buf) -> {
                buf.writeBoolean(payload.active);
                buf.writeFloat(payload.forward);
                buf.writeFloat(payload.sideways);
                buf.writeBoolean(payload.jumping);
                buf.writeFloat(payload.riderYaw);
                buf.writeBoolean(payload.mountCanMove);
            },
            buf -> new MountInputPayload(
                    buf.readBoolean(),
                    buf.readFloat(),
                    buf.readFloat(),
                    buf.readBoolean(),
                    buf.readFloat(),
                    buf.readBoolean()
            )
    );

    public static final MountInputPayload STOP = new MountInputPayload(false, 0, 0, false, 0, false);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}