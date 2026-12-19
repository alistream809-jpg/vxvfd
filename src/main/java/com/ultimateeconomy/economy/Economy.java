package com.ultimateeconomy.economy;

import com.ultimateeconomy.network.BalancePacket;
import com.ultimateeconomy.network.Net;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

import java.util.Locale;
import java.util.UUID;

/** All balance changes go through here, on the server thread only. */
public final class Economy {
    private Economy() {}

    public static long toCents(double dollars) {
        return Math.round(dollars * 100.0);
    }

    public static String format(long cents) {
        long c = Math.max(0L, cents);
        return String.format(Locale.US, "$%,d.%02d", c / 100, c % 100);
    }

    public static EconomyData data(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(EconomyData::load, EconomyData::new, EconomyData.NAME);
    }

    public static long balance(MinecraftServer server, UUID id) {
        return data(server).get(id);
    }

    public static boolean canAfford(MinecraftServer server, UUID id, long cents) {
        return data(server).canAfford(id, cents);
    }

    public static boolean canDeposit(MinecraftServer server, UUID id, long cents) {
        return data(server).canDeposit(id, cents);
    }

    public static boolean withdraw(MinecraftServer server, UUID id, long cents) {
        boolean ok = data(server).withdraw(id, cents);
        if (ok) syncIfOnline(server, id);
        return ok;
    }

    public static boolean deposit(MinecraftServer server, UUID id, long cents) {
        boolean ok = data(server).deposit(id, cents);
        if (ok) syncIfOnline(server, id);
        return ok;
    }

    public static void set(MinecraftServer server, UUID id, long cents) {
        data(server).set(id, cents);
        syncIfOnline(server, id);
    }

    public static void syncIfOnline(MinecraftServer server, UUID id) {
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        if (p != null) sync(p);
    }

    /** Sends this player's own balance to this player only. */
    public static void sync(ServerPlayer player) {
        long cents = balance(player.server, player.getUUID());
        Net.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new BalancePacket(cents));
    }
}
