package com.ultimateeconomy.gui;

import com.ultimateeconomy.economy.Economy;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class Gui {
    private Gui() {}

    /** Non-italic text with the given formatting (item names/lore are italic by default). */
    public static MutableComponent t(String text, ChatFormatting... fmt) {
        MutableComponent c = Component.literal(text);
        if (fmt.length > 0) c = c.withStyle(fmt);
        return c.withStyle(st -> st.withItalic(false));
    }

    public static MutableComponent money(long cents) {
        return t(Economy.format(cents), ChatFormatting.GOLD);
    }

    public static MutableComponent gray(String s) {
        return t(s, ChatFormatting.GRAY);
    }

    public static void setLore(ItemStack stack, List<? extends Component> lines) {
        ListTag list = new ListTag();
        for (Component c : lines) list.add(StringTag.valueOf(Component.Serializer.toJson(c)));
        CompoundTag display = stack.getOrCreateTagElement("display");
        display.put("Lore", list);
    }

    /** Hides attribute/enchant/other vanilla tooltip clutter on GUI icons. */
    public static void hide(ItemStack stack) {
        stack.getOrCreateTag().putInt("HideFlags", 127);
    }

    public static ItemStack icon(ItemLike item, int count, Component name, List<? extends Component> lore) {
        ItemStack s = new ItemStack(item, Math.max(1, Math.min(64, count)));
        s.setHoverName(name);
        if (lore != null && !lore.isEmpty()) setLore(s, lore);
        hide(s);
        return s;
    }

    public static ItemStack icon(ItemLike item, Component name, Component... lore) {
        return icon(item, 1, name, List.of(lore));
    }

    /** A real item with extra lore lines (keeps the item's own name and rarity colour). */
    public static ItemStack realItem(ItemLike item, int count, List<? extends Component> lore) {
        ItemStack s = new ItemStack(item, Math.max(1, Math.min(64, count)));
        setLore(s, lore);
        hide(s);
        return s;
    }

    public static net.minecraft.world.flag.FeatureFlagSet features(ServerPlayer p) {
        return p.server.getWorldData().enabledFeatures();
    }

    public static ItemStack filler() {
        ItemStack s = new ItemStack(Items.GRAY_STAINED_GLASS_PANE);
        s.setHoverName(Component.literal(" "));
        hide(s);
        return s;
    }

    public static ItemStack balanceIcon(long cents) {
        return icon(Items.GOLD_INGOT, 1, t("Your balance", ChatFormatting.GOLD, ChatFormatting.BOLD),
                List.of(money(cents)));
    }

    public static List<Component> lines(Component... c) {
        return new ArrayList<>(List.of(c));
    }

    /** Opens a new menu without closing the client screen first, so the mouse cursor does not jump. */
    public static void open(ServerPlayer player, Component title, Consumer<GuiMenu> builder) {
        if (player.containerMenu != player.inventoryMenu) {
            player.doCloseContainer();
        }
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> {
            GuiMenu menu = new GuiMenu(id, inv);
            builder.accept(menu);
            menu.fillEmpty(filler());
            return menu;
        }, title));
    }

    public static void ok(ServerPlayer p, String message) {
        p.sendSystemMessage(Component.literal(message).withStyle(ChatFormatting.GREEN));
        p.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8f, 1.0f);
    }

    public static void fail(ServerPlayer p, String message) {
        p.sendSystemMessage(Component.literal(message).withStyle(ChatFormatting.RED));
        p.playNotifySound(SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 0.8f, 1.0f);
    }
}
