package com.sandevistanmod.net;

import net.minecraft.network.FriendlyByteBuf;

/** Cliente para o servidor: reciclar o item do slot 'slot' do inventario (so a pilha toda se 'all'). */
public record RecyclePayload(int slot, boolean all) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(slot);
        buf.writeBoolean(all);
    }

    public static RecyclePayload decode(FriendlyByteBuf buf) {
        return new RecyclePayload(buf.readVarInt(), buf.readBoolean());
    }
}
