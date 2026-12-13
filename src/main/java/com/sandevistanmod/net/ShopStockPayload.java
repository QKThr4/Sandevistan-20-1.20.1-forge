package com.sandevistanmod.net;

import net.minecraft.network.FriendlyByteBuf;

/** Servidor para o cliente: os 3 implantes da loja do Ripperdoc (indices do catalogo), os ja comprados e os dias ate renovar. */
public record ShopStockPayload(int a, int b, int c, int mask, int days) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(a);
        buf.writeVarInt(b);
        buf.writeVarInt(c);
        buf.writeVarInt(mask);
        buf.writeVarInt(days);
    }

    public static ShopStockPayload decode(FriendlyByteBuf buf) {
        return new ShopStockPayload(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
    }
}
