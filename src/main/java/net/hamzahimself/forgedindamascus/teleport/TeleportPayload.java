package net.hamzahimself.forgedindamascus.teleport;

import net.hamzahimself.forgedindamascus.ForgedInDamascus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record TeleportPayload(Vec3 target) implements CustomPacketPayload {
    public static final Type<TeleportPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ForgedInDamascus.MOD_ID, "ender_teleport"));
    public static final StreamCodec<FriendlyByteBuf, TeleportPayload> CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeVec3(payload.target()),
            buf -> new TeleportPayload(buf.readVec3()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, CODEC, EnderTeleportServer::handle);
    }
}
