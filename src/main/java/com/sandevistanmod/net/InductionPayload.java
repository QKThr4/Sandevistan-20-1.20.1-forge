package com.sandevistanmod.net;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/** Cliente para o servidor: liga/desliga o carregador sem fio (Indução) ligado a este bloco. */
public record InductionPayload(BlockPos pos, boolean on) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeBoolean(on);
    }

    public static InductionPayload decode(FriendlyByteBuf buf) {
        return new InductionPayload(buf.readBlockPos(), buf.readBoolean());
    }
}
