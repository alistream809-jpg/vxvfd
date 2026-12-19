package com.ultimateeconomy.gui;

import com.ultimateeconomy.economy.Economy;
import com.ultimateeconomy.price.PriceManager;
import com.ultimateeconomy.price.PriceManager.Entry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static net.minecraft.ChatFormatting.*;

/** Selling side: inventory overview, per-item amounts, confirmation. */
public final class SellGui {
    private SellGui() {}

    private static final int PER_PAGE = 45;
    private static final int[] AMOUNTS = {1, 8, 16, 32, 64};
    private static final int[] AMOUNT_SLOTS = {20, 21, 22, 23, 24};

    private static long bal(ServerPlayer p) {
        return Economy.balance(p.server, p.getUUID());
    }

    private static long safeMul(long a, long b) {
        try {
            return Math.multiplyExact(a, b);
        } catch (ArithmeticException ex) {
            return Long.MAX_VALUE;
        }
    }

    /** Sellable items in the main inventory: item -> total count. */
    private static Map<Item, Integer> sellables(ServerPlayer p) {
        Map<Item, Integer> out = new LinkedHashMap<>();
        for (Map.Entry<Item, Integer> en : InventoryUtil.plainTotals(p).entrySet()) {
            Entry e = PriceManager.get(en.getKey());
            if (e != null && e.sellable()) out.put(en.getKey(), en.getValue());
        }
        return out;
    }

    private static long totalValue(Map<Item, Integer> m) {
        long sum = 0;
        for (Map.Entry<Item, Integer> en : m.entrySet()) {
            sum += safeMul(PriceManager.get(en.getKey()).sell, en.getValue());
        }
        return sum;
    }

    // ------------------------------------------------------------------ overview
    public static void openMain(ServerPlayer p, int requestedPage) {
        Map<Item, Integer> sellable = sellables(p);
        List<Map.Entry<Item, Integer>> rows = new ArrayList<>(sellable.entrySet());
        rows.sort(Comparator.comparing((Map.Entry<Item, Integer> en) ->
                -safeMul(PriceManager.get(en.getKey()).sell, en.getValue())));

        int pages = Math.max(1, (rows.size() + PER_PAGE - 1) / PER_PAGE);
        final int page = Math.max(0, Math.min(requestedPage, pages - 1));
        final long balance = bal(p);
        final long all = totalValue(sellable);

        Gui.open(p, Gui.t("Sell", DARK_RED, BOLD), m -> {
            for (int i = 0; i < PER_PAGE; i++) {
                int idx = page * PER_PAGE + i;
                if (idx >= rows.size()) break;
                Item item = rows.get(idx).getKey();
                int have = rows.get(idx).getValue();
                Entry e = PriceManager.get(item);
                List<Component> lore = new ArrayList<>();
                lore.add(Gui.t("Sell price: ", GRAY).append(Gui.t(Economy.format(e.sell), RED)).append(Gui.gray(" each")));
                lore.add(Gui.t("You have: ", GRAY).append(Gui.t(String.valueOf(have), WHITE)));
                lore.add(Gui.t("Worth: ", GRAY).append(Gui.money(safeMul(e.sell, have))));
                lore.add(Component.empty());
                lore.add(Gui.t("Click to choose amount", RED));
                m.set(i, Gui.realItem(item, have, lore), (pl, t, b) -> openItem(pl, item, page));
            }
            if (rows.isEmpty()) {
                m.set(22, Gui.icon(Items.BARRIER, Gui.t("Nothing to sell", RED, BOLD),
                        Gui.gray("Only plain items without NBT can be sold"),
                        Gui.gray("(no damaged, enchanted or renamed items)")));
            }
            m.onInventoryClick((pl, stack) -> {
                if (InventoryUtil.isPlain(stack)) {
                    Entry e = PriceManager.get(stack.getItem());
                    if (e != null && e.sellable()) openItem(pl, stack.getItem(), page);
                }
            });

            for (int s = 45; s < 54; s++) m.set(s, Gui.filler());
            if (page > 0) m.set(45, Gui.icon(Items.ARROW, Gui.t("Previous page", YELLOW, BOLD)),
                    (pl, t, b) -> openMain(pl, page - 1));
            m.set(46, Gui.icon(Items.OAK_DOOR, Gui.t("Back to shop", GREEN, BOLD)), (pl, t, b) -> ShopGui.openMain(pl));
            m.set(47, Gui.icon(Items.RED_CONCRETE, Gui.t("SELL ALL", RED, BOLD),
                    Gui.t("Every sellable item in your inventory", GRAY),
                    Gui.t("You receive: ", GRAY).append(Gui.money(all)),
                    Gui.t("Click to review", RED)),
                    (pl, t, b) -> openSellAllConfirm(pl));
            m.set(49, Gui.balanceIcon(balance));
            m.set(51, Gui.icon(Items.PAPER, Gui.t("Page " + (page + 1) + " / " + pages, WHITE),
                    Gui.gray("Tip: click an item in your own inventory")));
            if (page < pages - 1) m.set(53, Gui.icon(Items.ARROW, Gui.t("Next page", YELLOW, BOLD)),
                    (pl, t, b) -> openMain(pl, page + 1));
        });
    }

