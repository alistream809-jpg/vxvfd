package com.ultimateeconomy.network;

import com.ultimateeconomy.ClientData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server -> client: the receiving player's own balance, in cents. */
public record BalancePacket(long cents) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeLong(cents);
    }

    public static BalancePacket decode(FriendlyByteBuf buf) {
        return new BalancePacket(buf.readLong());
    }

    public static void handle(BalancePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ClientData.setBalance(msg.cents));
        ctx.get().setPacketHandled(true);
    }
}
