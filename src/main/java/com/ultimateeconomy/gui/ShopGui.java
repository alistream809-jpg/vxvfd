package com.ultimateeconomy.gui;

import com.ultimateeconomy.economy.Economy;
import com.ultimateeconomy.network.Net;
import com.ultimateeconomy.network.OpenSearchPacket;
import com.ultimateeconomy.price.PriceManager;
import com.ultimateeconomy.price.PriceManager.Entry;
import com.ultimateeconomy.price.ShopCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

import static net.minecraft.ChatFormatting.*;

/** Buying side: main menu, category/search lists and the quantity + confirm screen. */
public final class ShopGui {
    private ShopGui() {}

    private static final int[] CATEGORY_SLOTS = {10, 12, 14, 16, 19, 21, 23, 25, 29, 31, 33};
    private static final int PER_PAGE = 45;
    private static final int[] QTY_PRESETS = {1, 8, 16, 32, 64};
    private static final int[] QTY_DELTAS = {-16, -8, -1, 1, 8, 16};
    private static final int[] QTY_DELTA_SLOTS = {19, 20, 21, 23, 24, 25};
    private static final int[] QTY_PRESET_SLOTS = {29, 30, 31, 32, 33};

    private static long bal(ServerPlayer p) {
        return Economy.balance(p.server, p.getUUID());
    }

    // ------------------------------------------------------------------ main menu
    public static void openMain(ServerPlayer p) {
        long balance = bal(p);
        Gui.open(p, Gui.t("Shop", DARK_GREEN, BOLD), m -> {
            ShopCategory[] cats = ShopCategory.values();
            for (int i = 0; i < cats.length; i++) {
                ShopCategory c = cats[i];
                int count = PriceManager.category(c).size();
                m.set(CATEGORY_SLOTS[i],
                        Gui.icon(c.icon, 1, Gui.t(c.label, c.color, BOLD), List.of(
                                Gui.gray(count + " items"),
                                Gui.t("Click to browse", GREEN))),
                        (pl, t, b) -> openCategory(pl, c, 0));
            }
            m.set(4, Gui.icon(Items.COMPASS, Gui.t("Search", YELLOW, BOLD),
                    Gui.gray("Type a name to find any item"), Gui.t("Click to search", GREEN)),
                    (pl, t, b) -> Net.CHANNEL.send(PacketDistributor.PLAYER.with(() -> pl), new OpenSearchPacket()));
            m.set(40, Gui.icon(Items.CHEST, Gui.t("All items", GREEN, BOLD),
                    Gui.gray(PriceManager.allForSale().size() + " items"), Gui.t("Click to browse", GREEN)),
                    (pl, t, b) -> openAll(pl, 0));
            m.set(49, Gui.balanceIcon(balance));
            m.set(53, Gui.icon(Items.RED_CONCRETE, Gui.t("Sell items", RED, BOLD),
                    Gui.gray("Open the sell menu"), Gui.t("Click to open", RED)),
                    (pl, t, b) -> SellGui.openMain(pl, 0));
        });
    }

    // ------------------------------------------------------------------ lists
    public static void openCategory(ServerPlayer p, ShopCategory c, int page) {
        openList(p, Gui.t(c.label, c.color, BOLD), PriceManager.category(c), page, pg -> openCategory(p, c, pg));
    }

    public static void openAll(ServerPlayer p, int page) {
        openList(p, Gui.t("All items", GREEN, BOLD), PriceManager.allForSale(), page, pg -> openAll(p, pg));
    }

    public static void openSearch(ServerPlayer p, String rawQuery, int page) {
        String q = rawQuery == null ? "" : rawQuery.trim();
        if (q.length() > 48) q = q.substring(0, 48);
        if (q.isEmpty()) {
            openMain(p);
            return;
        }
        final String query = q;
        List<Entry> results = PriceManager.search(query);
        openList(p, Gui.t("Search: " + query, YELLOW, BOLD), results, page, pg -> openSearch(p, query, pg));
    }

