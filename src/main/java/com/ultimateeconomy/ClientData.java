package com.ultimateeconomy;

/** Client-side copy of the local player's balance. Contains no client-only classes. */
public final class ClientData {
    private static volatile long balanceCents = 0L;
    private static volatile boolean received = false;

    private ClientData() {}

    public static void setBalance(long cents) {
        balanceCents = cents;
        received = true;
    }

    public static long getBalance() {
        return balanceCents;
    }

    public static boolean hasBalance() {
        return received;
    }

    public static void reset() {
        balanceCents = 0L;
        received = false;
    }
}
