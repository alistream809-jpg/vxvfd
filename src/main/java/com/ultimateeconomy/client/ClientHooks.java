package com.ultimateeconomy.client;

import net.minecraft.client.Minecraft;

public final class ClientHooks {
    private ClientHooks() {}

    public static void openSearch() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        mc.player.closeContainer();
        mc.setScreen(new SearchScreen());
    }
}
