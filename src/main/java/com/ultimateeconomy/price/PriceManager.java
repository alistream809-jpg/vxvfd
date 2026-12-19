package com.ultimateeconomy.price;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.ultimateeconomy.Config;
import com.ultimateeconomy.UltimateEconomy;
import com.ultimateeconomy.economy.Economy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Loads config/ultimateeconomy/prices.json. Every vanilla item is auto-registered from the Forge item
 * registry with a generated default; admins can edit the file and run /moneyadmin reloadprices.
 * buy = 0 means "not for sale", sell = 0 means "cannot be sold".
 */
public final class PriceManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final double MAX_PRICE = 1.0e9;

    public static final class Entry {
        public final Item item;
        public final ResourceLocation id;
        public final long buy;   // cents, 0 = not purchasable
        public final long sell;  // cents, 0 = not sellable
        public final ShopCategory category;
        public final String searchKey;

        Entry(Item item, ResourceLocation id, long buy, long sell, ShopCategory category, String searchKey) {
            this.item = item;
            this.id = id;
            this.buy = buy;
            this.sell = sell;
            this.category = category;
            this.searchKey = searchKey;
        }

        public boolean buyable() { return buy > 0; }
        public boolean sellable() { return sell > 0; }
    }

    private static volatile Map<Item, Entry> byItem = Map.of();
    private static volatile Map<ShopCategory, List<Entry>> byCategory = new EnumMap<>(ShopCategory.class);
    private static volatile List<Entry> shopList = List.of();

    private PriceManager() {}

    public static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("ultimateeconomy").resolve("prices.json");
    }

    public static Entry get(Item item) {
        return byItem.get(item);
    }

    public static List<Entry> category(ShopCategory c) {
        return byCategory.getOrDefault(c, List.of());
    }

    public static List<Entry> allForSale() {
        return shopList;
    }

    public static List<Entry> search(String query) {
        String[] tokens = query.toLowerCase(Locale.ROOT).trim().split("\\s+");
        List<Entry> out = new ArrayList<>();
        for (Entry e : shopList) {
            boolean all = true;
            for (String t : tokens) {
                if (!t.isEmpty() && !e.searchKey.contains(t)) { all = false; break; }
            }
            if (all) out.add(e);
        }
        return out;
    }

    public static synchronized int load() {
        Path file = file();
        JsonObject existing = new JsonObject();
        boolean fileExists = Files.exists(file);
        boolean canWrite = true;
        if (fileExists) {
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                JsonElement el = JsonParser.parseReader(r);
                if (el != null && el.isJsonObject()) existing = el.getAsJsonObject();
            } catch (Exception ex) {
                UltimateEconomy.LOGGER.error("prices.json is not valid JSON, using defaults WITHOUT overwriting it: {}",
                        ex.toString());
                canWrite = false;
            }
        }

        double ratio = Config.DEFAULT_SELL_RATIO.get();
        TreeMap<String, double[]> table = new TreeMap<>();

        for (Item item : ForgeRegistries.ITEMS.getValues()) {
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
            if (id == null || item == Items.AIR || !id.getNamespace().equals("minecraft")) continue;
            if (DefaultPrices.isExcluded(id.getPath())) continue;
            double buy = DefaultPrices.buy(id.getPath(), ShopCategory.of(item, id.getPath()));
            double sell = Math.round(buy * ratio * 100.0) / 100.0;
            table.put(id.toString(), new double[]{buy, sell});
        }

        // overlay values from the file (also allows adding modded items by hand)
        for (Map.Entry<String, JsonElement> en : existing.entrySet()) {
            ResourceLocation rl = ResourceLocation.tryParse(en.getKey());
            if (rl == null || !ForgeRegistries.ITEMS.containsKey(rl) || !en.getValue().isJsonObject()) continue;
            JsonObject o = en.getValue().getAsJsonObject();
            double[] cur = table.getOrDefault(rl.toString(), new double[]{0, 0});
            try {
                double buy = o.has("buy") ? o.get("buy").getAsDouble() : cur[0];
                double sell = o.has("sell") ? o.get("sell").getAsDouble() : cur[1];
                table.put(rl.toString(), new double[]{buy, sell});
            } catch (Exception ex) {
                UltimateEconomy.LOGGER.warn("Bad price entry for {}: {}", en.getKey(), ex.toString());
            }
        }

        boolean missing = !fileExists;
        for (String key : table.keySet()) {
            if (!existing.has(key)) { missing = true; break; }
        }
        if (canWrite && missing) write(file, table);

        Map<Item, Entry> items = new HashMap<>();
        Map<ShopCategory, List<Entry>> cats = new EnumMap<>(ShopCategory.class);
        List<Entry> all = new ArrayList<>();
        int clamped = 0;

        for (Map.Entry<String, double[]> en : table.entrySet()) {
            ResourceLocation rl = new ResourceLocation(en.getKey());
            Item item = ForgeRegistries.ITEMS.getValue(rl);
            if (item == null || item == Items.AIR) continue;
            double buy = sane(en.getValue()[0]);
            double sell = sane(en.getValue()[1]);
            if (buy > 0 && sell > buy) { sell = buy; clamped++; }  // never allow sell > buy (money exploit)
            long buyC = Economy.toCents(buy);
            long sellC = Economy.toCents(sell);
            if (buyC <= 0 && sellC <= 0) continue;

            ShopCategory cat = ShopCategory.of(item, rl.getPath());
            String name = "";
            try {
                name = item.getDescription().getString();
            } catch (Exception ignored) {
            }
            String key = (rl.getPath().replace('_', ' ') + " " + name).toLowerCase(Locale.ROOT);
            Entry entry = new Entry(item, rl, buyC, sellC, cat, key);
            items.put(item, entry);
            if (buyC > 0) {
                all.add(entry);
                cats.computeIfAbsent(cat, k -> new ArrayList<>()).add(entry);
            }
        }
        Comparator<Entry> byId = Comparator.comparing(e -> e.id.toString());
        all.sort(byId);
        for (List<Entry> l : cats.values()) l.sort(byId);

        byItem = items;
        byCategory = cats;
        shopList = List.copyOf(all);
        if (clamped > 0) {
            UltimateEconomy.LOGGER.warn("{} items had a sell price above their buy price; sell price was lowered.", clamped);
        }
        UltimateEconomy.LOGGER.info("Loaded {} priced items ({} for sale).", items.size(), all.size());
        return items.size();
    }

    private static double sane(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v) || v < 0) return 0;
        return Math.min(v, MAX_PRICE);
    }

    private static void write(Path file, TreeMap<String, double[]> table) {
        JsonObject root = new JsonObject();
        for (Map.Entry<String, double[]> en : table.entrySet()) {
            JsonObject o = new JsonObject();
            o.addProperty("buy", en.getValue()[0]);
            o.addProperty("sell", en.getValue()[1]);
            root.add(en.getKey(), o);
        }
        try {
            Files.createDirectories(file.getParent());
            try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(root, w);
            }
        } catch (IOException ex) {
            UltimateEconomy.LOGGER.error("Could not write {}: {}", file, ex.toString());
        }
    }
}
