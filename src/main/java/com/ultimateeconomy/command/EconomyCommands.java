package com.ultimateeconomy.command;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.ultimateeconomy.economy.Economy;
import com.ultimateeconomy.gui.SellGui;
import com.ultimateeconomy.gui.ShopGui;
import com.ultimateeconomy.price.PriceManager;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

public final class EconomyCommands {
    private static final double MAX_ARG = 1.0e12;

    private EconomyCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("balance").executes(EconomyCommands::balance));
        d.register(Commands.literal("bal").executes(EconomyCommands::balance));

        d.register(Commands.literal("pay")
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.01, MAX_ARG))
                                .executes(EconomyCommands::pay))));

        d.register(Commands.literal("shop")
                .executes(ctx -> {
                    ShopGui.openMain(ctx.getSource().getPlayerOrException());
                    return 1;
                })
                .then(Commands.literal("search")
                        .then(Commands.argument("query", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    ShopGui.openSearch(ctx.getSource().getPlayerOrException(),
                                            StringArgumentType.getString(ctx, "query"), 0);
                                    return 1;
                                }))));

        d.register(Commands.literal("sell")
                .executes(ctx -> {
                    SellGui.openMain(ctx.getSource().getPlayerOrException(), 0);
                    return 1;
                }));

        d.register(Commands.literal("moneyadmin")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("set")
                        .then(Commands.argument("player", GameProfileArgument.gameProfile())
                                .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0, MAX_ARG))
                                        .executes(ctx -> admin(ctx, Mode.SET)))))
                .then(Commands.literal("add")
                        .then(Commands.argument("player", GameProfileArgument.gameProfile())
                                .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.01, MAX_ARG))
                                        .executes(ctx -> admin(ctx, Mode.ADD)))))
                .then(Commands.literal("remove")
                        .then(Commands.argument("player", GameProfileArgument.gameProfile())
                                .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.01, MAX_ARG))
                                        .executes(ctx -> admin(ctx, Mode.REMOVE)))))
                .then(Commands.literal("reloadprices")
                        .executes(ctx -> {
                            int n = PriceManager.load();
                            ctx.getSource().sendSuccess(() -> Component.literal("Reloaded prices.json (" + n
                                    + " items).").withStyle(ChatFormatting.GREEN), true);
                            return n;
                        })));
    }

    private static int balance(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer p = ctx.getSource().getPlayerOrException();
        long cents = Economy.balance(p.server, p.getUUID());
        ctx.getSource().sendSuccess(() -> Component.literal("Balance: ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(Economy.format(cents)).withStyle(ChatFormatting.GOLD)), false);
        return 1;
    }

    private static int pay(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();
        ServerPlayer from = src.getPlayerOrException();
        ServerPlayer to = EntityArgument.getPlayer(ctx, "player");
        long cents = Economy.toCents(DoubleArgumentType.getDouble(ctx, "amount"));

        if (cents <= 0) {
            src.sendFailure(Component.literal("Amount must be at least $0.01."));
            return 0;
        }
        if (from.getUUID().equals(to.getUUID())) {
            src.sendFailure(Component.literal("You cannot pay yourself."));
            return 0;
        }
        if (!Economy.canAfford(from.server, from.getUUID(), cents)) {
            src.sendFailure(Component.literal("Not enough money. Your balance is "
                    + Economy.format(Economy.balance(from.server, from.getUUID())) + "."));
            return 0;
        }
        if (!Economy.canDeposit(from.server, to.getUUID(), cents)) {
            src.sendFailure(Component.literal(to.getGameProfile().getName()
                    + " cannot receive that much (maximum balance reached)."));
            return 0;
        }
        Economy.withdraw(from.server, from.getUUID(), cents);
        Economy.deposit(from.server, to.getUUID(), cents);

        String amount = Economy.format(cents);
        src.sendSuccess(() -> Component.literal("You paid " + amount + " to " + to.getGameProfile().getName() + ".")
                .withStyle(ChatFormatting.GREEN), false);
        to.sendSystemMessage(Component.literal("You received " + amount + " from " + from.getGameProfile().getName()
                + ".").withStyle(ChatFormatting.GREEN));
        return 1;
    }

    private enum Mode { SET, ADD, REMOVE }

    private static int admin(CommandContext<CommandSourceStack> ctx, Mode mode) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();
        Collection<GameProfile> profiles = GameProfileArgument.getGameProfiles(ctx, "player");
        long cents = Economy.toCents(DoubleArgumentType.getDouble(ctx, "amount"));
        int ok = 0;
        for (GameProfile gp : profiles) {
            var server = src.getServer();
            var id = gp.getId();
            switch (mode) {
                case SET -> {
                    Economy.set(server, id, cents);
                    ok++;
                }
                case ADD -> {
                    if (Economy.deposit(server, id, cents)) ok++;
                    else src.sendFailure(Component.literal(gp.getName() + ": would exceed the maximum balance."));
                }
                case REMOVE -> {
                    long cur = Economy.balance(server, id);
                    Economy.set(server, id, Math.max(0L, cur - cents)); // never negative
                    ok++;
                }
            }
            long now = Economy.balance(server, id);
            src.sendSuccess(() -> Component.literal(gp.getName() + " now has " + Economy.format(now) + ".")
                    .withStyle(ChatFormatting.GREEN), true);
        }
        return ok;
    }
}
