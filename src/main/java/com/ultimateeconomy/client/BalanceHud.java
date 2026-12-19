package com.ultimateeconomy.client;

import com.ultimateeconomy.ClientData;
import com.ultimateeconomy.Config;
import com.ultimateeconomy.economy.Economy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/** Top-right balance display with a smooth count animation and a green/red flash on change. */
public final class BalanceHud implements IGuiOverlay {
    public static final BalanceHud INSTANCE = new BalanceHud();

    private static final int GOLD = 0xFFFFAA00;
    private static final int GREEN = 0xFF55FF55;
    private static final int RED = 0xFFFF5555;
    private static final ItemStack ICON = new ItemStack(Items.GOLD_NUGGET);

    private double shown = -1;
    private long lastTarget = -1;
    private long lastNanos = 0;
    private long flashUntilMs = 0;
    private int flashColor = GOLD;

    private BalanceHud() {}

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (!Config.HUD_ENABLED.get() || mc.player == null || mc.options.hideGui || mc.options.renderDebug
                || !ClientData.hasBalance()) {
            return;
        }

        long target = ClientData.getBalance();
        long now = System.nanoTime();
        double dt = lastNanos == 0 ? 0 : (now - lastNanos) / 1.0e9;
        lastNanos = now;

        if (shown < 0) {
            shown = target;
        } else if (target != lastTarget && lastTarget >= 0) {
            flashColor = target > lastTarget ? GREEN : RED;
            flashUntilMs = System.currentTimeMillis() + 1200;
        }
        lastTarget = target;

        double diff = target - shown;
        if (Math.abs(diff) < 1.0) {
            shown = target;
        } else {
            shown += diff * Math.min(1.0, dt * 9.0);
        }

        String text = Economy.format(Math.round(shown));
        Font font = mc.font;
        int textW = font.width(text);
        int boxW = textW + 16 + 10;
        int boxH = 18;

        // keep clear of the vanilla status-effect icons that also live in the top-right corner
        int top = Config.HUD_MARGIN_Y.get();
        boolean beneficial = false;
        boolean harmful = false;
        for (MobEffectInstance e : mc.player.getActiveEffects()) {
            if (!e.showIcon()) continue;
            if (e.getEffect().isBeneficial()) beneficial = true; else harmful = true;
        }
        if (harmful) top = Math.max(top, 54);
        else if (beneficial) top = Math.max(top, 28);

        int x = width - boxW - Config.HUD_MARGIN_X.get();
        int y = top;

        int color = System.currentTimeMillis() < flashUntilMs ? flashColor : GOLD;

        g.fill(x, y, x + boxW, y + boxH, 0x99000000);
        g.fill(x, y, x + boxW, y + 1, GOLD);
        g.fill(x, y + boxH - 1, x + boxW, y + boxH, GOLD);
        g.fill(x, y, x + 1, y + boxH, GOLD);
        g.fill(x + boxW - 1, y, x + boxW, y + boxH, GOLD);

        g.renderItem(ICON, x + 3, y + 1);
        g.drawString(font, text, x + 22, y + 5, color, true);
    }
}
