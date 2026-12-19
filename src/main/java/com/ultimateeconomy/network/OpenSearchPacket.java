package com.ultimateeconomy.network;

import com.ultimateeconomy.client.ClientHooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server -> client: open the shop search text box. */
public record OpenSearchPacket() {
    public void encode(FriendlyByteBuf buf) {
    }

    public static OpenSearchPacket decode(FriendlyByteBuf buf) {
        return new OpenSearchPacket();
    }

    public static void handle(OpenSearchPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientHooks::openSearch));
        ctx.get().setPacketHandled(true);
    }
}