    private static void openList(ServerPlayer p, Component title, List<Entry> raw, int requestedPage,
                                 IntConsumer reopen) {
        FeatureFlagSet features = Gui.features(p);
        List<Entry> list = new ArrayList<>();
        for (Entry e : raw) if (e.item.isEnabled(features)) list.add(e);

        int pages = Math.max(1, (list.size() + PER_PAGE - 1) / PER_PAGE);
        final int page = Math.max(0, Math.min(requestedPage, pages - 1));
        long balance = bal(p);

        Gui.open(p, title, m -> {
            for (int i = 0; i < PER_PAGE; i++) {
                int idx = page * PER_PAGE + i;
                if (idx >= list.size()) break;
                Entry e = list.get(idx);
                List<Component> lore = new ArrayList<>();
                lore.add(Gui.t("Buy: ", GRAY).append(Gui.money(e.buy)).append(Gui.gray(" each")));
                if (e.sellable()) lore.add(Gui.t("Sell: ", GRAY).append(Gui.t(Economy.format(e.sell), RED)).append(Gui.gray(" each")));
                lore.add(Component.empty());
                lore.add(Gui.t("Click to choose quantity", GREEN));
                m.set(i, Gui.realItem(e.item, 1, lore), (pl, t, b) -> openQuantity(pl, e, 1, () -> reopen.accept(page)));
            }
            if (list.isEmpty()) {
                m.set(22, Gui.icon(Items.BARRIER, Gui.t("No items found", RED, BOLD)));
            }
            for (int s = 45; s < 54; s++) m.set(s, Gui.filler());
            if (page > 0) {
                m.set(45, Gui.icon(Items.ARROW, Gui.t("Previous page", YELLOW, BOLD)), (pl, t, b) -> reopen.accept(page - 1));
            }
            m.set(46, Gui.icon(Items.OAK_DOOR, Gui.t("Back to shop", GREEN, BOLD)), (pl, t, b) -> openMain(pl));
            m.set(47, Gui.icon(Items.COMPASS, Gui.t("Search", YELLOW, BOLD), Gui.gray("Click to search")),
                    (pl, t, b) -> Net.CHANNEL.send(PacketDistributor.PLAYER.with(() -> pl), new OpenSearchPacket()));
            m.set(49, Gui.balanceIcon(balance));
            m.set(51, Gui.icon(Items.PAPER, Gui.t("Page " + (page + 1) + " / " + pages, WHITE),
                    Gui.gray(list.size() + " items")));
            if (page < pages - 1) {
                m.set(53, Gui.icon(Items.ARROW, Gui.t("Next page", YELLOW, BOLD)), (pl, t, b) -> reopen.accept(page + 1));
            }
        });
    }

    // ------------------------------------------------------------------ quantity + confirm
    private static long safeMul(long a, long b) {
        try {
            return Math.multiplyExact(a, b);
        } catch (ArithmeticException ex) {
            return Long.MAX_VALUE;
        }
    }