    // ------------------------------------------------------------------ amount selection
    public static void openItem(ServerPlayer p, Item item, int backPage) {
        Entry e = PriceManager.get(item);
        if (e == null || !e.sellable()) {
            Gui.fail(p, "This item cannot be sold.");
            openMain(p, backPage);
            return;
        }
        int have = InventoryUtil.countSellable(p, item);
        if (have <= 0) {
            Gui.fail(p, "You do not have any of that item to sell.");
            openMain(p, backPage);
            return;
        }
        long balance = bal(p);
        Component title = Component.literal("Sell ").withStyle(DARK_RED).append(item.getDescription());
        Gui.open(p, title, m -> {
            m.set(13, Gui.realItem(item, have, List.of(
                    Gui.t("Sell price: ", GRAY).append(Gui.t(Economy.format(e.sell), RED)).append(Gui.gray(" each")),
                    Gui.t("You have: ", GRAY).append(Gui.t(String.valueOf(have), WHITE)))));

            for (int i = 0; i < AMOUNTS.length; i++) {
                int amt = AMOUNTS[i];
                boolean enough = have >= amt;
                long value = safeMul(e.sell, amt);
                m.set(AMOUNT_SLOTS[i], Gui.icon(enough ? Items.RED_CONCRETE : Items.GRAY_CONCRETE, amt,
                        Gui.t("Sell " + amt, enough ? RED : DARK_GRAY, BOLD),
                        enough ? List.of(Gui.t("You receive: ", GRAY).append(Gui.money(value)),
                                Gui.t("Click to continue", RED))
                                : List.of(Gui.t("You only have " + have, RED))),
                        (pl, t, b) -> {
                            if (InventoryUtil.countSellable(pl, item) < amt) {
                                Gui.fail(pl, "You do not have " + amt + " of that item.");
                                openItem(pl, item, backPage);
                            } else {
                                openConfirm(pl, item, amt, backPage);
                            }
                        });
            }
            m.set(31, Gui.icon(Items.TNT, Math.min(64, have), Gui.t("Sell all (" + have + ")", RED, BOLD),
                    List.of(Gui.t("You receive: ", GRAY).append(Gui.money(safeMul(e.sell, have))),
                            Gui.t("Click to continue", RED))),
                    (pl, t, b) -> {
                        int now = InventoryUtil.countSellable(pl, item);
                        if (now <= 0) openMain(pl, backPage);
                        else openConfirm(pl, item, now, backPage);
                    });
            m.set(45, Gui.icon(Items.ARROW, Gui.t("Back", YELLOW, BOLD)), (pl, t, b) -> openMain(pl, backPage));
            m.set(49, Gui.balanceIcon(balance));
        });
    }

    // ------------------------------------------------------------------ confirmations
    private static void openConfirm(ServerPlayer p, Item item, int amount, int backPage) {
        Entry e = PriceManager.get(item);
        if (e == null || !e.sellable()) {
            Gui.fail(p, "This item cannot be sold.");
            return;
        }
        long value = safeMul(e.sell, amount);
        long balance = bal(p);
        Component title = Component.literal("Confirm sale").withStyle(DARK_RED);
        Gui.open(p, title, m -> {
            m.set(13, Gui.realItem(item, amount, List.of(
                    Gui.t("Selling: ", GRAY).append(Gui.t(amount + "x", WHITE)),
                    Gui.t("You receive: ", GRAY).append(Gui.money(value)),
                    Gui.t("New balance: ", GRAY).append(Gui.money(Math.min(balance + value, Long.MAX_VALUE))))));
            m.set(38, Gui.icon(Items.LIME_STAINED_GLASS_PANE, Gui.t("Cancel", GREEN, BOLD), Gui.gray("Keep your items")),
                    (pl, t, b) -> openItem(pl, item, backPage));
            m.set(42, Gui.icon(Items.RED_CONCRETE, Gui.t("CONFIRM SALE", RED, BOLD),
                    Gui.t("You receive: ", GRAY).append(Gui.money(value)), Gui.t("Click to sell", RED)),
                    (pl, t, b) -> {
                        sell(pl, item, amount);
                        openMain(pl, backPage);
                    });
            m.set(49, Gui.balanceIcon(balance));
        });
    }

