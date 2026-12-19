package com.ultimateeconomy.network;

import com.ultimateeconomy.UltimateEconomy;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class Net {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(UltimateEconomy.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private Net() {}

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, BalancePacket.class, BalancePacket::encode, BalancePacket::decode,
                BalancePacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, OpenSearchPacket.class, OpenSearchPacket::encode, OpenSearchPacket::decode,
                OpenSearchPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, SearchPacket.class, SearchPacket::encode, SearchPacket::decode,
                SearchPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }
}
