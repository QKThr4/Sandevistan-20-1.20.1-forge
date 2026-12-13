package com.sandevistanmod.net;

import net.minecraft.network.FriendlyByteBuf;

/** Cliente para o servidor: compra a vaga (0 a 2) da loja de implantes; -1 pede so a vitrine. */
public record ShopBuyPayload(int slot) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(slot);
    }

    public static ShopBuyPayload decode(FriendlyByteBuf buf) {
        return new ShopBuyPayload(buf.readVarInt());
    }
}
