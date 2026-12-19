package com.ultimateeconomy.gui;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Inventory helpers. Only the 36 main inventory slots are ever touched (never armor or offhand),
 * and only "plain" stacks without NBT are sellable, which rules out selling damaged, enchanted,
 * renamed or container-with-contents items for full price.
 */
public final class InventoryUtil {
    private InventoryUtil() {}

    public static boolean isPlain(ItemStack s) {
        return !s.isEmpty() && !s.hasTag();
    }

    /** How many of this item (as a fresh stack) fit into the main inventory right now. */
    public static int capacityFor(ServerPlayer p, Item item) {
        ItemStack probe = new ItemStack(item);
        int max = item.getMaxStackSize();
        int space = 0;
        for (ItemStack s : p.getInventory().items) {
            if (s.isEmpty()) space += max;
            else if (ItemStack.isSameItemSameTags(s, probe)) space += Math.max(0, s.getMaxStackSize() - s.getCount());
        }
        return space;
    }

    public static int countSellable(ServerPlayer p, Item item) {
        int c = 0;
        for (ItemStack s : p.getInventory().items) {
            if (isPlain(s) && s.is(item)) c += s.getCount();
        }
        return c;
    }

    /** Totals of every plain item type in the main inventory, in first-seen order. */
    public static Map<Item, Integer> plainTotals(ServerPlayer p) {
        Map<Item, Integer> m = new LinkedHashMap<>();
        for (ItemStack s : p.getInventory().items) {
            if (isPlain(s)) m.merge(s.getItem(), s.getCount(), Integer::sum);
        }
        return m;
    }

    /** All-or-nothing removal of plain stacks. */
    public static boolean removeSellable(ServerPlayer p, Item item, int amount) {
        if (amount <= 0 || countSellable(p, item) < amount) return false;
        Inventory inv = p.getInventory();
        int left = amount;
        for (int i = 0; i < inv.items.size() && left > 0; i++) {
            ItemStack s = inv.items.get(i);
            if (isPlain(s) && s.is(item)) {
                int take = Math.min(left, s.getCount());
                s.shrink(take);
                left -= take;
                if (s.isEmpty()) inv.items.set(i, ItemStack.EMPTY);
            }
        }
        inv.setChanged();
        return left == 0;
    }

    /** Gives items; the caller must have checked capacityFor first. Returns how many did NOT fit. */
    public static int give(ServerPlayer p, Item item, int amount) {
        int remaining = amount;
        while (remaining > 0) {
            int n = Math.min(remaining, item.getMaxStackSize());
            ItemStack s = new ItemStack(item, n);
            p.getInventory().add(s);
            remaining -= (n - s.getCount());
            if (!s.isEmpty()) break;
        }
        p.getInventory().setChanged();
        return remaining;
    }
}