    public static void openQuantity(ServerPlayer p, Entry e, int requestedQty, Runnable back) {
        int max = Math.min(2304, Math.max(1, e.item.getMaxStackSize()) * 36);
        final int qty = Math.max(1, Math.min(max, requestedQty));
        final long total = safeMul(e.buy, qty);
        final long balance = bal(p);
        final boolean affordable = balance >= total;

        Component title = Component.literal("Buy ").withStyle(DARK_GREEN).append(e.item.getDescription());
        Gui.open(p, title, m -> {
            List<Component> info = new ArrayList<>();
            info.add(Gui.t("Price: ", GRAY).append(Gui.money(e.buy)).append(Gui.gray(" each")));
            info.add(Gui.t("Quantity: ", GRAY).append(Gui.t(String.valueOf(qty), WHITE)));
            info.add(Gui.t("Total: ", GRAY).append(Gui.money(total)));
            info.add(Component.empty());
            info.add(Gui.t("Your balance: ", GRAY).append(Gui.money(balance)));
            if (affordable) info.add(Gui.t("After purchase: ", GRAY).append(Gui.money(balance - total)));
            else info.add(Gui.t("Not enough money!", RED, BOLD));
            m.set(13, Gui.realItem(e.item, qty, info));

            for (int i = 0; i < QTY_DELTAS.length; i++) {
                int d = QTY_DELTAS[i];
                boolean plus = d > 0;
                m.set(QTY_DELTA_SLOTS[i],
                        Gui.icon(plus ? Items.LIME_STAINED_GLASS_PANE : Items.RED_STAINED_GLASS_PANE, Math.abs(d),
                                Gui.t((plus ? "+" : "-") + Math.abs(d), plus ? GREEN : RED, BOLD), List.of()),
                        (pl, t, b) -> openQuantity(pl, e, qty + d, back));
            }
            m.set(22, Gui.icon(Items.NAME_TAG, Gui.t("Quantity: " + qty, YELLOW, BOLD),
                    Gui.gray("Maximum: " + max)));

            for (int i = 0; i < QTY_PRESETS.length; i++) {
                int preset = QTY_PRESETS[i];
                m.set(QTY_PRESET_SLOTS[i],
                        Gui.icon(Items.PAPER, preset, Gui.t("Set to " + preset, WHITE, BOLD), List.of()),
                        (pl, t, b) -> openQuantity(pl, e, preset, back));
            }

            m.set(38, Gui.icon(Items.RED_CONCRETE, Gui.t("Cancel", RED, BOLD), Gui.gray("Go back")),
                    (pl, t, b) -> back.run());
            m.set(42, Gui.icon(Items.LIME_CONCRETE, Gui.t("Confirm purchase", GREEN, BOLD),
                    Gui.t("Total: ", GRAY).append(Gui.money(total)),
                    affordable ? Gui.t("Click to buy", GREEN) : Gui.t("Not enough money", RED)),
                    (pl, t, b) -> {
                        purchase(pl, e, qty);
                        openQuantity(pl, e, qty, back);
                    });
            m.set(49, Gui.balanceIcon(balance));
        });
    }

    /** Fully server-validated purchase. Prices are re-read, money and space re-checked at click time. */
    static void purchase(ServerPlayer p, Entry shown, int qty) {
        Entry e = PriceManager.get(shown.item);
        if (e == null || !e.buyable() || !e.item.isEnabled(Gui.features(p))) {
            Gui.fail(p, "This item is not for sale.");
            return;
        }
        if (qty < 1 || qty > 2304) {
            Gui.fail(p, "Invalid quantity.");
            return;
        }
        long total = safeMul(e.buy, qty);
        long balance = bal(p);
        if (total == Long.MAX_VALUE || balance < total) {
            Gui.fail(p, "Not enough money! You need " + Economy.format(total == Long.MAX_VALUE ? 0 : total)
                    + " but only have " + Economy.format(balance) + ".");
            return;
        }
        int space = InventoryUtil.capacityFor(p, e.item);
        if (space < qty) {
            Gui.fail(p, "Not enough inventory space! You can only hold " + space + " more of this item "
                    + "(you tried to buy " + qty + "). Nothing was charged.");
            return;
        }
        if (!Economy.withdraw(p.server, p.getUUID(), total)) {
            Gui.fail(p, "Transaction failed.");
            return;
        }
        int notGiven = InventoryUtil.give(p, e.item, qty);
        if (notGiven > 0) { // should be impossible after the capacity check; refund anyway
            Economy.deposit(p.server, p.getUUID(), safeMul(e.buy, notGiven));
        }
        int given = qty - notGiven;
        if (given > 0) {
            Gui.ok(p, "Bought " + given + "x " + e.item.getDescription().getString() + " for "
                    + Economy.format(safeMul(e.buy, given)) + ".");
        } else {
            Gui.fail(p, "Could not add the items to your inventory. You were refunded.");
        }
    }
}
