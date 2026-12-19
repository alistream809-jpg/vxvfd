package com.ultimateeconomy.client;

import com.ultimateeconomy.network.Net;
import com.ultimateeconomy.network.SearchPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SearchScreen extends Screen {
    private EditBox box;

    public SearchScreen() {
        super(Component.literal("Shop Search"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;
        box = new EditBox(this.font, cx - 100, cy - 10, 200, 20, Component.literal("Search"));
        box.setMaxLength(48);
        this.addRenderableWidget(box);
        this.setInitialFocus(box);
        this.addRenderableWidget(Button.builder(Component.literal("Search"), b -> submit())
                .bounds(cx - 100, cy + 16, 98, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> this.onClose())
                .bounds(cx + 2, cy + 16, 98, 20).build());
    }

    private void submit() {
        String q = box.getValue().trim();
        if (q.isEmpty()) return;
        Net.CHANNEL.sendToServer(new SearchPacket(q));
        this.minecraft.setScreen(null);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 257 || key == 335) { // Enter / keypad Enter
            submit();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        g.drawCenteredString(this.font, Component.literal("Search the shop"), this.width / 2, this.height / 2 - 30, 0xFFFFAA00);
        super.render(g, mouseX, mouseY, partialTick);
    }
}
