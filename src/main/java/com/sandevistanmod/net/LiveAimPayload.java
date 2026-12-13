package com.sandevistanmod.net;

import net.minecraft.network.FriendlyByteBuf;

/** Mira e posicao reais do jogador (tempo real), enviadas enquanto o tempo esta desacelerado e ha uma arma do TaCZ na mao. */
public record LiveAimPayload(float yaw, float pitch, double x, double y, double z) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeFloat(yaw);
        buf.writeFloat(pitch);
        buf.writeDouble(x);
        buf.writeDouble(y);
        buf.writeDouble(z);
    }

    public static LiveAimPayload decode(FriendlyByteBuf buf) {
        return new LiveAimPayload(buf.readFloat(), buf.readFloat(), buf.readDouble(), buf.readDouble(), buf.readDouble());
    }
}
