package com.ultimateeconomy.network;

import com.ultimateeconomy.gui.ShopGui;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client -> server: a shop search query. Only opens a read-only menu, so it is safe to accept. */
public record SearchPacket(String query) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(query, 64);
    }

    public static SearchPacket decode(FriendlyByteBuf buf) {
        return new SearchPacket(buf.readUtf(64));
    }

    public static void handle(SearchPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        ServerPlayer sender = c.getSender();
        c.enqueueWork(() -> {
            if (sender != null) ShopGui.openSearch(sender, msg.query, 0);
        });
        c.setPacketHandled(true);
    }
}
