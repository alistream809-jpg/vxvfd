package com.ultimateeconomy;

import com.ultimateeconomy.economy.Economy;
import net.minecraftforge.common.ForgeConfigSpec;

public final class Config {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final ForgeConfigSpec CLIENT_SPEC;

    public static final ForgeConfigSpec.DoubleValue STARTING_BALANCE;
    public static final ForgeConfigSpec.DoubleValue MAX_BALANCE;
    public static final ForgeConfigSpec.DoubleValue DEFAULT_SELL_RATIO;

    public static final ForgeConfigSpec.BooleanValue HUD_ENABLED;
    public static final ForgeConfigSpec.IntValue HUD_MARGIN_X;
    public static final ForgeConfigSpec.IntValue HUD_MARGIN_Y;

    static {
        ForgeConfigSpec.Builder common = new ForgeConfigSpec.Builder();
        common.push("economy");
        STARTING_BALANCE = common
                .comment("Money every new player starts with (in dollars).")
                .defineInRange("startingBalance", 100.0, 0.0, 1.0e9);
        MAX_BALANCE = common
                .comment("Maximum balance a player can hold (in dollars).")
                .defineInRange("maxBalance", 1.0e9, 1.0, 1.0e12);
        DEFAULT_SELL_RATIO = common
                .comment("Only used when prices.json is first generated: sell price = buy price * this ratio.",
                        "Prices themselves are edited in config/ultimateeconomy/prices.json.")
                .defineInRange("defaultSellRatio", 0.4, 0.0, 1.0);
        common.pop();
        COMMON_SPEC = common.build();

        ForgeConfigSpec.Builder client = new ForgeConfigSpec.Builder();
        client.push("hud");
        HUD_ENABLED = client.comment("Show the balance in the top-right corner.")
                .define("enabled", true);
        HUD_MARGIN_X = client.comment("Distance from the right edge of the screen, in pixels.")
                .defineInRange("marginX", 4, 0, 500);
        HUD_MARGIN_Y = client.comment("Distance from the top edge of the screen, in pixels.")
                .defineInRange("marginY", 4, 0, 500);
        client.pop();
        CLIENT_SPEC = client.build();
    }

    private Config() {}

    public static long startingCents() {
        return Economy.toCents(STARTING_BALANCE.get());
    }

    public static long maxCents() {
        return Economy.toCents(MAX_BALANCE.get());
    }
}