    private static void openSellAllConfirm(ServerPlayer p) {
        Map<Item, Integer> sellable = sellables(p);
        if (sellable.isEmpty()) {
            Gui.fail(p, "You have nothing to sell.");
            return;
        }
        long value = totalValue(sellable);
        long balance = bal(p);
        int stacksTotal = 0;
        for (int n : sellable.values()) stacksTotal += n;
        final int itemCount = stacksTotal;

        Gui.open(p, Gui.t("Confirm: sell everything", DARK_RED), m -> {
            List<Component> lore = new ArrayList<>();
            lore.add(Gui.t(itemCount + " items in " + sellable.size() + " types", GRAY));
            int shown = 0;
            for (Map.Entry<Item, Integer> en : sellable.entrySet()) {
                if (shown++ >= 8) {
                    lore.add(Gui.gray("... and " + (sellable.size() - 8) + " more"));
                    break;
                }
                lore.add(Gui.t(en.getValue() + "x ", WHITE).append(Gui.t(en.getKey().getDescription().getString(), GRAY)));
            }
            lore.add(Component.empty());
            lore.add(Gui.t("You receive: ", GRAY).append(Gui.money(value)));
            m.set(13, Gui.icon(Items.CHEST, 1, Gui.t("Sell all", RED, BOLD), lore));
            m.set(38, Gui.icon(Items.LIME_STAINED_GLASS_PANE, Gui.t("Cancel", GREEN, BOLD), Gui.gray("Keep your items")),
                    (pl, t, b) -> openMain(pl, 0));
            m.set(42, Gui.icon(Items.RED_CONCRETE, Gui.t("CONFIRM SELL ALL", RED, BOLD),
                    Gui.t("You receive: ", GRAY).append(Gui.money(value)), Gui.t("Click to sell", RED)),
                    (pl, t, b) -> {
                        sellAll(pl);
                        openMain(pl, 0);
                    });
            m.set(49, Gui.balanceIcon(balance));
        });
    }

    // ------------------------------------------------------------------ transactions
    static void sell(ServerPlayer p, Item item, int amount) {
        Entry e = PriceManager.get(item);
        if (e == null || !e.sellable() || amount < 1) {
            Gui.fail(p, "This item cannot be sold.");
            return;
        }
        if (InventoryUtil.countSellable(p, item) < amount) {
            Gui.fail(p, "You no longer have " + amount + " of that item. Nothing was sold.");
            return;
        }
        long value = safeMul(e.sell, amount);
        if (value == Long.MAX_VALUE || !Economy.canDeposit(p.server, p.getUUID(), value)) {
            Gui.fail(p, "This sale would push your balance over the maximum. Nothing was sold.");
            return;
        }
        if (!InventoryUtil.removeSellable(p, item, amount)) {
            Gui.fail(p, "Could not remove the items. Nothing was sold.");
            return;
        }
        Economy.deposit(p.server, p.getUUID(), value);
        Gui.ok(p, "Sold " + amount + "x " + item.getDescription().getString() + " for " + Economy.format(value) + ".");
    }

    static void sellAll(ServerPlayer p) {
        Map<Item, Integer> sellable = sellables(p);
        if (sellable.isEmpty()) {
            Gui.fail(p, "You have nothing to sell.");
            return;
        }
        long value = totalValue(sellable);
        if (value == Long.MAX_VALUE || !Economy.canDeposit(p.server, p.getUUID(), value)) {
            Gui.fail(p, "This sale would push your balance over the maximum. Nothing was sold.");
            return;
        }
        int sold = 0;
        long earned = 0;
        for (Map.Entry<Item, Integer> en : sellable.entrySet()) {
            if (InventoryUtil.removeSellable(p, en.getKey(), en.getValue())) {
                sold += en.getValue();
                earned += safeMul(PriceManager.get(en.getKey()).sell, en.getValue());
            }
        }
        if (earned > 0) Economy.deposit(p.server, p.getUUID(), earned);
        Gui.ok(p, "Sold " + sold + " items for " + Economy.format(earned) + ".");
    }
}
