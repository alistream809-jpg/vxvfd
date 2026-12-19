package com.ultimateeconomy.economy;

import com.ultimateeconomy.Config;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Persistent balances (stored in cents) for every player UUID. */
public class EconomyData extends SavedData {
    public static final String NAME = "ultimateeconomy_balances";

    private final Map<UUID, Long> balances = new HashMap<>();

    public static EconomyData load(CompoundTag tag) {
        EconomyData data = new EconomyData();
        ListTag list = tag.getList("balances", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag e = list.getCompound(i);
            UUID id = NbtUtils.loadUUID(e.get("id"));
            data.balances.put(id, Math.max(0L, e.getLong("cents")));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, Long> en : balances.entrySet()) {
            CompoundTag e = new CompoundTag();
            e.put("id", NbtUtils.createUUID(en.getKey()));
            e.putLong("cents", en.getValue());
            list.add(e);
        }
        tag.put("balances", list);
        return tag;
    }

    /** Returns the balance; new players are created with the starting balance. */
    public long get(UUID id) {
        Long v = balances.get(id);
        if (v == null) {
            v = Math.min(Config.startingCents(), Config.maxCents());
            balances.put(id, v);
            setDirty();
        }
        return v;
    }

    public void set(UUID id, long cents) {
        long clamped = Math.max(0L, Math.min(cents, Config.maxCents()));
        balances.put(id, clamped);
        setDirty();
    }

    public boolean canAfford(UUID id, long cents) {
        return cents >= 0 && get(id) >= cents;
    }

    public boolean canDeposit(UUID id, long cents) {
        return cents >= 0 && get(id) <= Config.maxCents() - cents;
    }

    /** Removes money. Never lets the balance go negative. */
    public boolean withdraw(UUID id, long cents) {
        if (!canAfford(id, cents)) return false;
        set(id, get(id) - cents);
        return true;
    }

    /** Adds money. Fails if it would exceed the maximum balance. */
    public boolean deposit(UUID id, long cents) {
        if (!canDeposit(id, cents)) return false;
        set(id, get(id) + cents);
        return true;
    }
}
